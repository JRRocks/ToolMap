package fr.toolmap.core.geo

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh

/**
 * Moves a camera target on the Web Mercator map of MapLibre, whose world is 512 logical pixels (dp) wide at zoom 0
 * (received positions framed above a sheet, P41.10.5).
 */
object MapShift {
    private const val WORLD_DP = 512.0

    /**
     * The point [dp] logical pixels towards the bottom of the screen from [lat], [lon], at [zoom], on a map turned by
     * [bearing] degrees: the camera target that shows [lat], [lon] that far above the middle of the view.
     */
    fun down(
        lat: Double,
        lon: Double,
        zoom: Double,
        dp: Double,
        bearing: Double,
    ): Pair<Double, Double> {
        val world = WORLD_DP * 2.0.pow(zoom)
        val theta = Math.toRadians(bearing)
        val x = (lon + 180.0) / 360.0 * world - dp * sin(theta)
        val s = sin(Math.toRadians(lat))
        val y = (0.5 - ln((1 + s) / (1 - s)) / (4 * PI)) * world + dp * cos(theta)
        val lonOut = x / world * 360.0 - 180.0
        val latOut = Math.toDegrees(atan(sinh(PI * (1 - 2 * y / world))))
        return latOut to lonOut
    }

    /**
     * The zoom at which the box from [south], [west] to [north], [east] fills [widthDp] × [heightDp] logical pixels, map
     * north up; [maxZoom] for a box of no size.
     */
    fun fitZoom(
        south: Double,
        west: Double,
        north: Double,
        east: Double,
        widthDp: Double,
        heightDp: Double,
        maxZoom: Double,
    ): Double {
        val dx = (east - west) / 360.0
        val dy = mercatorY(south) - mercatorY(north)
        val zx = if (dx > 0) log2(widthDp / (WORLD_DP * dx)) else maxZoom
        val zy = if (dy > 0) log2(heightDp / (WORLD_DP * dy)) else maxZoom
        return min(min(zx, zy), maxZoom)
    }

    /**
     * The band of a view [viewDp] high where a box is framed, between [topDp] (the boxes over the map) and [bottomDp] (a
     * sheet, with its card): the padding [padDp] shrinks to a quarter of a narrow band, and a band under [MIN_BAND_DP]
     * (a card over the boxes) leaves the boxes out, then gives the box [MIN_BAND_DP] above the sheet.
     */
    fun band(
        viewDp: Double,
        topDp: Double,
        bottomDp: Double,
        padDp: Double,
    ): Band {
        val top = if (viewDp - topDp - bottomDp >= MIN_BAND_DP) topDp else 0.0
        val bottom = min(bottomDp, max(0.0, viewDp - top - MIN_BAND_DP))
        val height = viewDp - top - bottom
        return Band(top, bottom, min(padDp, height / 4))
    }

    /** What [band] leaves: the room above and below the band, and the padding inside it. */
    data class Band(
        val topDp: Double,
        val bottomDp: Double,
        val padDp: Double,
    )

    /** The smallest band a position is framed in. */
    const val MIN_BAND_DP = 64.0

    private fun mercatorY(lat: Double): Double {
        val s = sin(Math.toRadians(lat))
        return 0.5 - ln((1 + s) / (1 - s)) / (4 * PI)
    }
}
