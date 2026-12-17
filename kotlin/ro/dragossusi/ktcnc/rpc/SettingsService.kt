package ro.dragossusi.ktcnc.rpc

import kotlinx.coroutines.flow.Flow
import kotlinx.rpc.annotations.Rpc
import kotlinx.serialization.Serializable

@Serializable
data class SettingsSnapshot(
    val ints: Map<String, Int> = emptyMap(),
    val doubles: Map<String, Double> = emptyMap(),
    val booleans: Map<String, Boolean> = emptyMap(),
)

@Rpc
interface SettingsService {
    suspend fun getSnapshot(): SettingsSnapshot
    fun observeSettings(): Flow<SettingsSnapshot>
    suspend fun putInt(key: String, value: Int)
    suspend fun putDouble(key: String, value: Double)
    suspend fun putBoolean(key: String, value: Boolean)
}
