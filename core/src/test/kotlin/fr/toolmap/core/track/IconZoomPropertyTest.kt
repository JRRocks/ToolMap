package fr.toolmap.core.track

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Battery of P41 (2026-12-20) around the icon size of waypoints when zooming out (0.4.1228): edge cases, then many
 * settings and zooms drawn at random with a fixed seed, checked against invariants.
 */
class IconZoomPropertyTest {
    private val random = Random(20261220)

    /** Any value a database, a backup or a future version might hold: offered ones, out of the list, extremes. */
    private fun anySetting(): Int? =
        when (random.nextInt(6)) {
            0 -> null
            1 -> IconZoom.NEVER
            2 -> random.nextInt(IconZoom.ZOOMS.first, IconZoom.ZOOMS.last + 1)
            3 -> random.nextInt(-50, 80)
            4 -> listOf(Int.MIN_VALUE, Int.MAX_VALUE, -1, 1, 4, 19, 22, 23).random(random)
            else -> random.nextInt()
        }

    // --- Edge cases ---

    @Test
    fun `sanitize keeps exactly the bounds of the list and nothing around them`() {
        assertNull(IconZoom.sanitize(IconZoom.ZOOMS.first - 1))
        assertEquals(IconZoom.ZOOMS.first, IconZoom.sanitize(IconZoom.ZOOMS.first))
        assertEquals(IconZoom.ZOOMS.last, IconZoom.sanitize(IconZoom.ZOOMS.last))
        assertNull(IconZoom.sanitize(IconZoom.ZOOMS.last + 1))
        assertNull(IconZoom.sanitize(1), "between « never » and the first zoom offered")
        assertNull(IconZoom.sanitize(Int.MIN_VALUE))
        assertNull(IconZoom.sanitize(Int.MAX_VALUE))
    }

    @Test
    fun `factor at the edges of the zoom range`() {
        assertEquals(1.0, IconZoom.factor(Double.POSITIVE_INFINITY, 18))
        assertEquals(IconZoom.MIN_FACTOR, IconZoom.factor(Double.NEGATIVE_INFINITY, 18))
        assertEquals(1.0, IconZoom.factor(-5.0, IconZoom.NEVER), "negative zoom, never shrinks")
        assertEquals(1.0, IconZoom.factor(3.0, -7), "a negative setting is « never »")
        assertEquals(1.0, IconZoom.factor(5.0, 5), "the smallest zoom offered, at its zoom")
        assertEquals(1.0, IconZoom.factor(18.0, 18), "the largest zoom offered, at its zoom")
        // Just under the setting: barely smaller, never a jump.
        assertTrue(IconZoom.factor(17.999, 18) in 0.999..1.0)
        // Two levels under: exactly half; the floor wins when half of half is under it.
        assertEquals(0.5, IconZoom.factor(16.0, 18), 1e-12)
        assertEquals(IconZoom.MIN_FACTOR, IconZoom.factor(14.0, 18))
    }

    @Test
    fun `resolve with only nulls, an empty chain or a never at the top`() {
        assertEquals(IconZoom.NEVER, IconZoom.resolve(null, List(64) { null }))
        assertEquals(IconZoom.NEVER, IconZoom.resolve(null, emptyList()))
        assertEquals(9, IconZoom.resolve(null, List(63) { null } + 9), "the deepest parent still counts")
        assertEquals(IconZoom.NEVER, IconZoom.resolve(IconZoom.NEVER, listOf(5, 6)), "the waypoint's « never » wins")
    }

    @Test
    fun `a value out of the list held by a waypoint or a folder is « inherit », as everywhere else`() {
        // A database restored from elsewhere may hold a value the app never wrote: the map's expression only knows the
        // zooms offered, so the core must treat it the same way, as « hériter ».
        assertEquals(14, IconZoom.resolve(99, listOf(14)))
        assertEquals(14, IconZoom.resolve(3, listOf(3, 14)))
        assertEquals(IconZoom.NEVER, IconZoom.resolve(-1, listOf(40)))
    }

    // --- Properties over random draws ---

    @Test
    fun `the factor stays between the floor and one, and full size from the setting up`() {
        repeat(20_000) {
            val fz = anySetting() ?: IconZoom.NEVER
            val zoom = random.nextDouble(-5.0, 30.0)
            val f = IconZoom.factor(zoom, fz)
            assertTrue(f >= IconZoom.MIN_FACTOR && f <= 1.0, "factor($zoom, $fz) = $f")
            if (fz <= IconZoom.NEVER || zoom >= fz) assertEquals(1.0, f, "factor($zoom, $fz)")
        }
    }

    @Test
    fun `the factor never shrinks when zooming in, and a later setting is never larger`() {
        repeat(5_000) {
            val fz = random.nextInt(IconZoom.ZOOMS.first, IconZoom.ZOOMS.last + 1)
            val a = random.nextDouble(0.0, 22.0)
            val b = random.nextDouble(0.0, 22.0)
            val (lo, hi) = if (a <= b) a to b else b to a
            assertTrue(IconZoom.factor(lo, fz) <= IconZoom.factor(hi, fz), "zooming in from $lo to $hi, fz $fz")
            // At the same zoom, an icon that keeps its size until a deeper zoom is never bigger.
            val other = random.nextInt(fz, IconZoom.ZOOMS.last + 1)
            assertTrue(IconZoom.factor(lo, other) <= IconZoom.factor(lo, fz), "fz $other against $fz at $lo")
        }
    }

    @Test
    fun `each level out multiplies by the same ratio until the floor`() {
        val ratio = Math.pow(2.0, -1.0 / IconZoom.HALVING_LEVELS)
        for (fz in IconZoom.ZOOMS) {
            var previous = 1.0
            for (z in fz - 1 downTo 0) {
                val f = IconZoom.factor(z.toDouble(), fz)
                val expected = maxOf(IconZoom.MIN_FACTOR, previous * ratio)
                // Once on the floor, it stays there.
                if (previous ==
                    IconZoom.MIN_FACTOR
                ) {
                    assertEquals(IconZoom.MIN_FACTOR, f)
                } else {
                    assertEquals(expected, f, 1e-12)
                }
                previous = f
            }
        }
    }

    @Test
    fun `sanitize is idempotent and only gives what the dialog offers`() {
        val offered = setOf<Int?>(null, IconZoom.NEVER) + IconZoom.ZOOMS
        repeat(20_000) {
            val v = anySetting()
            val s = IconZoom.sanitize(v)
            assertTrue(s in offered, "sanitize($v) = $s")
            assertEquals(s, IconZoom.sanitize(s))
            if (v in offered) assertEquals(v, s, "a value offered is kept as is")
        }
    }

    @Test
    fun `resolve is the first value offered along the chain, and stable`() {
        repeat(10_000) {
            val own = anySetting()
            val folders = List(random.nextInt(0, 12)) { anySetting() }
            val resolved = IconZoom.resolve(own, folders)
            // Reference: walk the chain by hand.
            val expected = (listOf(own) + folders).firstNotNullOfOrNull { IconZoom.sanitize(it) } ?: IconZoom.NEVER
            assertEquals(expected, resolved, "resolve($own, $folders)")
            assertTrue(resolved == IconZoom.NEVER || resolved in IconZoom.ZOOMS)
            // Same input, same answer; folders above the first set one change nothing.
            assertEquals(resolved, IconZoom.resolve(own, folders))
            val firstSet = folders.indexOfFirst { IconZoom.sanitize(it) != null }
            if (IconZoom.sanitize(own) != null || firstSet >= 0) {
                val cut = if (IconZoom.sanitize(own) != null) emptyList() else folders.subList(0, firstSet + 1)
                assertEquals(resolved, IconZoom.resolve(own, cut + List(3) { anySetting() }))
            }
            // Resolving what is in force again, as a waypoint's own value, gives it back.
            assertEquals(resolved, IconZoom.resolve(resolved, List(3) { anySetting() }))
        }
    }

    @Test
    fun `the map points carry the setting of each point, whatever the order`() {
        val settings = List(300) { listOf(IconZoom.NEVER, random.nextInt(5, 19)).random(random) }
        val points = settings.mapIndexed { i, fz -> PointFeature(i.toLong(), "p$i", 45.0, 6.0, fullSizeZoom = fz) }
        val features = Json.parseToJsonElement(TrackGeoJson.points(points)).jsonObject["features"]!!.jsonArray
        assertEquals(settings, features.map { it.jsonObject["properties"]!!.jsonObject["fz"]!!.jsonPrimitive.int })
    }
}
