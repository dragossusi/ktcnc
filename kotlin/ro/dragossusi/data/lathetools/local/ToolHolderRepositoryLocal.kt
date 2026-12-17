package ro.dragossusi.data.lathetools.local

import ro.dragossusi.backend.database.dao.CuttingInsertDao
import ro.dragossusi.backend.database.dao.ToolHolderDao
import ro.dragossusi.backend.database.entity.ToolHolderEntity
import ro.dragossusi.data.lathetools.api.ToolHolderRepository
import ro.dragossusi.data.lathetools.api.model.ToolHolder

/** Implementation for [ToolHolderRepository]. */
class ToolHolderRepositoryLocal(
    private val toolHolderDao: ToolHolderDao,
    private val cuttingInsertDao: CuttingInsertDao,
) : ToolHolderRepository {

    override suspend fun getToolHolders(): List<ToolHolder> {
        return toolHolderDao.getAllWithCutter().map { (cutter, toolHolder) ->
            ToolHolder(
                holderNumber = toolHolder.holderNumber,
                type = toolHolder.holderType,
                latheTool = cutter?.toLatheTool(cuttingInsertDao),
                clampingPosition = toolHolder.clampingPosition,
                xOffset = toolHolder.xOffset,
                zOffset = toolHolder.zOffset,
            )
        }
    }

    override suspend fun createToolHolder(toolHolder: ToolHolder) {
        val entity = ToolHolderEntity(
            holderNumber = toolHolder.holderNumber,
            holderType = toolHolder.type,
            cutterId = toolHolder.latheTool?.toolId,
            clampingPosition = toolHolder.clampingPosition,
            xOffset = toolHolder.xOffset,
            zOffset = toolHolder.zOffset,
        )
        toolHolderDao.insert(entity)
    }

    override suspend fun updateToolHolder(toolHolder: ToolHolder) {
        val entity = ToolHolderEntity(
            holderNumber = toolHolder.holderNumber,
            holderType = toolHolder.type,
            cutterId = toolHolder.latheTool?.toolId,
            clampingPosition = toolHolder.clampingPosition,
            xOffset = toolHolder.xOffset,
            zOffset = toolHolder.zOffset,
        )
        toolHolderDao.update(entity)
    }

    override suspend fun deleteToolHolder(toolHolder: ToolHolder): Boolean {
        return toolHolderDao.deleteByNumber(toolHolder.holderNumber) != 0
    }
}
