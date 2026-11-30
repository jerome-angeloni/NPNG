# Project overview

## Vision
NPNG ("No Pain No Gain") is an Android workout app. The long-term goal:

- A large catalogue of exercises (~1000), classified by muscle group, sport and difficulty.
- The user picks exercises to build a training session.
- During the session, each exercise is displayed for a defined time, then the app moves
  to the next one, so the user knows what to do without looking at a list.

The project grows step by step. Current priority: **a strong, simple foundation**.
Look and feel is explicitly NOT a priority yet.

## Requirements implemented (version 0.1.0)

1. Portrait only, no screen rotation.
2. **Screen 1 – Splash:** shows the text "NPNG" centered for 3 seconds
   (a logo/image will be provided later), then goes to screen 2.
3. **Screen 2 – Exercise selection:**
   - Scrollable list of 30 exercises. Each row shows a checkbox, the exercise
     thumbnail (56 dp) and the name. (20 bodyweight + 10 sport-oriented; full list in
     [exercises.txt](exercises.txt).)
   - Each exercise has an ID (1..30), not shown as such in the list.
   - Tap a row to select / unselect it. The app tracks the **selection order**
     (selected rows show `#1`, `#2`, ...).
   - Bottom: a "GO" button (64 dp high), enabled only when at least 1 exercise is
     selected (up to all of them). It sits above the Android navigation bar.
4. **Screen 3 – Selected exercises:** shows the selected exercises in the order they were
   selected. System back returns to screen 2 with the selection preserved.

## Current status

- Builds and runs; tested manually on a physical phone.
- 4 unit tests (selection logic) pass.
- Data is a hard-coded in-memory catalogue of 30 exercises.
- Pictures are bundled: a 192x192 WebP thumbnail per exercise (120 KB in total) and the
  full-size 832x1248 JPEG (14 MB in total) for the future session screen. The APK is ~27 MB.
- 29 of the 30 exercises have pictures; Squats (#4) shows a grey placeholder.
- No launcher icon yet (default Android icon), no logo, no custom theme.
- No persistence: the selection lives only in memory.

## Known limitations / TODO (small)

- Selection is lost if Android kills the app process in the background
  (fix: `SavedStateHandle`).
- The Android 12+ system splash (default icon) appears briefly before our 3 s splash screen.
- No instrumented/UI tests yet.
- Squats (#4) has no picture yet (placeholder shown in the list).
- Exercise names are in English and hard-coded in `ExerciseRepository.kt`
  (not localized).

## Suggested roadmap (not committed)

1. Launcher icon + logo on splash (and matching system splash).
2. Persist data in a database (Room) and move exercises out of code (seed data / JSON asset).
   Pictures would move to the filesystem/app-specific storage at that point.
3. Exercise metadata: muscle group(s), sport, difficulty; filtering and search on screen 2.
4. Session runner: per-exercise duration, timer, auto-advance, pause/stop; keep screen on.
5. Saved workouts / history.
6. Real theme and design, localization, dependency injection if the graph grows (Hilt).
