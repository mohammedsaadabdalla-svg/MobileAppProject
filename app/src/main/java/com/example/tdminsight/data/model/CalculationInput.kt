package com.example.tdminsight.data.model

data class CalculationInput(
    val workflowType: WorkflowType = WorkflowType.PRE,
    val patient: PatientData = PatientData(),
    val dose: Double = 0.0,
    val interval: Double = 12.0,
    val infusionDuration: Double = 1.0,
    val preDoseConcentration: Double? = null,
    val postDoseConcentration: Double? = null,
    val mic: Double = 1.0,
    val doseStartTime: String = "",
    val preDoseSamplingTime: Double = 0.0,  // hours after dose end
    val postDoseSamplingTime: Double = 0.0  // hours after dose end
)
