package com.mindovercnc.linuxcnc.screen.manual.turningsettings.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.listitem.ValueSetting
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.manual.turningsettings.TurningSettingsComponent
import com.mindovercnc.linuxcnc.screen.manual.turningsettings.TurningSettingsState
import com.mindovercnc.linuxcnc.widgets.ExpressiveConnectedButtonGroup
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import com.mindovercnc.linuxcnc.widgets.NumericInputWithUnit

@Composable
fun TurningSettingsScreenUi(
    screenModel: TurningSettingsComponent,
    modifier: Modifier = Modifier,
) {
    val state by screenModel.state.collectAsState()

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxSize(),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp
            if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    SpindlePanel(
                        state = state,
                        screenModel = screenModel,
                        modifier = Modifier.weight(1f),
                    )
                    FeedPanel(
                        state = state,
                        screenModel = screenModel,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SpindlePanel(
                        state = state,
                        screenModel = screenModel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    FeedPanel(
                        state = state,
                        screenModel = screenModel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SpindlePanel(
    state: TurningSettingsState,
    screenModel: TurningSettingsComponent,
    modifier: Modifier = Modifier,
) {
    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.RotateRight,
            title = "Spindle",
            badge = if (state.isRpmActive) "RPM · G97" else "CSS · G96",
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExpressiveConnectedButtonGroup(
                options = listOf(true, false),
                selectedOption = state.isRpmActive,
                onOptionSelected = { screenModel.setRpmActive(it) },
                label = { if (it) "Constant RPM" else "Surface Speed (CSS)" },
                modifier = Modifier.fillMaxWidth(),
            )

            SelectableSettingCard(
                title = "Constant Spindle Speed (RPM)",
                subtitle = "Fixed revolutions per minute (G97)",
                selected = state.isRpmActive,
                value = state.rpmValue.toString(),
                inputType = InputType.RPM,
                onSelect = { screenModel.setRpmActive(true) },
                onValueChanged = {
                    val doubleValue = it.toDoubleOrNull() ?: return@SelectableSettingCard
                    screenModel.setRpmValue(doubleValue.toInt())
                },
            )

            SelectableSettingCard(
                title = "Constant Surface Speed (CSS)",
                subtitle = "Maintains cutting speed across diameters (G96)",
                selected = !state.isRpmActive,
                value = state.cssValue.toString(),
                inputType = InputType.CSS,
                onSelect = { screenModel.setRpmActive(false) },
                onValueChanged = {
                    val doubleValue = it.toDoubleOrNull() ?: return@SelectableSettingCard
                    screenModel.setCssValue(doubleValue.toInt())
                },
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ValueSetting(
                    settingName = "Maximum Spindle Speed",
                    supportingText = "Clamps RPM when running in CSS mode",
                    value = state.maxSpeed.toString(),
                    inputType = InputType.CSS_MAX_RPM,
                    onValueChanged = {
                        val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                        screenModel.setMaxSpeedValue(doubleValue.toInt())
                    },
                    inputModifier = Modifier.width(156.dp),
                )
            }

            OrientedStopCard(
                checked = state.isOrientActive,
                value = state.orientAngle.toString(),
                onCheckedChange = screenModel::setOrientActive,
                onValueChanged = {
                    val doubleValue = it.toDoubleOrNull() ?: return@OrientedStopCard
                    screenModel.setOrientAngle(doubleValue)
                },
            )
        }
    }
}

@Composable
private fun FeedPanel(
    state: TurningSettingsState,
    screenModel: TurningSettingsComponent,
    modifier: Modifier = Modifier,
) {
    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Speed,
            title = "Feed Rate",
            badge = if (state.isUnitPerRevActive) "G95" else "G94",
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExpressiveConnectedButtonGroup(
                options = listOf(true, false),
                selectedOption = state.isUnitPerRevActive,
                onOptionSelected = { screenModel.setUnitsPerRevActive(it) },
                label = { if (it) "Units / Rev (G95)" else "Units / Min (G94)" },
                modifier = Modifier.fillMaxWidth(),
            )

            SelectableSettingCard(
                title = "Feed per Revolution",
                subtitle = "Synchronized with spindle rotation (G95)",
                selected = state.isUnitPerRevActive,
                value = state.unitsPerRevValue.toString(),
                inputType = InputType.FEED_PER_REV,
                onSelect = { screenModel.setUnitsPerRevActive(true) },
                onValueChanged = {
                    val unitsPerRev = it.toDoubleOrNull() ?: return@SelectableSettingCard
                    screenModel.setUnitsPerRev(unitsPerRev)
                },
            )

            SelectableSettingCard(
                title = "Feed per Minute",
                subtitle = "Constant linear feed rate (G94)",
                selected = !state.isUnitPerRevActive,
                value = state.unitsPerMinValue.toString(),
                inputType = InputType.FEED_PER_MIN,
                onSelect = { screenModel.setUnitsPerRevActive(false) },
                onValueChanged = {
                    val unitsPerMin = it.toDoubleOrNull() ?: return@SelectableSettingCard
                    screenModel.setUnitsPerMin(unitsPerMin)
                },
            )
        }
    }
}

@Composable
private fun SelectableSettingCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    value: String,
    inputType: InputType,
    onSelect: () -> Unit,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.surfaceContainerHigh
    val border =
        if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = border,
        onClick = onSelect,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RadioButton(selected = selected, onClick = onSelect)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            NumericInputWithUnit(
                value = value,
                inputType = inputType,
                modifier = Modifier.width(156.dp),
                onValueChanged = onValueChanged,
            )
        }
    }
}

@Composable
private fun OrientedStopCard(
    checked: Boolean,
    value: String,
    onCheckedChange: (Boolean) -> Unit,
    onValueChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color =
            if (checked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        border =
            if (checked) BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        onClick = { onCheckedChange(!checked) },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Switch(checked = checked, onCheckedChange = onCheckedChange)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = "Oriented Spindle Stop",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Stop spindle at a fixed angular position (M19)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            NumericInputWithUnit(
                value = value,
                inputType = InputType.ORIENTED_STOP,
                enabled = checked,
                modifier = Modifier.width(156.dp),
                onValueChanged = onValueChanged,
            )
        }
    }
}
