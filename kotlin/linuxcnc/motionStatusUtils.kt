package linuxcnc

import ro.dragossusi.proto.linuxcnc.status.InterpreterState
import ro.dragossusi.proto.linuxcnc.status.MotionStatus
import ro.dragossusi.proto.linuxcnc.status.Position
import ro.dragossusi.proto.linuxcnc.status.SpindleDirection
import ro.dragossusi.proto.linuxcnc.status.TaskStatus

fun MotionStatus.isHomed(count: Int): Boolean {
    jointStatusList.take(count).forEach { if (it.homed.not()) return false }
    return true
}

val MotionStatus.isXHomed: Boolean
    get() = jointStatusList[0].homed
val MotionStatus.isZHomed: Boolean
    get() = jointStatusList[1].homed

val MotionStatus.isXHoming: Boolean
    get() = jointStatusList[0].homing
val MotionStatus.isZHoming: Boolean
    get() = jointStatusList[1].homing

val MotionStatus.isSpindleOn: Boolean
    get() =
        spindleStatusList.first().direction == SpindleDirection.SPINDLE_DIRECTION_REVERSE ||
            spindleStatusList.first().direction == SpindleDirection.SPINDLE_DIRECTION_FORWARD

val MotionStatus.jogVelocity: Double?
    get() = if (hasTrajectoryStatus()) trajectoryStatus.maxVelocity else null

val MotionStatus.isMinSoftLimitOnX: Boolean
    get() = jointStatusList[0].minSoftLimitExceeded
val MotionStatus.isMaxSoftLimitOnX: Boolean
    get() = jointStatusList[0].maxSoftLimitExceeded
val MotionStatus.isMinSoftLimitOnZ: Boolean
    get() = jointStatusList[1].minSoftLimitExceeded
val MotionStatus.isMaxSoftLimitOnZ: Boolean
    get() = jointStatusList[1].maxSoftLimitExceeded

val TaskStatus.isInterpreterIdle: Boolean
    get() = interpreterState == InterpreterState.INTERPRETER_STATE_IDLE

val TaskStatus.isDiameterMode: Boolean?
    get() = if (hasActiveCodes()) activeCodes.gCodesList.contains(70) else null

val MotionStatus.g53Position: Position?
    get() = if (hasTrajectoryStatus()) trajectoryStatus.actualPosition else null
