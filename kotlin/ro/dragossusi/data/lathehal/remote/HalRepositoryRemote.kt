package ro.dragossusi.data.lathehal.remote

import io.grpc.StatusException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import mu.KotlinLogging
import ro.dragossusi.data.lathehal.api.HalRepository
import ro.dragossusi.data.lathehal.api.model.JoystickPosition
import ro.dragossusi.data.lathehal.api.model.JoystickStatus
import ro.dragossusi.data.lathehal.api.model.SpindleSwitchStatus
import ro.dragossusi.proto.linuxcnc.CreateComponentRequest
import ro.dragossusi.proto.linuxcnc.CreatePinRequest
import ro.dragossusi.proto.linuxcnc.GetPinsRequest
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.ReadyComponentRequest
import ro.dragossusi.proto.linuxcnc.SetPinValueRequest
import ro.dragossusi.proto.linuxcnc.hal.HalComponent
import ro.dragossusi.proto.linuxcnc.hal.HalPin
import ro.dragossusi.proto.linuxcnc.hal.HalPinDir
import ro.dragossusi.proto.linuxcnc.hal.HalPinType
import ro.dragossusi.proto.linuxcnc.hal.HalPinValue

/** Implementation for [HalRepository] backed by `linuxcnc-grpc` HAL RPCs. */
class HalRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub,
    private val refreshRateMs: Long = DEFAULT_REFRESH_RATE_MS,
) : HalRepository {
    private var halComponent: HalComponent? = null
    private var pinIsPowerFeeding: HalPin? = null
    private var pinSpindleStarted: HalPin? = null
    private var pinAxisLimitXMin: HalPin? = null
    private var pinAxisLimitXMax: HalPin? = null
    private var pinAxisLimitZMin: HalPin? = null
    private var pinAxisLimitZMax: HalPin? = null
    private var pinToolChangeResponse: HalPin? = null

    /** Single batched snapshot flow polling all component pins via `GetPins`. */
    private val pinsSnapshotFlow: Flow<Map<String, HalPinValue>> = flow {
        val request = GetPinsRequest.newBuilder().setComponentName(ComponentName).build()
        while (true) {
            try {
                val response = linuxCncGrpc.getPins(request)
                val map = buildMap(response.pinsCount) {
                    for (pin in response.pinsList) {
                        val shortName = pin.name.removePrefix("$ComponentName.")
                        put(shortName, pin.value)
                    }
                }
                emit(map)
            } catch (e: CancellationException) {
                throw e
            } catch (e: StatusException) {
                logger.error(e) { "Failed to poll HAL pins: ${e.status}" }
            } catch (e: Exception) {
                logger.error(e) { "Failed to poll HAL pins" }
            }
            delay(refreshRateMs)
        }
    }

    suspend fun initialize() {
        if (halComponent != null) return
        val component = createComponent(ComponentName) ?: return
        halComponent = component
        initPins(component)
    }

    private suspend fun createComponent(name: String): HalComponent? {
        val request = CreateComponentRequest.newBuilder().setName(name).build()
        return try {
            linuxCncGrpc.createComponent(request)
        } catch (e: Exception) {
            logger.error(e) { "Failed to create HAL component $name" }
            null
        }
    }

    private suspend fun HalComponent.addPin(name: String, type: HalPinType, dir: HalPinDir): HalPin {
        val request = CreatePinRequest.newBuilder()
            .setComponentName(this.name)
            .setName(name)
            .setType(type)
            .setDir(dir)
            .build()
        return linuxCncGrpc.createPin(request)
    }

    private suspend fun initPins(component: HalComponent) {
        component.addPin(PinJoystickXPlus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinJoystickXMinus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinJoystickZPlus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinJoystickZMinus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinJoystickRapid, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinIsPowerFeeding = component.addPin(PinIsPowerFeeding, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_OUT)
        component.addPin(PinSpindleSwitchRevIn, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinSpindleSwitchFwdIn, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinSpindleStarted = component.addPin(PinSpindleStarted, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_OUT)
        component.addPin(PinCycleStart, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinCycleStop, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinJogIncrement, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinSpindleActualRpm, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_IN)

        pinAxisLimitXMin = component.addPin(PinAxisLimitXMin, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)
        pinAxisLimitXMax = component.addPin(PinAxisLimitXMax, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)
        pinAxisLimitZMin = component.addPin(PinAxisLimitZMin, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)
        pinAxisLimitZMax = component.addPin(PinAxisLimitZMax, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)

        component.addPin(PinToolChangeToolNo, HalPinType.HAL_PIN_TYPE_S32, HalPinDir.HAL_PIN_DIR_IN)
        component.addPin(PinToolChangeRequest, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinToolChangeResponse =
            component.addPin(PinToolChangeResponse, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_OUT)

        linuxCncGrpc.readyComponent(
            ReadyComponentRequest.newBuilder().setName(component.name).build()
        )
    }

    private val HalPin.fullPinName: String
        get() = if (componentName.isNotEmpty() && !name.startsWith("$componentName.")) {
            "$componentName.$name"
        } else {
            name
        }

    override fun getJoystickStatus(): Flow<JoystickStatus> {
        return pinsSnapshotFlow.map { pins ->
            val isRapid = pins[PinJoystickRapid]?.bitValue == true
            when {
                pins[PinJoystickXPlus]?.bitValue == true -> JoystickStatus(JoystickStatus.Position.XPlus, isRapid)
                pins[PinJoystickXMinus]?.bitValue == true -> JoystickStatus(JoystickStatus.Position.XMinus, isRapid)
                pins[PinJoystickZPlus]?.bitValue == true -> JoystickStatus(JoystickStatus.Position.ZPlus, isRapid)
                pins[PinJoystickZMinus]?.bitValue == true -> JoystickStatus(JoystickStatus.Position.ZMinus, isRapid)
                else -> JoystickStatus(JoystickStatus.Position.Neutral, false)
            }
        }.distinctUntilChanged()
    }

    override fun getJoystickPosition(): Flow<JoystickPosition> {
        return pinsSnapshotFlow.map { pins ->
            when {
                pins[PinJoystickXPlus]?.bitValue == true -> JoystickPosition.XPlus
                pins[PinJoystickXMinus]?.bitValue == true -> JoystickPosition.XMinus
                pins[PinJoystickZPlus]?.bitValue == true -> JoystickPosition.ZPlus
                pins[PinJoystickZMinus]?.bitValue == true -> JoystickPosition.ZMinus
                else -> JoystickPosition.Neutral
            }
        }.distinctUntilChanged()
    }

    override fun getJoystickRapidState(): Flow<Boolean> {
        return pinsSnapshotFlow
            .map { pins -> pins[PinJoystickRapid]?.bitValue == true }
            .distinctUntilChanged()
    }

    override fun setPowerFeedingStatus(isActive: Boolean) {
        pinIsPowerFeeding?.setPinValue(isActive)
    }

    override fun setSpindleStarted(isStarted: Boolean) {
        pinSpindleStarted?.setPinValue(isStarted)
    }

    override fun getSpindleSwitchStatus(): Flow<SpindleSwitchStatus> {
        return pinsSnapshotFlow.map { pins ->
            when {
                pins[PinSpindleSwitchRevIn]?.bitValue == true -> SpindleSwitchStatus.REV
                pins[PinSpindleSwitchFwdIn]?.bitValue == true -> SpindleSwitchStatus.FWD
                else -> SpindleSwitchStatus.NEUTRAL
            }
        }.distinctUntilChanged()
    }

    override fun getCycleStartStatus(): Flow<Boolean> {
        return pinsSnapshotFlow
            .map { pins -> pins[PinCycleStart]?.bitValue == true }
            .distinctUntilChanged()
    }

    override fun getCycleStopStatus(): Flow<Boolean> {
        return pinsSnapshotFlow
            .map { pins -> pins[PinCycleStop]?.bitValue == true }
            .distinctUntilChanged()
    }

    override fun actualSpindleSpeed(): Flow<Float> {
        return pinsSnapshotFlow
            .map { pins -> pins[PinSpindleActualRpm]?.floatValue?.toFloat() ?: 0.0f }
            .distinctUntilChanged()
    }

    override fun jogIncrementValue(): Flow<Float> {
        return pinsSnapshotFlow
            .map { pins -> pins[PinJogIncrement]?.floatValue?.toFloat() ?: 0.0f }
            .distinctUntilChanged()
    }

    override fun getToolChangeRequest(): Flow<Boolean> {
        return pinsSnapshotFlow
            .map { pins -> pins[PinToolChangeRequest]?.bitValue == true }
            .distinctUntilChanged()
    }

    override fun getToolChangeToolNumber(): Flow<Int> {
        return pinsSnapshotFlow
            .map { pins -> pins[PinToolChangeToolNo]?.s32Value ?: 0 }
            .distinctUntilChanged()
    }

    override suspend fun setToolChangedResponse() {
        pinToolChangeResponse?.setPinValueSuspend(true)
        delay(100L)
        pinToolChangeResponse?.setPinValueSuspend(false)
    }

    override fun setAxisLimitXMin(value: Double) {
        pinAxisLimitXMin?.setPinValue(value)
    }

    override fun setAxisLimitXMax(value: Double) {
        pinAxisLimitXMax?.setPinValue(value)
    }

    override fun setAxisLimitZMin(value: Double) {
        pinAxisLimitZMin?.setPinValue(value)
    }

    override fun setAxisLimitZMax(value: Double) {
        pinAxisLimitZMax?.setPinValue(value)
    }

    private fun HalPin.setPinValue(value: Boolean) {
        runBlocking { setPinValueSuspend(value) }
    }

    private suspend fun HalPin.setPinValueSuspend(value: Boolean) {
        val request = SetPinValueRequest.newBuilder()
            .setPinName(fullPinName)
            .setValue(HalPinValue.newBuilder().setBitValue(value))
            .build()
        try {
            linuxCncGrpc.setPinValue(request)
        } catch (e: StatusException) {
            logger.error(e) { "Failed to set pin $fullPinName=$value: ${e.status}" }
        }
    }

    private fun HalPin.setPinValue(value: Double) {
        val request = SetPinValueRequest.newBuilder()
            .setPinName(fullPinName)
            .setValue(HalPinValue.newBuilder().setFloatValue(value))
            .build()
        try {
            runBlocking { linuxCncGrpc.setPinValue(request) }
        } catch (e: StatusException) {
            logger.error(e) { "Failed to set pin $fullPinName=$value: ${e.status}" }
        }
    }

    companion object {
        private val logger = KotlinLogging.logger("HalRepositoryRemote")

        private const val DEFAULT_REFRESH_RATE_MS = 50L
        private const val ComponentName = "weiler-e30"
        private const val PinJoystickXPlus = "joystick-x-plus"
        private const val PinJoystickXMinus = "joystick-x-minus"
        private const val PinJoystickZPlus = "joystick-z-plus"
        private const val PinJoystickZMinus = "joystick-z-minus"
        private const val PinJoystickRapid = "joystick-rapid"
        private const val PinIsPowerFeeding = "is-power-feeding"
        private const val PinCycleStart = "cycle-start"
        private const val PinCycleStop = "cycle-stop"
        private const val PinSpindleSwitchRevIn = "spindle.switch-rev-in"
        private const val PinSpindleSwitchFwdIn = "spindle.switch-fwd-in"
        private const val PinSpindleStarted = "spindle.started"
        private const val PinSpindleActualRpm = "spindle.actual-rpm"
        private const val PinJogIncrement = "jog-increment-value"
        private const val PinToolChangeToolNo = "tool-change.number"
        private const val PinToolChangeRequest = "tool-change.change"
        private const val PinToolChangeResponse = "tool-change.changed"
        private const val PinAxisLimitXMin = "axis-limits.x-min"
        private const val PinAxisLimitXMax = "axis-limits.x-max"
        private const val PinAxisLimitZMin = "axis-limits.z-min"
        private const val PinAxisLimitZMax = "axis-limits.z-max"
    }
}
