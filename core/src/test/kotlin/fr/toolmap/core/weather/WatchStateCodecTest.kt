package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WatchStateCodecTest {
    @Test
    fun `a state reads back as it was written`() {
        val state = WatchState(lastOpenedMillis = 1_782_892_800_000L, nextAlarmElapsedMillis = 86_400_000L)
        assertEquals(state, WatchStateCodec.decodeOrNull(WatchStateCodec.encode(state)))
        assertEquals(WatchState(), WatchStateCodec.decodeOrNull(WatchStateCodec.encode(WatchState())))
    }

    @Test
    fun `no file or a damaged one gives nothing`() {
        assertNull(WatchStateCodec.decodeOrNull(null))
        assertNull(WatchStateCodec.decodeOrNull(""))
        assertNull(WatchStateCodec.decodeOrNull("{ \"lastOpenedMillis\": 1"))
    }

    @Test
    fun `fields of a newer version are skipped and missing ones take their default`() {
        assertEquals(
            WatchState(lastOpenedMillis = 5L),
            WatchStateCodec.decodeOrNull("""{ "lastOpenedMillis": 5, "battery": 40 }"""),
        )
    }
}
