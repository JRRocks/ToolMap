package fr.toolmap.data.relief

import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.core.relief.ShadowSweep
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.nio.ByteBuffer
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** P41.4.4 and P41.5.2: the tiles of the sun and view layers, their addresses, missing elevations. */
class ReliefTilesTest {
    /** The "PNG" of these tests: the pixels as bytes, to compare them with the reference. */
    private val tiles =
        ReliefTiles(encode = {
            pixels,
            _,
            ->
            ByteBuffer.allocate(pixels.size * 4).also { b -> pixels.forEach { b.putInt(it) } }.array()
        })

    private fun pixelsOf(bytes: ByteArray): IntArray {
        val b = ByteBuffer.wrap(bytes)
        return IntArray(bytes.size / 4) { b.getInt() }
    }

    private val reads = HashMap<String, Int>()

    private val mountains =
        ReliefSampler { z, x, y ->
            reads.merge("$z/$x/$y", 1, Int::plus)
            val scale = (1 shl (13 - z)).toDouble()
            FloatArray(256 * 256) { i ->
                val gx = (x.toLong() * 256 + i % 256) * scale
                val gy = (y.toLong() * 256 + i / 256) * scale
                (1_500.0 + 800.0 * sin(gx / 90.0) * cos(gy / 70.0)).toFloat()
            }
        }

    private val x13 = 4_252
    private val y13 = 2_930

    @Test
    fun aShadowTileIsTheReferenceForThatSun() {
        val sun = SunParam.of(152.6, 16.7)
        val result = assertIs<ReliefTiles.Result.Png>(tiles.shadow(13, x13, y13, sun, mountains))
        val field = assertNotNull(ShadowSweep.tile(ReliefGrid(mountains), 13, x13, y13, 152.6, 16.7))
        assertContentEquals(ShadowSweep.shade(field, 0, 0, 0, 256), pixelsOf(result.bytes))
        // Zoom 15: cut from the same field, no new computation.
        val before = reads.size
        val fine = assertIs<ReliefTiles.Result.Png>(tiles.shadow(15, x13 * 4 + 1, y13 * 4 + 3, sun, mountains))
        assertContentEquals(ShadowSweep.shade(field, 2, 1, 3, 256), pixelsOf(fine.bytes))
        assertEquals(before, reads.size)
    }

    @Test
    fun theSunDownOrMissingElevationsDrawNothing() {
        assertEquals(ReliefTiles.Result.Empty, tiles.shadow(13, x13, y13, SunParam.of(200.0, -3.0), mountains))
        val none = ReliefSampler { _, _, _ -> null }
        val before = tiles.missing.value
        assertEquals(ReliefTiles.Result.Missing, tiles.shadow(13, x13, y13, SunParam.of(180.0, 20.0), none))
        assertEquals(before + 1, tiles.missing.value)
    }

    @Test
    fun addresses() {
        val sun = SunParam.of(152.64, 16.66)
        assertEquals("1526,167", sun.query())
        assertEquals(sun, SunParam.parse("1526,167"))
        assertNull(SunParam.parse("3600,10"))
        assertNull(SunParam.parse("12"))
        assertEquals(
            "https://tiles.toolmap.local/relief-shadow/{z}/{x}/{y}?sun=1526,167",
            ReliefTiles.shadowTemplate(sun),
        )
        val view = ViewParam(45.9786, 6.9567, 1.7, 1.7, 5_000.0, 2_525.0)
        val url = "https://tiles.toolmap.local/relief-view/13/4252/2930?${view.query()}".toHttpUrl()
        assertEquals(view, ViewParam.parse(url))
        assertNull(ViewParam.parse("https://tiles.toolmap.local/relief-view/13/1/1?from=1".toHttpUrl()))
        assertTrue(ReliefTiles.isRelief("https://tiles.toolmap.local/relief-view/13/1/1"))
    }

    @Test
    fun theShadowOfNowMovesEveryFiveMinutes() {
        // 2026-12-08 10:30 in Chamonix (UTC+1): the sun at 16.7° high, azimuth 152.6° (spec § 10).
        val t = 1_796_722_200_000L
        val sun = ReliefTiles.sunAt(t, 45.9786, 6.9567)
        assertEquals(sun, ReliefTiles.sunAt(t + 4 * 60_000L, 45.9786, 6.9567))
        assertTrue(sun != ReliefTiles.sunAt(t + 5 * 60_000L, 45.9786, 6.9567))
        assertEquals(152.6, sun.azimuthDeg, 0.5)
        assertEquals(16.7, sun.elevationDeg, 0.3)
    }

    @Test
    fun viewTilesInsideAndOutsideTheDisc() {
        // The observer at the centre of tile (13, x13, y13).
        val n = 256.0 * (1 shl 13)
        val lon = (x13 + 0.5) * 256 / n * 360.0 - 180.0
        val lat = Math.toDegrees(kotlin.math.atan(kotlin.math.sinh(Math.PI * (1 - 2 * (y13 + 0.5) * 256 / n))))
        val param = ViewParam(lat, lon, 1.7, 1.7, 2_000.0, null)
        val inside = assertIs<ReliefTiles.Result.Png>(tiles.view(13, x13, y13, param, mountains))
        assertTrue(pixelsOf(inside.bytes).any { it != 0 })
        assertEquals(ReliefTiles.Result.Empty, tiles.view(13, x13 + 5, y13, param, mountains))
    }
}
