package ro.dragossusi.ktcnc.rpc

import kotlinx.rpc.annotations.Rpc
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.FeedsAndSpeedsEntry
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolHolder
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial

@Rpc
interface ToolsService {
    suspend fun getLatheTools(): List<LatheTool>
    suspend fun getUnmountedLatheTools(): List<LatheTool>
    suspend fun createLatheTool(latheTool: LatheTool)
    suspend fun updateLatheTool(latheTool: LatheTool)
    suspend fun deleteLatheTool(latheTool: LatheTool): Boolean

    suspend fun getToolHolders(): List<ToolHolder>
    suspend fun createToolHolder(toolHolder: ToolHolder)
    suspend fun updateToolHolder(toolHolder: ToolHolder)
    suspend fun deleteToolHolder(toolHolder: ToolHolder): Boolean

    suspend fun insertCuttingInsert(cuttingInsert: CuttingInsert)
    suspend fun updateCuttingInsert(cuttingInsert: CuttingInsert)
    suspend fun findAllCuttingInserts(): List<CuttingInsert>
    suspend fun deleteCuttingInsert(cuttingInsert: CuttingInsert)

    suspend fun insertWorkpieceMaterial(wpMaterial: WorkpieceMaterial)
    suspend fun findAllWorkpieceMaterials(): List<WorkpieceMaterial>

    suspend fun findAllFeedsAndSpeeds(): List<FeedsAndSpeedsEntry>
    suspend fun findFeedsAndSpeedsByInsert(insertId: Int): List<FeedsAndSpeedsEntry>
    suspend fun upsertFeedsAndSpeeds(entry: FeedsAndSpeedsEntry)
    suspend fun deleteFeedsAndSpeeds(entry: FeedsAndSpeedsEntry)
}
