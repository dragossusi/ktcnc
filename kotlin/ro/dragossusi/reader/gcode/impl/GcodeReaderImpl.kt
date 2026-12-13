package ro.dragossusi.reader.gcode.impl

import okio.Source
import okio.buffer
import okio.use
import ro.dragossusi.reader.gcode.GCodeCommand
import ro.dragossusi.reader.gcode.GcodeParser
import ro.dragossusi.reader.gcode.GcodeReader

/** Implementation for [GcodeReader]. */
internal class GcodeReaderImpl(
    private val parser: GcodeParser
) : GcodeReader {
    override suspend fun read(source: Source): List<GCodeCommand> {
        val commands = mutableListOf<GCodeCommand>()
        source.buffer()
            .use { bufferedSource ->
                while (true) {
                    val line = bufferedSource.readUtf8Line() ?: break
                    val command = parser.parse(line)
                    commands += command
                }
            }
        return commands
    }
}
