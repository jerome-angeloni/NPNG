# NPNG – No Pain No Gain

Android workout app (Kotlin, Jetpack Compose). Pick exercises, then (in the future) run a timed training session.

Full documentation: [docs/README.md](docs/README.md)

Contributors using AI coding agents: see [AGENTS.md](AGENTS.md).

Quick start: open the folder in Android Studio, or run `./gradlew installDebug` with a phone connected.

## Project layout

```
app/            Android app module (Kotlin sources, tests, resources)
assets/         Exercise pictures (192x192 WebP thumbnails + full-size JPEGs)
docs/           Project, architecture, decisions and development documentation
tools/          Helper scripts (thumbnail generation)
```

## Status

Version 0.1.0: splash screen, exercise selection (30 exercises with thumbnails), workout and
rest time settings (wheel pickers), and a guided session that alternates each exercise's
picture with rest periods and ends with a summary of the workout.
