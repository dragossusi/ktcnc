package ro.dragossusi.data.lathetools.remote

import ro.dragossusi.data.lathetools.api.FeedsAndSpeedsRepository
import ro.dragossusi.data.lathetools.api.model.FeedsAndSpeedsEntry

/** Remote kRPC implementation for [FeedsAndSpeedsRepository]. */
class FeedsAndSpeedsRepositoryRemote(
    private val client: ToolsRpcClient,
) : FeedsAndSpeedsRepository {

    override suspend fun findAll(): List<FeedsAndSpeedsEntry> =
        client.call { it.findAllFeedsAndSpeeds() }

    override suspend fun findByInsert(insertId: Int): List<FeedsAndSpeedsEntry> =
        client.call { it.findFeedsAndSpeedsByInsert(insertId) }

    override suspend fun upsert(entry: FeedsAndSpeedsEntry) =
        client.call { it.upsertFeedsAndSpeeds(entry) }

    override suspend fun delete(entry: FeedsAndSpeedsEntry) =
        client.call { it.deleteFeedsAndSpeeds(entry) }
}
