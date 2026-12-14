package fr.toolmap.core.datalayer

import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.BlendRecipe
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.LayerField
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.Season
import fr.toolmap.core.layers.StackToStyle
import fr.toolmap.core.layers.StyleSources
import fr.toolmap.core.layers.Workspace
import fr.toolmap.core.maps.GroupKind
import fr.toolmap.core.maps.MapCatalog
import fr.toolmap.core.source.BuiltinSources
import fr.toolmap.core.source.Credits
import fr.toolmap.core.source.TileSetIdentity
import fr.toolmap.core.source.TileSource
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The data layers of « Données ouvertes » (P41.12.1, ADR-171): settings, sources, legend, credits, favorites. */
class DataLayersTest {
    private val all = BuiltinSources.load() + DataLayers.sources

    private fun find(id: String) = all.firstOrNull { it.id == id }

    private val network = DataSet.NETWORK.sourceId
    private val quiet = DataSet.QUIET_ZONES.sourceId

    @Test
    fun `settings go and come back, escaped in a url`() {
        val params = DataParams.of("mode" to "calc", "op" to "sfr", "prat" to "ski,rando é&=")
        val text = params.encode()!!
        assertEquals(params, DataParams.parse(text))
        val escaped = DataParams.escape(text)
        assertTrue(escaped.all { it.isLetterOrDigit() || it in "-_.%" })
        assertEquals(text, DataParams.unescape(escaped))
        assertEquals(DataParams.EMPTY, DataParams.parse(null))
        assertNull(DataParams.EMPTY.encode())
        // A damaged pair is left out, the others are kept.
        assertEquals(DataParams.of("use" to "data"), DataParams.parse("=x&use=data&broken&op=%zz"))
        assertNull(DataParams.unescape("%4"))
    }

    @Test
    fun `a setting replaced keeps its place, removed falls back to its default`() {
        val params = DataParams.of("mode" to "calc", "op" to "sfr")
        assertEquals("mode=arcep&op=sfr", params.with("mode", "arcep").encode())
        assertEquals("op=sfr", params.with("mode", null).encode())
        assertEquals(NetworkParams.Mode.AUTO, NetworkParams.mode(DataParams.EMPTY))
        assertEquals(NetworkParams.Use.CALLS, NetworkParams.use(DataParams.EMPTY))
        assertNull(NetworkParams.operator(DataParams.EMPTY))
        assertTrue(NetworkParams.antennas(DataParams.EMPTY))
        assertFalse(NetworkParams.antennas(DataParams.of("mode" to "arcep")))
        assertNull(QuietParams.month(DataParams.of("mois" to "13")))
        assertEquals(setOf("ski", "rando"), QuietParams.practices(DataParams.of("prat" to "ski,rando")))
        assertFalse(QuietParams.alert(DataParams.EMPTY))
    }

    @Test
    fun `the operator of the sim card`() {
        assertEquals(NetworkParams.Operator.FREE, NetworkParams.operatorOfSim("20815"))
        assertEquals(NetworkParams.Operator.ORANGE, NetworkParams.operatorOfSim("20801"))
        assertEquals(NetworkParams.Operator.SFR, NetworkParams.operatorOfSim("20810"))
        assertEquals(NetworkParams.Operator.BOUYGUES, NetworkParams.operatorOfSim("20820"))
        assertEquals(NetworkParams.Operator.ALL, NetworkParams.operatorOfSim(null))
        assertEquals(NetworkParams.Operator.ALL, NetworkParams.operatorOfSim("22801"))
        assertEquals(
            NetworkParams.Operator.SFR,
            NetworkParams.operatorShown(DataParams.of("op" to "sfr"), NetworkParams.Operator.FREE),
        )
    }

    @Test
    fun `the data sources have no server and nothing to download`() {
        for (source in DataLayers.sources) {
            assertTrue(source.isDataLayer)
            assertTrue(source.isLayer)
            assertFalse(source.isLocalOnly)
            assertEquals(0..19, source.minZoom..source.maxZoom)
            assertTrue(source.levels.none { it.hasServer })
            assertNull(TileSetIdentity.of(source, source.levels.single()))
        }
        assertEquals(DataSet.NETWORK, DataLayers.dataSetOf(find(network)))
        assertNull(DataLayers.dataSetOf(find("osm")))
    }

    @Test
    fun `données ouvertes come just before autres cartes`() {
        val kinds = MapCatalog.groups(all) { false }.map { it.kind }
        assertEquals(GroupKind.DATA, kinds[kinds.size - 2])
        assertEquals(GroupKind.OTHER, kinds.last())
        val data = MapCatalog.groups(all) { false }.first { it.kind == GroupKind.DATA }
        // With the slope (P41 test version), the avalanche risk the phone computes joins the group (its Q21 a), and the
        // shadow of the sun after it (relief spec § 13, answer 21 a of the layers): the data sets first, then the
        // computed layers, as the validated previews show them (02-cartes-disponibles-un-groupe, 16-premiere-fois).
        assertEquals(listOf(network, quiet, RiskLayer.SOURCE_ID, DataLegend.SUN_SOURCE_ID), data.sources.map { it.id })
    }

    @Test
    fun `a new network layer starts in multiply, the zones as they are`() {
        val layer = LayerConfig("l1", network)
        assertEquals(BlendMode.MULTIPLY, DataLayers.initial(layer, find(network)).blend)
        assertEquals(layer, DataLayers.initial(LayerConfig("l1", quiet), find(quiet)).copy(sourceId = network))
    }

    @Test
    fun `the credits of the map name the data sources from the bottom of the stack up, each once`() {
        val stack =
            LayerStack(
                listOf(
                    LayerConfig("l1", "osm"),
                    LayerConfig("l2", network),
                    LayerConfig("l3", quiet),
                    LayerConfig("l4", quiet),
                ),
            )
        val credits = stack.layers.mapNotNull { layer -> find(layer.sourceId)?.let { DataLayers.copyright(layer, it) } }
        assertEquals("© OSM · ANFR · Biodiv'Sports", Credits.short(credits))
        val arcep = LayerConfig("l2", network, dataParams = "mode=arcep")
        assertEquals("ARCEP", DataLayers.copyright(arcep, find(network)!!))
    }

    @Test
    fun `the legend has one section per data layer drawn, from the top of the stack down`() {
        val stack =
            LayerStack(
                listOf(
                    LayerConfig("l1", "osm"),
                    LayerConfig("l2", network, dataParams = "op=free"),
                    LayerConfig("l3", quiet, displayMinZoom = 13),
                    LayerConfig("l4", "ign-pentes"),
                ),
            )
        val sections = DataLegend.sections(stack, 14.0, ::find)
        assertEquals(listOf("l3", "l2"), sections.map { it.layerId })
        assertEquals(DataParams.of("op" to "free"), sections[1].params)
        assertTrue(DataLegend.showsPill(sections))
        // The zones are not drawn at zoom 12, and a hidden layer has no section.
        assertEquals(listOf("l2"), DataLegend.sections(stack, 12.0, ::find).map { it.layerId })
        assertEquals(emptyList(), DataLegend.sections(stack.setVisible("l2", false), 12.0, ::find))
        // The order of the stack is the order of the legend (answer 20).
        assertEquals(listOf("l2", "l3"), DataLegend.sections(stack.moveUp("l2"), 14.0, ::find).map { it.layerId })
        // Without any data layer, no pill.
        assertFalse(
            DataLegend.showsPill(DataLegend.sections(LayerStack(listOf(LayerConfig("l1", "osm"))), 14.0, ::find)),
        )
    }

    @Test
    fun `the risk, IGN Pentes after the bulletin and the sun have a section, the first two alone keep their banner`() {
        val sun = TileSource(id = DataLegend.SUN_SOURCE_ID, name = "Ombre du soleil", isLayer = true)
        val withSun = { id: String -> if (id == sun.id) sun else find(id) }
        val stack =
            LayerStack(
                listOf(
                    LayerConfig("l1", "osm"),
                    LayerConfig("l2", BulletinTargets.IGN_SLOPES, opacity = 0.3f, bulletinOpacity = true),
                    LayerConfig("l3", RiskLayer.SOURCE_ID),
                    LayerConfig("l4", DataLegend.SUN_SOURCE_ID),
                ),
            )
        val sections = DataLegend.sections(stack, 14.0, withSun)
        assertEquals(listOf(LegendKind.SUN, LegendKind.RISK, LegendKind.SLOPES), sections.map { it.kind })
        assertEquals(0.3f, sections.last().opacity)
        assertNull(sections.first().dataSet)
        // The sun has no banner of its own: the pill shows, and the banners give way to it (choice 19 a).
        assertTrue(DataLegend.showsPill(sections))
        // The risk and IGN Pentes « selon le bulletin » alone keep their banner, without a pill (answer « Pente 21 »).
        val banners = DataLegend.sections(stack.setVisible("l4", false), 14.0, withSun)
        assertEquals(listOf(LegendKind.RISK, LegendKind.SLOPES), banners.map { it.kind })
        assertFalse(DataLegend.showsPill(banners))
        // With a data set, the pill again.
        val coverage = LayerConfig("l5", network)
        assertTrue(DataLegend.showsPill(DataLegend.sections(LayerStack(stack.layers + coverage), 14.0, withSun)))
        // IGN Pentes that does not follow the bulletin is a layer of the user: no section.
        val plain = LayerStack(listOf(LayerConfig("l2", BulletinTargets.IGN_SLOPES)))
        assertEquals(emptyList(), DataLegend.sections(plain, 14.0, withSun))
        // The sun is in the catalogue (« Ombre du soleil », P41 test version): its layer has its section there too.
        assertEquals(
            listOf(LegendKind.SUN, LegendKind.RISK, LegendKind.SLOPES),
            DataLegend.sections(stack, 14.0, ::find).map {
                it.kind
            },
        )
    }

    @Test
    fun `out of its season a data layer is not drawn and has no section`() {
        val stack =
            LayerStack(listOf(LayerConfig("l1", "osm"), LayerConfig("l2", network, displaySeason = Season.WINTER)))
        assertEquals(
            listOf("l2"),
            DataLegend.sections(stack, 14.0, ::find, LocalDate.of(2026, 12, 9)).map { it.layerId },
        )
        assertEquals(emptyList(), DataLegend.sections(stack, 14.0, ::find, LocalDate.of(2026, 7, 14)))
        // Without a date, every layer is in season.
        assertEquals(listOf("l2"), DataLegend.sections(stack, 14.0, ::find).map { it.layerId })
    }

    @Test
    fun `the settings travel in the tile urls, alone, with a band and in a blend`() {
        val id = StyleSources.id(network, null, "mode=calc&op=sfr")
        assertEquals(network, StyleSources.sourceOf(id))
        assertEquals("mode=calc&op=sfr", StyleSources.dataParamsOf(StyleSources.queryOf(id)))
        assertEquals(network, StyleSources.id(network, null, null))
        val styled =
            StackToStyle.desired(LayerStack(listOf(LayerConfig("l1", quiet, dataParams = "mois=6")))) { true }
        assertEquals("mois=6", StyleSources.dataParamsOf(StyleSources.queryOf(styled.single().sourceId)))
        val recipe =
            BlendRecipe(
                listOf(
                    LayerConfig("", "osm"),
                    LayerConfig("", network, blend = BlendMode.MULTIPLY, dataParams = "use=data"),
                ),
            )
        assertEquals(recipe, BlendRecipe.parse(recipe.query()))
        // A recipe of before the data layers (15 fields) still reads.
        assertEquals(recipe.parts[0], BlendRecipe.parse("blend=osm;$network,multiply")!!.parts[0])
    }

    @Test
    fun `workspaces and favorites keep the settings, a changed setting makes a changed favorite`() {
        val stack = LayerStack(listOf(LayerConfig("l1", "osm"), LayerConfig("l2", network, dataParams = "op=sfr")))
        val favorite = Workspace.of("f", "Réseau", stack)
        assertEquals("op=sfr", favorite.layers[1].dataParams)
        assertEquals("op=sfr", favorite.toStack { true }.stack.layers[1].dataParams)
        assertTrue(favorite.matches(stack))
        val changed = stack.update("l2") { it.copy(dataParams = "op=orange") }
        assertFalse(favorite.matches(changed))
        assertEquals(setOf(LayerField.DATA), Workspace.changedFields(favorite.layers[1], changed.layers[1]))
    }

    @Test
    fun `new data makes a new source for the layers that draw it, alone or blended`() {
        val stack =
            LayerStack(
                listOf(
                    LayerConfig("l1", "osm"),
                    LayerConfig("l2", quiet, dataParams = "mois=6"),
                    LayerConfig("l3", "ign-pentes", blend = BlendMode.MULTIPLY),
                ),
            )
        val before = StackToStyle.desired(stack) { true }
        val after = StackToStyle.desired(stack, dataGeneration = { if (it == quiet) 7L else 0L }) { true }
        assertEquals(before[0].sourceId, after[0].sourceId)
        assertEquals(StyleSources.sourceOf(before[1].sourceId), StyleSources.sourceOf(after[1].sourceId))
        assertTrue(after[1].sourceId.endsWith("&g=7"))
        assertEquals("mois=6", StyleSources.dataParamsOf(StyleSources.queryOf(after[1].sourceId)))
        // The slopes blended over the zones are drawn again too, with the same recipe.
        assertTrue(after[2].sourceId != before[2].sourceId)
        assertEquals(
            BlendRecipe.parse(StyleSources.queryOf(before[2].sourceId)),
            BlendRecipe.parse(StyleSources.queryOf(after[2].sourceId)),
        )
        assertEquals("osm?g=3", StyleSources.withGeneration("osm", 3))
        assertEquals("osm", StyleSources.withGeneration("osm", 0))
    }
}
