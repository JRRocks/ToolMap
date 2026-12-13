package fr.toolmap.map

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.graphics.PathParser
import androidx.core.graphics.createBitmap
import fr.toolmap.photos.PhotoIcons
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import java.util.Locale
import kotlin.math.abs

/**
 * The cone of a photo on the map (`docs/specs/waypoint-photos.md` § 8): a sector of its field of view, 64 dp long at
 * every zoom, of the colour of the waypoint's symbol, turned to its bearing with the map; from the place of the shot,
 * which a dashed line ties to the waypoint and a pastille marks beyond 30 m (Q6 A).
 *
 * This first part draws the cone of « Direction de la photo » (§ 5, P41.14.3), at every zoom: the tool, not the layer
 * of the cones of the waypoints.
 */
object PhotoConeLayers {
    private const val TOOL_SOURCE = "tm-photo-tool"
    private const val TOOL_LINE_LAYER = "tm-photo-tool-line"
    private const val TOOL_FILL_LAYER = "tm-photo-tool-fill"
    private const val TOOL_EDGE_LAYER = "tm-photo-tool-edge"
    private const val TOOL_ORIGIN_LAYER = "tm-photo-tool-origin"
    private const val EMPTY = """{"type":"FeatureCollection","features":[]}"""

    private const val FILL_IMAGE = "tm-photo-cone-fill-"
    private const val EDGE_IMAGE = "tm-photo-cone-edge-"
    private const val ORIGIN_IMAGE = "tm-photo-origin"

    /** The three prepared angles of view (§ 8): the nearest is drawn. */
    private val ANGLES = intArrayOf(40, 60, 80)

    private const val CONE_LENGTH_DP = 64f
    private const val EDGE_WIDTH_DP = 1.5f
    private const val ORIGIN_DP = 15f
    private const val ORIGIN_BORDER_DP = 1.5f
    private const val GLYPH_SHARE = 0.6f

    /** The photo shown: fill at 50 %, edge at 95 % (§ 8). */
    private const val FILL_OPACITY = 0.5f
    private const val EDGE_OPACITY = 0.95f
    private const val LINE_COLOR = "#1E2A30"
    private const val LINE_WIDTH = 2.5f
    private const val DASH_ON = 2f
    private const val DASH_OFF = 1.5f
    private const val PETROL = 0xFF163A4A.toInt()

    fun install(style: Style) {
        if (style.getSource(TOOL_SOURCE) != null) return
        val density = Resources.getSystem().displayMetrics.density
        for (angle in ANGLES) {
            style.addImage(FILL_IMAGE + angle, coneBitmap(angle, density, edge = false), true)
            style.addImage(EDGE_IMAGE + angle, coneBitmap(angle, density, edge = true), true)
        }
        style.addImage(ORIGIN_IMAGE, originBitmap(density))
        style.addSource(GeoJsonSource(TOOL_SOURCE, EMPTY))
        val isCone = Expression.eq(Expression.get("kind"), Expression.literal("cone"))
        // Under the waypoints (§ 8), the pastille of the place of the shot over them.
        val below = TrackOverlay.POINTS_SHADOW_LAYER.takeIf { style.getLayer(it) != null }
        val add = { layer: org.maplibre.android.style.layers.Layer ->
            if (below != null) style.addLayerBelow(layer, below) else style.addLayer(layer)
        }
        add(
            LineLayer(TOOL_LINE_LAYER, TOOL_SOURCE)
                .withFilter(Expression.eq(Expression.get("kind"), Expression.literal("line")))
                .withProperties(
                    PropertyFactory.lineColor(LINE_COLOR),
                    PropertyFactory.lineWidth(LINE_WIDTH),
                    PropertyFactory.lineDasharray(arrayOf(DASH_ON, DASH_OFF)),
                ),
        )
        for ((id, prefix, opacity) in listOf(
            Triple(TOOL_FILL_LAYER, FILL_IMAGE, FILL_OPACITY),
            Triple(TOOL_EDGE_LAYER, EDGE_IMAGE, EDGE_OPACITY),
        )) {
            add(
                SymbolLayer(id, TOOL_SOURCE)
                    .withFilter(isCone)
                    .withProperties(
                        PropertyFactory.iconImage(
                            Expression.concat(Expression.literal(prefix), Expression.get("angle")),
                        ),
                        PropertyFactory.iconRotate(Expression.get("bearing")),
                        PropertyFactory.iconColor(Expression.get("color")),
                        PropertyFactory.iconOpacity(opacity),
                        PropertyFactory.iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP),
                        PropertyFactory.iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_MAP),
                        PropertyFactory.iconAllowOverlap(true),
                        PropertyFactory.iconIgnorePlacement(true),
                    ),
            )
        }
        style.addLayer(
            SymbolLayer(TOOL_ORIGIN_LAYER, TOOL_SOURCE)
                .withFilter(Expression.eq(Expression.get("kind"), Expression.literal("origin")))
                .withProperties(
                    PropertyFactory.iconImage(ORIGIN_IMAGE),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true),
                ),
        )
    }

    /** The cone of « Direction de la photo », or nothing (`null`). */
    fun showTool(
        style: Style,
        cone: PhotoCone?,
    ) {
        style.getSourceAs<GeoJsonSource>(TOOL_SOURCE)?.setGeoJson(cone?.let(::geoJson) ?: EMPTY)
    }

    /** The GeoJSON of [cone]: the dashed line and the pastille beyond [PhotoCone.ORIGIN_SHOWN_METERS], the cone. */
    fun geoJson(cone: PhotoCone): String {
        val features = mutableListOf<String>()
        val origin = point(cone.originLat, cone.originLon)
        if (cone.originShown) {
            val waypoint = point(cone.waypointLat, cone.waypointLon)
            features +=
                """{"type":"Feature","properties":{"kind":"line"},""" +
                """"geometry":{"type":"LineString","coordinates":[$origin,$waypoint]}}"""
        }
        val color = String.format(Locale.ROOT, "#%06X", cone.colorArgb and 0xFFFFFF)
        features +=
            """{"type":"Feature","properties":{"kind":"cone","angle":"${nearestAngle(cone.fovDeg)}",""" +
            """"bearing":${fmt(cone.bearingDeg)},"color":"$color"},""" +
            """"geometry":{"type":"Point","coordinates":$origin}}"""
        if (cone.originShown) {
            features +=
                """{"type":"Feature","properties":{"kind":"origin"},""" +
                """"geometry":{"type":"Point","coordinates":$origin}}"""
        }
        return """{"type":"FeatureCollection","features":[${features.joinToString(",")}]}"""
    }

    /** The prepared angle nearest to [fovDeg]. */
    fun nearestAngle(fovDeg: Double): Int = ANGLES.minBy { abs(it - fovDeg) }

    private fun point(
        lat: Double,
        lon: Double,
    ) = "[${fmt(lon)},${fmt(lat)}]"

    private fun fmt(value: Double) = String.format(Locale.ROOT, "%.7f", value)

    /**
     * A sector of [angle] degrees pointing up, its apex at the centre of a square image, so that the icon turns about
     * the place of the shot: a white mask (SDF) that the layer paints in the waypoint's colour.
     */
    private fun coneBitmap(
        angle: Int,
        density: Float,
        edge: Boolean,
    ): Bitmap {
        val length = CONE_LENGTH_DP * density
        val size = (2 * length).toInt() + 2
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val c = size / 2f
        val oval = RectF(c - length, c - length, c + length, c + length)
        val paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                if (edge) {
                    style = Paint.Style.STROKE
                    strokeWidth = EDGE_WIDTH_DP * density
                    strokeJoin = Paint.Join.ROUND
                }
            }
        val inset = if (edge) EDGE_WIDTH_DP * density / 2 else 0f
        val drawn = RectF(oval.left + inset, oval.top + inset, oval.right - inset, oval.bottom - inset)
        // Android's angles go clockwise from the east: the sector is centred on −90°, the top.
        canvas.drawArc(drawn, -90f - angle / 2f, angle.toFloat(), true, paint)
        return bitmap
    }

    /** The pastille of the place of the shot: a petrol disc of 15 dp, a white edge, a white camera. */
    private fun originBitmap(density: Float): Bitmap {
        val size = (ORIGIN_DP * density).toInt()
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val r = size / 2f
        canvas.drawCircle(r, r, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        canvas.drawCircle(
            r,
            r,
            r - ORIGIN_BORDER_DP * density,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = PETROL },
        )
        val glyph = PathParser.createPathFromPathData(PhotoIcons.PHOTO_CAMERA_PATH)
        val scale = size * GLYPH_SHARE / GLYPH_VIEWPORT
        val offset = (size - GLYPH_VIEWPORT * scale) / 2f
        glyph.transform(
            Matrix().apply {
                setScale(scale, scale)
                postTranslate(offset, offset)
            },
        )
        canvas.drawPath(glyph, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        return bitmap
    }

    private const val GLYPH_VIEWPORT = 24f
}

/** What the cone of a photo needs on the map (§ 8). */
data class PhotoCone(
    val waypointLat: Double,
    val waypointLon: Double,
    val originLat: Double,
    val originLon: Double,
    val bearingDeg: Double,
    val fovDeg: Double,
    val colorArgb: Int,
    /** The place of the shot is more than [ORIGIN_SHOWN_METERS] from the waypoint: line and pastille (Q6 A). */
    val originShown: Boolean,
) {
    companion object {
        const val ORIGIN_SHOWN_METERS = 30.0
    }
}
