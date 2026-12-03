# Technical decisions

## Stack

| Choice | Reason |
|---|---|
| **Kotlin** | Standard, first-class Android language. |
| **Jetpack Compose + Material 3** | Modern declarative UI; little boilerplate; easy to restyle later. No XML layouts to maintain. |
| **Single Activity + Navigation Compose** (string routes) | Simplest navigation for 4 screens. Type-safe routes (kotlinx.serialization) can be adopted when routes get arguments. |
| **MVVM + StateFlow** | Lifecycle-aware state holder, survives configuration changes, easily unit-tested. |
| **Repository interface** | Isolates data source so in-memory list can later become Room/DB/remote without touching the UI. |
| **Single Gradle module** | Enough for now; split into modules only if build times or boundaries demand it. |
| **No DI framework (yet)** | Three ViewModels with hand-written factories (`viewModelFactory { initializer { ... } }`). Explicit and simple at this size; Hilt is a candidate later. |
| **`material-icons-core`** | Only for the back arrow of the session screen (Material 3 does not pull the icon set in). `material-icons-extended` is deliberately not used. |
| **Version catalog** (`gradle/libs.versions.toml`) | Single place for dependency/plugin versions. |
| **Gradle Kotlin DSL** (`*.gradle.kts`) | Type-safe build scripts; Android Studio default. |
| **Android theme `android:Theme.Material.Light.NoActionBar`** | Avoids the AppCompat/Material Components dependency; Compose draws everything. |

## Versions (as of creation, Nov 2026)

| Item | Version |
|---|---|
| Android Gradle Plugin | 9.5.3 |
| Gradle (wrapper) | 9.6.0 |
| Kotlin / Compose compiler plugin | 2.4.21 |
| Compose BOM | 2026.11.01 |
| Activity Compose | 1.13.0 |
| Navigation Compose | 2.10.2 |
| Lifecycle | 2.11.1 |
| Material icons (core) | from the Compose BOM |
| compileSdk | 37.1 (`release(37) { minorApiLevel = 1 }`) |
| targetSdk | 37 |
| minSdk | 26 (Android 8.0) |
| JDK | 25 on the dev machine (AGP 9.5 requires >= 17) |

## Notes and gotchas

- **AGP 9 has built-in Kotlin.** There is no `org.jetbrains.kotlin.android` plugin in the build;
  only the Compose compiler plugin `org.jetbrains.kotlin.plugin.compose` is applied.
- **compileSdk 37.1:** the latest Compose libraries require compile against 37.1+.
  Gradle auto-downloads that SDK platform if missing (requires accepted SDK licenses).
- **Why Gradle 9.6 / AGP 9.5:** the dev machine only has JDK 25, which Gradle 8.x cannot run on.
  Gradle 9.x + AGP 9.x supports it.
- **Portrait lock** is done in the manifest, not in code.
- **`local.properties`** (`sdk.dir=...`) is machine specific and git-ignored;
  Android Studio regenerates it on open.
- Material 3 `Checkbox(onCheckedChange = null)` inside a `toggleable` row: the whole row is the
  click target and accessibility role; the checkbox is display-only.
- `LazyColumn` items use stable `key = id` so selection state stays correct when the list changes
  (important for the future 1000-item/filterable list).
- Lookup of selected exercises uses an ID -> Exercise map (O(1)), but `selectedIds.indexOf(id)`
  per row is O(selection size); fine for now, revisit if selection/lists become very large.
- **Pictures live in `assets/`, not in `res/drawable`.** They are addressed by a string path,
  which keeps the data model independent of generated `R` ids and makes a future Room/JSON
  catalogue straightforward. Downside: `painterResource` cannot be used, hence the small
  `AssetImage` loader (decode + `inSampleSize` + `LruCache`) instead of adding an image
  library such as Coil for one screen.
- **One copy of the pictures.** `assets/` sits at the repository root (outside the app module)
  and is registered as an asset source directory in `app/build.gradle.kts`, so the originals
  and their thumbnails are neither duplicated in git nor copied by hand.
- **Thumbnails are WebP (192x192, ~2 KB each), full pictures are JPEG originals.**
  The list shows thumbnails only; the 14 MB of full-size pictures are bundled ahead of the
  session screen, which is why the debug APK is ~27 MB. Revisit (compressed/WebP full images,
  or download on demand) before a Play Store release.
- **Wheel pickers use the native `NumberPicker`** (wrapped by `WheelPicker` via `AndroidView`):
  Compose Material 3 has no wheel picker, and a hand-made snapping `LazyColumn` is more code
  and risk than a proven platform widget. Labels like "45 s" are given as `displayedValues`
  (not `setFormatter`, which leaves the first visible entries unformatted until scrolled).
  `NumberPicker.setTextColor` only exists from API 29, so on API 26-28 the text keeps the
  platform default colour (fine with the light base theme).
- **Workout/rest time are stored in `SharedPreferences`**, not Room/DataStore: two integers,
  read synchronously when the ViewModel is created, no extra dependency. Move them to the
  database with the rest of the persistence work if it is introduced.
- **Session timer = one coroutine, one tick per second.** Simple, pausable by cancelling the
  job, and testable with virtual time. It can drift by a few hundred ms over a long session;
  switch to a monotonic deadline (`SystemClock.elapsedRealtime`) if that ever matters.
- **Pause button is a text button (PAUSE / RESUME)** rather than an icon: the Material
  `material-icons-core` set has no pause icon and pulling `material-icons-extended` in for one
  glyph is not worth the size. `material-icons-core` is only used for the back arrow.
- **The session is not persisted.** Going to the background pauses it and keeps it (the
  ViewModel lives), but a process death loses it. Saving phase + remaining time is the next
  step if needed.
- **`View.keepScreenOn`** keeps the display awake during a session; it is released when the
  screen leaves.
- **Image cache is byte-budgeted** (an eighth of the app memory budget, keyed by path + size):
  full-size pictures are ~832x1248 and would overflow an entry-count-based cache. The next
  exercise's picture is decoded during the rest phase (`preloadAsset`).
- **Bottom bar insets:** the app is edge-to-edge, so the GO button column applies
  `navigationBarsPadding()`; without it the button sits under the Android navigation bar.
