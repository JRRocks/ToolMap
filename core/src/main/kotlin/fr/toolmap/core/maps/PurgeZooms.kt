package fr.toolmap.core.maps

import kotlin.math.PI
import kotlin.math.asinh
import kotlin.math.tan

/**
 * The zooms « Effacer une zone » offers by default (`docs/specs/library-create-purge.md` § 2, Q15 A): from the first
 * stored zoom where the frame covers at least 2 × 2 tiles up to the deepest stored zoom. Lower, a tile spills far out
 * of the frame: it is kept (few tiles, light ones).
 */
object PurgeZooms {
    /** How many tiles the frame must cover along each side for a zoom to be offered first. */
    const val MIN_TILES_PER_SIDE = 2.0

    /** The default range for [frame] in a storage holding [stored] zooms; `null` when nothing is stored. */
    fun defaultRange(
        frame: AreaSelection,
        stored: Set<Int>,
    ): IntRange? {
        if (stored.isEmpty()) return null
        val deepest = stored.max()
        val first =
            stored.sorted().firstOrNull { z ->
                tilesAcross(frame, z) >= MIN_TILES_PER_SIDE && tilesDown(frame, z) >= MIN_TILES_PER_SIDE
            } ?: deepest
        return first..deepest
    }

    /** Width of [frame] in tiles of zoom [z] (fraction of the world times its tiles). */
    fun tilesAcross(
        frame: AreaSelection,
        z: Int,
    ): Double = (frame.east - frame.west) / FULL_CIRCLE * (1L shl z)

    /** Height of [frame] in tiles of zoom [z], in Web Mercator rows. */
    fun tilesDown(
        frame: AreaSelection,
        z: Int,
    ): Double = (row(frame.south) - row(frame.north)) * (1L shl z)

    // Row of a latitude as a fraction of the world, 0 at the top.
    private fun row(lat: Double): Double {
        val rad = Math.toRadians(lat.coerceIn(-MAX_LATITUDE, MAX_LATITUDE))
        return (1 - asinh(tan(rad)) / PI) / 2
    }

    private const val FULL_CIRCLE = 360.0
    private const val MAX_LATITUDE = 85.0511287798
}
