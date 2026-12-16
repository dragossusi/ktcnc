package ro.dragossusi.data.lathetools.remote

import ro.dragossusi.data.lathetools.api.WorkpieceMaterialRepository
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial

/** Remote kRPC implementation for [WorkpieceMaterialRepository]. */
class WorkpieceMaterialRepositoryRemote(
    private val client: ToolsRpcClient,
) : WorkpieceMaterialRepository {

    override suspend fun insert(wpMaterial: WorkpieceMaterial) =
        client.call { it.insertWorkpieceMaterial(wpMaterial) }

    override suspend fun findAll(): List<WorkpieceMaterial> =
        client.call { it.findAllWorkpieceMaterials() }
}
