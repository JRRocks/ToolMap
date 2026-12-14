package fr.toolmap.core.relief

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.cos
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HorizonCodecTest {
    private val lat = 45.9237
    private val lon = 6.8694

    /** A valley along SW-NE with crests 2.8 km away. */
    private val ground = { e: Double, n: Double ->
        val across = (e - n) / Math.sqrt(2.0)
        1_040.0 + 1_600.0 * (1 - cos((across / 2_800.0).coerceIn(-1.0, 1.0) * Math.PI)) / 2
    }
    private val base = SyntheticRelief(lat, lon, elevation = ground)

    /** The same, its tiles east of 4 km missing: some rays are incomplete. */
    private val valley =
        SyntheticRelief(lat, lon, missing = { z, x, _ -> x > base.tileOf(z, 4_000.0, 0.0).first }, elevation = ground)

    @Test
    fun keptInLessThanThreeKilobytesAndGivesTheSameSunTimes() {
        val horizon = Horizon.of(ReliefGrid(valley), lat, lon)
        assertEquals(720, horizon.rays)
        assertTrue(!horizon.allComplete, "some rays incomplete, to keep their state")
        val bytes = HorizonCodec.encode(horizon)
        assertTrue(bytes.size < 3 * 1024, "${bytes.size} bytes")
        val back = assertNotNull(HorizonCodec.decode(bytes))
        for (r in 0 until horizon.rays) {
            assertTrue(abs(back.anglesDeg[r] - horizon.anglesDeg[r]) <= 0.005 + 1e-9, "ray $r")
            assertEquals(horizon.complete[r], back.complete[r])
            assertTrue(abs(back.readToM[r] - horizon.readToM[r]) < 10.0 + 1e-6)
        }
        assertEquals(horizon.allComplete, back.allComplete)
        assertEquals(horizon.eyeAltitudeM, back.eyeAltitudeM, 1e-3)
        // The last direct sun of the day, from the kept horizon, within the 5 s of the computation.
        val zone = ZoneId.of("Europe/Paris")
        val day = LocalDate.of(2026, 12, 8)
        val from = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val to = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val a = TerrainSun.lastDirectSun(horizon, lat, lon, from, to)
        val b = TerrainSun.lastDirectSun(back, lat, lon, from, to)
        assertEquals(a.horizonComplete, b.horizonComplete)
        assertTrue(abs(assertNotNull(a.atMs) - assertNotNull(b.atMs)) <= 10_000L)
    }

    @Test
    fun foreignBytesAreRefused() {
        assertNull(HorizonCodec.decode(ByteArray(0)))
        assertNull(HorizonCodec.decode(ByteArray(64)))
        val bytes = HorizonCodec.encode(Horizon.of(ReliefGrid(valley), lat, lon))
        assertNull(HorizonCodec.decode(bytes.copyOf(40)))
        bytes[2] = 9
        assertNull(HorizonCodec.decode(bytes))
    }
}
