package fr.toolmap.core.layers

import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.datalayer.DataLegend
import fr.toolmap.core.geo.ZoomMapping
import java.time.LocalDate

/** What the tiles of the avalanche risk layer depend on: the kept bulletins ([stamp]) and the minimum slope. */
data class RiskTiles(
    val stamp: Long = 0L,
    val minSlope: Int = RiskLayer.DEFAULT_MIN_SLOPE,
) {
    fun query(): String = RiskLayer.query(stamp, minSlope)

    /** `bra=…`: the bulletins the tiles of a layer that follows them were drawn from (P41.1.8). */
    fun bulletins(): String = RiskLayer.bulletins(stamp)
}

/** Translation of the user's [LayerStack] into the [AppliedLayer]s the style should hold. */
object StackToStyle {
    /**
     * [mapping] turns the displayed zoom ranges of the layers into camera zooms (ADR-016, ADR-032). [darkening], from 0
     * to 1, lowers the brightness of every map for the night mode (F14): the maps only, the tracks are other layers.
     * [dataGeneration] gives, for a data layer's map, the generation of its data (P41.13): it goes into the sources of
     * the layers that draw it, alone or blended, so that new data is drawn at once.
     * [today] turns off the layers out of their season (P41.2.4, [LayerSeason]); `null` = every layer in season.
     * [negative] draws every map in negative for the red night (P41.16, `docs/specs/red-night-mode.md` § 3.5): its
     * brightness range turned over (`1 − c` for a plain map), in place of the darkening.
     * [sunQuery] is the query of the shadow of « now » drawn by the sun layer « Ombre du soleil » (relief spec § 13,
     * `ReliefTiles.nowQuery`: the sun of the current 5-minute step); `null` hides that layer: at night, when it draws
     * nothing, and while the « Soleil et vue » tool draws its own shadow, at the time of its slider.
     */
    fun desired(
        stack: LayerStack,
        mapping: ZoomMapping = ZoomMapping.STANDARD,
        darkening: Float = 0f,
        dataGeneration: (String) -> Long = { 0L },
        risk: RiskTiles = RiskTiles(),
        today: LocalDate? = null,
        negative: Boolean = false,
        sunQuery: String? = null,
        isKnownSource: (String) -> Boolean,
    ): List<AppliedLayer> {
        val keep = if (negative) 1f else 1f - darkening.coerceIn(0f, 1f)
        // Out of season, a layer is off like a hidden one: blended layers above it no longer draw it either.
        val known =
            LayerStack(
                stack.layers
                    .filter { isKnownSource(it.sourceId) }
                    .map { if (it.visible && LayerSeason.hidden(it, today)) it.copy(visible = false) else it },
            )
        return known.layers
            .map { layer ->
                val recipe = BlendRecipe.of(known, layer)
                if (recipe != null) {
                    val generation = recipe.parts.maxOf { dataGeneration(it.sourceId) }
                    val applied = blended(layer, recipe, keep, negative, mapping, today)
                    return@map applied.copy(sourceId = StyleSources.withGeneration(applied.sourceId, generation))
                }
                val own = RasterAdjust.brightnessRange(layer.brightness, layer.inverted)
                val brightness = if (negative) BrightnessRange(1f - own.min, 1f - own.max) else own
                val range =
                    if (LayerSeason.limitsZoom(layer, today)) {
                        LayerZoom.cameraRange(layer.displayMinZoom, layer.displayMaxZoom, mapping)
                    } else {
                        LayerZoom.CameraRange(null, null)
                    }
                AppliedLayer(
                    id = layer.id,
                    // A layer drawn in an elevation band has its own source: its tiles carry the band (P20).
                    sourceId =
                        StyleSources.withGeneration(
                            if (layer.sourceId == RiskLayer.SOURCE_ID) {
                                // Its tiles carry the bulletins and the minimum slope (P41.1.7): new ones, new tiles.
                                StyleSources.id(layer.sourceId, risk.query())
                            } else if (layer.sourceId == DataLegend.SUN_SOURCE_ID) {
                                // Its tiles carry the sun of the 5-minute step (relief spec § 13): a new step, new
                                // tiles. Without a sun the layer is hidden below, and asks for no tile.
                                sunQuery?.let { StyleSources.id(layer.sourceId, it) } ?: layer.sourceId
                            } else if (layer.followsBulletin) {
                                // Its tiles read the bulletins too (P41.1.8): new bulletins, new tiles. A data layer
                                // keeps its settings (P41.12).
                                StyleSources.id(
                                    layer.sourceId,
                                    "${LayerElevation.maskOf(layer)?.query().orEmpty()}&${risk.bulletins()}" +
                                        StyleSources.dataQuery(layer.dataParams)?.let { "&$it" }.orEmpty(),
                                )
                            } else {
                                StyleSources.id(layer.sourceId, LayerElevation.maskOf(layer), layer.dataParams)
                            },
                            dataGeneration(layer.sourceId),
                        ),
                    props =
                        LayerProps(
                            visible = layer.visible && (layer.sourceId != DataLegend.SUN_SOURCE_ID || sunQuery != null),
                            // « Selon le bulletin »: the opacity is in the pixels of its tiles (P41.1.8).
                            opacity = if (layer.bulletinOpacity) 1f else layer.opacity.coerceIn(0f, 1f),
                            contrast = layer.contrast.coerceIn(-1f, 1f),
                            brightnessMin = brightness.min * keep,
                            brightnessMax = brightness.max * keep,
                            saturation = layer.saturation.coerceIn(-1f, 1f),
                            hueRotate = layer.hue.coerceIn(-RasterAdjust.MAX_HUE, RasterAdjust.MAX_HUE),
                            minZoom = range.minZoom,
                            maxZoom = range.maxZoom,
                        ),
                )
            }
    }

    /**
     * A blended layer (P26): its tiles are drawn with the layers under it, its colours, opacity and band already in
     * them ([BlendRecipe]), so the map only shows them, darkened for the night like any map.
     */
    private fun blended(
        layer: LayerConfig,
        recipe: BlendRecipe,
        keep: Float,
        negative: Boolean,
        mapping: ZoomMapping,
        today: LocalDate?,
    ): AppliedLayer {
        val range =
            if (LayerSeason.limitsZoom(layer, today)) {
                LayerZoom.cameraRange(layer.displayMinZoom, layer.displayMaxZoom, mapping)
            } else {
                LayerZoom.CameraRange(null, null)
            }
        return AppliedLayer(
            id = layer.id,
            sourceId = StyleSources.id(layer.sourceId, recipe),
            props =
                LayerProps(
                    visible = layer.visible,
                    brightnessMin = if (negative) 1f else 0f,
                    brightnessMax = if (negative) 0f else keep,
                    minZoom = range.minZoom,
                    maxZoom = range.maxZoom,
                ),
        )
    }
}
