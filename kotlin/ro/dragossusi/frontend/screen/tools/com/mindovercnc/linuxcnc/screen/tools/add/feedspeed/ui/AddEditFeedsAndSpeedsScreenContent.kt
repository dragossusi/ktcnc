package com.mindovercnc.linuxcnc.screen.tools.add.feedspeed.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.listitem.DropDownSetting
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.tools.add.feedspeed.AddEditFeedsAndSpeedsComponent
import com.mindovercnc.linuxcnc.screen.tools.add.feedspeed.AddEditFeedsAndSpeedsState
import com.mindovercnc.linuxcnc.widgets.AdaptiveTwoPaneLayout
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import com.mindovercnc.linuxcnc.widgets.NumericInputWithUnit
import ro.dragossusi.model.MaterialCategory

@Composable
fun AddEditFeedsAndSpeedsScreenUi(
    component: AddEditFeedsAndSpeedsComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()

    AdaptiveTwoPaneLayout(
        firstLabel = "Material",
        secondLabel = "Feeds & Speeds",
        initialSplit = 0.36f,
        firstMinSize = 280.dp,
        secondMinSize = 320.dp,
        modifier = modifier,
        firstPane = {
            Properties(
                state = state,
                modifier = Modifier.fillMaxSize(),
            )
        },
        secondPane = {
            ExpressivePanelCard(modifier = Modifier.fillMaxSize()) {
                ExpressivePanelHeader(
                    icon = Icons.Rounded.Speed,
                    title = "Feeds & Speeds Ranges",
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Column(
                    modifier = Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RangeView(
                        title = "Depth of Cut (ap)",
                        min = state.minAp.toString(),
                        minType = InputType.MIN_AP,
                        onMinChanged = { it.toDoubleOrNull()?.let(component::setMinAp) },
                        max = state.maxAp.toString(),
                        maxType = InputType.MAX_AP,
                        onMaxChanged = { it.toDoubleOrNull()?.let(component::setMaxAp) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    RangeView(
                        title = "Feed Rate (fn)",
                        min = state.minFn.toString(),
                        minType = InputType.MIN_FN,
                        onMinChanged = { it.toDoubleOrNull()?.let(component::setMinFn) },
                        max = state.maxFn.toString(),
                        maxType = InputType.MAX_FN,
                        onMaxChanged = { it.toDoubleOrNull()?.let(component::setMaxFn) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    RangeView(
                        title = "Cutting Speed (vc)",
                        min = state.minVc.toString(),
                        minType = InputType.MIN_VC,
                        onMinChanged = { it.toIntOrNull()?.let(component::setMinVc) },
                        max = state.maxVc.toString(),
                        maxType = InputType.MAX_VC,
                        onMaxChanged = { it.toIntOrNull()?.let(component::setMaxVc) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
    )
}

private val inputModifier = Modifier.width(136.dp)

@Composable
private fun Properties(
    state: AddEditFeedsAndSpeedsState,
    modifier: Modifier = Modifier,
) {
    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Category,
            title = "Material Properties",
            badge = state.materialCategory?.name,
        )
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.materialName,
                onValueChange = {},
                label = { Text("Material") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
            )
            DropDownSetting(
                modifier = Modifier.fillMaxWidth(),
                settingName = "Category",
                items = MaterialCategory.entries,
                dropDownWidth = 150.dp,
                selectedItem = state.materialCategory,
                onValueChanged = {},
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RangeView(
    title: String,
    min: String,
    minType: InputType,
    onMinChanged: (String) -> Unit,
    max: String,
    maxType: InputType,
    onMaxChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Min",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                NumericInputWithUnit(
                    value = min,
                    inputType = minType,
                    verticalAlignment = Alignment.CenterVertically,
                    onValueChanged = onMinChanged,
                    modifier = inputModifier,
                )
                Text(
                    text = "Max",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                NumericInputWithUnit(
                    value = max,
                    inputType = maxType,
                    verticalAlignment = Alignment.CenterVertically,
                    onValueChanged = onMaxChanged,
                    modifier = inputModifier,
                )
            }
        }
    }
}
