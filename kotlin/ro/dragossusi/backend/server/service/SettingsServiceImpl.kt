package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ro.dragossusi.data.settings.api.SettingsRepository
import ro.dragossusi.data.settings.api.model.BooleanKey
import ro.dragossusi.data.settings.api.model.DoubleKey
import ro.dragossusi.data.settings.api.model.IntegerKey
import ro.dragossusi.ktcnc.rpc.SettingsService
import ro.dragossusi.ktcnc.rpc.SettingsSnapshot

/** Implementation for [SettingsService] backed by the host [SettingsRepository]. */
class SettingsServiceImpl(
    private val settingsRepository: SettingsRepository,
) : SettingsService {

    private val snapshot = MutableStateFlow(readSnapshot())

    override suspend fun getSnapshot(): SettingsSnapshot = snapshot.value

    override fun observeSettings(): Flow<SettingsSnapshot> = snapshot.asStateFlow()

    override suspend fun putInt(key: String, value: Int) {
        val enumKey = IntegerKey.entries.find { it.name == key } ?: return
        settingsRepository.put(enumKey, value)
        snapshot.value = readSnapshot()
    }

    override suspend fun putDouble(key: String, value: Double) {
        val enumKey = DoubleKey.entries.find { it.name == key } ?: return
        settingsRepository.put(enumKey, value)
        snapshot.value = readSnapshot()
    }

    override suspend fun putBoolean(key: String, value: Boolean) {
        val enumKey = BooleanKey.entries.find { it.name == key } ?: return
        settingsRepository.put(enumKey, value)
        snapshot.value = readSnapshot()
    }

    private fun readSnapshot(): SettingsSnapshot =
        SettingsSnapshot(
            ints = IntegerKey.entries.associate { it.name to settingsRepository.get(it) },
            doubles = DoubleKey.entries.associate { it.name to settingsRepository.get(it) },
            booleans = BooleanKey.entries.associate { it.name to settingsRepository.get(it) },
        )
}
