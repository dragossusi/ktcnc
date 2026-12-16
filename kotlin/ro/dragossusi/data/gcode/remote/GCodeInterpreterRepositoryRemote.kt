package ro.dragossusi.data.gcode.remote

import okio.Path
import ro.dragossusi.data.gcode.api.GCodeInterpreterRepository
import ro.dragossusi.data.linuxcnc.remote.LinuxCncFilesRpcClient
import ro.dragossusi.reader.gcode.GCodeCommand

/** Remote kRPC implementation for [GCodeInterpreterRepository]. */
class GCodeInterpreterRepositoryRemote(
    private val rpcClient: LinuxCncFilesRpcClient,
) : GCodeInterpreterRepository {

    override suspend fun parseFile(file: Path): List<GCodeCommand> {
        return rpcClient.call { it.parseGCodeFile(file.toString()) }
    }
}
