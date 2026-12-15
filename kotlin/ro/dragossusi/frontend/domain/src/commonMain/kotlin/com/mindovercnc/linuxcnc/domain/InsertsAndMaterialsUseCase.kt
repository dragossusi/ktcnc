package com.mindovercnc.linuxcnc.domain

import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.dispatcher.createScope
import ro.dragossusi.data.lathetools.api.CuttingInsertsRepository
import ro.dragossusi.data.lathetools.api.model.CuttingInsert

class InsertsAndMaterialsUseCase(
    ioDispatcher: IoDispatcher,
    private val cuttingInsertsRepository: CuttingInsertsRepository,
) {

    private val scope = ioDispatcher.createScope()
    suspend fun createCuttingInsert(cuttingInsert: CuttingInsert) {}

    suspend fun updateCuttingInsert(cuttingInsert: CuttingInsert) {}

    suspend fun getCuttingInserts(): List<CuttingInsert> {
        return cuttingInsertsRepository.findAll()
    }
}
