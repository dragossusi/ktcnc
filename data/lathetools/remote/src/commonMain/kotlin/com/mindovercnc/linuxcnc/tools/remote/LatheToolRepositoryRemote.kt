package com.mindovercnc.linuxcnc.tools.remote

import ro.dragossusi.data.lathetools.api.LatheToolRepository
import ro.dragossusi.data.lathetools.api.model.LatheTool
import mu.KotlinLogging

/** Implementation for [LatheToolRepository]. */
class LatheToolRepositoryRemote : LatheToolRepository {

    init {
        LOG.warn { "Remote implementation is missing" }
    }

    override suspend fun getLatheTools(): List<LatheTool> {
        /* no-op */
        return emptyList()
    }

    override suspend fun getUnmountedLatheTools(): List<LatheTool> {
        /* no-op */
        return emptyList()
    }

    override suspend fun createLatheTool(latheTool: LatheTool) {
        /* no-op */
    }

    override suspend fun updateLatheTool(latheTool: LatheTool) {
        /* no-op */
    }

    override suspend fun deleteLatheTool(latheTool: LatheTool): Boolean {
        /* no-op */
        return false
    }

    companion object {
        private val LOG = KotlinLogging.logger("LatheToolsRepository")
    }
}
