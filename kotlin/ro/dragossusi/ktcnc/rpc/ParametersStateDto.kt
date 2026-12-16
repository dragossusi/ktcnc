package ro.dragossusi.ktcnc.rpc

import kotlinx.serialization.Serializable
import ro.dragossusi.data.linuxcnc.api.model.ParametersState
import ro.dragossusi.proto.linuxcnc.status.Position

@Serializable
data class PositionDto(
    val x: Double = 0.0,
    val y: Double = 0.0,
    val z: Double = 0.0,
    val a: Double = 0.0,
    val b: Double = 0.0,
    val c: Double = 0.0,
    val u: Double = 0.0,
    val v: Double = 0.0,
    val w: Double = 0.0,
)

@Serializable
data class ParametersStateDto(
    val g28Position: PositionDto,
    val g30Position: PositionDto,
    val g52G92Position: PositionDto,
    val toolOffsetPosition: PositionDto,
    val coordinateSystemNumber: Int,
    val coordinateSystems: List<PositionDto>,
)

fun Position.toDto(): PositionDto = PositionDto(
    x = x, y = y, z = z, a = a, b = b, c = c, u = u, v = v, w = w,
)

fun PositionDto.toProto(): Position = Position.newBuilder()
    .setX(x).setY(y).setZ(z)
    .setA(a).setB(b).setC(c)
    .setU(u).setV(v).setW(w)
    .build()

fun ParametersState.toDto(): ParametersStateDto = ParametersStateDto(
    g28Position = g28Position.toDto(),
    g30Position = g30Position.toDto(),
    g52G92Position = g52G92Position.toDto(),
    toolOffsetPosition = toolOffsetPosition.toDto(),
    coordinateSystemNumber = coordinateSystemNumber,
    coordinateSystems = coordinateSystems.map { it.toDto() },
)

fun ParametersStateDto.toDomain(): ParametersState = ParametersState(
    g28Position = g28Position.toProto(),
    g30Position = g30Position.toProto(),
    g52G92Position = g52G92Position.toProto(),
    toolOffsetPosition = toolOffsetPosition.toProto(),
    coordinateSystemNumber = coordinateSystemNumber,
    coordinateSystems = coordinateSystems.map { it.toProto() },
)
