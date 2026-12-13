package com.mindovercnc.linuxcnc.parsing

import com.mindovercnc.linuxcnc.nml.BuffDescriptor
import com.mindovercnc.linuxcnc.nml.Key
import ro.dragossusi.proto.linuxcnc.status.AuxStatus
import ro.dragossusi.proto.linuxcnc.status.CoolantStatus
import ro.dragossusi.proto.linuxcnc.status.IoStatus
import ro.dragossusi.proto.linuxcnc.status.LubeStatus
import ro.dragossusi.proto.linuxcnc.status.ToolStatus
import java.nio.ByteBuffer

class IoStatusFactory(descriptor: BuffDescriptor) : ParsingFactory<IoStatus>(descriptor) {

    override fun parse(byteBuffer: ByteBuffer): IoStatus = IoStatus.newBuilder()
        .setToolStatus(
            ToolStatus.newBuilder()
                .setPocketPrepared(byteBuffer.getIntForKey(Key.IoPocketPrepared)!!)
                .setToolInSpindle(byteBuffer.getIntForKey(Key.IoLoadedTool)!!)
                .build()
        )
        .setCoolantStatus(
            CoolantStatus.newBuilder()
                .setMist(byteBuffer.getBooleanForKey(Key.IoCoolantMist)!!)
                .setFlood(byteBuffer.getBooleanForKey(Key.IoCoolantFlood)!!)
                .build()
        )
        .setAuxStatus(
            AuxStatus.newBuilder()
                .setEstop(byteBuffer.getBooleanForKey(Key.IoAuxEstop)!!)
                .build()
        )
        .setLubeStatus(
            LubeStatus.newBuilder()
                .setOn(byteBuffer.getBooleanForKey(Key.IoAuxLubeOn)!!)
                .setLevel(byteBuffer.getBooleanForKey(Key.IoAuxLubeLevelOk)!!.toInt())
                .build()
        )
        .build()
}

internal fun Boolean.toInt() = if (this) 1 else 0
