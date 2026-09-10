package com.example.tdminsight.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.tdminsight.data.model.*
import com.example.tdminsight.engine.TDMCalculator
import com.example.tdminsight.validation.InputValidator
import com.example.tdminsight.validation.ValidationResult

class CalculationViewModel : ViewModel() {

    private val calculator = TDMCalculator()
    private val validator = InputValidator()

    var patientData by mutableStateOf(PatientData())
        private set

    var calculationInput by mutableStateOf(CalculationInput())
        private set

    var calculationResult by mutableStateOf<CalculationResult?>(null)
        private set

    var validationResult by mutableStateOf<ValidationResult>(ValidationResult.Valid)
        private set

    // --- Patient ---
    fun updatePatient(data: PatientData) {
        patientData = data
        calculationInput = calculationInput.copy(patient = data)
    }

    // --- Calculation inputs ---
    fun updateWorkflow(type: WorkflowType) {
        calculationInput = calculationInput.copy(workflowType = type)
    }

    fun updateDose(dose: Double) {
        calculationInput = calculationInput.copy(dose = dose)
    }

    fun updateInterval(interval: Double) {
        calculationInput = calculationInput.copy(interval = interval)
    }

    fun updateInfusionDuration(duration: Double) {
        calculationInput = calculationInput.copy(infusionDuration = duration)
    }

    fun updatePreDoseConcentration(conc: Double?) {
        calculationInput = calculationInput.copy(preDoseConcentration = conc)
    }

    fun updatePostDoseConcentration(conc: Double?) {
        calculationInput = calculationInput.copy(postDoseConcentration = conc)
    }

    fun updateMic(mic: Double) {
        calculationInput = calculationInput.copy(mic = mic)
    }

    fun updateDoseStartTime(time: String) {
        calculationInput = calculationInput.copy(doseStartTime = time)
    }

    fun updatePreDoseSamplingTime(hours: Double) {
        calculationInput = calculationInput.copy(preDoseSamplingTime = hours)
    }

    fun updatePostDoseSamplingTime(hours: Double) {
        calculationInput = calculationInput.copy(postDoseSamplingTime = hours)
    }

    // --- Validation & calculation ---
    fun validate(): Boolean {
        validationResult = validator.validate(calculationInput)
        return validationResult is ValidationResult.Valid
    }

    fun calculate() {
        calculationResult = calculator.calculate(calculationInput)
    }

    fun reset() {
        patientData = PatientData()
        calculationInput = CalculationInput()
        calculationResult = null
        validationResult = ValidationResult.Valid
    }
}
