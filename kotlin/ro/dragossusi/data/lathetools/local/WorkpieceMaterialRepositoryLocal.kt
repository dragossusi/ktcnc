package ro.dragossusi.data.lathetools.local

import ro.dragossusi.backend.database.dao.WorkPieceMaterialDao
import ro.dragossusi.backend.database.entity.WorkpieceMaterialEntity
import ro.dragossusi.data.lathetools.api.WorkpieceMaterialRepository
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial


/** Implementation for [WorkpieceMaterialRepository]. */
class WorkpieceMaterialRepositoryLocal(
    private val workPieceMaterialDao: WorkPieceMaterialDao
) : WorkpieceMaterialRepository {

    override suspend fun insert(wpMaterial: WorkpieceMaterial) {
        val entity = WorkpieceMaterialEntity(name = wpMaterial.name, category = "")
        workPieceMaterialDao.insert(entity)
    }

    override suspend fun findAll(): List<WorkpieceMaterial> {
        return workPieceMaterialDao.getAll().map { it.toWorkpieceMaterial() }
    }

}
