package fr.toolmap.core.maps

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PurgeZoomsTest {
    // About 2.6 km by 2.4 km around Chamonix: one tile of zoom 13 is about 3.3 km wide there.
    private val frame = AreaSelection(6.85, 45.90, 6.885, 45.925)

    @Test
    fun `the range starts at the first zoom where the frame covers 2 x 2 tiles`() {
        // Zoom 14: 1.6 tiles across; zoom 15: 3.2 tiles across and 3.2 down.
        assertEquals(1.59, PurgeZooms.tilesAcross(frame, 14), 0.01)
        assertEquals(15..17, PurgeZooms.defaultRange(frame, (7..17).toSet()))
    }

    @Test
    fun `the range ends at the deepest stored zoom and starts at a stored one`() {
        assertEquals(16..16, PurgeZooms.defaultRange(frame, setOf(7, 12, 16)))
        assertEquals(15..18, PurgeZooms.defaultRange(frame, setOf(7, 15, 18)))
    }

    @Test
    fun `a frame too small for 2 x 2 tiles keeps the deepest zoom only`() {
        val tiny = AreaSelection(6.85, 45.90, 6.8501, 45.9001)
        assertEquals(17..17, PurgeZooms.defaultRange(tiny, (7..17).toSet()))
    }

    @Test
    fun `nothing stored offers nothing`() {
        assertNull(PurgeZooms.defaultRange(frame, emptySet()))
    }
}
