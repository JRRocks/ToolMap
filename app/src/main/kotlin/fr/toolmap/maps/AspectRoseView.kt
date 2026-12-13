package fr.toolmap.maps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.core.geo.Navigation
import fr.toolmap.core.terrain.AspectRose
import fr.toolmap.ui.theme.toolMap
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.sin

private val ROSE_SIZE = 92.dp
private const val HOLE = 0.3f
private const val SECTOR_DEGREES = 360f / AspectRose.SECTORS

/**
 * The rose of the aspect condition (P41.1, preview `02-A-panneau`, letters of preview `18`): 8 sectors from N clockwise,
 * a lit sector is drawn (petrol, white letter), an unlit one is not (pale, dark letter); a touch on a sector swaps it.
 * [centre] (sector index, -1 when unknown or flat) is outlined in the brown of the centre marks.
 */
@Composable
fun AspectRoseView(
    aspects: Int,
    centre: Int,
    stateText: String,
    onToggle: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val lit = colors.primary
    val onLit = colors.onPrimary
    val unlit = colors.surfaceVariant
    val onUnlit = colors.onSurfaceVariant
    // The gaps between sectors and the hole take the colour of the panel under the rose.
    val gap = MaterialTheme.toolMap.panel
    val outline = colors.tertiary
    val measurer = rememberTextMeasurer()
    val latestToggle by rememberUpdatedState(onToggle)
    val description = stringResource(R.string.cond_aspect_rose)
    val actions =
        Navigation.POINTS.mapIndexed { index, letter ->
            val label =
                if (AspectRose.isLit(aspects, index)) {
                    stringResource(R.string.cond_aspect_on, letter)
                } else {
                    stringResource(R.string.cond_aspect_off, letter)
                }
            CustomAccessibilityAction(label) {
                latestToggle(index)
                true
            }
        }
    Canvas(
        modifier
            .size(ROSE_SIZE)
            .semantics {
                contentDescription = description
                stateDescription = stateText
                customActions = actions
            }.pointerInput(Unit) {
                detectTapGestures { tap ->
                    val radius = size.width / 2f
                    val dx = tap.x - radius
                    val dy = tap.y - radius
                    if (hypot(dx, dy) < radius * HOLE * 0.6f) return@detectTapGestures
                    // Angle from north, clockwise.
                    val degrees = (Math.toDegrees(atan2(dx, -dy).toDouble()) + 360.0) % 360.0
                    val index = floor((degrees + SECTOR_DEGREES / 2) / SECTOR_DEGREES).toInt() % AspectRose.SECTORS
                    latestToggle(index)
                }
            },
    ) {
        val radius = size.minDimension / 2f
        val hole = radius * HOLE
        val letterStyle = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        for (index in 0 until AspectRose.SECTORS) {
            val on = AspectRose.isLit(aspects, index)
            drawPath(sectorPath(index, radius, hole), if (on) lit else unlit)
            val angle = (index * SECTOR_DEGREES - 90f) * PI.toFloat() / 180f
            val at = (radius + hole) / 2f + radius * 0.04f
            val layout =
                measurer.measure(
                    Navigation.POINTS[index],
                    letterStyle.copy(color = if (on) onLit else onUnlit),
                )
            drawText(
                layout,
                topLeft =
                    Offset(
                        center.x + at * cos(angle) - layout.size.width / 2f,
                        center.y + at * sin(angle) - layout.size.height / 2f,
                    ),
            )
        }
        // The thin gaps between sectors, then the hole.
        for (index in 0 until AspectRose.SECTORS) {
            val angle = ((index + 0.5f) * SECTOR_DEGREES - 90f) * PI.toFloat() / 180f
            drawLine(
                gap,
                Offset(center.x + hole * cos(angle), center.y + hole * sin(angle)),
                Offset(center.x + radius * cos(angle), center.y + radius * sin(angle)),
                strokeWidth = 1.5.dp.toPx(),
            )
        }
        drawCircle(gap, hole)
        if (centre in 0 until AspectRose.SECTORS) {
            drawPath(sectorPath(centre, radius - 1.dp.toPx(), hole + 1.dp.toPx()), outline, style = Stroke(2.dp.toPx()))
        }
    }
}

/** The ring sector [index] (0 = N, clockwise) between [hole] and [radius] around the centre of the canvas. */
private fun DrawScope.sectorPath(
    index: Int,
    radius: Float,
    hole: Float,
): Path {
    val start = index * SECTOR_DEGREES - SECTOR_DEGREES / 2 - 90f
    val outer = Size(radius * 2, radius * 2)
    val inner = Size(hole * 2, hole * 2)
    return Path().apply {
        arcTo(
            Rect(center - Offset(radius, radius), outer),
            start,
            SECTOR_DEGREES,
            forceMoveTo = true,
        )
        arcTo(Rect(center - Offset(hole, hole), inner), start + SECTOR_DEGREES, -SECTOR_DEGREES, forceMoveTo = false)
        close()
    }
}
