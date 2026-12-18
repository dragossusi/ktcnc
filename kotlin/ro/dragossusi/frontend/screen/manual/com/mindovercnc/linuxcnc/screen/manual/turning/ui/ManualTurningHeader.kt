package com.mindovercnc.linuxcnc.screen.manual.turning.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.manual.root.ManualRootComponent
import com.mindovercnc.linuxcnc.screen.manual.turning.ManualTurningComponent
import com.mindovercnc.linuxcnc.screen.manual.turning.ManualTurningState
import com.mindovercnc.linuxcnc.screen.manual.turning.ui.axis.AxisCoordinates
import com.mindovercnc.linuxcnc.widgets.SimpleCycleStatusUi

@Composable
fun ManualTurningHeader(
    rootComponent: ManualRootComponent,
    component: ManualTurningComponent,
    modifier: Modifier = Modifier
) {
    val state by component.state.collectAsState()

    BoxWithConstraints(modifier = modifier) {
        if (maxWidth >= 840.dp) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PrimaryControlsColumn(
                    state = state,
                    rootComponent = rootComponent,
                    component = component,
                    modifier = Modifier.weight(2f).verticalScroll(rememberScrollState()),
                )
                SecondaryStatusColumn(
                    state = state,
                    rootComponent = rootComponent,
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PrimaryControlsColumn(
                    state = state,
                    rootComponent = rootComponent,
                    component = component,
                    modifier = Modifier.fillMaxWidth(),
                )
                SecondaryStatusColumn(
                    state = state,
                    rootComponent = rootComponent,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun PrimaryControlsColumn(
    state: ManualTurningState,
    rootComponent: ManualRootComponent,
    component: ManualTurningComponent,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        AxisCoordinates(
            state.axisCoordinates,
            xToolOffsetsClicked = {
                component.openNumPad(
                    inputType = InputType.TOOL_X_COORDINATE,
                    onSubmitAction = component::setToolOffsetX
                )
            },
            zToolOffsetsClicked = {
                component.openNumPad(
                    inputType = InputType.TOOL_Z_COORDINATE,
                    onSubmitAction = component::setToolOffsetZ
                )
            },
            onZeroPosX = component::setZeroPosX,
            onZeroPosZ = component::setZeroPosZ,
            onToggleAbsRelX = component::toggleXAbsRel,
            onToggleAbsRelZ = component::toggleZAbsRel,
        )

        state.spindleUiModel?.let {
            SpindleStatusView(
                uiModel = it,
                onClick = { rootComponent.openTurningSettings() },
                modifier = Modifier.fillMaxWidth()
            )
        }
        state.feedUiModel?.let {
            FeedStatusCard(
                uiModel = it,
                onClick = { rootComponent.openTurningSettings() },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SecondaryStatusColumn(
    state: ManualTurningState,
    rootComponent: ManualRootComponent,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        state.virtualLimitsUiModel?.let {
            VirtualLimitsStatusView(
                virtualLimits = it,
                modifier = Modifier.fillMaxWidth(),
                onClick = { rootComponent.openVirtualLimits() }
            )
        }
        state.simpleCycleUiModel?.let {
            with(it.simpleCycleParameters) {
                SimpleCycleStatusUi(
                    simpleCycleParameters = this,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { rootComponent.openSimpleCycles(simpleCycle) }
                )
            }
        }
    }
}
