# Case Study Analysis — VancoCalc

**Course:** CDE2313 Mobile Application Development  
**Group Members:** Mohamed Hamdan (AIU24102199), Mohammed Saad  
**Lecturer:** Ts Mohd Zulkifli Mohd Zaki  
**Institution:** Albukhary International University

---

## 1. Background

Vancomycin is a glycopeptide antibiotic used as first-line therapy against serious gram-positive infections including methicillin-resistant *Staphylococcus aureus* (MRSA), *Enterococcus* spp., and coagulase-negative staphylococci. Because of its concentration-independent pharmacodynamics, efficacy is correlated with the ratio of the 24-hour area under the concentration–time curve to the minimum inhibitory concentration (AUC₂₄:MIC), rather than peak concentration.

Vancomycin has a narrow therapeutic index: sub-therapeutic exposure leads to treatment failure and promotes resistance, while supratherapeutic exposure is associated with nephrotoxicity and ototoxicity. The 2020 ASHP/IDSA/SIDP consensus guidelines therefore recommend AUC-guided monitoring with a target AUC₂₄ of **400–600 mg·h/L** (assuming MIC ≤ 1 mg/L).

---

## 2. Current Challenges

| Challenge | Impact |
|---|---|
| Manual calculation using paper or spreadsheets | Error-prone and time-consuming at point of care |
| No mobile tool for bedside TDM | Pharmacists must return to a workstation to perform calculations |
| Population PK used when two levels available | Missed opportunity for patient-specific dose individualisation |
| Dose adjustment is manual and subjective | Inconsistent dosing decisions across clinicians |
| No step-by-step audit trail | Difficult to review or teach the calculation logic |

---

## 3. Target Users

- **Clinical Pharmacists** — primary users performing vancomycin TDM
- **Infectious Disease Physicians** — reviewing dosing adequacy
- **Medical/Pharmacy Students** — learning TDM calculations

---

## 4. Functional Requirements Analysis

### Mandatory Requirements (all implemented ✅)

| ID | Requirement | Implementation |
|---|---|---|
| FR-01 | Collect patient demographics (weight, height, age, gender, SCr) | `PatientInputScreen` |
| FR-02 | Calculate Creatinine Clearance using Cockcroft-Gault | `TDMCalculator.calculateCrCl()` |
| FR-03 | Calculate population-based PK parameters (Ke, Vd, t½, Cl) | `TDMCalculator` |
| FR-04 | Support Pre-Dose workflow using measured trough | `WorkflowType.PRE` |
| FR-05 | Support Post-Dose workflow using post-infusion level | `WorkflowType.POST` |
| FR-06 | Support Pre+Post workflow with two measured levels | `WorkflowType.PRE_POST` |
| FR-07 | Calculate AUC₂₄ and compare to 400–600 mg·h/L target | `ResultScreen` + `TDMCalculator` |
| FR-08 | Display step-by-step calculation explanation | `ExplanationScreen` |
| FR-09 | Validate all user inputs before calculation | `InputValidator` |
| FR-10 | Allow user to start a new calculation (reset) | ViewModel `reset()` |

### Enhancement Requirements (implemented ✅)

| ID | Requirement | Implementation |
|---|---|---|
| ER-01 | IBW / ABW dosing weight for obese patients | `TDMCalculator.calculateDosingWeight()` |
| ER-02 | User-entered MIC for AUC:MIC calculation | `CalculationInput.mic` field + UI |
| ER-03 | Two-point Sawchuk-Zaske PK individualisation (Pre+Post) | `TDMCalculator.individualizePrePost()` |
| ER-04 | Automated dose recommendation to hit AUC target | `ResultScreen` recommendation card |
| ER-05 | Inline field-level validation error messages | `PatientInputScreen`, `CalculationInputScreen` |

---

## 5. Non-Functional Requirements

| Requirement | How Met |
|---|---|
| Usability | Material 3 design system, consistent navigation, scrollable forms |
| Performance | All calculations are synchronous pure functions; sub-millisecond results |
| Reliability | Input validation prevents invalid calculations from running |
| Maintainability | MVVM architecture, separation of concerns across packages |
| Compatibility | Min SDK 26 (Android 8.0), targets 98%+ of active Android devices |
| Accessibility | Sufficient colour contrast per WCAG 2.1; content descriptions on icons |

---

## 6. Business Rules

- AUC₂₄ target range: **400–600 mg·h/L**
- AUC:MIC target: **≥ 400** (for susceptible organisms with MIC ≤ 1 mg/L)
- Vancomycin trough target (legacy reference): **15–20 mg/L**
- CrCl capped at 120 mL/min for Ke estimation (prevents overestimation in hyperfiltrators)
- IBW calculated using Devine formula; ABW used when TBW > 1.2 × IBW
- Dosing weight used for both CrCl (Cockcroft-Gault) and Vd estimation
- Sawchuk-Zaske requires post-dose level **higher** than pre-dose level; falls back to population PK if not met
- Dose recommendations rounded to nearest 250 mg increment

---

## 7. System Architecture Decision

We chose **MVVM with Jetpack Compose** because:
- Compose reduces boilerplate compared to XML layouts and makes UI state management explicit
- ViewModel cleanly separates calculation logic from the UI lifecycle
- Navigation Compose provides type-safe, testable route definitions
- The pure-function design of `TDMCalculator` enables straightforward JUnit unit testing without Android instrumentation

---

## 8. Key Design Decisions

**Why separate `TDMCalculator` from `CalculationViewModel`?**  
The calculator contains no Android dependencies, making it fully unit-testable with plain JUnit. The ViewModel only handles state bridging between the UI and the calculator.

**Why inline validation on both PatientInputScreen and CalculationInputScreen?**  
Showing errors only on the Review screen (the original design) delayed user feedback. Inline validation provides immediate guidance, reducing input errors before the review step.

**Why IBW/ABW for Vd estimation?**  
Vancomycin distributes into lean body mass. Using total body weight in obese patients overestimates Vd and produces inaccurate Ke and AUC values. ABW = IBW + 0.4 × (TBW − IBW) is the accepted correction factor for vancomycin.

**Why a dose recommendation feature?**  
AUC-guided TDM is only useful if the clinician can act on the result. The recommendation feature closes this loop by suggesting a dose rounded to a practical increment, reducing the mental overhead of manual dose adjustment.
