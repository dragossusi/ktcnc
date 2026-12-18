package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.widgets.ExpressiveMetricRow
import ro.dragossusi.model.SpindleUiModel
import kotlin.math.abs

@Composable
fun SpindleStatusView(
    uiModel: SpindleUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val modeLabel = if (uiModel.isRpmMode) "RPM" else "CSS"
    val setValue = if (uiModel.isRpmMode) uiModel.setRpm.toString() else uiModel.setCss.toString()
    val setUnits = if (uiModel.isRpmMode) "rev/min" else "m/min"

    Surface(
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "S",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ExpressiveMetricRow(
                    label = "Set",
                    value = "$setValue $setUnits",
                )
                if (!uiModel.isRpmMode) {
                    ExpressiveMetricRow(
                        label = "Max RPM",
                        value = "${uiModel.maxRpm} rev/min",
                    )
                }
                ExpressiveMetricRow(
                    label = "Actual",
                    value = "${abs(uiModel.actualRpm)} rev/min",
                    emphasized = true,
                )
                uiModel.stopAngle?.let { angle ->
                    ExpressiveMetricRow(
                        label = "Oriented Stop",
                        value = "$angle°",
                    )
                }
            }
        }
    }
}
