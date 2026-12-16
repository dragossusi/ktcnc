package ro.dragossusi.ktcnc.rpc

import kotlinx.coroutines.flow.Flow
import kotlinx.rpc.annotations.Rpc
import ro.dragossusi.data.linuxcnc.api.model.LinuxCncTool
import ro.dragossusi.reader.gcode.GCodeCommand

@Rpc
interface LinuxCncFilesService {
    fun getTools(): Flow<List<LinuxCncTool>>
    suspend fun addOrUpdateTool(tool: LinuxCncTool)
    suspend fun removeTool(toolNo: Int)
    fun getParametersState(): Flow<ParametersStateDto>
    suspend fun parseGCodeFile(path: String): List<GCodeCommand>
}
