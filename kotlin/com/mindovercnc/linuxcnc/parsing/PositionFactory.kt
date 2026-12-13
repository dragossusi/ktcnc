package com.mindovercnc.linuxcnc.parsing

import com.mindovercnc.linuxcnc.nml.BuffDescriptor
import com.mindovercnc.linuxcnc.nml.Key
import ro.dragossusi.proto.linuxcnc.status.Position
import java.nio.ByteBuffer

class PositionFactory(private val descriptor: BuffDescriptor) {

    fun parse(statusBuffer: ByteBuffer, positionType: PositionType): Position {
        val startOffset = descriptor.entries[positionType.descriptorKey]!!.startOffset
        return Position.newBuilder()
            .setX(statusBuffer.getDouble(startOffset))
            .setY(statusBuffer.getDouble(startOffset + 8))
            .setZ(statusBuffer.getDouble(startOffset + 16))
            .setA(statusBuffer.getDouble(startOffset + 24))
            .setB(statusBuffer.getDouble(startOffset + 32))
            .setC(statusBuffer.getDouble(startOffset + 40))
            .setU(statusBuffer.getDouble(startOffset + 48))
            .setV(statusBuffer.getDouble(startOffset + 56))
            .setW(statusBuffer.getDouble(startOffset + 64))
            .build()
    }

    enum class PositionType(val descriptorKey: Key) {
        G5X_OFFSET(Key.G5xOffsetXStart),
        G92_OFFSET(Key.G92OffsetXStart),
        TOOL_OFFSET(Key.ToolOffsetXStart),
        CURRENT_COMMANDED(Key.CommandedPositionXStart),
        CURRENT_ACTUAL(Key.ActualPositionXStart),
        DTG(Key.DtgPositionXStart),
        PROBED(Key.ProbedPositionXStart),
        EXTERNAL_OFFSETS(Key.ExternalOffsetsPositionXStart),
    }
}
