package fr.toolmap.map

import fr.toolmap.core.track.IconZoom
import org.json.JSONArray
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.style.expressions.Expression
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** The size of the waypoint markers follows the zoom and each point's « taille pleine jusqu'au zoom » (2026-12-18). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class IconZoomLayerTest {
    /** The value the expression gives at map zoom [zoom] (a stop) for a point whose `fz` is [fz]. */
    private fun valueAt(
        expression: JSONArray,
        zoom: Int,
        fz: Int,
    ): Double {
        // ["interpolate", ["linear"], ["zoom"], z0, v0, z1, v1, ...]
        val index = 3 + 2 * IconZoom.MAP_ZOOMS.indexOf(zoom)
        assertEquals(zoom, expression.getInt(index))
        val value = expression.get(index + 1)
        if (value is Number) return value.toDouble()
        // ["match", ["to-number", ["get", "fz"]], label, out, ..., default]
        val match = value as JSONArray
        assertEquals("match", match.getString(0))
        var i = 2
        while (i + 1 < match.length()) {
            if (match.getInt(i) == fz) return match.getDouble(i + 1)
            i += 2
        }
        return match.getDouble(match.length() - 1)
    }

    @Test
    fun `full size from the chosen zoom up, smaller below, unchanged when it never shrinks`() {
        val expression = JSONArray(TrackOverlay.byIconZoom { s -> Expression.literal(10f * s) }.toString())
        assertEquals("interpolate", expression.getString(0))
        assertEquals(10.0, valueAt(expression, 15, 15), 1e-4)
        assertEquals(10.0, valueAt(expression, 20, 15), 1e-4)
        assertEquals(5.0, valueAt(expression, 13, 15), 1e-4)
        assertEquals(10.0 * IconZoom.MIN_FACTOR, valueAt(expression, 2, 15), 1e-4)
        for (z in IconZoom.MAP_ZOOMS) assertEquals(10.0, valueAt(expression, z, IconZoom.NEVER), 1e-4)
    }
}
