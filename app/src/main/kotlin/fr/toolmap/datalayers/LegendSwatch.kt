package fr.toolmap.datalayers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.dp

/**
 * What a square of the legend shows (spec § 3.6): the colour a data layer gives a white map, the same in both themes,
 * with its pattern (hatching, dots, dashed edge).
 */
sealed interface Swatch {
    /** A plain colour (the classes of the network). */
    data class Solid(
        val fill: Color,
    ) : Swatch

    /** A colour hatched at 45° (« aucun » réseau: the « Interdit » pattern of the sketches). */
    data class Hatched(
        val fill: Color,
        val line: Color,
    ) : Swatch

    /** A zone in force: pale green, green dots, a green edge (the « À préserver » pattern). */
    data object Dots : Swatch

    /** A zone of another season: a grey dashed edge, no fill. */
    data object Dashed : Swatch

    /** A regulated zone: violet hatching and edge. */
    data object Rule : Swatch
}

/** Colours of the squares of the legend (spec § 3.6, § 4.7, § 5.2; aperçu 15-legende). */
object SwatchColors {
    val NETWORK_GOOD = Color(0xFFBDD9FA)
    val NETWORK_MEDIUM = Color(0xFFD6EAFC)
    val NETWORK_WEAK = Color(0xFFEBF5FE)
    val NETWORK_NONE = Color(0xFFFCEBEB)
    val NETWORK_NONE_HATCH = Color(0xFFEA6161)
    val QUIET_FILL = Color(0x2943A047)
    val QUIET_DOT = Color(0xFF43A047)
    val QUIET_EDGE = Color(0xFF2E7D32)
    val QUIET_OFF = Color(0xFF6B7478)
    val RULE_FILL = Color(0x128E24AA)
    val RULE_HATCH = Color(0xBF8E24AA)
    val RULE_EDGE = Color(0xFF8E24AA)

    /** The shadow of the relief, `#23395B` at 46 %, and the sun ahead, `#F5B041` at 60 %, on white (relief § 13). */
    val SUN_SHADOW = Color(0xFF9AA4B4)
    val SUN_AHEAD = Color(0xFFF9D08D)

    /** The slopes without a valid bulletin, grey `#6B737A` at 42 %, on white (slope spec § 5.12). */
    val RISK_GREY = Color(0xFFC1C4C7)
}

/** One square of the legend, 16 dp with 4 dp corners; [dark] only lightens its thin edge. */
@Composable
fun LegendSwatch(
    swatch: Swatch,
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(SIDE)) {
        val radius = CornerRadius(CORNER.toPx())
        val shape =
            Path().apply {
                addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, radius))
            }
        when (swatch) {
            is Swatch.Solid -> {
                drawRoundRect(swatch.fill, cornerRadius = radius)
                edge(radius, dark)
            }

            is Swatch.Hatched -> {
                drawRoundRect(swatch.fill, cornerRadius = radius)
                clipPath(shape) { hatch(swatch.line, gap = 4.5.dp.toPx(), width = 1.2.dp.toPx()) }
                edge(radius, dark)
            }

            Swatch.Dots -> {
                drawRoundRect(SwatchColors.QUIET_FILL, cornerRadius = radius)
                val step = 6.dp.toPx()
                val r = 1.6.dp.toPx()
                var y = step / 2
                while (y < size.height) {
                    var x = step / 2
                    while (x < size.width) {
                        drawCircle(SwatchColors.QUIET_DOT, r, Offset(x, y))
                        x += step
                    }
                    y += step
                }
                border(SwatchColors.QUIET_EDGE, radius)
            }

            Swatch.Dashed -> {
                val w = 1.5.dp.toPx()
                drawRoundRect(
                    SwatchColors.QUIET_OFF,
                    topLeft = Offset(w / 2, w / 2),
                    size = Size(size.width - w, size.height - w),
                    cornerRadius = radius,
                    style =
                        Stroke(
                            width = w,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.dp.toPx())),
                        ),
                )
            }

            Swatch.Rule -> {
                drawRoundRect(SwatchColors.RULE_FILL, cornerRadius = radius)
                clipPath(shape) { hatch(SwatchColors.RULE_HATCH, gap = 3.dp.toPx(), width = 1.dp.toPx()) }
                border(SwatchColors.RULE_EDGE, radius)
            }
        }
    }
}

private val SIDE = 16.dp
private val CORNER = 4.dp

/** A thin edge, so that the palest colours show on the panel. */
private fun DrawScope.edge(
    radius: CornerRadius,
    dark: Boolean,
) {
    val w = 1.dp.toPx()
    drawRoundRect(
        if (dark) Color(0x4DFFFFFF) else Color(0x29000000),
        topLeft = Offset(w / 2, w / 2),
        size = Size(size.width - w, size.height - w),
        cornerRadius = radius,
        style = Stroke(width = w),
    )
}

private fun DrawScope.border(
    color: Color,
    radius: CornerRadius,
) {
    val w = 1.5.dp.toPx()
    drawRoundRect(
        color,
        topLeft = Offset(w / 2, w / 2),
        size = Size(size.width - w, size.height - w),
        cornerRadius = radius,
        style = Stroke(width = w),
    )
}

/** Lines at 45°, from bottom left to top right, [gap] apart. */
private fun DrawScope.hatch(
    color: Color,
    gap: Float,
    width: Float,
) {
    var c = -size.height
    while (c < size.width + size.height) {
        drawLine(color, Offset(c, size.height), Offset(c + size.height, 0f), strokeWidth = width)
        c += gap
    }
}
