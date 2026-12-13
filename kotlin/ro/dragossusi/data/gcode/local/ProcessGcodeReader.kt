package ro.dragossusi.data.gcode.local

import ro.dragossusi.data.linuxcnc.api.IniFilePath
import ro.dragossusi.data.linuxcnc.api.ToolFilePath
import ro.dragossusi.data.linuxcnc.api.VarFilePath
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.reader.gcode.GCodeCommand
import ro.dragossusi.reader.gcode.GcodeReader
import ro.dragossusi.log.PrintColor
import ro.dragossusi.log.colored
import kotlinx.coroutines.withContext
import mu.KotlinLogging
import okio.Path
import okio.source

class ProcessGcodeReader(
    private val iniFilePath: IniFilePath,
    private val toolFilePath: ToolFilePath,
    private val varFilePath: VarFilePath,
    private val reader: GcodeReader,
    private val ioDispatcher: IoDispatcher
) {

    // This is the path to the stand alone rs274 interpreter binary
    private val rs274Path = LinuxCncHome.div("bin/rs274")

    suspend fun readFile(path: Path): List<GCodeCommand> =
        withContext(ioDispatcher.dispatcher) {
            val pb =
                ProcessBuilder(
                    rs274Path.toString(),
                    "-g",
                    "-v",
                    varFilePath.file.toString(),
                    "-i",
                    iniFilePath.file.toString(),
                    "-t",
                    toolFilePath.file.toString(),
                    path.toString()
                )

            val commandString = pb.command().joinToString(separator = " ")
            LOG.info { "Executing RS274 command:\n${commandString.colored(PrintColor.BLUE)}" }
            val process = pb.start()

            LOG.debug { "Reading gcode from file $path" }
            LOG.debug { "START GCODE" }
            val commands = reader.read(source = process.inputStream.source())
            LOG.debug { "END GCODE" }
            commands
        }

    private companion object {
        val LOG = KotlinLogging.logger("GcodeReader")
    }
}
