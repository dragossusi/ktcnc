package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.manual.root.ManualRootComponent
import com.mindovercnc.linuxcnc.screen.manual.turning.ManualTurningComponent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManualTurningFooter(
    rootComponent: ManualRootComponent,
    component: ManualTurningComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.large,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        ) {
            FilledTonalButton(
                onClick = {
                    component.openNumPad(InputType.WORKPIECE_ZERO_COORDINATE) {
                        component.setWorkpieceZ(it)
                    }
                },
                modifier = Modifier.align(Alignment.CenterVertically),
            ) {
                Text("Set Z Datum")
            }

            val widgetHeight = 104.dp
            HandWheelStatus(
                uiModel = state.handWheelsUiModel,
                modifier = Modifier.size(widgetHeight)
            )
            JoystickStatus(
                modifier = Modifier.size(widgetHeight),
                isTaper = state.taperTurningActive
            )
            TaperStatusView(
                taperAngle = state.taperTurningAngle,
                onClick = rootComponent::openTurningSettings,
                taperTurningActive = state.taperTurningActive,
                onCheckedChange = component::setTaperTurningActive
            )
        }
    }
}
