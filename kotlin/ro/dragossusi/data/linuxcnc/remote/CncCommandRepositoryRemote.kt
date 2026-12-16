package ro.dragossusi.data.linuxcnc.remote

import io.grpc.StatusException
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.CncCommandRepository
import ro.dragossusi.proto.linuxcnc.*
import ro.dragossusi.proto.linuxcnc.status.AutoMode
import ro.dragossusi.proto.linuxcnc.status.CommandResult
import ro.dragossusi.proto.linuxcnc.status.JogMode
import ro.dragossusi.proto.linuxcnc.status.MotionMode
import ro.dragossusi.proto.linuxcnc.status.TaskMode
import ro.dragossusi.proto.linuxcnc.status.TaskState

/** Implementation for [CncCommandRepository]. */
class CncCommandRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub
) : CncCommandRepository {

    private fun runCommand(name: String, block: suspend () -> Unit) {
        try {
            runBlocking { block() }
        } catch (e: StatusException) {
            logger.error(e) { "gRPC command $name failed: ${e.status}" }
        }
    }

    override fun setTaskMode(taskMode: TaskMode) = runCommand("setTaskMode") {
        val request = SetTaskModeRequest.newBuilder().setTaskMode(taskMode).build()
        linuxCncGrpc.setTaskMode(request)
    }

    override fun setTaskState(taskState: TaskState) = runCommand("setTaskState") {
        val request = SetTaskStateRequest.newBuilder().setTaskState(taskState).build()
        linuxCncGrpc.setTaskState(request)
    }

    override fun taskAbort() = runCommand("taskAbort") {
        linuxCncGrpc.taskAbort(TaskAbortRequest.getDefaultInstance())
    }

    override fun homeAll() {
        homeAxis(-1)
    }

    override fun homeAxis(jointNumber: Int) = runCommand("homeAxis") {
        val request = HomeAxisRequest.newBuilder().setJointNumber(jointNumber).build()
        linuxCncGrpc.homeAxis(request)
    }

    override fun overrideLimits(jointNumber: Int) = runCommand("overrideLimits") {
        linuxCncGrpc.overrideLimits(OverrideLimitsRequest.getDefaultInstance())
    }

    override fun unHomeAll() {
        unHomeAxis(-1)
    }

    override fun unHomeAxis(jointNumber: Int) = runCommand("unHomeAxis") {
        val request = UnhomeAxisRequest.newBuilder().setJointNumber(jointNumber).build()
        linuxCncGrpc.unhomeAxis(request)
    }

    override fun setFeedHold(hold: Boolean) = runCommand("setFeedHold") {
        val request = SetFeedHoldRequest.newBuilder().setEnabled(hold).build()
        linuxCncGrpc.setFeedHold(request)
    }

    override fun runProgram() {
        setTaskMode(TaskMode.TASK_MODE_AUTO)
        runCommand("runProgram") {
            val request = SetAutoRequest.newBuilder()
                .setAutoMode(AutoMode.AUTO_MODE_RUN)
                .setFromLine(0)
                .build()
            linuxCncGrpc.setAuto(request)
        }
    }

    override fun stopProgram() {
        setTaskMode(TaskMode.TASK_MODE_MANUAL)
        taskAbort()
    }

    override fun pauseProgram() = runCommand("pauseProgram") {
        val request = SetAutoRequest.newBuilder()
            .setAutoMode(AutoMode.AUTO_MODE_PAUSE)
            .setFromLine(0)
            .build()
        linuxCncGrpc.setAuto(request)
    }

    override fun resumeProgram() = runCommand("resumeProgram") {
        val request = SetAutoRequest.newBuilder()
            .setAutoMode(AutoMode.AUTO_MODE_RESUME)
            .setFromLine(0)
            .build()
        linuxCncGrpc.setAuto(request)
    }

    override fun stepProgram() = runCommand("stepProgram") {
        val request = SetAutoRequest.newBuilder()
            .setAutoMode(AutoMode.AUTO_MODE_STEP)
            .setFromLine(0)
            .build()
        linuxCncGrpc.setAuto(request)
    }

    override fun setFeedOverride(double: Double) = runCommand("setFeedOverride") {
        val request = SetFeedOverrideRequest.newBuilder().setRate(double).build()
        linuxCncGrpc.setFeedOverride(request)
    }

    override fun setTeleopEnable(enabled: Boolean) = runCommand("setTeleopEnable") {
        val request = SetMotionModeRequest.newBuilder()
            .setMotionMode(if (enabled) MotionMode.MOTION_MODE_TELEOP else MotionMode.MOTION_MODE_JOINT)
            .build()
        linuxCncGrpc.setMotionMode(request)
    }

    override fun jogContinuous(jogMode: JogMode, axisOrJoint: Int, speed: Double) = runCommand("jogContinuous") {
        val request = JogContinuousRequest.newBuilder()
            .setJogMode(jogMode)
            .setJointOrAxis(axisOrJoint)
            .setVelocity(speed)
            .build()
        linuxCncGrpc.jogContinuous(request)
    }

    override fun jogIncremental(jogMode: JogMode, axisOrJoint: Int, stepSize: Double, speed: Double) =
        runCommand("jogIncremental") {
            val request = JogIncrementalRequest.newBuilder()
                .setJogMode(jogMode)
                .setJointOrAxis(axisOrJoint)
                .setVelocity(speed)
                .setStepSize(stepSize)
                .build()
            linuxCncGrpc.jogIncremental(request)
        }

    override fun jogAbsolute(jogMode: JogMode, axisOrJoint: Int, position: Double, speed: Double) {
        logger.warn { "jogAbsolute is not supported by remote gRPC service" }
    }

    override fun jogStop(jogMode: JogMode, axisOrJoint: Int) = runCommand("jogStop") {
        val request = JogStopRequest.newBuilder()
            .setJogMode(jogMode)
            .setJointOrAxis(axisOrJoint)
            .build()
        linuxCncGrpc.jogStop(request)
    }

    override fun setMinPositionLimit(jointNumber: Int, limit: Double) = runCommand("setMinPositionLimit") {
        val request = SetMinPositionLimitRequest.newBuilder()
            .setJointNum(jointNumber)
            .setLimit(limit)
            .build()
        linuxCncGrpc.setMinPositionLimit(request)
    }

    override fun setMaxPositionLimit(jointNumber: Int, limit: Double) = runCommand("setMaxPositionLimit") {
        val request = SetMaxPositionLimitRequest.newBuilder()
            .setJointNum(jointNumber)
            .setLimit(limit)
            .build()
        linuxCncGrpc.setMaxPositionLimit(request)
    }

    override fun setBacklash(jointNumber: Int, backlash: Double) {
        logger.warn { "setBacklash is not supported by remote gRPC service" }
    }

    override fun executeMdiCommand(command: String): Boolean {
        logger.info { "----MDI: $command" }
        val request = SendMdiCommandRequest.newBuilder().setCommand(command).build()
        return try {
            val response = runBlocking { linuxCncGrpc.sendMdiCommand(request) }
            val result = response.result == CommandResult.COMMAND_RESULT_DONE ||
                response.result == CommandResult.COMMAND_RESULT_EXEC

            if (!result) {
                logger.info { "-----MDI cmd failed: $command (${response.result})" }
            }
            result
        } catch (e: StatusException) {
            logger.error(e) { "-----MDI cmd gRPC failed: $command (${e.status})" }
            false
        }
    }

    override fun loadProgramFile(filePath: String) = runCommand("loadProgramFile") {
        val request = LoadTaskPlanRequest.newBuilder().setFileName(filePath).build()
        linuxCncGrpc.loadTaskPlan(request)
    }

    companion object {
        private val logger = KotlinLogging.logger("CncCommandRepositoryRemote")
    }
}
