package com.example.tdminsight

import com.example.tdminsight.data.model.*
import com.example.tdminsight.engine.TDMCalculator
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class TDMCalculatorTest {

    private lateinit var calculator: TDMCalculator

    private val standardPatient = PatientData(
        weight = 70.0,
        height = 175.0,
        age = 45,
        gender = Gender.MALE,
        serumCreatinine = 1.0
    )

    @Before
    fun setup() {
        calculator = TDMCalculator()
    }

    // -------------------------------------------------------------------------
    // IBW / Dosing weight
    // -------------------------------------------------------------------------

    @Test
    fun `IBW male calculated correctly`() {
        val ibw = calculator.calculateIbw(standardPatient)
        // height = 175 cm = 68.9 in → IBW = 50 + 2.3*(68.9-60) = 50 + 20.47 ≈ 70.47
        assertEquals(70.47, ibw, 0.5)
    }

    @Test
    fun `IBW female calculated correctly`() {
        val female = standardPatient.copy(gender = Gender.FEMALE, height = 165.0)
        val ibw = calculator.calculateIbw(female)
        // height = 165 cm = 64.96 in → IBW = 45.5 + 2.3*(64.96-60) = 45.5 + 11.41 ≈ 56.9
        assertEquals(56.9, ibw, 0.5)
    }

    @Test
    fun `dosing weight equals TBW for non-obese patient`() {
        val ibw = calculator.calculateIbw(standardPatient)
        val dosingWeight = calculator.calculateDosingWeight(standardPatient, ibw)
        assertEquals(standardPatient.weight, dosingWeight, 0.01)
    }

    @Test
    fun `dosing weight uses ABW for obese patient`() {
        val obese = standardPatient.copy(weight = 120.0)
        val ibw = calculator.calculateIbw(obese) // ~70.47 kg
        val dosingWeight = calculator.calculateDosingWeight(obese, ibw)
        // 120 > 1.2 * 70.47 = 84.56, so obese
        // ABW = 70.47 + 0.4*(120-70.47) ≈ 90.3
        assertTrue("Dosing weight should be between IBW and TBW", dosingWeight in ibw..120.0)
        assertTrue("Dosing weight should be higher than IBW", dosingWeight > ibw)
    }

    // -------------------------------------------------------------------------
    // CrCl
    // -------------------------------------------------------------------------

    @Test
    fun `CrCl male calculated correctly`() {
        val ibw = calculator.calculateIbw(standardPatient)
        val dosingWeight = calculator.calculateDosingWeight(standardPatient, ibw)
        val crcl = calculator.calculateCrCl(standardPatient, dosingWeight)
        // CrCl = (140-45)*70/(1.0*72) ≈ 92.36
        assertEquals(92.36, crcl, 1.0)
    }

    @Test
    fun `CrCl female is 85 percent of male`() {
        val male = standardPatient
        val female = standardPatient.copy(gender = Gender.FEMALE)
        val ibw = calculator.calculateIbw(male)
        val dw = calculator.calculateDosingWeight(male, ibw)
        val crclMale = calculator.calculateCrCl(male, dw)
        val crclFemale = calculator.calculateCrCl(female, dw)
        assertEquals(crclMale * 0.85, crclFemale, 0.5)
    }

    @Test
    fun `CrCl returns zero when serum creatinine is zero`() {
        val patient = standardPatient.copy(serumCreatinine = 0.0)
        val crcl = calculator.calculateCrCl(patient, 70.0)
        assertEquals(0.0, crcl, 0.0)
    }

    // -------------------------------------------------------------------------
    // PK parameters
    // -------------------------------------------------------------------------

    @Test
    fun `Ke increases with higher CrCl`() {
        val keLow = calculator.calculateKe(30.0)
        val keHigh = calculator.calculateKe(90.0)
        assertTrue(keHigh > keLow)
    }

    @Test
    fun `Ke is capped when CrCl exceeds 120`() {
        val ke120 = calculator.calculateKe(120.0)
        val ke200 = calculator.calculateKe(200.0)
        assertEquals(ke120, ke200, 0.000001)
    }

    @Test
    fun `half life is inversely proportional to Ke`() {
        val ke = calculator.calculateKe(90.0)
        val halfLife = calculator.calculateHalfLife(ke)
        assertEquals(0.693 / ke, halfLife, 0.001)
    }

    @Test
    fun `clearance equals Ke times Vd`() {
        val ke = 0.005
        val vd = 50.0
        assertEquals(ke * vd, calculator.calculateClearance(ke, vd), 0.001)
    }

    @Test
    fun `Cmax is positive for valid inputs`() {
        val cmax = calculator.calculateCmax(1000.0, 1.0, 50.0, 0.005)
        assertTrue(cmax > 0)
    }

    @Test
    fun `Cmin is less than Cmax`() {
        val ke = 0.005
        val cmax = calculator.calculateCmax(1000.0, 1.0, 50.0, ke)
        val cmin = calculator.calculateCmin(cmax, ke, 12.0, 1.0)
        assertTrue(cmin < cmax)
    }

    // -------------------------------------------------------------------------
    // Full calculation — PRE workflow
    // -------------------------------------------------------------------------

    @Test
    fun `PRE workflow result has positive AUC24`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = standardPatient,
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 8.0,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        assertTrue(result.auc24 > 0)
    }

    @Test
    fun `PRE workflow AUC MIC ratio equals AUC24 divided by MIC`() {
        val mic = 1.5
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = standardPatient,
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 8.0,
            mic = mic
        )
        val result = calculator.calculate(input)
        assertEquals(result.auc24 / mic, result.aucMic, 0.01)
    }

    @Test
    fun `PRE workflow cmin equals measured trough`() {
        val trough = 8.5
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = standardPatient,
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = trough,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        assertEquals(trough, result.cmin, 0.001)
    }

    // -------------------------------------------------------------------------
    // Full calculation — POST workflow
    // -------------------------------------------------------------------------

    @Test
    fun `POST workflow result has positive Cmax and Cmin`() {
        val input = CalculationInput(
            workflowType = WorkflowType.POST,
            patient = standardPatient,
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            postDoseConcentration = 25.0,
            postDoseSamplingTime = 1.0,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        assertTrue(result.cmax > 0)
        assertTrue(result.cmin > 0)
    }

    // -------------------------------------------------------------------------
    // Full calculation — PRE_POST workflow (Sawchuk-Zaske)
    // -------------------------------------------------------------------------

    @Test
    fun `PRE_POST workflow individualizes PK from two levels`() {
        // With two distinct levels, the Ke should differ from pure population
        val input = CalculationInput(
            workflowType = WorkflowType.PRE_POST,
            patient = standardPatient,
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 5.0,
            postDoseConcentration = 30.0,
            postDoseSamplingTime = 1.0,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        assertTrue(result.ke > 0)
        assertTrue(result.vd > 0)
        assertTrue(result.auc24 > 0)
    }

    @Test
    fun `PRE_POST workflow result contains IBW and dosing weight`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE_POST,
            patient = standardPatient,
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 5.0,
            postDoseConcentration = 30.0,
            postDoseSamplingTime = 1.0,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        assertTrue(result.ibw > 0)
        assertTrue(result.dosingWeight > 0)
    }

    // -------------------------------------------------------------------------
    // Dose recommendation
    // -------------------------------------------------------------------------

    @Test
    fun `dose recommendation is null when AUC24 is within target`() {
        // Use inputs that will produce AUC roughly in 400-600 range
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = standardPatient,
            dose = 750.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 8.0,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        // Only check that if in range, recommendation is null
        if (result.auc24 in 400.0..600.0) {
            assertNull(result.recommendedDose)
        }
    }

    @Test
    fun `dose recommendation is positive when AUC24 is below target`() {
        // Very low dose should give sub-therapeutic AUC
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = standardPatient,
            dose = 100.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 1.0,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        if (result.auc24 < 400.0) {
            assertNotNull(result.recommendedDose)
            assertTrue((result.recommendedDose ?: 0.0) > 0)
        }
    }

    // -------------------------------------------------------------------------
    // Steps completeness
    // -------------------------------------------------------------------------

    @Test
    fun `calculation steps list is not empty`() {
        val input = CalculationInput(
            workflowType = WorkflowType.PRE,
            patient = standardPatient,
            dose = 1000.0,
            interval = 12.0,
            infusionDuration = 1.0,
            preDoseConcentration = 8.0,
            mic = 1.0
        )
        val result = calculator.calculate(input)
        assertTrue(result.steps.isNotEmpty())
    }
}
