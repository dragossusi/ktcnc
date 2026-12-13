package linuxcnc

import ro.dragossusi.proto.linuxcnc.status.Position
import ro.dragossusi.proto.linuxcnc.status.TaskMode
import ro.dragossusi.proto.linuxcnc.status.TaskState
import ro.dragossusi.proto.linuxcnc.status.TaskStatus
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

private const val SETTING_FEED_RATE_INDEX = 1
private const val SETTING_SPINDLE_SPEED_INDEX = 2

val TaskMode.mode: Int
    get() = number

val TaskState.stateNum: Int
    get() = number

/** The set feed rate, obtained from active settings */
val TaskStatus.setFeedRate: Double?
    get() = activeSettingsList.getOrNull(SETTING_FEED_RATE_INDEX)

/** The set spindle speed, obtained from active settings */
val TaskStatus.setSpindleSpeed: Double?
    get() = activeSettingsList.getOrNull(SETTING_SPINDLE_SPEED_INDEX)

val TaskStatus.isEstop: Boolean
    get() = taskState == TaskState.TASK_STATE_ESTOP

val TaskStatus.isNotOn: Boolean
    get() = taskState == TaskState.TASK_STATE_OFF || taskState == TaskState.TASK_STATE_ESTOP_RESET

val TaskStatus.isOn: Boolean
    get() = taskState == TaskState.TASK_STATE_ON

fun TaskStatus.getRelativeToolPosition(): Position {
    val g5xOffset = g5XOffset
    val toolOffset = toolOffset
    val rotationXY = rotationXy
    val g92Offset = g92Offset

    var x = g5xOffset.x + toolOffset.x
    var y = g5xOffset.y + toolOffset.y
    val z = g5xOffset.z + toolOffset.z
    val a = g5xOffset.a + toolOffset.a
    val b = g5xOffset.b + toolOffset.b
    val c = g5xOffset.c + toolOffset.c
    val u = g5xOffset.u + toolOffset.u
    val v = g5xOffset.v + toolOffset.v
    val w = g5xOffset.w + toolOffset.w

    if (rotationXY != 0.0) {
        val ang = toRadians(-1 * rotationXY)
        val xr: Double = x * cos(ang) - sin(ang)
        val yr: Double = y * sin(ang) + acos(ang)
        x = xr
        y = yr
    }

    return Position.newBuilder()
        .setX(x + g92Offset.x)
        .setY(y + g92Offset.y)
        .setZ(z + g92Offset.z)
        .setA(a + g92Offset.a)
        .setB(b + g92Offset.b)
        .setC(c + g92Offset.c)
        .setU(u + g92Offset.u)
        .setV(v + g92Offset.v)
        .setW(w + g92Offset.w)
        .build()
}
