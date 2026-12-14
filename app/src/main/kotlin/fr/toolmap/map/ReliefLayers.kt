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
import fr.toolmap.data.text.GlyphInterceptor
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.BackgroundLayer
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.Layer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.PropertyValue
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.layers.TransitionOptions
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
    /** The circle of the radius, on a source of its own (a filter on it matched nothing in MapLibre, CI 2026-12-13). */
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
    private const val VIEW_LAYER = "tm-relief-view-layer"
    private const val NIGHT_LAYER = "tm-relief-night"
    private const val CIRCLE_LAYER = "tm-relief-circle"
    private const val LINE_LAYER = "tm-relief-line"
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
    private const val PIN_RED = 0xFFD23F31.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()
    private const val OBSTACLE_RED = 0xFFD2643C.toInt()

    /** Testing tools only (`ReliefMarksCheck`): how many times the marks were given to MapLibre. */
    @Volatile
    var marksSet = 0
        private set

    /** Shows [overlay]; [previous] is what the style already has, `null` for a new style (everything is rebuilt). */
    fun show(
        style: Style,
        overlay: ReliefOverlay,
        previous: ReliefOverlay?,
        mapping: ZoomMapping,
    ) {
        val rebuild = previous == null
        if (rebuild || overlay.shadowTemplate != previous.shadowTemplate) {
            raster(style, SHADOW_LAYER, SHADOW_SOURCE, overlay.shadowTemplate, mapping)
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
        val tileSet = TileSet(TILEJSON_VERSION, template)
        tileSet.setMinZoom(MIN_ZOOM)
        tileSet.setMaxZoom(MAX_ZOOM)
        style.addSource(RasterSource(sourceId, tileSet, mapping.declaredTileSize(TILE_PIXELS)))
        below(style, RasterLayer(layerId, sourceId).withProperties(PropertyFactory.rasterFadeDuration(0f)))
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
            // No filter: on the marks' source, a filter on the circle (its kind, its geometry type) matched nothing in
            // MapLibre on the emulator of the CI, while an unfiltered line drew it (ReliefMarksCheck, 2026-12-13).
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
        marksSet++
        style.getSourceAs<GeoJsonSource>(MARKS_SOURCE)?.setGeoJson(geoJson ?: EMPTY)
        style.getSourceAs<GeoJsonSource>(RADIUS_SOURCE)?.setGeoJson(radiusGeoJson ?: EMPTY)
    }

    /**
     * Testing tools only (`ReliefMarksCheck`): the same marks drawn other ways, each in a colour of its own, to tell
     * which way MapLibre really draws (essai du 2026-12-14: the A–B line seen, no icon and no dashed circle in the
     * pixels of the map). Name of each probe to its colour; [remove] takes them away.
     */
    val PROBES =
        linkedMapOf(
            "circle-layer" to 0xFF00FF,
            "icon" to 0x00FFFF,
            "icon-sdf" to 0xFFFF00,
            "text" to 0xFF8000,
            "dashed" to 0x00FF00,
        )

    fun probes(
        style: Style,
        remove: Boolean,
    ) {
        for (name in PROBES.keys) {
            style.removeLayer("tm-relief-probe-$name")
            style.removeImage("tm-relief-probe-$name")
        }
        if (remove) return
        val hasImg = Expression.has("img")

        fun hex(name: String) = "#%06X".format(PROBES.getValue(name))

        fun image(
            name: String,
            sdf: Boolean,
        ): String {
            val id = "tm-relief-probe-$name"
            val colour = if (sdf) 0xFFFFFF else PROBES.getValue(name)
            style.addImage(id, createBitmap(16, 16).apply { eraseColor(0xFF000000.toInt() or colour) }, sdf)
            return id
        }

        fun symbol(
            name: String,
            vararg properties: PropertyValue<*>,
        ) = SymbolLayer("tm-relief-probe-$name", MARKS_SOURCE)
            .withProperties(
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
                PropertyFactory.textAllowOverlap(true),
                PropertyFactory.textIgnorePlacement(true),
                *properties,
            ).withFilter(hasImg)
        style.addLayer(
            CircleLayer("tm-relief-probe-circle-layer", MARKS_SOURCE)
                .withProperties(PropertyFactory.circleRadius(6f), PropertyFactory.circleColor(hex("circle-layer")))
                .withFilter(hasImg),
        )
        style.addLayer(
            symbol(
                "icon",
                PropertyFactory.iconImage(image("icon", false)),
                PropertyFactory.iconOffset(arrayOf(-20f, 0f)),
            ),
        )
        style.addLayer(
            symbol(
                "icon-sdf",
                PropertyFactory.iconImage(image("icon-sdf", true)),
                PropertyFactory.iconColor(hex("icon-sdf")),
                PropertyFactory.iconOffset(arrayOf(20f, 0f)),
            ),
        )
        style.addLayer(
            symbol(
                "text",
                PropertyFactory.textField("WWW"),
                PropertyFactory.textFont(arrayOf(GlyphInterceptor.FONT)),
                PropertyFactory.textSize(24f),
                PropertyFactory.textColor(hex("text")),
                PropertyFactory.textOffset(arrayOf(0f, 2f)),
            ),
        )
        style.addLayer(
            LineLayer("tm-relief-probe-dashed", RADIUS_SOURCE).withProperties(
                PropertyFactory.lineColor(hex("dashed")),
                PropertyFactory.lineWidth(4f),
                PropertyFactory.lineOffset(-6f),
                PropertyFactory.lineDasharray(arrayOf(3f, 2f)),
            ),
        )
    }

    /** Testing tools only (`ReliefMarksCheck`): no fading in of the symbols, to see whether a fade never ends. */
    fun noFade(style: Style) {
        style.transition = TransitionOptions(0, 0, false)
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
                SHADOW_LAYER -> listOf(VIEW_LAYER, NIGHT_LAYER, TrackOverlay.CASING_LAYER)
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
