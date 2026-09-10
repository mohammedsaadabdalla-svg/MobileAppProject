# VancoCalc — Architecture & Flow Diagrams

---

## 1. Application Architecture (MVVM)

```
┌──────────────────────────────────────────────────────────────┐
│                         UI Layer                             │
│                   (Jetpack Compose Screens)                  │
│                                                              │
│  HomeScreen ─► PatientInputScreen ─► CalculationInputScreen  │
│       │                                        │             │
│  ExplanationScreen ◄─ ResultScreen ◄─ ReviewScreen           │
└──────────────────────────┬───────────────────────────────────┘
                           │  observes state / calls functions
                           ▼
┌──────────────────────────────────────────────────────────────┐
│                      ViewModel Layer                         │
│                  CalculationViewModel                        │
│                                                              │
│  patientData: PatientData                                    │
│  calculationInput: CalculationInput                          │
│  calculationResult: CalculationResult?                       │
│  validationResult: ValidationResult                          │
└───────────────┬──────────────────────┬───────────────────────┘
                │                      │
                ▼                      ▼
┌──────────────────────┐  ┌──────────────────────────────────┐
│   InputValidator     │  │         TDMCalculator            │
│                      │  │                                  │
│  validate()          │  │  calculateIbw()                  │
│  → ValidationResult  │  │  calculateDosingWeight()         │
│                      │  │  calculateCrCl()                 │
│  ERROR / WARNING     │  │  calculateKe()                   │
│  severity levels     │  │  individualizePrePost()          │
└──────────────────────┘  │  calculate() → CalculationResult │
                          └──────────────────────────────────┘
```

---

## 2. Navigation Flow

```
                    ┌─────────┐
                    │  Home   │
                    └────┬────┘
                         │ onNext
                         ▼
                ┌─────────────────┐
                │  Patient Input  │
                └────────┬────────┘
                         │ onNext (after validate)
                         ▼
              ┌────────────────────────┐
              │   Calculation Input    │
              └───────────┬────────────┘
                          │ onNext
                          ▼
                  ┌───────────────┐
                  │    Review     │◄─────────────────┐
                  └───────┬───────┘                  │
                          │ onCalculate + onNext      │ onBack
                          ▼                          │
                  ┌───────────────┐                  │
                  │    Result     │──────────────────►│
                  └───────┬───────┘
                          │ onExplanation
                          ▼
                  ┌───────────────┐
                  │  Explanation  │
                  └───────────────┘
```

---

## 3. Data Flow

```
User Input (UI)
      │
      ▼
CalculationViewModel.updateXxx()
      │
      ▼
CalculationInput (immutable data class, copied on each update)
      │
      ├──► InputValidator.validate()
      │         └──► ValidationResult (Valid / Invalid with errors)
      │
      └──► TDMCalculator.calculate()
                 │
                 ├── calculateIbw()      → ibw
                 ├── calculateDosingWeight() → dosingWeight
                 ├── calculateCrCl()     → crcl
                 ├── calculateKe()       → ke (population)
                 │   OR individualizePrePost() → ke (patient-specific)
                 ├── calculateHalfLife() → halfLife
                 ├── calculateClearance()→ clearance
                 ├── calculateCmax()     → cmax
                 ├── calculateCmin()     → cmin
                 ├── AUC₂₄ = dailyDose / clearance
                 ├── aucMic = auc24 / mic
                 ├── Dose recommendation (if AUC₂₄ out of range)
                 └── buildExplanation()  → steps list + text
                           │
                           ▼
                    CalculationResult
                           │
                           ▼
                 CalculationViewModel.calculationResult
                           │
                           ▼
                     ResultScreen / ExplanationScreen
```

---

## 4. Package Dependencies

```
ui/screens          ──► viewmodel (CalculationViewModel)
                    ──► data/model (read-only, for display)

viewmodel           ──► data/model
                    ──► engine/TDMCalculator
                    ──► validation/InputValidator

engine/TDMCalculator ──► data/model (pure function, no Android deps)

validation/InputValidator ──► data/model (pure function, no Android deps)

data/model          ── (no dependencies — plain Kotlin data classes)
```

---

## 5. Class Diagram (simplified)

```
PatientData
  + weight: Double
  + height: Double
  + age: Int
  + gender: Gender
  + serumCreatinine: Double

CalculationInput
  + workflowType: WorkflowType
  + patient: PatientData
  + dose: Double
  + interval: Double
  + infusionDuration: Double
  + preDoseConcentration: Double?
  + postDoseConcentration: Double?
  + mic: Double
  + postDoseSamplingTime: Double

CalculationResult
  + ke, halfLife, vd, clearance: Double
  + auc24, aucMic, mic: Double
  + cmax, cmin, crcl: Double
  + ibw, dosingWeight: Double
  + recommendedDose: Double?
  + steps: List<CalculationStep>

TDMCalculator
  + calculate(input): CalculationResult
  + calculateIbw(patient): Double
  + calculateDosingWeight(patient, ibw): Double
  + calculateCrCl(patient, dosingWeight): Double
  - individualizePrePost(...): Pair<Double,Double>

InputValidator
  + validate(input): ValidationResult
  - validatePatient(patient): List<ValidationError>
  - validateDose(input): List<ValidationError>
  - validateConcentrations(input): List<ValidationError>
  - validateSamplingTimes(input): List<ValidationError>
  - validateMic(input): List<ValidationError>
```
