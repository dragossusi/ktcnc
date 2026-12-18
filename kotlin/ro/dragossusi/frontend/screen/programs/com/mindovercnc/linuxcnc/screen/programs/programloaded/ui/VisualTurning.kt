package com.mindovercnc.linuxcnc.screen.programs.programloaded.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import com.mindovercnc.linuxcnc.actor.InsertShape
import com.mindovercnc.linuxcnc.actor.ToolActor
import com.mindovercnc.linuxcnc.actor.minus
import com.mindovercnc.linuxcnc.canvas.Canvas2D
import com.mindovercnc.linuxcnc.domain.model.VisualTurningState

@Composable
fun VisualTurning(
    state: VisualTurningState,
    modifier: Modifier = Modifier,
) {
    VisualTurning(
        stateProvider = { state },
        modifier = modifier,
    )
}

@Composable
fun VisualTurning(
    stateProvider: () -> VisualTurningState,
    modifier: Modifier = Modifier,
) {
    val baseToolActor = remember {
        ToolActor(
            insertShape = InsertShape.Rhomb(
                angle = 55,
                height = 1f,
            )
        )
    }

    Canvas2D(modifier.fillMaxSize()) { drawScope ->
        val state = stateProvider()
        val ppu = state.pixelPerUnit.takeIf { it > 0f } ?: 1f

        drawScope.clipRect {
            translate(left = state.translate.x, top = state.translate.y) {
                with(state.pathUiState) { drawInto(this@translate) }
                with(state.referenceActor) { drawInto(this@translate) }

                val relTool = state.toolPosition.minus(state.wcsPosition)
                translate(left = relTool.x * ppu, top = relTool.y * ppu) {
                    rotate(degrees = 30f, pivot = Offset.Zero) {
                        scale(scaleX = ppu, scaleY = ppu, pivot = Offset.Zero) {
                            with(baseToolActor) { drawInto(this@scale) }
                        }
                    }
                }
            }

            translate(left = state.translate.x, top = 0f) {
                with(state.programRulers.top) { drawInto(this@translate) }
                with(state.programRulers.bottom) { drawInto(this@translate) }
            }

            translate(left = 0f, top = state.translate.y) {
                with(state.centerLineActor) { drawInto(this@translate) }
                with(state.programRulers.left) { drawInto(this@translate) }
                with(state.programRulers.right) { drawInto(this@translate) }
            }
        }
    }
}
