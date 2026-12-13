package linuxcnc

import ro.dragossusi.proto.linuxcnc.CncStatus
import ro.dragossusi.proto.linuxcnc.status.Position
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

val CncStatus.g53Position: Position?
    get() = if (hasMotionStatus()) motionStatus.g53Position else null

@Deprecated("Use motion status", level = DeprecationLevel.ERROR)
val CncStatus.dtg: Position?
    get() = if (hasMotionStatus() && motionStatus.hasTrajectoryStatus()) motionStatus.trajectoryStatus.dtg else null

fun CncStatus.getDisplayablePosition(): Position {
    val machinePosition = g53Position!!
    val g5xOffset = taskStatus.g5XOffset
    val toolOffset = taskStatus.toolOffset
    val rotationXY = taskStatus.rotationXy
    val g92Offset = taskStatus.g92Offset

    var x = machinePosition.x - g5xOffset.x - toolOffset.x
    var y = machinePosition.y - g5xOffset.y - toolOffset.y
    val z = machinePosition.z - g5xOffset.z - toolOffset.z
    val a = machinePosition.a - g5xOffset.a - toolOffset.a
    val b = machinePosition.b - g5xOffset.b - toolOffset.b
    val c = machinePosition.c - g5xOffset.c - toolOffset.c
    val u = machinePosition.u - g5xOffset.u - toolOffset.u
    val v = machinePosition.v - g5xOffset.v - toolOffset.v
    val w = machinePosition.w - g5xOffset.w - toolOffset.w

    if (rotationXY != 0.0) {
        val ang = toRadians(-1 * rotationXY)
        val xr: Double = x * cos(ang) - sin(ang)
        val yr: Double = y * sin(ang) + acos(ang)
        x = xr
        y = yr
    }

    return Position.newBuilder()
        .setX(x - g92Offset.x)
        .setY(y - g92Offset.y)
        .setZ(z - g92Offset.z)
        .setA(a - g92Offset.a)
        .setB(b - g92Offset.b)
        .setC(c - g92Offset.c)
        .setU(u - g92Offset.u)
        .setV(v - g92Offset.v)
        .setW(w - g92Offset.w)
        .build()
}

internal fun toRadians(degrees: Double) = degrees * PI / 180.0
