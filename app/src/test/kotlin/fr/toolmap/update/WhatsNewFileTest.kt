package fr.toolmap.update

import fr.toolmap.core.update.WhatsNew
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * The rules of `assets/nouveautes.md` (docs/specs/app-update.md § 3.5): dates `## AAAA-MM-JJ` from the newest down, four
 * lines at most per date, each `- <emoji> <text>`, the emoji from the list Android 8 shows, the text 70 characters at
 * most, no final punctuation, no task, session, ADR or file name.
 */
class WhatsNewFileTest {
    private val file = File("src/main/assets/${UpdateController.WHATS_NEW_ASSET}")

    @Test
    fun `the file keeps the writing rules`() {
        assertTrue(file.isFile, "missing ${file.path}")
        val raw = file.readText(Charsets.UTF_8)
        val dates = mutableListOf<String>()
        var count = 0
        var inComment = false
        raw.lineSequence().forEachIndexed { index, line ->
            val where = "nouveautes.md:${index + 1}"
            when {
                inComment -> {
                    if (line.contains("-->")) inComment = false
                }

                line.startsWith("<!--") -> {
                    inComment = !line.contains("-->")
                }

                line.isBlank() || line == "# Nouveautés de ToolMap" -> {
                    Unit
                }

                line.startsWith("## ") -> {
                    val date = line.removePrefix("## ")
                    assertTrue(DATE.matches(date), "$where: date $date")
                    dates += date
                    count = 0
                }

                line.startsWith("- ") -> {
                    assertTrue(dates.isNotEmpty(), "$where: line before any date")
                    count++
                    assertTrue(count <= MAX_LINES, "$where: more than $MAX_LINES lines for ${dates.last()}")
                    val emoji = line.removePrefix("- ").substringBefore(' ')
                    val text = line.removePrefix("- ").substringAfter(' ')
                    assertTrue(emoji in ALLOWED, "$where: emoji $emoji is not in the list Android 8 shows")
                    assertTrue(text.length <= MAX_TEXT, "$where: ${text.length} characters")
                    assertTrue(text.isNotBlank() && text.last() !in ".!?", "$where: final punctuation")
                    FORBIDDEN.forEach { assertTrue(!it.containsMatchIn(text), "$where: « ${it.pattern} »") }
                }

                else -> {
                    fail("$where: unexpected line « $line »")
                }
            }
        }
        assertTrue(dates.isNotEmpty(), "no date")
        assertEquals(dates.sortedDescending(), dates, "dates from the newest down")
        assertEquals(dates.size, dates.distinct().size, "a date twice")
        // The app reads it with the same parser: nothing is skipped.
        assertEquals(dates.size, WhatsNew.parse(raw).size)
    }

    private companion object {
        const val MAX_LINES = 4
        const val MAX_TEXT = 70
        val DATE = Regex("""\d{4}-\d{2}-\d{2}""")

        /**
         * Emojis checked one by one in Unicode's `emoji-test.txt` 15.1: all Emoji 1.0 (2015) or older, under the
         * Emoji 5.0 that Android 8 shows. Adding one asks the same check (§ 3.5).
         */
        val ALLOWED =
            setOf(
                "👥",
                "🗺️",
                "📍",
                "🚶",
                "🖨️",
                "📦",
                "🔧", // the closed list of recurring subjects
                "⏯️",
                "📲",
                "🛡️",
                "📤",
                "↩️",
                "🎨",
                "🎁",
                "📱",
                "📶",
                "🔓",
                "🎉",
                "📵",
                "🔍",
                "🔎",
                "📡",
                "✅",
            )

        val FORBIDDEN =
            listOf(
                Regex("""\[P"""),
                Regex("""(?i)\bsession\b"""),
                Regex("""\bADR\b"""),
                Regex("""\b[\w-]+\.(kt|kts|md|xml|json|yml|sh|mjs|gradle|apk)\b"""),
            )
    }
}
