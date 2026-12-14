package ro.dragossusi.data.linuxcnc.remote

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import mu.KotlinLogging
import ro.dragossusi.data.linuxcnc.api.VarFileRepository
import ro.dragossusi.data.linuxcnc.api.model.ParametersState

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
