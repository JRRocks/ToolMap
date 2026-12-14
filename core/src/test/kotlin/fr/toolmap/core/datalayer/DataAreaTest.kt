package fr.toolmap.core.datalayer

import fr.toolmap.core.download.ZoneShape
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DataAreaTest {
    @Test
    fun `a rectangle is its own box`() {
        assertEquals(LonLatBox(6.8, 45.9, 6.9, 46.0), DataArea.boxOf(ZoneShape.Rectangle(6.8, 45.9, 6.9, 46.0)))
    }

    @Test
    fun `a polygon gives the box of its points`() {
        val shape =
            ZoneShape.Polygon(
                listOf(ZoneShape.Point(6.8, 45.9), ZoneShape.Point(6.95, 45.92), ZoneShape.Point(6.85, 46.0)),
            )
        assertEquals(LonLatBox(6.8, 45.9, 6.95, 46.0), DataArea.boxOf(shape))
    }

    @Test
    fun `a band is widened by its width on each side`() {
        val shape = ZoneShape.Corridor(listOf(ZoneShape.Point(6.8, 45.0), ZoneShape.Point(6.9, 45.0)), 1113.2)
        val box = DataArea.boxOf(shape)
        assertEquals(44.99, box.south, 1e-6)
        assertEquals(45.01, box.north, 1e-6)
        // 1.1 km is wider in longitude than in latitude at 45° N.
        assertTrue(6.8 - box.west > 0.014 && 6.8 - box.west < 0.0142)
        assertTrue(box.east > 6.914)
    }
}
