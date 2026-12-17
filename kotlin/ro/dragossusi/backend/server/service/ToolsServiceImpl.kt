package ro.dragossusi.ktcnc.server.service

import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.FeedsAndSpeedsRepository
import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.ToolHolderRepository
import ro.dragossusi.data.lathetools.api.WorkpieceMaterialRepository
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.FeedsAndSpeedsEntry
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolHolder
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial
import ro.dragossusi.ktcnc.rpc.ToolsService

/** Implementation for [ToolsService] backed by the local Room database repositories. */
class ToolsServiceImpl(
    private val latheToolRepository: LatheToolRepository,
    private val toolHolderRepository: ToolHolderRepository,
    private val cuttingInsertsRepository: CuttingInsertsRepository,
    private val workpieceMaterialRepository: WorkpieceMaterialRepository,
    private val feedsAndSpeedsRepository: FeedsAndSpeedsRepository,
) : ToolsService {

    override suspend fun getLatheTools(): List<LatheTool> =
        latheToolRepository.getLatheTools()

    override suspend fun getUnmountedLatheTools(): List<LatheTool> =
        latheToolRepository.getUnmountedLatheTools()

    override suspend fun createLatheTool(latheTool: LatheTool) =
        latheToolRepository.createLatheTool(latheTool)

    override suspend fun updateLatheTool(latheTool: LatheTool) =
        latheToolRepository.updateLatheTool(latheTool)

    override suspend fun deleteLatheTool(latheTool: LatheTool): Boolean =
        latheToolRepository.deleteLatheTool(latheTool)

    override suspend fun getToolHolders(): List<ToolHolder> =
        toolHolderRepository.getToolHolders()

    override suspend fun createToolHolder(toolHolder: ToolHolder) =
        toolHolderRepository.createToolHolder(toolHolder)

    override suspend fun updateToolHolder(toolHolder: ToolHolder) =
        toolHolderRepository.updateToolHolder(toolHolder)

    override suspend fun deleteToolHolder(toolHolder: ToolHolder): Boolean =
        toolHolderRepository.deleteToolHolder(toolHolder)

    override suspend fun insertCuttingInsert(cuttingInsert: CuttingInsert) =
        cuttingInsertsRepository.insert(cuttingInsert)

    override suspend fun updateCuttingInsert(cuttingInsert: CuttingInsert) =
        cuttingInsertsRepository.update(cuttingInsert)

    override suspend fun findAllCuttingInserts(): List<CuttingInsert> =
        cuttingInsertsRepository.findAll()

    override suspend fun deleteCuttingInsert(cuttingInsert: CuttingInsert) =
        cuttingInsertsRepository.delete(cuttingInsert)

    override suspend fun insertWorkpieceMaterial(wpMaterial: WorkpieceMaterial) =
        workpieceMaterialRepository.insert(wpMaterial)

    override suspend fun findAllWorkpieceMaterials(): List<WorkpieceMaterial> =
        workpieceMaterialRepository.findAll()

    override suspend fun findAllFeedsAndSpeeds(): List<FeedsAndSpeedsEntry> =
        feedsAndSpeedsRepository.findAll()

    override suspend fun findFeedsAndSpeedsByInsert(insertId: Int): List<FeedsAndSpeedsEntry> =
        feedsAndSpeedsRepository.findByInsert(insertId)

    override suspend fun upsertFeedsAndSpeeds(entry: FeedsAndSpeedsEntry) =
        feedsAndSpeedsRepository.upsert(entry)

    override suspend fun deleteFeedsAndSpeeds(entry: FeedsAndSpeedsEntry) =
        feedsAndSpeedsRepository.delete(entry)
}
