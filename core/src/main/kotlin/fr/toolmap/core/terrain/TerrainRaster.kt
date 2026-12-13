package fr.toolmap.core.terrain

import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Terrain masks of a tile (`docs/specs/slope-zone-maps.md` § 3.3, 3.4): the opacity of each pixel from the elevations
 * and the gradient ([Horn]) of the DEM tile under it. The Kotlin code here is the reference the native engine is
 * checked against, bit for bit (ADR-119).
 */
object TerrainRaster {
    /** Sector of a flat pixel (no aspect). */
    const val FLAT = -1

    /**
     * The steepest slope tangent of the gradient ([east], [south], [demSize]² each) under [window], one DEM pixel
     * beyond its edges (the pixels its interpolated gradient is made of): an interpolated pixel is never steeper.
     */
    fun steepest(
        east: FloatArray,
        south: FloatArray,
        demSize: Int,
        window: DemWindow,
    ): Float {
        val side = 1 shl window.depth
        val x0 = (window.col * demSize / side - 1).coerceAtLeast(0)
        val y0 = (window.row * demSize / side - 1).coerceAtLeast(0)
        val x1 = ((window.col + 1) * demSize / side).coerceAtMost(demSize - 1)
        val y1 = ((window.row + 1) * demSize / side).coerceAtMost(demSize - 1)
        var high = 0f
        for (y in y0..y1) {
            val line = y * demSize
            for (x in x0..x1) {
                val e = east[line + x]
                val s = south[line + x]
                val t2 = e * e + s * s
                if (t2 > high) high = t2
            }
        }
        return sqrt(high)
    }

    /**
     * The sector (0..7, bit order of [Aspect]) the slope of gradient ([e], [s]) faces, the way it goes down (east =
     * −e, north = s), or [FLAT] under 5°. Limits between sectors are sharp: a pixel exactly on 22.5° goes to the
     * cardinal sector.
     */
    fun sector(
        e: Float,
        s: Float,
        thresholds: TerrainThresholds,
    ): Int {
        if (e * e + s * s < thresholds.flat2) return FLAT
        val de = -e
        val dn = s
        val ae = abs(de)
        val an = abs(dn)
        val t = thresholds.tanSector
        return when {
            ae <= t * an -> if (dn > 0f) SECTOR_N else SECTOR_S
            an <= t * ae -> if (de > 0f) SECTOR_E else SECTOR_W
            de > 0f -> if (dn > 0f) SECTOR_NE else SECTOR_SE
            else -> if (dn > 0f) SECTOR_NW else SECTOR_SW
        }
    }

    /**
     * The opacity (0..255) of each pixel of a [size] × [size] grid for [mask]: [elevations] and the gradient
     * ([east], [south]) interpolated at the centres of the pixels. Elevation: the one-pixel soft edge of
     * [MaskRaster.alphas]; slope: a one-degree ramp around each bound; aspect: sharp, flat ground left out; the pixel
     * takes the lowest of them (« ET »).
     */
    fun alphasReference(
        elevations: FloatArray,
        east: FloatArray,
        south: FloatArray,
        size: Int,
        mask: TerrainMask,
        thresholds: TerrainThresholds,
    ): ByteArray {
        val out = ByteArray(size * size)
        val low = mask.min?.toFloat()
        val high = mask.max?.toFloat()
        val minTan = thresholds.minTan
        val maxTan = thresholds.maxTan
        val hasMin = !minTan.isNaN()
        val hasMax = !maxTan.isNaN()
        val aspects = thresholds.aspects
        val last = size - 1
        for (j in 0 until size) {
            val up = max(j - 1, 0) * size
            val down = min(j + 1, last) * size
            val line = j * size
            for (i in 0 until size) {
                val p = line + i
                var a = 1f
                if (low != null || high != null) {
                    val el = elevations[p]
                    // Metres per pixel along the steeper axis (central differences), never zero: as MaskRaster.alphas.
                    val gx = abs(elevations[line + min(i + 1, last)] - elevations[line + max(i - 1, 0)]) * HALF
                    val gy = abs(elevations[down + i] - elevations[up + i]) * HALF
                    val step = max(max(gx, gy), MIN_STEP)
                    if (low != null) a = min(a, ((el - low) / step + HALF).coerceIn(0f, 1f))
                    if (high != null) a = min(a, ((high - el) / step + HALF).coerceIn(0f, 1f))
                }
                val e = east[p]
                val s = south[p]
                if (hasMin || hasMax) {
                    val t = sqrt(e * e + s * s)
                    if (hasMin) a = min(a, ((t - minTan) / thresholds.minWidth + HALF).coerceIn(0f, 1f))
                    if (hasMax) a = min(a, ((maxTan - t) / thresholds.maxWidth + HALF).coerceIn(0f, 1f))
                }
                if (aspects != 0) {
                    val sec = sector(e, s, thresholds)
                    if (sec == FLAT || (aspects shr sec) and 1 == 0) a = 0f
                }
                out[p] = (a * OPAQUE + HALF).toInt().toByte()
            }
        }
        return out
    }

    /**
     * The opacity (0..255) of each pixel of a [size] × [size] tile under [window] for [mask], from the DEM tile [dem]
     * and its gradient ([east], [south]), [demSize]² each: the three grids interpolated like [MaskRaster.elevations],
     * then [alphasReference].
     */
    fun tileAlphasReference(
        dem: FloatArray,
        east: FloatArray,
        south: FloatArray,
        demSize: Int,
        window: DemWindow,
        size: Int,
        mask: TerrainMask,
        thresholds: TerrainThresholds,
    ): ByteArray =
        alphasReference(
            MaskRaster.elevations(dem, demSize, window, size),
            MaskRaster.elevations(east, demSize, window, size),
            MaskRaster.elevations(south, demSize, window, size),
            size,
            mask,
            thresholds,
        )

    const val SECTOR_N = 0
    const val SECTOR_NE = 1
    const val SECTOR_E = 2
    const val SECTOR_SE = 3
    const val SECTOR_S = 4
    const val SECTOR_SW = 5
    const val SECTOR_W = 6
    const val SECTOR_NW = 7

    private const val HALF = 0.5f
    private const val MIN_STEP = 0.01f
    private const val OPAQUE = 255f
}
