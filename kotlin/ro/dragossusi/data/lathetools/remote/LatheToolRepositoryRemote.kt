package ro.dragossusi.data.lathetools.remote

import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.model.LatheTool

/** Remote kRPC implementation for [LatheToolRepository]. */
class LatheToolRepositoryRemote(
    private val client: ToolsRpcClient,
) : LatheToolRepository {

    override suspend fun getLatheTools(): List<LatheTool> =
        client.call { it.getLatheTools() }

    override suspend fun getUnmountedLatheTools(): List<LatheTool> =
        client.call { it.getUnmountedLatheTools() }

    override suspend fun createLatheTool(latheTool: LatheTool) =
        client.call { it.createLatheTool(latheTool) }

    override suspend fun updateLatheTool(latheTool: LatheTool) =
        client.call { it.updateLatheTool(latheTool) }

    override suspend fun deleteLatheTool(latheTool: LatheTool): Boolean =
        client.call { it.deleteLatheTool(latheTool) }
}
