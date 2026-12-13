package fr.toolmap.map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.graphics.createBitmap
import fr.toolmap.core.avalanche.MassifLabels
import fr.toolmap.core.terrain.RiskStyle
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource

/**
 * The number of each massif below the risk layer's pixel zoom (P41.1.7.4.2, aperçu `10-massifs`): a square of 24 dp
 * with corners of 6 dp in the colour of its level (scale B), a thin dark edge and a light shadow, its digit in bold
 * 14 sp, #122027 or white where #122027 does not reach 4.5:1 (spec § 5.10). Where they go: [MassifLabels].
 */
object RiskLabelLayers {
    private const val SOURCE = "tm-r-risk-labels"
    internal const val LAYER = "tm-r-risk-labels-layer"
    private const val IMAGE_PREFIX = "tm-r-risk-"
    private const val SIDE_DP = 24f
    private const val CORNER_DP = 6f
    private const val EDGE_DP = 1f
    private const val SHADOW_DP = 2f
    private const val SHADOW_DY_DP = 1f
    private const val TEXT_SP = 14f
    private const val EDGE_COLOR = 0x47000000 // black at 28 %
    private const val SHADOW_COLOR = 0x4D000000 // black at 30 %
    private const val INK = 0xFF122027.toInt()

    /** Level 4 and 5 of scale B: #122027 makes 3.27:1 and less there, white 5.09:1 and 12.45:1 (§ 5.10). */
    private const val FIRST_WHITE_LEVEL = 4

    fun install(
        style: Style,
        density: Float,
    ) {
        if (style.getSource(SOURCE) != null) return
        for (level in 1..MAX_LEVEL) style.addImage("$IMAGE_PREFIX$level", badge(level, density))
        style.addSource(GeoJsonSource(SOURCE, MassifLabels.EMPTY_GEOJSON))
        style.addLayer(
            SymbolLayer(LAYER, SOURCE).withProperties(
                PropertyFactory.iconImage(
                    Expression.concat(Expression.literal(IMAGE_PREFIX), Expression.toString(Expression.get("level"))),
                ),
                // Placed apart by MassifLabels (30 dp at least between two numbers): never hidden, never hiding.
                PropertyFactory.iconAllowOverlap(true),
                PropertyFactory.iconIgnorePlacement(true),
            ),
        )
    }

    fun show(
        style: Style,
        geoJson: String,
    ) {
        style.getSourceAs<GeoJsonSource>(SOURCE)?.setGeoJson(geoJson)
    }

    /** The square of [level], with room around it for its shadow. */
    internal fun badge(
        level: Int,
        density: Float,
    ): Bitmap {
        val side = SIDE_DP * density
        val margin = (SHADOW_DP + SHADOW_DY_DP) * density
        val size = Math.round(side + 2 * margin)
        val bitmap = createBitmap(size, size)
        val canvas = Canvas(bitmap)
        val box = RectF(margin, margin, margin + side, margin + side)
        val corner = CORNER_DP * density
        val fill =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK or RiskStyle.B.colors[level]
                setShadowLayer(SHADOW_DP * density, 0f, SHADOW_DY_DP * density, SHADOW_COLOR)
            }
        canvas.drawRoundRect(box, corner, corner, fill)
        // The edge inside the square, as the inset shadow of the aperçu.
        val edge = EDGE_DP * density
        val inner = RectF(box.left + edge / 2, box.top + edge / 2, box.right - edge / 2, box.bottom - edge / 2)
        val line =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = edge
                color = EDGE_COLOR
            }
        canvas.drawRoundRect(inner, corner - edge / 2, corner - edge / 2, line)
        val text =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = TEXT_SP * density
                textAlign = Paint.Align.CENTER
                color = if (level >= FIRST_WHITE_LEVEL) Color.WHITE else INK
            }
        val baseline = box.centerY() - (text.descent() + text.ascent()) / 2
        canvas.drawText(level.toString(), box.centerX(), baseline, text)
        return bitmap
    }

    private const val MAX_LEVEL = 5
}
