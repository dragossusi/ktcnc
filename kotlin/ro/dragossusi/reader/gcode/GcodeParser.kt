package ro.dragossusi.reader.gcode

interface GcodeParser {
    fun parse(line: String): GCodeCommand
}
