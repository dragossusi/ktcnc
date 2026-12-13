package ro.dragossusi.data.lathetools.api

import ro.dragossusi.data.lathetools.api.model.ToolHolder

interface ToolHolderRepository {
    suspend fun getToolHolders(): List<ToolHolder>
    suspend fun createToolHolder(toolHolder: ToolHolder)
    suspend fun updateToolHolder(toolHolder: ToolHolder)
    suspend fun deleteToolHolder(toolHolder: ToolHolder): Boolean
}
