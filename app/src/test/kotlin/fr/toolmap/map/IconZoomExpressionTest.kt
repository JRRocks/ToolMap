package fr.toolmap.map

import fr.toolmap.core.track.IconZoom
import org.json.JSONArray
import org.junit.Test
import org.junit.runner.RunWith
import org.maplibre.android.style.expressions.Expression
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20): the MapLibre expression of the waypoint sizes (`TrackOverlay.byIconZoom`, 0.4.1228)
 * evaluated as MapLibre evaluates it (`interpolate` linear on the zoom, `match` on `fz` with its default), at every map
 * zoom, between them, and for every value a point may carry, offered or not.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = android.app.Application::class)
class IconZoomExpressionTest {
    private val random = Random(41)

    /** A literal number, a `["literal", [...]]` array or a `match` on `fz`, for a point whose `fz` is [fz]. */
    private fun valueOf(
        node: Any,
        fz: Int,
    ): DoubleArray {
        if (node is Number) return doubleArrayOf(node.toDouble())
        val array = node as JSONArray
        if (array.optString(0) == "literal") {
            val inner = array.getJSONArray(1)
            return DoubleArray(inner.length()) { inner.getDouble(it) }
        }
        if (array.optString(0) != "match") {
            // A plain array of numbers (MapLibre may write a literal array without its tag).
            return DoubleArray(array.length()) { array.getDouble(it) }
        }
        // ["match", ["to-number", ["get", "fz"]], label, out, label, out, ..., default]
        val input = array.getJSONArray(1)
        assertEquals("to-number", input.getString(0))
        assertEquals(
            listOf("get", "fz"),
            listOf(input.getJSONArray(1).getString(0), input.getJSONArray(1).getString(1)),
        )
        var i = 2
        val labels = mutableListOf<Int>()
        while (i + 1 < array.length()) {
            labels += array.getInt(i)
            if (array.getInt(i) == fz) return valueOf(array.get(i + 1), fz)
            i += 2
        }
        assertEquals(labels.distinct(), labels, "a label twice in one match is refused by MapLibre")
        return valueOf(array.get(array.length() - 1), fz)
    }

    /** The expression at map zoom [zoom] (any real), linear between its stops, held past the first and last. */
    private fun evaluate(
        expression: JSONArray,
        zoom: Double,
        fz: Int,
    ): DoubleArray {
        assertEquals("interpolate", expression.getString(0))
        assertEquals("linear", expression.getJSONArray(1).getString(0))
        assertEquals("zoom", expression.getJSONArray(2).getString(0))
        val stops = (3 until expression.length() step 2).map { expression.getDouble(it) to expression.get(it + 1) }
        if (zoom <= stops.first().first) return valueOf(stops.first().second, fz)
        if (zoom >= stops.last().first) return valueOf(stops.last().second, fz)
        val k = stops.indexOfLast { it.first <= zoom }
        val (z0, v0) = stops[k]
        val (z1, v1) = stops[k + 1]
        val a = valueOf(v0, fz)
        val b = valueOf(v1, fz)
        val t = (zoom - z0) / (z1 - z0)
        return DoubleArray(a.size) { a[it] + t * (b[it] - a[it]) }
    }

    private fun radius(s: Float) = Expression.literal(10f * s)

    private val sizes = JSONArray(TrackOverlay.byIconZoom(::radius).toString())

    @Test
    fun `the stops are the map zooms 0 to 22, increasing, as interpolate requires`() {
        val stops = (3 until sizes.length() step 2).map { sizes.getInt(it) }
        assertEquals(IconZoom.MAP_ZOOMS.toList(), stops)
    }

    @Test
    fun `at every map zoom and every setting offered, the size is the full size times the factor of the core`() {
        for (z in IconZoom.MAP_ZOOMS) {
            for (fz in listOf(IconZoom.NEVER) + IconZoom.ZOOMS) {
                val expected = 10.0 * IconZoom.factor(z.toDouble(), fz)
                assertEquals(expected, evaluate(sizes, z.toDouble(), fz).single(), 1e-4, "zoom $z, fz $fz")
            }
        }
    }

    @Test
    fun `a value the app does not offer draws full size at every zoom, as the core now resolves it`() {
        for (z in IconZoom.MAP_ZOOMS) {
            for (fz in listOf(-3, 1, 2, 3, 4, 19, 22, 99)) {
                assertEquals(10.0, evaluate(sizes, z.toDouble(), fz).single(), 1e-4, "zoom $z, fz $fz")
            }
        }
    }

    @Test
    fun `between two zooms the size stays between its neighbours, never under the floor, never over full size`() {
        repeat(5_000) {
            val zoom = random.nextDouble(-2.0, 25.0)
            val fz = (listOf(IconZoom.NEVER) + IconZoom.ZOOMS).random(random)
            val v = evaluate(sizes, zoom, fz).single()
            assertTrue(v >= 10.0 * IconZoom.MIN_FACTOR - 1e-4 && v <= 10.0 + 1e-4, "zoom $zoom fz $fz: $v")
            val lo = evaluate(sizes, kotlin.math.floor(zoom), fz).single()
            val hi = evaluate(sizes, kotlin.math.ceil(zoom), fz).single()
            assertTrue(v in minOf(lo, hi) - 1e-6..maxOf(lo, hi) + 1e-6)
            // Zooming in never makes an icon smaller.
            assertTrue(evaluate(sizes, zoom + 0.37, fz).single() >= v - 1e-6)
            // Full size from the setting up, exactly.
            if (fz == IconZoom.NEVER || zoom >= fz) assertEquals(10.0, v, 1e-4)
        }
    }

    @Test
    fun `the offset of the name follows the edge of the shrunk icon at every zoom`() {
        val offsets =
            JSONArray(
                TrackOverlay.byIconZoom { s ->
                    Expression.literal(arrayOf<Any>(MapLabels.offsetEms(8f, 1f, s), 0f))
                }.toString(),
            )
        for (z in IconZoom.MAP_ZOOMS) {
            for (fz in listOf(IconZoom.NEVER) + IconZoom.ZOOMS) {
                val v = evaluate(offsets, z.toDouble(), fz)
                assertEquals(2, v.size, "an [x, y] offset at zoom $z")
                val s = IconZoom.factor(z.toDouble(), fz).toFloat()
                assertEquals(MapLabels.offsetEms(8f, 1f, s).toDouble(), v[0], 1e-4)
                assertEquals(0.0, v[1])
            }
        }
        // A smaller icon brings the name closer: the offset never grows when zooming out.
        for (fz in IconZoom.ZOOMS) {
            val xs = IconZoom.MAP_ZOOMS.map { evaluate(offsets, it.toDouble(), fz)[0] }
            assertTrue(xs.zipWithNext().all { (a, b) -> a <= b + 1e-6 }, "fz $fz: $xs")
        }
    }

    @Test
    fun `a match lists only the settings still shrinking at its zoom, and none past the last zoom offered`() {
        for (k in IconZoom.MAP_ZOOMS) {
            val node = sizes.get(4 + 2 * k)
            val labels =
                if (node is JSONArray && node.optString(0) == "match") {
                    (2 until node.length() - 1 step 2).map { node.getInt(it) }
                } else {
                    emptyList()
                }
            assertEquals(IconZoom.ZOOMS.filter { k < it }, labels, "zoom $k")
        }
    }

    @Test
    fun `the name shrinks with its icon, not under the readable floor, and stays beside the shrunk icon`() {
        val factor = 1f
        val sizes =
            JSONArray(
                TrackOverlay.byIconZoom { s ->
                    Expression.literal(MapLabels.textSize(factor, s))
                }.toString(),
            )
        val offsets =
            JSONArray(
                TrackOverlay.byIconZoom { s ->
                    Expression.literal(arrayOf<Any>(MapLabels.offsetEms(8f, factor, s), 0f))
                }.toString(),
            )
        val full = MapLabels.textSize(factor).toDouble()
        assertEquals(13.0, full, 1e-6)
        for (fz in listOf(IconZoom.NEVER) + IconZoom.ZOOMS) {
            var previous = 0.0
            for (z in IconZoom.MAP_ZOOMS) {
                val size = evaluate(sizes, z.toDouble(), fz).single()
                val s = IconZoom.factor(z.toDouble(), fz)
                assertEquals(IconZoom.labelSize(full, s), size, 1e-4, "fz $fz, zoom $z")
                assertTrue(size >= IconZoom.MIN_LABEL_SP - 1e-6 && size <= full + 1e-6, "fz $fz, zoom $z: $size")
                if (fz == IconZoom.NEVER || z >= fz) assertEquals(full, size, 1e-4)
                assertTrue(size >= previous - 1e-6, "fz $fz: the name never grows when zooming out")
                previous = size
                // In sp, the text starts at the edge of the shrunk icon plus the shrunk gap (4 sp at full size).
                val distance = evaluate(offsets, z.toDouble(), fz)[0] * size
                assertEquals((8.0 + 4.0) * s, distance, 1e-3, "fz $fz, zoom $z")
            }
        }
        // Between two zooms, MapLibre interpolates: never under the floor there either.
        for (fz in IconZoom.ZOOMS) {
            for (tenth in 0..220) {
                val size = evaluate(sizes, tenth / 10.0, fz).single()
                assertTrue(size >= IconZoom.MIN_LABEL_SP - 1e-6, "fz $fz, zoom ${tenth / 10.0}: $size")
            }
        }
    }
}
