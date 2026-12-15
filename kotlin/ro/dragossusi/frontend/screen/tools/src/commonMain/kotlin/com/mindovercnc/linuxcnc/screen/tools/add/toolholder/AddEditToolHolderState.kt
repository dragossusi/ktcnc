package com.mindovercnc.linuxcnc.screen.tools.add.toolholder

import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolHolderType

data class AddEditToolHolderState(
    val holderNumber: Int? = null,
    val type: ToolHolderType = ToolHolderType.Generic,
    val latheTool: LatheTool? = null,
    val latheToolsList: List<LatheTool> = emptyList(),
    val unmountedLatheTools: List<LatheTool> = emptyList(),
    val isLoading: Boolean = false,
    val isFinished: Boolean = false
)
