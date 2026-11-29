# NPNG (No Pain No Gain) – Project documentation

Start here. This folder contains everything needed to take over the project.

| File | Content |
|---|---|
| [PROJECT.md](PROJECT.md) | Vision, scope, requirements, current status, roadmap |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Code structure, data flow, navigation, state handling |
| [TECH_DECISIONS.md](TECH_DECISIONS.md) | Why each technology/choice was made, and known caveats |
| [DEVELOPMENT.md](DEVELOPMENT.md) | Environment setup, build, run on phone, test, troubleshooting |
| [exercises.txt](exercises.txt) | Plain-text list of the 30 exercises and their IDs |

Quick start (Linux, phone connected with USB debugging enabled):

```bash
export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64   # any JDK >= 17 works
./gradlew installDebug
```
