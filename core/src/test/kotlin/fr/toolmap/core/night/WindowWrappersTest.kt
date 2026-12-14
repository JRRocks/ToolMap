package fr.toolmap.core.night

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Every window of Compose that opens on top of the activity goes through the wrappers of `ui/theme`, which put the
 * red filter on it (P41.16, `docs/specs/red-night-mode.md` § 3.3): a window opened by Material's or Compose's own
 * function would stay out of the red.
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
        for (name in listOf("ModalBottomSheet", "Dialog", "Popup", "AlertDialog", "DropdownMenu")) {
            val start = text.indexOf("fun $name(")
            assertTrue(start >= 0, "no wrapper $name")
            val next = text.indexOf("\nfun ", start + 1).let { if (it < 0) text.length else it }
            assertTrue("RedNightWindow()" in text.substring(start, next), "$name does not call RedNightWindow()")
        }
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
    }
}

internal object WindowWrappers {
    private val FORBIDDEN =
        Regex(
            """\bandroidx\.compose\.(?:material3\.(?:AlertDialog|DropdownMenu|ModalBottomSheet)|""" +
                """ui\.window\.(?:Dialog|Popup))\b(?![\w.])""",
        )

    fun check(
        path: String,
        text: String,
    ): List<String> =
        text.lineSequence().withIndex().mapNotNull { (i, line) ->
            FORBIDDEN.find(line)?.let { "$path:${i + 1}: ${it.value}" }
        }.toList()
}
