package fr.toolmap.core.avalanche

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BannerHidingTest {
    @Test
    fun `a banner never put away is shown, whatever the level`() {
        assertFalse(BannerHiding.hidden(BannerHiding.SHOWN, 3))
        assertFalse(BannerHiding.hidden(BannerHiding.SHOWN, null))
        assertFalse(BannerHiding.reopens(BannerHiding.SHOWN, 5))
    }

    @Test
    fun `put away at level 3, it stays away at 3 and below, on any massif and without a level`() {
        val at = BannerHiding.hiddenAt(3)
        assertEquals(3, at)
        assertTrue(BannerHiding.hidden(at, 3))
        assertTrue(BannerHiding.hidden(at, 1))
        assertTrue(BannerHiding.hidden(at, null))
        assertFalse(BannerHiding.reopens(at, 3))
    }

    @Test
    fun `the level rising above that of the cross brings the banner back`() {
        val at = BannerHiding.hiddenAt(2)
        assertTrue(BannerHiding.reopens(at, 3))
        assertFalse(BannerHiding.hidden(at, 3))
    }

    @Test
    fun `the level kept is always 1 to 5, so that a banner put away is never taken for shown`() {
        assertEquals(1, BannerHiding.hiddenAt(null))
        assertEquals(1, BannerHiding.hiddenAt(0))
        assertEquals(5, BannerHiding.hiddenAt(7))
    }
}
