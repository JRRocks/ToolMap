package fr.toolmap.core.layers

import fr.toolmap.core.terrain.TerrainMask
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Slopes and aspects of a layer (P41.1): its mask, its favourite, its stack. */
class TerrainConditionsTest {
    private val layer = LayerConfig(id = "l1", sourceId = "opensnowmap")

    @Test
    fun `slopes and aspects make a mask without an elevation band`() {
        assertEquals(
            TerrainMask(null, null, minSlope = 35),
            LayerElevation.maskOf(layer.copy(displayMinSlope = 35)),
        )
        assertEquals(
            TerrainMask(null, null, aspects = 0x87),
            LayerElevation.maskOf(layer.copy(displayAspects = 0x87)),
        )
        // 0° and all eight aspects are no condition.
        assertNull(LayerElevation.maskOf(layer.copy(displayMinSlope = 0, displayAspects = 0xFF)))
        assertEquals(
            TerrainMask(null, null, maxSlope = 45),
            LayerElevation.maskOf(layer.copy(displayMinSlope = 0, displayMaxSlope = 45)),
        )
    }

    @Test
    fun `with OU a slope band is drawn at the other zooms`() {
        val or = layer.copy(displayMinZoom = 8, displayMaxZoom = 14, displayMinSlope = 30, rangeLogic = RangeLogic.OR)
        assertFalse(LayerElevation.limitsZoom(or))
        assertEquals(8..14, LayerElevation.maskOf(or)?.whole)
        assertTrue(LayerElevation.limitsZoom(or.copy(rangeLogic = RangeLogic.AND)))
    }

    @Test
    fun `the stack keeps slopes in 0 to 60 degrees and the minimum below the maximum`() {
        var stack = LayerStack(listOf(layer))
        stack = stack.setSlopeRange("l1", 70, 20)
        assertEquals(60, stack.layers[0].displayMinSlope)
        assertEquals(60, stack.layers[0].displayMaxSlope)
        stack = stack.setSlopeRange("l1", -5, null)
        assertEquals(0, stack.layers[0].displayMinSlope)
        assertNull(stack.layers[0].displayMaxSlope)
        assertEquals(0x81, stack.setAspects("l1", 0x181).layers[0].displayAspects)
    }

    @Test
    fun `a favourite saved before slopes reads as before`() {
        val old =
            """{"id":"f1","name":"Rando","layers":[{"sourceId":"OSMSNOWM","displayMinElevation":1550}]}"""
        val workspace = assertNotNull(WorkspaceCodec.decodeOrNull(old))
        val applied = workspace.toStack { true }.stack.layers.single()
        assertNull(applied.displayMinSlope)
        assertNull(applied.displayMaxSlope)
        assertEquals(0, applied.displayAspects)
        assertEquals(TerrainMask(1550, null), LayerElevation.maskOf(applied))
    }

    @Test
    fun `a favourite keeps slopes and aspects, and sees them changed`() {
        val stack = LayerStack(listOf(layer.copy(displayMinSlope = 30, displayAspects = 0x83)))
        val workspace = Workspace.of("f1", "Pentes", stack)
        val back = assertNotNull(WorkspaceCodec.decodeOrNull(WorkspaceCodec.encode(workspace)))
        assertEquals(workspace, back)
        assertTrue(back.matches(back.toStack { true }.stack))
        val changed = stack.setAspects("l1", 0x01)
        assertFalse(back.matches(changed))
        assertEquals(setOf(LayerField.ELEVATION), Workspace.changedFields(back.layers[0], changed.layers[0]))
    }
}
