package com.mindovercnc.linuxcnc.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntSize
import kotlin.math.min

/**
 * 2D world-to-screen camera transform.
 *
 * Screen position = `world * pixelsPerUnit + translate`.
 * World position  = `(screen - translate) / pixelsPerUnit`.
 */
data class Camera2D(
    val pixelsPerUnit: Float = 1f,
    val translate: Offset = Offset.Zero,
    val viewportSize: IntSize = IntSize.Zero,
) {
    fun worldToScreen(world: Offset): Offset = Offset(
        x = world.x * pixelsPerUnit + translate.x,
        y = world.y * pixelsPerUnit + translate.y,
    )

    fun screenToWorld(screen: Offset): Offset {
        val ppu = pixelsPerUnit.takeIf { it > 0f } ?: 1f
        return Offset(
            x = (screen.x - translate.x) / ppu,
            y = (screen.y - translate.y) / ppu,
        )
    }

    /** Returns a stroke width in world units that renders as [screenPx] on screen. */
    fun worldStrokeWidth(screenPx: Float): Float {
        val ppu = pixelsPerUnit.takeIf { it > 0f } ?: 1f
        return screenPx / ppu
    }

    fun panBy(delta: Offset): Camera2D = copy(translate = translate + delta)

    /**
     * Zooms to [newPixelsPerUnit] keeping [pivot] (in screen coordinates) anchored
     * to the same world point.
     */
    fun zoomTo(newPixelsPerUnit: Float, pivot: Offset = viewportCenter()): Camera2D {
        if (newPixelsPerUnit <= 0f || pixelsPerUnit <= 0f) return this
        val worldAtPivot = screenToWorld(pivot)
        val newTranslate = Offset(
            x = pivot.x - worldAtPivot.x * newPixelsPerUnit,
            y = pivot.y - worldAtPivot.y * newPixelsPerUnit,
        )
        return copy(pixelsPerUnit = newPixelsPerUnit, translate = newTranslate)
    }

    fun viewportCenter(): Offset = Offset(
        x = viewportSize.width / 2f,
        y = viewportSize.height / 2f,
    )

    inline fun applyTo(drawScope: DrawScope, crossinline block: DrawScope.() -> Unit) {
        drawScope.withTransform({
            translate(left = translate.x, top = translate.y)
            scale(scaleX = pixelsPerUnit, scaleY = pixelsPerUnit, pivot = Offset.Zero)
        }) {
            block()
        }
    }

    companion object {
        /**
         * Computes a [Camera2D] that fits [worldBounds] inside [viewportSize]
         * with [paddingPx] margin on all sides.
         */
        fun fitBounds(
            worldBounds: Rect,
            viewportSize: IntSize,
            paddingPx: Float = 80f,
        ): Camera2D {
            if (viewportSize.width <= 0 || viewportSize.height <= 0) {
                return Camera2D(viewportSize = viewportSize)
            }
            val availW = (viewportSize.width - paddingPx).coerceAtLeast(1f)
            val availH = (viewportSize.height - paddingPx).coerceAtLeast(1f)
            val boundsW = worldBounds.width
            val boundsH = worldBounds.height

            val ppu = when {
                boundsW > 0f && boundsH > 0f -> min(availW / boundsW, availH / boundsH)
                boundsW > 0f -> availW / boundsW
                boundsH > 0f -> availH / boundsH
                else -> 1f
            }.takeIf { it.isFinite() && it > 0f } ?: 1f

            val centerWorld = worldBounds.center
            val translate = Offset(
                x = viewportSize.width / 2f - centerWorld.x * ppu,
                y = viewportSize.height / 2f - centerWorld.y * ppu,
            )
            return Camera2D(
                pixelsPerUnit = ppu,
                translate = translate,
                viewportSize = viewportSize,
            )
        }
    }
}
