# 💊 VancoCalc — Vancomycin TDM Assistant

> A mobile clinical pharmacokinetics calculator for AUC-guided vancomycin therapeutic drug monitoring

[![Android](https://img.shields.io/badge/Platform-Android%208.0+-brightgreen)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-purple)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-teal)](https://m3.material.io)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow)](LICENCE)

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
| Build | Gradle with Kotlin DSL |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 |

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

**Package layout:**
```
com.example.tdminsight
├── data/model/      PatientData, CalculationInput, CalculationResult, WorkflowType
├── engine/          TDMCalculator (all PK equations)
├── validation/      InputValidator (ERROR + WARNING severity)
├── viewmodel/       CalculationViewModel
└── ui/
    ├── navigation/  Screen routes + NavGraph
    ├── screens/     6 Composable screens
    └── theme/       Colours, Material 3 theme
```

---

## Installation Guide

**Requirements:** Android Studio Hedgehog (2023.1.1)+, JDK 17, Android SDK 35, device/emulator API 26+

```bash
git clone https://github.com/HamdanGitHub/MobileAppProject.git
```

1. Open **Android Studio** → **Open** → select the project folder
2. Wait for Gradle sync
3. Connect a device or start an AVD
4. Press **Run ▶** (`Shift+F10`)

---

## How to Build the Project

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing config)
./gradlew assembleRelease

# Run all unit tests
./gradlew test
```

---

## APK Download

Latest release APK: [`apk/app-release.apk`](apk/app-release.apk)

To install: enable **Install from unknown sources** on your device, then open the APK file.

---

## Screenshots

| Home | Patient Input | Calculation Input |
|---|---|---|
| ![Home](screenshots/home.png) | ![Patient](screenshots/patient_input.png) | ![Calc](screenshots/calc_input.png) |

| Review | Results | Step-by-Step |
|---|---|---|
| ![Review](screenshots/review.png) | ![Results](screenshots/results.png) | ![Steps](screenshots/explanation.png) |

> Screenshots to be added after final build.

---

## GitHub Repository Structure

```
MobileAppProject/
├── README.md                          # This file
├── LICENCE                            # MIT Licence
├── .gitignore
├── app/                               # Android Studio project source
├── gradle/                            # Gradle wrapper
├── screenshots/                       # App screenshots
├── docs/
│   ├── Case_Study_Analysis.md         # Full case study breakdown
│   ├── wireframe/wireframes.md        # ASCII wireframes for all 6 screens
│   └── diagrams/architecture.md      # MVVM, navigation & data flow diagrams
├── apk/
│   └── app-release.apk                # Release APK
├── presentation/
│   ├── Presentation.pptx
│   └── Presentation.pdf
├── ai/
│   └── AI_Usage_Log.md                # AI usage declaration (7 entries)
└── assets/                            # Supporting resources
```

---

## Acknowledgements

- PK equations: Matzke GR et al. (1984); Sawchuk & Zaske (1976)
- CrCl: Cockcroft DW & Gault MH (1976)
- Dosing targets: ASHP/IDSA/SIDP 2020 Vancomycin Monitoring Consensus Guidelines
- Built with [Jetpack Compose](https://developer.android.com/jetpack/compose) and [Material 3](https://m3.material.io)

---

## References

Cockcroft, D. W., & Gault, M. H. (1976). Prediction of creatinine clearance from serum creatinine. *Nephron, 16*(1), 31–41. https://doi.org/10.1159/000180580

Matzke, G. R., McGory, R. W., Halstenson, C. E., & Keane, W. F. (1984). Pharmacokinetics of vancomycin in patients with various degrees of renal function. *Antimicrobial Agents and Chemotherapy, 25*(4), 433–437.

Rybak, M. J., Le, J., Lodise, T. P., Levine, D. P., Bradley, J. S., Liu, C., Mueller, B. A., Pai, M. P., Wong-Beringer, A., Rotschafer, J. C., Rodvold, K. A., Maples, H. D., & Lomaestro, B. M. (2020). Therapeutic monitoring of vancomycin for serious methicillin-resistant *Staphylococcus aureus* infections: A revised consensus guideline and review. *American Journal of Health-System Pharmacy, 77*(11), 835–864. https://doi.org/10.1093/ajhp/zxaa036

Sawchuk, R. J., & Zaske, D. E. (1976). Pharmacokinetics of dosing regimens which utilize multiple intravenous infusions: Gentamicin in burn patients. *Journal of Pharmacokinetics and Biopharmaceutics, 4*(2), 183–195.

---

> ⚠️ **Disclaimer:** VancoCalc is an academic prototype developed for CDE2313. It must not be used for clinical decision-making without review by a qualified healthcare professional.
