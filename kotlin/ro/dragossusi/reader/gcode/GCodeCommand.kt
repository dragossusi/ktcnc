package ro.dragossusi.reader.gcode

import kotlinx.serialization.Serializable

@Serializable
data class GCodeCommand(
    val id: Int,
    val name: String,
    val arguments: String,
    val rawLine: String
)
