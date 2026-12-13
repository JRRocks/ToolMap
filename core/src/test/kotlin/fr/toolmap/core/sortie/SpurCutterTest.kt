package fr.toolmap.core.sortie

import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import java.util.Random
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpurCutterTest {
    /** A path drawn in meters (east, north) near the equator, one point every [step] meters, with elevation. */
    private class Pen(
        private val step: Double = 10.0,
        private val noise: Double = 0.0,
        seed: Long = 1,
    ) {
        private val m = Math.PI * Geodesy.EARTH_RADIUS_METERS / 180.0
        private val random = Random(seed)
        val points = ArrayList<TrackPoint>()
        var x = 0.0
        var y = 0.0
        var z = 1000.0

        init {
            put()
        }

        private fun put() {
            val nx = (random.nextDouble() - 0.5) * 2 * noise
            val ny = (random.nextDouble() - 0.5) * 2 * noise
            points += TrackPoint((y + ny) / m, (x + nx) / m, z)
        }

        fun line(
            dx: Double,
            dy: Double,
            dz: Double = 0.0,
        ): Pen {
            val length = Math.hypot(dx, dy)
            val n = (length / step).toInt().coerceAtLeast(1)
            repeat(n) {
                x += dx / n
                y += dy / n
                z += dz / n
                put()
            }
            return this
        }
    }

    private fun length(points: List<TrackPoint>) = points.zipWithNext().sumOf { (a, b) -> Geodesy.distance(a, b) }

    @Test
    fun `the detour to Lac Vert is left out`() {
        // 3.35 km of trail, 0.32 km to the shore and back on the flat, then the rest of the trail.
        val pen = Pen(noise = 3.0).line(3350.0, 0.0).line(0.0, 320.0).line(0.0, -320.0).line(1850.0, 0.0, 470.0)
        val walked = pen.points
        val cut = SpurCutter.cut(walked)
        assertEquals(length(walked) - 640.0, length(cut), 40.0)
        assertTrue(cut.size < walked.size)
        assertTrue(walked.containsAll(cut))
        assertEquals(walked.first(), cut.first())
        assertEquals(walked.last(), cut.last())
    }

    @Test
    fun `tight hairpins are never cut`() {
        // Legs of 80 m, 10 m apart, climbing 20 m each: two turns pass within 15 m of each other.
        val pen = Pen(step = 5.0)
        repeat(8) { i ->
            pen.line(if (i % 2 == 0) 80.0 else -80.0, 0.0, 20.0)
            pen.line(0.0, 10.0, 2.5)
        }
        assertEquals(pen.points, SpurCutter.cut(pen.points))
    }

    @Test
    fun `a loop is never cut`() {
        val pen = Pen()
        val r = 300.0
        for (i in 1..180) {
            val a = 2 * Math.PI * i / 180
            pen.line(r * cos(a) - r - pen.x, r * sin(a) - pen.y)
        }
        assertEquals(pen.points, SpurCutter.cut(pen.points))
    }

    @Test
    fun `a lollipop keeps its stick and its loop`() {
        // A stick of 500 m east, a loop of 200 m radius centred 200 m further east (entered northwards, left
        // northwards from the south side), and the stick back west.
        val pen = Pen().line(500.0, 0.0)
        val r = 200.0
        for (i in 1..120) {
            val a = Math.PI - 2 * Math.PI * i / 120
            pen.line(700.0 + r * cos(a) - pen.x, r * sin(a) - pen.y)
        }
        pen.line(-500.0, 0.0)
        assertEquals(pen.points, SpurCutter.cut(pen.points))
    }

    @Test
    fun `a short wobble at a stop stays`() {
        val pen = Pen().line(500.0, 0.0).line(0.0, 20.0).line(0.0, -20.0).line(500.0, 0.0)
        assertEquals(pen.points, SpurCutter.cut(pen.points))
    }
}
