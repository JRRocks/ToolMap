package fr.toolmap.maps

import fr.toolmap.core.sketch.SketchFill
import fr.toolmap.core.zone.ZoneForm
import fr.toolmap.data.tracks.SavedSketch
import kotlin.math.roundToInt

/**
 * A zone drawn with the Forme tool of Croquis (Traces ▸ Croquis, Forme ▸ Zone), offered by the tab Croquis of « Zone du
 * calque » (P41.2.3, preview `13-zone-forme`): the [number]-th zone of the sketch [sketch], its pattern and colour as
 * Croquis draws them, and its contour as a condition copies it.
 */
class SketchZone(
    val id: String,
    val sketch: String,
    val number: Int,
    val fill: SketchFill,
    val color: Int,
    val form: ZoneForm,
) {
    /** Its vertices, as Croquis counts them (« 6 points »). */
    val points: Int get() = form.rings.sumOf { it.size / 2 }
}

object SketchZones {
    private const val MICRO = 1_000_000.0

    /** The zones of [sketches], in the order of the sketches (most recent first) and of their drawing. */
    fun of(sketches: List<SavedSketch>): List<SketchZone> =
        sketches.flatMap { saved ->
            saved.sketch.strokes
                .filter { it.shape?.closed == true }
                .mapIndexed { index, stroke ->
                    val ring =
                        stroke.path.vertices(closed = true).flatMap { point ->
                            val lonLat = point.toLonLat()
                            listOf((lonLat.lon * MICRO).roundToInt(), (lonLat.lat * MICRO).roundToInt())
                        }
                    SketchZone(
                        id = "s${saved.id}-${index + 1}",
                        sketch = saved.sketch.name,
                        number = index + 1,
                        fill = stroke.shape?.fill ?: SketchFill.NONE,
                        color = stroke.style.color,
                        form = ZoneForm(listOf(ring)),
                    )
                }
        }
}
