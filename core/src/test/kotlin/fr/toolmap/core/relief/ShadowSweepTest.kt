package fr.toolmap.core.relief

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** P41.4.3: the shadow sweep against ray marching, the orange of the slopes, missing elevations. */
class ShadowSweepTest {
    private val lat = 45.92
    private val lon = 6.87
    private val z = 13

    private val tx = (ReliefMath.pixelX(lon, z) / ReliefSampler.TILE_SIZE).toInt()
    private val ty = (ReliefMath.pixelY(lat, z) / ReliefSampler.TILE_SIZE).toInt()

    private val peaks =
        listOf(
            doubleArrayOf(1_200.0, -2_500.0, 1_400.0, 900.0),
            doubleArrayOf(-1_800.0, -900.0, 1_100.0, 700.0),
            doubleArrayOf(600.0, 1_500.0, 800.0, 500.0),
            doubleArrayOf(-3_000.0, 2_500.0, 1_600.0, 1_500.0),
            doubleArrayOf(4_000.0, -6_000.0, 2_000.0, 2_500.0),
        )

    private val mountains: (Double, Double) -> Double = { e, n ->
        var h = 1_000.0
        for (p in peaks) {
            val dx = (e - p[0]) / p[3]
            val dy = (n - p[1]) / p[3]
            h += p[2] * exp(-(dx * dx + dy * dy))
        }
        h
    }

    /** Ray marching from each pixel towards the sun at zoom 13, one cell per step: the reference of the prototype. */
    private fun rayMarch(
        relief: ReliefGrid,
        azDeg: Double,
        elDeg: Double,
    ): BooleanArray {
        val size = ReliefSampler.TILE_SIZE
        val cell = ReliefMath.metresPerPixel(lat, z)
        val ux = sin(Math.toRadians(azDeg))
        val uy = -cos(Math.toRadians(azDeg))
        val tanE = tan(Math.toRadians(elDeg))
        val out = BooleanArray(size * size)
        for (i in 0 until size) {
            for (j in 0 until size) {
                val gx = tx.toDouble() * size + j + 0.5
                val gy = ty.toDouble() * size + i + 0.5
                val z0 = relief.sample(z, gx, gy)
                var s = 1
                while (s * cell < 30_000.0) {
                    val d = s * cell
                    val ray = z0 + d * tanE
                    if (ray > 4_000.0) break
                    val zt = relief.sample(z, gx + s * ux, gy + s * uy) - ReliefMath.curvatureDrop(d)
                    if (zt > ray) {
                        out[i * size + j] = true
                        break
                    }
                    s++
                }
            }
        }
        return out
    }

    @Test
    fun sweepAgreesWithRayMarching() {
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = mountains))
        for ((az, el) in listOf(139.7 to 10.9, 188.8 to 20.9, 216.4 to 12.9, 100.0 to 6.0, 260.0 to 30.0)) {
            val field = assertNotNull(ShadowSweep.tile(relief, z, tx, ty, az, el))
            val reference = rayMarch(relief, az, el)
            var same = 0
            var shadowed = 0
            for (k in reference.indices) {
                val inShadow = field.depth[k] > 0f
                if (inShadow == reference[k]) same++
                if (reference[k]) shadowed++
            }
            val share = same.toDouble() / reference.size
            assertTrue(share >= 0.995, "sun $az/$el: $share identical, $shadowed in shadow")
        }
    }

    @Test
    fun planeFacingTheSunGetsTheExpectedOrange() {
        // A plane rising 0.3 m per metre towards the north: its slope faces the south.
        val relief = ReliefGrid(SyntheticRelief(lat, lon) { _, n -> 2_000.0 + 0.3 * n })
        val az = 180.0
        val el = 30.0
        val field = assertNotNull(ShadowSweep.tile(relief, z, tx, ty, az, el))
        // Normal (0, 0.3, 1) / |…| ; sun (0, −cos e, sin e).
        val expected = (0.3 * -cos(Math.toRadians(el)) * -1.0 + sin(Math.toRadians(el))) / sqrt(1.09)
        val k = 128 * 256 + 128
        assertEquals(expected, field.cosIncidence[k].toDouble(), 1e-3)
        assertTrue(field.depth[k] <= 0f)
        val alpha = ShadowSweep.colour(field.depth[k].toDouble(), field.cosIncidence[k].toDouble()) ushr 24
        val opacity = (0.34 * (expected - 0.30) / 0.60).coerceIn(0.0, 0.34)
        assertTrue(abs(Math.round(opacity * 255).toInt() - alpha) <= 1)
        // Seen at a grazing angle (sun from the north, low): no orange.
        val back = assertNotNull(ShadowSweep.tile(relief, z, tx, ty, 0.0, 5.0))
        assertTrue(back.cosIncidence[k] < 0.30f)
    }

    @Test
    fun shadowColours() {
        // Deep shadow: the blue-grey at 46 %.
        assertEquals((117 shl 24) or 0x23395B, ShadowSweep.colour(10.0, 0.9))
        // Half depth: 23 %.
        assertEquals(59, ShadowSweep.colour(3.0, -1.0) ushr 24)
        // Lit and grazing: nothing.
        assertEquals(0, ShadowSweep.colour(-5.0, 0.1))
        // Lit, facing the sun: the orange at 34 %.
        assertEquals((87 shl 24) or 0xF5B041, ShadowSweep.colour(-5.0, 1.0))
        assertEquals(0, ShadowSweep.colour(Double.NaN, 1.0))
    }

    @Test
    fun missingTileGivesNullAndMissingContextGivesUnknown() {
        val none = ReliefGrid(SyntheticRelief(lat, lon, missing = { _, _, _ -> true }, elevation = mountains))
        assertNull(ShadowSweep.tile(none, z, tx, ty, 180.0, 20.0))
        // The tile is there, the relief towards the sun (south) is not.
        val holed =
            ReliefGrid(
                SyntheticRelief(lat, lon, missing = {
                    zz,
                    _,
                    y,
                    ->
                    zz == 13 && y > ty
                }, elevation = mountains),
            )
        val field = assertNotNull(ShadowSweep.tile(holed, z, tx, ty, 180.0, 20.0))
        assertTrue(field.anyUnknown)
    }

    @Test
    fun shadeCutsAFinerTile() {
        val relief = ReliefGrid(SyntheticRelief(lat, lon, elevation = mountains))
        val field = assertNotNull(ShadowSweep.tile(relief, z, tx, ty, 160.0, 15.0))
        val whole = ShadowSweep.shade(field, 0, 0, 0, 256)
        // The top-left quarter at zoom 14: its pixel (2 i + 1, 2 j + 1) is near the whole tile's pixel (i, j).
        val quarter = ShadowSweep.shade(field, 1, 0, 0, 256)
        assertEquals(256 * 256, quarter.size)
        var close = 0
        for (i in 0 until 128) {
            for (j in 0 until 128) {
                if ((whole[i * 256 + j] ushr 24) - (quarter[(2 * i) * 256 + 2 * j] ushr 24) in -8..8) close++
            }
        }
        assertTrue(close > 0.97 * 128 * 128)
    }
}
