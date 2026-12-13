package fr.toolmap.core.geo

import fr.toolmap.core.track.Geodesy

/** How a position was written in a text (docs/specs/sans-reseau.md § 2.2). */
enum class PositionForm {
    DECIMAL,
    DEGREES,
    LABELLED,
    UTM,
    MGRS,
    LAMBERT93,
    PLUS_CODE,
    GEO_URI,
    GOOGLE_MAPS,
    APPLE_MAPS,
    OPENSTREETMAP,
    OSMAND,
    ORGANIC_MAPS,
    WAZE,
    TOOLMAP,
}

/** One position found in a text, in WGS 84 degrees. */
data class FoundPosition(
    val lat: Double,
    val lon: Double,
    val form: PositionForm,
    /** Where the position is written in the text: [start] inclusive, [end] exclusive. */
    val start: Int,
    val end: Int,
    /** The word before the position, or the name carried by a link; `null` when there is none. */
    val label: String? = null,
    /** Metres, when the text gives it (a `geo:` link with three numbers, a ToolMap page). */
    val altitude: Double? = null,
    /** Metres, when a ToolMap page link gives it. */
    val accuracy: Double? = null,
    /** Unix seconds of the reading, when a ToolMap page link gives it. */
    val time: Long? = null,
)

/** A link that leads to a position only through the network: shortened map links, `geo:0,0?q=<address>`. */
data class UnresolvedLink(
    val text: String,
    /** The address or place name to search, for `geo:0,0?q=…`; `null` for a shortened link. */
    val query: String?,
)

/** What [PositionExtractor] found in a text. */
data class ExtractedPositions(
    val positions: List<FoundPosition>,
    /** The first link that needs the network or a search to give its position, if any. */
    val unresolved: UnresolvedLink? = null,
    /** Whether the text was longer than [PositionExtractor.MAX_LENGTH]: the rest was not read. */
    val truncated: Boolean = false,
)

/**
 * Finds the positions written in any text: a message, a map link, a note (docs/specs/sans-reseau.md § 2.2, P41.10).
 * Map links are read first ([MapLinks], offline); then regular expressions find candidates among the written
 * coordinates and [CoordinateParser] and [GridReference] validate them, so that the app has one way of reading a
 * position. A bare pair of decimal numbers needs four decimals on each side: times, prices, dates, versions and phone
 * numbers give nothing. No network access.
 */
object PositionExtractor {
    /** Characters read; the rest of a longer text is ignored (and said so by [ExtractedPositions.truncated]). */
    const val MAX_LENGTH = 10_000

    /** Positions kept at most. */
    const val MAX_POSITIONS = 20

    /** Two positions closer than this are the same one (the text and the link of one message). */
    private const val SAME_POSITION_METERS = 2.0

    private const val H_BEFORE = """(?<![\p{L}\p{N}])"""
    private const val H_AFTER = """(?![\p{L}])"""
    private const val HEMI = """[NSEWO]"""
    private const val DEG = """[°º˚]"""
    private const val MIN_MARK = """['′’´]"""
    private const val SEC_MARK = """(?:["″”]|'')"""

    /** One coordinate with a degree sign: `45°05'31.6"N`, `N 45° 05.526'`, `45.0921° N`. */
    private const val WITH_DEGREES =
        "(?:$H_BEFORE$HEMI\\s?)?[-+−]?\\d{1,3}(?:[.,]\\d+)?\\s?$DEG" +
            "(?:\\s?\\d{1,2}(?:[.,]\\d+)?\\s?$MIN_MARK)?(?:\\s?\\d{1,2}(?:[.,]\\d+)?\\s?$SEC_MARK)?" +
            "(?:\\s?$HEMI$H_AFTER)?"

    /** One coordinate led by a hemisphere letter, without a degree sign: `N 45 05.526`, `E6.0703`. */
    private const val LETTER_FIRST =
        "$H_BEFORE$HEMI\\s?\\d{1,3}(?:[.,]\\d+)?" +
            "(?:\\s\\d{1,2}(?:[.,]\\d+)?)?(?:\\s\\d{1,2}(?:[.,]\\d+)?)?(?![\\d.,]\\d)"

    /** One decimal coordinate followed by its hemisphere letter: `45.0921N`. */
    private const val LETTER_LAST = """(?<![\d.,])\d{1,3}[.,]\d+\s?$HEMI$H_AFTER"""

    private val DEGREE_SIGN = Regex(DEG)

    private const val ONE = "(?:$WITH_DEGREES|$LETTER_FIRST|$LETTER_LAST)"

    private val DEGREES_PAIR = Regex("""$ONE\s*[,;/]?\s*$ONE""")

    private val DECIMAL_DOT =
        Regex("""(?<![\d.,/:])[-+−]?\d{1,2}\.\d{4,}(?:\s*[,;/]\s*|\s+)[-+−]?\d{1,3}\.\d{4,}(?!\d|[.,/:]\d)""")
    private val DECIMAL_COMMA =
        Regex("""(?<![\d.,/:])[-+−]?\d{1,2},\d{4,}(?:\s*[;/]\s*|,\s+|\s+)[-+−]?\d{1,3},\d{4,}(?!\d|[.,/:]\d)""")
    private val DECIMAL_NUMBER = Regex("""[-+−]?\d+(?:[.,]\d+)?""")

    private val LABELLED =
        Regex(
            """(?<![\p{L}])lat(?:itude)?\s*[:=]?\s*([-+−]?\d{1,2}(?:[.,]\d+)?)\s*°?\s*[,;/]?\s*(?:et\s+)?""" +
                """(?:lon(?:g(?:itude)?)?|lng)\s*[:=]?\s*([-+−]?\d{1,3}(?:[.,]\d+)?)""",
            RegexOption.IGNORE_CASE,
        )

    private val MGRS =
        Regex(
            """(?<![\p{L}\p{N}.])(?:MGRS\s*)?\d{1,2}\s?[C-HJ-NP-X]\s?[A-HJ-NP-Z][A-HJ-NP-V]\s?""" +
                """(?:\d{1,5}\s\d{1,5}|\d{2,10})(?![\p{L}\p{N}]|[.,]\d)""",
        )
    private val UTM =
        Regex(
            """(?<![\p{L}\p{N}.])(?:UTM\s*)?\d{1,2}\s?[C-HJ-NP-X](?:\s+|\s?E\s?)""" +
                """\d{5,7}(?:\.\d+)?\s?(?:m\s?)?(?:E\s?)?[,;]?\s*""" +
                """(?:N\s?)?\d{6,8}(?:\.\d+)?(?:\s?m)?(?:\s?N)?(?![\p{L}\p{N}]|[.,]\d)""",
        )
    private val LAMBERT =
        Regex(
            """(?<![\p{L}])(?:L[\s-]?93|Lambert[\s-]*93)\s*:?\s*(?:[XE]\s*[:=]?\s*)?""" +
                """(\d{5,7}(?:[.,]\d+)?)\s*(?:m\s*)?""" +
                """(?:E\s*)?[,;]?\s*(?:[YN]\s*[:=]?\s*)?(\d{7}(?:[.,]\d+)?)(?:\s*m)?(?:\s*N(?![\p{L}]))?""",
            RegexOption.IGNORE_CASE,
        )

    /** A full Plus Code, `8FQ833RC+R4` ([PlusCode]); a short one needs a place and is not read. */
    private val PLUS =
        Regex(
            """(?<![\p{L}\p{N}+])[2-9CFGHJMPQRVWX]{8}\+(?:[2-9CFGHJMPQRVWX]{2,7})?(?![\p{L}\p{N}+])""",
            RegexOption.IGNORE_CASE,
        )

    private val WORD = Regex("""[\p{L}\p{N}'’-]+""")
    private val SMALL_WORDS =
        setOf(
            "a",
            "à",
            "au",
            "aux",
            "de",
            "du",
            "des",
            "d",
            "le",
            "la",
            "les",
            "l",
            "en",
            "et",
            "est",
            "sur",
            "vers",
            "chez",
            "un",
            "une",
            "ici",
            "on",
            "ma",
            "mon",
            "ta",
            "ton",
            "sa",
            "son",
            "notre",
            "votre",
            "nous",
            "je",
            "il",
            "elle",
            "suis",
            "sommes",
            "c",
            "the",
            "at",
            "to",
            "in",
            "of",
            "is",
            "par",
            "pour",
            "sous",
            "dans",
            "puis",
            "ensuite",
            "voici",
            "voilà",
            "voir",
            "rdv",
            "avec",
            "ou",
            "and",
            "or",
            "then",
        )

    fun extract(text: String): ExtractedPositions {
        val truncated = text.length > MAX_LENGTH
        val input = if (truncated) text.substring(0, MAX_LENGTH) else text
        val found = ArrayList<FoundPosition>()
        val blank = StringBuilder(input)

        val links = MapLinks.find(input)
        for (link in links.positions) found += link
        for (range in MapLinks.LINK.findAll(input).map { it.range }) blankOut(blank, range.first, range.last + 1)

        scan(blank, PLUS, PositionForm.PLUS_CODE, found) { PlusCode.decode(it.value) }
        scan(blank, MGRS, PositionForm.MGRS, found) { validateGrid(it) }
        scan(blank, LAMBERT, PositionForm.LAMBERT93, found) { m -> lambert(m) }
        scan(blank, UTM, PositionForm.UTM, found) { validateGrid(it) }
        scan(blank, DEGREES_PAIR, PositionForm.DEGREES, found) { m -> degrees(m.value) }
        scan(blank, LABELLED, PositionForm.LABELLED, found) { m -> labelled(m) }
        scan(blank, DECIMAL_DOT, PositionForm.DECIMAL, found) { m -> decimal(m.value) }
        scan(blank, DECIMAL_COMMA, PositionForm.DECIMAL, found) { m -> decimal(m.value) }

        val ordered =
            found.sortedBy { it.start }.map {
                if (it.label ==
                    null
                ) {
                    it.copy(label = labelBefore(input, it, found))
                } else {
                    it
                }
            }
        return ExtractedPositions(dedupe(ordered).take(MAX_POSITIONS), links.unresolved, truncated)
    }

    private inline fun scan(
        blank: StringBuilder,
        regex: Regex,
        form: PositionForm,
        found: MutableList<FoundPosition>,
        validate: (MatchResult) -> Pair<Double, Double>?,
    ) {
        val snapshot = blank.toString()
        for (m in regex.findAll(snapshot)) {
            val (lat, lon) = validate(m) ?: continue
            if (!plausible(lat, lon)) continue
            found += FoundPosition(lat, lon, form, m.range.first, m.range.last + 1)
            blankOut(blank, m.range.first, m.range.last + 1)
        }
    }

    private fun blankOut(
        blank: StringBuilder,
        start: Int,
        end: Int,
    ) {
        for (i in start until end) blank.setCharAt(i, ' ')
    }

    internal fun plausible(
        lat: Double,
        lon: Double,
    ): Boolean =
        lat in -90.0..90.0 && lon in -180.0..180.0 && !(lat == 0.0 && lon == 0.0) && !lat.isNaN() && !lon.isNaN()

    private fun success(text: String): Pair<Double, Double>? =
        (CoordinateParser.parse(text) as? ParsedCoordinate.Success)?.let { it.lat to it.lon }

    private fun validateGrid(m: MatchResult): Pair<Double, Double>? =
        (GridReference.parse(m.value) as? ParsedCoordinate.Success)?.let { it.lat to it.lon }

    private fun lambert(m: MatchResult): Pair<Double, Double>? {
        val e = m.groupValues[1].replace(',', '.')
        val n = m.groupValues[2].replace(',', '.')
        return (GridReference.parse("L93 $e $n") as? ParsedCoordinate.Success)?.let { it.lat to it.lon }
    }

    /**
     * A pair with degree signs or hemisphere letters. Without a degree sign, it needs three decimals or a minutes
     * field, so that road names (`N7 E5`) are not read as positions.
     */
    private fun degrees(text: String): Pair<Double, Double>? {
        val numbers = DECIMAL_NUMBER.findAll(text).map { it.value }.toList()
        val precise =
            numbers.any { n ->
                n.substringAfter('.', "").length >= 3 || n.substringAfter(',', "").length >= 3
            }
        if (!DEGREE_SIGN.containsMatchIn(text) && !precise && numbers.size < 4) return null
        return success(text)
    }

    private fun labelled(m: MatchResult): Pair<Double, Double>? {
        val lat = m.groupValues[1].replace(',', '.').replace('−', '-')
        val lon = m.groupValues[2].replace(',', '.').replace('−', '-')
        return success("$lat; $lon")
    }

    private fun decimal(text: String): Pair<Double, Double>? {
        val numbers = DECIMAL_NUMBER.findAll(text).map { it.value.replace(',', '.').replace('−', '-') }.toList()
        if (numbers.size != 2) return null
        return success("${numbers[0]}; ${numbers[1]}")
    }

    /** Up to three words just before [position], stopping at a small word, a punctuation mark or another position. */
    private fun labelBefore(
        text: String,
        position: FoundPosition,
        all: List<FoundPosition>,
    ): String? {
        val floor = all.filter { it.end <= position.start }.maxOfOrNull { it.end } ?: 0
        var i = position.start
        // One colon, dash or opening bracket right before the position belongs to it ("parking : 45.09, 6.07").
        while (i > floor && text[i - 1].isWhitespace()) i--
        if (i > floor && text[i - 1] in ":-–(=") i--
        val words = ArrayList<String>()
        while (words.size < 3) {
            while (i > floor && text[i - 1] == ' ') i--
            if (i <= floor) break
            val end = i
            while (i > floor && (text[i - 1].isLetterOrDigit() || text[i - 1] in "'’-")) i--
            if (i == end) break
            val word = text.substring(i, end)
            if (!WORD.matches(word) || word.lowercase() in SMALL_WORDS || word.lowercase().endsWith("'") ||
                word.all { it.isDigit() }
            ) {
                break
            }
            // An elided article ("l'arrivée") keeps only the noun.
            val noun = word.substringAfterLast('\'').substringAfterLast('’')
            words.add(0, noun)
            if (noun != word) break
        }
        return words.joinToString(" ").takeIf { it.isNotBlank() }
    }

    /** One position per place: a later one within [SAME_POSITION_METERS] gives only its missing label or altitude. */
    private fun dedupe(positions: List<FoundPosition>): List<FoundPosition> {
        val kept = ArrayList<FoundPosition>()
        for (p in positions) {
            val index = kept.indexOfFirst { Geodesy.distance(it.lat, it.lon, p.lat, p.lon) < SAME_POSITION_METERS }
            if (index < 0) {
                kept += p
            } else {
                val k = kept[index]
                kept[index] =
                    k.copy(
                        label = k.label ?: p.label,
                        altitude = k.altitude ?: p.altitude,
                        accuracy = k.accuracy ?: p.accuracy,
                        time = k.time ?: p.time,
                    )
            }
        }
        return kept
    }
}
