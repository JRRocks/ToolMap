package fr.toolmap.map

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import fr.toolmap.core.geo.FoundPosition

/**
 * The numbered markers of a text with several positions (`img/a4-4a.png`): a teal disc ringed with white and its white
 * figure, drawn over the map and projected at each camera move, as the figures of the grid. The halo stays on the map
 * ([ReceivedLayers]). Drawn here rather than by a symbol layer of MapLibre, which showed neither its figures nor its
 * pictures on the emulator of the workstation (2026-12-13).
 */
@Composable
internal fun ReceivedNumbers(
    controller: MapController,
    positions: List<FoundPosition>,
) {
    if (positions.size < 2 || !controller.isReady) return
    val camera = controller.liveCamera
    val density = LocalDensity.current.density
    val measurer = rememberTextMeasurer()
    val figures =
        remember(positions.size, measurer) {
            (1..positions.size).map {
                measurer.measure(
                    it.toString(),
                    TextStyle(color = Color.White, fontSize = FIGURE_SIZE, fontWeight = FontWeight.Bold),
                )
            }
        }
    val points = remember(camera, positions) { positions.map { controller.latLonToScreen(it.lat, it.lon) } }
    Canvas(Modifier.fillMaxSize()) {
        val radius = RADIUS_DP * density
        val ring = RING_DP * density
        points.forEachIndexed { i, p ->
            if (p == null) return@forEachIndexed
            drawCircle(TEAL, radius, p)
            drawCircle(Color.White, radius + ring / 2, p, style = Stroke(ring))
            val text = figures[i]
            drawText(text, topLeft = Offset(p.x - text.size.width / 2f, p.y - text.size.height / 2f))
        }
    }
}

private val TEAL = Color(0xFF168F8B)
private const val RADIUS_DP = 15f
private const val RING_DP = 3f
private val FIGURE_SIZE = 15.sp
