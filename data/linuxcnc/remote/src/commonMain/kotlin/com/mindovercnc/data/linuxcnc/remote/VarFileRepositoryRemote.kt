package com.mindovercnc.data.linuxcnc.remote

import ro.dragossusi.data.linuxcnc.api.VarFileRepository
import ro.dragossusi.data.linuxcnc.api.model.ParametersState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import mu.KotlinLogging

/** Implementation for [VarFileRepository]. */
class VarFileRepositoryRemote : VarFileRepository {

    init {
        LOG.warn { "Remote implementation is missing" }
    }

    override fun getParametersState(): Flow<ParametersState> {
        /* no-op */
        return emptyFlow()
    }

    companion object {
        private val LOG = KotlinLogging.logger("VarFileRepository")
    }
}
