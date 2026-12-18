package com.mindovercnc.linuxcnc.actor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.mindovercnc.linuxcnc.canvas.Canvas2DScope
import com.mindovercnc.linuxcnc.canvas.CanvasActor
import org.jetbrains.skia.Paint
import org.jetbrains.skia.TextLine

open class RulerActor(
    private val placement: Placement,
    private val pixelPerUnit: Float,
    private val minValue: Double,
    private val maxValue: Double,
    private val diameterMode: Boolean = false,
    private val thickness: Float = 1f,
    private val shortLineLength: Float = 6f,
    private val longLineLength: Float = 12f,
    private val lineColor: Color? = null,
    private val lastTickColor: Color = Color.Red,
) : CanvasActor {

    enum class Placement {
        Top, Bottom, Left, Right
    }

    override fun Canvas2DScope.drawInto(drawScope: DrawScope) {
        val ppu = pixelPerUnit.takeIf { it.isFinite() && it > 0f } ?: return
        val rangeStart = minValue.toInt()
        val rangeEnd = maxValue.toInt()
        if (rangeStart == 0 && rangeEnd == 0) return

        // Choose a clean step so adjacent ticks are at least ~6px apart.
        val increment = when {
            ppu >= 6f -> 1
            ppu >= 1.2f -> 5
            ppu >= 0.6f -> 10
            ppu >= 0.24f -> 25
            ppu >= 0.12f -> 50
            else -> 100
        }

        val resolvedColor = lineColor ?: contentColor
        val textSize = SkiKoFonts.default.size * drawScope.density

        Paint().use { textPaint ->
            textPaint.color = resolvedColor.toArgb()
            SkiKoFonts.default.makeWithSize(textSize).use { scaledFont ->
                for (aValue in 0..rangeEnd step increment) {
                    drawTick(
                        aValue = aValue,
                        increment = increment,
                        diameterMode = diameterMode,
                        isLast = aValue == rangeEnd,
                        resolvedColor = resolvedColor,
                        textPaint = textPaint,
                        scaledFont = scaledFont,
                        drawScope = drawScope,
                    )
                }

                for (aValue in -increment downTo rangeStart step increment) {
                    drawTick(
                        aValue = aValue,
                        increment = increment,
                        diameterMode = diameterMode,
                        isLast = aValue == rangeStart,
                        resolvedColor = resolvedColor,
                        textPaint = textPaint,
                        scaledFont = scaledFont,
                        drawScope = drawScope,
                    )
                }
            }
        }
    }

    private fun drawTick(
        aValue: Int,
        increment: Int,
        diameterMode: Boolean,
        isLast: Boolean,
        resolvedColor: Color,
        textPaint: Paint,
        scaledFont: org.jetbrains.skia.Font,
        drawScope: DrawScope,
    ) {
        val tickLength = when {
            isLast -> longLineLength
            aValue.mod(10 * increment) == 0 -> longLineLength
            aValue.mod(5 * increment) == 0 -> (longLineLength + shortLineLength) / 2
            else -> shortLineLength
        }

        val tickStartOffset = when (placement) {
            Placement.Top -> Offset(aValue * pixelPerUnit, 0f)
            Placement.Bottom -> Offset(aValue * pixelPerUnit, drawScope.size.height)
            Placement.Left -> Offset(0f, aValue * pixelPerUnit)
            Placement.Right -> Offset(drawScope.size.width, aValue * pixelPerUnit)
        }

        val tickEndOffset = when (placement) {
            Placement.Top -> Offset(tickStartOffset.x, tickStartOffset.y + tickLength)
            Placement.Bottom -> Offset(tickStartOffset.x, tickStartOffset.y - tickLength)
            Placement.Left -> Offset(tickStartOffset.x + tickLength, tickStartOffset.y)
            Placement.Right -> Offset(tickStartOffset.x - tickLength, tickStartOffset.y)
        }

        drawScope.drawLine(
            start = tickStartOffset,
            end = tickEndOffset,
            color = if (isLast) lastTickColor else resolvedColor,
            strokeWidth = thickness,
            cap = StrokeCap.Round,
        )

        if (tickLength == longLineLength) {
            val value = if (diameterMode) aValue * 2 else aValue
            val label = value.toString()
            val textOffset = getTextOffset(label, value, placement, tickEndOffset)
            drawScope.drawIntoCanvas { canvas ->
                TextLine.make(label, scaledFont).use { textLine ->
                    canvas.nativeCanvas.drawTextLine(
                        textLine,
                        textOffset.x,
                        textOffset.y,
                        textPaint,
                    )
                }
            }
        }
    }

    private fun getTextOffset(
        label: String,
        value: Int,
        placement: Placement,
        tickEndOffset: Offset,
    ): Offset {
        return when (placement) {
            Placement.Top -> Offset(tickEndOffset.x - 4f * label.length, tickEndOffset.y + 12f)
            Placement.Bottom -> Offset(tickEndOffset.x - 4f * label.length, tickEndOffset.y - 4f)
            Placement.Left -> Offset(tickEndOffset.x + 4f, tickEndOffset.y + 4f)
            Placement.Right -> {
                val xOffset = when (label.length) {
                    1 -> 10f
                    2 -> 18f
                    3 -> if (value < 0) 22f else 26f
                    4 -> 30f
                    else -> 0f
                }
                Offset(tickEndOffset.x - xOffset, tickEndOffset.y + 4f)
            }
        }
    }
}
