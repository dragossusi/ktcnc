package ro.dragossusi.data.settings.remote

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import mu.KotlinLogging
import ro.dragossusi.data.settings.api.SettingsRepository
import ro.dragossusi.data.settings.api.model.BooleanKey
import ro.dragossusi.data.settings.api.model.DoubleKey
import ro.dragossusi.data.settings.api.model.IntegerKey
import ro.dragossusi.dispatcher.IoDispatcher
import ro.dragossusi.ktcnc.rpc.SettingsSnapshot

/** Remote kRPC implementation for [SettingsRepository] backed by `/settings`. */
class SettingsRepositoryRemote(
    private val client: SettingsRpcClient,
    ioDispatcher: IoDispatcher,
) : SettingsRepository {

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher.dispatcher)
    private val snapshot = MutableStateFlow(SettingsSnapshot())

    init {
        scope.launch {
            while (isActive) {
                try {
                    client.stream { it.observeSettings() }.collect { remoteSnapshot ->
                        snapshot.value = remoteSnapshot
                    }
                } catch (e: Exception) {
                    LOG.warn(e) { "Settings stream disconnected, retrying in 2s" }
                    delay(2_000L)
                }
            }
        }
    }

    override fun put(intKey: IntegerKey, value: Int) {
        snapshot.update { it.copy(ints = it.ints + (intKey.name to value)) }
        scope.launch {
            runCatching { client.call { it.putInt(intKey.name, value) } }
                .onFailure { LOG.warn(it) { "Failed to persist int setting ${intKey.name}" } }
        }
    }

    override fun put(doubleKey: DoubleKey, value: Double) {
        snapshot.update { it.copy(doubles = it.doubles + (doubleKey.name to value)) }
        scope.launch {
            runCatching { client.call { it.putDouble(doubleKey.name, value) } }
                .onFailure { LOG.warn(it) { "Failed to persist double setting ${doubleKey.name}" } }
        }
    }

    override fun put(booleanKey: BooleanKey, value: Boolean) {
        snapshot.update { it.copy(booleans = it.booleans + (booleanKey.name to value)) }
        scope.launch {
            runCatching { client.call { it.putBoolean(booleanKey.name, value) } }
                .onFailure { LOG.warn(it) { "Failed to persist boolean setting ${booleanKey.name}" } }
        }
    }

    override fun get(intKey: IntegerKey, defaultValue: Int): Int {
        return snapshot.value.ints[intKey.name] ?: defaultValue
    }

    override fun get(doubleKey: DoubleKey, defaultValue: Double): Double {
        return snapshot.value.doubles[doubleKey.name] ?: defaultValue
    }

    override fun get(booleanKey: BooleanKey, defaultValue: Boolean): Boolean {
        return snapshot.value.booleans[booleanKey.name] ?: defaultValue
    }

    override fun flow(intKey: IntegerKey, defaultValue: Int): Flow<Int> {
        return snapshot.map { it.ints[intKey.name] ?: defaultValue }.distinctUntilChanged()
    }

    override fun flow(doubleKey: DoubleKey, defaultValue: Double): Flow<Double> {
        return snapshot.map { it.doubles[doubleKey.name] ?: defaultValue }.distinctUntilChanged()
    }

    override fun flow(booleanKey: BooleanKey, defaultValue: Boolean): Flow<Boolean> {
        return snapshot.map { it.booleans[booleanKey.name] ?: defaultValue }.distinctUntilChanged()
    }

    companion object {
        private val LOG = KotlinLogging.logger("SettingsRepositoryRemote")
    }
}
