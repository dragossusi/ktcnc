package com.mindovercnc.linuxcnc.screen.tools.add.toolholder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mindovercnc.linuxcnc.listitem.ValueSetting
import com.mindovercnc.linuxcnc.numpad.data.InputType
import com.mindovercnc.linuxcnc.screen.tools.add.toolholder.AddEditToolHolderComponent
import com.mindovercnc.linuxcnc.screen.tools.add.toolholder.AddEditToolHolderState
import com.mindovercnc.linuxcnc.screen.tools.list.tabs.ui.LatheToolView
import com.mindovercnc.linuxcnc.screen.tools.root.ToolsRootComponent
import com.mindovercnc.linuxcnc.widgets.AdaptiveTwoPaneLayout
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelCard
import com.mindovercnc.linuxcnc.widgets.ExpressivePanelHeader
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolHolderType
import scroll.draggableScroll

@Composable
fun AddEditToolHolderScreenUi(
    rootComponent: ToolsRootComponent,
    component: AddEditToolHolderComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsState()
    if (state.isFinished) {
        LaunchedEffect(Unit) { rootComponent.navigateUp() }
    }
    AddEditToolHolderScreenUi(
        state = state,
        onHolderNumber = component::setHolderNumber,
        onHolderType = component::setHolderType,
        onLatheTool = component::setLatheTool,
        modifier = modifier,
    )
}

@Composable
private fun AddEditToolHolderScreenUi(
    state: AddEditToolHolderState,
    onHolderNumber: (Int) -> Unit,
    onHolderType: (ToolHolderType) -> Unit,
    onLatheTool: (LatheTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptiveTwoPaneLayout(
        firstLabel = "Holder Type",
        secondLabel = "Mount Tool",
        initialSplit = 0.5f,
        firstMinSize = 300.dp,
        secondMinSize = 300.dp,
        modifier = modifier,
        firstPane = {
            StartContent(
                state = state,
                onHolderNumber = onHolderNumber,
                onHolderType = onHolderType,
                modifier = Modifier.fillMaxSize(),
            )
        },
        secondPane = {
            EndContent(
                state = state,
                onLatheTool = onLatheTool,
                modifier = Modifier.fillMaxSize(),
            )
        },
    )
}

@Composable
private fun StartContent(
    state: AddEditToolHolderState,
    onHolderNumber: (Int) -> Unit,
    onHolderType: (ToolHolderType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember { ToolHolderType.entries }
    val holdersScrollState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Handyman,
            title = "Tool Holder Type",
            badge = state.holderNumber?.let { "#$it" },
        )
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

        if (state.holderNumber == null) {
            ValueSetting(
                settingName = "Holder #",
                value = "0",
                inputType = InputType.TOOL_HOLDER_NO,
                onValueChanged = {
                    val doubleValue = it.toDoubleOrNull() ?: return@ValueSetting
                    onHolderNumber(doubleValue.toInt())
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                inputModifier = Modifier.width(100.dp),
            )
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }

        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize().draggableScroll(holdersScrollState, scope),
            state = holdersScrollState,
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            columns = GridCells.Adaptive(130.dp),
        ) {
            items(items) { item ->
                ToolHolderView(
                    type = item,
                    onClick = onHolderType,
                    isSelected = item == state.type,
                )
            }
        }
    }
}

@Composable
private fun EndContent(
    state: AddEditToolHolderState,
    onLatheTool: (LatheTool) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val toolsScrollState = rememberLazyListState()

    ExpressivePanelCard(modifier = modifier) {
        ExpressivePanelHeader(
            icon = Icons.Rounded.Build,
            title = "Unmounted Lathe Tools",
            badge = "${state.unmountedLatheTools.size}",
        )
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

        if (state.unmountedLatheTools.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No unmounted tools of this type",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().draggableScroll(toolsScrollState, scope),
                state = toolsScrollState,
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(state.unmountedLatheTools) { index, item ->
                    LatheToolView(
                        latheTool = item,
                        onSelected = onLatheTool,
                        isSelected = item == state.latheTool,
                    )
                    if (index != state.unmountedLatheTools.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            thickness = 0.5.dp,
                        )
                    }
                }
            }
        }
    }
}
