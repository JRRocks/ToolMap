package fr.toolmap.core.avalanche

/**
 * The built-in avalanche risk layer (spec P41, § 5.6): no server, its tiles are drawn by the tile interceptor from the
 * elevations and the bulletins, at `https://tiles.toolmap.local/bera/{z}/{x}/{y}?bra=…&pal=B&min=30`. `bra` changes
 * when the bulletins do (so the map asks for its tiles again), `pal` names the colours (B, Q3) and `min` the minimum
 * slope in degrees (Q4, 25 to 35).
 */
object RiskLayer {
    const val SOURCE_ID = "bera"

    /** Pixel by pixel from this zoom; below it, each massif is tinted whole (P41.1.7.4). */
    const val PIXEL_ZOOM = 12

    const val DEFAULT_MIN_SLOPE = 30
    val MIN_SLOPES = 25..35

    /** Side of a tile of the layer, in pixels. */
    const val TILE_SIZE = 256

    /** The query of the layer's tile URL: bulletins [stamp], colours, [minSlope]. */
    fun query(
        stamp: Long,
        minSlope: Int,
    ): String = "${bulletins(stamp)}&pal=B&min=${minSlope.coerceIn(MIN_SLOPES)}"

    /** `bra=…` alone: the bulletins of a layer of the user that follows them (P41.1.8, spec § 4.2). */
    fun bulletins(stamp: Long): String = "bra=$stamp"

    /** The minimum slope of a tile URL's [query]: its `min`, within 25° to 35°, else 30°. */
    fun minSlopeOf(query: String?): Int {
        val value =
            query
                ?.split('&')
                ?.firstOrNull { it.startsWith("min=") }
                ?.substringAfter('=')
                ?.toIntOrNull() ?: return DEFAULT_MIN_SLOPE
        return value.coerceIn(MIN_SLOPES)
    }
}
