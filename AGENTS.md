# AGENTS.md

Guidance for AI coding agents working on NPNG. Read this first, then the docs it links to.

## Project
NPNG ("No Pain No Gain") is an Android workout app: the user picks exercises, and in the future
runs a timed training session (each exercise shown for a set time, then auto-advance).
Current priority: a strong, simple foundation. Look and feel is NOT a priority yet.

- Language/UI: Kotlin, Jetpack Compose, Material 3. No XML layouts, no Fragments.
- Architecture: single module, single Activity, Navigation Compose, MVVM with StateFlow.
- Package / applicationId: `com.npng.app`
- minSdk 26, targetSdk 37, compileSdk 37.1. Portrait only.

## Documentation (source of truth)
- `README.md`: short overview.
- `docs/PROJECT.md`: vision, requirements, current status, roadmap.
- `docs/ARCHITECTURE.md`: code layout, data flow, state, navigation.
- `docs/TECH_DECISIONS.md`: why each choice was made, versions, gotchas.
- `docs/DEVELOPMENT.md`: environment, build, run, troubleshooting.

Update the relevant doc in the same change when you alter behavior, structure or versions.

## Commands
Set `JAVA_HOME` first (JDK >= 17; the dev machine uses JDK 25):

```bash
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
./gradlew :app:assembleDebug        # build debug APK
./gradlew :app:testDebugUnitTest    # unit tests
./gradlew :app:lintDebug            # Android lint
./gradlew installDebug              # install on a connected phone
```

Run unit tests after any change to ViewModel or data logic.

## Conventions
- Screens are stateless composables; state and logic live in ViewModels.
- Data access only through repository interfaces (`ExerciseRepository`).
- New screens go in `ui/<feature>/`; add the route in `NpngNavHost.kt`.
- Keep all dependency and plugin versions in `gradle/libs.versions.toml`.
- Unit-test ViewModel logic (see `ExerciseSelectionViewModelTest`).
- Show bundled pictures with `AssetImage(assetPath = ...)`, never `painterResource`:
  images live in `assets/` at the repository root (an extra asset source dir declared in
  `app/build.gradle.kts`) and are referenced by path strings.
- Match the surrounding code style; keep comments sparse.

## Gotchas
- AGP 9 has built-in Kotlin: do NOT add the `org.jetbrains.kotlin.android` plugin.
- Keep `minorApiLevel = 1` for compileSdk (needed by current Compose libraries).
- `local.properties` is machine specific and git-ignored; never commit it.
- `ExerciseSelectionViewModel` and `WorkoutSettingsViewModel` are Activity-scoped and shared by
  the screens (no nav arguments). Screen order: 1 splash, 2 selection (NEXT), 3 workout settings
  (GO), 4 session. `SessionViewModel` is scoped to the `session` destination, not the Activity.
- Wheel pickers wrap the native `NumberPicker` (`WheelPicker`); labels go through
  `displayedValues`, not `setFormatter`.
- Do not commit `.idea/`, `.gradle/`, `.kotlin/`, `build/` output or APKs (see `.gitignore`).

## Current status (v0.1.0)
Splash (3 s) -> exercise selection (30 exercises with thumbnail, ordered selection, NEXT button)
-> workout settings (wheel pickers: workout time 10-120 s, default 45; rest time 5-60 s,
default 15; remembered across restarts; GO button) -> session: start 5 s -> workout/rest per
exercise (no rest after the last one) -> finish with a random motivational sentence and the list.
22 unit tests pass. Screens 1-3 tested on a phone; the session screen is not yet.
All 30 exercises have a thumbnail and a full-size picture.

## Next steps (not committed, see `docs/PROJECT.md`)
1. Launcher icon and splash logo.
2. Room database; move exercises out of code.
3. Exercise metadata (muscle group, sport, difficulty), filtering and search.
4. Session runner: per-exercise duration, timer, auto-advance, pause/stop.
5. Saved workouts and history.
6. Real theme, localization, Hilt if the graph grows.
Known small issue: selection is lost on process death (fix with `SavedStateHandle`).

## Git / publishing
- Branch: `main`. GitHub repo: https://github.com/jerome-angeloni/NPNG (public).
- Commit author for this repo: `Jay <angeloni_jerome@yahoo.fr>` (set locally, not globally).
- Ask the user before pushing, force-pushing or rewriting history once the repo is published.
