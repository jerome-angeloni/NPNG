# Development guide

## Prerequisites (Linux)

- Android Studio (installed via snap: `/snap/android-studio`).
- Android SDK at `~/Android/Sdk` with platform-tools, build-tools 36+, and platform `android-37.1`
  (auto-downloaded by Gradle on first build).
- JDK >= 17 (currently JDK 25 at `/usr/lib/jvm/java-25-openjdk-amd64`).
  Android Studio uses its own bundled JBR; for the command line set `JAVA_HOME`.
- A phone with **Developer options -> USB debugging** enabled.

## Open the project

Android Studio -> **File -> Open** -> select the repository root -> wait for Gradle sync.
If `local.properties` is missing, Android Studio creates it; otherwise create it with:

```
sdk.dir=/home/<user>/Android/Sdk
```

## Run on the phone

- Android Studio: choose the device in the toolbar, press **Run**.
- Command line:
  ```bash
  export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64
  ./gradlew installDebug
  ```
- Check the device is seen: `~/Android/Sdk/platform-tools/adb devices`
  (accept the RSA prompt on the phone; on Linux you may need udev rules if it shows `no permissions`).

## Build / test

```bash
./gradlew :app:assembleDebug        # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest    # unit tests; report: app/build/reports/tests/
./gradlew :app:lintDebug            # Android lint
```

## Conventions

- Screens are stateless composables; state and logic live in ViewModels.
- Data access only through repository interfaces.
- New screens: package under `ui/<feature>/`, add a route in `NpngNavHost.kt`.
- Keep versions in `gradle/libs.versions.toml`.
- Unit-test ViewModel logic (see `ExerciseSelectionViewModelTest`).

## Adding or changing exercise pictures

1. Put the full-size originals in `assets/workouts/` (repository root) and run
   `assets/thumbnails_creation.py` (needs Pillow) from the `assets/` folder. It writes
   `workouts/full/` (untouched copies) and `workouts/thumbnails/` (192x192 WebP).
2. Copy both folders into the app module:
   ```bash
   cp assets/workouts/thumbnails/*.webp app/src/main/assets/workouts/thumbnails/
   cp assets/workouts/full/*.jpeg     app/src/main/assets/workouts/full/
   ```
3. Add the `thumbnail` / `image` paths to the exercise in `ExerciseRepository.kt`
   (paths are relative to `assets/`, e.g. `workouts/thumbnails/21-box-jumps.webp`).
   File names follow `<id>-<slug>`; `slug` does not have to match the display name.
4. Rebuild; check the APK contains them: `unzip -l app/build/outputs/apk/debug/app-debug.apk | grep assets/workouts`.

## Troubleshooting

| Symptom | Fix |
|---|---|
| "requires compileSdk 37.1 or later" | Keep `minorApiLevel = 1` in `app/build.gradle.kts` or use older library versions |
| Gradle fails with unsupported Java version | Use a JDK supported by the Gradle version (9.x supports 25) |
| SDK location not found | Create `local.properties` with `sdk.dir` |
| Phone not listed in `adb devices` | USB debugging on, accept prompt, try another cable/port, udev rules |
