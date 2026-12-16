package ro.dragossusi.data.lathehal.remote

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
import ro.dragossusi.proto.linuxcnc.GetPinValueRequest
import ro.dragossusi.proto.linuxcnc.LinuxCncGrpcKt
import ro.dragossusi.proto.linuxcnc.ReadyComponentRequest
import ro.dragossusi.proto.linuxcnc.SetPinValueRequest
import ro.dragossusi.proto.linuxcnc.hal.HalComponent
import ro.dragossusi.proto.linuxcnc.hal.HalPin
import ro.dragossusi.proto.linuxcnc.hal.HalPinDir
import ro.dragossusi.proto.linuxcnc.hal.HalPinType
import ro.dragossusi.proto.linuxcnc.hal.HalPinValue

/** Implementation for [HalRepository]. */
class HalRepositoryRemote(
    private val linuxCncGrpc: LinuxCncGrpcKt.LinuxCncCoroutineStub
) : HalRepository {
    private var halComponent: HalComponent? = null
    private var pinJoystickXPlus: HalPin? = null
    private var pinJoystickXMinus: HalPin? = null
    private var pinJoystickZPlus: HalPin? = null
    private var pinJoystickZMinus: HalPin? = null
    private var pinJoystickRapid: HalPin? = null
    private var pinIsPowerFeeding: HalPin? = null
    private var pinCycleStart: HalPin? = null
    private var pinCycleStop: HalPin? = null
    private var pinSpindleSwitchRevIn: HalPin? = null
    private var pinSpindleSwitchFwdIn: HalPin? = null
    private var pinSpindleStarted: HalPin? = null
    private var pinJogIncrementValue: HalPin? = null
    private var pinSpindleActualRpm: HalPin? = null
    private var pinAxisLimitXMin: HalPin? = null
    private var pinAxisLimitXMax: HalPin? = null
    private var pinAxisLimitZMin: HalPin? = null
    private var pinAxisLimitZMax: HalPin? = null
    private var pinToolChangeToolNo: HalPin? = null
    private var pinToolChangeRequest: HalPin? = null
    private var pinToolChangeResponse: HalPin? = null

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
        pinJoystickXPlus = component.addPin(PinJoystickXPlus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinJoystickXMinus = component.addPin(PinJoystickXMinus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinJoystickZPlus = component.addPin(PinJoystickZPlus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinJoystickZMinus = component.addPin(PinJoystickZMinus, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinJoystickRapid = component.addPin(PinJoystickRapid, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinIsPowerFeeding = component.addPin(PinIsPowerFeeding, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_OUT)
        pinSpindleSwitchRevIn = component.addPin(PinSpindleSwitchRevIn, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinSpindleSwitchFwdIn = component.addPin(PinSpindleSwitchFwdIn, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinSpindleStarted = component.addPin(PinSpindleStarted, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_OUT)
        pinCycleStart = component.addPin(PinCycleStart, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinCycleStop = component.addPin(PinCycleStop, HalPinType.HAL_PIN_TYPE_BIT, HalPinDir.HAL_PIN_DIR_IN)
        pinJogIncrementValue = component.addPin(PinJogIncrement, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_IN)
        pinSpindleActualRpm = component.addPin(PinSpindleActualRpm, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_IN)

        pinAxisLimitXMin = component.addPin(PinAxisLimitXMin, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)
        pinAxisLimitXMax = component.addPin(PinAxisLimitXMax, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)
        pinAxisLimitZMin = component.addPin(PinAxisLimitZMin, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)
        pinAxisLimitZMax = component.addPin(PinAxisLimitZMax, HalPinType.HAL_PIN_TYPE_FLOAT, HalPinDir.HAL_PIN_DIR_OUT)

        pinToolChangeToolNo = component.addPin(PinToolChangeToolNo, HalPinType.HAL_PIN_TYPE_S32, HalPinDir.HAL_PIN_DIR_IN)
        pinToolChangeRequest =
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
        fun neutralFlow() = flowOf(JoystickStatus(JoystickStatus.Position.Neutral)).distinctUntilChanged()

        val pinJoyXPlus = pinJoystickXPlus ?: return neutralFlow()
        val pinJoyXMinus = pinJoystickXMinus ?: return neutralFlow()
        val pinJoyZPlus = pinJoystickZPlus ?: return neutralFlow()
        val pinJoyZMinus = pinJoystickZMinus ?: return neutralFlow()
        val pinJoyRapid = pinJoystickRapid ?: return neutralFlow()

        return combine(
            pinJoyXPlus.valueFlow(RefreshRate),
            pinJoyXMinus.valueFlow(RefreshRate),
            pinJoyZPlus.valueFlow(RefreshRate),
            pinJoyZMinus.valueFlow(RefreshRate),
            pinJoyRapid.valueFlow(RefreshRate),
        ) { xPlus, xMinus, zPlus, zMinus, isRapid ->
            val isRapidValue = isRapid.bitValue
            when {
                xPlus.bitValue -> JoystickStatus(JoystickStatus.Position.XPlus, isRapidValue)
                xMinus.bitValue -> JoystickStatus(JoystickStatus.Position.XMinus, isRapidValue)
                zPlus.bitValue -> JoystickStatus(JoystickStatus.Position.ZPlus, isRapidValue)
                zMinus.bitValue -> JoystickStatus(JoystickStatus.Position.ZMinus, isRapidValue)
                else -> JoystickStatus(JoystickStatus.Position.Neutral, false)
            }
        }.distinctUntilChanged()
    }

    private fun HalPin.valueFlow(refreshRate: Long): Flow<HalPinValue> = flow {
        val request = GetPinValueRequest.newBuilder().setPinName(fullPinName).build()
        while (true) {
            emit(linuxCncGrpc.getPinValue(request).value)
            delay(refreshRate)
        }
    }

    private fun HalPin.boolValueFlow(refreshRate: Long): Flow<Boolean> {
        check(type == HalPinType.HAL_PIN_TYPE_BIT)
        return valueFlow(refreshRate).map { it.bitValue }
    }

    private fun HalPin.floatValueFlow(refreshRate: Long): Flow<Float> {
        check(type == HalPinType.HAL_PIN_TYPE_FLOAT)
        return valueFlow(refreshRate).map { it.floatValue.toFloat() }
    }

    private fun HalPin.intValueFlow(refreshRate: Long): Flow<Int> {
        check(type == HalPinType.HAL_PIN_TYPE_S32)
        return valueFlow(refreshRate).map { it.s32Value }
    }

    override fun getJoystickPosition(): Flow<JoystickPosition> {
        fun neutralFlow() = flowOf(JoystickPosition.Neutral).distinctUntilChanged()
        val pinJoyXPlus = pinJoystickXPlus ?: return neutralFlow()
        val pinJoyXMinus = pinJoystickXMinus ?: return neutralFlow()
        val pinJoyZPlus = pinJoystickZPlus ?: return neutralFlow()
        val pinJoyZMinus = pinJoystickZMinus ?: return neutralFlow()

        return combine(
            pinJoyXPlus.valueFlow(RefreshRate),
            pinJoyXMinus.valueFlow(RefreshRate),
            pinJoyZPlus.valueFlow(RefreshRate),
            pinJoyZMinus.valueFlow(RefreshRate),
        ) { xPlus, xMinus, zPlus, zMinus ->
            when {
                xPlus.bitValue -> JoystickPosition.XPlus
                xMinus.bitValue -> JoystickPosition.XMinus
                zPlus.bitValue -> JoystickPosition.ZPlus
                zMinus.bitValue -> JoystickPosition.ZMinus
                else -> JoystickPosition.Neutral
            }
        }.distinctUntilChanged()
    }

    override fun getJoystickRapidState(): Flow<Boolean> {
        return pinJoystickRapid?.run {
            valueFlow(RefreshRate).map { it.bitValue }.distinctUntilChanged()
        } ?: flowOf(false)
    }

    override fun setPowerFeedingStatus(isActive: Boolean) {
        pinIsPowerFeeding?.setPinValue(isActive)
    }

    override fun setSpindleStarted(isStarted: Boolean) {
        pinSpindleStarted?.setPinValue(isStarted)
    }

    override fun getSpindleSwitchStatus(): Flow<SpindleSwitchStatus> {
        val revIn = pinSpindleSwitchRevIn?.valueFlow(RefreshRate) ?: return flowOf(SpindleSwitchStatus.NEUTRAL)
        val fwdIn = pinSpindleSwitchFwdIn?.valueFlow(RefreshRate) ?: return flowOf(SpindleSwitchStatus.NEUTRAL)
        return combine(revIn, fwdIn) { isRev, isFwd ->
            when {
                isRev.bitValue -> SpindleSwitchStatus.REV
                isFwd.bitValue -> SpindleSwitchStatus.FWD
                else -> SpindleSwitchStatus.NEUTRAL
            }
        }.distinctUntilChanged()
    }

    override fun getCycleStartStatus(): Flow<Boolean> {
        return pinCycleStart?.boolValueFlow(RefreshRate)?.distinctUntilChanged() ?: flowOf(false)
    }

    override fun getCycleStopStatus(): Flow<Boolean> {
        return pinCycleStop?.boolValueFlow(RefreshRate)?.distinctUntilChanged() ?: flowOf(false)
    }

    override fun actualSpindleSpeed(): Flow<Float> {
        return pinSpindleActualRpm?.floatValueFlow(RpmRefreshRate)?.distinctUntilChanged() ?: flowOf(0.0f)
    }

    override fun jogIncrementValue(): Flow<Float> {
        return pinJogIncrementValue?.floatValueFlow(RefreshRate)?.distinctUntilChanged() ?: flowOf(0.0f)
    }

    override fun getToolChangeRequest(): Flow<Boolean> {
        return pinToolChangeRequest?.boolValueFlow(RefreshRate)?.distinctUntilChanged() ?: flowOf(false)
    }

    override fun getToolChangeToolNumber(): Flow<Int> {
        return pinToolChangeToolNo?.intValueFlow(RefreshRate)?.distinctUntilChanged() ?: flowOf(0)
    }

    override suspend fun setToolChangedResponse() {
        pinToolChangeResponse?.setPinValue(true)
        delay(100L)
        pinToolChangeResponse?.setPinValue(false)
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
        val request = SetPinValueRequest.newBuilder()
            .setPinName(fullPinName)
            .setValue(HalPinValue.newBuilder().setBitValue(value))
            .build()
        runBlocking { linuxCncGrpc.setPinValue(request) }
    }

    private fun HalPin.setPinValue(value: Double) {
        val request = SetPinValueRequest.newBuilder()
            .setPinName(fullPinName)
            .setValue(HalPinValue.newBuilder().setFloatValue(value))
            .build()
        runBlocking { linuxCncGrpc.setPinValue(request) }
    }

    companion object {
        private val logger = KotlinLogging.logger("HalRepository")

        private const val RefreshRate = 5L
        private const val RpmRefreshRate = 300L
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
