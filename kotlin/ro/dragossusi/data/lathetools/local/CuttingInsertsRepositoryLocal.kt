package ro.dragossusi.data.lathetools.local

import ro.dragossusi.backend.database.dao.CuttingInsertDao
import ro.dragossusi.backend.database.entity.CuttingInsertEntity
import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.model.CuttingInsert

/** Implementation for [CuttingInsertsRepository]. */
class CuttingInsertsRepositoryLocal(
    private val cuttingInsertDao: CuttingInsertDao,
) : CuttingInsertsRepository {

    override suspend fun insert(cuttingInsert: CuttingInsert) {
        val entity = cuttingInsert.toEntity()
        cuttingInsertDao.insert(entity)
    }

    override suspend fun update(cuttingInsert: CuttingInsert) {
        val entity = cuttingInsert.toEntity()
        cuttingInsertDao.update(entity)
    }

    override suspend fun findAll(): List<CuttingInsert> {
        return cuttingInsertDao.getAll().map { it.toCuttingInsert() }
    }

    override suspend fun delete(cuttingInsert: CuttingInsert) {
        return cuttingInsertDao.delete(cuttingInsert.toEntity())
    }

    private fun CuttingInsert.toEntity() = CuttingInsertEntity(
        id = id ?: 0,
        madeOf = madeOf,
        code = code,
        tipRadius = tipRadius,
        tipAngle = tipAngle,
        size = size,
    )
}
