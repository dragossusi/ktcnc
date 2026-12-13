package com.mindovercnc.linuxcnc.domain

import ro.dragossusi.data.settings.api.model.DoubleKey
import ro.dragossusi.data.settings.api.SettingsRepository
import kotlinx.coroutines.flow.Flow

class TaperUseCase(
    private val settingsRepository: SettingsRepository
) {
    fun taperAngleFlow(): Flow<Double> {
        return settingsRepository.flow(DoubleKey.TaperAngle)
    }
}