package com.mindovercnc.linuxcnc.screen.conversational

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.mindovercnc.linuxcnc.screen.AppScreenComponent

interface ConversationalComponent : AppScreenComponent<ConversationalState> {
    fun onGcodeChanged(text: String)
    fun refreshPreview()
    fun setViewportSize(size: IntSize)
    fun zoomIn(pivot: Offset? = null)
    fun zoomOut(pivot: Offset? = null)
    fun translate(offset: Offset)
    fun center()
}
