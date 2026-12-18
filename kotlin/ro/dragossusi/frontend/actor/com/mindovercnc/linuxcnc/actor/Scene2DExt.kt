package com.mindovercnc.linuxcnc.actor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import ro.dragossusi.proto.linuxcnc.preview.Arc2D
import ro.dragossusi.proto.linuxcnc.preview.Line2D
import ro.dragossusi.proto.linuxcnc.preview.MoveType
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic
import ro.dragossusi.proto.linuxcnc.preview.PathPrimitive
import ro.dragossusi.proto.linuxcnc.preview.Plane
import ro.dragossusi.proto.linuxcnc.preview.Scene2D

/**
 * Immutable world-unit (mm/in) paths built once from a [Scene2D] or [PathElement] list,
 * with a line-number index for O(1) active-line highlighting.
 */
class WorldPathCache(
    val feedPath: Path,
    val traversePath: Path,
    val worldBounds: Rect,
    private val primitivesByLine: Map<Int, List<PathPrimitive>> = emptyMap(),
    val diagnostics: List<ParseDiagnostic> = emptyList(),
    private val swapAxes: Boolean = false,
) {
    fun buildActiveLinePath(lineNumber: Int?): Path {
        if (lineNumber == null) return EmptyPath
        val primitives = primitivesByLine[lineNumber] ?: return EmptyPath
        if (primitives.isEmpty()) return EmptyPath
        val path = Path()
        for (primitive in primitives) {
            path.addPrimitive(primitive, swapAxes)
        }
        return path
    }

    companion object {
        val EmptyPath = Path()
        val Empty = WorldPathCache(
            feedPath = EmptyPath,
            traversePath = EmptyPath,
            worldBounds = Rect.Zero,
        )
    }
}

fun Scene2D.toWorldPathCache(): WorldPathCache {
    // On a horizontal lathe (PLANE_XZ), Z is horizontal (canvas X) and X is vertical (canvas Y)
    // to match AxesActor and ProgramRulers.
    val swapAxes = plane == Plane.PLANE_XZ || plane == Plane.PLANE_UNSPECIFIED
    val feedPath = Path()
    val traversePath = Path()
    val byLine = HashMap<Int, MutableList<PathPrimitive>>()

    for (primitive in primitivesList) {
        val targetPath = when (primitive.moveType) {
            MoveType.MOVE_TYPE_TRAVERSE -> traversePath
            else -> feedPath
        }
        targetPath.addPrimitive(primitive, swapAxes)
        if (primitive.lineNumber > 0) {
            byLine.getOrPut(primitive.lineNumber) { mutableListOf() }.add(primitive)
        }
    }

    val worldBounds = if (hasBounds()) {
        if (swapAxes) {
            Rect(
                left = bounds.minY.toFloat(),
                top = bounds.minX.toFloat(),
                right = bounds.maxY.toFloat(),
                bottom = bounds.maxX.toFloat(),
            )
        } else {
            Rect(
                left = bounds.minX.toFloat(),
                top = bounds.minY.toFloat(),
                right = bounds.maxX.toFloat(),
                bottom = bounds.maxY.toFloat(),
            )
        }
    } else {
        feedPath.getBounds()
    }

    return WorldPathCache(
        feedPath = feedPath,
        traversePath = traversePath,
        worldBounds = worldBounds,
        primitivesByLine = byLine,
        diagnostics = diagnosticsList,
        swapAxes = swapAxes,
    )
}

fun Scene2D.toProgramData(
    pixelPerUnit: Float = 1f,
    activeLine: Int? = null,
): ProgramData {
    val cache = toWorldPathCache()
    return ProgramData(
        feedPath = cache.feedPath,
        traversePath = cache.traversePath,
        tracePath = cache.buildActiveLinePath(activeLine),
    )
}

internal fun Path.addPrimitive(primitive: PathPrimitive, swapAxes: Boolean = false) {
    when (primitive.geometryCase) {
        PathPrimitive.GeometryCase.LINE -> addLine2D(primitive.line, swapAxes)
        PathPrimitive.GeometryCase.ARC -> addArc2D(primitive.arc, swapAxes)
        else -> Unit
    }
}

private fun Path.addLine2D(line: Line2D, swapAxes: Boolean) {
    if (swapAxes) {
        moveTo(line.start.y.toFloat(), line.start.x.toFloat())
        lineTo(line.end.y.toFloat(), line.end.x.toFloat())
    } else {
        moveTo(line.start.x.toFloat(), line.start.y.toFloat())
        lineTo(line.end.x.toFloat(), line.end.y.toFloat())
    }
}

private fun Path.addArc2D(arc: Arc2D, swapAxes: Boolean) {
    val r = arc.radius.toFloat()
    if (r <= 0f) return
    val cx = if (swapAxes) arc.center.y.toFloat() else arc.center.x.toFloat()
    val cy = if (swapAxes) arc.center.x.toFloat() else arc.center.y.toFloat()
    val startDeg = if (swapAxes) {
        Math.toDegrees(Math.PI / 2.0 - arc.startAngleRad).toFloat()
    } else {
        Math.toDegrees(arc.startAngleRad).toFloat()
    }
    val sweepDeg = if (swapAxes) {
        Math.toDegrees(-arc.sweepAngleRad).toFloat()
    } else {
        Math.toDegrees(arc.sweepAngleRad).toFloat()
    }
    addArc(
        oval = Rect(center = Offset(cx, cy), radius = r),
        startAngleDegrees = startDeg,
        sweepAngleDegrees = sweepDeg,
    )
}
