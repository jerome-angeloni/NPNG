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
    └── workout/SelectedExercisesScreen.kt Screen 4 (timings + ordered list)
app/src/test/.../ExerciseSelectionViewModelTest.kt   Unit tests of selection logic
app/src/test/.../WorkoutSettingsViewModelTest.kt     Unit tests of defaults, saving, limits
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
(`inSampleSize`) and keeps results in an `LruCache` (64 entries), so rows scrolling back
into view are not decoded again. Images are decorative (`contentDescription = null`)
because the name is displayed next to them.

## Layers and data flow

```
ExerciseRepository (data)  --suspend getAll()-->  ExerciseSelectionViewModel
                                                     | StateFlow<ExerciseSelectionUiState>
                                                     v
                              NpngNavHost (collectAsStateWithLifecycle)
                                   |                    |
                      ExerciseSelectionScreen   SelectedExercisesScreen
                      (state + callbacks)       (List<Exercise>, WorkoutSettings)
        user taps row --> onToggleExercise(id) --> ViewModel.toggleExercise(id)

WorkoutSettingsRepository (SharedPreferences) <--load/save--> WorkoutSettingsViewModel
                                                     | StateFlow<WorkoutSettings>
                                                     v
                              NpngNavHost --> WorkoutSettingsScreen, SelectedExercisesScreen
        user turns wheel --> onWorkSecondsChange / onRestSecondsChange --> ViewModel.set...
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

## Shared ViewModels between screens

`ExerciseSelectionViewModel` and `WorkoutSettingsViewModel` are obtained in `NpngNavHost` with
`viewModel(factory = ...)`, which scopes them to the **Activity**. All screens read the same
instances, so screen 4 sees the selection made on screen 2 and the timings set on screen 3
without passing arguments through navigation routes, and going back keeps both.
They are created by explicit `viewModelFactory { initializer { ... } }` factories
(`...ViewModel.Factory`), which is the place to inject dependencies later
(`WorkoutSettingsViewModel.Factory` reads the `Application` from the creation extras).

## Navigation

String routes in `Routes`: `splash` -> `exercise_selection` -> `workout_settings` ->
`selected_exercises` (screens 1 to 4).
- Splash -> selection uses `popUpTo(SPLASH) { inclusive = true }` so back never returns to the splash.
- NEXT (screen 2) and GO (screen 3) -> plain `navigate`; system back goes one screen back and
  keeps the selection and the timings.

## Orientation

`android:screenOrientation="portrait"` on `MainActivity` in `AndroidManifest.xml`.

## Extension points for the future

| Future feature | Where to hook in |
|---|---|
| 1000 exercises with muscle/sport/difficulty | Extend `Exercise`; implement `ExerciseRepository` with Room; ViewModel gets filter state |
| Session screen with the full-size picture | New `ui/session/` package; call `AssetImage(exercise.image, requestedSizePx = <screen width>)` |
| Timed session | New `ui/session/` package with its own ViewModel (input: ordered list of exercise IDs + `WorkoutSettings`); new route after GO (screen 4 becomes the start of it) |
| Dependency injection | Replace `ExerciseSelectionViewModel.Factory` with Hilt when the graph grows |
| Survive process death | `SavedStateHandle` in the ViewModel for `selectedIds` |
