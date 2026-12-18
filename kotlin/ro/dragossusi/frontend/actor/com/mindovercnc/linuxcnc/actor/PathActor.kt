package com.mindovercnc.linuxcnc.actor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import com.mindovercnc.linuxcnc.canvas.Canvas2DScope
import com.mindovercnc.linuxcnc.canvas.CanvasActor
import ro.dragossusi.model.PlaneType
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic
import ro.dragossusi.proto.linuxcnc.preview.Scene2D
import kotlin.math.abs

data class PathActor(
    private val worldCache: WorldPathCache = WorldPathCache.Empty,
    val activeLine: Int? = null,
    val pixelPerUnit: Float = 1f,
    private val feedPathColor: Color? = null,
    private val traversePathColor: Color = Color.Green,
    private val activePathColor: Color = Color.Yellow,
    private val feedThickness: Float = 1.5f,
    private val traverseThickness: Float = 0.6f,
    private val activeThickness: Float = 2.5f,
) : CanvasActor {

    constructor(
        pathElements: List<PathElement>,
        pixelPerUnit: Float = 1f,
        feedPathColor: Color? = null,
        traversePathColor: Color = Color.Green,
        feedThickness: Float = 1.5f,
        traverseThickness: Float = 0.6f,
    ) : this(
        worldCache = pathElements.toWorldPathCache(),
        pixelPerUnit = pixelPerUnit,
        feedPathColor = feedPathColor,
        traversePathColor = traversePathColor,
        feedThickness = feedThickness,
        traverseThickness = traverseThickness,
    )

    private val activeLinePath: Path = worldCache.buildActiveLinePath(activeLine)

    val worldBounds: Rect
        get() = worldCache.worldBounds

    val diagnostics: List<ParseDiagnostic>
        get() = worldCache.diagnostics

    val programData: ProgramData
        get() = ProgramData(
            feedPath = worldCache.feedPath,
            traversePath = worldCache.traversePath,
            tracePath = activeLinePath,
        )

    val programSize: ProgramData.ProgramSize
        get() = ProgramData.ProgramSize(
            width = (abs(worldBounds.left) + abs(worldBounds.right)) * pixelPerUnit,
            height = worldBounds.bottom * pixelPerUnit,
        )

    val xPlusExtents: Float
        get() = worldBounds.bottom * pixelPerUnit

    val zPlusExtents: Float
        get() = worldBounds.right * pixelPerUnit

    override fun Canvas2DScope.drawInto(drawScope: DrawScope) {
        drawScaled(drawScope, pixelPerUnit)
    }

    fun Canvas2DScope.drawScaled(drawScope: DrawScope, overridePixelsPerUnit: Float) {
        val ppu = overridePixelsPerUnit.takeIf { it.isFinite() && it > 0f } ?: 1f
        drawScope.scale(scaleX = ppu, scaleY = ppu, pivot = Offset.Zero) {
            drawPath(
                path = worldCache.feedPath,
                color = feedPathColor ?: contentColor,
                style = Stroke(width = feedThickness / ppu, cap = StrokeCap.Butt),
            )
            drawPath(
                path = worldCache.traversePath,
                color = traversePathColor,
                style = Stroke(width = traverseThickness / ppu, cap = StrokeCap.Butt),
            )
            if (!activeLinePath.isEmpty) {
                drawPath(
                    path = activeLinePath,
                    color = activePathColor,
                    style = Stroke(width = activeThickness / ppu, cap = StrokeCap.Butt),
                )
            }
        }
    }

    /** Zero-allocation zoom: reuses [worldCache] without rebuilding any path vertices. */
    fun rescaled(pixelPerUnit: Float) = copy(pixelPerUnit = pixelPerUnit)

    /** O(1) active-line update: reuses [worldCache] and only builds the active line's path. */
    fun withActiveLine(line: Int?) =
        if (line == activeLine) this else copy(activeLine = line)

    companion object {
        fun fromScene2D(
            scene: Scene2D,
            pixelPerUnit: Float = 1f,
            activeLine: Int? = null,
        ) = PathActor(
            worldCache = scene.toWorldPathCache(),
            pixelPerUnit = pixelPerUnit,
            activeLine = activeLine,
        )

        private fun List<PathElement>.toWorldPathCache(): WorldPathCache {
            if (isEmpty()) return WorldPathCache.Empty
            val fp = Path()
            val tp = Path()
            for (element in this) {
                when (element) {
                    is PathElement.Line -> when (element.type) {
                        PathElement.Line.Type.Feed -> fp.addLine(element, planeType = PlaneType.X_Z, scale = 1f)
                        PathElement.Line.Type.Traverse -> tp.addLine(element, planeType = PlaneType.X_Z, scale = 1f)
                    }
                    is PathElement.Arc -> fp.addArc(element, planeType = PlaneType.X_Z, scale = 1f)
                }
            }
            return WorldPathCache(
                feedPath = fp,
                traversePath = tp,
                worldBounds = fp.getBounds(),
            )
        }
    }
}
