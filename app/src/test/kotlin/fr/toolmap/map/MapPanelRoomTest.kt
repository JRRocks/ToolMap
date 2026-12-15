package fr.toolmap.map

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * How high a panel of the map rises above the bar, and where the buttons of the right go (question 10 of the test
 * version, answer A, 2026-12-15: « à côté des pastilles »). Pixels, from the top of the screen.
 */
class MapPanelRoomTest {
    private fun maxHeight(
        beside: Boolean,
        endHeight: Int = END,
        panelBottom: Int = PANEL_BOTTOM,
        most: Int = 900,
    ) = ChromePlacement.mapPanelMaxHeight(
        panelBottom = panelBottom,
        roomTop = ROOM_TOP,
        pillsBottom = PILLS_BOTTOM,
        beside = beside,
        endHeight = endHeight,
        creditsHeight = CREDITS,
        creditsGap = CREDITS_GAP,
        gap = GAP,
        least = LEAST,
        most = most,
    )

    @Test
    fun `beside the pills the buttons rise to the top, and the panel stops under the pills and a line of credits`() {
        val height = maxHeight(beside = true)
        // 400 - 170 - 8 - 20 - 6: the credits just under the pills.
        assertEquals(196, height)
        val panelTop = PANEL_BOTTOM - height
        assertTrue(panelTop - CREDITS_GAP - CREDITS >= PILLS_BOTTOM + GAP, "credits over the pills")
        assertTrue(panelTop - GAP - END >= ROOM_TOP, "buttons over the top of the screen")
        assertTrue(ChromePlacement.endFitsAbovePanel(panelTop, ROOM_TOP, PILLS_BOTTOM, true, END, GAP))
    }

    @Test
    fun `when the pills leave them no width the buttons stand under the pills and the panel stops lower`() {
        val height = maxHeight(beside = false, panelBottom = 600)
        // 600 - 170 - 8 - 120 - 8.
        assertEquals(294, height)
        val panelTop = 600 - height
        assertTrue(panelTop - GAP - END >= PILLS_BOTTOM + GAP, "buttons over the pills")
        assertTrue(ChromePlacement.endFitsAbovePanel(panelTop, ROOM_TOP, PILLS_BOTTOM, false, END, GAP))
    }

    @Test
    fun `on the smallest screens the panel keeps its least height and the buttons make way while it is open`() {
        val height = maxHeight(beside = false)
        assertEquals(LEAST, height)
        assertFalse(ChromePlacement.endFitsAbovePanel(PANEL_BOTTOM - height, ROOM_TOP, PILLS_BOTTOM, false, END, GAP))
    }

    @Test
    fun `a tall screen keeps the height the panels had`() {
        assertEquals(900, maxHeight(beside = true, panelBottom = 1700))
        assertEquals(900, maxHeight(beside = false, panelBottom = 1700))
    }

    @Test
    fun `without buttons on the right only the credits stop the panel`() {
        assertEquals(196, maxHeight(beside = false, endHeight = 0))
        assertTrue(ChromePlacement.endFitsAbovePanel(PANEL_BOTTOM - 196, ROOM_TOP, PILLS_BOTTOM, false, 0, GAP))
    }

    @Test
    fun `the buttons go beside the pills only when the pills leave them the width`() {
        assertTrue(ChromePlacement.endBesidePills(pillsRight = 0, endLeft = 250, gap = GAP))
        assertTrue(ChromePlacement.endBesidePills(pillsRight = 242, endLeft = 250, gap = GAP))
        assertFalse(ChromePlacement.endBesidePills(pillsRight = 243, endLeft = 250, gap = GAP))
    }

    private companion object {
        const val PANEL_BOTTOM = 400
        const val ROOM_TOP = 12
        const val PILLS_BOTTOM = 170
        const val END = 120
        const val CREDITS = 20
        const val CREDITS_GAP = 6
        const val GAP = 8
        const val LEAST = 160
    }
}
