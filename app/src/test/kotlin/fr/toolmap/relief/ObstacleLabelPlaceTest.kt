package fr.toolmap.relief

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObstacleLabelPlaceTest {
    private val canvas = Size(600f, 300f)

    private fun box(
        p: Offset,
        w: Float = 80f,
        h: Float = 30f,
    ) = Rect(p, Size(w, h))

    @Test
    fun aboveThePinWhenFree() {
        val p = obstacleLabelPlace(Offset(300f, 150f), Offset(300f, 162f), 80f, 30f, 18f, canvas, emptyList())
        assertEquals(Offset(260f, 102f), p)
    }

    @Test
    fun neverOverA() {
        // The obstacle close to A: its label above the pin would fall on A's altitude.
        val aLabel = Rect(Offset(40f, 80f), Size(90f, 30f))
        val head = Offset(90f, 140f)
        val p = obstacleLabelPlace(head, head.copy(y = 152f), 80f, 30f, 18f, canvas, listOf(aLabel))
        assertTrue(box(p).intersect(aLabel).let { it.width <= 0f || it.height <= 0f })
        assertTrue(p.x >= 0f && p.y >= 0f && p.x + 80f <= canvas.width && p.y + 30f <= canvas.height)
    }

    @Test
    fun clearOfABadgesAndTopWhenNoRoomAbove() {
        val aLabel = Rect(Offset(40f, 0f), Size(90f, 30f))
        val badgeA = Rect(Offset(16f, 40f), 24f)
        val head = Offset(70f, 20f)
        val p = obstacleLabelPlace(head, head.copy(y = 32f), 80f, 30f, 18f, canvas, listOf(aLabel, badgeA))
        for (r in listOf(aLabel, badgeA)) {
            val o = box(p).intersect(r)
            assertTrue("$p over $r", o.width <= 0f || o.height <= 0f)
        }
    }
}
