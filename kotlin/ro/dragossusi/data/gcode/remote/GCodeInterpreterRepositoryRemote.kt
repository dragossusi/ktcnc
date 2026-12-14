package ro.dragossusi.data.gcode.remote

import mu.KotlinLogging
import okio.Path
import ro.dragossusi.data.gcode.api.GCodeInterpreterRepository
import ro.dragossusi.reader.gcode.GCodeCommand

/** Implementation for [GCodeInterpreterRepository]. */
class GCodeInterpreterRepositoryRemote : GCodeInterpreterRepository {

    init {
        LOG.warn { "Remote implementation is missing" }
    }

    override suspend fun parseFile(file: Path): List<GCodeCommand> {
        return emptyList()
    }

    companion object {
        private val LOG = KotlinLogging.logger("GCodeRepository")
    }
}
