package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WeatherSnapshotCodecTest {
    private val snapshot =
        WeatherSnapshot(
            seaLevelHpa = 1013.68,
            varianceHpa2 = 0.004,
            filterMillis = 1_782_892_800_000L,
            rejections = 1,
            lastReferenceMillis = mapOf("REST" to 1_782_892_800_000L, "TERRAIN" to 1_782_892_500_000L),
            state = WeatherState.REST.code,
            restAltitudeMeters = 2301.4,
            restSinceMillis = 1_782_880_000_000L,
            lastMeasureMillis = 1_782_892_800_000L,
            lastMeasureHpa = 763.38,
            lastPointMillis = 1_782_892_800_000L,
            lastTerrainMillis = 1_782_892_500_000L,
            alertArmed = false,
            lastAlertMinute = 29_714_880L,
        )

    @Test
    fun `a snapshot reads back as it was written`() {
        assertEquals(snapshot, WeatherSnapshotCodec.decodeOrNull(WeatherSnapshotCodec.encode(snapshot)))
        assertEquals(
            WeatherSnapshot(),
            WeatherSnapshotCodec.decodeOrNull(WeatherSnapshotCodec.encode(WeatherSnapshot())),
        )
    }

    @Test
    fun `no file or a damaged one gives nothing`() {
        assertNull(WeatherSnapshotCodec.decodeOrNull(null))
        assertNull(WeatherSnapshotCodec.decodeOrNull(" "))
        assertNull(WeatherSnapshotCodec.decodeOrNull("{ \"seaLevelHpa\": 10"))
        assertNull(WeatherSnapshotCodec.decodeOrNull("[1, 2]"))
    }

    @Test
    fun `fields of a newer version are skipped and missing ones take their default`() {
        val read =
            WeatherSnapshotCodec.decodeOrNull(
                """{ "seaLevelHpa": 1010.5, "humidity": 80, "alertArmed": null }""",
            )
        assertEquals(WeatherSnapshot(seaLevelHpa = 1010.5), read)
    }
}
