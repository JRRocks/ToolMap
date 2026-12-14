package fr.toolmap.map

import android.graphics.Bitmap
import android.graphics.PointF
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Testing tools only (`ReliefMarksCheck`): whether the marks of « Soleil et vue » can be seen, read in the pixels of
 * the map, not in the features MapLibre says it has placed (essai du 2026-12-13: features counted, nothing on screen).
 * For each point mark, the pixels of its colour around its place; for the circle of the radius, its navy pixels
 * along the ring.
 */
object ReliefPixels {
    /** The colour each mark is drawn with (`ReliefLayers`), by the image of the feature. */
    private val COLOURS =
        mapOf(
            ReliefLayers.PIN_IMAGE to 0xD23F31,
            ReliefLayers.EYE_IMAGE to 0x16303F,
            ReliefLayers.A_IMAGE to 0x16303F,
            ReliefLayers.B_IMAGE to 0x16303F,
            ReliefLayers.OBSTACLE_IMAGE to 0xD2643C,
        )
    private const val NAVY = 0x16303F
    private const val TOLERANCE = 28
    private const val REACH_DP = 24f
    private const val RING_SAMPLES = 72
    private const val RING_REACH_DP = 3f

    /** A mark to look for: its name, its colour, where it is on the map (pixels of the map), how far to look. */
    data class Probe(
        val name: String,
        val colour: Int,
        val at: List<PointF>,
        val reachPx: Float,
    )

    /** The probes of the marks in [marksGeoJson] and [radiusGeoJson], placed by [project] (latitude, longitude). */
    fun probes(
        marksGeoJson: String?,
        radiusGeoJson: String?,
        density: Float,
        project: (Double, Double) -> PointF,
    ): List<Probe> {
        val out = ArrayList<Probe>()
        marksGeoJson?.let { json ->
            val features = JSONObject(json).getJSONArray("features")
            for (i in 0 until features.length()) {
                val f = features.getJSONObject(i)
                val img = f.getJSONObject("properties").optString("img")
                val geometry = f.getJSONObject("geometry")
                val colour = COLOURS[img] ?: continue
                if (geometry.getString("type") != "Point") continue
                val c = geometry.getJSONArray("coordinates")
                val p = project(c.getDouble(1), c.getDouble(0))
                // The pin stands on its tip: its colour is above the point.
                val centre = if (img == ReliefLayers.PIN_IMAGE) PointF(p.x, p.y - 22 * density) else p
                out += Probe(img, colour, listOf(centre), REACH_DP * density / 2)
            }
        }
        radiusGeoJson?.let { json ->
            val features = JSONObject(json).getJSONArray("features")
            if (features.length() > 0) {
                val ring = features.getJSONObject(0).getJSONObject("geometry").getJSONArray("coordinates")
                val step = maxOf(1, ring.length() / RING_SAMPLES)
                val at =
                    (0 until ring.length() step step).map { j ->
                        ring.getJSONArray(j).let { project(it.getDouble(1), it.getDouble(0)) }
                    }
                out += Probe("radius", NAVY, at, RING_REACH_DP * density)
            }
        }
        return out
    }

    /** For each probe: how many of its places have a pixel of its colour within its reach, on [bitmap]. */
    fun read(
        bitmap: Bitmap,
        probes: List<Probe>,
    ): List<String> =
        probes.map { probe ->
            var seen = 0
            var inside = 0
            for (p in probe.at) {
                if (p.x < 0 || p.y < 0 || p.x >= bitmap.width || p.y >= bitmap.height) continue
                inside++
                if (count(bitmap, p, probe.reachPx, probe.colour) > 0) seen++
            }
            val where = probe.at.firstOrNull()?.let { "${it.x.roundToInt()},${it.y.roundToInt()}" } ?: "-"
            val near = probe.at.firstOrNull()?.let { colourAt(bitmap, it) } ?: "-"
            "${probe.name} seen=$seen/$inside at=$where pixel=$near"
        }

    private fun count(
        bitmap: Bitmap,
        p: PointF,
        reach: Float,
        colour: Int,
    ): Int {
        var n = 0
        val r = reach.roundToInt()
        for (dy in -r..r) {
            for (dx in -r..r) {
                val x = p.x.roundToInt() + dx
                val y = p.y.roundToInt() + dy
                if (x < 0 || y < 0 || x >= bitmap.width || y >= bitmap.height) continue
                if (close(bitmap.getPixel(x, y), colour)) n++
            }
        }
        return n
    }

    private fun colourAt(
        bitmap: Bitmap,
        p: PointF,
    ): String {
        val x = p.x.roundToInt()
        val y = p.y.roundToInt()
        if (x < 0 || y < 0 || x >= bitmap.width || y >= bitmap.height) return "outside"
        return "%08X".format(bitmap.getPixel(x, y))
    }

    private fun close(
        argb: Int,
        rgb: Int,
    ): Boolean =
        abs((argb shr 16 and 0xFF) - (rgb shr 16 and 0xFF)) <= TOLERANCE &&
            abs((argb shr 8 and 0xFF) - (rgb shr 8 and 0xFF)) <= TOLERANCE &&
            abs((argb and 0xFF) - (rgb and 0xFF)) <= TOLERANCE

    /** How many pixels of [bitmap] have each colour of [colours] (name to RGB). */
    fun colours(
        bitmap: Bitmap,
        colours: Map<String, Int>,
    ): String {
        val counts = IntArray(colours.size)
        val values = colours.values.toList()
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val px = bitmap.getPixel(x, y)
                for (k in values.indices) if (close(px, values[k])) counts[k]++
            }
        }
        return colours.keys.mapIndexed { k, name -> "$name=${counts[k]}" }.joinToString(" ")
    }
}
