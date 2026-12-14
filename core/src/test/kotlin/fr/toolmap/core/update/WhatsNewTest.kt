package fr.toolmap.core.update

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WhatsNewTest {
    private val file =
        """
        # Nouveautés de ToolMap
        <!-- Une ligne courte par changement.
             Règles : docs/specs/app-update.md § 3.5. -->

        ## 2026-12-15
        - ⏯️ Une mise à jour coupée reprend où elle s'était arrêtée
        - 📦 34 Mo à télécharger au lieu de 83

        ## 2026-11-25
        - 👥 Nouveau mode Opération : allez le tester en groupe
        """.trimIndent()

    @Test
    fun `dated sections and their lines are read, comments skipped`() {
        val sections = WhatsNew.parse(file)
        assertEquals(listOf(LocalDate.of(2026, 12, 15), LocalDate.of(2026, 11, 25)), sections.map { it.date })
        assertEquals("⏯️", sections[0].lines[0].emoji)
        assertEquals("34 Mo à télécharger au lieu de 83", sections[0].lines[1].text)
    }

    @Test
    fun `an empty or malformed file gives what it can, without a crash`() {
        assertTrue(WhatsNew.parse(null).isEmpty())
        assertTrue(WhatsNew.parse("").isEmpty())
        val bad = WhatsNew.parse("## 2026-13-45\n- ✅ ligne\n## 2026-12-01\n-sans espace\n- 🔧 bonne ligne")
        assertEquals(1, bad.size)
        assertEquals("🔧 bonne ligne", bad.single().lines.single().toString())
    }

    @Test
    fun `the note block carries the dates, and the offer the lines the installed file lacks`() {
        val newer = "## 2026-12-20\n- 🗺️ « Rando été » passe aux photos aériennes au zoom 19\n\n$file"
        val note = "${WhatsNew.noteBlock(newer)}\n\nAPK de release…"
        val changes = WhatsNew.changes(note, file)!!
        assertEquals(
            listOf("🗺️ « Rando été » passe aux photos aériennes au zoom 19"),
            changes.lines.map {
                it.toString()
            },
        )
        assertFalse(changes.more)
        assertTrue(WhatsNew.changes(WhatsNew.noteBlock(file), file)!!.lines.isEmpty(), "nothing new")
        assertNull(WhatsNew.changes("note sans bloc", file), "releases before the block")
    }

    @Test
    fun `six lines at most, then more`() {
        val many = (1..8).joinToString("\n", prefix = "## 2026-12-20\n") { "- 🔧 Correction $it" }
        val changes = WhatsNew.changes(WhatsNew.noteBlock(many), file)!!
        assertEquals(6, changes.lines.size)
        assertTrue(changes.more)
    }
}
