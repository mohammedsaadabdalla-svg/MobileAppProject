package com.example.tdminsight.engine

import com.example.tdminsight.data.model.*
import kotlin.math.*

class TDMCalculator {

    fun calculate(input: CalculationInput): CalculationResult {
        val steps = mutableListOf<CalculationStep>()

        // --- Ideal Body Weight & dosing weight ---
        val ibw = calculateIbw(input.patient)
        val dosingWeight = calculateDosingWeight(input.patient, ibw)
        steps.add(ibwStep(input.patient, ibw, dosingWeight))

        // --- CrCl using dosing weight ---
        val crcl = calculateCrCl(input.patient, dosingWeight)
        steps.add(crClStep(input.patient, dosingWeight, crcl))

        // --- Population PK (used as fallback / single-level workflows) ---
        val kePopulation = calculateKe(crcl)
        val vdPopulation = dosingWeight * 0.7

        // --- Workflow-specific PK individualization ---
        val ke: Double
        val vd: Double

        when (input.workflowType) {
            WorkflowType.PRE_POST -> {
                // Two-point Sawchuk-Zaske: back-calculate Ke and Vd from two measured levels
                val result = individualizePrePost(input, vdPopulation, kePopulation, steps)
                ke = result.first
                vd = result.second
            }
            else -> {
                ke = kePopulation
                vd = vdPopulation
                steps.add(keStep(crcl, ke))
                steps.add(vdStep(dosingWeight, vd))
            }
        }

        val halfLife = calculateHalfLife(ke)
        val clearance = calculateClearance(ke, vd)
        steps.add(halfLifeStep(ke, halfLife))
        steps.add(clearanceStep(ke, vd, clearance))

        // --- Peak and Trough ---
        val cmax: Double
        val cmin: Double
        when (input.workflowType) {
            WorkflowType.PRE -> {
                cmin = input.preDoseConcentration ?: 0.0
                cmax = calculateCmax(input.dose, input.infusionDuration, vd, ke)
                steps.add(concentrationStep("Measured Trough (Cmin)", cmin, "mg/L"))
                steps.add(CalculationStep(
                    label = "Estimated Peak (Cmax)",
                    formula = "(D / (tInf × Vd × Ke)) × (1 − e^(−Ke × tInf))",
                    inputValues = mapOf(
                        "Dose" to "${input.dose} mg",
                        "tInf" to "${input.infusionDuration} hr",
                        "Vd" to "${String.format("%.2f", vd)} L",
                        "Ke" to "${String.format("%.6f", ke)} hr⁻¹"
                    ),
                    outputValue = String.format("%.2f", cmax),
                    unit = "mg/L"
                ))
            }
            WorkflowType.POST -> {
                val postConc = input.postDoseConcentration ?: 0.0
                // Back-calculate Cmax from post-dose level using elapsed time
                val tElapsed = input.postDoseSamplingTime.takeIf { it > 0 } ?: 1.0
                cmax = postConc * exp(ke * tElapsed)
                cmin = calculateCmin(cmax, ke, input.interval, input.infusionDuration)
                steps.add(concentrationStep("Measured Post-dose Level", postConc, "mg/L"))
                steps.add(CalculationStep(
                    label = "Back-calculated Peak (Cmax)",
                    formula = "C_post × e^(Ke × t_elapsed)",
                    inputValues = mapOf(
                        "C_post" to "${String.format("%.2f", postConc)} mg/L",
                        "Ke" to "${String.format("%.6f", ke)} hr⁻¹",
                        "t_elapsed" to "${tElapsed} hr after end of infusion"
                    ),
                    outputValue = String.format("%.2f", cmax),
                    unit = "mg/L"
                ))
                steps.add(concentrationStep("Predicted Trough (Cmin)", cmin, "mg/L"))
            }
            WorkflowType.PRE_POST -> {
                // cmax/cmin already calculated inside individualizePrePost — re-derive from individualized PK
                cmax = calculateCmax(input.dose, input.infusionDuration, vd, ke)
                cmin = calculateCmin(cmax, ke, input.interval, input.infusionDuration)
                steps.add(CalculationStep(
                    label = "Predicted Peak (Cmax) with individualized PK",
                    formula = "(D / (tInf × Vd × Ke)) × (1 − e^(−Ke × tInf))",
                    inputValues = mapOf(
                        "Dose" to "${input.dose} mg",
                        "tInf" to "${input.infusionDuration} hr",
                        "Vd" to "${String.format("%.2f", vd)} L",
                        "Ke" to "${String.format("%.6f", ke)} hr⁻¹"
                    ),
                    outputValue = String.format("%.2f", cmax),
                    unit = "mg/L"
                ))
                steps.add(concentrationStep("Predicted Trough (Cmin)", cmin, "mg/L"))
            }
        }

        // --- AUC₂₄ ---
        val dailyDose = if (input.interval > 0) (input.dose * 24.0) / input.interval else 0.0
        val auc24 = if (clearance > 0) dailyDose / clearance else 0.0
        steps.add(aucStep(dailyDose, clearance, auc24))

        // --- AUC:MIC ---
        val mic = input.mic.takeIf { it > 0 } ?: 1.0
        val aucMic = if (mic > 0) auc24 / mic else 0.0
        steps.add(CalculationStep(
            label = "AUC:MIC Ratio",
            formula = "AUC₂₄ / MIC",
            inputValues = mapOf(
                "AUC₂₄" to "${String.format("%.2f", auc24)} mg·h/L",
                "MIC" to "${String.format("%.2f", mic)} mg/L"
            ),
            outputValue = String.format("%.2f", aucMic),
            unit = ""
        ))

        // --- Dose recommendation to hit AUC₂₄ 400–600 target ---
        val targetAuc = 500.0 // midpoint of 400–600
        val recommendedDose: Double?
        val recommendedInterval: Double?
        if (auc24 !in 400.0..600.0 && clearance > 0) {
            // Keep same interval, adjust dose
            val newDailyDose = targetAuc * clearance
            val currentIntervalHours = input.interval.takeIf { it > 0 } ?: 12.0
            recommendedDose = (newDailyDose * currentIntervalHours / 24.0)
                .let { raw -> (kotlin.math.round(raw / 250.0) * 250.0) } // round to nearest 250 mg
            recommendedInterval = currentIntervalHours
            steps.add(CalculationStep(
                label = "Recommended Dose Adjustment",
                formula = "New dose = (Target AUC₂₄ × Cl × τ) / 24",
                inputValues = mapOf(
                    "Target AUC₂₄" to "500 mg·h/L",
                    "Cl" to "${String.format("%.2f", clearance)} L/hr",
                    "τ" to "${currentIntervalHours} hr"
                ),
                outputValue = String.format("%.0f", recommendedDose),
                unit = "mg"
            ))
        } else {
            recommendedDose = null
            recommendedInterval = null
        }

        val explanation = buildExplanation(input, steps)

        return CalculationResult(
            ke = ke,
            halfLife = halfLife,
            vd = vd,
            clearance = clearance,
            auc24 = auc24,
            aucMic = aucMic,
            mic = mic,
            cmax = cmax,
            cmin = cmin,
            crcl = crcl,
            ibw = ibw,
            dosingWeight = dosingWeight,
            recommendedDose = recommendedDose,
            recommendedInterval = recommendedInterval,
            steps = steps,
            explanation = explanation
        )
    }

    // ---------------------------------------------------------------------------
    // Individualization helpers
    // ---------------------------------------------------------------------------

    /**
     * Two-point Sawchuk-Zaske method.
     * Uses pre-dose (trough) and post-dose levels with known sampling times
     * to calculate patient-specific Ke and Vd.
     */
    private fun individualizePrePost(
        input: CalculationInput,
        vdPop: Double,
        kePop: Double,
        steps: MutableList<CalculationStep>
    ): Pair<Double, Double> {
        val cPre = input.preDoseConcentration ?: 0.0
        val cPost = input.postDoseConcentration ?: 0.0
        val tPost = input.postDoseSamplingTime.takeIf { it > 0 } ?: 1.0 // hours after end of infusion
        val tau = input.interval
        val tInf = input.infusionDuration

        // t_pre = time from end of previous infusion to start of current infusion = tau - tInf
        val tPre = tau - tInf

        return if (cPre > 0 && cPost > 0 && cPost > cPre && tPost > 0 && tPre > 0) {
            // Ke from two levels: Ke = ln(Cpost / Cpre) / (tPre + tPost) ... adjust for pre being trough before infusion
            // Standard Sawchuk-Zaske: Ke = [ln(Cpost) - ln(Cpre)] / (tPost + tPre)
            val ke = ln(cPost / cPre) / (tPost + tPre)
            val keResult = if (ke > 0) ke else kePop

            // Vd from post-dose level back-extrapolated to end of infusion
            val cmaxEst = cPost * exp(keResult * tPost)
            val vd = if (cmaxEst > 0)
                (input.dose / (tInf * cmaxEst * keResult)) * (1.0 - exp(-keResult * tInf))
            else vdPop

            val vdResult = if (vd > 0 && vd < 200.0) vd else vdPop

            steps.add(CalculationStep(
                label = "Individualized Ke (Sawchuk-Zaske)",
                formula = "Ke = ln(C_post / C_pre) / (t_post + t_pre)",
                inputValues = mapOf(
                    "C_post" to "${String.format("%.2f", cPost)} mg/L",
                    "C_pre" to "${String.format("%.2f", cPre)} mg/L",
                    "t_post (after infusion end)" to "${tPost} hr",
                    "t_pre (trough to infusion start)" to "${String.format("%.2f", tPre)} hr"
                ),
                outputValue = String.format("%.6f", keResult),
                unit = "hr⁻¹"
            ))
            steps.add(CalculationStep(
                label = "Individualized Vd (Sawchuk-Zaske)",
                formula = "Vd = [D / (tInf × Cmax_est × Ke)] × (1 − e^(−Ke × tInf))",
                inputValues = mapOf(
                    "Dose" to "${input.dose} mg",
                    "Cmax_est (back-extrapolated)" to "${String.format("%.2f", cmaxEst)} mg/L",
                    "Ke" to "${String.format("%.6f", keResult)} hr⁻¹",
                    "tInf" to "${tInf} hr"
                ),
                outputValue = String.format("%.2f", vdResult),
                unit = "L"
            ))

            Pair(keResult, vdResult)
        } else {
            // Fall back to population PK if levels are not suitable
            steps.add(keStep(
                crcl = calculateCrCl(input.patient, calculateDosingWeight(input.patient, calculateIbw(input.patient))),
                ke = kePop
            ))
            steps.add(vdStep(calculateDosingWeight(input.patient, calculateIbw(input.patient)), vdPop))
            Pair(kePop, vdPop)
        }
    }

    // ---------------------------------------------------------------------------
    // PK equations
    // ---------------------------------------------------------------------------

    fun calculateIbw(patient: PatientData): Double {
        val heightCm = patient.height
        if (heightCm <= 0) return patient.weight
        val heightIn = heightCm / 2.54
        return if (patient.gender == Gender.MALE) {
            50.0 + 2.3 * (heightIn - 60.0)
        } else {
            45.5 + 2.3 * (heightIn - 60.0)
        }.coerceAtLeast(30.0)
    }

    fun calculateDosingWeight(patient: PatientData, ibw: Double): Double {
        val tbw = patient.weight
        return if (tbw > 1.2 * ibw) {
            // Obese: use Adjusted Body Weight
            ibw + 0.4 * (tbw - ibw)
        } else {
            tbw
        }
    }

    fun calculateCrCl(patient: PatientData, dosingWeight: Double): Double {
        if (patient.serumCreatinine <= 0) return 0.0
        val crCl = ((140.0 - patient.age) * dosingWeight) / (patient.serumCreatinine * 72.0)
        return if (patient.gender == Gender.FEMALE) crCl * 0.85 else crCl
    }

    fun calculateKe(crCl: Double): Double {
        val cappedCrCl = minOf(crCl, 120.0)
        return (0.00083 * cappedCrCl) + 0.0044
    }

    fun calculateHalfLife(ke: Double): Double {
        return if (ke > 0) 0.693 / ke else 0.0
    }

    fun calculateClearance(ke: Double, vd: Double): Double {
        return ke * vd
    }

    fun calculateCmax(dose: Double, tInf: Double, vd: Double, ke: Double): Double {
        if (ke <= 0 || vd <= 0 || tInf <= 0) return 0.0
        return (dose / (tInf * vd * ke)) * (1.0 - exp(-ke * tInf))
    }

    fun calculateCmin(cmax: Double, ke: Double, tau: Double, tInf: Double): Double {
        if (ke <= 0) return 0.0
        return cmax * exp(-ke * (tau - tInf))
    }

    // ---------------------------------------------------------------------------
    // Step builders
    // ---------------------------------------------------------------------------

    private fun ibwStep(patient: PatientData, ibw: Double, dosingWeight: Double): CalculationStep {
        val isObese = patient.weight > 1.2 * ibw
        return CalculationStep(
            label = "Dosing Weight (IBW / ABW)",
            formula = if (isObese)
                "IBW (male: 50 + 2.3 × (ht_in − 60), female: 45.5 + 2.3 × (ht_in − 60)), ABW = IBW + 0.4 × (TBW − IBW)"
            else
                "TBW used (patient not obese)",
            inputValues = mapOf(
                "TBW" to "${patient.weight} kg",
                "Height" to "${patient.height} cm",
                "IBW" to "${String.format("%.1f", ibw)} kg",
                "Obese (TBW > 1.2 × IBW)" to if (isObese) "Yes" else "No"
            ),
            outputValue = String.format("%.2f", dosingWeight),
            unit = "kg"
        )
    }

    private fun crClStep(patient: PatientData, dosingWeight: Double, crCl: Double): CalculationStep {
        val genderFactor = if (patient.gender == Gender.FEMALE) " × 0.85" else ""
        return CalculationStep(
            label = "Creatinine Clearance (CrCl)",
            formula = "[(140 − age) × dosingWeight] / (SCr × 72)$genderFactor",
            inputValues = mapOf(
                "Age" to "${patient.age} years",
                "Dosing Weight" to "${String.format("%.2f", dosingWeight)} kg",
                "Serum Creatinine" to "${patient.serumCreatinine} mg/dL",
                "Gender" to patient.gender.displayName
            ),
            outputValue = String.format("%.2f", crCl),
            unit = "mL/min"
        )
    }

    private fun keStep(crcl: Double, ke: Double): CalculationStep {
        val cappedCrCl = minOf(crcl, 120.0)
        return CalculationStep(
            label = "Elimination Rate Constant (Ke) — Population",
            formula = "(0.00083 × CrCl) + 0.0044",
            inputValues = mapOf(
                "CrCl" to "${String.format("%.2f", cappedCrCl)} mL/min" +
                        if (crcl > 120) " (capped at 120)" else ""
            ),
            outputValue = String.format("%.6f", ke),
            unit = "hr⁻¹"
        )
    }

    private fun halfLifeStep(ke: Double, halfLife: Double): CalculationStep {
        return CalculationStep(
            label = "Half-Life (t½)",
            formula = "0.693 / Ke",
            inputValues = mapOf("Ke" to "${String.format("%.6f", ke)} hr⁻¹"),
            outputValue = String.format("%.2f", halfLife),
            unit = "hours"
        )
    }

    private fun vdStep(dosingWeight: Double, vd: Double): CalculationStep {
        return CalculationStep(
            label = "Volume of Distribution (Vd) — Population",
            formula = "dosingWeight × 0.7 L/kg",
            inputValues = mapOf("Dosing Weight" to "$dosingWeight kg"),
            outputValue = String.format("%.2f", vd),
            unit = "L"
        )
    }

    private fun clearanceStep(ke: Double, vd: Double, clearance: Double): CalculationStep {
        return CalculationStep(
            label = "Clearance (Cl)",
            formula = "Ke × Vd",
            inputValues = mapOf(
                "Ke" to "${String.format("%.6f", ke)} hr⁻¹",
                "Vd" to "${String.format("%.2f", vd)} L"
            ),
            outputValue = String.format("%.2f", clearance),
            unit = "L/hr"
        )
    }

    private fun aucStep(dailyDose: Double, clearance: Double, auc24: Double): CalculationStep {
        return CalculationStep(
            label = "AUC₂₄",
            formula = "Total daily dose / Cl",
            inputValues = mapOf(
                "Daily Dose" to "${String.format("%.0f", dailyDose)} mg",
                "Cl" to "${String.format("%.2f", clearance)} L/hr"
            ),
            outputValue = String.format("%.2f", auc24),
            unit = "mg·h/L"
        )
    }

    private fun concentrationStep(label: String, value: Double, unit: String): CalculationStep {
        return CalculationStep(
            label = label,
            formula = "Measured / Derived",
            inputValues = emptyMap(),
            outputValue = String.format("%.2f", value),
            unit = unit
        )
    }

    private fun buildExplanation(input: CalculationInput, steps: List<CalculationStep>): String {
        val sb = StringBuilder()
        sb.appendLine("=== TDM Insight Calculation Explanation ===")
        sb.appendLine()
        sb.appendLine("Workflow: ${input.workflowType.displayName}")
        sb.appendLine("Dose: ${input.dose} mg over ${input.infusionDuration} hours")
        sb.appendLine("Interval: every ${input.interval} hours")
        sb.appendLine("MIC: ${input.mic} mg/L")
        sb.appendLine()
        sb.appendLine("--- Step-by-Step Calculation ---")
        sb.appendLine()
        for ((index, step) in steps.withIndex()) {
            sb.appendLine("${index + 1}. ${step.label}")
            sb.appendLine("   Formula: ${step.formula}")
            if (step.inputValues.isNotEmpty()) {
                sb.appendLine("   Inputs:")
                for ((key, value) in step.inputValues) {
                    sb.appendLine("     - $key: $value")
                }
            }
            sb.appendLine("   Result: ${step.outputValue} ${step.unit}")
            sb.appendLine()
        }
        sb.appendLine("--- Therapeutic Targets ---")
        sb.appendLine("AUC₂₄ Target: 400–600 mg·h/L")
        sb.appendLine("AUC:MIC Target: ≥400 (for MIC = 1 mg/L)")
        sb.appendLine("Trough Target: 15–20 mg/L")
        return sb.toString()
    }
}
