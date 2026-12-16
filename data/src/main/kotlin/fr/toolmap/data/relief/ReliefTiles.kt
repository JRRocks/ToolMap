package fr.toolmap.data.relief

import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.relief.DistanceBands
import fr.toolmap.core.relief.MissingElevationException
import fr.toolmap.core.relief.PolarViewshed
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefMath
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.core.relief.ShadowField
import fr.toolmap.core.relief.ShadowSweep
import fr.toolmap.core.relief.Viewshed
import fr.toolmap.core.sun.Sun
import fr.toolmap.core.tiles.TileMath
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.io.IOException
import java.util.Locale
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit

/**
 * The position of the sun in the address of a shadow tile (spec § 6.2): azimuth and apparent elevation in tenths of a
 * degree, so two maps showing the same instant share their tiles.
 */
data class SunParam(
    val azimuthTenths: Int,
    val elevationTenths: Int,
) {
    val azimuthDeg: Double get() = azimuthTenths / 10.0
    val elevationDeg: Double get() = elevationTenths / 10.0
    val isUp: Boolean get() = elevationTenths > 0

    fun query(): String = "$azimuthTenths,$elevationTenths"

    companion object {
        fun of(
            azimuthDeg: Double,
            elevationDeg: Double,
        ): SunParam = SunParam(Math.round(azimuthDeg * 10).toInt().mod(3600), Math.round(elevationDeg * 10).toInt())

        fun parse(text: String?): SunParam? {
            val parts = text?.split(',') ?: return null
            if (parts.size != 2) return null
            val az = parts[0].toIntOrNull() ?: return null
            val el = parts[1].toIntOrNull() ?: return null
            if (az !in 0 until 3600 || el !in -900..900) return null
            return SunParam(az, el)
        }
    }
}

/** What the viewshed of a tile is computed from (spec § 7.1): the address `?from=lat,lon&eye=…&target=…&radius=…`. */
data class ViewParam(
    val lat: Double,
    val lon: Double,
    val eyeM: Double,
    val targetM: Double,
    val radiusM: Double,
    val knownAltitudeM: Double?,
) {
    fun query(): String =
        buildString {
            append("from=").append(fmt(lat)).append(',').append(fmt(lon))
            append("&eye=").append(fmt(eyeM))
            append("&target=").append(fmt(targetM))
            append("&radius=").append(fmt(radiusM))
            knownAltitudeM?.let { append("&known=").append(fmt(it)) }
        }

    companion object {
        private fun fmt(v: Double) = String.format(Locale.ROOT, "%.6f", v).trimEnd('0').trimEnd('.')

        fun parse(url: HttpUrl): ViewParam? {
            val from = url.queryParameter("from")?.split(',') ?: return null
            if (from.size != 2) return null
            val lat = from[0].toDoubleOrNull() ?: return null
            val lon = from[1].toDoubleOrNull() ?: return null
            val eye = url.queryParameter("eye")?.toDoubleOrNull() ?: return null
            val target = url.queryParameter("target")?.toDoubleOrNull() ?: return null
            val radius = url.queryParameter("radius")?.toDoubleOrNull() ?: return null
            val known = url.queryParameter("known")?.let { it.toDoubleOrNull() ?: return null }
            if (lat !in -85.0..85.0 || lon !in -180.0..180.0 || radius !in 100.0..60_000.0) return null
            if (eye !in 0.0..500.0 || target !in 0.0..500.0) return null
            return ViewParam(lat, lon, eye, target, radius, known)
        }
    }
}

/**
 * The tiles of the sun and view layers (P41.4.4, P41.5.2; spec § 6.2 and § 7.1): computed here, never stored. The
 * shadow is computed per elevation tile (zoom ≤ 13) and kept in memory for the position of the sun; the map tiles of
 * zooms 14 to 17 are cut from it. A tile whose elevations are missing nearby is not drawn (spec § 9).
 */
class ReliefTiles(
    /** Writes [size] × [size] straight ARGB pixels as a PNG; `null` when it cannot. */
    private val encode: (pixels: IntArray, size: Int) -> ByteArray?,
    cachedFields: Int = CACHED_FIELDS,
) {
    sealed interface Result {
        class Png(
            val bytes: ByteArray,
        ) : Result

        /** Nothing to draw here (sun down, outside the radius, nothing visible). */
        data object Empty : Result

        /** Elevations are missing near this tile: not drawn, and the panel says so. */
        data object Missing : Result
    }

    private val missingFlow = MutableStateFlow(0)

    /** Counts the tiles not drawn for want of elevations: the panel says « Altitudes manquantes ici » when it moves. */
    val missing: StateFlow<Int> = missingFlow.asStateFlow()

    /** The shadow tiles last answered « missing » (`z/x/y`), forgotten once drawn: [missingAt]. */
    private val missingTiles = Lru<String, Boolean>(MISSING_TILES)

    /**
     * Whether the shadow tile under ([lat], [lon]) at [zoom] was left undrawn for want of elevations, the last time it
     * was asked: the entry « Altitudes manquantes ici » of the sun layer's legend (spec § 13, `SunFacts.missing`).
     */
    fun missingAt(
        lat: Double,
        lon: Double,
        zoom: Int,
    ): Boolean {
        val tile = TileMath.tileAt(lon, lat, zoom)
        return missingTiles.get("$zoom/${tile.x}/${tile.y}") == true
    }

    private val fields = Lru<String, ShadowField>(cachedFields)
    private val views = Lru<String, PolarViewshed>(CACHED_VIEWS)

    /**
     * The shadows computed at once (essai 19 of 2026-12-16): each holds its sweep grid, several MB with a low sun, and
     * the elevation tiles it read; up to 64 calls of OkHttp ask tiles at once, and the playback asks a screen of them
     * at a new position of the sun every 5 seconds.
     */
    private val computing = Semaphore(SHADOWS_AT_ONCE)

    @Volatile
    private var shownSun: SunParam? = null

    /**
     * The position of the sun the map shows now, `null` when no shadow is shown. A tile of another position still
     * waiting to be computed is given up: the map no longer asks for it (playback, a slider let go elsewhere).
     */
    fun show(sun: SunParam?) {
        shownSun = sun
    }

    /**
     * Fails the call of a tile the map no longer shows, rather than answer « nothing to draw »: MapLibre would keep
     * that answer for the address, and show no shadow when the sun comes back to this position.
     */
    private fun giveUpIfStale(
        sun: SunParam,
        followsMap: Boolean,
    ) {
        if (followsMap && shownSun.let { it != null && it != sun }) throw IOException("Superseded")
    }

    fun shadow(
        z: Int,
        x: Int,
        y: Int,
        sun: SunParam,
        sampler: ReliefSampler,
        isCancelled: () -> Boolean = { false },
        // `false` for a picture of the layer ([PICTURE_HEADER]): never given up for the time the map shows.
        followsMap: Boolean = true,
    ): Result {
        // Throws IOException when the call is cancelled or the map shows another position of the sun.
        if (!sun.isUp || z < MIN_ZOOM) return Result.Empty
        val window = DemWindow.of(z, x, y)
        val key = "${window.demZ}/${window.demX}/${window.demY}@${sun.query()}"
        val field =
            fields.get(key) ?: run {
                giveUpIfStale(sun, followsMap)
                // Few at once, the others wait their turn, and give up when the map has moved on.
                while (!computing.tryAcquire(WAIT_STEP_MS, TimeUnit.MILLISECONDS)) {
                    if (isCancelled()) throw IOException("Canceled")
                    giveUpIfStale(sun, followsMap)
                }
                try {
                    // Computed meanwhile by another call for the same elevation tile.
                    fields.get(key) ?: run {
                        if (isCancelled()) throw IOException("Canceled")
                        giveUpIfStale(sun, followsMap)
                        ShadowSweep
                            .tile(
                                ReliefGrid(sampler),
                                window.demZ,
                                window.demX,
                                window.demY,
                                sun.azimuthDeg,
                                sun.elevationDeg,
                            )
                            // A field with unknown elevations is not kept: computed again once they are there (§ 9).
                            ?.also { if (!it.anyUnknown) fields.put(key, it) }
                    }
                } finally {
                    computing.release()
                }
            }
        if (field == null || field.anyUnknown) {
            Problems.expected(
                "relief.dem.missing",
                MissingElevationException("elevations missing near a shadow tile"),
                "z" to window.demZ,
            )
            missingFlow.update { it + 1 }
            missingTiles.put("$z/$x/$y", true)
            return Result.Missing
        }
        missingTiles.remove("$z/$x/$y")
        val pixels = ShadowSweep.shade(field, window.depth, window.col, window.row, TILE)
        return encode(pixels, TILE)?.let { Result.Png(it) } ?: Result.Empty
    }

    /** The polar viewshed of [param], computed once and kept for the tiles that follow. */
    fun polar(
        param: ViewParam,
        sampler: ReliefSampler,
    ): PolarViewshed {
        val key = param.query()
        return views.get(key) ?: Viewshed
            .compute(
                ReliefGrid(sampler),
                param.lat,
                param.lon,
                knownAltitudeM = param.knownAltitudeM,
                targetHeightM = param.targetM,
                observerHeightM = param.eyeM,
                radiusM = param.radiusM,
            ).also { if (!it.anyMissing) views.put(key, it) }
    }

    fun view(
        z: Int,
        x: Int,
        y: Int,
        param: ViewParam,
        sampler: ReliefSampler,
    ): Result {
        if (z < MIN_ZOOM) return Result.Empty
        val polar = polar(param, sampler)
        val m = ReliefMath.metresPerPixel(param.lat, z)
        val ox = ReliefMath.pixelX(param.lon, z)
        val oy = ReliefMath.pixelY(param.lat, z)
        val east0 = (x.toLong() * TILE + 0.5 - ox) * m
        val north0 = -(y.toLong() * TILE + 0.5 - oy) * m
        val span = TILE * m
        // Outside the disc: nothing to draw.
        val nearestE = clamp(0.0, east0, east0 + span)
        val nearestN = clamp(0.0, north0 - span, north0)
        if (nearestE * nearestE + nearestN * nearestN > param.radiusM * param.radiusM) return Result.Empty
        val window = DemWindow.of(z, x, y)
        val dem = sampler.tile(window.demZ, window.demX, window.demY)
        if (dem == null || polar.anyMissing) {
            Problems.expected(
                "relief.dem.missing",
                MissingElevationException("elevations missing near a view tile"),
                "z" to z,
            )
            missingFlow.update { it + 1 }
            return Result.Missing
        }
        val grounds = MaskRaster.elevations(dem, ReliefSampler.TILE_SIZE, window, TILE)
        val clearances = DoubleArray(TILE * TILE)
        Viewshed.clearances(grounds, TILE, east0, north0, m, polar, clearances)
        val pixels = Viewshed.colours(clearances)
        if (pixels.all { it == 0 }) return Result.Empty
        return encode(pixels, TILE)?.let { Result.Png(it) } ?: Result.Empty
    }

    /**
     * The share of the disc visible from the observer of [param] (« 63 % visible », aperçu 11), counted on a grid of
     * [steps] × [steps] points of the relief at zoom 13; `null` when elevations are missing.
     */
    fun visibleShare(
        param: ViewParam,
        sampler: ReliefSampler,
        steps: Int = SHARE_STEPS,
    ): Double? {
        val polar = polar(param, sampler)
        if (polar.anyMissing) return null
        val relief = ReliefGrid(sampler)
        val z = DistanceBands.FINEST_ZOOM
        val m = ReliefMath.metresPerPixel(param.lat, z)
        val ox = ReliefMath.pixelX(param.lon, z)
        val oy = ReliefMath.pixelY(param.lat, z)
        val step = 2 * param.radiusM / steps
        val east0 = -param.radiusM + step / 2
        val north0 = param.radiusM - step / 2
        val grounds = FloatArray(steps * steps)
        for (row in 0 until steps) {
            for (col in 0 until steps) {
                val px = ox + (east0 + col * step) / m
                val py = oy - (north0 - row * step) / m
                grounds[row * steps + col] = relief.sample(z, px, py).toFloat()
            }
        }
        val clearances = DoubleArray(steps * steps)
        Viewshed.clearances(grounds, steps, east0, north0, step, polar, clearances)
        return Viewshed.visibleShare(clearances)
    }

    private fun clamp(
        v: Double,
        lo: Double,
        hi: Double,
    ) = if (v < lo) {
        lo
    } else if (v > hi) {
        hi
    } else {
        v
    }

    /** A small synchronized LRU map. */
    private class Lru<K, V>(
        private val capacity: Int,
    ) {
        private val map = LinkedHashMap<K, V>(capacity, 0.75f, true)

        @Synchronized
        fun get(key: K): V? = map[key]

        @Synchronized
        fun put(
            key: K,
            value: V,
        ) {
            map[key] = value
            while (map.size > capacity) map.remove(map.keys.first())
        }

        @Synchronized
        fun remove(key: K) {
            map.remove(key)
        }
    }

    companion object {
        const val SHADOW_SOURCE_ID = "relief-shadow"

        /**
         * The header of a request for a picture of the shadow layer, not for the map: the picture of « Ombre du
         * soleil » in « Cartes disponibles » (`MapThumbnails`, P41 test version), the shadow of now.
         */
        const val PICTURE_HEADER = "X-ToolMap-Picture"
        const val VIEW_SOURCE_ID = "relief-view"
        const val TILE = 256
        const val MIN_ZOOM = 8

        /** About 512 KB each (two floats per pixel): a screen and its neighbours at one position of the sun. */
        const val CACHED_FIELDS = 48

        /** Shadows computed at once: [computing]. */
        const val SHADOWS_AT_ONCE = 2
        private const val WAIT_STEP_MS = 50L
        const val CACHED_VIEWS = 4
        const val SHARE_STEPS = 128

        /** The address MapLibre asks for the shadow layer: `https://tiles.toolmap.local/relief-shadow/{z}/{x}/{y}?sun=…`. */
        fun shadowTemplate(sun: SunParam): String =
            "https://tiles.toolmap.local/$SHADOW_SOURCE_ID/{z}/{x}/{y}?sun=${sun.query()}"

        fun viewTemplate(param: ViewParam): String =
            "https://tiles.toolmap.local/$VIEW_SOURCE_ID/{z}/{x}/{y}?${param.query()}"

        /** The step of the time slider and of the shadow of « now » (spec § 6.2, § 13): 5 minutes. */
        const val STEP_MS = 5 * 60_000L

        /**
         * The sun of the shadow layer at [epochMs], rounded down to its 5-minute step, seen from ([lat], [lon]) (the
         * centre of the map): the shadow of « now » changes its tiles once every 5 minutes, not at each frame.
         */
        fun sunAt(
            epochMs: Long,
            lat: Double,
            lon: Double,
        ): SunParam {
            val p = Sun.position(Math.floorDiv(epochMs, STEP_MS) * STEP_MS, lat, lon)
            return SunParam.of(p.azimuthDeg, p.elevationDeg)
        }

        const val MISSING_TILES = 256

        /**
         * The query of the sun layer « Ombre du soleil » at [epochMs] (spec § 13): the shadow of « now », on its step of
         * 5 minutes, the sun seen from ([lat], [lon]), the centre of the map (`sun=<azimut>,<hauteur>`); `null` at night,
         * when the layer draws nothing. A new step is a new query, hence new tiles.
         */
        fun nowQuery(
            epochMs: Long,
            lat: Double,
            lon: Double,
        ): String? = sunAt(epochMs, lat, lon).takeIf { it.isUp }?.let { "sun=${it.query()}" }

        /** Whether [url] is a tile of these layers. */
        fun isRelief(url: String): Boolean =
            url.toHttpUrl().pathSegments.firstOrNull().let {
                it == SHADOW_SOURCE_ID ||
                    it == VIEW_SOURCE_ID
            }
    }
}
