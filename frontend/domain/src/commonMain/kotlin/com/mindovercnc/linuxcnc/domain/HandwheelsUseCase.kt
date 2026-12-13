package com.mindovercnc.linuxcnc.domain

import ro.dragossusi.data.lathehal.api.HalRepository
import ro.dragossusi.model.HandWheelsUiModel
import ro.dragossusi.data.common.api.TaskStatusRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map
import ro.dragossusi.proto.linuxcnc.status.TaskMode

class HandWheelsUseCase(
    taskStatusRepository: TaskStatusRepository,
    halRepository: HalRepository,
) {

    @OptIn(FlowPreview::class)
    val handWheelsUiModel =
        combine(
            taskStatusRepository.taskStatusFlow.map { it.taskMode == TaskMode.TASK_MODE_MANUAL },
            halRepository.jogIncrementValue().debounce(200L)
        ) { isManualMode, jogIncrement ->
            HandWheelsUiModel(isManualMode, jogIncrement)
        }
}
