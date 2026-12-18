package com.mindovercnc.linuxcnc.screen.tools.add.cuttinginsert.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.listitem.DropDownSetting
import com.mindovercnc.linuxcnc.listitem.ValueSetting
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.tools.add.cuttinginsert.AddEditCuttingInsertComponent
import com.mindovercnc.linuxcnc.screen.tools.add.cuttinginsert.AddEditCuttingInsertState
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.cuttinginsert.ui.FeedsAndSpeedsTable
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.cuttinginsert.ui.StandardInsert
import com.mindovercnc.linuxcnc.screen.tools.root.ToolsRootComponent
import com.mindovercnc.linuxcnc.widgets.AdaptiveTwoPaneLayout
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import ro.dragossusi.data.lathetools.api.model.MadeOf

@Composable
fun AddEditCuttingInsertScreenUi(
    rootComponent: ToolsRootComponent,
    component: AddEditCuttingInsertComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()

    AdaptiveTwoPaneLayout(
        firstLabel = "Properties",
        secondLabel = "Feeds & Speeds",
        initialSplit = 0.38f,
        firstMinSize = 280.dp,
        secondMinSize = 320.dp,
        modifier = modifier,
        firstPane = {
            Properties(
                state = state,
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        },
        secondPane = {
            ExpressivePanelCard(modifier = Modifier.fillMaxSize()) {
                ExpressivePanelHeader(
                    icon = Icons.Rounded.Speed,
                    title = "Feeds & Speeds",
                    badge = "${state.feedsAndSpeedsList.size}",
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                FeedsAndSpeedsTable(
                    feedsAndSpeedsList = state.feedsAndSpeedsList,
                    onDelete = {},
                    onEdit = rootComponent::editFeedsAndSpeeds,
                )
            }
        },
    )
}

private val inputModifier = Modifier.width(100.dp)

@Composable
private fun Properties(
    state: AddEditCuttingInsertState,
    component: AddEditCuttingInsertComponent,
    modifier: Modifier = Modifier,
) {
    val madeOfList = remember { MadeOf.entries }

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Tune,
            title = "Insert Properties",
            badge = state.madeOf?.name,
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
            DropDownSetting(
                modifier = Modifier.fillMaxWidth(),
                settingName = "Made Of",
                items = madeOfList,
                dropDownWidth = 150.dp,
                selectedItem = state.madeOf,
                onValueChanged = component::setMadeOf,
            )
            state.madeOf?.let {
                if (state.isCustomGroundTool) {
                    ValueSetting(
                        settingName = "Tip Angle",
                        value = state.tipAngle.toString(),
                        inputType = InputType.TIP_ANGLE,
                        onValueChanged = {
                            val intValue = it.toIntOrNull() ?: return@ValueSetting
                            component.setTipAngle(intValue)
                        },
                        inputModifier = inputModifier,
                    )

                    ValueSetting(
                        settingName = "Tip Radius",
                        value = state.tipRadius.toString(),
                        inputType = InputType.TIP_RADIUS,
                        onValueChanged = {
                            val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                            component.setTipRadius(doubleValue)
                        },
                        inputModifier = inputModifier,
                    )
                } else {
                    StandardInsert(
                        state,
                        insertShapeChange = component::setInsertShape,
                        insertClearanceChange = component::setInsertClearance,
                        toleranceClassChange = component::setToleranceClass,
                        mountingChipBreakerChange = component::setMountingAndChipBreaker,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ValueSetting(
                        settingName = "Tip Radius",
                        value = state.tipRadius.toString(),
                        inputType = InputType.TIP_RADIUS,
                        onValueChanged = {
                            val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                            component.setTipRadius(doubleValue)
                        },
                        inputModifier = inputModifier,
                    )
                }
                ValueSetting(
                    settingName = "Size",
                    value = state.size.toString(),
                    inputType = InputType.INSERT_SIZE,
                    onValueChanged = {
                        val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                        component.setSize(doubleValue)
                    },
                    inputModifier = inputModifier,
                )
            }
        }
    }
}
