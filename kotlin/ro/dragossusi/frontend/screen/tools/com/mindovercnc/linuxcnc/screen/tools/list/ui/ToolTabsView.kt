package com.mindovercnc.linuxcnc.screen.tools.list.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.mindovercnc.linuxcnc.screen.tools.list.ToolsListComponent
import com.mindovercnc.linuxcnc.widgets.ExpressiveConnectedButtonGroup

@Composable
fun ToolTabsView(
    currentTab: ToolsListComponent.Config,
    onTabSelected: (ToolsListComponent.Config) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries = remember {
        listOf(
            ToolsListComponent.Config.Holders,
            ToolsListComponent.Config.Lathe,
            ToolsListComponent.Config.CuttingInserts,
        )
    }

    ExpressiveConnectedButtonGroup(
        options = entries,
        selectedOption = currentTab,
        onOptionSelected = onTabSelected,
        label = { it.tabTitle },
        modifier = modifier,
    )
}
