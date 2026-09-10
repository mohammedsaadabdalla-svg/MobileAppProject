# VancoCalc — Presentation Outline
## CDE2313 Mobile Application Development — Group Project Demo

**Group:** Mohamed Hamdan (AIU24102199), Mohammed Saad  
**Duration:** 10–15 minutes

---

## Slide 1 — Title Slide
- App name: **VancoCalc — Vancomycin TDM Assistant**
- Course: CDE2313, Semester 3, 2025/2026
- Group members and student IDs
- Albukhary International University logo

---

## Slide 2 — Problem Statement (2 min)
- What is vancomycin and why TDM matters
- The challenge: manual calculations are slow and error-prone
- The 2020 AUC-guided monitoring shift (target 400–600 mg·h/L)
- Solution: a mobile calculator that fits in a pharmacist's pocket

---

## Slide 3 — App Overview & Features (2 min)
- App name, icon, and branding
- Three supported workflows: Pre-Dose, Post-Dose, Pre+Post
- Key differentiators: IBW/ABW, Sawchuk-Zaske, MIC input, dose recommendation

---

## Slide 4 — Architecture & Tech Stack (2 min)
- MVVM architecture diagram (from docs/diagrams/)
- Technology stack table
- Package structure overview
- Why Jetpack Compose + ViewModel

---

## Slide 5 — Live Demo (5–6 min)
Walk through a complete calculation scenario:
1. Open app → Home Screen
2. Enter patient: Male, 70 kg, 175 cm, age 45, SCr 1.0
3. Select Pre+Post workflow, dose 1000 mg q12h, 1h infusion, MIC 1.0
4. Enter trough 5.0 mg/L, post-dose 30 mg/L at 1h after infusion
5. Review screen → Calculate
6. Show Result screen: AUC₂₄ status, dose recommendation
7. Show Explanation screen: step-by-step with Sawchuk-Zaske steps

---

## Slide 6 — Testing & Validation (1 min)
- InputValidatorTest: 20 test cases covering all ERROR/WARNING paths
- TDMCalculatorTest: 18 test cases for all PK equations and workflows
- Functional testing: all 3 workflows manually verified against reference calculations

---

## Slide 7 — Challenges & Learnings (1 min)
- Sawchuk-Zaske timing variables required primary literature review
- IBW/ABW implementation changed CrCl results significantly
- Jetpack Compose state management learning curve

---

## Slide 8 — Responsible AI Use (1 min)
- ChatGPT used for learning Compose patterns, understanding PK concepts, and debugging
- All clinical content verified against primary pharmacokinetic literature
- AI Usage Log submitted with 7 detailed entries

---

## Slide 9 — Conclusion & Q&A
- App successfully implements all mandatory and enhancement requirements
- Repository: https://github.com/HamdanGitHub/MobileAppProject
- Open for technical questions
