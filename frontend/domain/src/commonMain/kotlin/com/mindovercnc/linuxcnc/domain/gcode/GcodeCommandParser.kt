package com.mindovercnc.linuxcnc.domain.gcode

import com.mindovercnc.linuxcnc.actor.PathElement
import ro.dragossusi.reader.gcode.GCodeCommand

interface GcodeCommandParser {
    fun GcodeCommandParseScope.parse(command: GCodeCommand): PathElement?
}
