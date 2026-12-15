package fr.toolmap.map

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import fr.toolmap.core.geo.FoundPosition
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import java.util.Locale

/**
 * The provisional marker of a received position (P41.10, docs/specs/sans-reseau.md § 2.3): a teal disc ringed with
 * white in a light halo, not yet a waypoint; numbered like the list when the text has several positions. While they
 * show, the map under them is dimmed as by the scrim of the sheet, which has none: a scrim would dim them too, and the
 * previews (`img/a4-3a.png`, `img/a4-4a.png`) draw them bright over the dimmed map.
 */
object ReceivedLayers {
    private const val SOURCE = "tm-r-points"
    private const val DIM_SOURCE = "tm-r-dim"
    private const val DIM_LAYER = "tm-r-dim"
    private const val WORLD =
        """{"type":"Feature","geometry":{"type":"Polygon","coordinates":""" +
            """[[[-180,-85],[180,-85],[180,85],[-180,85],[-180,-85]]]},"properties":{}}"""

    /** The scrim of Material 3: black at 32 %. */
    private const val DIM_OPACITY = 0.32f
    private const val HALO_LAYER = "tm-r-halo"
    private const val DISC_LAYER = "tm-r-disc"
    private const val DOT_LAYER = "tm-r-dot"
    private const val NUMBER_LAYER = "tm-r-number"
    private const val EMPTY = """{"type":"FeatureCollection","features":[]}"""
    private const val TEAL = "#168f8b"

    /** The numbered markers by day, as the discs of the list (q-contraste-turquoise, B: 5.16:1 with white). */
    private const val STRONG_TEAL = "#107a76"
    private const val HALO_RADIUS = 24f
    private const val NUMBERED_HALO_RADIUS = 21f
    private const val HALO_OPACITY = 0.35f
    private const val DISC_RADIUS = 13f
    private const val NUMBERED_RADIUS = 15f
    private const val RING_WIDTH = 3f
    private const val DOT_RADIUS = 5f
    private const val DOT_RING = 2.5f
    private const val NUMBER_SIZE = 15f
    private const val IMAGE_PREFIX = "tm-r-n"

    fun install(style: Style) {
        if (style.getSource(SOURCE) != null) return
        style.addSource(GeoJsonSource(SOURCE, EMPTY))
        style.addSource(GeoJsonSource(DIM_SOURCE, WORLD))
        style.addLayer(
            FillLayer(DIM_LAYER, DIM_SOURCE).withProperties(
                PropertyFactory.fillColor("#000000"),
                PropertyFactory.fillOpacity(DIM_OPACITY),
                PropertyFactory.visibility(Property.NONE),
            ),
        )
        val numbered = Expression.neq(Expression.get("n"), Expression.literal(""))
        // A wide halo around a single position (a4-3a), a thin glow just outside the ring of a numbered one (a4-4a).
        style.addLayer(
            CircleLayer(HALO_LAYER, SOURCE).withProperties(
                PropertyFactory.circleRadius(
                    Expression.switchCase(
                        numbered,
                        Expression.literal(NUMBERED_HALO_RADIUS),
                        Expression.literal(HALO_RADIUS),
                    ),
                ),
                PropertyFactory.circleColor("#ffffff"),
                PropertyFactory.circleOpacity(HALO_OPACITY),
            ),
        )
        style.addLayer(
            CircleLayer(DISC_LAYER, SOURCE).withProperties(
                PropertyFactory.circleRadius(
                    Expression.switchCase(
                        numbered,
                        Expression.literal(NUMBERED_RADIUS),
                        Expression.literal(DISC_RADIUS),
                    ),
                ),
                PropertyFactory.circleColor(TEAL),
                PropertyFactory.circleStrokeColor("#ffffff"),
                PropertyFactory.circleStrokeWidth(RING_WIDTH),
            ).withFilter(Expression.not(numbered)),
        )
        // A single position: a white ring around a teal centre, as in the preview a4-3a.
        style.addLayer(
            CircleLayer(DOT_LAYER, SOURCE)
                .withProperties(
                    PropertyFactory.circleRadius(DOT_RADIUS),
                    PropertyFactory.circleColor(TEAL),
                    PropertyFactory.circleStrokeColor("#ffffff"),
                    PropertyFactory.circleStrokeWidth(DOT_RING),
                ).withFilter(Expression.not(numbered)),
        )
        // Several positions: a picture per number (teal disc, white ring, white figure), drawn by Android rather than
        // by the glyphs of the map style, so that the figure always shows (a4-4a).
        style.addLayer(
            SymbolLayer(NUMBER_LAYER, SOURCE)
                .withProperties(
                    PropertyFactory.iconImage(Expression.concat(Expression.literal(IMAGE_PREFIX), Expression.get("n"))),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true),
                ).withFilter(numbered),
        )
    }

    /** The colour the pictures of the numbers were drawn in. */
    private var imagesTeal: String? = null

    fun show(
        style: Style,
        geoJson: String,
        strong: Boolean = false,
    ) {
        val count = Regex("\"n\":\"(\\d+)\"").findAll(geoJson).count()
        val teal = if (strong) STRONG_TEAL else TEAL
        // A theme changed since: the pictures are drawn again in its teal (same name, so the layer keeps them).
        val redraw = teal != imagesTeal
        imagesTeal = teal
        for (n in 1..count) {
            if (redraw ||
                style.getImage("$IMAGE_PREFIX$n") == null
            ) {
                style.addImage("$IMAGE_PREFIX$n", numbered(n, strong))
            }
        }
        style.getSourceAs<GeoJsonSource>(SOURCE)?.setGeoJson(geoJson)
        val shown = "\"Feature\"" in geoJson
        style.getLayer(
            DIM_LAYER,
        )?.setProperties(PropertyFactory.visibility(if (shown) Property.VISIBLE else Property.NONE))
    }

    /** The marker of position [n] of a list, at the density of the screen. */
    internal fun numbered(
        n: Int,
        strong: Boolean,
    ): Bitmap {
        val teal = if (strong) STRONG_TEAL else TEAL
        val density = Resources.getSystem().displayMetrics.density
        val radius = NUMBERED_RADIUS * density
        val ring = RING_WIDTH * density
        val side = ((radius + ring) * 2).toInt() + 2
        val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val c = side / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = Color.WHITE
        canvas.drawCircle(c, c, radius + ring, paint)
        paint.color = Color.parseColor(teal)
        canvas.drawCircle(c, c, radius, paint)
        paint.color = Color.WHITE
        paint.textSize = NUMBER_SIZE * density
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(n.toString(), c, c - (paint.descent() + paint.ascent()) / 2, paint)
        return bitmap
    }

    /** The points as GeoJSON: numbered from 1 when there are several, unnumbered when alone. */
    fun geoJson(positions: List<FoundPosition>): String {
        val numbered = positions.size > 1
        return positions
            .mapIndexed { i, p ->
                val n = if (numbered) (i + 1).toString() else ""
                String.format(
                    Locale.ROOT,
                    """{"type":"Feature","geometry":{"type":"Point","coordinates":[%.7f,%.7f]},"properties":{"n":"%s"}}""",
                    p.lon,
                    p.lat,
                    n,
                )
            }.joinToString(",", prefix = """{"type":"FeatureCollection","features":[""", postfix = "]}")
    }
}
