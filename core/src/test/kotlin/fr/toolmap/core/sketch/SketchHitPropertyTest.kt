package fr.toolmap.core.sketch

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20) around the choice of a finished shape by a tap (0.4.1227): edge cases of [SketchHit], then
 * random polygons and taps with a fixed seed, compared with independent references.
 */
class SketchHitPropertyTest {
    private val random = Random(1227)
    private val thin = SketchStyle(SketchPalette.COLORS[0], 0.0, 0.0)

    private fun zone(
        points: List<XY>,
        style: SketchStyle = thin,
    ) = RawStroke(style, points, SketchShape(closed = true, fill = SketchFill.HATCH))

    private fun line(
        points: List<XY>,
        style: SketchStyle = thin,
    ) = RawStroke(style, points, SketchShape(closed = false))

    /** A convex polygon of [n] corners around [centre], radius [r], in counter-clockwise order. */
    private fun convex(
        centre: XY,
        r: Double,
        n: Int,
    ): List<XY> {
        val angles = List(n) { random.nextDouble(0.0, 2 * PI) }.sorted().distinct()
        return angles.map { a -> XY(centre.x + r * cos(a), centre.y + r * sin(a)) }
    }

    /** Inside a convex counter-clockwise polygon, strictly: every cross product positive (independent of the ray). */
    private fun insideConvex(
        ring: List<XY>,
        p: XY,
    ): Boolean =
        ring.indices.all { i ->
            val a = ring[i]
            val b = ring[(i + 1) % ring.size]
            (b.x - a.x) * (p.y - a.y) - (b.y - a.y) * (p.x - a.x) > 1e-9
        }

    /** Exact distance by projection: only used to leave out taps on a side, never as the reference. */
    private fun exactDistance(
        p: XY,
        a: XY,
        b: XY,
    ): Double {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val l2 = dx * dx + dy * dy
        val t = if (l2 == 0.0) 0.0 else (((p.x - a.x) * dx + (p.y - a.y) * dy) / l2).coerceIn(0.0, 1.0)
        return hypot(p.x - (a.x + t * dx), p.y - (a.y + t * dy))
    }

    private fun segmentDistance(
        p: XY,
        a: XY,
        b: XY,
    ): Double {
        // Sampled reference: fine enough for the margins used below.
        var best = Double.MAX_VALUE
        for (k in 0..2000) {
            val t = k / 2000.0
            best = minOf(best, hypot(p.x - (a.x + t * (b.x - a.x)), p.y - (a.y + t * (b.y - a.y))))
        }
        return best
    }

    // --- Edge cases ---

    @Test
    fun `nothing to choose from, or shapes without points, gives nothing`() {
        assertNull(SketchHit.shapeAt(emptyList(), XY(0.0, 0.0), 10.0))
        assertNull(SketchHit.shapeAt(listOf(zone(emptyList()), line(emptyList())), XY(0.0, 0.0), 10.0))
    }

    @Test
    fun `a shape of one point is found within reach of that point only`() {
        val dot = line(listOf(XY(10.0, 10.0)))
        assertEquals(0, SketchHit.shapeAt(listOf(dot), XY(13.0, 14.0), 5.0))
        assertNull(SketchHit.shapeAt(listOf(dot), XY(13.0, 14.1), 5.0))
    }

    @Test
    fun `a zone of two points has no inside, only its side`() {
        val flat = zone(listOf(XY(0.0, 0.0), XY(100.0, 0.0)))
        assertEquals(0, SketchHit.shapeAt(listOf(flat), XY(50.0, 2.0), 3.0))
        assertNull(SketchHit.shapeAt(listOf(flat), XY(50.0, 20.0), 3.0))
    }

    @Test
    fun `repeated points and zero-length sides do not divide by zero`() {
        val p = XY(5.0, 5.0)
        val stuck = zone(listOf(p, p, p, p))
        assertEquals(0, SketchHit.shapeAt(listOf(stuck), XY(6.0, 5.0), 2.0))
        assertNull(SketchHit.shapeAt(listOf(stuck), XY(50.0, 5.0), 2.0))
    }

    @Test
    fun `zero reach still finds the inside of a zone and a tap exactly on a side`() {
        val square = zone(listOf(XY(0.0, 0.0), XY(10.0, 0.0), XY(10.0, 10.0), XY(0.0, 10.0)))
        assertEquals(0, SketchHit.shapeAt(listOf(square), XY(5.0, 5.0), 0.0))
        val open = line(listOf(XY(0.0, 0.0), XY(10.0, 0.0)))
        assertEquals(0, SketchHit.shapeAt(listOf(open), XY(5.0, 0.0), 0.0))
        assertNull(SketchHit.shapeAt(listOf(open), XY(5.0, 0.5), 0.0))
    }

    @Test
    fun `a line is never filled, its inside is not chosen`() {
        val u = line(listOf(XY(0.0, 0.0), XY(0.0, 100.0), XY(100.0, 100.0), XY(100.0, 0.0)))
        assertNull(SketchHit.shapeAt(listOf(u), XY(50.0, 50.0), 5.0))
        assertEquals(0, SketchHit.shapeAt(listOf(zone(u.points)), XY(50.0, 50.0), 5.0))
    }

    @Test
    fun `the width of a stroke widens its reach by half`() {
        val wide = line(listOf(XY(0.0, 0.0), XY(100.0, 0.0)), SketchStyle(SketchPalette.COLORS[1], 20.0, 1.0))
        assertEquals(0, SketchHit.shapeAt(listOf(wide), XY(50.0, 14.9), 5.0))
        assertNull(SketchHit.shapeAt(listOf(wide), XY(50.0, 15.1), 5.0))
    }

    @Test
    fun `a self-crossing zone follows the even-odd rule, as the fill drawn`() {
        // A bow tie: two triangles meeting at (50, 50); the middle of each wing is inside.
        val bow = zone(listOf(XY(0.0, 0.0), XY(100.0, 100.0), XY(100.0, 0.0), XY(0.0, 100.0)))
        assertEquals(0, SketchHit.shapeAt(listOf(bow), XY(10.0, 50.0), 0.0))
        assertEquals(0, SketchHit.shapeAt(listOf(bow), XY(90.0, 50.0), 0.0))
        assertNull(SketchHit.shapeAt(listOf(bow), XY(50.0, 10.0), 0.0))
    }

    @Test
    fun `a zone of thousands of points is answered quickly`() {
        val ring = List(4_000) { i -> XY(1000 * cos(2 * PI * i / 4000), 1000 * sin(2 * PI * i / 4000)) }
        val strokes = List(20) { zone(ring.map { p -> XY(p.x + it * 3000, p.y) }) }
        val start = System.nanoTime()
        repeat(200) { assertNull(SketchHit.shapeAt(strokes, XY(-5000.0, 0.0), 10.0)) }
        val ms = (System.nanoTime() - start) / 1e6
        // 200 taps over 80 000 sides: well under a second even on a slow build machine.
        assertTrue(ms < 5_000, "took $ms ms")
    }

    // --- Properties ---

    @Test
    fun `inside a random convex zone, against an independent test`() {
        repeat(2_000) {
            val ring =
                convex(XY(random.nextDouble(-1e4, 1e4), random.nextDouble(-1e4, 1e4)), 500.0, random.nextInt(3, 40))
            if (ring.size < 3) return@repeat
            repeat(20) {
                val p =
                    XY(
                        ring[0].x + random.nextDouble(-1200.0, 1200.0),
                        ring[0].y + random.nextDouble(-1200.0, 1200.0),
                    )
                val near = ring.indices.minOf { i -> exactDistance(p, ring[i], ring[(i + 1) % ring.size]) }
                // Points too close to a side for the two methods to agree on rounding are left out.
                if (near < 1e-3) return@repeat
                assertEquals(insideConvex(ring, p), SketchHit.contains(ring, p), "ring $ring point $p")
            }
        }
    }

    @Test
    fun `the inside does not depend on where the ring starts or which way it turns`() {
        repeat(1_000) {
            val ring = convex(XY(0.0, 0.0), 100.0, random.nextInt(3, 25))
            if (ring.size < 3) return@repeat
            val p = XY(random.nextDouble(-150.0, 150.0), random.nextDouble(-150.0, 150.0))
            val shift = random.nextInt(ring.size)
            val rotated = ring.drop(shift) + ring.take(shift)
            val reference = SketchHit.contains(ring, p)
            assertEquals(reference, SketchHit.contains(rotated, p))
            assertEquals(reference, SketchHit.contains(ring.reversed(), p))
        }
    }

    @Test
    fun `a tap is found exactly when it is within reach of a side, outside the zone`() {
        repeat(2_000) {
            val pts = List(random.nextInt(2, 8)) { XY(random.nextDouble(0.0, 1000.0), random.nextDouble(0.0, 1000.0)) }
            val reach = random.nextDouble(0.0, 50.0)
            val p = XY(random.nextDouble(-100.0, 1100.0), random.nextDouble(-100.0, 1100.0))
            val distance = (0 until pts.size - 1).minOf { segmentDistance(p, pts[it], pts[it + 1]) }
            // The sampled reference is within 1 m of the exact distance for sides of 1.5 km at most.
            if (kotlin.math.abs(distance - reach) < 1.0) return@repeat
            val found = SketchHit.shapeAt(listOf(line(pts)), p, reach)
            assertEquals(distance <= reach, found == 0, "distance $distance reach $reach")
        }
    }

    @Test
    fun `the topmost shape under the tap wins, pen strokes are never chosen`() {
        repeat(500) {
            val count = random.nextInt(1, 12)
            val strokes =
                List(count) {
                    val ring = convex(XY(random.nextDouble(0.0, 300.0), random.nextDouble(0.0, 300.0)), 120.0, 8)
                    when (random.nextInt(3)) {
                        0 -> zone(ring)
                        1 -> line(ring)
                        else -> RawStroke(thin, ring) // a pen stroke
                    }
                }
            val p = XY(random.nextDouble(0.0, 300.0), random.nextDouble(0.0, 300.0))
            val reach = random.nextDouble(0.0, 10.0)
            val hit = SketchHit.shapeAt(strokes, p, reach)
            if (hit == null) {
                // No shape at all is under the tap.
                strokes.forEachIndexed { i, s ->
                    if (s.shape != null) assertNull(SketchHit.shapeAt(listOf(s), p, reach), "stroke $i missed")
                }
            } else {
                assertTrue(strokes[hit].shape != null, "a pen stroke was chosen")
                assertEquals(0, SketchHit.shapeAt(listOf(strokes[hit]), p, reach))
                for (above in hit + 1 until count) {
                    if (strokes[above].shape != null) assertNull(SketchHit.shapeAt(listOf(strokes[above]), p, reach))
                }
            }
        }
    }

    @Test
    fun `the centre of a regular zone is always inside, a point far away never`() {
        repeat(1_000) {
            val n = random.nextInt(3, 200)
            val r = random.nextDouble(1.0, 1e5)
            val c = XY(random.nextDouble(-2e7, 2e7), random.nextDouble(-2e7, 2e7))
            val ring = List(n) { i -> XY(c.x + r * cos(2 * PI * i / n), c.y + r * sin(2 * PI * i / n)) }
            assertTrue(SketchHit.contains(ring, c))
            assertFalse(SketchHit.contains(ring, XY(c.x + 3 * r, c.y)))
            assertEquals(0, SketchHit.shapeAt(listOf(zone(ring)), c, 0.0))
            assertNull(SketchHit.shapeAt(listOf(zone(ring)), XY(c.x, c.y + 3 * r), r / 2))
        }
    }
}
