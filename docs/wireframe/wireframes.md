# VancoCalc — UI Wireframes

These wireframes describe the layout and content of each screen. Actual rendered screenshots are in the `screenshots/` folder.

---

## Screen 1 — Home Screen

```
┌─────────────────────────────────┐
│  VancoCalc                 [≡]  │  ← TopAppBar (primary blue)
├─────────────────────────────────┤
│                                 │
│           [ ♥ ICON ]            │  ← Circular icon container
│                                 │
│         VancoCalc               │  ← headline, primary colour
│   Vancomycin TDM Assistant      │  ← subtitle, secondary
│                                 │
│  Patient-specific PK calcula-   │
│  tions for AUC-guided           │
│  vancomycin monitoring          │
│                                 │
│  [Pre-Dose] [Post-Dose] [Pre+Post] │  ← Surface chips
│                                 │
│  ┌─────────────────────────┐    │
│  │  ♥  Start New Calculation│    │  ← Filled button (full width)
│  └─────────────────────────┘    │
│                                 │
│  ⚠ Academic prototype — not    │
│    for clinical use             │
└─────────────────────────────────┘
```

---

## Screen 2 — Patient Information

```
┌─────────────────────────────────┐
│  ← Patient Information          │  ← TopAppBar with back arrow
├─────────────────────────────────┤
│  Enter patient demographics     │  ← subtitle text
│                                 │
│  ┌─── Weight (kg) ───────────┐  │
│  │  70.0                     │  │  ← OutlinedTextField
│  └───────────────────────────┘  │
│                                 │
│  ┌─── Height (cm) ───────────┐  │
│  │  175                      │  │
│  └───────────────────────────┘  │
│                                 │
│  ┌─── Age (years) ───────────┐  │
│  │  45                       │  │
│  └───────────────────────────┘  │
│                                 │
│  ┌─── Serum Creatinine ──────┐  │
│  │  1.0 mg/dL                │  │
│  └───────────────────────────┘  │
│                                 │
│  Gender                         │
│  [● Male]  [  Female  ]         │  ← FilterChip group
│                                 │
│  ┌─────────────────────────┐    │
│  │         Next            │    │  ← Filled button (enabled when valid)
│  └─────────────────────────┘    │
└─────────────────────────────────┘
```

---

## Screen 3 — Calculation Inputs

```
┌─────────────────────────────────┐
│  ← Calculation Inputs           │
├─────────────────────────────────┤
│  Select workflow and enter      │
│  dosing information             │
│                                 │
│  Workflow Type                  │
│  [● Pre-Dose] [Post-Dose] [Pre+Post] │
│  ─────────────────────────────  │
│  ┌─── Dose (mg) ─────────────┐  │
│  │  1000                     │  │
│  └───────────────────────────┘  │
│  ┌─── Dosing Interval (hr) ──┐  │
│  │  12                       │  │
│  └───────────────────────────┘  │
│  ┌─── Infusion Duration ─────┐  │
│  │  1                        │  │
│  └───────────────────────────┘  │
│  ┌─── MIC (mg/L) ────────────┐  │
│  │  1.0   Default: 1 mg/L    │  │
│  └───────────────────────────┘  │
│  ─────────────────────────────  │
│  Drug Level Measurements        │
│  [PRE only visible when needed] │
│  ┌─── Pre-dose Trough ───────┐  │
│  │  8.0 mg/L                 │  │
│  └───────────────────────────┘  │
│  ┌─────────────────────────┐    │
│  │     Review Inputs       │    │
│  └─────────────────────────┘    │
└─────────────────────────────────┘
```

---

## Screen 4 — Review Inputs

```
┌─────────────────────────────────┐
│  ← Review Inputs                │
├─────────────────────────────────┤
│  ┌─────────────────────────┐    │
│  │ Patient                 │    │  ← SurfaceVariant Card
│  │ Weight: 70 kg           │    │
│  │ Height: 175 cm          │    │
│  │ Age: 45 years           │    │
│  │ Gender: Male            │    │
│  │ SCr: 1.0 mg/dL          │    │
│  └─────────────────────────┘    │
│  ┌─────────────────────────┐    │
│  │ Calculation             │    │
│  │ Workflow: Pre-Dose      │    │
│  │ Dose: 1000 mg           │    │
│  │ Interval: 12 hr         │    │
│  │ Infusion: 1 hr          │    │
│  │ MIC: 1.0 mg/L           │    │
│  │ Pre-dose: 8.0 mg/L      │    │
│  └─────────────────────────┘    │
│                                 │
│  [Error card shown if invalid]  │  ← ErrorContainer Card
│                                 │
│  ┌─────────────────────────┐    │
│  │       Calculate         │    │  ← Enabled only when Valid
│  └─────────────────────────┘    │
└─────────────────────────────────┘
```

---

## Screen 5 — Results

```
┌─────────────────────────────────┐
│  ← Results                      │
├─────────────────────────────────┤
│  ┌─ ✓ AUC₂₄ Within Target ───┐  │  ← Green PrimaryContainer card
│  │  Target: 400–600 mg·h/L   │  │
│  └─────────────────────────────┘  │
│                                 │
│  [Dose Recommendation card]     │  ← TertiaryContainer (if needed)
│  Suggested: 1250mg q12h         │
│                                 │
│  ┌─ Pharmacokinetic Parameters ┐ │  ← Card
│  │ IBW            68.5 kg      │ │
│  │ Dosing Weight  70.0 kg      │ │
│  │ CrCl           92.4 mL/min  │ │
│  │ Ke             0.000811 hr⁻¹│ │
│  │ t½             8.54 hr      │ │
│  │ Vd             49.0 L       │ │
│  │ Cl             3.97 L/hr    │ │
│  └─────────────────────────────┘ │
│  ┌─ Efficacy Parameters ───────┐ │
│  │ AUC₂₄     502.4 mg·h/L     │ │
│  │ MIC        1.0 mg/L         │ │
│  │ AUC:MIC    502.4 ✓          │ │
│  │ Cmax       38.2 mg/L        │ │
│  │ Cmin        8.0 mg/L        │ │
│  └─────────────────────────────┘ │
│  ┌─────────────────────────┐    │
│  │  View Step-by-Step      │    │  ← Secondary button
│  └─────────────────────────┘    │
│  ┌─────────────────────────┐    │
│  │    New Calculation      │    │  ← Outlined button
│  └─────────────────────────┘    │
└─────────────────────────────────┘
```

---

## Screen 6 — Step-by-Step Explanation

```
┌─────────────────────────────────┐
│  ← Calculation Explanation      │
├─────────────────────────────────┤
│  ┌─ Step 1: Dosing Weight ────┐  │  ← Card per step
│  │ Formula: IBW + 0.4(TBW-IBW)│  │
│  │ Inputs:                    │  │
│  │   TBW: 70 kg               │  │
│  │   IBW: 68.5 kg             │  │
│  │ ──────────────────────     │  │
│  │ Result: 70.0 kg            │  │
│  └────────────────────────────┘  │
│  ┌─ Step 2: CrCl ────────────┐  │
│  │  ...                      │  │
│  └────────────────────────────┘  │
│       ... (one card per step)    │
│                                 │
│  ┌─ Therapeutic Targets ─────┐  │  ← TertiaryContainer Card
│  │ AUC₂₄: 400–600 mg·h/L    │  │
│  │ AUC:MIC: ≥ 400            │  │
│  │ Trough: 15–20 mg/L        │  │
│  └────────────────────────────┘  │
└─────────────────────────────────┘
```
