package fr.toolmap.core.layers

import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.zone.ZoneCondition
import kotlinx.serialization.Serializable

/**
 * The ordered layers shown on the map. Index 0 is the bottom layer, the last one is drawn on top.
 * Immutable: every operation returns a new stack (an unknown id leaves the stack unchanged).
 */
@Serializable
data class LayerStack(
    val layers: List<LayerConfig> = emptyList(),
) {
    val isEmpty: Boolean get() = layers.isEmpty()

    operator fun get(id: String): LayerConfig? = layers.firstOrNull { it.id == id }

    fun indexOf(id: String): Int = layers.indexOfFirst { it.id == id }

    /** Layers from the top of the screen down: the order users see in the list. */
    fun topToBottom(): List<LayerConfig> = layers.asReversed()

    /** Adds [sourceId] on top (or at [index]) with a fresh id. */
    fun add(
        sourceId: String,
        opacity: Float = 1f,
        index: Int = layers.size,
    ): LayerStack {
        val config = LayerConfig(id = nextId(), sourceId = sourceId, opacity = opacity)
        val at = index.coerceIn(0, layers.size)
        return LayerStack(layers.toMutableList().apply { add(at, config) })
    }

    fun remove(id: String): LayerStack = LayerStack(layers.filterNot { it.id == id })

    /** Keeps only [id] ("Undisplay others"); an unknown id leaves the stack unchanged. */
    fun removeOthers(id: String): LayerStack = if (indexOf(id) < 0) this else LayerStack(layers.filter { it.id == id })

    /** Moves [id] to position [toIndex] (clamped). */
    fun move(
        id: String,
        toIndex: Int,
    ): LayerStack {
        val from = indexOf(id)
        if (from < 0) return this
        val mutable = layers.toMutableList()
        val item = mutable.removeAt(from)
        mutable.add(toIndex.coerceIn(0, mutable.size), item)
        return LayerStack(mutable)
    }

    /** One step towards the top of the screen. */
    fun moveUp(id: String): LayerStack = indexOf(id).let { if (it < 0) this else move(id, it + 1) }

    /** One step towards the bottom of the screen. */
    fun moveDown(id: String): LayerStack = indexOf(id).let { if (it < 0) this else move(id, it - 1) }

    fun update(
        id: String,
        transform: (LayerConfig) -> LayerConfig,
    ): LayerStack = LayerStack(layers.map { if (it.id == id) transform(it) else it })

    fun setVisible(
        id: String,
        visible: Boolean,
    ): LayerStack = update(id) { it.copy(visible = visible) }

    fun setOpacity(
        id: String,
        opacity: Float,
    ): LayerStack = update(id) { it.copy(opacity = opacity.coerceIn(0f, 1f)) }

    /**
     * Sets the display range of [id] (displayed zoom, inclusive; `null` = unbounded). Out-of-range values are
     * clamped to 0..[ZoomBar.MAX_TYPED] and a minimum above the maximum raises the maximum to it.
     */
    fun setZoomRange(
        id: String,
        min: Int?,
        max: Int?,
    ): LayerStack {
        val low = min?.coerceIn(0, ZoomBar.MAX_TYPED)
        val high = max?.coerceIn(0, ZoomBar.MAX_TYPED)?.let { if (low != null && it < low) low else it }
        return update(id) { it.copy(displayMinZoom = low, displayMaxZoom = high) }
    }

    /**
     * Sets the elevation band of layer [id] (metres, inclusive, `null` = unbounded, P20) and how it combines with the
     * zoom range; bounds are clamped to [ElevationBar.MIN_TYPED]..[ElevationBar.MAX_TYPED] and a minimum above
     * the maximum raises the maximum to it.
     */
    fun setElevationRange(
        id: String,
        min: Int?,
        max: Int?,
        logic: RangeLogic,
    ): LayerStack {
        val low = min?.coerceIn(ElevationBar.MIN_TYPED, ElevationBar.MAX_TYPED)
        val high =
            max?.coerceIn(ElevationBar.MIN_TYPED, ElevationBar.MAX_TYPED)?.let {
                if (low != null &&
                    it < low
                ) {
                    low
                } else {
                    it
                }
            }
        return update(id) { it.copy(displayMinElevation = low, displayMaxElevation = high, rangeLogic = logic) }
    }

    /**
     * Sets the slope band of layer [id] (whole degrees, inclusive, `null` = unbounded, P41.1); bounds are clamped to
     * 0..[TerrainMask.MAX_SLOPE] and a minimum above the maximum raises the maximum to it.
     */
    fun setSlopeRange(
        id: String,
        min: Int?,
        max: Int?,
    ): LayerStack {
        val low = min?.coerceIn(0, TerrainMask.MAX_SLOPE)
        val high = max?.coerceIn(0, TerrainMask.MAX_SLOPE)?.let { if (low != null && it < low) low else it }
        return update(id) { it.copy(displayMinSlope = low, displayMaxSlope = high) }
    }

    /** Sets the aspects layer [id] is drawn on (8 bits, N = 1 … NW = 128, 0 = all, P41.1). */
    fun setAspects(
        id: String,
        aspects: Int,
    ): LayerStack = update(id) { it.copy(displayAspects = aspects and TerrainMask.ALL_ASPECTS) }

    /** « Neige du bulletin » of layer [id] (P41.1.8): its lower bound is the snow line of the bulletin. */
    fun setSnowLine(
        id: String,
        on: Boolean,
    ): LayerStack = update(id) { it.copy(displaySnowLine = on) }

    /** The zone of [id] (P41.2), `null` for none. */
    fun setZone(
        id: String,
        zone: ZoneCondition?,
    ): LayerStack = update(id) { it.copy(displayZone = zone) }

    /** The season of [id] (P41.2.4), `null` for all year. */
    fun setSeason(
        id: String,
        season: Season?,
    ): LayerStack = update(id) { it.copy(displaySeason = season) }

    /** « Selon le bulletin » of layer [id] (P41.1.8): the bulletin sets its opacity, aspect by aspect. */
    fun setBulletinOpacity(
        id: String,
        on: Boolean,
    ): LayerStack = update(id) { it.copy(bulletinOpacity = on) }

    fun setAdjustments(
        id: String,
        contrast: Float,
        brightness: Float,
        saturation: Float,
    ): LayerStack =
        update(id) {
            it.copy(
                contrast = contrast.coerceIn(-1f, 1f),
                brightness = brightness.coerceIn(-1f, 1f),
                saturation = saturation.coerceIn(-1f, 1f),
            )
        }

    fun setInverted(
        id: String,
        inverted: Boolean,
    ): LayerStack = update(id) { it.copy(inverted = inverted) }

    /** Turns a layer's colours round the colour wheel by [hue] degrees (P26.6). */
    fun setHue(
        id: String,
        hue: Float,
    ): LayerStack = update(id) { it.copy(hue = hue.coerceIn(-RasterAdjust.MAX_HUE, RasterAdjust.MAX_HUE)) }

    /** The blend mode of [id] (P26). */
    fun setBlend(
        id: String,
        blend: BlendMode,
    ): LayerStack = update(id) { it.copy(blend = blend) }

    /** The tint of [id] (P26): a colour `0xRRGGBB` (`null` = none) at [strength] (0..1). */
    fun setTint(
        id: String,
        tint: Int?,
        strength: Float,
    ): LayerStack = update(id) { it.copy(tint = tint?.and(RGB), tintStrength = strength.coerceIn(0f, 1f)) }

    /**
     * « Réinitialiser les couleurs »: contrast, brightness, saturation and hue back to neutral, colours not inverted,
     * the Normal mode and no tint (P26.4).
     */
    fun resetColors(id: String): LayerStack =
        update(id) {
            it.copy(
                contrast = 0f,
                brightness = 0f,
                saturation = 0f,
                hue = 0f,
                inverted = false,
                blend = BlendMode.NORMAL,
                tint = null,
                tintStrength = LayerConfig.DEFAULT_TINT_STRENGTH,
            )
        }

    /**
     * Swaps the source of the lowest base-map layer (a layer for which [isBase] holds) for [sourceId], keeping
     * its position, opacity and adjustments. Adds a new bottom layer when the stack has no base map.
     */
    fun replaceBase(
        sourceId: String,
        isBase: (String) -> Boolean,
    ): LayerStack {
        val target = layers.firstOrNull { isBase(it.sourceId) } ?: return add(sourceId, index = 0)
        return update(target.id) { it.copy(sourceId = sourceId) }
    }

    /** Lowest layer showing a base map, if any. */
    fun baseLayer(isBase: (String) -> Boolean): LayerConfig? = layers.firstOrNull { isBase(it.sourceId) }

    /** Deterministic next id: `l<max number in use + 1>`. */
    fun nextId(): String {
        val max =
            layers
                .mapNotNull { it.id.removePrefix(ID_PREFIX).takeIf { rest -> rest != it.id }?.toIntOrNull() }
                .maxOrNull() ?: 0
        return "$ID_PREFIX${max + 1}"
    }

    companion object {
        const val ID_PREFIX = "l"
        private const val RGB = 0xFFFFFF
    }
}
