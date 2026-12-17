package fr.toolmap.core.sketch

import fr.toolmap.core.geo.LonLat
import kotlin.math.max

/**
 * « Convertir en croquis » of a route (2026-12-17): its line becomes a closed zone of a sketch, tinted inside, so that
 * an outline imported from a file (a GeoJSON or KML polygon comes in as a route) shows as a coloured area.
 */
object SketchFromLine {
    /** Vertices kept at most: a zone stays light to draw and to share; above, points are taken at a regular step. */
    const val MAX_VERTICES = 4_000

    /** Width of the outline on screen at the zoom where the whole zone fills a phone's width. */
    const val OUTLINE_PX = 2.0

    /** A phone's width in dp, for [OUTLINE_PX]. */
    private const val SCREEN_DP = 360.0

    /**
     * The zone drawn through [points], in the [SketchPalette] colour nearest to [colorArgb], tinted inside; `null`
     * with fewer than three distinct points or no area. A last point equal to the first (a closed ring) is dropped:
     * the zone closes by itself.
     */
    fun zone(
        points: List<LonLat>,
        colorArgb: Int,
    ): SketchStroke? {
        var xy = ArrayList<XY>(points.size)
        for (p in points) {
            val q = XY.of(p)
            if (xy.lastOrNull() != q) xy.add(q)
        }
        if (xy.size > 1 && xy.first() == xy.last()) xy = ArrayList(xy.dropLast(1))
        if (xy.size < 3) return null
        if (xy.size > MAX_VERTICES) {
            val step = (xy.size + MAX_VERTICES - 1) / MAX_VERTICES
            xy = ArrayList(xy.filterIndexed { i, _ -> i % step == 0 })
        }
        val width = xy.maxOf { it.x } - xy.minOf { it.x }
        val height = xy.maxOf { it.y } - xy.minOf { it.y }
        val span = max(width, height)
        if (span <= 0.0) return null
        val widthMeters = OUTLINE_PX * span / SCREEN_DP
        val style = SketchStyle(nearestPaletteColor(colorArgb), widthMeters, widthMeters)
        return SketchStroke(style, SketchPath.through(xy, closed = true), SketchShape(closed = true, SketchFill.TINT))
    }

    /** The colour of [SketchPalette] closest to [argb] (red, green and blue compared, alpha left out). */
    fun nearestPaletteColor(argb: Int): Int =
        SketchPalette.COLORS.minBy { c ->
            val dr = (c shr 16 and 0xFF) - (argb shr 16 and 0xFF)
            val dg = (c shr 8 and 0xFF) - (argb shr 8 and 0xFF)
            val db = (c and 0xFF) - (argb and 0xFF)
            dr * dr + dg * dg + db * db
        }
}
