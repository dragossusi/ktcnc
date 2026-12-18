package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.widgets.ExpressiveMetricRow
import ro.dragossusi.format.toFixedDigitsString
import ro.dragossusi.model.VirtualLimitsUiModel

@Composable
fun VirtualLimitsStatusView(
    virtualLimits: VirtualLimitsUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasAnyLimit =
        virtualLimits.xMinus != null ||
            virtualLimits.xPlus != null ||
            virtualLimits.zMinus != null ||
            virtualLimits.zPlus != null

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Virtual Limits",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            if (!hasAnyLimit) {
                Text(
                    text = "No virtual limits active — tap to configure",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    virtualLimits.xMinus?.let {
                        ExpressiveMetricRow(label = "X-", value = it.toFixedDigitsString())
                    }
                    virtualLimits.xPlus?.let {
                        ExpressiveMetricRow(label = "X+", value = it.toFixedDigitsString())
                    }
                    virtualLimits.zMinus?.let {
                        ExpressiveMetricRow(label = "Z-", value = it.toFixedDigitsString())
                    }
                    virtualLimits.zPlus?.let {
                        ExpressiveMetricRow(label = "Z+", value = it.toFixedDigitsString())
                    }
                }
            }
        }
    }
}
