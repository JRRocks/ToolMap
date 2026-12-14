package fr.toolmap.core.geo

/** A disc on the screen, in px: a point of the map and the room its drawing takes around it. */
data class ScreenDisc(
    val x: Double,
    val y: Double,
    val radius: Double,
)

/**
 * Where a slide of the map puts a waypoint so that it and its cones show in the band a sheet leaves visible
 * (`docs/specs/waypoint-photos.md` § 7, P41.14.4): the box around [discs] is centred in the band from [top] to [bottom]
 * px, [width] px wide; when it does not fit, the waypoint ([anchor]) alone is centred, as before.
 */
object SlideFrame {
    /** The screen point [anchor] should come under, its current place being [anchor]'s x and y. */
    fun target(
        anchor: ScreenDisc,
        discs: List<ScreenDisc>,
        top: Double,
        bottom: Double,
        width: Double,
    ): Pair<Double, Double> {
        val middle = width / 2 to (top + bottom) / 2
        val all = discs + anchor
        val minX = all.minOf { it.x - it.radius }
        val maxX = all.maxOf { it.x + it.radius }
        val minY = all.minOf { it.y - it.radius }
        val maxY = all.maxOf { it.y + it.radius }
        if (maxX - minX > width || maxY - minY > bottom - top) return middle
        return anchor.x + middle.first - (minX + maxX) / 2 to anchor.y + middle.second - (minY + maxY) / 2
    }
}
