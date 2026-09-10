package com.example.tdminsight

import com.example.tdminsight.data.model.*
import com.example.tdminsight.validation.InputValidator
import com.example.tdminsight.validation.ValidationResult
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class InputValidatorTest {

    private lateinit var validator: InputValidator

    private val validPatient = PatientData(
        weight = 70.0,
        height = 175.0,
        age = 45,
        gender = Gender.MALE,
        serumCreatinine = 1.0
    )

    private val validPreInput = CalculationInput(
        workflowType = WorkflowType.PRE,
        patient = validPatient,
        dose = 1000.0,
        interval = 12.0,
        infusionDuration = 1.0,
        preDoseConcentration = 8.0,
        mic = 1.0
    )

    @Before
    fun setup() {
        validator = InputValidator()
    }

    // -------------------------------------------------------------------------
    // Valid inputs
    // -------------------------------------------------------------------------

    @Test
    fun `valid PRE input passes validation`() {
        val result = validator.validate(validPreInput)
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `valid POST input passes validation`() {
        val input = validPreInput.copy(
            workflowType = WorkflowType.POST,
            preDoseConcentration = null,
            postDoseConcentration = 25.0,
            postDoseSamplingTime = 1.0
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `valid PRE_POST input passes validation`() {
        val input = validPreInput.copy(
            workflowType = WorkflowType.PRE_POST,
            preDoseConcentration = 5.0,
            postDoseConcentration = 30.0,
            postDoseSamplingTime = 1.0
        )
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Valid)
    }

    // -------------------------------------------------------------------------
    // Patient validation failures
    // -------------------------------------------------------------------------

    @Test
    fun `zero weight fails validation`() {
        val input = validPreInput.copy(patient = validPatient.copy(weight = 0.0))
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `negative age fails validation`() {
        val input = validPreInput.copy(patient = validPatient.copy(age = -1))
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `zero serum creatinine fails validation`() {
        val input = validPreInput.copy(patient = validPatient.copy(serumCreatinine = 0.0))
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `zero height fails validation`() {
        val input = validPreInput.copy(patient = validPatient.copy(height = 0.0))
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    // -------------------------------------------------------------------------
    // Dose validation failures
    // -------------------------------------------------------------------------

    @Test
    fun `zero dose fails validation`() {
        val input = validPreInput.copy(dose = 0.0)
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `negative dose fails validation`() {
        val input = validPreInput.copy(dose = -500.0)
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `infusion duration equal to interval fails validation`() {
        val input = validPreInput.copy(infusionDuration = 12.0, interval = 12.0)
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `infusion duration greater than interval fails validation`() {
        val input = validPreInput.copy(infusionDuration = 13.0, interval = 12.0)
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    // -------------------------------------------------------------------------
    // Concentration validation
    // -------------------------------------------------------------------------

    @Test
    fun `PRE workflow without trough fails validation`() {
        val input = validPreInput.copy(preDoseConcentration = null)
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `POST workflow without post-dose level fails validation`() {
        val input = validPreInput.copy(
            workflowType = WorkflowType.POST,
            preDoseConcentration = null,
            postDoseConcentration = null
        )
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `PRE_POST workflow without pre-dose level fails validation`() {
        val input = validPreInput.copy(
            workflowType = WorkflowType.PRE_POST,
            preDoseConcentration = null,
            postDoseConcentration = 30.0
        )
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `PRE_POST workflow without post-dose level fails validation`() {
        val input = validPreInput.copy(
            workflowType = WorkflowType.PRE_POST,
            preDoseConcentration = 5.0,
            postDoseConcentration = null
        )
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    // -------------------------------------------------------------------------
    // MIC validation
    // -------------------------------------------------------------------------

    @Test
    fun `zero MIC fails validation`() {
        val input = validPreInput.copy(mic = 0.0)
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    @Test
    fun `negative MIC fails validation`() {
        val input = validPreInput.copy(mic = -1.0)
        val result = validator.validate(input)
        assertFalse(result is ValidationResult.Valid)
    }

    // -------------------------------------------------------------------------
    // Warnings (should not block calculation)
    // -------------------------------------------------------------------------

    @Test
    fun `unusually high weight produces warning but not error`() {
        val input = validPreInput.copy(patient = validPatient.copy(weight = 350.0))
        val result = validator.validate(input)
        // ValidationResult.Valid means only warnings, no hard errors
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `unusually high serum creatinine produces warning but not error`() {
        val input = validPreInput.copy(patient = validPatient.copy(serumCreatinine = 25.0))
        val result = validator.validate(input)
        assertTrue(result is ValidationResult.Valid)
    }
}
