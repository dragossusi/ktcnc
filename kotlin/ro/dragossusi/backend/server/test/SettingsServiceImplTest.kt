package ro.dragossusi.ktcnc.server.service

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ro.dragossusi.data.settings.api.SettingsRepository
import ro.dragossusi.data.settings.api.model.BooleanKey
import ro.dragossusi.data.settings.api.model.DoubleKey
import ro.dragossusi.data.settings.api.model.IntegerKey
import ro.dragossusi.ktcnc.rpc.SettingsSnapshot

class SettingsServiceImplTest {

    private class FakeSettingsRepository : SettingsRepository {
        val ints = mutableMapOf<IntegerKey, Int>()
        val doubles = mutableMapOf<DoubleKey, Double>()
        val booleans = mutableMapOf<BooleanKey, Boolean>()

        override fun put(intKey: IntegerKey, value: Int) {
            ints[intKey] = value
        }

        override fun put(doubleKey: DoubleKey, value: Double) {
            doubles[doubleKey] = value
        }

        override fun put(booleanKey: BooleanKey, value: Boolean) {
            booleans[booleanKey] = value
        }

        override fun get(intKey: IntegerKey, defaultValue: Int): Int =
            ints[intKey] ?: defaultValue

        override fun get(doubleKey: DoubleKey, defaultValue: Double): Double =
            doubles[doubleKey] ?: defaultValue

        override fun get(booleanKey: BooleanKey, defaultValue: Boolean): Boolean =
            booleans[booleanKey] ?: defaultValue

        override fun flow(intKey: IntegerKey, defaultValue: Int): Flow<Int> = emptyFlow()
        override fun flow(doubleKey: DoubleKey, defaultValue: Double): Flow<Double> = emptyFlow()
        override fun flow(booleanKey: BooleanKey, defaultValue: Boolean): Flow<Boolean> = emptyFlow()
    }

    @Test
    fun `put operations persist to repository and emit updated snapshots`() = runTest {
        val repo = FakeSettingsRepository()
        val service = SettingsServiceImpl(repo)

        service.putInt(IntegerKey.RpmValue.name, 1200)
        service.putDouble(DoubleKey.FeedPerRev.name, 0.15)
        service.putBoolean(BooleanKey.IsRpmMode.name, true)
        service.putInt("UnknownKey", 999) // safely ignored

        val snapshot = service.getSnapshot()
        assertEquals(1200, snapshot.ints[IntegerKey.RpmValue.name])
        assertEquals(0.15, snapshot.doubles[DoubleKey.FeedPerRev.name]!!, 1e-6)
        assertTrue(snapshot.booleans[BooleanKey.IsRpmMode.name] == true)
        assertEquals(1200, repo.get(IntegerKey.RpmValue))

        val observed = service.observeSettings().first()
        assertEquals(snapshot, observed)

        // Verify JSON serialization round-trip
        val encoded = Json.encodeToString(snapshot)
        val decoded = Json.decodeFromString<SettingsSnapshot>(encoded)
        assertEquals(snapshot, decoded)
    }
}
