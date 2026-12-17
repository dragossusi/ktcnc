package com.mindovercnc.linuxcnc.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Test

class Camera2DTest {

    @Test
    fun `worldToScreen and screenToWorld are exact inverses`() {
        val camera = Camera2D(
            pixelsPerUnit = 4f,
            translate = Offset(120f, 80f),
            viewportSize = IntSize(800, 600),
        )
        val world = Offset(15.5f, -22.25f)
        val screen = camera.worldToScreen(world)
        val roundTripped = camera.screenToWorld(screen)

        assertEquals(world.x, roundTripped.x, 0.001f)
        assertEquals(world.y, roundTripped.y, 0.001f)
    }

    @Test
    fun `zoomTo keeps pivot world point anchored`() {
        val camera = Camera2D(
            pixelsPerUnit = 2f,
            translate = Offset(100f, 50f),
            viewportSize = IntSize(800, 600),
        )
        val pivot = Offset(300f, 250f)
        val worldBefore = camera.screenToWorld(pivot)

        val zoomed = camera.zoomTo(newPixelsPerUnit = 5f, pivot = pivot)
        val worldAfter = zoomed.screenToWorld(pivot)

        assertEquals(worldBefore.x, worldAfter.x, 0.001f)
        assertEquals(worldBefore.y, worldAfter.y, 0.001f)
    }

    @Test
    fun `fitBounds centers world rectangle inside viewport`() {
        val bounds = Rect(left = -50f, top = 0f, right = 10f, bottom = 30f)
        val camera = Camera2D.fitBounds(
            worldBounds = bounds,
            viewportSize = IntSize(680, 380),
            paddingPx = 80f,
        )

        // Available: 600 x 300, bounds: 60 x 30 -> ppu = 10
        assertEquals(10f, camera.pixelsPerUnit, 0.001f)
        val centerOnScreen = camera.worldToScreen(bounds.center)
        assertEquals(340f, centerOnScreen.x, 0.001f)
        assertEquals(190f, centerOnScreen.y, 0.001f)
    }
}
