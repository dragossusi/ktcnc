package com.mindovercnc.linuxcnc.screen.programs.programloaded.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ro.dragossusi.format.toPercent

data class MachineStatus(
    val spindleOverride: Double = 0.0,
    val feedOverride: Double = 0.0,
    val actualSpindleSpeed: Int = 0,
)

@Composable
fun StatusView(machineStatus: MachineStatus, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatusMetricRow(
                label = "Actual Speed",
                value = "${machineStatus.actualSpindleSpeed} RPM",
            )
            HorizontalDivider(thickness = 0.5.dp)
            StatusMetricRow(
                label = "Spindle Override",
                value = "${machineStatus.spindleOverride.toPercent()}%",
            )
            HorizontalDivider(thickness = 0.5.dp)
            StatusMetricRow(
                label = "Feed Override",
                value = "${machineStatus.feedOverride.toPercent()}%",
            )
        }
    }
}

@Composable
private fun StatusMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
        )
    }
}
