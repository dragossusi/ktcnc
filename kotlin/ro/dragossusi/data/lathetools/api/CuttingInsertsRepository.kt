package ro.dragossusi.data.lathetools.api

import ro.dragossusi.data.lathetools.api.model.CuttingInsert

interface CuttingInsertsRepository {
    suspend fun insert(cuttingInsert: CuttingInsert)

    suspend fun update(cuttingInsert: CuttingInsert)

    suspend fun findAll(): List<CuttingInsert>

    suspend fun delete(cuttingInsert: CuttingInsert)
}
