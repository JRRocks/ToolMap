package fr.toolmap.core.relief

import java.util.Random
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** P41.5.1: viewshed and line of sight on synthetic reliefs. */
class ViewshedTest {
    private val lat = 45.92
    private val lon = 6.87

    private val peaks =
        listOf(
            doubleArrayOf(0.0, 0.0, 1_200.0, 900.0),
            doubleArrayOf(1_800.0, -1_200.0, 700.0, 600.0),
            doubleArrayOf(-2_300.0, 1_400.0, 900.0, 800.0),
            doubleArrayOf(2_600.0, 2_900.0, 500.0, 700.0),
            doubleArrayOf(-1_000.0, -3_200.0, 800.0, 1_100.0),
        )

    private val massif: (Double, Double) -> Double = { e, n ->
        var h = 1_000.0
        for (p in peaks) {
            val dx = (e - p[0]) / p[3]
            val dy = (n - p[1]) / p[3]
            h += p[2] * exp(-(dx * dx + dy * dy))
        }
        h
    }

    /** The geographic position of an offset in metres, in the computations' own local projection (zoom 13). */
    private fun at(
        e: Double,
        n: Double,
    ): Pair<Double, Double> {
        val z = 13
        val m = ReliefMath.metresPerPixel(lat, z)
        val gx = ReliefMath.pixelX(lon, z) + e / m
        val gy = ReliefMath.pixelY(lat, z) - n / m
        val size = 256.0 * (1L shl z)
        val lonP = gx / size * 360.0 - 180.0
        val latP = Math.toDegrees(kotlin.math.atan(kotlin.math.sinh(Math.PI * (1 - 2 * gy / size))))
        return latP to lonP
    }

    @Test
    fun visibleHorizonOnAPlane() {
        // Sea-level plane, eye 100 m up, the ground as target: visible up to √(2Rh / (1 − k)).
        val relief = ReliefGrid(SyntheticRelief(lat, lon) { _, _ -> 0.0 })
        val polar = Viewshed.compute(relief, lat, lon, observerHeightM = 100.0, targetHeightM = 0.0, radiusM = 60_000.0)
        val expected = sqrt(2 * ReliefMath.EARTH_RADIUS_M * 100.0 / (1 - Refraction.LIGHT.k))
        for (az in listOf(0.0, 77.0, 200.0)) {
            var d = 30_000.0
            while (polar.clearance(d * sin(Math.toRadians(az)), d * cos(Math.toRadians(az)), 0.0) >= 0.0) d += 20.0
            assertEquals(expected, d, expected * 0.01, "azimuth $az")
        }
    }

    @Test
    fun aWallHidesWhatItMustInEveryDirection() {
        for (az in listOf(0.0, 45.0, 120.0, 180.0, 250.0, 315.0)) {
            val sa = sin(Math.toRadians(az))
            val ca = cos(Math.toRadians(az))
            val relief =
                ReliefGrid(
                    SyntheticRelief(lat, lon) { e, n ->
                        val along = e * sa + n * ca
                        val across = -e * ca + n * sa
                        if (along in 800.0..900.0 && abs(across) < 400.0) 1_100.0 else 1_000.0
                    },
                )
            val polar = Viewshed.compute(relief, lat, lon, radiusM = 5_000.0)
            // Behind the wall, hidden; beside it and in front, visible.
            assertTrue(polar.clearance(2_000.0 * sa, 2_000.0 * ca, 1_000.0) < 0.0, "behind, $az")
            assertTrue(polar.clearance(500.0 * sa, 500.0 * ca, 1_000.0) >= 0.0, "in front, $az")
            assertTrue(polar.clearance(-2_000.0 * sa, -2_000.0 * ca, 1_000.0) >= 0.0, "opposite, $az")
        }
    }

    @Test
    fun lineOfSightIsSymmetricAtEqualHeights() {
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = massif))
        val random = Random(41)
        var compared = 0
        repeat(150) {
            val (aLat, aLon) = at(random.nextDouble() * 8_000 - 4_000, random.nextDouble() * 8_000 - 4_000)
            val (bLat, bLon) = at(random.nextDouble() * 8_000 - 4_000, random.nextDouble() * 8_000 - 4_000)
            val ab = LineOfSight.between(relief, aLat, aLon, null, 1.7, bLat, bLon, null, 1.7)
            val ba = LineOfSight.between(relief, bLat, bLon, null, 1.7, aLat, aLon, null, 1.7)
            if (abs(ab.clearanceM) > 3.0 && abs(ba.clearanceM) > 3.0) {
                assertEquals(ab.visible, ba.visible)
                compared++
            }
        }
        assertTrue(compared > 100)
    }

    @Test
    fun viewshedAndLineOfSightAgreeAwayFromTheLimit() {
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = massif))
        val random = Random(7)
        for ((oe, on) in listOf(0.0 to 0.0, 2_500.0 to -2_500.0, 900.0 to 400.0)) {
            val (oLat, oLon) = at(oe, on)
            val polar = Viewshed.compute(relief, oLat, oLon, radiusM = 5_000.0)
            var same = 0
            var total = 0
            repeat(400) {
                val d = 200.0 + random.nextDouble() * 4_700.0
                val az = random.nextDouble() * 2 * Math.PI
                val e = d * sin(az)
                val n = d * cos(az)
                val (pLat, pLon) = at(oe + e, on + n)
                val ground = relief.elevation(pLat, pLon)
                val c = polar.clearance(e, n, ground)
                val los = LineOfSight.between(relief, oLat, oLon, null, 1.7, pLat, pLon, null, 1.7)
                if (abs(c) < 6.0 || abs(los.clearanceM) < 6.0) return@repeat
                total++
                if ((c >= 0.0) == los.visible) same++
            }
            assertTrue(same >= total * 0.97, "from $oe/$on: $same of $total")
        }
    }

    @Test
    fun aSectorReadsOnlyItsRaysAndGivesTheSameInside() {
        // The tiles south of the eye's tile are missing: only rays going south read them.
        val southOf = { z: Int, y: Int -> y > floor(ReliefMath.pixelY(lat, z) / 256.0).toInt() }
        val holed = ReliefGrid(SyntheticRelief(lat, lon, missing = { z, _, y -> southOf(z, y) }, elevation = massif))
        assertTrue(Viewshed.compute(holed, lat, lon, radiusM = 5_000.0).anyMissing)
        // Across the north, 60° wide: the south is not read.
        assertTrue(!Viewshed.compute(holed, lat, lon, radiusM = 5_000.0, sector = Sector(330.0, 30.0)).anyMissing)
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = massif))
        val all = Viewshed.compute(relief, lat, lon, radiusM = 5_000.0)
        val part = Viewshed.compute(relief, lat, lon, radiusM = 5_000.0, sector = Sector(330.0, 30.0))
        val random = Random(3)
        var inside = 0
        repeat(500) {
            val az = random.nextDouble() * 360.0
            val d = 150.0 + random.nextDouble() * 4_800.0
            val e = d * sin(Math.toRadians(az))
            val n = d * cos(Math.toRadians(az))
            val ground = massif(e, n)
            if (Sector(330.0, 30.0).contains(az)) {
                assertEquals(all.clearance(e, n, ground), part.clearance(e, n, ground), "inside, $az")
                inside++
            } else if (!Sector(325.0, 35.0).contains(az)) {
                assertTrue(part.clearance(e, n, ground) < 0.0, "outside, $az: hidden")
            }
        }
        assertTrue(inside > 50)
        // No sector: all around, as before.
        assertTrue(Sector(10.0, 10.0).contains(10.0) && !Sector(10.0, 20.0).contains(25.0))
        assertTrue(Sector(350.0, 10.0).contains(0.0) && Sector(350.0, 10.0).contains(355.0))
    }

    @Test
    fun bandsAgreeWithZoom13Everywhere() {
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = massif))
        val (oLat, oLon) = at(1_800.0, -1_200.0)
        val banded = Viewshed.compute(relief, oLat, oLon, radiusM = 5_000.0)
        val fine =
            Viewshed.compute(
                relief,
                oLat,
                oLon,
                radiusM = 5_000.0,
                bands = DistanceBands(doubleArrayOf(60_000.0), intArrayOf(13)),
            )
        var same = 0
        var total = 0
        val step = 50.0
        var e = -5_000.0
        while (e <= 5_000.0) {
            var n = -5_000.0
            while (n <= 5_000.0) {
                val (pLat, pLon) = at(1_800.0 + e, -1_200.0 + n)
                val ground = relief.elevation(pLat, pLon)
                val a = banded.clearance(e, n, ground)
                val b = fine.clearance(e, n, ground)
                if (!a.isNaN() && !b.isNaN()) {
                    total++
                    if ((a >= 0) == (b >= 0)) same++
                }
                n += step
            }
            e += step
        }
        assertTrue(same >= total * 0.98, "$same of $total")
    }

    @Test
    fun knownAltitudeRules() {
        assertEquals(AltitudeSource.RELIEF, Eye.of(2_466.0, 2_400.0).source)
        assertEquals(2_466.0, Eye.of(2_466.0, 2_400.0).baseM)
        assertEquals(2_525.0, Eye.of(2_466.0, 2_525.0).baseM)
        assertEquals(AltitudeSource.POSITION, Eye.of(2_466.0, 2_500.0, AltitudeSource.POSITION).source)
        assertEquals(2_490.0, Eye.positionAltitude(2_500.0, 10.0))
        assertNull(Eye.positionAltitude(2_500.0, null))
        // From the rounded summit, the true altitude shows more.
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = massif))
        val low = Viewshed.compute(relief, lat, lon)
        val high = Viewshed.compute(relief, lat, lon, knownAltitudeM = 2_260.0)
        val buried = Viewshed.compute(relief, lat, lon, knownAltitudeM = 1_500.0)
        assertEquals(low.eyeAltitudeM, buried.eyeAltitudeM)
        assertTrue(high.eyeAltitudeM > low.eyeAltitudeM)
        var lowSeen = 0
        var highSeen = 0
        for (k in 0 until 2_000) {
            val d = 300.0 + (k % 40) * 110.0
            val az = k * 0.0314
            val (pLat, pLon) = at(d * sin(az), d * cos(az))
            val g = relief.elevation(pLat, pLon)
            if (low.clearance(d * sin(az), d * cos(az), g) >= 0) lowSeen++
            if (high.clearance(d * sin(az), d * cos(az), g) >= 0) highSeen++
        }
        assertTrue(highSeen >= lowSeen)
    }

    @Test
    fun raysOfTheSquareBorder() {
        val half = 37
        for (r in 0 until 8 * half) {
            val (e, n) = Viewshed.perimeter(r, half)
            assertEquals(r, Viewshed.rayOf(e * 3.5, n * 3.5, half))
        }
        assertEquals(-1, Viewshed.rayOf(0.0, 0.0, half))
    }

    @Test
    fun lineOfSightGivesTheObstacle() {
        // A ridge 300 m high halfway: hidden, the obstacle near the middle.
        val relief =
            ReliefGrid(
                SyntheticRelief(lat, lon) { _, n ->
                    val x = (n - 1_500.0) / 150.0
                    1_000.0 + 300.0 * exp(-x * x)
                },
            )
        val (bLat, bLon) = at(0.0, 3_000.0)
        val result = LineOfSight.between(relief, lat, lon, null, 1.7, bLat, bLon, null, 1.7)
        assertTrue(!result.visible)
        assertEquals(1_500.0, result.obstacleDistanceM, 20.0)
        assertTrue(result.obstacleGapM > 290.0)
        assertNotNull(result.eyeA)
    }
}
