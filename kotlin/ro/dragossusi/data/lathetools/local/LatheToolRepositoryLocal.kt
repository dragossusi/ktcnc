package ro.dragossusi.data.lathetools.local

import mu.KotlinLogging
import ro.dragossusi.backend.database.dao.CuttingInsertDao
import ro.dragossusi.backend.database.dao.LatheToolDao
import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.model.LatheTool

/** Implementation for [LatheToolRepository]. */
class LatheToolRepositoryLocal(
    private val latheToolDao: LatheToolDao,
    private val cuttingInsertDao: CuttingInsertDao,
) : LatheToolRepository {

    override suspend fun getLatheTools(): List<LatheTool> {
        return latheToolDao.getAll().also {
            LOG.info { "Found ${it.size} lathe tools" }
        }.mapNotNull { it.toLatheTool(cuttingInsertDao) }
    }

    override suspend fun getUnmountedLatheTools(): List<LatheTool> {
        return latheToolDao.getUnmountedTools().mapNotNull { it.toLatheTool(cuttingInsertDao) }
    }

    override suspend fun createLatheTool(latheTool: LatheTool) {
        latheToolDao.insert(latheTool.toEntity(id = 0))
    }

    override suspend fun updateLatheTool(latheTool: LatheTool) {
        val id = latheTool.toolId ?: return
        latheToolDao.upsert(latheTool.toEntity(id = id))
    }

    override suspend fun deleteLatheTool(latheTool: LatheTool): Boolean {
        val id = latheTool.toolId ?: return false
        return latheToolDao.deleteById(id) != 0
    }

    private companion object {
        val LOG = KotlinLogging.logger("LatheToolRepository")
    }
}
