package com.example.tdminsight.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tdminsight.data.model.CalculationResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    result: CalculationResult?,
    onExplanation: () -> Unit,
    onBack: () -> Unit,
    onHome: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Results") },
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
        if (result == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No results available")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val auc24InTarget = result.auc24 in 400.0..600.0
            val aucMicAdequate = result.aucMic >= 400.0

            // --- AUC₂₄ target status banner ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (auc24InTarget) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (auc24InTarget) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (auc24InTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    Column {
                        Text(
                            text = if (auc24InTarget) "AUC₂₄ Within Target" else "AUC₂₄ Outside Target",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (auc24InTarget) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "Target: 400–600 mg·h/L",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (auc24InTarget) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // --- Dose recommendation ---
            if (result.recommendedDose != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Dose Recommendation",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            "To achieve target AUC₂₄ of 400–600 mg·h/L:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            "Suggested dose: ${String.format("%.0f", result.recommendedDose)} mg every ${result.recommendedInterval?.toInt()} hours",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            "⚠ Clinical judgment required before adjusting therapy",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // --- Pharmacokinetic parameters ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Pharmacokinetic Parameters", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    ResultRow("IBW", "${String.format("%.1f", result.ibw)} kg")
                    ResultRow("Dosing Weight (IBW/ABW)", "${String.format("%.2f", result.dosingWeight)} kg")
                    ResultRow("Creatinine Clearance", "${String.format("%.2f", result.crcl)} mL/min")
                    ResultRow("Elimination Rate (Ke)", "${String.format("%.6f", result.ke)} hr⁻¹")
                    ResultRow("Half-Life (t½)", "${String.format("%.2f", result.halfLife)} hours")
                    ResultRow("Volume of Distribution", "${String.format("%.2f", result.vd)} L")
                    ResultRow("Clearance", "${String.format("%.2f", result.clearance)} L/hr")
                }
            }

            // --- Efficacy parameters ---
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Efficacy Parameters", style = MaterialTheme.typography.titleMedium)
                    HorizontalDivider()
                    ResultRow("AUC₂₄", "${String.format("%.2f", result.auc24)} mg·h/L")
                    ResultRow("MIC", "${String.format("%.2f", result.mic)} mg/L")
                    ResultRow(
                        "AUC:MIC",
                        "${String.format("%.2f", result.aucMic)}${if (!aucMicAdequate) " ⚠ < 400" else " ✓"}"
                    )
                    ResultRow("Peak (Cmax)", "${String.format("%.2f", result.cmax)} mg/L")
                    ResultRow("Trough (Cmin)", "${String.format("%.2f", result.cmin)} mg/L")
                }
            }

            Button(
                onClick = onExplanation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("View Step-by-Step Explanation")
            }

            OutlinedButton(
                onClick = onHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("New Calculation")
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
