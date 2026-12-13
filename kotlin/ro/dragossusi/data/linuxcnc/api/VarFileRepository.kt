package ro.dragossusi.data.linuxcnc.api

import ro.dragossusi.data.linuxcnc.api.model.ParametersState
import kotlinx.coroutines.flow.Flow

interface VarFileRepository {
    fun getParametersState(): Flow<ParametersState>
}