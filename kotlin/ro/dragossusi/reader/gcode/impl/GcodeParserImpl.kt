package ro.dragossusi.reader.gcode.impl

import mu.KotlinLogging
import ro.dragossusi.reader.gcode.GCodeCommand
import ro.dragossusi.reader.gcode.GcodeParser

/** Implementation for [GcodeParser]. */
internal class GcodeParserImpl : GcodeParser {
    override fun parse(line: String): GCodeCommand {
        LOG.debug { "Parsing $line" }
        val id = line.substringBefore("N..... ").trim().toInt()
        val command = line.substringAfter("N..... ")
        val splitPos = command.indexOf('(')
        val commandName = command.substring(startIndex = 0, endIndex = splitPos)
        val arguments = command.substring(splitPos + 1, command.lastIndex)

        return GCodeCommand(id, commandName, arguments, line).also { gCodeCommand ->
            LOG.debug { "Parsed as $gCodeCommand" }
        }
    }

    private companion object {
        val LOG = KotlinLogging.logger("GcodeParser")
    }
}
