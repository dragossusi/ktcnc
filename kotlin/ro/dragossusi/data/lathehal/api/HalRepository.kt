package ro.dragossusi.data.lathehal.api

import ro.dragossusi.data.lathehal.api.model.JoystickStatus
import ro.dragossusi.data.lathehal.api.model.JoystickPosition
import ro.dragossusi.data.lathehal.api.model.SpindleSwitchStatus
import kotlinx.coroutines.flow.Flow

interface HalRepository {
    fun getJoystickStatus(): Flow<JoystickStatus>

    fun getJoystickPosition(): Flow<JoystickPosition>

    fun getJoystickRapidState(): Flow<Boolean>

    fun setPowerFeedingStatus(isActive: Boolean)

    fun setSpindleStarted(isStarted: Boolean)

    fun getSpindleSwitchStatus(): Flow<SpindleSwitchStatus>

    fun getCycleStartStatus(): Flow<Boolean>

    fun getCycleStopStatus(): Flow<Boolean>

    fun actualSpindleSpeed(): Flow<Float>

    fun jogIncrementValue(): Flow<Float>

    fun getToolChangeToolNumber(): Flow<Int>

    fun getToolChangeRequest(): Flow<Boolean>

    suspend fun setToolChangedResponse()

    fun setAxisLimitXMin(value: Double)

    fun setAxisLimitXMax(value: Double)

    fun setAxisLimitZMin(value: Double)

    fun setAxisLimitZMax(value: Double)
}