package ro.dragossusi.data.common.impl

import ro.dragossusi.data.linuxcnc.api.CncStatusRepository
import ro.dragossusi.data.common.api.TaskStatusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ro.dragossusi.proto.linuxcnc.status.TaskStatus

/** Implementation for [TaskStatusRepository]. */
class TaskStatusRepositoryImpl(private val cncStatusRepository: CncStatusRepository) :
    TaskStatusRepository {
    override val taskStatusFlow: Flow<TaskStatus>
        get() = cncStatusRepository.cncStatusFlow.map { it.taskStatus }
}
