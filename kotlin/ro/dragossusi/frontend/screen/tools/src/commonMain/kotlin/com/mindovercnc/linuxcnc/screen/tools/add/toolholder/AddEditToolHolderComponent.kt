package com.mindovercnc.linuxcnc.screen.tools.add.toolholder

import com.mindovercnc.linuxcnc.screen.AppScreenComponent
import com.mindovercnc.linuxcnc.screen.tools.add.AddEditItemComponent
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolHolder
import ro.dragossusi.data.lathetools.api.model.ToolHolderType

interface AddEditToolHolderComponent :
    AppScreenComponent<AddEditToolHolderState>, AddEditItemComponent<ToolHolder> {
    fun setHolderNumber(value: Int)
    fun setHolderType(value: ToolHolderType)
    fun setLatheTool(value: LatheTool)
}
