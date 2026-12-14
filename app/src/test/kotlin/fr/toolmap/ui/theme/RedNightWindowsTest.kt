package fr.toolmap.ui.theme

import org.junit.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Nothing the app draws escapes the red night (P41.16, `docs/specs/red-night-mode.md` § 3.3 and § 3.3.1): every
 * window (sheet, dialog, menu, popup) and every filled button goes through the wrappers of `ui/theme`, which put the
 * red filter on their window or take the red colours. A screen that imports Material's or Compose's own would show
 * green and blue in the red night: 13 did when the P41 branches were first put together.
 */
class RedNightWindowsTest {
    private val sources = File("src/main/kotlin")

    @Test
    fun `no screen uses a window or a filled button outside the wrappers of ui theme`() {
        val files = sources.walkTopDown().filter { it.extension == "kt" }.toList()
        assertTrue(files.size >= MIN_FILES, "only ${files.size} source files found in ${sources.absolutePath}")
        val escapes =
            files
                .filterNot { it.parentFile.name == "theme" && it.parentFile.parentFile.name == "ui" }
                .flatMap { file ->
                    file.readLines().mapIndexedNotNull { i, line ->
                        BARE.find(line)?.let { "${file.relativeTo(sources).path}:${i + 1}: ${it.value}" }
                    }
                }
        assertEquals(emptyList(), escapes, "use the wrappers of fr.toolmap.ui.theme (red-night-mode.md § 3.3.1)")
    }

    @Test
    fun `each window wrapper puts the red filter on its window`() {
        val theme = File(sources, "fr/toolmap/ui/theme")
        val text = File(theme, "Windows.kt").readText() + File(theme, "Controls.kt").readText()
        for (name in listOf("ModalBottomSheet", "Dialog", "Popup", "AlertDialog", "DropdownMenu")) {
            val body = text.substringAfter("fun $name(", "").substringBefore("\n}\n")
            assertTrue(body.isNotEmpty(), "no wrapper fun $name")
            assertTrue("RedNightWindow()" in body, "the wrapper $name does not call RedNightWindow()")
        }
        val button = text.substringAfter("fun Button(").substringBefore("\n}\n")
        assertTrue("LocalRedNight.current" in button, "the wrapper Button does not read LocalRedNight")
    }

    private companion object {
        const val MIN_FILES = 100

        /** The imports, aliased or not, and the fully qualified calls of the windows and of the filled button. */
        val BARE =
            Regex(
                "androidx\\.compose\\.(material3\\.(ModalBottomSheet|AlertDialog|BasicAlertDialog|DropdownMenu|" +
                    "Button|DatePickerDialog|TimePickerDialog|TooltipBox)|ui\\.window\\.(Dialog|Popup))\\b(?![.\\w])",
            )
    }
}
