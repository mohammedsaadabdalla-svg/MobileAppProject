# AI Usage Log — VancoCalc

**Course:** CDE2313 Mobile Application Development  
**Group Members:** Mohamed Hamdan (AIU24102199), Mohammed Saad  
**Academic Session:** 2025/2026, Semester 3  
**Institution:** Albukhary International University

---

## Declaration

This log documents all use of Generative AI tools during the development of VancoCalc in accordance with the course academic integrity policy. All AI-generated content was reviewed, modified, tested, and is understood by the group members.

---

## AI Tool Used

| Tool | Provider | Version Used |
|---|---|---|
| ChatGPT | OpenAI | GPT-4o |

---

## Usage Log

### Entry 1 — Understanding Jetpack Compose Navigation

**Date:** Week 2  
**Purpose:** Learning  
**Prompt (representative):**
> "How does Navigation Compose work in an Android app? How do I pass data between screens?"

**AI Output Summary:** Explained `NavHost`, `composable()`, and route-based navigation. Showed example of a `NavController` being passed into a composable.

**Adopted:** Understood the concept of using a ViewModel shared across screens rather than passing data through route arguments — this shaped our architecture.

**Rejected / Modified:** AI suggested using `navigate()` with string arguments. We chose shared ViewModel state instead, which is cleaner and avoids serialisation issues.

**Reflection:** This helped us understand the difference between route-argument navigation and ViewModel-shared-state navigation. We chose ViewModel because all our screens operate on a single calculation session.

---

### Entry 2 — Cockcroft-Gault Formula Implementation

**Date:** Week 2  
**Purpose:** Understanding pharmacokinetic equations  
**Prompt (representative):**
> "Explain the Cockcroft-Gault equation for creatinine clearance and how to implement it in Kotlin."

**AI Output Summary:** Provided the formula `[(140 - age) × weight] / (SCr × 72)` with the 0.85 female correction factor, and a Kotlin implementation.

**Adopted:** The base formula was used directly. We added CrCl capping at 120 mL/min (from literature) which the AI did not mention.

**Rejected / Modified:** AI used simple total body weight. We modified the implementation to use dosing weight (IBW or ABW) based on the 2020 vancomycin monitoring guidelines.

**Reflection:** AI gave a good starting point but clinical guidelines required additional refinement that we sourced from the primary literature.

---

### Entry 3 — Sawchuk-Zaske Two-Point Method

**Date:** Week 3  
**Purpose:** Understanding and implementing the PRE+POST workflow  
**Prompt (representative):**
> "Explain the Sawchuk-Zaske method for individualising vancomycin pharmacokinetics using two drug levels."

**AI Output Summary:** Described the method for back-calculating patient-specific Ke from two measured concentrations: `Ke = ln(C2/C1) / (t2 - t1)`, and Vd from back-extrapolated Cmax.

**Adopted:** The Ke derivation formula. Implemented as `TDMCalculator.individualizePrePost()`.

**Rejected / Modified:** AI described a simplified version that did not account for the infusion duration offset in the timing. We corrected the timing variables (t_pre = τ − tInf, sampling time after infusion end) based on the original Sawchuk & Zaske (1976) paper.

**Reflection:** AI was useful for grasping the conceptual framework but the clinical implementation details required us to go back to the primary pharmacokinetic literature.

---

### Entry 4 — Kotlin `data class` and `sealed class` Patterns

**Date:** Week 2  
**Purpose:** Learning Android/Kotlin patterns  
**Prompt (representative):**
> "What is a sealed class in Kotlin and when should I use it? Show an example for representing a result state."

**AI Output Summary:** Explained sealed classes as algebraic data types. Showed a `Result` sealed class with `Success` and `Error` subclasses.

**Adopted:** Used the sealed class pattern for `ValidationResult` (`Valid` and `Invalid` subtypes) and `Screen` navigation routes.

**Rejected / Modified:** AI's example used generic `Result<T>`. We adapted it to domain-specific `ValidationResult` with `ErrorSeverity` levels (ERROR vs WARNING).

**Reflection:** This was a direct learning use. The pattern improved our code's readability and made `when` expressions exhaustive across the codebase.

---

### Entry 5 — Material 3 Theming in Jetpack Compose

**Date:** Week 3  
**Purpose:** UI design and implementation  
**Prompt (representative):**
> "How do I implement a Material 3 theme with dynamic colour in Jetpack Compose for Android 12+?"

**AI Output Summary:** Showed how to use `dynamicDarkColorScheme()` and `dynamicLightColorScheme()` with a fallback for older API versions.

**Adopted:** The dynamic colour pattern used in `Theme.kt`.

**Rejected / Modified:** We extended the theme with a custom blue-based medical colour palette for API < 31 devices, rather than relying on the AI's generic seed colour.

**Reflection:** Compose theming documentation is dense; AI clarified the API branching logic quickly. Final colour choices were our own design decisions.

---

### Entry 6 — Debugging: ViewModel State Not Updating

**Date:** Week 4  
**Purpose:** Debugging  
**Prompt (representative):**
> "In Jetpack Compose, my screen is not recomposing when I update a value inside a data class held by ViewModel using mutableStateOf. Why?"

**AI Output Summary:** Explained that Compose only triggers recomposition when the reference changes. Mutating properties inside a data class without `copy()` does not create a new reference.

**Adopted:** We verified we were always using `.copy()` on CalculationInput updates in the ViewModel — this confirmed our approach was already correct.

**Reflection:** Confirmed existing correct implementation. Useful as a diagnostic check.

---

### Entry 7 — Unit Test Structure for Pure Functions

**Date:** Week 4  
**Purpose:** Understanding testing practices  
**Prompt (representative):**
> "How do I write JUnit 4 unit tests for a Kotlin class that has no Android dependencies?"

**AI Output Summary:** Explained `@Test`, `@Before`, and `assertEquals` / `assertTrue` assertions. Showed a basic test class structure.

**Adopted:** Test class structure and `@Before` setup pattern for `TDMCalculatorTest` and `InputValidatorTest`.

**Rejected / Modified:** AI's examples used hardcoded values without pharmacokinetic context. All test cases, assertions, and clinical values were written by us based on the PK equations.

**Reflection:** The structural boilerplate was straightforward to learn from AI. The actual test design — deciding what to test and what the expected values should be — required our own understanding of the calculation logic.

---

## Summary

| Use | Adopted | Rejected/Modified | Learning Value |
|---|---|---|---|
| Navigation Compose pattern | ✅ Concept | Modified architecture choice | High |
| Cockcroft-Gault formula | ✅ Base formula | Added IBW/ABW, cap | Medium |
| Sawchuk-Zaske method | ✅ Ke formula | Corrected timing variables | High |
| Sealed class pattern | ✅ Pattern | Adapted to domain | High |
| Material 3 dynamic colour | ✅ API pattern | Custom colour palette | Medium |
| ViewModel debugging | ✅ Confirmed | — | Low |
| Unit test structure | ✅ Structure | All test logic written by us | Medium |

---

## Reflection

ChatGPT was most useful as an **on-demand reference tool** — replacing time spent searching documentation for API patterns and Kotlin syntax. It significantly accelerated our understanding of Jetpack Compose, which is a relatively new framework with documentation spread across many pages.

However, the clinical and pharmacokinetic content — the calculation formulas, the adjustment factors, the therapeutic targets, the edge case handling — required us to read the primary literature directly. AI outputs on these topics were sometimes simplified or incomplete, and we corrected them by cross-referencing Matzke (1984), Sawchuk & Zaske (1976), and the 2020 ASHP/IDSA/SIDP consensus guidelines.

Every AI-generated code snippet was reviewed, understood, and often rewritten before being incorporated. No complete feature or class was submitted as-is from AI output.

---

*All members of the group reviewed this log and confirm it accurately represents our AI usage.*

**Mohamed Hamdan** (AIU24102199)  
**Mohammed Saad**
