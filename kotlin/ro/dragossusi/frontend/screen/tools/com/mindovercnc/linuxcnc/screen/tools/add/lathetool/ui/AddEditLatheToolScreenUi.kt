package com.mindovercnc.linuxcnc.screen.tools.add.lathetool.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.listitem.ValueSetting
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.tools.add.lathetool.AddEditLatheToolComponent
import com.mindovercnc.linuxcnc.screen.tools.add.lathetool.AddEditLatheToolState
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.lathetool.ui.DropDownInserts
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.lathetool.ui.OrientationAnglesCard
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.lathetool.ui.SpindleDirection
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.lathetool.ui.ToolTypeView
import com.mindovercnc.linuxcnc.screen.tools.root.ToolsRootComponent
import com.mindovercnc.linuxcnc.widgets.AdaptiveTwoPaneLayout
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.ToolType
import ro.dragossusi.model.SpindleDirection
import ro.dragossusi.model.TipOrientation
import scroll.draggableScroll

private val inputModifier = Modifier.width(160.dp)

@Composable
fun AddEditLatheToolScreenUi(
    rootComponent: ToolsRootComponent,
    component: AddEditLatheToolComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()
    if (state.isFinished) {
        LaunchedEffect(Unit) { rootComponent.navigateUp() }
    }

    AdaptiveTwoPaneLayout(
        firstLabel = "Tool Type",
        secondLabel = "Properties",
        initialSplit = 0.4f,
        firstMinSize = 280.dp,
        secondMinSize = 320.dp,
        modifier = modifier,
        firstPane = {
            StartContent(component, Modifier.fillMaxSize())
        },
        secondPane = {
            EndContent(component, Modifier.fillMaxSize())
        },
    )
}

@Composable
private fun StartContent(component: AddEditLatheToolComponent, modifier: Modifier = Modifier) {
    val state by component.state.collectAsState()
    val scope = rememberCoroutineScope()
    val toolTypeScrollState = rememberLazyGridState()

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Build,
            title = "Tool Type",
            badge = state.toolType?.name,
        )
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize().draggableScroll(toolTypeScrollState, scope),
            state = toolTypeScrollState,
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            columns = GridCells.Adaptive(130.dp),
        ) {
            items(state.toolTypes.size) { index ->
                ToolTypeView(
                    type = state.toolTypes[index],
                    onClick = component::setToolType,
                    isSelected = state.toolTypes[index] == state.toolType,
                )
            }
        }
    }
}

@Composable
private fun EndContent(component: AddEditLatheToolComponent, modifier: Modifier = Modifier) {
    val toolPropertiesScrollState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val state by component.state.collectAsState()

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Tune,
            title = "Tool Properties",
            badge = state.latheToolId?.let { "T$it" },
        )
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

        if (state.latheToolId == null) {
            ValueSetting(
                settingName = "Lathe Tool ID",
                value = "0",
                inputType = InputType.TOOL_ID,
                onValueChanged = {
                    val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                    component.setToolId(doubleValue.toInt())
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                inputModifier = Modifier.width(100.dp),
            )
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().draggableScroll(toolPropertiesScrollState, scope),
            state = toolPropertiesScrollState,
            contentPadding = PaddingValues(14.dp),
        ) {
            item {
                when (state.toolType) {
                    ToolType.Turning,
                    ToolType.Boring -> {
                        TurningBoringToolProperties(
                            state = state,
                            isBoring = state.toolType == ToolType.Boring,
                            onCuttingInsert = component::setCuttingInsert,
                            onToolOrientation = component::setToolOrientation,
                            onBackAngle = component::setBackAngle,
                            onFrontAngle = component::setFrontAngle,
                            onSpindleDirection = component::setSpindleDirection,
                            onMinBoreDiameter = component::setMinBoreDiameter,
                            onMaxZDepth = component::setMaxZDepth,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    ToolType.Drilling,
                    ToolType.Reaming -> {
                        DrillingReamingToolProperties(
                            state = state,
                            onToolDiameter = component::setToolDiameter,
                            onMaxZDepth = component::setMaxZDepth,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    ToolType.Parting,
                    ToolType.Grooving -> {
                        PartingGroovingToolProperties(
                            state = state,
                            onBladeWidth = component::setBladeWidth,
                            onMaxXDepth = component::setMaxXDepth,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    ToolType.OdThreading,
                    ToolType.IdThreading -> {
                        ThreadingToolProperties(
                            state = state,
                            onMinThreadPitch = component::setMinThreadPitch,
                            onMaxThreadPitch = component::setMaxThreadPitch,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    ToolType.Slotting -> {
                        SlottingToolProperties(
                            state = state,
                            onBladeWidth = component::setBladeWidth,
                            onMaxZDepth = component::setMaxZDepth,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    else -> Unit
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TurningBoringToolProperties(
    state: AddEditLatheToolState,
    isBoring: Boolean = false,
    onCuttingInsert: (CuttingInsert) -> Unit,
    onToolOrientation: (TipOrientation) -> Unit,
    onBackAngle: (Int) -> Unit,
    onFrontAngle: (Int) -> Unit,
    onSpindleDirection: (SpindleDirection) -> Unit,
    onMinBoreDiameter: (Double) -> Unit,
    onMaxZDepth: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        DropDownInserts(
            modifier = Modifier.fillMaxWidth(),
            dropDownWidth = 200.dp,
            settingName = "Insert Type",
            items = state.cuttingInserts,
            selected = state.cuttingInsert,
            onValueChanged = onCuttingInsert,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OrientationAnglesCard(
                state = state,
                orientationSelected = onToolOrientation,
                onBackAngleChanged = onBackAngle,
                onFrontAngleChanged = onFrontAngle,
                modifier = Modifier.widthIn(min = 260.dp, max = 420.dp),
            )
            SpindleDirection(
                selectedDirection = state.spindleDirection,
                onDirectionSelected = onSpindleDirection,
            )
        }
        if (isBoring) {
            ValueSetting(
                settingName = "Min Bore Diameter",
                value = state.minBoreDiameter.toString(),
                inputType = InputType.MIN_BORE_DIAMETER,
                onValueChanged = {
                    val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                    onMinBoreDiameter(doubleValue)
                },
                inputModifier = inputModifier,
            )

            ValueSetting(
                settingName = "Max Z Depth",
                value = state.maxZDepth.toString(),
                inputType = InputType.MAX_Z_DEPTH,
                onValueChanged = {
                    val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                    onMaxZDepth(doubleValue)
                },
                inputModifier = inputModifier,
            )
        }
    }
}

@Composable
private fun DrillingReamingToolProperties(
    state: AddEditLatheToolState,
    onToolDiameter: (Double) -> Unit,
    onMaxZDepth: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ValueSetting(
            settingName = "Tool Diameter",
            value = state.minBoreDiameter.toString(),
            inputType = InputType.TOOL_DIAMETER,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onToolDiameter(doubleValue)
            },
            inputModifier = inputModifier,
        )

        ValueSetting(
            settingName = "Max Z Depth",
            value = state.maxZDepth.toString(),
            inputType = InputType.MAX_Z_DEPTH,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onMaxZDepth(doubleValue)
            },
            inputModifier = inputModifier,
        )
    }
}

@Composable
private fun PartingGroovingToolProperties(
    state: AddEditLatheToolState,
    onBladeWidth: (Double) -> Unit,
    onMaxXDepth: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ValueSetting(
            settingName = "Blade width",
            value = state.bladeWidth.toString(),
            inputType = InputType.BLADE_WIDTH,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onBladeWidth(doubleValue)
            },
            inputModifier = inputModifier,
        )

        ValueSetting(
            settingName = "Max X Depth",
            value = state.maxXDepth.toString(),
            inputType = InputType.MAX_X_DEPTH,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onMaxXDepth(doubleValue)
            },
            inputModifier = inputModifier,
        )
    }
}

@Composable
private fun ThreadingToolProperties(
    state: AddEditLatheToolState,
    onMinThreadPitch: (Double) -> Unit,
    onMaxThreadPitch: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ValueSetting(
            settingName = "Minimum Thread Pitch",
            value = state.minThreadPitch.toString(),
            inputType = InputType.THREADING_MIN_PITCH,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onMinThreadPitch(doubleValue)
            },
            inputModifier = inputModifier,
        )

        ValueSetting(
            settingName = "Maximum Thread Pitch",
            value = state.maxThreadPitch.toString(),
            inputType = InputType.THREADING_MAX_PITCH,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onMaxThreadPitch(doubleValue)
            },
            inputModifier = inputModifier,
        )
    }
}

@Composable
private fun SlottingToolProperties(
    state: AddEditLatheToolState,
    onBladeWidth: (Double) -> Unit,
    onMaxZDepth: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ValueSetting(
            settingName = "Blade width",
            value = state.bladeWidth.toString(),
            inputType = InputType.BLADE_WIDTH,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onBladeWidth(doubleValue)
            },
            inputModifier = inputModifier,
        )

        ValueSetting(
            settingName = "Max Z Depth",
            value = state.maxZDepth.toString(),
            inputType = InputType.MAX_Z_DEPTH,
            onValueChanged = {
                val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                onMaxZDepth(doubleValue)
            },
            inputModifier = inputModifier,
        )
    }
}
