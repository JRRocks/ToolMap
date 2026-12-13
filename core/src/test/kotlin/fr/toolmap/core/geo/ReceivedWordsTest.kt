package fr.toolmap.core.geo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReceivedWordsTest {
    @Test
    fun `the words of a text without position`() {
        val text = "Parking du Pic Blanc demain 8h https://maps.app.goo.gl/7Kq2wX"
        val found = PositionExtractor.extract(text)
        assertEquals(0, found.positions.size)
        assertEquals("Pic Blanc", ReceivedWords.of(text, found.unresolved))
        assertEquals("Google Maps", ReceivedWords.shortLinkApp(found.unresolved!!.text))
        assertEquals("Grenoble", ReceivedWords.of("Grenoble demain", null))
        assertEquals("on se voit demain", ReceivedWords.of("on se voit demain à 8h, bises", null))
        assertEquals("Lac Blanc", ReceivedWords.of("x", UnresolvedLink("geo:0,0?q=Lac%20Blanc", " Lac Blanc ")))
        assertNull(ReceivedWords.of("12:30 https://maps.app.goo.gl/7Kq2wX", null))
        assertEquals("Plans", ReceivedWords.shortLinkApp("https://maps.apple/p/abc"))
        assertNull(ReceivedWords.shortLinkApp("https://example.org"))
        assertEquals("Sommet", ReceivedWords.of("Sommet 33RC+R4", null))
    }
}
