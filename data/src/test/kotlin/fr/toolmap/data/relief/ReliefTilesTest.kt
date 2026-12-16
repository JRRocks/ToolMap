package fr.toolmap.data.relief

import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.core.relief.ShadowSweep
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.io.IOException
import java.nio.ByteBuffer
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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

    // Read by up to [ReliefTiles.SHADOWS_AT_ONCE] sweeps at once (aPlaybackComputesFewShadowsAtOnce).
    private val reads = java.util.concurrent.ConcurrentHashMap<String, Int>()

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
        // The sun layer's legend says « Altitudes manquantes ici » under that tile, at that zoom only.
        val lon = (x13 + 0.5) / (1 shl 13) * 360.0 - 180.0
        val lat = Math.toDegrees(kotlin.math.atan(kotlin.math.sinh(Math.PI * (1 - 2 * (y13 + 0.5) / (1 shl 13)))))
        assertTrue(tiles.missingAt(lat, lon, 13))
        assertTrue(!tiles.missingAt(lat, lon, 12))
        // Nothing of it is kept: once the elevations are there (online again, a request not cancelled), it is drawn.
        assertIs<ReliefTiles.Result.Png>(tiles.shadow(13, x13, y13, SunParam.of(180.0, 20.0), mountains))
        assertTrue(!tiles.missingAt(lat, lon, 13))
    }

    @Test
    fun aViewWithMissingElevationsIsNotKept() {
        val param = ViewParam(45.98, 6.95, 1.7, 1.7, 2_000.0, null)
        assertTrue(tiles.polar(param, ReliefSampler { _, _, _ -> null }).anyMissing)
        assertTrue(!tiles.polar(param, mountains).anyMissing)
    }

    @Test
    fun aCancelledComputationStopsWithoutCountingMissing() {
        val before = tiles.missing.value
        val cancelled = ReliefSampler { _, _, _ -> throw java.io.IOException("Canceled") }
        kotlin.test.assertFailsWith<java.io.IOException> {
            tiles.shadow(13, x13, y13, SunParam.of(180.0, 20.0), cancelled)
        }
        assertEquals(before, tiles.missing.value)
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
        // The sun layer's query: that sun, new every 5 minutes; none at night.
        assertEquals("sun=${sun.query()}", ReliefTiles.nowQuery(t, 45.9786, 6.9567))
        assertEquals(null, ReliefTiles.nowQuery(t + 9 * 3_600_000L, 45.9786, 6.9567))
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

    @Test
    fun aBowlIsSeenAllAroundNorthAsSouth() {
        // A bowl around the observer: every point of the disc is seen, north of the observer as south, east and west.
        val n = 256.0 * (1 shl 13)
        val lon = (x13 + 0.3) * 256 / n * 360.0 - 180.0
        val lat = Math.toDegrees(kotlin.math.atan(kotlin.math.sinh(Math.PI * (1 - 2 * (y13 + 0.6) * 256 / n))))
        val ox = (x13 + 0.3) * 256
        val oy = (y13 + 0.6) * 256
        val m13 = fr.toolmap.core.relief.ReliefMath.metresPerPixel(lat, 13)
        val bowl =
            ReliefSampler { z, x, y ->
                val scale = (1 shl (13 - z)).toDouble()
                FloatArray(256 * 256) { i ->
                    val gx = (x.toLong() * 256 + i % 256 + 0.5) * scale
                    val gy = (y.toLong() * 256 + i / 256 + 0.5) * scale
                    val d = kotlin.math.hypot(gx - ox, gy - oy) * m13
                    (1_500.0 + 0.0002 * d * d).toFloat()
                }
            }
        val param = ViewParam(lat, lon, 1.7, 1.7, 1_500.0, null)
        val m = fr.toolmap.core.relief.ReliefMath.metresPerPixel(lat, 14)
        val ox14 = fr.toolmap.core.relief.ReliefMath.pixelX(lon, 14)
        val oy14 = fr.toolmap.core.relief.ReliefMath.pixelY(lat, 14)
        // Zoom 14: the tile of the observer and those around it.
        for (dy in -1..1) {
            for (dx in -1..1) {
                val tx = 2 * x13 + dx
                val ty = 2 * y13 + 1 + dy
                val result = tiles.view(14, tx, ty, param, bowl)
                val pixels = (result as? ReliefTiles.Result.Png)?.let { pixelsOf(it.bytes) } ?: IntArray(256 * 256)
                var inDisc = 0
                var seen = 0
                for (i in pixels.indices) {
                    val e = (tx.toLong() * 256 + i % 256 + 0.5 - ox14) * m
                    val nn = -(ty.toLong() * 256 + i / 256 + 0.5 - oy14) * m
                    if (e * e + nn * nn < 1_450.0 * 1_450.0) {
                        inDisc++
                        if (pixels[i] != 0) seen++
                    }
                }
                assertTrue(seen >= inDisc * 0.99, "tile $dx,$dy: $seen of $inDisc seen")
            }
        }
    }

    /**
     * The playback (essai 19 of 2026-12-16, OutOfMemoryError in `ShadowSweep.tile`): each step of 5 minutes asks a
     * screen of tiles at a new position of the sun, from up to 64 calls of OkHttp at once, while the tiles of the
     * steps before are still computing. Only a few shadows are computed at once, whatever the length of the playback.
     */
    @Test
    fun aPlaybackComputesFewShadowsAtOnce() {
        val inside = AtomicInteger()
        val peak = AtomicInteger()
        val counted =
            ReliefSampler { z, x, y ->
                peak.accumulateAndGet(inside.incrementAndGet(), ::maxOf)
                try {
                    Thread.sleep(2)
                    mountains.tile(z, x, y)
                } finally {
                    inside.decrementAndGet()
                }
            }
        val pool = Executors.newFixedThreadPool(OKHTTP_CALLS)
        val runtime = Runtime.getRuntime()
        System.gc()
        val base = runtime.totalMemory() - runtime.freeMemory()
        val heapPeak = AtomicLong()
        val sampling = AtomicBoolean(true)
        val sampler =
            Thread {
                while (sampling.get()) {
                    heapPeak.accumulateAndGet(runtime.totalMemory() - runtime.freeMemory() - base, ::maxOf)
                    Thread.sleep(1)
                }
            }.apply { start() }
        val calls = ArrayList<java.util.concurrent.Future<*>>()
        for (step in 0 until STEPS) {
            // The sun low, as at the end of the day: the longest sweeps (1,25° of azimuth each 5 minutes).
            val sun = SunParam.of(230.0 + step * 1.25, 6.0)
            for (t in 0 until SCREEN_TILES) {
                calls += pool.submit { tiles.shadow(13, x13 + t % 4, y13 + t / 4, sun, counted) }
            }
            Thread.sleep(STEP_MS)
        }
        calls.forEach { it.get() }
        pool.shutdown()
        sampling.set(false)
        sampler.join()
        println("SHADOW-PLAYBACK peak sweeps at once ${peak.get()}, heap peak ${heapPeak.get() / 1_000_000} MB")
        assertTrue(peak.get() <= ReliefTiles.SHADOWS_AT_ONCE, "${peak.get()} shadows computed at once")
    }

    /** A tile of a time the map no longer shows is not computed: the playback has moved on (essai 19, 2026-12-16). */
    @Test
    fun aShadowOfATimeNoLongerShownIsGivenUp() {
        val old = SunParam.of(230.0, 6.0)
        val now = SunParam.of(231.3, 5.8)
        tiles.show(now)
        val before = reads.size
        // A failed call, not « nothing to draw »: MapLibre does not keep it for the address.
        assertFailsWith<IOException> { tiles.shadow(13, x13, y13, old, mountains) }
        assertEquals(before, reads.size, "Nothing read for a time no longer shown")
        assertIs<ReliefTiles.Result.Png>(tiles.shadow(13, x13, y13, now, mountains))
        // No shadow shown (another tab, the tool closed): every tile asked is drawn.
        tiles.show(null)
        assertIs<ReliefTiles.Result.Png>(tiles.shadow(13, x13, y13, old, mountains))
    }

    private companion object {
        const val OKHTTP_CALLS = 64
        const val STEPS = 10
        const val SCREEN_TILES = 16
        const val STEP_MS = 50L
    }
}
