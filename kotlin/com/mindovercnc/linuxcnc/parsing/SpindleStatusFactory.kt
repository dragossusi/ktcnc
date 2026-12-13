package com.mindovercnc.linuxcnc.parsing

import com.mindovercnc.linuxcnc.nml.BuffDescriptor
import com.mindovercnc.linuxcnc.nml.Key
import ro.dragossusi.proto.linuxcnc.status.SpindleDirection
import ro.dragossusi.proto.linuxcnc.status.SpindleStatus
import java.nio.ByteBuffer

class SpindleStatusFactory(private val descriptor: BuffDescriptor) :
    ParsingFactory<List<SpindleStatus>>(descriptor) {

    override fun parse(byteBuffer: ByteBuffer): List<SpindleStatus> {
        val numSpindles = byteBuffer.getIntForKey(Key.SpindlesCount)!!

        val spindle0Offset = descriptor.entries[Key.Spindle0]!!.startOffset
        val spindle1Offset = descriptor.entries[Key.Spindle1]!!.startOffset

        val result = mutableListOf<SpindleStatus>()
        for (spindleNo in 0 until numSpindles) {
            val spindleOffset = spindleNo * (spindle1Offset - spindle0Offset)
            result.add(createSpindleStatus(byteBuffer, spindleOffset))
        }
        return result
    }

    private fun createSpindleStatus(byteBuffer: ByteBuffer, spindleOffset: Int): SpindleStatus =
        SpindleStatus.newBuilder()
            .setSpeed(byteBuffer.getDoubleForKey(Key.Spindle0Speed, spindleOffset)!!)
            .setOverride(byteBuffer.getDoubleForKey(Key.Spindle0Scale, spindleOffset)!! * 100)
            .setDirection(
                when (byteBuffer.getIntForKey(Key.Spindle0Direction, spindleOffset)!!) {
                    1 -> SpindleDirection.SPINDLE_DIRECTION_FORWARD
                    -1 -> SpindleDirection.SPINDLE_DIRECTION_REVERSE
                    0 -> SpindleDirection.SPINDLE_DIRECTION_STOPPED
                    else -> SpindleDirection.SPINDLE_DIRECTION_UNSPECIFIED
                }
            )
            .setBrake(byteBuffer.getBooleanForKey(Key.Spindle0Brake, spindleOffset)!!)
            .setEnabled(byteBuffer.getBooleanForKey(Key.Spindle0Enabled, spindleOffset)!!)
            .setOverrideEnabled(
                byteBuffer.getBooleanForKey(
                    Key.Spindle0OverrideEnabled,
                    spindleOffset
                )!!
            )
            .setHomed(byteBuffer.getBooleanForKey(Key.Spindle0Homed, spindleOffset)!!)
            .setOrientState(byteBuffer.getIntForKey(Key.Spindle0OrientState, spindleOffset)!!)
            .setOrientFault(byteBuffer.getIntForKey(Key.Spindle0OrientFault, spindleOffset)!!)
            .build()
}
