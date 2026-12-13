package fr.toolmap.core.quiet

import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.LonLatBox
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The quiet zones of Biodiv'Sports (P41.13.1): the answer read, periods, shapes, the grid of the index. */
class QuietZonesTest {
    private fun sample(): String =
        javaClass.getResourceAsStream("/biodiv-sports-sensitivearea.json")!!.bufferedReader().use { it.readText() }

    @Test
    fun `an answer of the service is read, the broken features left out`() {
        val page = BiodivSportsParser.parseZones(sample())
        assertEquals(listOf(101L, 102L), page.zones.map { it.zone.id })
        assertEquals(2, page.skipped)
        assertTrue(page.next!!.contains("page=2"))
        val tetras = page.zones[0].zone
        assertEquals("Tétras-lyre", tetras.name)
        assertEquals(
            "Restez sur les itinéraires balisés.\nPas de chien en liberté : l'oiseau est fragile en hiver.",
            tetras.description,
        )
        assertEquals(listOf(1, 2), tetras.practices)
        assertEquals("LPO Auvergne-Rhône-Alpes", tetras.structure)
        assertEquals("2026-11-04", tetras.updated)
        assertFalse(tetras.isRegulatory)
        assertTrue(tetras.inForce(12))
        assertTrue(tetras.inForce(6))
        assertFalse(tetras.inForce(7))
        val reserve = page.zones[1].zone
        assertEquals("Réserve naturelle des Aiguilles Rouges", reserve.name)
        assertTrue(reserve.isRegulatory)
        assertNull(reserve.structure)
        assertNull(reserve.infoUrl)
        assertEquals(listOf(3), reserve.practices)
        assertEquals(listOf("Survol interdit"), reserve.rules)
        assertEquals(2, reserve.shape.polygons.size)
        // The feature kept in the store reads again the same.
        assertEquals("Tétras-lyre", BiodivSportsParser.parseZone(page.zones[0].json).name)
    }

    @Test
    fun `an answer that is not a collection is refused`() {
        assertFailsWith<QuietFormatException> { BiodivSportsParser.parseZones("<html>Bad gateway</html>") }
        assertFailsWith<QuietFormatException> { BiodivSportsParser.parseZones("""{"detail":"Not found."}""") }
        assertFailsWith<QuietFormatException> { BiodivSportsParser.parseZones("[]") }
    }

    @Test
    fun `the practices of the service`() {
        val text = """{"count":2,"results":[{"id":1,"name":"Terrestre"},{"id":2,"name":{"fr":"Vertical"}},{"x":1}]}"""
        assertEquals(
            listOf(QuietPractice(1, "Terrestre"), QuietPractice(2, "Vertical")),
            BiodivSportsParser.parsePractices(text),
        )
    }

    @Test
    fun `a point in a polygon, its holes and a multipolygon`() {
        val page = BiodivSportsParser.parseZones(sample())
        val tetras = page.zones[0].zone.shape
        assertTrue(tetras.contains(6.862, 45.922))
        assertFalse(tetras.contains(6.87, 45.93), "in the hole")
        assertFalse(tetras.contains(6.89, 45.93), "outside")
        val reserve = page.zones[1].zone.shape
        assertTrue(reserve.contains(6.808, 45.951))
        assertTrue(reserve.contains(6.828, 45.951))
        assertFalse(reserve.contains(6.815, 45.951), "between the two")
        assertEquals(LonLatBox(6.86, 45.92, 6.88, 45.94), tetras.box)
    }

    @Test
    fun `periods across the year`() {
        val decToJun = QuietPeriod.maskOf(List(12) { it < 6 || it == 11 })!!
        assertEquals(listOf(MonthRun(12, 6)), QuietPeriod.runs(decToJun))
        assertTrue(QuietPeriod.contains(decToJun, 1))
        assertFalse(QuietPeriod.contains(decToJun, 9))
        assertEquals(listOf(MonthRun(1, 12)), QuietPeriod.runs(QuietPeriod.ALL_MONTHS))
        assertEquals(emptyList(), QuietPeriod.runs(0))
        val two = QuietPeriod.maskOf(List(12) { it == 2 || it == 3 || it == 8 })!!
        assertEquals(listOf(MonthRun(9, 9), MonthRun(3, 4)), QuietPeriod.runs(two).sortedBy { it.first }.reversed())
        assertNull(QuietPeriod.maskOf(listOf(true)))
        assertFalse(QuietPeriod.contains(decToJun, 13))
    }

    @Test
    fun `the practices kept`() {
        val zone = BiodivSportsParser.parseZones(sample()).zones[0].zone
        assertTrue(zone.concerns(emptySet()))
        assertTrue(zone.concerns(setOf(2, 4)))
        assertFalse(zone.concerns(setOf(3)))
    }

    @Test
    fun `the cells of the index`() {
        val chamonix = DataGrid.cellAt(6.87, 45.92)
        assertEquals(DataCell(531, 364), chamonix)
        assertEquals(listOf(chamonix), DataGrid.cellsOf(LonLatBox(6.86, 45.91, 6.88, 45.93)))
        assertEquals(6, DataGrid.cellsOf(LonLatBox(6.5, 45.5, 7.0, 45.9)).size)
        assertEquals(listOf(chamonix), DataGrid.cellsOfTile(14, 8504, 5834))
        assertTrue(DataGrid.boxOf(chamonix).contains(6.87, 45.92))
    }

    @Test
    fun `the nearest point of the edge, from outside and from inside a hole`() {
        val tetras = BiodivSportsParser.parseZones(sample()).zones[0].zone
        // West of the square 6.86 to 6.88: the nearest point is on its west edge, at the same latitude.
        val (lat, lon) = QuietGeometry.nearestEdge(tetras, 45.93, 6.85)!!
        assertEquals(45.93, lat, 1e-9)
        assertEquals(6.86, lon, 1e-9)
        assertFalse(tetras.shape.contains(6.85, 45.93))
        // In the hole (6.865 to 6.875): outside the zone, the nearest edge is the hole's.
        assertFalse(tetras.shape.contains(6.866, 45.93))
        assertEquals(6.865, QuietGeometry.nearestEdge(tetras, 45.93, 6.866)!!.second, 1e-9)
        // Beyond a corner: the corner itself.
        val corner = QuietGeometry.nearestEdge(tetras, 45.95, 6.89)!!
        assertEquals(45.94, corner.first, 1e-9)
        assertEquals(6.88, corner.second, 1e-9)
    }

    @Test
    fun `the HTML of the service is read, entities encoded twice included`() {
        assertEquals("Zone où l'on passe", Html.toText("<p>Zone o&amp;ugrave; l&#x27;on passe</p>"))
        assertEquals(
            "Été «\u00A0calme » – œufs…",
            Html.decode("&Eacute;t&eacute; &laquo;&nbsp;calme &raquo; &ndash; &oelig;ufs&hellip;"),
        )
        assertEquals("A & B &unknown; &#0;", Html.decode("A &amp; B &unknown; &#0;"))
    }

    @Test
    fun `the practices take their French labels`() {
        assertEquals("Aérien", QuietPractice.label("Aerien"))
        assertEquals("Aérien", QuietPractice.label(" aérien "))
        assertEquals("Ski de randonnée", QuietPractice.label("Ski de randonnee"))
        assertEquals("Kitesurf", QuietPractice.label("kitesurf"))
    }
}
