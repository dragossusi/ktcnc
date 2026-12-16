package ro.dragossusi.data.lathetools.remote

import ro.dragossusi.data.lathetools.api.ToolHolderRepository
import ro.dragossusi.data.lathetools.api.model.ToolHolder

/** Remote kRPC implementation for [ToolHolderRepository]. */
class ToolHolderRepositoryRemote(
    private val client: ToolsRpcClient,
) : ToolHolderRepository {

    override suspend fun getToolHolders(): List<ToolHolder> =
        client.call { it.getToolHolders() }

    override suspend fun createToolHolder(toolHolder: ToolHolder) =
        client.call { it.createToolHolder(toolHolder) }

    override suspend fun updateToolHolder(toolHolder: ToolHolder) =
        client.call { it.updateToolHolder(toolHolder) }

    override suspend fun deleteToolHolder(toolHolder: ToolHolder): Boolean =
        client.call { it.deleteToolHolder(toolHolder) }
}
