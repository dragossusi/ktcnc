package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import ro.dragossusi.data.linuxcnc.api.LinuxCncToolsRepository
import ro.dragossusi.data.linuxcnc.api.VarFileRepository
import ro.dragossusi.data.linuxcnc.api.model.LinuxCncTool
import ro.dragossusi.ktcnc.rpc.LinuxCncFilesService
import ro.dragossusi.ktcnc.rpc.ParametersStateDto
import ro.dragossusi.ktcnc.rpc.toDto

/** Implementation for [LinuxCncFilesService] backed by local LinuxCNC repositories on the host. */
class LinuxCncFilesServiceImpl(
    private val toolsRepository: LinuxCncToolsRepository?,
    private val varFileRepository: VarFileRepository?,
) : LinuxCncFilesService {

    override fun getTools(): Flow<List<LinuxCncTool>> =
        toolsRepository?.getTools() ?: emptyFlow()

    override suspend fun addOrUpdateTool(tool: LinuxCncTool) {
        toolsRepository?.addOrUpdateTool(tool)
    }

    override suspend fun removeTool(toolNo: Int) {
        toolsRepository?.removeTool(toolNo)
    }

    override fun getParametersState(): Flow<ParametersStateDto> =
        varFileRepository?.getParametersState()?.map { it.toDto() } ?: emptyFlow()
}
