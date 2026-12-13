package com.mindovercnc.linuxcnc.domain.tools

import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.ToolHolderRepository
import ro.dragossusi.data.lathetools.api.model.LatheTool
import ro.dragossusi.data.lathetools.api.model.ToolHolder
import ro.dragossusi.data.lathetools.api.model.ToolHolderType
import ro.dragossusi.model.TipOrientation

class ToolHolderUseCase
constructor(
    private val toolHolderRepository: ToolHolderRepository,
    private val latheToolRepository: LatheToolRepository,
) {

    suspend fun getToolHolders(): List<ToolHolder> = toolHolderRepository.getToolHolders()

    suspend fun createToolHolder(toolHolder: ToolHolder) =
        toolHolderRepository.createToolHolder(toolHolder)

    suspend fun updateToolHolder(toolHolder: ToolHolder) =
        toolHolderRepository.updateToolHolder(toolHolder)

    suspend fun deleteToolHolder(toolHolder: ToolHolder) =
        toolHolderRepository.deleteToolHolder(toolHolder)

    suspend fun getUnmountedLatheTools(holderType: ToolHolderType): List<LatheTool> {
        val allTools = latheToolRepository.getUnmountedLatheTools()
        val filteredTools =
            when (holderType) {
                ToolHolderType.Generic ->
                    allTools.filter {
                        it is LatheTool.Turning ||
                            it is LatheTool.Boring ||
                            it is LatheTool.Parting ||
                            it is LatheTool.Grooving ||
                            it is LatheTool.OdThreading ||
                            it is LatheTool.IdThreading ||
                            it is LatheTool.Slotting
                    }
                ToolHolderType.Centered ->
                    allTools.filter { it is LatheTool.Drilling || it is LatheTool.Reaming }
                ToolHolderType.Parting ->
                    allTools.filter {
                        it is LatheTool.Parting ||
                            (it is LatheTool.Grooving &&
                                it.tipOrientation == TipOrientation.Position6)
                    }
                ToolHolderType.Boring ->
                    allTools.filter {
                        it is LatheTool.Boring ||
                            (it is LatheTool.Grooving &&
                                it.tipOrientation == TipOrientation.Position8)
                    }
            }
        return filteredTools
    }
}
