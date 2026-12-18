package com.mindovercnc.linuxcnc.screen.manual.virtuallimits.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.manual.virtuallimits.VirtualLimitsComponent
import com.mindovercnc.linuxcnc.screen.manual.virtuallimits.VirtualLimitsState
import com.mindovercnc.linuxcnc.widgets.ExpressiveConnectedButtonGroup
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import com.mindovercnc.linuxcnc.widgets.NumericInputWithUnit
import ro.dragossusi.format.toFixedDigitsString

@Composable
fun VirtualLimitsScreenUi(
    component: VirtualLimitsComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()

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
                    AxisLimitsPanel(
                        state = state,
                        component = component,
                        modifier = Modifier.weight(1.35f),
                    )
                    ZPlusReferencePanel(
                        state = state,
                        component = component,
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
                    AxisLimitsPanel(
                        state = state,
                        component = component,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ZPlusReferencePanel(
                        state = state,
                        component = component,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun AxisLimitsPanel(
    state: VirtualLimitsState,
    component: VirtualLimitsComponent,
    modifier: Modifier = Modifier,
) {
    val activeCount =
        listOf(
            state.xMinusActive,
            state.xPlusActive,
            state.zMinusActive,
            state.zPlusActive,
        ).count { it }

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Straighten,
            title = "Axis Virtual Limits",
            badge = if (activeCount == 0) "None active" else "$activeCount active",
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            LimitRow(
                axisDirection = "X-",
                active = state.xMinusActive,
                value = state.xMinus,
                inputType = InputType.VIRTUAL_LIMIT_X_MINUS,
                onActiveChange = component::setXMinusActive,
                onValueChanged = component::setXMinus,
                onTeachIn = component::teachInXMinus,
            )
            LimitRow(
                axisDirection = "X+",
                active = state.xPlusActive,
                value = state.xPlus,
                inputType = InputType.VIRTUAL_LIMIT_X_PLUS,
                onActiveChange = component::setXPlusActive,
                onValueChanged = component::setXPlus,
                onTeachIn = component::teachInXPlus,
            )
            LimitRow(
                axisDirection = "Z-",
                active = state.zMinusActive,
                value = state.zMinus,
                inputType = InputType.VIRTUAL_LIMIT_Z_MINUS,
                onActiveChange = component::setZMinusActive,
                onValueChanged = component::setZMinus,
                onTeachIn = component::teachInZMinus,
            )
            LimitRow(
                axisDirection = "Z+",
                active = state.zPlusActive,
                value = state.zPlus,
                inputType = InputType.VIRTUAL_LIMIT_Z_PLUS,
                onActiveChange = component::setZPlusActive,
                onValueChanged = component::setZPlus,
                onTeachIn = component::teachInZPlus,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LimitRow(
    axisDirection: String,
    active: Boolean,
    value: Double,
    inputType: InputType,
    onActiveChange: (Boolean) -> Unit,
    onValueChanged: (Double) -> Unit,
    onTeachIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        else MaterialTheme.colorScheme.surfaceContainerHigh
    val border =
        if (active) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = border,
        onClick = { onActiveChange(!active) },
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Switch(checked = active, onCheckedChange = onActiveChange)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color =
                        if (active) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor =
                        if (active) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(48.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        Text(
                            text = axisDirection,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            NumericInputWithUnit(
                value = value.toFixedDigitsString(),
                inputType = inputType,
                enabled = active,
                modifier = Modifier.width(150.dp),
                onValueChanged = {
                    val parsed = it.toDoubleOrNull() ?: return@NumericInputWithUnit
                    onValueChanged(parsed)
                },
            )

            FilledTonalButton(
                enabled = active,
                onClick = onTeachIn,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Teach In $axisDirection")
            }
        }
    }
}

@Composable
private fun ZPlusReferencePanel(
    state: VirtualLimitsState,
    component: VirtualLimitsComponent,
    modifier: Modifier = Modifier,
) {
    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.PrecisionManufacturing,
            title = "Z+ Reference Mode",
            badge = if (state.zPlusIsToolRelated) "Tool Tip" else "Tailstock",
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
                selectedOption = state.zPlusIsToolRelated,
                onOptionSelected = component::setZPlusToolRelated,
                label = { if (it) "Tool Tip Limit" else "Tailstock Limit" },
                modifier = Modifier.fillMaxWidth(),
            )

            ReferenceOptionCard(
                title = "Tool Tip Limit",
                description = "Restricts Z+ travel relative to the active cutting tool tip.",
                selected = state.zPlusIsToolRelated,
                onClick = { component.setZPlusToolRelated(true) },
            )
            ReferenceOptionCard(
                title = "Tailstock Limit",
                description = "Restricts Z+ carriage travel to maintain clearance from the tailstock.",
                selected = !state.zPlusIsToolRelated,
                onClick = { component.setZPlusToolRelated(false) },
            )
        }
    }
}

@Composable
private fun ReferenceOptionCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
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
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
