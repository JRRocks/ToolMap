package fr.toolmap.core.track

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The name of a waypoint shrinks with its icon when zooming out, down to a readable floor (2026-12-21). */
class IconZoomLabelTest {
    @Test
    fun `full size where the icon is full size, the icon's shrink above the floor, the floor below`() {
        assertEquals(13.0, IconZoom.labelSize(13.0, 1.0), 1e-9)
        assertEquals(13.0, IconZoom.labelSize(13.0, IconZoom.factor(3.0, IconZoom.NEVER)), 1e-9)
        assertEquals(13.0 * 0.75, IconZoom.labelSize(13.0, 0.75), 1e-9)
        assertEquals(IconZoom.MIN_LABEL_SP, IconZoom.labelSize(13.0, 0.5), 1e-9)
        assertEquals(IconZoom.MIN_LABEL_SP, IconZoom.labelSize(13.0, IconZoom.MIN_FACTOR), 1e-9)
        // A small placemark size already writes the names under the floor: they keep that size, never grow.
        assertEquals(7.0, IconZoom.labelSize(7.0, 1.0), 1e-9)
        assertEquals(7.0, IconZoom.labelSize(7.0, IconZoom.MIN_FACTOR), 1e-9)
    }

    @Test
    fun `at random sizes and zooms, the name stays between the floor and its full size and follows the zoom`() {
        val random = Random(20261221)
        repeat(5_000) {
            val full = 4.0 + random.nextDouble() * 30.0
            val fz = random.nextInt(IconZoom.ZOOMS.first, IconZoom.ZOOMS.last + 1)
            val z1 = random.nextDouble() * 22.0
            val z2 = z1 + random.nextDouble() * (22.0 - z1)
            val a = IconZoom.labelSize(full, IconZoom.factor(z1, fz))
            val b = IconZoom.labelSize(full, IconZoom.factor(z2, fz))
            val floor = minOf(IconZoom.MIN_LABEL_SP, full)
            assertTrue(a >= floor - 1e-9 && a <= full + 1e-9, "full $full, fz $fz, zoom $z1: $a")
            assertTrue(a <= b + 1e-9, "the name never grows when zooming out: $a at $z1, $b at $z2")
            // Never smaller than the icon's own shrink would make it.
            assertTrue(a >= full * IconZoom.factor(z1, fz) - 1e-9)
            if (z1 >= fz) assertEquals(full, a, 1e-9)
        }
    }
}
