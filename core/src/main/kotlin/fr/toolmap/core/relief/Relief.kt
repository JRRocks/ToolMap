package fr.toolmap.core.relief

import fr.toolmap.core.tiles.TileMath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.sin

/**
 * Where the elevations of the relief come from (P41.4.2, `docs/specs/relief-soleil-vue.md` § 4): the decoded Terrarium
 * tile ([TILE_SIZE] × [TILE_SIZE] metres, row after row) of ([z], [x], [y]), or `null` when it is not available
 * (offline and not stored, missing, undecodable). Called from a background thread; may block.
 */
fun interface ReliefSampler {
    fun tile(
        z: Int,
        x: Int,
        y: Int,
    ): FloatArray?

    companion object {
        const val TILE_SIZE = 256
    }
}

/** Terrestrial refraction coefficient: light (surveyors' usual value) or radio waves ("4/3 Earth", P41.12). */
enum class Refraction(
    val k: Double,
) {
    LIGHT(0.13),
    RADIO(0.25),
}

/** Distances, projection and curvature of the relief computations (spec § 2 and § 4.3). */
object ReliefMath {
    /** Mean Earth radius (m): ground distances and curvature. */
    const val EARTH_RADIUS_M = 6_371_008.8

    /** Metres per pixel of [zoom] at [lat] (Web Mercator, 256-pixel tiles). */
    fun metresPerPixel(
        lat: Double,
        zoom: Int,
    ): Double = 2 * PI * TileMath.EARTH_RADIUS_M * cos(Math.toRadians(lat)) / (ReliefSampler.TILE_SIZE * (1L shl zoom))

    /** Global pixel abscissa of [lon] at [zoom]. */
    fun pixelX(
        lon: Double,
        zoom: Int,
    ): Double = (lon + 180.0) / 360.0 * ReliefSampler.TILE_SIZE * (1L shl zoom)

    /** Global pixel ordinate of [lat] at [zoom]. */
    fun pixelY(
        lat: Double,
        zoom: Int,
    ): Double {
        val s = sin(Math.toRadians(lat.coerceIn(-TileMath.MAX_LATITUDE, TileMath.MAX_LATITUDE)))
        return (0.5 - ln((1 + s) / (1 - s)) / (4 * PI)) * ReliefSampler.TILE_SIZE * (1L shl zoom)
    }

    /** How much lower a point at [distanceM] seems: Earth curvature less terrestrial refraction. */
    fun curvatureDrop(
        distanceM: Double,
        refraction: Refraction = Refraction.LIGHT,
    ): Double = distanceM * distanceM / (2.0 * EARTH_RADIUS_M) * (1.0 - refraction.k)
}

/**
 * The elevations read by one computation: tiles asked once each of the [sampler] (even when missing), interpolated
 * between pixel centres. Not thread-safe: one per computation; the [sampler] keeps the decoded tiles between them.
 */
class ReliefGrid(
    private val sampler: ReliefSampler,
) {
    private val tiles = HashMap<Long, FloatArray?>()

    /** Tiles asked of the sampler so far, missing ones included. */
    val tilesRead: Int get() = tiles.size

    /** Whether at least one tile asked was missing. */
    var anyMissing: Boolean = false
        private set

    fun tile(
        z: Int,
        x: Int,
        y: Int,
    ): FloatArray? {
        val key = (z.toLong() shl 58) or (x.toLong() shl 29) or y.toLong()
        if (tiles.containsKey(key)) return tiles[key]
        val t = sampler.tile(z, x, y)?.takeIf { it.size == ReliefSampler.TILE_SIZE * ReliefSampler.TILE_SIZE }
        if (t == null) anyMissing = true
        tiles[key] = t
        return t
    }

    /** Elevation of the global pixel ([gx], [gy]) of [z]; NaN when its tile is missing. */
    fun pixel(
        z: Int,
        gx: Long,
        gy: Long,
    ): Float {
        val n = 1L shl z
        val worldPx = n * ReliefSampler.TILE_SIZE
        if (gy < 0 || gy >= worldPx) return Float.NaN
        val wx = ((gx % worldPx) + worldPx) % worldPx
        val t =
            tile(z, (wx / ReliefSampler.TILE_SIZE).toInt(), (gy / ReliefSampler.TILE_SIZE).toInt()) ?: return Float.NaN
        return t[
            (gy % ReliefSampler.TILE_SIZE).toInt() * ReliefSampler.TILE_SIZE +
                (wx % ReliefSampler.TILE_SIZE).toInt(),
        ]
    }

    /** Elevation at the global pixel coordinates ([px], [py]) of [z], bilinear between pixel centres; NaN if unknown. */
    fun sample(
        z: Int,
        px: Double,
        py: Double,
    ): Double {
        val x = px - 0.5
        val y = py - 0.5
        val fx = floor(x)
        val fy = floor(y)
        val x0 = fx.toLong()
        val y0 = fy.toLong()
        val tx = x - fx
        val ty = y - fy
        val a = pixel(z, x0, y0).toDouble()
        val b = pixel(z, x0 + 1, y0).toDouble()
        val c = pixel(z, x0, y0 + 1).toDouble()
        val d = pixel(z, x0 + 1, y0 + 1).toDouble()
        val top = a + (b - a) * tx
        val bottom = c + (d - c) * tx
        return top + (bottom - top) * ty
    }

    /** Elevation at ([lat], [lon]) read at [z]. */
    fun elevation(
        lat: Double,
        lon: Double,
        z: Int = DistanceBands.FINEST_ZOOM,
    ): Double = sample(z, ReliefMath.pixelX(lon, z), ReliefMath.pixelY(lat, z))
}

/**
 * Distance bands (spec § 4.1): up to each distance, one sample per pixel of its zoom. A far relief needs no zoom 13.
 */
class DistanceBands(
    val limitsM: DoubleArray,
    val zooms: IntArray,
) {
    init {
        require(limitsM.size == zooms.size && limitsM.isNotEmpty())
    }

    /** The sample distances (m) up to [maxDistanceM] and the zoom read at each, from half a pixel of the first zoom. */
    fun schedule(
        lat: Double,
        maxDistanceM: Double,
    ): Pair<DoubleArray, IntArray> {
        val ds = ArrayList<Double>()
        val zs = ArrayList<Int>()
        var d = ReliefMath.metresPerPixel(lat, zooms[0]) * 0.5
        for (i in limitsM.indices) {
            val step = ReliefMath.metresPerPixel(lat, zooms[i])
            val limit = minOf(limitsM[i], maxDistanceM)
            while (d <= limit) {
                ds += d
                zs += zooms[i]
                d += step
            }
            if (d > maxDistanceM) break
        }
        return ds.toDoubleArray() to zs.toIntArray()
    }

    companion object {
        const val FINEST_ZOOM = 13

        /** Horizon and viewshed: zoom 13 to 2.5 km, 12 to 6 km, 11 to 12 km, 10 to 25 km, 9 to 60 km. */
        val VIEW =
            DistanceBands(doubleArrayOf(2_500.0, 6_000.0, 12_000.0, 25_000.0, 60_000.0), intArrayOf(13, 12, 11, 10, 9))

        /**
         * What « Altitudes (soleil, vue) » saves around a zone (spec § 9): zoom 13 on the zone and 3 km around it, 12 and
         * 6 km, 11 and 12 km, 10 and 30 km, 9 and 60 km, so that shadow and view work offline anywhere in the zone.
         */
        val OFFLINE_MARGINS: Map<Int, Double> =
            mapOf(
                13 to 3_000.0,
                12 to 6_000.0,
                11 to 12_000.0,
                10 to 30_000.0,
                9 to 60_000.0,
            )

        /** Shadow: zoom 13 to 3 km, 12 to 6 km, 11 to 12 km, 10 to 30 km. */
        val SHADOW = DistanceBands(doubleArrayOf(3_000.0, 6_000.0, 12_000.0, 30_000.0), intArrayOf(13, 12, 11, 10))
    }
}

/** Elevations needed by a relief computation were not available (offline and not stored, missing): expected, never a bug. */
class MissingElevationException(
    message: String,
) : java.io.IOException(message)
