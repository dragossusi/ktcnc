package com.mindovercnc.linuxcnc.screen.manual.turning.ui.axis

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ro.dragossusi.model.CoordinateAxis
import ro.dragossusi.model.CoordinatesUiData

@Composable
fun AxisCoordinates(
    uiData: CoordinatesUiData,
    xToolOffsetsClicked: () -> Unit,
    zToolOffsetsClicked: () -> Unit,
    onZeroPosX: () -> Unit,
    onZeroPosZ: () -> Unit,
    onToggleAbsRelX: () -> Unit,
    onToggleAbsRelZ: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            uiData.x?.let { xCoordinate ->
                AxisCoordinate(
                    axis = CoordinateAxis.X,
                    uiModel = xCoordinate,
                    isDiameterMode = true,
                    zeroPosClicked = onZeroPosX,
                    absRelClicked = onToggleAbsRelX,
                    toolOffsetsClicked = xToolOffsetsClicked,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
            if (uiData.x != null && uiData.z != null) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
            uiData.z?.let { zCoordinate ->
                AxisCoordinate(
                    axis = CoordinateAxis.Z,
                    uiModel = zCoordinate,
                    zeroPosClicked = onZeroPosZ,
                    absRelClicked = onToggleAbsRelZ,
                    toolOffsetsClicked = zToolOffsetsClicked,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}
