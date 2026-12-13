package fr.toolmap.core.layers

import kotlinx.serialization.json.Json
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The season of a layer (P41.2.4, spec § 7): the days of the year, the style, the favorites. */
class LayerSeasonTest {
    private fun day(text: String) = LocalDate.parse(text)

    @Test
    fun `a winter season runs over 1 January`() {
        val winter = Season.WINTER
        assertTrue(winter.contains(day("2027-01-01")))
        assertTrue(winter.contains(day("2026-12-01")))
        assertTrue(winter.contains(day("2027-04-30")))
        assertFalse(winter.contains(day("2027-05-01")))
        assertFalse(winter.contains(day("2026-11-30")))
        // A summer season does not: 1 January is out of it.
        assertFalse(Season.SUMMER.contains(day("2027-01-01")))
        assertTrue(Season.SUMMER.contains(day("2027-06-01")))
        assertTrue(Season.SUMMER.contains(day("2027-09-30")))
    }

    @Test
    fun `29 February is a day like the others, met only in leap years`() {
        val leap = day("2028-02-29")
        assertTrue(Season.BULLETINS.contains(leap))
        assertTrue(Season.WINTER.contains(leap))
        assertFalse(Season.SUMMER.contains(leap))
        // A season ending on 29 February ends on 28 February in other years.
        val toLeap = Season.of(2, 1, 2, 29)
        assertTrue(toLeap.contains(leap))
        assertTrue(toLeap.contains(day("2027-02-28")))
        assertFalse(toLeap.contains(day("2027-03-01")))
        assertFalse(toLeap.contains(day("2028-03-01")))
        // One starting on it starts on 1 March in other years.
        val fromLeap = Season.of(2, 29, 3, 31)
        assertTrue(fromLeap.contains(leap))
        assertFalse(fromLeap.contains(day("2027-02-28")))
        assertTrue(fromLeap.contains(day("2027-03-01")))
        // A one-day season.
        assertTrue(Season.of(1, 1, 1, 1).contains(day("2030-01-01")))
        assertFalse(Season.of(1, 1, 1, 1).contains(day("2030-01-02")))
    }

    @Test
    fun `the days of the year are checked, 29 February included`() {
        assertTrue(Season.isDay(229))
        assertTrue(Season.isDay(101))
        assertTrue(Season.isDay(1231))
        assertFalse(Season.isDay(230))
        assertFalse(Season.isDay(431))
        assertFalse(Season.isDay(1301))
        assertFalse(Season.isDay(100))
        assertEquals(12, Season.WINTER.fromMonth)
        assertEquals(1, Season.WINTER.fromDay)
        assertEquals(4, Season.WINTER.toMonth)
        assertEquals(30, Season.WINTER.toDay)
    }

    private val winterLayer = LayerConfig("l1", "osm", displayMinZoom = 13, displaySeason = Season.WINTER)
    private val july = day("2027-07-14")
    private val january = day("2027-01-01")

    @Test
    fun `out of season the layer is off, with ET or without a zoom range`() {
        assertTrue(LayerSeason.inSeason(winterLayer, january))
        assertFalse(LayerSeason.inSeason(winterLayer, july))
        assertTrue(LayerSeason.inSeason(winterLayer, null))
        assertTrue(LayerSeason.hidden(winterLayer, july))
        assertFalse(LayerSeason.isDrawnAt(winterLayer, 14.0, july))
        assertTrue(LayerSeason.isDrawnAt(winterLayer, 14.0, january))
        assertFalse(LayerSeason.isDrawnAt(winterLayer, 12.0, january))
        val noZoom = winterLayer.copy(displayMinZoom = null, rangeLogic = RangeLogic.OR)
        assertTrue(LayerSeason.hidden(noZoom, july))
        assertTrue(LayerSeason.isDrawnAt(noZoom, 5.0, january))
        // A layer without a season is always in it.
        assertFalse(LayerSeason.hidden(LayerConfig("l2", "osm"), july))
    }

    @Test
    fun `with OU, the zoom range shows it whole out of season, every zoom in season`() {
        val or = winterLayer.copy(rangeLogic = RangeLogic.OR)
        assertFalse(LayerSeason.hidden(or, july))
        assertTrue(LayerSeason.limitsZoom(or, july))
        assertTrue(LayerSeason.isDrawnAt(or, 14.0, july))
        assertFalse(LayerSeason.isDrawnAt(or, 10.0, july))
        assertFalse(LayerSeason.limitsZoom(or, january))
        assertTrue(LayerSeason.isDrawnAt(or, 10.0, january))
    }

    @Test
    fun `the style turns the layer off out of season, nothing in the tile URL`() {
        val stack = LayerStack(listOf(LayerConfig("base", "osm"), winterLayer))

        fun applied(today: LocalDate?) = StackToStyle.desired(stack, today = today) { true }.first { it.id == "l1" }
        assertFalse(applied(july).props.visible)
        assertTrue(applied(january).props.visible)
        assertTrue(applied(null).props.visible)
        assertEquals(applied(january).sourceId, applied(july).sourceId)
        // OU out of season: the zoom range comes back.
        val or = LayerStack(listOf(winterLayer.copy(rangeLogic = RangeLogic.OR)))
        val outOf = StackToStyle.desired(or, today = july) { true }.single()
        val inside = StackToStyle.desired(or, today = january) { true }.single()
        assertTrue(outOf.props.visible)
        assertNotNull(outOf.props.minZoom)
        assertNull(inside.props.minZoom)
    }

    @Test
    fun `the season is kept with the layer and its favorite`() {
        val json = Json.encodeToString(LayerConfig.serializer(), winterLayer)
        assertEquals(winterLayer, Json.decodeFromString(LayerConfig.serializer(), json))
        val old = Json.decodeFromString(LayerConfig.serializer(), """{"id":"l1","sourceId":"osm"}""")
        assertNull(old.displaySeason)
        val favorite = Workspace.of("w", "Hiver", LayerStack(listOf(winterLayer)))
        assertEquals(Season.WINTER, favorite.layers.single().displaySeason)
        val back = favorite.toStack { true }.stack.layers.single()
        assertEquals(Season.WINTER, back.displaySeason)
        assertTrue(winterLayer.hasDisplayConditions)
        val summer = LayerStack(listOf(winterLayer)).setSeason("l1", Season.SUMMER)
        assertEquals(Season.SUMMER, summer.layers[0].displaySeason)
    }
}
