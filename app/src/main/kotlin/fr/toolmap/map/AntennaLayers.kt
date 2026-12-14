package fr.toolmap.map

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import androidx.core.graphics.PathParser
import androidx.core.graphics.createBitmap
import fr.toolmap.datalayers.DataLayerIcons
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import kotlin.math.roundToInt

/**
 * The antennas of the « Réseau mobile » layer (P41.12.5, spec § 4.7, aperçu 06-fiche-antenne): from zoom 13, one small
 * pylon per support, on a turquoise disc when it carries the operator drawn, on a grey one otherwise. The points come
 * from [fr.toolmap.core.network.AntennaSummary.geoJson]; a tap opens the sheet of the support (property `id`).
 */
object AntennaLayers {
    private const val SOURCE = "tm-antennas"
    const val LAYER = "tm-antennas-layer"
    private const val ON_IMAGE = "tm-antenna-on"
    private const val OFF_IMAGE = "tm-antenna-off"
    private const val EMPTY = """{"type":"FeatureCollection","features":[]}"""
    const val MIN_ZOOM = 13f
    private const val DISC_DP = 26
    private const val GLYPH_DP = 16f
    private const val EDGE_DP = 1.5f
    private const val GRID = 24f
    const val TEAL = 0xFF14918C.toInt()
    private const val GREY = 0xFF8A9499.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()

    fun install(style: Style) {
        if (style.getSource(SOURCE) != null) return
        val density = Resources.getSystem().displayMetrics.density
        if (style.getImage(ON_IMAGE) == null) style.addImage(ON_IMAGE, disc(density, TEAL))
        if (style.getImage(OFF_IMAGE) == null) style.addImage(OFF_IMAGE, disc(density, GREY))
        style.addSource(GeoJsonSource(SOURCE, EMPTY))
        style.addLayer(
            SymbolLayer(LAYER, SOURCE)
                .withProperties(
                    PropertyFactory.iconImage(
                        Expression.switchCase(
                            Expression.get("on"),
                            Expression.literal(ON_IMAGE),
                            Expression.literal(OFF_IMAGE),
                        ),
                    ),
                    PropertyFactory.iconAllowOverlap(true),
                    PropertyFactory.iconIgnorePlacement(true),
                    // The supports of the operator drawn above the others.
                    PropertyFactory.symbolSortKey(
                        Expression.switchCase(Expression.get("on"), Expression.literal(1), Expression.literal(0)),
                    ),
                ).apply { minZoom = MIN_ZOOM },
        )
    }

    /** Shows the supports of [geoJson] (empty: none). */
    fun show(
        style: Style,
        geoJson: String,
    ) {
        style.getSourceAs<GeoJsonSource>(SOURCE)?.setGeoJson(geoJson)
    }

    private fun disc(
        density: Float,
        color: Int,
    ): Bitmap {
        val size = (DISC_DP * density).roundToInt()
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val r = size / 2f
        paint.color = WHITE
        canvas.drawCircle(r, r, r, paint)
        paint.color = color
        canvas.drawCircle(r, r, r - EDGE_DP * density, paint)
        val glyph = PathParser.createPathFromPathData(DataLayerIcons.ANTENNA_PATH)
        val scale = GLYPH_DP * density / GRID
        glyph.transform(
            Matrix().apply {
                setScale(scale, scale)
                postTranslate(r - GRID * scale / 2, r - GRID * scale / 2)
            },
        )
        paint.color = WHITE
        canvas.drawPath(glyph, paint)
        return bitmap
    }
}
