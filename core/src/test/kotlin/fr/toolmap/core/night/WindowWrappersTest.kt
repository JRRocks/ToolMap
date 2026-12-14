package fr.toolmap.core.night

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Every window of Compose that opens on top of the activity goes through the wrappers of `ui/theme`, which put the
 * red filter on it (P41.16, `docs/specs/red-night-mode.md` § 3.3 and § 3.3.1): a window opened by Material's or
 * Compose's own function would stay out of the red. The filled button too: in the red its light fill under dark text
 * gives 3.0 : 1, the wrapper takes an almost black fill (answer 7 b).
 */
class WindowWrappersTest {
    @Test
    fun `the checker finds an import, a qualified call and leaves the wrappers alone`() {
        assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.material3.ModalBottomSheet\n").size)
        assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.material3.AlertDialog\n").size)
        assertEquals(
            1,
            WindowWrappers.check("a.kt", "androidx.compose.ui.window.Dialog(onDismissRequest = {}) {}").size,
        )
        assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.ui.window.Popup\n").size)
        assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.material3.DropdownMenu\n").size)
        assertEquals(0, WindowWrappers.check("a.kt", "import androidx.compose.material3.DropdownMenuItem\n").size)
        assertEquals(0, WindowWrappers.check("a.kt", "import androidx.compose.ui.window.DialogProperties\n").size)
        assertEquals(0, WindowWrappers.check("a.kt", "import androidx.compose.ui.window.PopupProperties\n").size)
        assertEquals(0, WindowWrappers.check("a.kt", "import fr.toolmap.ui.theme.ModalBottomSheet\n").size)
        // The pickers, the tooltip, the search bars and the rail of Material open their own window too (0.4.1201:
        // the calendar of « Saison du calque » stayed in the colours of the dark theme in the red).
        for (name in listOf("DatePickerDialog", "TimePickerDialog", "BasicAlertDialog", "TooltipBox", "Button")) {
            assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.material3.$name\n").size, name)
        }
        for (name in listOf("ModalWideNavigationRail", "ExpandedFullScreenSearchBar", "ExpandedDockedSearchBar")) {
            assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.material3.$name\n").size, name)
        }
        assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.material3.Button as B\n").size)
        assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.material3.*\n").size)
        assertEquals(1, WindowWrappers.check("a.kt", "import androidx.compose.ui.window.*\n").size)
        val menu = "    ExposedDropdownMenu(expanded = open, onDismissRequest = {}) {"
        assertEquals(1, WindowWrappers.check("a.kt", menu).size)
        // Pickers drawn in a window of the wrappers, the button's helpers and the box of the menu stay allowed.
        for (name in listOf("DatePicker", "TimePicker", "ButtonDefaults", "IconButton", "ExposedDropdownMenuBox")) {
            assertEquals(0, WindowWrappers.check("a.kt", "import androidx.compose.material3.$name\n").size, name)
        }
        assertEquals(0, WindowWrappers.check("a.kt", "    ExposedDropdownMenuBox(expanded = open) {").size)
    }

    @Test
    fun `no window of the app is opened outside of the wrappers`() {
        val files = sources()
        val theme = "ui${File.separator}theme${File.separator}"
        val problems = files.filterNot { theme in it.path }.flatMap { WindowWrappers.check(it.path, it.readText()) }
        assertTrue(problems.isEmpty(), "${problems.size} windows outside the red:\n" + problems.joinToString("\n"))
    }

    @Test
    fun `each wrapper puts the red filter on its window`() {
        val theme = sources().filter { it.path.endsWith("Windows.kt") || it.path.endsWith("Controls.kt") }
        val text = theme.joinToString("\n") { it.readText() }
        for (name in WINDOWS) {
            assertTrue("RedNightWindow()" in body(text, name), "$name does not call RedNightWindow()")
        }
        assertTrue("LocalRedNight.current" in body(text, "Button"), "Button does not read LocalRedNight")
    }

    private fun body(
        text: String,
        name: String,
    ): String {
        val start = text.indexOf("fun $name(")
        assertTrue(start >= 0, "no wrapper $name")
        val next = text.indexOf("\nfun ", start + 1).let { if (it < 0) text.length else it }
        return text.substring(start, next)
    }

    private fun sources(): List<File> {
        val dirs = requireNotNull(System.getProperty("main.sources")) { "main.sources not set by Gradle" }
        return dirs
            .split(File.pathSeparator)
            .map(::File)
            .filter { it.isDirectory }
            .flatMap { dir -> dir.walkTopDown().filter { it.extension == "kt" }.toList() }
            .also { assertTrue(it.size >= MIN_FILES, "only ${it.size} source files found") }
    }

    private companion object {
        const val MIN_FILES = 300

        /** The wrappers of a window: each calls `RedNightWindow()` in the content of its window. */
        val WINDOWS =
            listOf(
                "ModalBottomSheet",
                "Dialog",
                "Popup",
                "AlertDialog",
                "DropdownMenu",
                "DatePickerDialog",
                "TimePickerDialog",
            )
    }
}

internal object WindowWrappers {
    /**
     * Material's and Compose's functions that open their own window (sheet, dialogs, menu, pickers, tooltip, search
     * bars, rail) and Material's filled button, imported (aliased or not) or called by their full name; the wildcard
     * imports that would hide them; the menu of a box, a member of its scope that no import shows.
     */
    private val FORBIDDEN =
        Regex(
            """\bandroidx\.compose\.(?:material3\.(?:AlertDialog|BasicAlertDialog|DropdownMenu|""" +
                """ModalBottomSheet|DatePickerDialog|TimePickerDialog|TooltipBox|ModalWideNavigationRail|""" +
                """ExpandedFullScreenSearchBar|ExpandedDockedSearchBar|Button)|""" +
                """ui\.window\.(?:Dialog|Popup))\b(?![\w.])|""" +
                """^import androidx\.compose\.(?:material3|ui\.window)\.\*|""" +
                """(?<![\w.])ExposedDropdownMenu\(""",
        )

    fun check(
        path: String,
        text: String,
    ): List<String> =
        text.lineSequence().withIndex().mapNotNull { (i, line) ->
            FORBIDDEN.find(line)?.let { "$path:${i + 1}: ${it.value}" }
        }.toList()
}
