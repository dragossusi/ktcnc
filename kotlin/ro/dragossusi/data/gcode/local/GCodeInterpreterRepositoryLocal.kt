package ro.dragossusi.data.gcode.local

import ro.dragossusi.data.gcode.api.GCodeInterpreterRepository
import ro.dragossusi.reader.gcode.GCodeCommand
import okio.Path
import okio.Path.Companion.toPath

val LinuxCncHome = System.getenv("LINUXCNC_HOME").toPath()

/** Implementation for [GCodeInterpreterRepository]. */
class GCodeInterpreterRepositoryLocal(
    private val gcodeReader: ProcessGcodeReader,
) : GCodeInterpreterRepository {

    override suspend fun parseFile(file: Path): List<GCodeCommand> {
        return gcodeReader.readFile(file)
    }
}
