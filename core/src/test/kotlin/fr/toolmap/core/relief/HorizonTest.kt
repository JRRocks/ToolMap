package fr.toolmap.core.relief

import fr.toolmap.core.sun.Sun
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** P41.4.2: horizon, curvature, missing elevations, direct sun, cache. */
class HorizonTest {
    private val lat = 45.92
    private val lon = 6.87

    /** A smooth ridge across the direction [azDeg], its crest [h] metres high at [distanceM]. */
    private fun ridge(
        azDeg: Double,
        distanceM: Double,
        h: Double,
        sigma: Double = 400.0,
    ): (Double, Double) -> Double {
        val sa = sin(Math.toRadians(azDeg))
        val ca = cos(Math.toRadians(azDeg))
        return { e, n ->
            val along = e * sa + n * ca
            val x = (along - distanceM) / sigma
            1_000.0 + h * exp(-x * x)
        }
    }

    /** The true horizon angle of the ridge, by a fine search along the ray. */
    private fun expected(
        distanceM: Double,
        h: Double,
        sigma: Double = 400.0,
        eye: Double = 1.7,
    ): Double {
        var best = Double.NEGATIVE_INFINITY
        var d = 10.0
        while (d < 20_000.0) {
            val x = (d - distanceM) / sigma
            val z = 1_000.0 + h * exp(-x * x)
            best = maxOf(best, (z - ReliefMath.curvatureDrop(d) - (1_000.0 + eye)) / d)
            d += 0.25
        }
        return Math.toDegrees(atan(best))
    }

    @Test
    fun ridgeGivesTheExpectedAngleInEveryDirection() {
        for (az in listOf(0.0, 45.0, 90.0, 150.0, 180.0, 270.0)) {
            val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = ridge(az, 2_000.0, 400.0)))
            val horizon = Horizon.of(relief, lat, lon, maxDistanceM = 20_000.0)
            val got = horizon.angleAt(az)
            assertEquals(expected(2_000.0, 400.0), got, 0.01, "azimuth $az")
            assertTrue(horizon.complete.all { it })
            assertEquals(2_000.0, horizon.distancesM[(az / 0.5).toInt()], 100.0)
        }
    }

    @Test
    fun curvatureDropAtTenKilometres() {
        assertEquals(6.8, ReliefMath.curvatureDrop(10_000.0), 0.05)
        assertEquals(61.0, ReliefMath.curvatureDrop(30_000.0), 0.5)
        assertEquals(245.0, ReliefMath.curvatureDrop(60_000.0), 1.0)
    }

    @Test
    fun incompleteRaysAreSaidRayByRay() {
        val base = SyntheticRelief(lat, lon, elevation = ridge(90.0, 3_000.0, 300.0))
        // Every tile east of 1.5 km missing, at every zoom.
        val sampler =
            SyntheticRelief(
                lat,
                lon,
                missing = { z, x, _ -> x > base.tileOf(z, 1_500.0, 0.0).first },
                elevation = ridge(90.0, 3_000.0, 300.0),
            )
        val horizon = Horizon.of(ReliefGrid(sampler), lat, lon, maxDistanceM = 20_000.0)
        assertFalse(horizon.completeAt(90.0))
        assertTrue(horizon.completeAt(270.0))
        assertFalse(horizon.allComplete)
        assertTrue(horizon.reachM < 20_000.0)
        // A missing elevation never raises the horizon.
        val full = Horizon.of(ReliefGrid(base), lat, lon, maxDistanceM = 20_000.0)
        for (r in 0 until horizon.rays) assertTrue(horizon.anglesDeg[r] <= full.anglesDeg[r] + 1e-9)
    }

    @Test
    fun knownAltitudeLiftsTheEyeButNeverBuriesIt() {
        val sampler = SyntheticRelief(lat, lon, elevation = ridge(0.0, 2_000.0, 400.0))
        val relief = Horizon.of(ReliefGrid(sampler), lat, lon)
        val below = Horizon.of(ReliefGrid(sampler), lat, lon, knownAltitudeM = 900.0)
        val above = Horizon.of(ReliefGrid(sampler), lat, lon, knownAltitudeM = 1_100.0)
        assertEquals(relief.eyeAltitudeM, below.eyeAltitudeM, 1e-9)
        assertEquals(1_101.7, above.eyeAltitudeM, 1e-6)
        assertTrue(above.angleAt(0.0) < relief.angleAt(0.0))
    }

    private fun midnight(
        y: Int,
        m: Int,
        d: Int,
    ) = ZonedDateTime.of(
        LocalDate.of(y, m, d),
        LocalTime.MIDNIGHT,
        ZoneId.of("Europe/Paris"),
    ).toInstant().toEpochMilli()

    @Test
    fun directSunWithinFiveSeconds() {
        // A flat 10° horizon everywhere: the sun is direct when its upper limb is above 10°.
        val rays = 720
        val horizon =
            Horizon(
                0.5,
                DoubleArray(rays) { 10.0 },
                DoubleArray(rays),
                DoubleArray(rays),
                BooleanArray(rays) { true },
                DoubleArray(rays) { 60_000.0 },
                1_000.0,
                1_001.7,
                60_000.0,
            )
        val day = midnight(2026, 12, 8)
        val intervals = TerrainSun.directSun(horizon, lat, lon, day, day + 86_400_000L)
        assertEquals(1, intervals.size)

        // Brute force, second by second.
        fun lit(t: Long) = Sun.position(t, lat, lon).elevationDeg + TerrainSun.UPPER_LIMB_DEG > 10.0
        var t = day
        while (!lit(t)) t += 1_000
        val start = t
        while (lit(t)) t += 1_000
        assertTrue(abs(intervals[0].startMs - start) <= 5_000, "start ${intervals[0].startMs - start}")
        assertTrue(abs(intervals[0].endMs - t) <= 5_000, "end ${intervals[0].endMs - t}")
    }

    @Test
    fun nothingReadNeverGivesSunAtNight() {
        // Essai du 2026-12-13, offline outside the saved zone: no elevation at all, every ray at −90°, and the sheet
        // said « 00:00 → 00:00 », « 24 h 00 de soleil ». The horizon is never below the sea-level horizon.
        val rays = 720

        fun horizon(eye: Double) =
            Horizon(
                0.5,
                DoubleArray(rays) { -90.0 },
                DoubleArray(rays),
                DoubleArray(rays),
                BooleanArray(rays),
                DoubleArray(rays),
                Double.NaN,
                eye,
                60_000.0,
            )
        val day = midnight(2026, 12, 8)
        val unknown = TerrainSun.directSun(horizon(Double.NaN), lat, lon, day, day + 86_400_000L)
        assertEquals(1, unknown.size)
        assertTrue(unknown[0].durationMs < 10 * 3_600_000L, "${unknown[0]}")
        assertFalse(TerrainSun.isLit(horizon(Double.NaN), lat, lon, day))
        // From 2 000 m the sea-level horizon is 1.4° down: the sun is seen a little longer, never at midnight.
        val high = horizon(2_000.0)
        assertEquals(-1.435, high.floorDeg, 0.01)
        val seen = TerrainSun.directSun(high, lat, lon, day, day + 86_400_000L)
        assertTrue(seen[0].durationMs > unknown[0].durationMs)
        assertFalse(TerrainSun.isLit(high, lat, lon, day))
    }

    @Test
    fun lastSunNeverEarlierWithMissingElevationsAndSaysIncomplete() {
        // A high ridge to the south-west hides the afternoon sun.
        val shape = ridge(225.0, 3_000.0, 900.0, sigma = 1_500.0)
        val base = SyntheticRelief(lat, lon, elevation = shape)
        val day = midnight(2026, 12, 8)
        val full = TerrainSun.lastDirectSun(Horizon.of(ReliefGrid(base), lat, lon), lat, lon, day, day + 86_400_000L)
        assertNotNull(full.atMs)
        assertTrue(full.horizonComplete)
        // Every tile west of the observer missing.
        val holed =
            SyntheticRelief(lat, lon, missing = { z, x, _ -> x < base.tileOf(z, -500.0, 0.0).first }, elevation = shape)
        val partial =
            TerrainSun.lastDirectSun(
                Horizon.of(ReliefGrid(holed), lat, lon),
                lat,
                lon,
                day,
                day + 86_400_000L,
            )
        assertNotNull(partial.atMs)
        assertTrue(partial.atMs!! >= full.atMs!!)
        assertFalse(partial.horizonComplete)
    }

    @Test
    fun noTileReadTwice() {
        val sampler = SyntheticRelief(lat, lon, elevation = ridge(0.0, 2_000.0, 400.0))
        val grid = ReliefGrid(sampler)
        Horizon.of(grid, lat, lon)
        Horizon.of(grid, lat, lon, eyeM = 10.0)
        assertTrue(sampler.reads.values.all { it == 1 })
        assertEquals(sampler.reads.size, grid.tilesRead)
    }
}
