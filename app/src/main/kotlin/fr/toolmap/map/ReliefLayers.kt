package fr.toolmap.map

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.graphics.createBitmap
import fr.toolmap.core.geo.ZoomMapping
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.BackgroundLayer
import org.maplibre.android.style.layers.Layer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet
import kotlin.math.roundToInt

/**
 * What the map shows of the « Soleil et vue » tool (P41.4.5, P41.5.3, `docs/specs/relief-soleil-vue.md` § 6.2, § 7):
 * the computed tiles of the shadow and of the visible ([shadowTemplate], [viewTemplate], served by the tile
 * interceptor), the grey of the night, and the marks drawn as GeoJSON ([marksGeoJson]: the point of the sheet, the eye,
 * A, B, the line between them and the circle of the radius).
 */
data class ReliefOverlay(
    val shadowTemplate: String? = null,
    val night: Boolean = false,
    val viewTemplate: String? = null,
    val marksGeoJson: String? = null,
    /** The circle of the radius, on a source of its own: one line layer draws it, with no filter. */
    val radiusGeoJson: String? = null,
)

/**
 * The layers of [ReliefOverlay]: above every map (slope layers included, question 9 b), under the tracks. The computed
 * tiles are 256 pixels, made from zoom 8 and cut from the elevation tiles up to zoom 17 (stretched beyond).
 */
object ReliefLayers {
    private const val SHADOW_SOURCE = "tm-relief-shadow"
    private const val VIEW_SOURCE = "tm-relief-view"
    private const val MARKS_SOURCE = "tm-relief-marks"
    private const val RADIUS_SOURCE = "tm-relief-radius"
    private const val SHADOW_LAYER = "tm-relief-shadow-layer"

    /** The second layer of the shadow, for the new time while its tiles load ([ShadowSwap]). */
    private const val SHADOW_SOURCE_B = "tm-relief-shadow-b"
    private const val SHADOW_LAYER_B = "tm-relief-shadow-layer-b"

    /** Drawn but not seen: MapLibre loads the tiles of a raster layer only when its opacity is above 0. */
    private const val FAINT_OPACITY = 0.01f
    private const val VIEW_LAYER = "tm-relief-view-layer"
    private const val NIGHT_LAYER = "tm-relief-night"
    private const val CIRCLE_LAYER = "tm-relief-circle"
    private const val LINE_LAYER = "tm-relief-line"
    private const val HIDDEN_LAYER = "tm-relief-line-hidden"
    private const val POINT_LAYER = "tm-relief-points"
    private const val PIN_LAYER = "tm-relief-pin-layer"
    const val PIN_IMAGE = "tm-relief-pin"
    const val EYE_IMAGE = "tm-relief-eye"
    const val A_IMAGE = "tm-relief-a"
    const val B_IMAGE = "tm-relief-b"
    const val OBSTACLE_IMAGE = "tm-relief-obstacle"
    private const val EMPTY = """{"type":"FeatureCollection","features":[]}"""
    private const val TILEJSON_VERSION = "2.2.0"
    private const val TILE_PIXELS = 256
    private const val MIN_ZOOM = 8f
    private const val MAX_ZOOM = 17f
    private const val NIGHT_COLOR = "#23395B"
    private const val NIGHT_OPACITY = 0.46f
    private const val NAVY = 0xFF16303F.toInt()
    private const val TEAL = "#14918C"
    private const val HIDDEN_RED = "#C8423B"
    private const val PIN_RED = 0xFFD23F31.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()
    private const val OBSTACLE_RED = 0xFFD2643C.toInt()

    /**
     * Shows [overlay]; [previous] is what the style already has, `null` for a new style (everything is rebuilt). The
     * shadow goes through [swap]: a new time keeps the old shadow drawn until the new one is loaded ([idle]).
     */
    fun show(
        style: Style,
        overlay: ReliefOverlay,
        previous: ReliefOverlay?,
        mapping: ZoomMapping,
        swap: ShadowSwap,
    ) {
        val rebuild = previous == null
        if (rebuild) {
            swap.reset()
            for (slot in 0..1) removeShadow(style, slot)
        }
        if (rebuild || overlay.shadowTemplate != previous.shadowTemplate) {
            apply(style, swap.want(overlay.shadowTemplate), mapping)
        }
        if (rebuild || overlay.viewTemplate != previous.viewTemplate) {
            raster(style, VIEW_LAYER, VIEW_SOURCE, overlay.viewTemplate, mapping)
        }
        style.removeLayer(NIGHT_LAYER)
        if (overlay.night) {
            below(
                style,
                BackgroundLayer(NIGHT_LAYER).withProperties(
                    PropertyFactory.backgroundColor(NIGHT_COLOR),
                    PropertyFactory.backgroundOpacity(NIGHT_OPACITY),
                ),
            )
        }
        marks(style, overlay.marksGeoJson, overlay.radiusGeoJson)
    }

    /** The map is idle, every tile loaded: the shadow loading takes the place of the one drawn. */
    fun idle(
        style: Style,
        mapping: ZoomMapping,
        swap: ShadowSwap,
    ) {
        apply(style, swap.idle(), mapping)
    }

    private fun apply(
        style: Style,
        steps: List<ShadowSwap.Step>,
        mapping: ZoomMapping,
    ) {
        for (step in steps) {
            when (step) {
                is ShadowSwap.Step.Remove -> {
                    removeShadow(style, step.layer.slot)
                }

                is ShadowSwap.Step.Reveal -> {
                    style.getLayer(shadowLayer(step.layer.slot))?.setProperties(PropertyFactory.rasterOpacity(1f))
                }

                is ShadowSwap.Step.Add -> {
                    val slot = step.layer.slot
                    removeShadow(style, slot)
                    addRaster(style, shadowSource(slot), step.layer.template, mapping)
                    val layer =
                        RasterLayer(shadowLayer(slot), shadowSource(slot)).withProperties(
                            PropertyFactory.rasterFadeDuration(0f),
                            PropertyFactory.rasterOpacity(if (step.faint) FAINT_OPACITY else 1f),
                        )
                    // Right above the shadow drawn, which it replaces once loaded.
                    val other = shadowLayer(1 - slot)
                    if (style.getLayer(other) != null) style.addLayerAbove(layer, other) else below(style, layer)
                }
            }
        }
    }

    private fun shadowLayer(slot: Int): String = if (slot == 0) SHADOW_LAYER else SHADOW_LAYER_B

    private fun shadowSource(slot: Int): String = if (slot == 0) SHADOW_SOURCE else SHADOW_SOURCE_B

    private fun removeShadow(
        style: Style,
        slot: Int,
    ) {
        style.removeLayer(shadowLayer(slot))
        style.removeSource(shadowSource(slot))
    }

    private fun raster(
        style: Style,
        layerId: String,
        sourceId: String,
        template: String?,
        mapping: ZoomMapping,
    ) {
        style.removeLayer(layerId)
        style.removeSource(sourceId)
        if (template == null) return
        addRaster(style, sourceId, template, mapping)
        below(style, RasterLayer(layerId, sourceId).withProperties(PropertyFactory.rasterFadeDuration(0f)))
    }

    private fun addRaster(
        style: Style,
        sourceId: String,
        template: String,
        mapping: ZoomMapping,
    ) {
        val tileSet = TileSet(TILEJSON_VERSION, template)
        tileSet.setMinZoom(MIN_ZOOM)
        tileSet.setMaxZoom(MAX_ZOOM)
        style.addSource(RasterSource(sourceId, tileSet, mapping.declaredTileSize(TILE_PIXELS)))
    }

    private fun marks(
        style: Style,
        geoJson: String?,
        radiusGeoJson: String?,
    ) {
        // Each piece is checked on its own: one missing (a style rebuilt, a call that failed half way) is added again.
        images(style)
        if (style.getSource(MARKS_SOURCE) == null) style.addSource(GeoJsonSource(MARKS_SOURCE, EMPTY))
        if (style.getSource(RADIUS_SOURCE) == null) style.addSource(GeoJsonSource(RADIUS_SOURCE, EMPTY))
        val kind = Expression.get("kind")
        top(
            style,
            LineLayer(CIRCLE_LAYER, RADIUS_SOURCE).withProperties(
                PropertyFactory.lineColor("#16303F"),
                PropertyFactory.lineWidth(2f),
                PropertyFactory.lineDasharray(arrayOf(3f, 2f)),
            ),
        )
        top(
            style,
            LineLayer(LINE_LAYER, MARKS_SOURCE)
                .withProperties(
                    PropertyFactory.lineColor(TEAL),
                    PropertyFactory.lineWidth(4f),
                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                ).withFilter(Expression.eq(kind, Expression.literal("ab"))),
        )
        // After the obstacle (aperçu 14): red, dashes of 6 and gaps of 5 px at a width of 4.
        top(
            style,
            LineLayer(HIDDEN_LAYER, MARKS_SOURCE)
                .withProperties(
                    PropertyFactory.lineColor(HIDDEN_RED),
                    PropertyFactory.lineWidth(4f),
                    PropertyFactory.lineDasharray(arrayOf(1.5f, 1.25f)),
                ).withFilter(Expression.eq(kind, Expression.literal("ab-hidden"))),
        )
        // The image named by the feature, as the members of the group (ShareLayers); the pin stands on its tip.
        top(
            style,
            SymbolLayer(POINT_LAYER, MARKS_SOURCE)
                .withProperties(
                    PropertyFactory.iconImage(Expression.get("img")),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true),
                    PropertyFactory.iconAnchor(Property.ICON_ANCHOR_CENTER),
                ).withFilter(Expression.all(Expression.has("img"), Expression.neq(kind, Expression.literal("pin")))),
        )
        top(
            style,
            SymbolLayer(PIN_LAYER, MARKS_SOURCE)
                .withProperties(
                    PropertyFactory.iconImage(Expression.get("img")),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true),
                    PropertyFactory.iconAnchor(Property.ICON_ANCHOR_BOTTOM),
                ).withFilter(Expression.all(Expression.has("img"), Expression.eq(kind, Expression.literal("pin")))),
        )
        style.getSourceAs<GeoJsonSource>(MARKS_SOURCE)?.setGeoJson(geoJson ?: EMPTY)
        style.getSourceAs<GeoJsonSource>(RADIUS_SOURCE)?.setGeoJson(radiusGeoJson ?: EMPTY)
    }

    /**
     * [layer] on top of the map when the style does not have it. Never removed and added again: a symbol layer added
     * anew fades in from transparent (essai du 2026-12-13: the eye seen almost transparent).
     */
    private fun top(
        style: Style,
        layer: Layer,
    ) {
        if (style.getLayer(layer.id) == null) style.addLayer(layer)
    }

    /** Above the maps and their coverage, under the tracks: the shadow, then the visible, then the night. */
    private fun below(
        style: Style,
        layer: Layer,
    ) {
        val over =
            when (layer.id) {
                SHADOW_LAYER, SHADOW_LAYER_B -> listOf(VIEW_LAYER, NIGHT_LAYER, TrackOverlay.CASING_LAYER)
                VIEW_LAYER -> listOf(NIGHT_LAYER, TrackOverlay.CASING_LAYER)
                else -> listOf(TrackOverlay.CASING_LAYER)
            }
        val target = over.firstOrNull { style.getLayer(it) != null }
        if (target != null) style.addLayerBelow(layer, target) else style.addLayer(layer)
    }

    private fun images(style: Style) {
        val density = Resources.getSystem().displayMetrics.density
        if (style.getImage(PIN_IMAGE) == null) style.addImage(PIN_IMAGE, pin(density))
        if (style.getImage(EYE_IMAGE) == null) style.addImage(EYE_IMAGE, disc(density, null))
        if (style.getImage(A_IMAGE) == null) style.addImage(A_IMAGE, disc(density, "A"))
        if (style.getImage(B_IMAGE) == null) style.addImage(B_IMAGE, disc(density, "B"))
        if (style.getImage(OBSTACLE_IMAGE) == null) style.addImage(OBSTACLE_IMAGE, obstacle(density))
    }

    /** The red pin of the point of the sheet (aperçu 9), its tip at the bottom. */
    private fun pin(density: Float): Bitmap {
        val w = (30 * density).roundToInt()
        val h = (40 * density).roundToInt()
        val bitmap = createBitmap(w, h)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val r = w / 2f
        val path =
            Path().apply {
                addArc(RectF(0f, 0f, w.toFloat(), w.toFloat()), 140f, 260f)
                lineTo(r, h.toFloat())
                close()
            }
        paint.color = WHITE
        canvas.drawPath(path, paint)
        val inset = 2.5f * density
        val inner =
            Path().apply {
                addArc(RectF(inset, inset, w - inset, w - inset), 140f, 260f)
                lineTo(r, h - inset * 1.6f)
                close()
            }
        paint.color = PIN_RED
        canvas.drawPath(inner, paint)
        paint.color = WHITE
        canvas.drawCircle(r, r, 5f * density, paint)
        return bitmap
    }

    /** The obstacle of the line of sight (aperçu 14): a red-orange head on a short stem, its foot at the centre. */
    private fun obstacle(density: Float): Bitmap {
        val w = (14 * density).roundToInt()
        val h = (36 * density).roundToInt()
        val bitmap = createBitmap(w, h)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val r = w / 2f
        paint.color = OBSTACLE_RED
        paint.strokeWidth = 2.5f * density
        canvas.drawLine(r, r, r, h / 2f, paint)
        paint.color = WHITE
        canvas.drawCircle(r, r, r, paint)
        paint.color = OBSTACLE_RED
        canvas.drawCircle(r, r, r - 1.5f * density, paint)
        return bitmap
    }

    /** The round marks of the eye (aperçu 11) and of A and B (aperçu 14): navy, a white ring, a white sign. */
    private fun disc(
        density: Float,
        letter: String?,
    ): Bitmap {
        val size = (30 * density).roundToInt()
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val r = size / 2f
        paint.color = WHITE
        canvas.drawCircle(r, r, r, paint)
        paint.color = NAVY
        canvas.drawCircle(r, r, r - 2.5f * density, paint)
        paint.color = WHITE
        if (letter != null) {
            paint.textSize = 15f * density
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(letter, r, r - (paint.descent() + paint.ascent()) / 2, paint)
        } else {
            // An eye: an almond and its pupil.
            val e = 7.5f * density
            val almond =
                Path().apply {
                    moveTo(r - e, r)
                    quadTo(r, r - e * 1.1f, r + e, r)
                    quadTo(r, r + e * 1.1f, r - e, r)
                    close()
                }
            canvas.drawPath(almond, paint)
            paint.color = NAVY
            canvas.drawCircle(r, r, 3f * density, paint)
            paint.color = WHITE
            canvas.drawCircle(r, r, 1.3f * density, paint)
        }
        return bitmap
    }
}
