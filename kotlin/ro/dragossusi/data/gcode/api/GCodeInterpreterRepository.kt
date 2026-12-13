package ro.dragossusi.data.gcode.api

import ro.dragossusi.reader.gcode.GCodeCommand
import okio.Path

interface GCodeInterpreterRepository {
    suspend fun parseFile(file: Path): List<GCodeCommand>
}