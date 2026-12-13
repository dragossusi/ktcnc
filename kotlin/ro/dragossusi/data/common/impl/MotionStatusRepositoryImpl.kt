package ro.dragossusi.data.common.impl

import ro.dragossusi.data.linuxcnc.api.CncStatusRepository
import ro.dragossusi.data.common.api.MotionStatusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ro.dragossusi.proto.linuxcnc.status.MotionStatus

/** Implementation for [MotionStatusRepository]. */
class MotionStatusRepositoryImpl(private val cncStatusRepository: CncStatusRepository) :
    MotionStatusRepository {
    override val motionStatusFlow: Flow<MotionStatus>
        get() = cncStatusRepository.cncStatusFlow.map { it.motionStatus }
}
