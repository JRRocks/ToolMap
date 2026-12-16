package fr.toolmap.maps

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextLayoutResult
import fr.toolmap.DarkLargeText
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.RangeLogic
import fr.toolmap.core.sketch.SketchFill
import fr.toolmap.core.sketch.SketchPalette
import fr.toolmap.core.zone.CountryMap
import fr.toolmap.core.zone.CountryNames
import fr.toolmap.core.zone.ZoneCondition
import fr.toolmap.core.zone.ZoneForm
import fr.toolmap.core.zone.ZoneKind
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * « Zone du calque » (P41.2.3, previews `12-zone-pays`, `12-zone-massif`, `13-zone-forme`): Dedans | Dehors, the three
 * tabs, the choice applied at once, and the pill of the line Zone. With `-Ptoolmap.renders=<folder>`, the three tabs
 * rendered at 2 px per dp for the comparison with the previews.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class ZoneSheetTest {
    @get:Rule
    val rule = createComposeRule()

    private val names = CountryNames()

    /** The order the app gives the countries at the centre of the previews (Valais, 45.97° N 7.31° E). */
    private fun countries(ticked: List<String>): List<String> {
        val world = CountryMap.WORLD
        return (ticked + world.nearby(PREVIEW_LAT, PREVIEW_LON, NEAR_KM).map { it.first } + names.sorted(world.codes))
            .distinct()
    }

    private val sketchZones =
        listOf(
            SketchZone("s2-1", "Croquis du 8 déc.", 1, SketchFill.NONE, SketchPalette.COLORS[4], ring(6)),
            SketchZone("s1-1", "Croquis du 2 déc.", 1, SketchFill.HATCH, SketchPalette.COLORS[0], ring(9)),
        )

    private fun ring(points: Int) =
        ZoneForm(
            listOf(
                (0 until points).flatMap {
                    listOf(
                        6_900_000 + it * 1000,
                        45_900_000 + it * it * 100,
                    )
                },
            ),
        )

    private var zone: ZoneCondition? by mutableStateOf(null)

    private fun sheet(
        initial: ZoneCondition?,
        order: List<String>? = null,
    ) {
        zone = initial
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    LayerZoneSheet(
                        zone = zone,
                        name = "Carte suisse (exemple)",
                        countries = order ?: countries(initial?.takeIf { it.kind == ZoneKind.COUNTRY }?.ids.orEmpty()),
                        countryNames = names,
                        sketchZones = sketchZones,
                        onZone = { zone = it },
                        onBack = {},
                        onClose = {},
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
        rule.waitForIdle()
    }

    private fun render(file: String) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, file)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `countries are ticked and unticked at once, Dehors keeps them, the last one unticked takes the zone away`() {
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")))
        render("zone-pays.png")
        rule.onNodeWithText("Suisse").assertIsOn()
        rule.onNodeWithText("Contours des pays : © contributeurs OpenStreetMap (ODbL)").assertExists()
        rule.onNodeWithText("Italie").performClick()
        assertEquals(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE", "ITA")), zone)
        rule.onNodeWithText("Dehors").performClick()
        assertEquals(false, zone?.inside)
        rule.onNodeWithText("Suisse").performClick()
        rule.onNodeWithText("Italie").performClick()
        assertNull(zone)
        // Dehors is kept for the next choice.
        rule.onNodeWithText("France").performClick()
        assertEquals(ZoneCondition(ZoneKind.COUNTRY, listOf("FRA"), inside = false), zone)
    }

    @Test
    fun `the ticked countries come first, wherever the map gives them, and stay put while ticking`() {
        // The order of the map, near the Valais, with the ticked country far down the list.
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("DEU")), order = countries(emptyList()))
        rule.onAllNodes(isToggleable()).onFirst().assert(hasText("Allemagne"))
        rule.onNodeWithText("Allemagne").assertIsOn()
        rule.onNodeWithText("Italie").performClick()
        rule.onAllNodes(isToggleable()).onFirst().assert(hasText("Allemagne"))
        assertEquals(listOf("ITA", "CHE", "FRA"), tickedFirst(listOf("CHE", "FRA", "ITA"), listOf("ITA")))
    }

    @Test
    fun `the search finds a country without its accents`() {
        sheet(null)
        rule.onNode(hasSetTextAction()).performTextInput("cote d")
        rule.onNodeWithText("Côte", substring = true).assertExists()
        rule.onNodeWithText("Suisse").assertDoesNotExist()
    }

    @Test
    fun `the massifs of the bulletins are grouped by service, Switzerland greyed until its bulletins`() {
        sheet(ZoneCondition(ZoneKind.MASSIF, listOf("FR-03")))
        render("zone-massif.png")
        rule.onNodeWithText("France · Météo-France").assertExists()
        rule.onNodeWithText("Mont-Blanc").assertIsOn()
        rule.onNodeWithText("Chablais").assertIsOff()
        rule.onNodeWithText("Contours des massifs : EAWS (CC0)").assertExists()
        rule.onNodeWithText("Chablais").performClick()
        assertEquals(ZoneCondition(ZoneKind.MASSIF, listOf("FR-03", "FR-01")), zone)
    }

    @Test
    fun `one Croquis zone is chosen, its contour copied with its name`() {
        sheet(
            ZoneCondition(
                ZoneKind.FORM,
                listOf("s2-1"),
                form = sketchZones[0].form,
                name = "Croquis du 8 déc. · zone 1",
            ),
        )
        render("zone-forme.png")
        rule.onNodeWithText("Croquis du 8 déc. · zone 1").assertIsSelected()
        rule.onNodeWithText("Contour bleu · 6 points").assertExists()
        rule.onNodeWithText("Croquis du 2 déc. · zone 1").performClick()
        assertEquals(
            ZoneCondition(
                ZoneKind.FORM,
                listOf("s1-1"),
                form = sketchZones[1].form,
                name = "Croquis du 2 déc. · zone 1",
            ),
            zone,
        )
    }

    @Test
    fun `the pill names the zone, or what lies outside it`() {
        val cases =
            listOf(
                ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")) to "Suisse",
                ZoneCondition(ZoneKind.COUNTRY, listOf("CHE"), inside = false) to "Hors de Suisse",
                ZoneCondition(ZoneKind.COUNTRY, listOf("ITA"), inside = false) to "Hors d'Italie",
                ZoneCondition(ZoneKind.COUNTRY, listOf("CHE", "ITA")) to "Suisse, Italie",
                ZoneCondition(ZoneKind.MASSIF, listOf("FR-03")) to "Mont-Blanc",
                ZoneCondition(ZoneKind.MASSIF, listOf("FR-03"), inside = false) to "Hors du Mont-Blanc",
                ZoneCondition(ZoneKind.FORM, listOf("s2-1"), form = ring(6), name = "Croquis du 8 déc. · zone 1") to
                    "Croquis du 8 déc. · zone 1",
            )
        rule.setContent {
            ToolMapTheme {
                Column {
                    cases.forEach { (zone, _) -> Text(zoneShort(zone)) }
                    // The line of the layer in « Cartes et calques » and its sheet: the pill, after the other conditions.
                    val layer =
                        LayerConfig(id = "l", sourceId = "s", displayMinSlope = 30, displayZone = cases[1].first)
                    Text(conditionsLineText(layer) ?: "-")
                }
            }
        }
        cases.forEach { (_, text) -> rule.onNodeWithText(text).assertExists() }
        rule.onNodeWithText("Pentes dès 30° · Hors de Suisse").assertExists()
    }

    @Test
    fun `the line Zone of the panel opens the sheet from its pill and its cross takes the zone away`() {
        var opened = 0
        val zones = mutableListOf<ZoneCondition?>()
        val layer =
            LayerConfig(
                id = "l",
                sourceId = "s",
                displayMinSlope = 30,
                displayZone = ZoneCondition(ZoneKind.COUNTRY, listOf("CHE"), inside = false),
            )
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    DisplayConditionsPanel(
                        layer = layer,
                        name = "Carte suisse (exemple)",
                        currentZoom = 14.0,
                        centerElevation = 1854.0,
                        centerTerrain = null,
                        onZoomRange = { _, _ -> },
                        onElevationRange = { _, _, _: RangeLogic -> },
                        onSlopeRange = { _, _ -> },
                        onAspects = {},
                        onClose = {},
                        modifier = Modifier.align(Alignment.BottomCenter),
                        onOpenZone = { opened++ },
                        onZone = { zones += it },
                    )
                }
            }
        }
        render("zone-ligne.png")
        rule.onNodeWithText("Hors de Suisse").performClick()
        assertEquals(1, opened)
        rule.onNodeWithContentDescription("Retirer la condition Zone").performClick()
        assertEquals(listOf<ZoneCondition?>(null), zones)
    }

    /**
     * No word is cut over two lines, on a screen of 320 dp with the text 1.3 times larger (essai de la version d'essai
     * 0.4.1212 : « appliqu / é tout / de suite », « Massi / f », « Croqu / is »), nor at 411 dp.
     */
    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun `on a narrow screen with a larger text no word is cut`() {
        RuntimeEnvironment.setFontScale(1.3f)
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")))
        render("zone-320-13.png")
        assertNoWordCut()
    }

    /**
     * The names of the tabs keep a margin: whole at 260 dp with the text 1.3 times larger, for a phone whose font is
     * wider than that of these tests (the emulator cut « Massi / f » at 320 dp).
     */
    @Test
    @Config(qualifiers = "w260dp-h560dp-xhdpi")
    fun `the names of the tabs stay whole on a still narrower screen`() {
        RuntimeEnvironment.setFontScale(1.3f)
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")))
        assertNoWordCut(only = setOf("Pays", "Massif", "Croquis"))
        assertTabsSeenWhole()
    }

    /**
     * The note « appliqué tout de suite » goes under Dedans | Dehors when its longest word does not fit beside them
     * (answer « Pente 37 », A), and the buttons widen when their own names would be cut; at 411 dp it stays beside them.
     */
    @Test
    @Config(qualifiers = "w260dp-h560dp-xhdpi")
    fun `the note goes under the buttons when it does not fit beside them`() {
        RuntimeEnvironment.setFontScale(1.3f)
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")))
        render("zone-260-13.png")
        assertNoWordCut()
        assertTrue(noteTop() >= buttonsBottom(), "note under the buttons")
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun `with a text twice larger no word is cut and every tab is seen whole`() {
        RuntimeEnvironment.setFontScale(2f)
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")))
        render("zone-320-20.png")
        assertNoWordCut()
        assertTabsSeenWhole()
        assertTrue(noteTop() >= buttonsBottom(), "note under the buttons")
    }

    @Test
    fun `at 411 dp the note stays beside the buttons`() {
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")))
        assertTrue(noteTop() < buttonsBottom(), "note beside the buttons")
    }

    /** Each name of tab lies whole inside the screen and draws no letter outside its own box. */
    private fun assertTabsSeenWhole() {
        val screen = rule.onRoot().fetchSemanticsNode().boundsInRoot
        for (name in listOf("Pays", "Massif", "Croquis")) {
            val node = rule.onNodeWithText(name, useUnmergedTree = true).fetchSemanticsNode()
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            val box = node.boundsInRoot
            assertTrue(box.left >= screen.left && box.right <= screen.right, "$name inside the screen: $box")
            val l = layouts.single()
            val glyphs = l.getLineRight(0) - l.getLineLeft(0)
            assertTrue(l.lineCount == 1 && glyphs <= l.layoutInput.constraints.maxWidth, "$name drawn whole: $glyphs")
        }
    }

    private fun noteTop() = rule.onNodeWithText("appliqué tout de suite").fetchSemanticsNode().boundsInRoot.top

    private fun buttonsBottom() =
        rule.onNodeWithText("Dedans", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.bottom

    @Test
    fun `at 411 dp no word is cut`() {
        sheet(ZoneCondition(ZoneKind.MASSIF, listOf("FR-03")))
        assertNoWordCut()
    }

    /** Every text of the sheet ([only] those, if given) breaks its lines between words only. */
    private fun assertNoWordCut(only: Set<String>? = null) {
        val cut = mutableListOf<String>()
        for (node in rule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()) {
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            for (layout in layouts) {
                val text = layout.layoutInput.text.text
                if (only != null && text !in only) continue
                for (line in 0 until layout.lineCount - 1) {
                    val end = layout.getLineEnd(line)
                    if (end in 1 until text.length && text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()) {
                        cut += "${text.substring(0, end)} / ${text.substring(end)}"
                    }
                }
            }
        }
        assertTrue(cut.isEmpty(), "words cut: $cut")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeCountries() {
        DarkLargeText.largeText()
        sheet(ZoneCondition(ZoneKind.COUNTRY, listOf("CHE")))
        DarkLargeText.save(rule, "zone-pays")
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "+night")
    fun darkLargeMassifs() {
        DarkLargeText.largeText()
        sheet(ZoneCondition(ZoneKind.MASSIF, listOf("FR-03")))
        DarkLargeText.save(rule, "zone-massif")
    }

    private companion object {
        val MAP = Color(0xFFDDE5DA)
        const val PREVIEW_LAT = 45.97
        const val PREVIEW_LON = 7.31
        const val NEAR_KM = 300.0
    }
}
