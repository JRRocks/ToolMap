package fr.toolmap.core.avalanche

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MassifLabelsTest {
    // A screen of 400 × 800 px (density 1) over 6° to 7° E and about 45° to 46° N; two massifs side by side.
    private val screen =
        MassifLabels.Screen(
            400f,
            800f,
            doubleArrayOf(6.0, 46.0),
            doubleArrayOf(7.0, 46.0),
            doubleArrayOf(6.0, 44.6),
        )
    private val west = square(1, 6.0, 44.6, 6.5, 46.0)
    private val east = square(2, 6.5, 44.6, 7.0, 46.0)
    private val tiny = square(3, 6.9, 45.95, 6.91, 45.96)
    private val map = MassifMap(listOf(west, east, tiny))
    private val whole = MassifLabels.Free(0f, 0f, 400f, 800f)

    private fun square(
        number: Int,
        w: Double,
        s: Double,
        e: Double,
        n: Double,
    ): Massif {
        fun m(v: Double) = Math.round(v * MassifMap.MICRO).toInt()
        return Massif(number, listOf(intArrayOf(m(w), m(s), m(e), m(s), m(e), m(n), m(w), m(n))))
    }

    @Test
    fun `each massif with a level gets its number in its middle, the others none`() {
        val labels = MassifLabels.place(map, mapOf(1 to 2, 2 to 4), screen, whole, 1f)
        assertEquals(listOf(1, 2), labels.map { it.massif })
        assertEquals(listOf(2, 4), labels.map { it.level })
        val first = labels[0]
        assertTrue(first.lon in 6.2..6.3, "west massif centred in longitude: ${first.lon}")
        assertTrue(first.lat in 45.0..45.6, "west massif centred in latitude: ${first.lat}")
        assertTrue(labels[1].lon in 6.7..6.8, "east massif: ${labels[1].lon}")
    }

    @Test
    fun `a massif without a bulletin or too small for a 30 dp disc has no number`() {
        val labels = MassifLabels.place(map, mapOf(2 to 3, 3 to 5), screen, whole, 1f)
        assertEquals(listOf(2), labels.map { it.massif })
    }

    @Test
    fun `the number moves out of the covered part of the screen`() {
        // The banner covers the top half: the number of the west massif goes to the middle of the bottom half.
        val free = MassifLabels.Free(0f, 400f, 400f, 800f)
        val label = MassifLabels.place(map, mapOf(1 to 2), screen, free, 1f).single()
        val middleOfBottom = 45.0
        assertTrue(label.lat < 45.4 && label.lat > middleOfBottom - 0.3, "below the banner: ${label.lat}")
        // A button over that point pushes it aside again.
        val blocked = MassifLabels.Free(0f, 400f, 400f, 800f, listOf(floatArrayOf(0f, 500f, 200f, 700f)))
        val aside = MassifLabels.place(map, mapOf(1 to 2), screen, blocked, 1f)
        assertTrue(aside.none { it.lat in 44.9..45.1 && it.lon in 6.1..6.4 }, "not under the button: $aside")
    }

    @Test
    fun `a massif entirely covered has no number`() {
        val free = MassifLabels.Free(200f, 0f, 400f, 800f)
        assertEquals(listOf(2), MassifLabels.place(map, mapOf(1 to 2, 2 to 2), screen, free, 1f).map { it.massif })
    }

    @Test
    fun `labels as GeoJSON points`() {
        val json = MassifLabels.geoJson(listOf(MassifLabels.Label(3, 4, 6.5, 45.25)))
        assertEquals(
            "{\"type\":\"FeatureCollection\",\"features\":[{\"type\":\"Feature\",\"properties\":{\"level\":4," +
                "\"massif\":3},\"geometry\":{\"type\":\"Point\",\"coordinates\":[6.500000,45.250000]}}]}",
            json,
        )
        assertEquals(MassifLabels.EMPTY_GEOJSON, MassifLabels.geoJson(emptyList()))
    }

    @Test
    fun `chamfer distance grows inward from the border`() {
        val zones = IntArray(25) { 1 }
        val d = MassifLabels.chamfer(zones, 5, 5)
        assertEquals(3, d[0])
        assertEquals(9, d[12])
    }
}
