package ro.dragossusi.data.common.impl

import ro.dragossusi.data.linuxcnc.api.CncStatusRepository
import ro.dragossusi.data.common.api.IoStatusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ro.dragossusi.proto.linuxcnc.status.IoStatus

/** Implementation for [IoStatusRepository]. */
class IoStatusRepositoryImpl(private val cncStatusRepository: CncStatusRepository) :
    IoStatusRepository {
    override val ioStatusFlow: Flow<IoStatus>
        get() = cncStatusRepository.cncStatusFlow.map { it.ioStatus }
}
