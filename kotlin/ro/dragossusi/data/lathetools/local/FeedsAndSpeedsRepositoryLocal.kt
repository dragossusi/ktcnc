package ro.dragossusi.data.lathetools.local

import ro.dragossusi.backend.database.dao.FeedsAndSpeedsDao
import ro.dragossusi.backend.database.entity.FeedsAndSpeedsEntity
import ro.dragossusi.data.lathetools.api.FeedsAndSpeedsRepository
import ro.dragossusi.data.lathetools.api.model.FeedsAndSpeedsEntry

/** Local Room implementation for [FeedsAndSpeedsRepository]. */
class FeedsAndSpeedsRepositoryLocal(
    private val feedsAndSpeedsDao: FeedsAndSpeedsDao,
) : FeedsAndSpeedsRepository {

    override suspend fun findAll(): List<FeedsAndSpeedsEntry> =
        feedsAndSpeedsDao.getAll().map { it.toModel() }

    override suspend fun findByInsert(insertId: Int): List<FeedsAndSpeedsEntry> =
        feedsAndSpeedsDao.getByInsertId(insertId).map { it.toModel() }

    override suspend fun upsert(entry: FeedsAndSpeedsEntry) {
        feedsAndSpeedsDao.upsert(entry.toEntity())
    }

    override suspend fun delete(entry: FeedsAndSpeedsEntry) {
        feedsAndSpeedsDao.delete(entry.toEntity())
    }

    private fun FeedsAndSpeedsEntity.toModel() = FeedsAndSpeedsEntry(
        id = id,
        insertId = insertId,
        materialId = materialId,
        cssMin = cssMin,
        cssMax = cssMax,
        feedMin = feedMin,
        feedMax = feedMax,
        docMin = docMin,
        docMax = docMax,
    )

    private fun FeedsAndSpeedsEntry.toEntity() = FeedsAndSpeedsEntity(
        id = id ?: 0,
        insertId = insertId,
        materialId = materialId,
        cssMin = cssMin,
        cssMax = cssMax,
        feedMin = feedMin,
        feedMax = feedMax,
        docMin = docMin,
        docMax = docMax,
    )
}
