package fr.toolmap.core.layers

import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.datalayer.DataLegend
import fr.toolmap.core.datalayer.DataSet
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WorkspaceTest {
    @Test
    fun `a workspace builds a stack with distinct ids in the listed order`() {
        val applied = topoPlanSlopes.toStack { true }
        assertEquals(listOf("ign-plan", "ign-scan25", "ign-pentes"), applied.stack.layers.map { it.sourceId })
        assertEquals(3, applied.stack.layers.map { it.id }.toSet().size)
        assertTrue(applied.skipped.isEmpty())
        assertEquals(0.5f, applied.stack.layers.last().opacity)
        assertEquals(8, applied.stack.layers[1].displayMinZoom)
        assertEquals(16, applied.stack.layers[1].displayMaxZoom)
    }

    @Test
    fun `a stack saved with the retired Rando Multi-Zoom map gets its maps back`() {
        val saved = LayerStack().add(Workspaces.RETIRED_RANDO_SOURCE).add("ign-pentes", opacity = 0.5f)
        val back = Workspaces.replaceRetired(saved) { it != Workspaces.RETIRED_RANDO_SOURCE }
        assertEquals(
            listOf("osm", "opentopomap", "ign-scan25", "osm", "ign-ortho", "ign-pentes", "ign-pentes"),
            back.layers.map { it.sourceId },
        )
        assertEquals((1..7).map { "${LayerStack.ID_PREFIX}$it" }, back.layers.map { it.id })
        assertEquals(12, back.layers[2].displayMinZoom)
        assertEquals(17, back.layers[2].displayMaxZoom)
        assertEquals(0.5f, back.layers.last().opacity)
        assertTrue(Workspaces.randoEte.matches(LayerStack(back.layers.dropLast(1))))
    }

    @Test
    fun `an imported copy of the Rando Multi-Zoom file keeps its layer`() {
        val saved = LayerStack().add(Workspaces.RETIRED_RANDO_SOURCE)
        assertEquals(saved, Workspaces.replaceRetired(saved) { true })
        val other = LayerStack().add("osm")
        assertEquals(other, Workspaces.replaceRetired(other) { false })
    }

    @Test
    fun `layers whose source is unknown are skipped and reported`() {
        val applied = topoPlanSlopes.toStack { it != "ign-plan" }
        assertEquals(listOf("ign-scan25", "ign-pentes"), applied.stack.layers.map { it.sourceId })
        assertEquals(listOf("ign-plan"), applied.skipped)
    }

    @Test
    fun `saving a stack and applying it gives the same layers`() {
        val stack =
            LayerStack()
                .add("osm")
                .add("ign-pentes", opacity = 0.4f)
                .let { it.setZoomRange(it.layers.last().id, 6, 14) }
                .let { it.setAdjustments(it.layers.first().id, 0.2f, -0.1f, 0.3f) }
        val workspace = Workspace.of("mine", "Ma pile", stack)
        val back = workspace.toStack { true }.stack
        assertEquals(stack.layers.map { it.copy(id = "") }, back.layers.map { it.copy(id = "") })
    }

    @Test
    fun `workspaces are written as JSON and read back`() {
        val original = topoPlanSlopes
        val decoded = assertNotNull(WorkspaceCodec.decodeOrNull(WorkspaceCodec.encode(original)))
        assertEquals(original, decoded)
        assertNull(WorkspaceCodec.decodeOrNull("not json"))
        assertNull(WorkspaceCodec.decodeOrNull(""))
    }

    @Test
    fun `only shipped presets are flagged as built in`() {
        assertTrue(Workspaces.randoHiver.isBuiltin)
        assertFalse(Workspace.of("mine", "x", LayerStack()).isBuiltin)
    }

    @Test
    fun `a workspace matches the stack it produced, whatever the layer ids`() {
        val stack = topoPlanSlopes.toStack { true }.stack
        assertTrue(topoPlanSlopes.matches(stack))
        assertTrue(topoPlanSlopes.matches(LayerStack(stack.layers.map { it.copy(id = "z${it.id}") })))
    }

    @Test
    fun `a change of opacity, order, visibility, range or colour breaks the match`() {
        val workspace = topoPlanSlopes
        val stack = workspace.toStack { true }.stack
        assertFalse(workspace.matches(stack.setOpacity("l3", 0.8f)))
        assertFalse(workspace.matches(stack.moveUp("l1")))
        assertFalse(workspace.matches(stack.setVisible("l2", false)))
        assertFalse(workspace.matches(stack.setZoomRange("l2", 9, 16)))
        assertFalse(workspace.matches(stack.setInverted("l2", true)))
        assertFalse(workspace.matches(stack.setHue("l2", 30f)))
        assertFalse(workspace.matches(stack.remove("l1")))
        // A hair of difference in a slider is not a change.
        assertTrue(workspace.matches(stack.setOpacity("l3", 0.502f)))
    }

    @Test
    fun `the hue survives saving, writing and applying a workspace, and an older favourite has none`() {
        val stack = LayerStack().add("osm").setHue("l1", -40f)
        val written = WorkspaceCodec.encode(Workspace.of("mine", "x", stack))
        val back = assertNotNull(WorkspaceCodec.decodeOrNull(written)).toStack { true }.stack
        assertEquals(-40f, back.layers.single().hue)
        val older = """{"id":"old","name":"Ancien","layers":[{"sourceId":"osm","saturation":0.2}]}"""
        assertEquals(0f, assertNotNull(WorkspaceCodec.decodeOrNull(older)).layers.single().hue)
    }

    @Test
    fun `the blend mode and tint survive saving, writing and applying a workspace, and count as colours`() {
        val stack =
            LayerStack()
                .add("osm")
                .add("ign-plan")
                .setBlend("l2", BlendMode.MULTIPLY)
                .setTint("l2", 0xFF3366CC.toInt(), 0.7f)
        val workspace = Workspace.of("mine", "x", stack)
        val back =
            assertNotNull(WorkspaceCodec.decodeOrNull(WorkspaceCodec.encode(workspace)))
                .toStack { true }
                .stack.layers
                .last()
        assertEquals(BlendMode.MULTIPLY, back.blend)
        assertEquals(0x3366CC, back.tint)
        assertEquals(0.7f, back.tintStrength)
        assertTrue(workspace.matches(stack))
        assertFalse(workspace.matches(stack.setBlend("l2", BlendMode.SCREEN)))
        assertFalse(workspace.matches(stack.setTint("l2", null, 0.7f)))
        assertEquals(
            setOf(LayerField.COLOURS),
            Workspace.changedFields(workspace.layers.last(), stack.setBlend("l2", BlendMode.HUE).layers.last()),
        )
        val older = """{"id":"old","name":"Ancien","layers":[{"sourceId":"osm"}]}"""
        assertEquals(BlendMode.NORMAL, assertNotNull(WorkspaceCodec.decodeOrNull(older)).layers.single().blend)
    }

    @Test
    fun `the inverted flag survives saving and applying a workspace`() {
        val stack = LayerStack().add("osm").setInverted("l1", true)
        val back = Workspace.of("mine", "x", stack).toStack { true }.stack
        assertEquals(true, back.layers.single().inverted)
    }

    @Test
    fun `the elevation band and its logic survive saving and applying a workspace`() {
        val stack =
            LayerStack().add(
                "opensnowmap",
            ).setZoomRange("l1", 8, 16).setElevationRange("l1", 1500, null, RangeLogic.OR)
        val workspace = Workspace.of("mine", "x", stack)
        val back =
            WorkspaceCodec.decodeOrNull(WorkspaceCodec.encode(workspace))!!.toStack {
                true
            }.stack.layers.single()
        assertEquals(1500, back.displayMinElevation)
        assertNull(back.displayMaxElevation)
        assertEquals(RangeLogic.OR, back.rangeLogic)
        assertTrue(workspace.matches(stack))
        assertFalse(workspace.matches(stack.setElevationRange("l1", 1600, null, RangeLogic.OR)))
        assertFalse(workspace.matches(stack.setElevationRange("l1", 1500, null, RangeLogic.AND)))
        // Without a zoom range, « ET » and « OU » draw the same thing.
        val bandOnly =
            Workspace.of(
                "b",
                "y",
                LayerStack().add("osm").setElevationRange("l1", 1500, null, RangeLogic.AND),
            )
        assertTrue(bandOnly.matches(LayerStack().add("osm").setElevationRange("l1", 1500, null, RangeLogic.OR)))
    }

    @Test
    fun `the snow line and the opacity of the bulletin survive a workspace and break the match`() {
        val stack =
            LayerStack().add("snowbase").add("ign-slopes")
                .update("l1") { it.copy(displayMinElevation = 1550, displaySnowLine = true) }
                .update("l2") { it.copy(bulletinOpacity = true) }
        val workspace = Workspace.of("mine", "x", stack)
        val back = WorkspaceCodec.decodeOrNull(WorkspaceCodec.encode(workspace))!!.toStack { true }.stack.layers
        assertTrue(back[0].displaySnowLine)
        assertTrue(back[1].bulletinOpacity)
        assertTrue(workspace.matches(stack))
        assertFalse(workspace.matches(stack.update("l1") { it.copy(displaySnowLine = false) }))
        assertFalse(workspace.matches(stack.update("l2") { it.copy(bulletinOpacity = false) }))
    }

    @Test
    fun `an old workspace file without the inverted flag still loads`() {
        val json = """{"id":"a","name":"Old","layers":[{"sourceId":"osm"}]}"""
        val workspace = assertNotNull(WorkspaceCodec.decodeOrNull(json))
        assertFalse(workspace.layers.single().inverted)
    }

    @Test
    fun `the shipped favorites are Rando été, Rando Hiver and Couverture, built in with layers and distinct ids`() {
        val all = Workspaces.builtin
        assertTrue(all.all { it.isBuiltin && it.layers.isNotEmpty() })
        assertEquals(all.size, all.map { it.id }.toSet().size)
        // ADR-107 renamed the author's two setups under their first ids; ADR-170 adds « Couverture » after them.
        assertEquals(listOf("Rando été", "Rando Hiver", "Couverture"), all.map { it.name })
        assertEquals(listOf("builtin-rando-multizoom", "builtin-sortie-ski", "builtin-couverture"), all.map { it.id })
    }

    @Test
    fun `Couverture stacks OpenStreetMap, the network in Produit, the risk, the quiet zones and the sun shadow`() {
        // Spec calques-donnees.md § 3.7, ADR-170: from the bottom of the stack up, the order it starts with.
        val couverture = Workspaces.couverture
        assertEquals(
            listOf("osm", DataSet.NETWORK.sourceId, RiskLayer.SOURCE_ID, DataSet.QUIET_ZONES.sourceId, "relief-shadow"),
            couverture.layers.map { it.sourceId },
        )
        assertEquals(DataLegend.SUN_SOURCE_ID, couverture.layers.last().sourceId)
        couverture.layers.forEach { layer ->
            assertTrue(layer.visible)
            assertEquals(1f, layer.opacity)
            // The settings the table gives are the defaults of each layer: nothing written in the favorite.
            assertEquals(null, layer.dataParams)
            assertEquals(null, layer.displayMinZoom)
            assertEquals(null, layer.displayMinElevation)
            assertEquals(
                if (layer.sourceId ==
                    DataSet.NETWORK.sourceId
                ) {
                    BlendMode.MULTIPLY
                } else {
                    BlendMode.NORMAL
                },
                layer.blend,
            )
        }
        // Applied, it gives the five layers in that order, the network as a layer just added from the catalogue.
        val stack = couverture.toStack { true }.stack
        assertEquals(couverture.layers.map { it.sourceId }, stack.layers.map { it.sourceId })
        assertEquals(BlendMode.MULTIPLY, stack.layers[1].blend)
    }
}
