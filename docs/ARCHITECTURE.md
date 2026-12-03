# Architecture

Single-module Android app, Kotlin + Jetpack Compose, **MVVM** with unidirectional data flow.

- Package / applicationId: `com.npng.app`
- Single `Activity` (`MainActivity`) hosting a Compose `NavHost`. No Fragments, no XML layouts.

## Source layout

```
app/src/main/java/com/npng/app/
├── MainActivity.kt                      Entry point; edge-to-edge, MaterialTheme, NpngNavHost
├── data/
│   ├── Exercise.kt                      data class Exercise(id, name, thumbnail, image)
│   ├── ExerciseRepository.kt            interface + InMemoryExerciseRepository (30 exercises)
│   └── WorkoutSettings.kt               WorkoutSettings (limits/defaults) + repository (SharedPreferences)
└── ui/
    ├── components/
    │   ├── AssetImage.kt                Loads/downscales/caches images from assets
    │   └── WheelPicker.kt               Wheel picker (wraps the native NumberPicker)
    ├── navigation/NpngNavHost.kt        Routes + NavHost + creation of the shared ViewModels
    ├── splash/SplashScreen.kt           Screen 1: 3 s splash, then calls onFinished()
    ├── exercises/
    │   ├── ExerciseSelectionViewModel.kt  UI state + selection logic
    │   └── ExerciseSelectionScreen.kt     Screen 2 (list + NEXT button)
    ├── settings/
    │   ├── WorkoutSettingsViewModel.kt    Workout/rest time state, clamping, saving
    │   └── WorkoutSettingsScreen.kt       Screen 3 (two wheel pickers + GO button)
    └── session/
        ├── SessionPhase.kt                Start / Workout(index) / Rest(nextIndex) / Finish
        ├── SessionViewModel.kt            Session state machine + 1 s timer + pause
        └── SessionScreen.kt               Screen 4: the four phases, back/quit, countdown, PAUSE
app/src/test/.../ExerciseSelectionViewModelTest.kt   Unit tests of selection logic
app/src/test/.../WorkoutSettingsViewModelTest.kt     Unit tests of defaults, saving, limits
app/src/test/.../SessionViewModelTest.kt             Unit tests of the session state machine
assets/workouts/                                     Pictures, packaged as assets (see "Images")
tools/thumbnails_creation.py                         Regenerates the thumbnails from the full pictures
```

## Images

`Exercise.thumbnail` and `Exercise.image` are **paths inside `assets/`**, not resource IDs:

- `workouts/thumbnails/<id>-<slug>.webp` – 192x192, used in lists.
- `workouts/full/<id>-<slug>.jpeg` – 832x1248 original, for the session screen.

Both fields are nullable so an exercise without a picture still works.

The pictures exist **once**, in the repository-level `assets/` folder. `app/build.gradle.kts`
adds it as an extra asset source directory:

```kotlin
sourceSets { getByName("main") { assets.srcDir(rootDir.resolve("assets")) } }
```

so nothing is copied into the app module. `tools/thumbnails_creation.py` regenerates the
thumbnails from `assets/workouts/full/`.

`AssetImage` decodes off the main thread, downsamples to the requested pixel size
(`inSampleSize`) and keeps results in an `LruCache` limited by **bytes** (an eighth of the app
memory budget), so thumbnails and full-size pictures can share it safely and rows scrolling back
into view are not decoded again. `preloadAsset` warms the cache for the next exercise during
the rest phase. Images are decorative (`contentDescription = null`)
because the name is displayed next to them.

## Layers and data flow

```
ExerciseRepository (data)  --suspend getAll()-->  ExerciseSelectionViewModel
                                                     | StateFlow<ExerciseSelectionUiState>
                                                     v
                              NpngNavHost (collectAsStateWithLifecycle)
                                   |                    |
                      ExerciseSelectionScreen   WorkoutSettingsScreen
                      (state + callbacks)       (settings + callbacks)
        user taps row --> onToggleExercise(id) --> ViewModel.toggleExercise(id)

WorkoutSettingsRepository (SharedPreferences) <--load/save--> WorkoutSettingsViewModel
                                                     | StateFlow<WorkoutSettings>
                                                     v
                              NpngNavHost --> WorkoutSettingsScreen, SessionViewModel

SessionViewModel (exercises + settings snapshot) --> StateFlow<SessionUiState>
                                                     v
                                               SessionScreen (phase + countdown + PAUSE)
```

Screens are **stateless composables**: they receive state and callbacks as parameters.
Only `NpngNavHost` knows about the ViewModels.

## State

`ExerciseSelectionUiState`:
- `exercises: List<Exercise>` – full catalogue (loaded from the repository in `init`).
- `selectedIds: List<Int>` – IDs in **selection order** (this is the source of truth for order).
- derived: `canStart` (= selection not empty), `selectedExercises` (IDs resolved to `Exercise`,
  in selection order, via an ID -> Exercise map).

`toggleExercise(id)`: if selected -> removed; otherwise appended at the end
(so re-selecting an exercise puts it last).

### Workout settings

`WorkoutSettings(workSeconds, restSeconds)`:

| Value | Min | Max | Default |
|---|---|---|---|
| Workout time | 10 s | 120 s | 45 s |
| Rest time | 5 s | 60 s | 15 s |

Limits and defaults are constants in `WorkoutSettings.kt`. `WorkoutSettingsViewModel` clamps
every incoming value to its range and **saves on every change**, so the values are remembered
across screens *and* across app restarts (`SharedPreferencesWorkoutSettingsRepository`, file
`workout_settings`). Out-of-range stored values are clamped when loaded.

### Session

`SessionUiState`: the exercise list and timings **copied at creation**, the current
`SessionPhase`, `remainingSeconds`, `isPaused`, and `messageIndex` (which motivational sentence
to show). Derived: `currentExercise`, `upcomingExercise` (used by the rest preview and to
preload the next picture).

Sequence for N exercises, W workout time, R rest time:

```
Start 5 s -> [Workout 0 (W) -> Rest -> Workout 1 (W) -> ...] -> Workout N-1 (W) -> Finish
```

- No rest after the last workout. `Finish` has no timer: it stays until the user leaves.
- One coroutine ticks every second (`delay(1_000)`) while running; `pause()` cancels it and
  `resume()` starts a new one, so the remaining time is simply frozen.
- `ON_STOP` (phone call, home screen) pauses automatically and the session **stays paused**
  until RESUME is pressed. The screen stays on while visible (`View.keepScreenOn`).
- The motivational sentence index is drawn once, when `Finish` is reached.
- Total time: `5 + N*W + (N-1)*R`.

## Shared ViewModels between screens

`ExerciseSelectionViewModel` and `WorkoutSettingsViewModel` are obtained in `NpngNavHost` with
`viewModel(factory = ...)`, which scopes them to the **Activity**. All screens read the same
instances, so screen 4 sees the selection made on screen 2 and the timings set on screen 3
without passing arguments through navigation routes, and going back keeps both.
They are created by explicit `viewModelFactory { initializer { ... } }` factories
(`...ViewModel.Factory`), which is the place to inject dependencies later
(`WorkoutSettingsViewModel.Factory` reads the `Application` from the creation extras).

`SessionViewModel` is different: it is created **inside the `session` destination** with
`SessionViewModel.factory(exercises, settings)`, so it is scoped to that back stack entry and a
fresh session starts every time the screen is opened, while surviving configuration changes.

## Navigation

String routes in `Routes`: `splash` -> `exercise_selection` -> `workout_settings` -> `session`
(screens 1 to 4).
- Splash -> selection uses `popUpTo(SPLASH) { inclusive = true }` so back never returns to the splash.
- NEXT (screen 2) and GO (screen 3) -> plain `navigate`; system back goes one screen back and
  keeps the selection and the timings.
- During a session, back (arrow or gesture) opens "Quit this workout?"; Quit pops back to the
  settings screen.
- On the finish screen, back (no dialog) pops back to the **exercise selection** screen, keeping
  the selection and the timings, ready for the next workout.

## Orientation

`android:screenOrientation="portrait"` on `MainActivity` in `AndroidManifest.xml`.

## Extension points for the future

| Future feature | Where to hook in |
|---|---|
| 1000 exercises with muscle/sport/difficulty | Extend `Exercise`; implement `ExerciseRepository` with Room; ViewModel gets filter state |
| Session history / saved workouts | Persist `SessionUiState` snapshots and outcomes; add a `history` screen |
| Sounds or vibration at phase changes | `SessionViewModel` knows every transition; play a tone from a `LaunchedEffect` on `phase` |
| Resume a session after process death | Persist the session (phase + remaining time) and restore it in `SessionViewModel` |
| Dependency injection | Replace `ExerciseSelectionViewModel.Factory` with Hilt when the graph grows |
| Survive process death | `SavedStateHandle` in the ViewModel for `selectedIds` |
