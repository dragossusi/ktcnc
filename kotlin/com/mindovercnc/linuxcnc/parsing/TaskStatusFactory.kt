package com.mindovercnc.linuxcnc.parsing

import com.mindovercnc.linuxcnc.nml.BuffDescriptor
import com.mindovercnc.linuxcnc.nml.Key
import ro.dragossusi.proto.linuxcnc.status.ActiveCodes
import ro.dragossusi.proto.linuxcnc.status.InterpreterState
import ro.dragossusi.proto.linuxcnc.status.LengthUnit
import ro.dragossusi.proto.linuxcnc.status.TaskExecState
import ro.dragossusi.proto.linuxcnc.status.TaskMode
import ro.dragossusi.proto.linuxcnc.status.TaskState
import ro.dragossusi.proto.linuxcnc.status.TaskStatus
import java.nio.ByteBuffer

class TaskStatusFactory(
    private val descriptor: BuffDescriptor,
    private val positionFactory: PositionFactory,
) : ParsingFactory<TaskStatus>(descriptor) {

    override fun parse(byteBuffer: ByteBuffer): TaskStatus = TaskStatus.newBuilder()
        .setTaskMode(TaskMode.forNumber(byteBuffer.getIntForKey(Key.TaskMode)!!) ?: TaskMode.TASK_MODE_UNSPECIFIED)
        .setTaskState(TaskState.forNumber(byteBuffer.getIntForKey(Key.TaskState)!!) ?: TaskState.TASK_STATE_UNSPECIFIED)
        .setExecState(TaskExecState.forNumber(byteBuffer.getIntForKey(Key.ExecState)!!) ?: TaskExecState.TASK_EXEC_STATE_UNSPECIFIED)
        .setInterpreterState(InterpreterState.forNumber(byteBuffer.getIntForKey(Key.InterpreterState)!!) ?: InterpreterState.INTERPRETER_STATE_UNSPECIFIED)
        .setSubroutineCallLevel(byteBuffer.getIntForKey(Key.SubroutineCallLevel)!!)
        .setMotionLine(byteBuffer.getIntForKey(Key.MotionLine)!!)
        .setReadLine(byteBuffer.getIntForKey(Key.ReadLine)!!)
        .setOptionalStopEnabled(byteBuffer.getBooleanForKey(Key.IsOptionalStop)!!)
        .setBlockDeleteEnabled(byteBuffer.getBooleanForKey(Key.IsBlockDelete)!!)
        .setDigitalInputTimeout(byteBuffer.getBooleanForKey(Key.IsDigitalInTimeout)!!)
        .setLoadedFile(byteBuffer.getStringForKey(Key.LoadedFilePath)!!)
        .setCommand(byteBuffer.getStringForKey(Key.Command)!!)
        .setG5XOffset(positionFactory.parse(byteBuffer, PositionFactory.PositionType.G5X_OFFSET))
        .setG5XIndex(byteBuffer.getIntForKey(Key.G5xActiveIndex)!!)
        .setG92Offset(positionFactory.parse(byteBuffer, PositionFactory.PositionType.G92_OFFSET))
        .setRotationXy(byteBuffer.getDoubleForKey(Key.RotationXY)!!)
        .setToolOffset(positionFactory.parse(byteBuffer, PositionFactory.PositionType.TOOL_OFFSET))
        .setActiveCodes(
            ActiveCodes.newBuilder()
                .addAllGCodes(
                    parseActiveCodes(
                        byteBuffer,
                        descriptor.entries[Key.ActiveGCodes]!!.startOffset,
                        ActiveCodeType.G_CODE
                    )
                )
                .addAllMCodes(
                    parseActiveCodes(
                        byteBuffer,
                        descriptor.entries[Key.ActiveMCodes]!!.startOffset,
                        ActiveCodeType.M_CODE
                    )
                )
                .build()
        )
        .addAllActiveSettings(parseActiveSettings(byteBuffer))
        .setProgramUnits(LengthUnit.forNumber(byteBuffer.getIntForKey(Key.ProgramUnits)!!) ?: LengthUnit.LENGTH_UNIT_UNSPECIFIED)
        .setInterpreterErrorCode(byteBuffer.getIntForKey(Key.InterpreterErrorCode)!!)
        .setTaskPaused(byteBuffer.getBooleanForKey(Key.TaskPaused)!!)
        .setDelayLeft(byteBuffer.getDoubleForKey(Key.DelayLeft)!!)
        .setMdiInputQueue(byteBuffer.getIntForKey(Key.QueuedMdiCommands)!!)
        .build()

    private fun parseActiveCodes(
        statusBuffer: ByteBuffer, offset: Int, activeCodeType: ActiveCodeType
    ): List<Int> {
        val result = mutableListOf<Int>()
        for (i in 0 until activeCodeType.maxCodes) {
            val code = statusBuffer.getInt(offset + 4 * i)
            if (code > 0) {
                result.add(code)
            }
        }
        return result
    }

    private fun parseActiveSettings(statusBuffer: ByteBuffer): List<Double> {
        val result = mutableListOf<Double>()
        for (i in 0 until 5) {
            result.add(statusBuffer.getDoubleForKey(Key.ActiveSettings, 8 * i) ?: 0.0)
        }
        return result
    }

    internal enum class ActiveCodeType(val maxCodes: Int) {
        G_CODE(16), M_CODE(10)
    }
}
