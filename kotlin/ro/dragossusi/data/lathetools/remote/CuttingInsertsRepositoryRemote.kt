package ro.dragossusi.data.lathetools.remote

import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.model.CuttingInsert

/** Remote kRPC implementation for [CuttingInsertsRepository]. */
class CuttingInsertsRepositoryRemote(
    private val client: ToolsRpcClient,
) : CuttingInsertsRepository {

    override suspend fun insert(cuttingInsert: CuttingInsert) =
        client.call { it.insertCuttingInsert(cuttingInsert) }

    override suspend fun update(cuttingInsert: CuttingInsert) =
        client.call { it.updateCuttingInsert(cuttingInsert) }

    override suspend fun findAll(): List<CuttingInsert> =
        client.call { it.findAllCuttingInserts() }

    override suspend fun delete(cuttingInsert: CuttingInsert) =
        client.call { it.deleteCuttingInsert(cuttingInsert) }
}
