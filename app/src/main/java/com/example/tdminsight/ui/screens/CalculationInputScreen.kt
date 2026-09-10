package com.example.tdminsight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tdminsight.data.model.WorkflowType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationInputScreen(
    workflowType: WorkflowType,
    onWorkflowChange: (WorkflowType) -> Unit,
    dose: Double,
    onDoseChange: (Double) -> Unit,
    interval: Double,
    onIntervalChange: (Double) -> Unit,
    infusionDuration: Double,
    onInfusionDurationChange: (Double) -> Unit,
    preDoseConc: Double?,
    onPreDoseConcChange: (Double?) -> Unit,
    postDoseConc: Double?,
    onPostDoseConcChange: (Double?) -> Unit,
    mic: Double,
    onMicChange: (Double) -> Unit,
    postDoseSamplingTime: Double,
    onPostDoseSamplingTimeChange: (Double) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var doseText by remember { mutableStateOf(if (dose > 0) dose.toString() else "") }
    var intervalText by remember { mutableStateOf(if (interval > 0) interval.toString() else "12") }
    var infusionText by remember { mutableStateOf(if (infusionDuration > 0) infusionDuration.toString() else "1") }
    var preConcText by remember { mutableStateOf(preDoseConc?.toString() ?: "") }
    var postConcText by remember { mutableStateOf(postDoseConc?.toString() ?: "") }
    var micText by remember { mutableStateOf(if (mic > 0) mic.toString() else "1") }
    var postSamplingText by remember { mutableStateOf(if (postDoseSamplingTime > 0) postDoseSamplingTime.toString() else "") }

    // Inline validation states
    val doseError = doseText.isNotBlank() && (doseText.toDoubleOrNull() ?: 0.0) <= 0
    val intervalError = intervalText.isNotBlank() && (intervalText.toDoubleOrNull() ?: 0.0) <= 0
    val infusionError = run {
        val inf = infusionText.toDoubleOrNull() ?: 0.0
        val tau = intervalText.toDoubleOrNull() ?: 0.0
        infusionText.isNotBlank() && (inf <= 0 || (tau > 0 && inf >= tau))
    }
    val micError = micText.isNotBlank() && (micText.toDoubleOrNull() ?: 0.0) <= 0

    val canProceed = doseText.isNotBlank() && intervalText.isNotBlank() && infusionText.isNotBlank()
            && micText.isNotBlank() && !doseError && !intervalError && !infusionError && !micError

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculation Inputs") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Select workflow and enter dosing information",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // --- Workflow type ---
            Text("Workflow Type", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkflowType.entries.forEach { type ->
                    FilterChip(
                        selected = workflowType == type,
                        onClick = { onWorkflowChange(type) },
                        label = { Text(type.displayName, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            HorizontalDivider()

            // --- Dose ---
            OutlinedTextField(
                value = doseText,
                onValueChange = { doseText = it },
                label = { Text("Dose (mg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = doseError,
                supportingText = if (doseError) {
                    { Text("Dose must be greater than 0", color = MaterialTheme.colorScheme.error) }
                } else null
            )

            // --- Interval ---
            OutlinedTextField(
                value = intervalText,
                onValueChange = { intervalText = it },
                label = { Text("Dosing Interval (hours)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = intervalError,
                supportingText = if (intervalError) {
                    { Text("Interval must be greater than 0", color = MaterialTheme.colorScheme.error) }
                } else null
            )

            // --- Infusion duration ---
            OutlinedTextField(
                value = infusionText,
                onValueChange = { infusionText = it },
                label = { Text("Infusion Duration (hours)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = infusionError,
                supportingText = if (infusionError) {
                    { Text("Must be > 0 and less than interval", color = MaterialTheme.colorScheme.error) }
                } else null
            )

            // --- MIC ---
            OutlinedTextField(
                value = micText,
                onValueChange = { micText = it },
                label = { Text("MIC — Minimum Inhibitory Concentration (mg/L)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = micError,
                supportingText = {
                    Text(
                        if (micError) "MIC must be greater than 0"
                        else "Default 1 mg/L for susceptible S. aureus",
                        color = if (micError) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            )

            HorizontalDivider()
            Text("Drug Level Measurements", style = MaterialTheme.typography.titleSmall)

            // --- Pre-dose concentration ---
            if (workflowType == WorkflowType.PRE || workflowType == WorkflowType.PRE_POST) {
                OutlinedTextField(
                    value = preConcText,
                    onValueChange = { preConcText = it },
                    label = { Text("Pre-dose (Trough) Concentration (mg/L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // --- Post-dose concentration ---
            if (workflowType == WorkflowType.POST || workflowType == WorkflowType.PRE_POST) {
                OutlinedTextField(
                    value = postConcText,
                    onValueChange = { postConcText = it },
                    label = { Text("Post-dose Concentration (mg/L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = postSamplingText,
                    onValueChange = { postSamplingText = it },
                    label = { Text("Time After End of Infusion When Level Drawn (hours)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    supportingText = {
                        Text(
                            "Used to back-calculate peak concentration",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onDoseChange(doseText.toDoubleOrNull() ?: 0.0)
                    onIntervalChange(intervalText.toDoubleOrNull() ?: 12.0)
                    onInfusionDurationChange(infusionText.toDoubleOrNull() ?: 1.0)
                    onMicChange(micText.toDoubleOrNull() ?: 1.0)
                    onPostDoseSamplingTimeChange(postSamplingText.toDoubleOrNull() ?: 0.0)
                    when (workflowType) {
                        WorkflowType.PRE -> {
                            onPreDoseConcChange(preConcText.toDoubleOrNull())
                            onPostDoseConcChange(null)
                        }
                        WorkflowType.POST -> {
                            onPreDoseConcChange(null)
                            onPostDoseConcChange(postConcText.toDoubleOrNull())
                        }
                        WorkflowType.PRE_POST -> {
                            onPreDoseConcChange(preConcText.toDoubleOrNull())
                            onPostDoseConcChange(postConcText.toDoubleOrNull())
                        }
                    }
                    onNext()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = canProceed
            ) {
                Text("Review Inputs")
            }
        }
    }
}
