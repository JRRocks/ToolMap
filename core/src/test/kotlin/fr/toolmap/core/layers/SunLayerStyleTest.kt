package fr.toolmap.core.layers

import fr.toolmap.core.datalayer.DataLegend
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The sun layer « Ombre du soleil » in the stack (relief spec § 13, P41.4.5): its tiles carry the sun of the current
 * 5-minute step (`ReliefTiles.nowQuery`), and without a sun (night, or the « Soleil et vue » tool drawing its own
 * shadow) the layer is hidden and asks for nothing. Joined by the P41 test version (relief report § 37, point 1 b).
 */
class SunLayerStyleTest {
    private val sun = DataLegend.SUN_SOURCE_ID
    private val stack = LayerStack(listOf(LayerConfig("base", "osm"), LayerConfig("sun", sun)))

    @Test
    fun `the shadow of now carries the sun of its step in its own source`() {
        val applied = StackToStyle.desired(stack, sunQuery = "sun=1526,167") { true }.single { it.id == "sun" }
        assertEquals("relief-shadow?sun=1526,167", applied.sourceId)
        assertEquals(sun, StyleSources.sourceOf(applied.sourceId))
        assertEquals("sun=1526,167", StyleSources.queryOf(applied.sourceId))
        assertTrue(applied.props.visible)
    }

    @Test
    fun `a new step is a new source, whose tiles are asked again`() {
        val before = StackToStyle.desired(stack, sunQuery = "sun=1526,167") { true }.single { it.id == "sun" }
        val after = StackToStyle.desired(stack, sunQuery = "sun=1550,165") { true }.single { it.id == "sun" }
        assertTrue(before.sourceId != after.sourceId)
    }

    @Test
    fun `without a sun the layer is hidden and keeps a plain source`() {
        val applied = StackToStyle.desired(stack, sunQuery = null) { true }.single { it.id == "sun" }
        assertFalse(applied.props.visible)
        assertEquals(sun, applied.sourceId)
        // Nothing changes for the other layers.
        val base = StackToStyle.desired(stack, sunQuery = null) { true }.single { it.id == "base" }
        assertEquals(StackToStyle.desired(stack, sunQuery = "sun=1526,167") { true }.single { it.id == "base" }, base)
        assertTrue(base.props.visible)
    }

    @Test
    fun `a layer the user hid stays hidden, sun or not`() {
        val hidden = LayerStack(listOf(LayerConfig("sun", sun, visible = false)))
        assertFalse(StackToStyle.desired(hidden, sunQuery = "sun=1526,167") { true }.single().props.visible)
    }

    @Test
    fun `its opacity is the layer's, like any map`() {
        val faint = LayerStack(listOf(LayerConfig("sun", sun, opacity = 0.6f)))
        assertEquals(0.6f, StackToStyle.desired(faint, sunQuery = "sun=1526,167") { true }.single().props.opacity)
    }
}
