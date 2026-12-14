package fr.toolmap.data.relief

import fr.toolmap.core.datalayer.DataLegend
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.StackToStyle
import fr.toolmap.core.layers.StyleSources
import fr.toolmap.data.tiles.TileHost
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * The sun layer of the stack asks the tiles the tool asks for the same sun (relief spec § 13): the address the map
 * builds from its style source (`StyleApplier`: template of the source, then its query) is that of
 * [ReliefTiles.shadowTemplate], served by the interceptor before any lookup in the catalogue, with the same cache.
 * Joined by the P41 test version (relief report § 37, point 1 b).
 */
class SunLayerTilesTest {
    /** 2025-12-09 12:03 UTC, the date of the legend's example (`LegendPanelTest`), at Chamonix. */
    private val noon = 1_765_281_780_000L
    private val lat = 45.92
    private val lon = 6.87

    @Test
    fun `the layer of the stack asks the shadow tiles of the tool for the sun of now`() {
        val query = assertNotNull(ReliefTiles.nowQuery(noon, lat, lon))
        val stack = LayerStack(listOf(LayerConfig("sun", DataLegend.SUN_SOURCE_ID)))
        val styleId = StackToStyle.desired(stack, sunQuery = query) { true }.single().sourceId
        val template =
            TileHost.templateFor(StyleSources.sourceOf(styleId)) +
                StyleSources.queryOf(styleId)?.let { "?$it" }.orEmpty()
        assertEquals(ReliefTiles.shadowTemplate(ReliefTiles.sunAt(noon, lat, lon)), template)
    }

    @Test
    fun `within one step of 5 minutes the query does not change, at the next it does`() {
        val step = ReliefTiles.STEP_MS
        val start = Math.floorDiv(noon, step) * step
        assertEquals(ReliefTiles.nowQuery(start, lat, lon), ReliefTiles.nowQuery(start + step - 1, lat, lon))
        assertNotEquals(ReliefTiles.nowQuery(start, lat, lon), ReliefTiles.nowQuery(start + step, lat, lon))
    }

    @Test
    fun `at night there is no query, so the layer is hidden`() {
        // 2025-12-09 23:00 UTC: the sun is down at Chamonix.
        val night = noon + 11 * 3_600_000L - 3 * 60_000L
        assertNull(ReliefTiles.nowQuery(night, lat, lon))
        val stack = LayerStack(listOf(LayerConfig("sun", DataLegend.SUN_SOURCE_ID)))
        assertEquals(false, StackToStyle.desired(stack, sunQuery = null) { true }.single().props.visible)
    }
}
