package com.mindovercnc.linuxcnc.actor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.mindovercnc.linuxcnc.canvas.Canvas2DScope
import com.mindovercnc.linuxcnc.canvas.CanvasActor
import org.jetbrains.skia.Font
import org.jetbrains.skia.Paint
import org.jetbrains.skia.TextLine

enum class OffsetPlacement {
    BottomLeft,
    StartCenter,
    EndCenter,
    TopCenter,
    BottomCenter
}

class TextActor(
    private val text: String,
    private val offset: Offset,
    private val offsetPlacement: OffsetPlacement = OffsetPlacement.BottomLeft,
    private val font: Font = SkiKoFonts.default,
    private val paint: Paint = Paint()
) : CanvasActor {
    private var cachedDensity: Float = -1f
    private var cachedTextLine: TextLine? = null
    private var cachedOffset: Offset = offset

    override fun Canvas2DScope.drawInto(drawScope: DrawScope) {
        val density = drawScope.density
        val textLine =
            if (cachedTextLine != null && cachedDensity == density) {
                cachedTextLine!!
            } else {
                cachedTextLine?.close()
                val textSize = font.size * density
                val line = font.makeWithSize(textSize).use { scaledFont ->
                    TextLine.make(text, scaledFont)
                }
                cachedDensity = density
                cachedTextLine = line
                cachedOffset = when (offsetPlacement) {
                    OffsetPlacement.TopCenter -> Offset(offset.x - line.width / 2f, offset.y + line.height)
                    OffsetPlacement.BottomCenter -> Offset(offset.x - line.width / 2f, offset.y)
                    OffsetPlacement.StartCenter -> Offset(offset.x, offset.y + line.height / 2f)
                    OffsetPlacement.EndCenter -> Offset(offset.x - line.width, offset.y + line.height / 2f)
                    else -> offset
                }
                line
            }

        drawScope.drawIntoCanvas {
            it.nativeCanvas.drawTextLine(
                textLine,
                cachedOffset.x,
                cachedOffset.y,
                paint,
            )
        }
    }
}
