package fr.toolmap.data.tiles

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.SystemClock
import android.util.LruCache
import fr.toolmap.core.compute.Compute
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import fr.toolmap.core.elevation.TerrariumTile
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.terrain.BulletinRaster
import fr.toolmap.core.terrain.BulletinTable
import fr.toolmap.core.terrain.Horn
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.terrain.TerrainRaster
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutionException
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

/** A decoded elevation tile: [size] × [size] metres, row after row. */
class DemGrid(
    val size: Int,
    val elevations: FloatArray,
)

/**
 * The elevation tile under a map tile with a one pixel border from its 8 neighbours ([padded], Horn.pad) and its row
 * [spans] (Horn.rowSpans): what the slope and aspect masks are computed on (P41.1).
 */
class TerrainGrid(
    val padded: FloatArray,
    val spans: FloatArray,
) {
    companion object {
        private val NEIGHBOURS = listOf(-1 to -1, 0 to -1, 1 to -1, -1 to 0, 1 to 0, -1 to 1, 0 to 1, 1 to 1)

        /**
         * The grid of [dem], the elevation tile of [window], its border read by [neighbour] (tile x, y at the same
         * zoom; `null` when not available): x goes round the world, nothing lies beyond the poles. A missing
         * neighbour, or one of another size, leaves the tile's own edge repeated (spec P41, § 3.2).
         */
        fun of(
            window: DemWindow,
            dem: DemGrid,
            neighbour: (Int, Int) -> DemGrid?,
        ): TerrainGrid {
            val tiles = 1 shl window.demZ
            val border =
                NEIGHBOURS.map { (dx, dy) ->
                    val y = window.demY + dy
                    if (y !in 0 until tiles) {
                        null
                    } else {
                        neighbour(Math.floorMod(window.demX + dx, tiles), y)?.takeIf { it.size == dem.size }?.elevations
                    }
                }
            return TerrainGrid(
                Horn.pad(dem.elevations, dem.size, border),
                Horn.rowSpans(window.demZ, window.demY, dem.size),
            )
        }
    }
}

/**
 * Draws a layer's tiles in an elevation band (P20): the pixels outside the band become transparent. Decoded elevation
 * tiles are kept in memory, so a new band only redraws the map tiles.
 */
interface ElevationMasker {
    /**
     * The elevation tile [key] decoded, from memory or from the bytes [load] gives (`null`: not available). Requests
     * for the same tile at the same time share one [load]; one that [isCancelled] while it waits for another's load
     * (MapLibre no longer shows its tile) stops with an `IOException`, as a cancelled OkHttp call does.
     */
    fun dem(
        key: String,
        isCancelled: () -> Boolean = { false },
        load: () -> ByteArray?,
    ): DemGrid?

    /**
     * [tile] (PNG or JPEG bytes) with its pixels outside [mask] made transparent, as a PNG; `null` if undecodable.
     * Slopes and aspects are read on [terrain]; without it, only the elevation band is drawn. A layer that follows
     * the bulletin (P41.1.8) gets the massifs of the tile and their bulletins from [bulletin]; a layer with a zone
     * (P41.2) gets the opacity of each pixel in it from [zone] (the size of the tile in pixels).
     */
    fun mask(
        tile: ByteArray,
        dem: DemGrid,
        window: DemWindow,
        mask: TerrainMask,
        terrain: TerrainGrid? = null,
        bulletin: BulletinZones? = null,
        zone: ((Int) -> ByteArray)? = null,
    ): ByteArray?

    /**
     * [tile] (PNG or JPEG bytes) with each pixel's opacity scaled by [alphas] (the size of the tile in pixels), as a
     * PNG; `null` if undecodable: a layer cut to its zone only (P41.2), with no elevation to read.
     */
    fun cut(
        tile: ByteArray,
        alphas: (Int) -> ByteArray,
    ): ByteArray?

    /**
     * The PNG of a [size] × [size] tile of ARGB [pixels] (straight colours) drawn by the app, shown and never stored:
     * written by the native engine when it is there (ADR-119); `null` when it cannot be written.
     */
    fun png(
        pixels: IntArray,
        size: Int,
    ): ByteArray? = Compute.fastPng(pixels, size, size)
}

/** [ElevationMasker] on Android bitmaps. [log] receives one timing line per masked tile (measures only). */
class BitmapElevationMasker(
    cachedTiles: Int = CACHED_DEM_TILES,
    private val log: ((String) -> Unit)? = null,
) : ElevationMasker {
    private val cache = LruCache<String, DemGrid>(cachedTiles)
    private val loading = ConcurrentHashMap<String, FutureTask<DemGrid?>>()

    override fun dem(
        key: String,
        isCancelled: () -> Boolean,
        load: () -> ByteArray?,
    ): DemGrid? {
        cache.get(key)?.let { return it }
        while (true) {
            val mine = FutureTask { load()?.let(::decodeDem)?.also { cache.put(key, it) } }
            val running = loading.putIfAbsent(key, mine)
            if (running == null) {
                try {
                    mine.run()
                    return result(mine)
                } finally {
                    loading.remove(key, mine)
                }
            }
            try {
                return await(running, isCancelled)
            } catch (e: ExecutionException) {
                // A request cancelled meanwhile stops here: it does not load the elevations again for itself.
                if (isCancelled()) throw IOException("Canceled", e)
                // The request that was loading it failed (cancelled by MapLibre): load it for this one. That request
                // got the failure itself (thrown again by result()), and its caller deals with it.
                Problems.expected("tiles.mask.shared_load", e, "key" to key)
                continue
            }
        }
    }

    /**
     * Another request's load of the same tile, waited for step by step: a request MapLibre cancels meanwhile stops
     * waiting at once (P36 review: it used to wait for the whole download of the elevations).
     */
    private fun await(
        running: FutureTask<DemGrid?>,
        isCancelled: () -> Boolean,
    ): DemGrid? {
        while (true) {
            try {
                return running.get(WAIT_STEP_MS, TimeUnit.MILLISECONDS)
            } catch (e: TimeoutException) {
                // Still loading: wait again, unless this request was cancelled.
                if (isCancelled()) throw IOException("Canceled", e)
            }
        }
    }

    override fun mask(
        tile: ByteArray,
        dem: DemGrid,
        window: DemWindow,
        mask: TerrainMask,
        terrain: TerrainGrid?,
        bulletin: BulletinZones?,
        zone: ((Int) -> ByteArray)?,
    ): ByteArray? =
        draw(tile) { size ->
            MaskedAlphas.of(dem, window, size, mask, terrain, bulletin, zone?.invoke(size))
        }

    override fun cut(
        tile: ByteArray,
        alphas: (Int) -> ByteArray,
    ): ByteArray? = draw(tile, alphas)

    /** [tile] decoded, each pixel's opacity scaled by [alphasOf] its size, written as a PNG; `null` if undecodable. */
    private fun draw(
        tile: ByteArray,
        alphasOf: (Int) -> ByteArray,
    ): ByteArray? {
        val start = SystemClock.elapsedRealtimeNanos()
        val options =
            BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
                inMutable = true
            }
        val bitmap = BitmapFactory.decodeByteArray(tile, 0, tile.size, options) ?: return null
        val decoded = SystemClock.elapsedRealtimeNanos()
        try {
            if (bitmap.width != bitmap.height) return null
            val size = bitmap.width
            val alphas = alphasOf(size)
            val computed = SystemClock.elapsedRealtimeNanos()
            // Each pixel's own opacity scaled by the mask's (colours unpremultiplied, as getPixels gives them).
            val pixels = IntArray(size * size)
            bitmap.getPixels(pixels, 0, size, 0, 0, size, size)
            MaskRaster.applyAlphas(pixels, alphas)
            val drawn = SystemClock.elapsedRealtimeNanos()
            // The cut-out tile is shown and never stored: written fast by the native engine when it is there (ADR-119).
            val png =
                Compute.fastPng(pixels, size, size) ?: run {
                    // A JPEG tile has no alpha channel: give it one before cutting it out.
                    bitmap.setHasAlpha(true)
                    bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
                    ByteArrayOutputStream(ENCODE_BUFFER).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, out)
                        out.toByteArray()
                    }
                }
            log?.invoke(
                "masked size=$size decode_ms=${ms(decoded - start)} mask_ms=${ms(computed - decoded)} " +
                    "draw_ms=${ms(drawn - computed)} encode_ms=${ms(SystemClock.elapsedRealtimeNanos() - drawn)} " +
                    "bytes=${png.size}",
            )
            return png
        } finally {
            bitmap.recycle()
        }
    }

    override fun png(
        pixels: IntArray,
        size: Int,
    ): ByteArray? =
        Compute.fastPng(pixels, size, size) ?: run {
            val bitmap = Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
            try {
                ByteArrayOutputStream(ENCODE_BUFFER).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, out)
                    out.toByteArray()
                }
            } finally {
                bitmap.recycle()
            }
        }

    private fun decodeDem(bytes: ByteArray): DemGrid? {
        val options = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        try {
            if (bitmap.width != bitmap.height) return null
            val size = bitmap.width
            val pixels = IntArray(size * size)
            bitmap.getPixels(pixels, 0, size, 0, 0, size, size)
            val elevations =
                FloatArray(pixels.size) { i ->
                    val p = pixels[i]
                    TerrariumTile
                        .decodeElevation((p shr RED) and BYTE, (p shr GREEN) and BYTE, p and BYTE)
                        .toFloat()
                }
            return DemGrid(size, elevations)
        } finally {
            bitmap.recycle()
        }
    }

    /** The task's result, its own failure (a cancelled call) thrown again as it was. */
    private fun result(task: FutureTask<DemGrid?>): DemGrid? =
        try {
            task.get()
        } catch (e: ExecutionException) {
            when (val cause = e.cause) {
                is IOException -> throw cause
                is RuntimeException -> throw cause
                else -> throw IllegalStateException(cause)
            }
        }

    private fun ms(nanos: Long): String = "%.1f".format(java.util.Locale.ROOT, nanos / NANOS_PER_MILLI)

    private companion object {
        /** About 256 KB each: a screen at zoom 13 or finer reads a few of them, coarser zooms one per tile. */
        const val CACHED_DEM_TILES = 64
        const val PNG_QUALITY = 100
        const val ENCODE_BUFFER = 64 * 1024
        const val RED = 16
        const val GREEN = 8
        const val BYTE = 0xFF
        const val NANOS_PER_MILLI = 1_000_000.0

        /** A waiting request looks at its cancellation this often (a few wake-ups a second, nothing when loaded). */
        const val WAIT_STEP_MS = 50L
    }
}

/** The massifs of a map tile of [size] pixels and what their bulletins say (P41.1.8): its zones and their table. */
fun interface BulletinZones {
    fun of(size: Int): Pair<ByteArray, BulletinTable>
}

/** The opacity of each pixel of a masked tile: its terrain conditions, times what the bulletin says (P41.1.8). */
internal object MaskedAlphas {
    fun of(
        dem: DemGrid,
        window: DemWindow,
        size: Int,
        mask: TerrainMask,
        terrain: TerrainGrid?,
        bulletin: BulletinZones?,
        zone: ByteArray? = null,
    ): ByteArray = times(terrainAndBulletin(dem, window, size, mask, terrain, bulletin), zone)

    /** [alphas] scaled by the opacity of each pixel in the zone (P41.2), in place; unchanged without a zone. */
    private fun times(
        alphas: ByteArray,
        zone: ByteArray?,
    ): ByteArray {
        if (zone == null) return alphas
        for (i in alphas.indices) {
            alphas[i] = (((alphas[i].toInt() and BYTE) * (zone[i].toInt() and BYTE) + HALF) / BYTE).toByte()
        }
        return alphas
    }

    private fun terrainAndBulletin(
        dem: DemGrid,
        window: DemWindow,
        size: Int,
        mask: TerrainMask,
        terrain: TerrainGrid?,
        bulletin: BulletinZones?,
    ): ByteArray {
        val zonesOf = bulletin.takeIf { mask.snow || mask.bop != null }
        val grid = terrain
        val follows = zonesOf != null && grid != null
        // With the snow line of the bulletin, the lower bound is its own, the layer's being only its fallback.
        val base = mask.copy(min = if (mask.snow && follows) null else mask.min, snow = false, bop = null)
        val alphas =
            when {
                !base.hasConditions -> {
                    null
                }

                terrain != null && (base.hasSlope || base.hasAspects) -> {
                    TerrainRaster.tileAlphas(terrain.padded, dem.size, terrain.spans, window, size, base)
                }

                else -> {
                    MaskRaster.tileAlphas(dem.elevations, dem.size, window, size, base)
                }
            }
        if (zonesOf == null || grid == null) return alphas ?: ByteArray(size * size) { OPAQUE }
        val (zones, table) = zonesOf.of(size)
        val factors = BulletinRaster.tileAlphas(grid.padded, dem.size, grid.spans, window, size, zones, table, mask)
        if (alphas == null) return factors
        for (i in alphas.indices) {
            alphas[i] = (((alphas[i].toInt() and BYTE) * (factors[i].toInt() and BYTE) + HALF) / BYTE).toByte()
        }
        return alphas
    }

    private const val OPAQUE: Byte = -1
    private const val BYTE = 0xFF
    private const val HALF = 127
}
