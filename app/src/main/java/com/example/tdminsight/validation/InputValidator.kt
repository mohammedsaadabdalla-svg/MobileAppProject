package com.example.tdminsight.validation

import com.example.tdminsight.data.model.*

sealed class ValidationResult {
    object Valid : ValidationResult()
    data class Invalid(val errors: List<ValidationError>) : ValidationResult()
}

data class ValidationError(
    val field: String,
    val message: String,
    val severity: ErrorSeverity = ErrorSeverity.ERROR
)

enum class ErrorSeverity { ERROR, WARNING }

class InputValidator {

    fun validate(input: CalculationInput): ValidationResult {
        val errors = mutableListOf<ValidationError>()

        errors.addAll(validatePatient(input.patient))
        errors.addAll(validateDose(input))
        errors.addAll(validateConcentrations(input))
        errors.addAll(validateSamplingTimes(input))
        errors.addAll(validateMic(input))

        val fatalErrors = errors.filter { it.severity == ErrorSeverity.ERROR }
        return if (fatalErrors.isEmpty()) ValidationResult.Valid
        else ValidationResult.Invalid(errors)
    }

    private fun validatePatient(patient: PatientData): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (patient.weight <= 0)
            errors.add(ValidationError("Weight", "Weight must be greater than 0"))
        if (patient.weight > 300)
            errors.add(ValidationError("Weight", "Weight seems unusually high (>300 kg)", ErrorSeverity.WARNING))
        if (patient.height <= 0)
            errors.add(ValidationError("Height", "Height must be greater than 0"))
        if (patient.height > 250)
            errors.add(ValidationError("Height", "Height seems unusually high (>250 cm)", ErrorSeverity.WARNING))
        if (patient.age <= 0)
            errors.add(ValidationError("Age", "Age must be greater than 0"))
        if (patient.age > 120)
            errors.add(ValidationError("Age", "Age seems unusually high (>120)", ErrorSeverity.WARNING))
        if (patient.serumCreatinine <= 0)
            errors.add(ValidationError("Serum Creatinine", "Serum creatinine must be greater than 0"))
        if (patient.serumCreatinine > 20)
            errors.add(ValidationError("Serum Creatinine", "Serum creatinine seems unusually high (>20 mg/dL)", ErrorSeverity.WARNING))

        return errors
    }

    private fun validateDose(input: CalculationInput): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        if (input.dose <= 0)
            errors.add(ValidationError("Dose", "Dose must be greater than 0"))
        if (input.dose > 5000)
            errors.add(ValidationError("Dose", "Dose seems unusually high (max typical: 3000 mg)", ErrorSeverity.WARNING))
        if (input.interval <= 0)
            errors.add(ValidationError("Interval", "Dosing interval must be greater than 0"))
        if (input.infusionDuration <= 0)
            errors.add(ValidationError("Infusion Duration", "Infusion duration must be greater than 0"))
        if (input.infusionDuration >= input.interval)
            errors.add(ValidationError("Infusion Duration", "Infusion duration must be less than dosing interval"))

        return errors
    }

    private fun validateConcentrations(input: CalculationInput): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        when (input.workflowType) {
            WorkflowType.PRE -> {
                if (input.preDoseConcentration == null || input.preDoseConcentration <= 0)
                    errors.add(ValidationError("Pre-dose Concentration", "Pre-dose trough concentration is required"))
                if ((input.preDoseConcentration ?: 0.0) > 100)
                    errors.add(ValidationError("Pre-dose Concentration", "Concentration seems unusually high (>100 mg/L)", ErrorSeverity.WARNING))
            }
            WorkflowType.POST -> {
                if (input.postDoseConcentration == null || input.postDoseConcentration <= 0)
                    errors.add(ValidationError("Post-dose Concentration", "Post-dose concentration is required"))
                if ((input.postDoseConcentration ?: 0.0) > 100)
                    errors.add(ValidationError("Post-dose Concentration", "Concentration seems unusually high (>100 mg/L)", ErrorSeverity.WARNING))
            }
            WorkflowType.PRE_POST -> {
                if (input.preDoseConcentration == null || input.preDoseConcentration <= 0)
                    errors.add(ValidationError("Pre-dose Concentration", "Pre-dose (trough) concentration is required for Pre+Post workflow"))
                if (input.postDoseConcentration == null || input.postDoseConcentration <= 0)
                    errors.add(ValidationError("Post-dose Concentration", "Post-dose concentration is required for Pre+Post workflow"))
                val pre = input.preDoseConcentration ?: 0.0
                val post = input.postDoseConcentration ?: 0.0
                if (pre > 0 && post > 0 && post <= pre)
                    errors.add(ValidationError("Concentrations", "Post-dose level should be higher than pre-dose trough for Sawchuk-Zaske method", ErrorSeverity.WARNING))
            }
        }

        return errors
    }

    private fun validateSamplingTimes(input: CalculationInput): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()

        when (input.workflowType) {
            WorkflowType.POST -> {
                if (input.postDoseSamplingTime <= 0)
                    errors.add(ValidationError("Post-dose Sampling Time", "Sampling time after infusion end is required for back-calculation", ErrorSeverity.WARNING))
            }
            WorkflowType.PRE_POST -> {
                if (input.postDoseSamplingTime <= 0)
                    errors.add(ValidationError("Post-dose Sampling Time", "Post-dose sampling time is required for Sawchuk-Zaske individualization", ErrorSeverity.WARNING))
            }
            else -> {}
        }

        return errors
    }

    private fun validateMic(input: CalculationInput): List<ValidationError> {
        val errors = mutableListOf<ValidationError>()
        if (input.mic <= 0)
            errors.add(ValidationError("MIC", "MIC must be greater than 0"))
        if (input.mic > 16)
            errors.add(ValidationError("MIC", "MIC value seems unusually high (>16 mg/L)", ErrorSeverity.WARNING))
        return errors
    }
}
