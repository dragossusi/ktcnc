package com.mindovercnc.linuxcnc.actor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import com.mindovercnc.linuxcnc.canvas.Canvas2DScope
import com.mindovercnc.linuxcnc.canvas.CanvasActor
import org.jetbrains.skia.Paint

data class ReferenceActor(
    private val radius: Float = 10f,
    private val text: String? = null,
    private val textOffset: Offset = Offset.Zero,
    private val thickness: Float = 1f,
    private val centerPoint: Offset = Offset.Zero,
    private val drawColor: Color? = null,
) : CanvasActor {

    private val boundingRect = Rect(centerPoint, radius)
    private val circleStroke = Stroke(width = thickness)
    private val cachedTextPaint = Paint()
    private val cachedTextActor: TextActor? = text?.let {
        TextActor(
            text = it,
            offset = centerPoint.plus(Offset(radius, -radius)).plus(textOffset),
            paint = cachedTextPaint,
        )
    }

    private val quadrant1 = Path().apply {
        moveTo(centerPoint.x, centerPoint.y)
        lineTo(centerPoint.x + radius, centerPoint.y)
        addArc(boundingRect, 0f, -90f)
        lineTo(centerPoint.x, centerPoint.y)
    }

    private val quadrant3 = Path().apply {
        moveTo(centerPoint.x, centerPoint.y)
        lineTo(centerPoint.x - radius, centerPoint.y)
        addArc(boundingRect, -180f, -90f)
        lineTo(centerPoint.x, centerPoint.y)
    }

    override fun Canvas2DScope.drawInto(drawScope: DrawScope) {
        val resolvedColor = drawColor ?: contentColor
        drawScope.drawCircle(
            color = resolvedColor,
            radius = radius,
            style = circleStroke,
            center = centerPoint,
        )
        drawScope.drawPath(quadrant1, resolvedColor)
        drawScope.drawPath(quadrant3, resolvedColor)
        cachedTextActor?.let { actor ->
            val argb = resolvedColor.toArgb()
            if (cachedTextPaint.color != argb) {
                cachedTextPaint.color = argb
            }
            with(actor) { drawInto(drawScope) }
        }
    }
}
