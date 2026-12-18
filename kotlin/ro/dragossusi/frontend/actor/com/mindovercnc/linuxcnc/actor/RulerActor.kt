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
import org.jetbrains.skia.Font
import org.jetbrains.skia.Paint
import org.jetbrains.skia.TextLine
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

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
        drawVisible(drawScope, viewportTranslate = null, overridePixelsPerUnit = pixelPerUnit)
    }

    /**
     * Draws only the ruler ticks visible within the current viewport.
     * [viewportTranslate] is the canvas translation along this ruler's axis (`translate.x` for
     * Top/Bottom, `translate.y` for Left/Right).
     */
    fun Canvas2DScope.drawVisible(
        drawScope: DrawScope,
        viewportTranslate: Float?,
        overridePixelsPerUnit: Float = pixelPerUnit,
    ) {
        val ppu = overridePixelsPerUnit.takeIf { it.isFinite() && it > 0f } ?: return
        if (minValue == 0.0 && maxValue == 0.0) return
        if (minValue >= maxValue) return

        val isHorizontal = placement == Placement.Top || placement == Placement.Bottom
        val viewportExtent = if (isHorizontal) drawScope.size.width else drawScope.size.height
        if (viewportExtent <= 0f) return

        // Determine the visible world interval along this ruler's axis.
        val visibleMin: Double
        val visibleMax: Double
        if (viewportTranslate != null) {
            val marginPx = 48f
            val visStart = ((-viewportTranslate - marginPx) / ppu).toDouble()
            val visEnd = ((viewportExtent - viewportTranslate + marginPx) / ppu).toDouble()
            visibleMin = max(minValue, min(visStart, visEnd))
            visibleMax = min(maxValue, max(visStart, visEnd))
        } else {
            visibleMin = minValue
            visibleMax = maxValue
        }
        if (visibleMin > visibleMax) return

        // Choose a clean 1-2-5 step so adjacent minor ticks are at least ~8px apart.
        val minStepWorld = 8.0 / ppu
        val minorStep = niceStep(minStepWorld)
        val firstIndex = ceil(visibleMin / minorStep).toLong()
        val lastIndex = floor(visibleMax / minorStep).toLong()
        if (lastIndex < firstIndex) return

        // Safety cap to guarantee O(1) bounded work even for pathological inputs.
        val tickCount = lastIndex - firstIndex + 1
        if (tickCount > 400) return

        val resolvedColor = lineColor ?: contentColor
        val argb = resolvedColor.toArgb()
        if (sharedPaint.color != argb) {
            sharedPaint.color = argb
        }
        val density = drawScope.density
        val decimals = max(0, (-floor(log10(minorStep * 10.0))).toInt())

        for (idx in firstIndex..lastIndex) {
            val worldVal = idx * minorStep
            val isMajor = idx % 10L == 0L
            val isMid = !isMajor && idx % 5L == 0L
            val isBoundary =
                abs(worldVal - minValue) < minorStep * 0.25 ||
                    abs(worldVal - maxValue) < minorStep * 0.25

            val tickLength = when {
                isBoundary || isMajor -> longLineLength
                isMid -> (longLineLength + shortLineLength) / 2f
                else -> shortLineLength
            }

            val coordPx = (worldVal * ppu).toFloat()
            val tickStartOffset = when (placement) {
                Placement.Top -> Offset(coordPx, 0f)
                Placement.Bottom -> Offset(coordPx, drawScope.size.height)
                Placement.Left -> Offset(0f, coordPx)
                Placement.Right -> Offset(drawScope.size.width, coordPx)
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
                color = if (isBoundary) lastTickColor else resolvedColor,
                strokeWidth = thickness,
                cap = StrokeCap.Butt,
            )

            if (isMajor || isBoundary) {
                val displayVal = if (diameterMode) worldVal * 2.0 else worldVal
                val label = formatTickLabel(displayVal, decimals)
                val textOffset = getTextOffset(label, displayVal, placement, tickEndOffset)
                val textLine = getSharedTextLine(label, density)
                drawScope.drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawTextLine(
                        textLine,
                        textOffset.x,
                        textOffset.y,
                        sharedPaint,
                    )
                }
            }
        }
    }

    private fun niceStep(minStep: Double): Double {
        if (minStep <= 0.0 || !minStep.isFinite()) return 1.0
        val exponent = floor(log10(minStep))
        val base = 10.0.pow(exponent)
        val fraction = minStep / base
        val niceFraction = when {
            fraction <= 1.0 -> 1.0
            fraction <= 2.0 -> 2.0
            fraction <= 5.0 -> 5.0
            else -> 10.0
        }
        return niceFraction * base
    }

    private fun formatTickLabel(value: Double, decimals: Int): String {
        val cleaned = if (abs(value) < 1e-9) 0.0 else value
        if (decimals == 0) {
            return cleaned.roundToInt().toString()
        }
        val formatted = "%.${decimals}f".format(java.util.Locale.US, cleaned)
        return formatted.trimEnd('0').trimEnd('.')
    }

    private fun getTextOffset(
        label: String,
        value: Double,
        placement: Placement,
        tickEndOffset: Offset,
    ): Offset {
        return when (placement) {
            Placement.Top -> Offset(tickEndOffset.x - 4f * label.length, tickEndOffset.y + 12f)
            Placement.Bottom -> Offset(tickEndOffset.x - 4f * label.length, tickEndOffset.y - 4f)
            Placement.Left -> Offset(tickEndOffset.x + 4f, tickEndOffset.y + 4f)
            Placement.Right -> {
                val xOffset = 7f * label.length + if (value < 0) 2f else 4f
                Offset(tickEndOffset.x - xOffset, tickEndOffset.y + 4f)
            }
        }
    }

    companion object {
        private val sharedPaint = Paint()
        private var sharedDensity = -1f
        private var sharedFont: Font? = null
        private val sharedLabelCache = HashMap<String, TextLine>()

        private fun getSharedTextLine(label: String, density: Float): TextLine {
            if (sharedDensity != density || sharedFont == null) {
                sharedLabelCache.values.forEach { it.close() }
                sharedLabelCache.clear()
                sharedFont?.close()
                sharedFont = SkiKoFonts.default.makeWithSize(SkiKoFonts.default.size * density)
                sharedDensity = density
            }
            if (sharedLabelCache.size > 512) {
                sharedLabelCache.values.forEach { it.close() }
                sharedLabelCache.clear()
            }
            return sharedLabelCache.getOrPut(label) {
                TextLine.make(label, sharedFont!!)
            }
        }
    }
}
