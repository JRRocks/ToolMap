package fr.toolmap.core.geo

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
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
}
