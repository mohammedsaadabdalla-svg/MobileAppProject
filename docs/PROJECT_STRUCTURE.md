# Project Structure (Factual Overview)

This document describes the **actual files and folders present in this repository snapshot** (`mohammedsaadabdalla-svg/MobileAppProject`, default branch `master`). It is intended as a quick orientation for reviewers and developers.

## Top-level layout

| Path | Type | Notes |
|---|---|---|
| `app/` | Android app module | Main application source and resources (Kotlin + Jetpack Compose). |
| `ai/` | Documentation/support folder | Contains `AI_Usage_Log.md` (AI usage declaration/log). |
| `assets/` | Support folder | Contains `assets/README.md` (notes about supporting resources). |
| `docs/` | Documentation folder | Case study, diagrams, wireframes, and this structure overview. |
| `screenshots/` | Images | Project screenshots (`Project ss1.png` to `Project ss5.png`) and `screenshots/README.md`. |
| `gradle/` | Gradle wrapper support | Wrapper JAR/properties and related wrapper config. |
| `.idea/` | IDE metadata | Android Studio/IntelliJ project settings committed in this repository. |
| `build.gradle.kts` | Gradle config | Root Gradle build script (AGP/Kotlin plugin versions). |
| `settings.gradle.kts` | Gradle config | Root project name (`CalculatorApp`) and included module (`:app`). |
| `gradle.properties` | Gradle config | Gradle/JVM/Android project properties. |
| `gradlew.bat` | Gradle wrapper script | Windows wrapper launcher (Unix `gradlew` script is not present in this snapshot). |
| `.gitignore` | Git config | Ignore rules for local/IDE/build artifacts. |
| `LICENCE` | License | MIT License text (existing license file; kept as-is). |
| `README.md` | Documentation | Project overview, status, requirements, and build instructions. |

## Android app module (`app/`)

- `app/build.gradle.kts` — Android app module Gradle config.
  - Namespace / application ID: `com.example.tdminsight`
  - Min SDK: 26
  - Target/Compile SDK: 35
  - Kotlin/JVM target: 17
  - Jetpack Compose enabled
- `app/proguard-rules.pro` — ProGuard/R8 rules file.
- `app/src/main/AndroidManifest.xml` — Android manifest.
- `app/src/main/res/` — Android resources (launcher icons, colors, strings, themes).

## Kotlin source (`app/src/main/java/com/example/tdminsight/`)

The app code is organized by package (MVVM-style separation):

- `MainActivity.kt` — Android activity entry point.
- `data/model/`
  - `PatientData.kt`
  - `CalculationInput.kt`
  - `CalculationResult.kt`
  - `WorkflowType.kt`
- `engine/`
  - `TDMCalculator.kt` — PK/calculation logic (pure calculation functions).
- `validation/`
  - `InputValidator.kt` — input validation rules/results.
- `viewmodel/`
  - `CalculationViewModel.kt` — UI state and calculation orchestration.
- `ui/navigation/`
  - `Screen.kt` — screen route definitions.
  - `NavGraph.kt` — Compose navigation graph.
- `ui/screens/` — Compose UI screens:
  - `HomeScreen.kt`
  - `PatientInputScreen.kt`
  - `CalculationInputScreen.kt`
  - `ReviewScreen.kt`
  - `ResultScreen.kt`
  - `ExplanationScreen.kt`
- `ui/theme/`
  - `Color.kt`
  - `Theme.kt`

## Documentation and support files

- `docs/Case_Study_Analysis.md` — case study/background/requirements/design decisions.
- `docs/diagrams/architecture.md` — architecture, navigation, and data-flow diagrams (text/ASCII).
- `docs/wireframe/wireframes.md` — screen wireframes (text/ASCII).
- `ai/AI_Usage_Log.md` — AI usage log/declaration for the course.
- `assets/README.md` — placeholder/notes for supporting assets.
- `screenshots/README.md` — screenshots folder note.
- `screenshots/Project ss1.png` ... `Project ss5.png` — project screenshots.

## Build / tooling notes (from repo contents)

- Gradle Kotlin DSL is used (`*.gradle.kts`).
- Root plugin versions declared in `build.gradle.kts`: Android Gradle Plugin `8.7.3`, Kotlin `2.0.21`.
- Gradle wrapper properties are present under `gradle/wrapper/`.
- This snapshot includes `gradlew.bat` but no Unix `gradlew` shell script file.

## What is not present in this snapshot

- No committed `apk/` directory or prebuilt release APK.
- No committed `presentation/` directory/slides.
- No GitHub Actions workflow (`.github/workflows/`) files.
