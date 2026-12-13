package com.mindovercnc.linuxcnc.parsing

import com.mindovercnc.linuxcnc.nml.BuffDescriptor
import com.mindovercnc.linuxcnc.nml.Key
import ro.dragossusi.proto.linuxcnc.status.JointStatus
import ro.dragossusi.proto.linuxcnc.status.JointType
import java.nio.ByteBuffer

class JointStatusFactory(private val descriptor: BuffDescriptor) :
    ParsingFactory<List<JointStatus>>(descriptor) {

    override fun parse(byteBuffer: ByteBuffer): List<JointStatus> {
        val numJoints = byteBuffer.getIntForKey(Key.JointsCount)!!

        val joint0Offset = descriptor.entries[Key.Joint0]!!.startOffset
        val joint1Offset = descriptor.entries[Key.Joint1]!!.startOffset

        val result = mutableListOf<JointStatus>()
        for (jointNo in 0 until numJoints) {
            val jointOffset = jointNo * (joint1Offset - joint0Offset)
            result.add(createJointStatus(byteBuffer, jointOffset))
        }
        return result
    }

    private fun createJointStatus(byteBuffer: ByteBuffer, jointOffset: Int): JointStatus =
        JointStatus.newBuilder()
            .setJointType(
                if (byteBuffer.getBooleanForKey(Key.Joint0Type, jointOffset)!!) {
                    JointType.JOINT_TYPE_LINEAR
                } else {
                    JointType.JOINT_TYPE_ANGULAR
                }
            )
            .setUnits(byteBuffer.getDoubleForKey(Key.Joint0Units, jointOffset)!!)
            .setBacklash(byteBuffer.getDoubleForKey(Key.Joint0Backlash, jointOffset)!!)
            .setMinPositionLimit(byteBuffer.getDoubleForKey(Key.Joint0MinPositionLimit, jointOffset)!!)
            .setMaxPositionLimit(byteBuffer.getDoubleForKey(Key.Joint0MaxPositionLimit, jointOffset)!!)
            .setMinFollowingError(byteBuffer.getDoubleForKey(Key.Joint0MinFollowingError, jointOffset)!!)
            .setMaxFollowingError(byteBuffer.getDoubleForKey(Key.Joint0MaxFollowingError, jointOffset)!!)
            .setCurrentFollowingError(byteBuffer.getDoubleForKey(Key.Joint0FollowingErrorCurrent, jointOffset)!!)
            .setCurrentFollowingErrorHighMark(byteBuffer.getDoubleForKey(Key.Joint0FollowingErrorHighMark, jointOffset)!!)
            .setCommandedOutputPosition(byteBuffer.getDoubleForKey(Key.Joint0CommandedOutputPosition, jointOffset)!!)
            .setCurrentInputPosition(byteBuffer.getDoubleForKey(Key.Joint0CurrentInputPosition, jointOffset)!!)
            .setCurrentVelocity(byteBuffer.getDoubleForKey(Key.Joint0CurrentVelocity, jointOffset)!! * 60)
            .setInPosition(byteBuffer.getBooleanForKey(Key.Joint0IsInPosition, jointOffset)!!)
            .setHoming(byteBuffer.getBooleanForKey(Key.Joint0IsHoming, jointOffset)!!)
            .setHomed(byteBuffer.getBooleanForKey(Key.Joint0IsHomed, jointOffset)!!)
            .setAmpFault(byteBuffer.getBooleanForKey(Key.Joint0IsFaulted, jointOffset)!!)
            .setEnabled(byteBuffer.getBooleanForKey(Key.Joint0IsEnabled, jointOffset)!!)
            .setMinSoftLimitExceeded(byteBuffer.getBooleanForKey(Key.Joint0IsMinSoftLimitReached, jointOffset)!!)
            .setMaxSoftLimitExceeded(byteBuffer.getBooleanForKey(Key.Joint0IsMaxSoftLimitReached, jointOffset)!!)
            .setMinHardLimitExceeded(byteBuffer.getBooleanForKey(Key.Joint0IsMinHardLimitReached, jointOffset)!!)
            .setMaxHardLimitExceeded(byteBuffer.getBooleanForKey(Key.Joint0IsMaxHardLimitReached, jointOffset)!!)
            .setOverridingLimits(byteBuffer.getBooleanForKey(Key.Joint0IsLimitOverrideOn, jointOffset)!!)
            .build()
}
