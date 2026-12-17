package com.mindovercnc.linuxcnc.actor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import ro.dragossusi.proto.linuxcnc.preview.Arc2D
import ro.dragossusi.proto.linuxcnc.preview.Line2D
import ro.dragossusi.proto.linuxcnc.preview.MoveType
import ro.dragossusi.proto.linuxcnc.preview.ParseDiagnostic
import ro.dragossusi.proto.linuxcnc.preview.PathPrimitive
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
) {
    fun buildActiveLinePath(lineNumber: Int?): Path {
        if (lineNumber == null) return EmptyPath
        val primitives = primitivesByLine[lineNumber] ?: return EmptyPath
        if (primitives.isEmpty()) return EmptyPath
        val path = Path()
        for (primitive in primitives) {
            path.addPrimitive(primitive)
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
    val feedPath = Path()
    val traversePath = Path()
    val byLine = HashMap<Int, MutableList<PathPrimitive>>()

    for (primitive in primitivesList) {
        val targetPath = when (primitive.moveType) {
            MoveType.MOVE_TYPE_TRAVERSE -> traversePath
            else -> feedPath
        }
        targetPath.addPrimitive(primitive)
        if (primitive.lineNumber > 0) {
            byLine.getOrPut(primitive.lineNumber) { mutableListOf() }.add(primitive)
        }
    }

    val worldBounds = if (hasBounds()) {
        Rect(
            left = bounds.minX.toFloat(),
            top = bounds.minY.toFloat(),
            right = bounds.maxX.toFloat(),
            bottom = bounds.maxY.toFloat(),
        )
    } else {
        feedPath.getBounds()
    }

    return WorldPathCache(
        feedPath = feedPath,
        traversePath = traversePath,
        worldBounds = worldBounds,
        primitivesByLine = byLine,
        diagnostics = diagnosticsList,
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

internal fun Path.addPrimitive(primitive: PathPrimitive) {
    when (primitive.geometryCase) {
        PathPrimitive.GeometryCase.LINE -> addLine2D(primitive.line)
        PathPrimitive.GeometryCase.ARC -> addArc2D(primitive.arc)
        else -> Unit
    }
}

private fun Path.addLine2D(line: Line2D) {
    moveTo(line.start.x.toFloat(), line.start.y.toFloat())
    lineTo(line.end.x.toFloat(), line.end.y.toFloat())
}

private fun Path.addArc2D(arc: Arc2D) {
    val cx = arc.center.x.toFloat()
    val cy = arc.center.y.toFloat()
    val r = arc.radius.toFloat()
    if (r <= 0f) return
    addArc(
        oval = Rect(center = Offset(cx, cy), radius = r),
        startAngleDegrees = Math.toDegrees(arc.startAngleRad).toFloat(),
        sweepAngleDegrees = Math.toDegrees(arc.sweepAngleRad).toFloat(),
    )
}
