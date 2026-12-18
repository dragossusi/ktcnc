package com.mindovercnc.linuxcnc.screen.tools.list.tabs.toolholder

import com.mindovercnc.linuxcnc.screen.tools.list.ui.ToolHolderDeleteModel
import ro.dragossusi.data.lathetools.api.model.ToolHolder

data class HoldersToolsState(
    val currentTool: Int = 0,
    val toolHolderDeleteModel: ToolHolderDeleteModel? = null,
    val toolHolders: List<ToolHolder> = emptyList(),
    val isLoading: Boolean = false,
)
