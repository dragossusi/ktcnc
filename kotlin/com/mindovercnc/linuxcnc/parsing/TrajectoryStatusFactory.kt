package com.mindovercnc.linuxcnc.parsing

import com.mindovercnc.linuxcnc.nml.BuffDescriptor
import com.mindovercnc.linuxcnc.nml.Key
import ro.dragossusi.proto.linuxcnc.status.TrajectoryStatus
import java.nio.ByteBuffer

class TrajectoryStatusFactory(
    descriptor: BuffDescriptor,
    private val positionFactory: PositionFactory,
) : ParsingFactory<TrajectoryStatus>(descriptor) {

    override fun parse(byteBuffer: ByteBuffer): TrajectoryStatus = TrajectoryStatus.newBuilder()
        .setLinearUnits(byteBuffer.getDoubleForKey(Key.LinearUnits)!!)
        .setAngularUnits(byteBuffer.getDoubleForKey(Key.AngularUnits)!!)
        .setCycleTime(byteBuffer.getDoubleForKey(Key.CycleTimeSeconds)!!)
        .setJoints(byteBuffer.getIntForKey(Key.JointsCount)!!)
        .setSpindles(byteBuffer.getIntForKey(Key.SpindlesCount)!!)
        .setAxisMask(byteBuffer.getIntForKey(Key.AxisMask)!!)
        .setEnabled(byteBuffer.getBooleanForKey(Key.IsEnabled)!!)
        .setInPosition(byteBuffer.getBooleanForKey(Key.IsInPosition)!!)
        .setQueue(byteBuffer.getIntForKey(Key.PendingMotions)!!)
        .setActiveQueue(byteBuffer.getIntForKey(Key.ActiveMotions)!!)
        .setQueueFull(byteBuffer.getBooleanForKey(Key.IsMotionQueueFull)!!)
        .setPaused(byteBuffer.getBooleanForKey(Key.IsMotionPaused)!!)
        .setFeedScale(byteBuffer.getDoubleForKey(Key.VelocityScaleFactor)!! * 100)
        .setRapidScale(byteBuffer.getDoubleForKey(Key.RapidScaleFactor)!! * 100)
        .setActualPosition(positionFactory.parse(byteBuffer, PositionFactory.PositionType.CURRENT_ACTUAL))
        .setVelocity(byteBuffer.getDoubleForKey(Key.SystemVelocity)!!)
        .setAcceleration(byteBuffer.getDoubleForKey(Key.SystemAcceleration)!!)
        .setMaxVelocity(byteBuffer.getDoubleForKey(Key.MaxVelocity)!! * 60)
        .setMaxAcceleration(byteBuffer.getDoubleForKey(Key.MaxAcceleration)!!)
        .setProbedPosition(
            positionFactory.parse(
                byteBuffer, PositionFactory.PositionType.PROBED,
            )
        )
        .setProbeTripped(byteBuffer.getBooleanForKey(Key.IsProbeTripped)!!)
        .setProbing(byteBuffer.getBooleanForKey(Key.IsProbing)!!)
        .setProbeVal(byteBuffer.getIntForKey(Key.ProbeInputValue)!!)
        .setKinematicsType(byteBuffer.getIntForKey(Key.KinematicsType)!!)
        .setMotionType(byteBuffer.getIntForKey(Key.MotionType)!!)
        .setDistanceToGo(byteBuffer.getDoubleForKey(Key.CurrentMoveDtg)!!)
        .setPosition(positionFactory.parse(byteBuffer, PositionFactory.PositionType.DTG))
        .setDtg(positionFactory.parse(byteBuffer, PositionFactory.PositionType.DTG))
        .setFeedOverrideEnabled(byteBuffer.getBooleanForKey(Key.IsFeedOverrideEnabled)!!)
        .setAdaptiveFeedEnabled(byteBuffer.getBooleanForKey(Key.IsAdaptiveFeedEnabled)!!)
        .setFeedHoldEnabled(byteBuffer.getBooleanForKey(Key.IsFeedHoldEnabled)!!)
        .build()
}
