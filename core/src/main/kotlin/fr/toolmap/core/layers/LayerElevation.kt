package fr.toolmap.core.layers

import fr.toolmap.core.terrain.BulletinOpacity
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.zone.ZoneForms

/** A layer's elevation band (P20) as the map draws it. */
object LayerElevation {
    /** The elevation map the bands of the layers are read from (`builtin-sources.aqx`). */
    const val DEM_SOURCE_ID = "terrarium"

    /** Highest tile zoom an open zoom range stands for in a mask. */
    private const val MAX_TILE_ZOOM = 30

    /**
     * The mask of [layer]'s tiles, or `null` when they are drawn whole (no elevation band, slope, aspect, snow line of
     * the bulletin nor opacity set by the bulletin).
     */
    fun maskOf(layer: LayerConfig): TerrainMask? {
        if (!layer.hasTerrainConditions && !layer.bulletinOpacity && layer.displayZone == null) return null
        val whole =
            if (layer.rangeLogic == RangeLogic.OR && layer.hasZoomRange) {
                (layer.displayMinZoom ?: 0)..(layer.displayMaxZoom ?: MAX_TILE_ZOOM)
            } else {
                null
            }
        return TerrainMask(
            layer.displayMinElevation,
            layer.displayMaxElevation,
            whole,
            layer.displayMinSlope?.takeIf { it > 0 },
            layer.displayMaxSlope,
            if (layer.hasAspects) layer.displayAspects else 0,
            layer.displaySnowLine,
            if (layer.bulletinOpacity) bulletinOpacityOf(layer) else null,
            layer.displayZone?.let {
                // The URL names a Croquis zone by id and version: its contour must be found again (P41.2).
                ZoneForms.remember(it)
                it.ref()
            },
        )
    }

    /** « Selon le bulletin »: 75 % and 55 % on the aspects of the bulletin, the layer's own opacity elsewhere. */
    fun bulletinOpacityOf(layer: LayerConfig): BulletinOpacity =
        BulletinOpacity(
            BulletinOpacity.MARKED,
            BulletinOpacity.OTHER,
            Math.round(layer.opacity.coerceIn(0f, 1f) * PERCENT),
        )

    private const val PERCENT = 100

    /**
     * Whether the layer is hidden outside its zoom range: always, except when « OU » joins the range to terrain
     * conditions (they are then drawn at the other zooms).
     */
    fun limitsZoom(layer: LayerConfig): Boolean = !(layer.hasDisplayConditions && layer.rangeLogic == RangeLogic.OR)

    /** True when [layer] is drawn (whole or in its band) at the displayed zoom [displayedZoom]. */
    fun isDrawnAt(
        layer: LayerConfig,
        displayedZoom: Double,
    ): Boolean = !limitsZoom(layer) || LayerZoom.isActiveAt(layer, displayedZoom)
}

/**
 * The elevation bar of « Conditions d'affichage » (P20): 0 to [MAX_METERS] in [STEP] m steps, positions counted in
 * steps so that the handles move like those of [ZoomBar] (with `max` = [STEPS]). A handle at an end means no limit.
 */
object ElevationBar {
    const val MAX_METERS = 4800
    const val STEP = 50
    const val STEPS = MAX_METERS / STEP

    /** What can be typed (P23), to the metre: beyond the bar, its handle stays at the end. */
    const val MIN_TYPED = -500
    const val MAX_TYPED = 9000

    /** A typed minimum below the start of the bar, a typed maximum beyond its end. */
    fun isBelow(min: Int?): Boolean = min != null && min < 0

    fun isBeyond(max: Int?): Boolean = max != null && max > MAX_METERS

    /** The bar position of a layer band: an unset bound sits at the end of the bar. */
    fun rangeOf(
        min: Int?,
        max: Int?,
    ): ZoomBar.Range = ZoomBar.Range(min?.let(::stepOf) ?: 0, max?.let(::stepOf) ?: STEPS)

    /** Back to layer bounds in metres, `null` for a handle at the end of the bar. */
    fun toBounds(range: ZoomBar.Range): Pair<Int?, Int?> =
        range.min.takeIf { it > 0 }?.times(STEP) to range.max.takeIf { it < STEPS }?.times(STEP)

    /** Position on the bar (in steps, fractions allowed) of an elevation, for the mark of the map centre. */
    fun positionOf(meters: Double): Double = (meters / STEP).coerceIn(0.0, STEPS.toDouble())

    private fun stepOf(meters: Int): Int = Math.round(meters.toFloat() / STEP).coerceIn(0, STEPS)
}

/**
 * Ids of the sources of the map style: a map's own id, or, for a layer drawn in an elevation band, its id followed by
 * the band's URL query (`opensnowmap?alt=1500,`), so that the same map can be shown plain and masked, and a new band is
 * a new source whose tiles MapLibre asks for again.
 */
object StyleSources {
    private const val QUERY = '?'

    fun id(
        sourceId: String,
        mask: TerrainMask?,
    ): String = if (mask == null) sourceId else "$sourceId$QUERY${mask.query()}"

    /** A blended layer's own source (P26): its tiles carry the whole [recipe], band included. */
    fun id(
        sourceId: String,
        recipe: BlendRecipe,
    ): String = "$sourceId$QUERY${recipe.query()}"

    /** A layer whose tiles carry their own [query] (the avalanche risk layer, P41.1.7). */
    fun id(
        sourceId: String,
        query: String,
    ): String = "$sourceId$QUERY$query"

    /** The map a style source shows. */
    fun sourceOf(styleId: String): String = styleId.substringBefore(QUERY)

    /** The URL query of its tiles, or `null` for a plain map. */
    fun queryOf(styleId: String): String? = styleId.substringAfter(QUERY, "").takeIf { it.isNotEmpty() }
}
