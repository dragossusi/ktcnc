package ro.dragossusi.data.lathetools.api

import ro.dragossusi.data.lathetools.api.model.LatheTool

interface LatheToolRepository {
    suspend fun getLatheTools(): List<LatheTool>
    suspend fun getUnmountedLatheTools(): List<LatheTool>
    suspend fun createLatheTool(latheTool: LatheTool)
    suspend fun updateLatheTool(latheTool: LatheTool)
    suspend fun deleteLatheTool(latheTool: LatheTool): Boolean
}
