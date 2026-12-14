package fr.toolmap.map

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * No panel of the map opens under the bar of the four menus (Menu · Cartes · Traces · Position), which stays at the
 * bottom of the screen without moving: rule of the user, 2026-12-14 (« Plusieur onglet passe sous la barre des 4 menu.
 * À proscrire totalement, c'est visuellement dérangeant. Remet tout onglet au dessus des menus »). The panels of the map
 * stand above it ([aboveBarPanel]). Two ways put a panel under the bar, and both are refused in `MapScreen.kt`:
 * - a case of `bottomClearance`, the room kept under the place of the bar, which lifts the bar above the panel: only the
 *   panels that hide the bar while they are open may have one (saving or clearing a zone, the direction of a photo, the
 *   frame and the sheet of a print);
 * - a panel docked at the bottom edge of the screen (`WindowInsetsSides.Bottom`), drawn over the bar: the same panels
 *   only.
 */
class PanelsAboveBarTest {
    private val screen = File("src/main/kotlin/fr/toolmap/map/MapScreen.kt")

    @Test
    fun `the checkers find a panel under the bar`() {
        val lifted =
            """
            |    val bottomClearance =
            |        when {
            |            mapsPage == MapsPage.SAVE_AREA -> {
            |                with(density) { saveAreaPanelHeight.toDp() }
            |            }
            |
            |            legendOpen -> {
            |                with(density) { legendPanelHeight.toDp() }
            |            }
            |
            |            else -> {
            |                0.dp
            |            }
            |        }
            """.trimMargin()
        assertEquals(listOf("mapsPage == MapsPage.SAVE_AREA", "legendOpen", "else"), clearanceCases(lifted))
        val docked =
            """
            |    LegendPanel(
            |        sections = legendSections,
            |        modifier =
            |            Modifier
            |                .align(Alignment.BottomCenter)
            |                .windowInsetsPadding(
            |                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            |                ),
            |    )
            |    SaveAreaSheet(
            |        area,
            |        Modifier
            |            .align(Alignment.BottomCenter)
            |            .windowInsetsPadding(
            |                WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            |            ),
            |    )
            """.trimMargin()
        assertEquals(listOf("LegendPanel", "SaveAreaSheet"), dockedPanels(docked))
    }

    @Test
    fun `only the panels that hide the bar keep room under its place`() {
        val text = screen.readText()
        val cases = clearanceCases(text)
        assertTrue(cases.isNotEmpty(), "bottomClearance not found in ${screen.path}")
        val lifting = cases - BAR_HIDDEN_CASES
        assertTrue(
            lifting.isEmpty(),
            "the bar of the four menus is lifted above a panel by « ${lifting.joinToString(" », « ")} »: open the " +
                "panel above the bar (aboveBarPanel), rule of the user of 2026-12-14",
        )
        // Those panels do hide the bar while they are open.
        listOf(
            "val zoneMode = mapsPage == MapsPage.SAVE_AREA || purgeArea != null",
            "val framing = printUi.stage == PrintStage.FRAME || printUi.stage == PrintStage.SETUP",
            "zoneMode -> {}",
            "framing -> {}",
            "directionPhoto != null -> {}",
        ).forEach { assertTrue(it in text, "the bar is no longer hidden: « $it » not found in ${screen.path}") }
    }

    @Test
    fun `no panel docked at the bottom edge but those that hide the bar`() {
        val docked = dockedPanels(screen.readText()) - BAR_HIDDEN_PANELS
        assertTrue(
            docked.isEmpty(),
            "docked at the bottom edge, under the bar of the four menus: ${docked.joinToString()}; open them above " +
                "the bar (aboveBarPanel), rule of the user of 2026-12-14",
        )
    }

    @Test
    fun `the panels of the map are placed above the bar`() {
        val text = screen.readText()
        listOf("LegendLayer", "DataSettingsLayer", "ConditionsPanelLayer").forEach { name ->
            val arguments = callArguments(text, name)
            assertTrue(arguments != null, "call of $name not found in ${screen.path}")
            assertTrue("mapPanelPlace" in arguments, "$name is not given mapPanelPlace, its place above the bar")
        }
        assertTrue(".aboveBarPanel(" in text, "the panels of the map no longer go through aboveBarPanel")
    }

    private companion object {
        /** The cases of `bottomClearance` whose panel hides the bar while it is open. */
        val BAR_HIDDEN_CASES =
            setOf(
                "mapsPage == MapsPage.SAVE_AREA",
                "purgeArea != null",
                "directionPhoto != null",
                "printUi.stage == PrintStage.FRAME || printUi.stage == PrintStage.SETUP",
                "else",
            )

        /** The panels docked at the bottom edge while the bar is hidden. */
        val BAR_HIDDEN_PANELS = setOf("SaveAreaSheet", "PurgeAreaSheet", "PhotoDirectionTool")

        private val CASE = Regex("""^ {12}(\S.*) -> \{$""")
        private val CALL = Regex("""^\s*([A-Z][A-Za-z0-9]*)\($""")

        /** The conditions of the `when` of `val bottomClearance`, in order. */
        fun clearanceCases(text: String): List<String> {
            val lines = text.lines()
            val start = lines.indexOfFirst { it.trim() == "val bottomClearance =" }
            if (start < 0) return emptyList()
            val end = (start + 1 until lines.size).firstOrNull { lines[it] == "        }" } ?: lines.size
            return lines.subList(start, end).mapNotNull { CASE.find(it)?.groupValues?.get(1) }
        }

        /** The composables whose modifier docks them at the bottom edge of the screen, in order. */
        fun dockedPanels(text: String): List<String> {
            val lines = text.lines()
            return lines.indices
                .filter { "WindowInsetsSides.Bottom" in lines[it] }
                .map { at ->
                    (at downTo maxOf(0, at - LOOK_BACK)).firstNotNullOfOrNull {
                        CALL.find(lines[it])?.groupValues?.get(1)
                    }
                        ?: "line ${at + 1}"
                }
        }

        /** The arguments, between its parentheses, of the first call of [name] (not its declaration), or `null`. */
        fun callArguments(
            text: String,
            name: String,
        ): String? {
            val call = Regex("""(?m)^\s+$name\(""").find(text) ?: return null
            val open = call.range.last
            var depth = 0
            for (i in open until text.length) {
                when (text[i]) {
                    '(' -> depth++
                    ')' -> if (--depth == 0) return text.substring(open + 1, i)
                }
            }
            return null
        }

        /** How far above `WindowInsetsSides.Bottom` the call of the panel is looked for. */
        const val LOOK_BACK = 12
    }
}
