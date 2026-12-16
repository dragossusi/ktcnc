package com.mindovercnc.linuxcnc.screen.tools.add.lathetool

import com.mindovercnc.linuxcnc.screen.AppScreenComponent
import com.mindovercnc.linuxcnc.screen.tools.add.AddEditItemComponent
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolType
import ro.dragossusi.model.SpindleDirection
import ro.dragossusi.model.TipOrientation

interface AddEditLatheToolComponent :
    AppScreenComponent<AddEditLatheToolState>, AddEditItemComponent<LatheTool> {

    fun setToolId(value: Int)
    fun setToolType(value: ToolType)
    fun setCuttingInsert(value: CuttingInsert)
    fun setToolOrientation(orientation: TipOrientation)
    fun setFrontAngle(value: Int)
    fun setBackAngle(value: Int)
    fun setSpindleDirection(value: SpindleDirection)
    fun setMinBoreDiameter(value: Double)
    fun setBladeWidth(value: Double)
    fun setMaxXDepth(value: Double)
    fun setMaxZDepth(value: Double)
    fun setToolDiameter(value: Double)
    fun setMinThreadPitch(value: Double)
    fun setMaxThreadPitch(value: Double)
}
