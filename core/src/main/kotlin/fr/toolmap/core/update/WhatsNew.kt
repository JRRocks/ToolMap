package fr.toolmap.core.update

import fr.toolmap.core.problem.Problems
import java.time.LocalDate
import java.time.format.DateTimeParseException

/*
 * « Nouveautés » written for the user (P41.18.6, docs/specs/app-update.md § 3.5): `app/src/main/assets/nouveautes.md`,
 * dates `## AAAA-MM-JJ` newest first, one line `- <émoji> <texte>` per change. The CI copies its ten latest dates into
 * the note of each release between `<!-- nouveautes -->` and `<!-- /nouveautes -->` (§ 3.5); the offer shows the lines
 * of that block the installed file does not have (« Ce qui change », P41.18.7).
 */

/** One change: its emoji and its words. */
data class WhatsNewLine(
    val emoji: String,
    val text: String,
) {
    override fun toString(): String = "$emoji $text"
}

/** The changes of one date. */
data class WhatsNewSection(
    val date: LocalDate,
    val lines: List<WhatsNewLine>,
)

object WhatsNew {
    const val NOTE_START = "<!-- nouveautes -->"
    const val NOTE_END = "<!-- /nouveautes -->"

    /** How many dates the page shows (§ 3.5) and how many the note of a release carries. */
    const val PAGE_DATES = 5
    const val NOTE_DATES = 10

    /** How many new lines « Ce qui change » shows before « … et d'autres nouveautés » (§ 3.5). */
    const val OFFER_LINES = 6

    private val DATE = Regex("""^##\s+(\d{4}-\d{2}-\d{2})\s*$""")
    private val LINE = Regex("""^-\s+(\S+)\s+(.+?)\s*$""")

    /**
     * The sections of [text], in their order; a malformed date or line is skipped and said ([Problems.expected]: the
     * file is written by hand), never a crash.
     */
    fun parse(text: String?): List<WhatsNewSection> {
        val sections = mutableListOf<WhatsNewSection>()
        var date: LocalDate? = null
        var lines = mutableListOf<WhatsNewLine>()

        fun close() {
            date?.let { if (lines.isNotEmpty()) sections += WhatsNewSection(it, lines) }
            lines = mutableListOf()
        }
        var inComment = false
        for (raw in text.orEmpty().lineSequence()) {
            val line = raw.trim()
            if (inComment) {
                if (line.contains("-->")) inComment = false
                continue
            }
            if (line.startsWith("<!--")) {
                inComment = !line.contains("-->")
                continue
            }
            val dateMatch = DATE.matchEntire(line)
            when {
                dateMatch != null -> {
                    close()
                    date =
                        try {
                            LocalDate.parse(dateMatch.groupValues[1])
                        } catch (e: DateTimeParseException) {
                            Problems.expected("whatsnew.date", e)
                            null
                        }
                }

                line.startsWith("- ") && date != null -> {
                    val match = LINE.matchEntire(line)
                    if (match == null) {
                        Problems.expected("whatsnew.line", IllegalArgumentException("malformed line"))
                    } else {
                        lines += WhatsNewLine(match.groupValues[1], match.groupValues[2])
                    }
                }
            }
        }
        close()
        return sections
    }

    /** The block a release note carries: the [NOTE_DATES] latest dates of [file], between the two markers. */
    fun noteBlock(file: String): String {
        val sections = parse(file).take(NOTE_DATES)
        return buildString {
            append(NOTE_START).append('\n')
            for (section in sections) {
                append("## ").append(section.date).append('\n')
                section.lines.forEach { append("- ").append(it).append('\n') }
                append('\n')
            }
            append(NOTE_END)
        }
    }

    /** The lines of the block of a release [note]; `null` when the note has no block (releases before this). */
    fun linesOfNote(note: String?): List<WhatsNewLine>? {
        val text = note ?: return null
        val start = text.indexOf(NOTE_START)
        val end = text.indexOf(NOTE_END)
        if (start < 0 || end < start) return null
        return parse(text.substring(start + NOTE_START.length, end)).flatMap { it.lines }
    }

    /** What « Ce qui change » shows: the lines of [note] that [installed] does not have, at most [OFFER_LINES]. */
    fun changes(
        note: String?,
        installed: String?,
    ): OfferChanges? {
        val lines = linesOfNote(note) ?: return null
        val known = parse(installed).flatMap { it.lines }.map { it.toString() }.toSet()
        val fresh = lines.filter { it.toString() !in known }.distinctBy { it.toString() }
        return OfferChanges(fresh.take(OFFER_LINES), more = fresh.size > OFFER_LINES)
    }
}

/** « Ce qui change »: the new lines, and whether there are more (« … et d'autres nouveautés »). */
data class OfferChanges(
    val lines: List<WhatsNewLine>,
    val more: Boolean,
)
