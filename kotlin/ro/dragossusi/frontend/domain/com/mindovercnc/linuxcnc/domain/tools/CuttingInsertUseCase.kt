package com.mindovercnc.linuxcnc.domain.tools

import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.FeedsAndSpeedsRepository
import ro.dragossusi.data.lathetools.api.WorkpieceMaterialRepository
import ro.dragossusi.data.lathetools.api.model.CuttingInsert
import ro.dragossusi.data.lathetools.api.model.FeedsAndSpeedsEntry
import ro.dragossusi.data.lathetools.api.model.WorkpieceMaterial
import ro.dragossusi.model.FeedsAndSpeeds
import ro.dragossusi.model.MaterialCategory

class CuttingInsertUseCase(
    private val cuttingInsertsRepository: CuttingInsertsRepository,
    private val feedsAndSpeedsRepository: FeedsAndSpeedsRepository,
    private val workpieceMaterialRepository: WorkpieceMaterialRepository,
) {

    suspend fun createCuttingInsert(cuttingInsert: CuttingInsert) =
        cuttingInsertsRepository.insert(cuttingInsert)

    suspend fun updateCuttingInsert(cuttingInsert: CuttingInsert) =
        cuttingInsertsRepository.update(cuttingInsert)

    suspend fun getCuttingInserts(): List<CuttingInsert> = cuttingInsertsRepository.findAll()

    suspend fun deleteCuttingInsert(insert: CuttingInsert) = cuttingInsertsRepository.delete(insert)

    suspend fun getFeedsAndSpeedsForInsert(insertId: Int): List<FeedsAndSpeeds> {
        val materialsById = workpieceMaterialRepository.findAll().associateBy { it.id }
        return feedsAndSpeedsRepository.findByInsert(insertId).map { entry ->
            val material = materialsById[entry.materialId]
            FeedsAndSpeeds(
                id = entry.id,
                insertId = entry.insertId,
                materialId = entry.materialId,
                materialName = material?.name ?: "#${entry.materialId}",
                materialCategory = inferCategory(material?.name),
                ap = entry.docMin..entry.docMax,
                fn = entry.feedMin..entry.feedMax,
                vc = entry.cssMin.toInt()..entry.cssMax.toInt(),
            )
        }
    }

    suspend fun saveFeedsAndSpeeds(feedsAndSpeeds: FeedsAndSpeeds) {
        val insertId =
            feedsAndSpeeds.insertId
                ?: cuttingInsertsRepository.findAll().firstOrNull()?.id
                ?: return

        val materialId = resolveMaterialId(feedsAndSpeeds) ?: return

        feedsAndSpeedsRepository.upsert(
            FeedsAndSpeedsEntry(
                id = feedsAndSpeeds.id,
                insertId = insertId,
                materialId = materialId,
                cssMin = feedsAndSpeeds.vc.start.toDouble(),
                cssMax = feedsAndSpeeds.vc.endInclusive.toDouble(),
                feedMin = feedsAndSpeeds.fn.start,
                feedMax = feedsAndSpeeds.fn.endInclusive,
                docMin = feedsAndSpeeds.ap.start,
                docMax = feedsAndSpeeds.ap.endInclusive,
            )
        )
    }

    suspend fun deleteFeedsAndSpeeds(feedsAndSpeeds: FeedsAndSpeeds) {
        val id = feedsAndSpeeds.id ?: return
        val insertId = feedsAndSpeeds.insertId ?: return
        val materialId = feedsAndSpeeds.materialId ?: return
        feedsAndSpeedsRepository.delete(
            FeedsAndSpeedsEntry(
                id = id,
                insertId = insertId,
                materialId = materialId,
                cssMin = feedsAndSpeeds.vc.start.toDouble(),
                cssMax = feedsAndSpeeds.vc.endInclusive.toDouble(),
                feedMin = feedsAndSpeeds.fn.start,
                feedMax = feedsAndSpeeds.fn.endInclusive,
                docMin = feedsAndSpeeds.ap.start,
                docMax = feedsAndSpeeds.ap.endInclusive,
            )
        )
    }

    private suspend fun resolveMaterialId(feedsAndSpeeds: FeedsAndSpeeds): Int? {
        feedsAndSpeeds.materialId?.let { return it }
        val existing = workpieceMaterialRepository.findAll()
        val matched = existing.find { it.name.equals(feedsAndSpeeds.materialName, ignoreCase = true) }
        if (matched?.id != null) return matched.id
        if (feedsAndSpeeds.materialName.isNotBlank()) {
            workpieceMaterialRepository.insert(WorkpieceMaterial(name = feedsAndSpeeds.materialName))
            return workpieceMaterialRepository
                .findAll()
                .find { it.name.equals(feedsAndSpeeds.materialName, ignoreCase = true) }
                ?.id
        }
        return existing.firstOrNull()?.id
    }

    private fun inferCategory(name: String?): MaterialCategory {
        val lower = name?.lowercase().orEmpty()
        return when {
            "stainless" in lower -> MaterialCategory.M
            "cast" in lower -> MaterialCategory.K
            "alumin" in lower || "brass" in lower || "non ferrous" in lower || "delrin" in lower ->
                MaterialCategory.N
            "super" in lower || "titanium" in lower || "inconel" in lower -> MaterialCategory.S
            "hard" in lower -> MaterialCategory.H
            else -> MaterialCategory.P
        }
    }
}
