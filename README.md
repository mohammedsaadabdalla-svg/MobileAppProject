# 💊 VancoCalc — Vancomycin TDM Assistant

> A mobile clinical pharmacokinetics calculator for AUC-guided vancomycin therapeutic drug monitoring

[![Android](https://img.shields.io/badge/Platform-Android%208.0+-brightgreen)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-purple)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-teal)](https://m3.material.io)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow)](LICENCE)

---

## Project Status

This repository is a **student course project** (academic prototype) for CDE2313 Mobile Application Development (Albukhary International University, 2025/2026 Semester 3). It contains an Android Studio/Gradle project implementing the VancoCalc concept described below.

- **Status:** Course project / prototype (not for clinical use)
- **Default branch:** `master`
- **Repository:** [mohammedsaadabdalla-svg/MobileAppProject](https://github.com/mohammedsaadabdalla-svg/MobileAppProject)
- **License:** MIT (see [`LICENCE`](LICENCE))

The repository includes the Android app source (`app/`), project documentation (`docs/`), AI usage log (`ai/`), supporting assets (`assets/`), and project screenshots (`screenshots/`). No release APK or presentation slide deck is committed in this repository snapshot.

## Related repository

This repository and [mohammedsaadabdalla-svg/TDM-Insight](https://github.com/mohammedsaadabdalla-svg/TDM-Insight) are related **vancomycin/TDM CDE2313 student-app** repositories, but they are **separate snapshots/codebases** (not a merged history).

- **MobileAppProject** (this repository, default branch `master`) is the more complete app snapshot: it includes the Android app plus `docs/` materials, a `screenshots/` folder, and an `ai/` module/log.
- **TDM-Insight** is another snapshot of the same project line and currently tracks some local/build/IDE files as-is (for example `.gradle/`, `build/`, and `local.properties`).

*Documentation recommendation (non-destructive):* keep both repositories, but treat **MobileAppProject** as the fuller submission snapshot unless you decide otherwise. This README does not merge, delete, or replace either codebase.

---

## Course Information

| Field | Details |
|---|---|
| Course Code | CDE2313 |
| Course Title | Mobile Application Development |
| Programme | Bachelor in Data Science |
| Academic Session | 2025/2026 |
| Semester | 3 |
| Lecturer | Ts Mohd Zulkifli Mohd Zaki |
| Institution | Albukhary International University |

---

## Group Members

| Student Name | Student ID | GitHub |
|---|---|---|
| Mohamed Hamdan | AIU24102199 | [@HamdanGitHub](https://github.com/HamdanGitHub) |
| Mohammed Saad | — | — |

---

## Case Study — Problem Overview

Vancomycin has a narrow therapeutic index. The 2020 ASHP/IDSA/SIDP consensus guidelines recommend **AUC-guided monitoring** targeting AUC₂₄ of **400–600 mg·h/L**, replacing legacy trough-only monitoring. Clinical pharmacists currently perform these calculations manually using paper or desktop spreadsheets — time-consuming, error-prone, and inaccessible at the point of care.

### Implemented Solution

VancoCalc is a guided multi-step Android calculator supporting three clinical workflows:

| Workflow | Method | Levels Needed |
|---|---|---|
| Pre-Dose | Population PK + measured trough | Trough only |
| Post-Dose | Back-calculation from post-infusion level | Post-dose level + sampling time |
| Pre + Post | Two-point Sawchuk-Zaske individualisation | Trough + post-dose + sampling time |

For full case-study context, see [`docs/Case_Study_Analysis.md`](docs/Case_Study_Analysis.md).

---

## Key Implemented Features

- 🏥 **Three TDM workflows** — Pre-Dose, Post-Dose, Pre+Post (Sawchuk-Zaske)
- ⚖️ **IBW / ABW dosing weight** — adjusted body weight for obese patients (TBW > 1.2 × IBW)
- 🧮 **Cockcroft-Gault CrCl** with gender correction and obesity adjustment
- 📈 **Two-point Sawchuk-Zaske** — back-calculates patient-specific Ke and Vd from two measured levels
- 🎯 **AUC₂₄ assessment** — colour-coded target status card (400–600 mg·h/L)
- 💊 **AUC:MIC ratio** — user-entered MIC for accurate ratio calculation
- 📋 **Dose recommendation engine** — suggests rounded dose (nearest 250 mg) when AUC₂₄ is out of range
- 🔍 **Step-by-step explanation** — every formula, input value, and intermediate result displayed
- ✅ **Inline field-level validation** — real-time error feedback on every input screen
- 🌙 **Dark / light theme** with Material 3 dynamic colour on Android 12+

---

## Technology Stack and Application Architecture

### Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| State | ViewModel + `mutableStateOf` |
| Testing | JUnit 4 |
| Build | Gradle with Kotlin DSL (`.gradle.kts`) |
| Android Gradle Plugin | 8.7.3 |
| Kotlin | 2.0.21 |
| Min SDK | 26 (Android 8.0) |
| Target / Compile SDK | 35 |
| Java / JVM target | 17 |

### Architecture — MVVM

```
UI Screens (Compose)
      │  user events
      ▼
CalculationViewModel          ← holds all session state
      │
      ├──► InputValidator     ← validates input, returns errors
      │
      └──► TDMCalculator      ← pure PK math, no Android deps
                │
                ▼
         CalculationResult    ← displayed in ResultScreen / ExplanationScreen
```

**Package layout (actual source):**
```
com.example.tdminsight
├── MainActivity.kt
├── data/model/      PatientData, CalculationInput, CalculationResult, WorkflowType
├── engine/          TDMCalculator (all PK equations)
├── validation/      InputValidator (ERROR + WARNING severity)
├── viewmodel/       CalculationViewModel
└── ui/
    ├── navigation/  Screen routes + NavGraph
    ├── screens/     6 Composable screens
    │                HomeScreen, PatientInputScreen, CalculationInputScreen,
    │                ReviewScreen, ResultScreen, ExplanationScreen
    └── theme/       Color.kt, Theme.kt (Material 3)
```

For architecture and navigation diagrams, see [`docs/diagrams/architecture.md`](docs/diagrams/architecture.md) and [`docs/wireframe/wireframes.md`](docs/wireframe/wireframes.md).

---

## Repository Structure (top-level)

The main folders/files in this repository are:

- `app/` — Android application module (source, resources, manifest, Gradle config)
- `ai/` — AI usage declaration/log (`AI_Usage_Log.md`)
- `assets/` — supporting resources/notes (see `assets/README.md`)
- `docs/` — case study, wireframes, architecture diagrams, and project structure doc (see [`docs/README.md`](docs/README.md) for an index)
- `screenshots/` — project screenshots (PNG files)
- `gradle/` — Gradle wrapper files
- `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradlew.bat` — Gradle project configuration
- `.idea/` — Android Studio/IDE project metadata committed in this repository
- `LICENCE` — MIT license text
- `README.md` — this file

For a detailed factual overview, see [`docs/PROJECT_STRUCTURE.md`](docs/PROJECT_STRUCTURE.md).

---

## Installation Guide / Requirements

**Requirements (for local build/open):**
- Android Studio (Hedgehog 2023.1.1+ recommended; any recent version with AGP 8.7.x support should work)
- JDK 17
- Android SDK Platform 35 (compile/target SDK 35)
- An Android device or emulator with API 26+ (Android 8.0+)

**Get the project:**

```bash
git clone https://github.com/mohammedsaadabdalla-svg/MobileAppProject.git
cd MobileAppProject
```

**Open and run in Android Studio:**
1. Open **Android Studio** → **Open** → select the cloned project folder (`MobileAppProject`)
2. Let Gradle sync complete (Android Studio will download required dependencies)
3. Connect a physical device (USB debugging enabled) or start an AVD (API 26+)
4. Select the `app` run configuration and press **Run ▶** (`Shift+F10` on Windows/Linux; Run button in Android Studio)

---

## How to Build the Project

From the project root (using the Gradle wrapper):

```bash
# Windows
gradlew.bat assembleDebug
gradlew.bat assembleRelease
gradlew.bat test

# macOS/Linux (if a Unix `gradlew` script is present in your environment)
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew test
```

Notes:
- This repository snapshot includes `gradlew.bat` and `gradle/wrapper/` files, but it does **not** include a Unix `gradlew` shell script. On macOS/Linux, you can run the build from Android Studio (recommended) or use a locally installed Gradle / generate a wrapper script if needed.
- The project uses the Gradle wrapper properties (`gradle/wrapper/gradle-wrapper.properties`) and Android Gradle Plugin 8.7.3 / Kotlin 2.0.21 as configured in the Gradle files.
- Release builds require a signing configuration for a distributable release APK.

---

## APK Download

No prebuilt release APK is committed in this repository snapshot. To produce one locally, build with Gradle (see above) and use the generated APK from the app build outputs (for debug builds, typically under `app/build/outputs/apk/debug/`).

---

## Screenshots

Project screenshots stored in [`screenshots/`](screenshots/) (actual repository files):

| Screenshot 1 | Screenshot 2 |
|---|---|
| ![Project screenshot 1](screenshots/Project%20ss1.png) | ![Project screenshot 2](screenshots/Project%20ss2.png) |

| Screenshot 3 | Screenshot 4 |
|---|---|
| ![Project screenshot 3](screenshots/Project%20ss3.png) | ![Project screenshot 4](screenshots/Project%20ss4.png) |

| Screenshot 5 | |
|---|---|
| ![Project screenshot 5](screenshots/Project%20ss5.png) | |

> These screenshots are included in the repository to document the app UI/state at the time of the project snapshot.

---

## GitHub Repository Structure

```
MobileAppProject/
├── README.md                          # Project overview and build instructions
├── LICENCE                            # MIT License (existing license file)
├── .gitignore
├── app/                               # Android Studio app module source
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/tdminsight/   # Kotlin source (UI, ViewModel, engine, validation)
│       └── res/                       # Android resources (drawable/mipmap/values)
├── gradle/                            # Gradle wrapper files
├── build.gradle.kts                   # Root Gradle config (AGP/Kotlin plugin versions)
├── settings.gradle.kts                # Gradle settings (root project name, modules)
├── gradle.properties
├── gradlew.bat                        # Gradle wrapper script (Windows)
├── docs/
│   ├── PROJECT_STRUCTURE.md           # Factual repository structure overview
│   ├── Case_Study_Analysis.md         # Full case study breakdown
│   ├── wireframe/wireframes.md        # ASCII wireframes for screens
│   └── diagrams/architecture.md       # MVVM, navigation & data flow diagrams
├── screenshots/                       # Project screenshots (Project ss1-ss5.png)
├── ai/
│   └── AI_Usage_Log.md                # AI usage declaration/log
├── assets/
│   └── README.md                      # Notes for supporting resources
└── .idea/                             # IDE project metadata (committed in this repo)
```

---

## Acknowledgements

- PK equations: Matzke GR et al. (1984); Sawchuk & Zaske (1976)
- CrCl: Cockcroft DW & Gault MH (1976)
- Dosing targets: ASHP/IDSA/SIDP 2020 Vancomycin Monitoring Consensus Guidelines
- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose) and [Material 3](https://m3.material.io)

---

## References

- Rybak MJ, Le J, Lodise TP, et al. *Therapeutic Monitoring of Vancomycin for Serious MRSA Infections: A Revised Consensus Guideline.* Am J Health-Syst Pharm. 2020;77(11):835–864.
- Cockcroft DW, Gault MH. *Prediction of creatinine clearance from serum creatinine.* Nephron. 1976;16(1):31–41.
- Matzke GR, McGory RW, Halstenson CE, Keane WF. *Pharmacokinetics of vancomycin in patients with various degrees of renal function.* Antimicrob Agents Chemother. 1984;25(4):433–437.
- Sawchuk RJ, Zaske DE. *Pharmacokinetics of dosing regimens which utilize multiple intravenous infusions.* J Pharmacokinet Biopharm. 1976;4(2):183–195.
