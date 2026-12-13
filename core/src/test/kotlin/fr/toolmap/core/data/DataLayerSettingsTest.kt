package fr.toolmap.core.data

import fr.toolmap.core.elevation.ElevationMask
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.BlendRecipe
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.StackToStyle
import fr.toolmap.core.layers.StyleSources
import fr.toolmap.core.layers.Workspace
import fr.toolmap.core.layers.WorkspaceCodec
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Data layers (P41.12, ADR-171): their `toolmap-data:` server and their settings, kept and sent with their tiles. */
class DataLayerSettingsTest {
    private val quietude =
        TileSource(
            id = "quietude",
            name = "Zones de quiétude de la faune",
            isLayer = true,
            levels = listOf(LevelDef(ZoomSet.range(0, 19), listOf(DataRef.server("quietude")))),
        )
    private val osm =
        TileSource(id = "osm", name = "OSM", levels = listOf(LevelDef(ZoomSet.range(0, 19), listOf("https://x/{\$z}"))))

    @Test
    fun `a data server names its set and has no tile server`() {
        assertEquals("toolmap-data:quietude", DataRef.server("quietude"))
        assertEquals("reseau", DataRef.parse("toolmap-data:reseau"))
        assertNull(DataRef.parse("toolmap-data:"))
        assertNull(DataRef.parse("toolmap-data:../x"))
        assertNull(DataRef.parse("https://example.org/{\$z}"))
        assertEquals("quietude", quietude.dataSet)
        assertTrue(quietude.isData)
        assertFalse(quietude.levels.single().hasServer)
        assertFalse(osm.isData)
        assertTrue(osm.levels.single().hasServer)
    }

    @Test
    fun `the settings travel in the source of the style, after the band`() {
        assertEquals("quietude?data=month%3D12%26pr%3Dall", StyleSources.id("quietude", null, "month=12&pr=all"))
        assertEquals(
            "quietude?alt=1000,&data=month%3D3",
            StyleSources.id("quietude", ElevationMask(1000, null), "month=3"),
        )
        assertEquals("osm", StyleSources.id("osm", null, null))
        assertEquals("quietude", StyleSources.sourceOf("quietude?data=month%3D12"))
        val layer = LayerConfig("l1", "quietude", dataParams = "month=12")
        val applied = StackToStyle.desired(LayerStack(listOf(layer))) { true }.single()
        assertEquals("quietude?data=month%3D12", applied.sourceId)
    }

    @Test
    fun `a blend recipe keeps the settings of each data layer and reads older recipes`() {
        val net = LayerConfig("b", "reseau", blend = BlendMode.MULTIPLY, dataParams = "mode=auto&use=voix")
        val recipe = assertNotNull(BlendRecipe.of(LayerStack(listOf(LayerConfig("a", "osm"), net)), net))
        val back = assertNotNull(BlendRecipe.parse(recipe.query()))
        assertEquals("mode=auto&use=voix", back.parts.last().dataParams)
        assertNull(back.parts.first().dataParams)
        assertFalse(recipe.query().contains('&'))
        // A recipe written before the field existed has 15 fields at most.
        assertNull(assertNotNull(BlendRecipe.parse("blend=osm;ign,multiply")).parts.last().dataParams)
    }

    @Test
    fun `a favorite keeps the settings of its data layers`() {
        val stack = LayerStack(listOf(LayerConfig("l1", "osm"), LayerConfig("l2", "quietude", dataParams = "month=6")))
        val favorite = Workspace.of("f1", "Été", stack)
        val decoded = assertNotNull(WorkspaceCodec.decodeOrNull(WorkspaceCodec.encode(favorite)))
        assertEquals("month=6", decoded.layers.last().dataParams)
        assertEquals("month=6", decoded.toStack { true }.stack.layers.last().dataParams)
        // A favorite written before the field existed reads it as the defaults.
        val old = """{"id":"f2","name":"Vieux","layers":[{"sourceId":"osm"}]}"""
        assertNull(assertNotNull(WorkspaceCodec.decodeOrNull(old)).layers.single().dataParams)
    }
}
