package fr.toolmap.core.geo

/**
 * What a text without any position still offers (P41.10, docs/specs/sans-reseau.md § 2.3, `img/a4-4b.png`): the words
 * to search in « Recherche » (« Chercher « Pic Blanc » »), and the app of a shortened link. Nothing is sent anywhere:
 * the search waits for « Valider ».
 */
object ReceivedWords {
    /** The most words put in the search. */
    const val MAX_WORDS = 4

    private val URL = Regex("""(?i)\b(?:https?://|www\.|geo:|toolmap://)\S*""")

    /** A word not glued to digits: a code such as `8FQ833RC+R4` gives no « FQ RC R ». */
    private val WORD = Regex("""(?<![\p{L}\p{N}])\p{L}[\p{L}'’-]*(?![\p{N}])""")

    /**
     * The words to search: the address of a `geo:0,0?q=…` link, else the longest run of capitalised words that does not
     * open the text (« Parking du Pic Blanc demain 8h » gives « Pic Blanc »: the first word of a sentence is always
     * capitalised), else the run that opens it, else the first words. `null` when the text has no word.
     */
    fun of(
        text: String,
        unresolved: UnresolvedLink?,
    ): String? {
        unresolved?.query?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        val words =
            WORD
                .findAll(URL.replace(text.take(PositionExtractor.MAX_LENGTH), " "))
                .map { it.value.trimEnd('\'', '’', '-') }
                .filter { it.isNotEmpty() }
                .toList()
        if (words.isEmpty()) return null
        val runs = ArrayList<IntRange>()
        var start = -1
        for (i in 0..words.size) {
            val capital = i < words.size && words[i].first().isUpperCase()
            if (capital && start < 0) start = i
            if (!capital && start >= 0) {
                runs += start until i
                start = -1
            }
        }
        val run =
            runs.filter { it.first > 0 }.maxByOrNull { it.count() }
                ?: runs.firstOrNull()
                ?: (0 until words.size)
        return words.subList(run.first, minOf(run.last + 1, run.first + MAX_WORDS)).joinToString(" ")
    }

    /** The app whose shortened link [link] is, for « Ce lien de Google Maps est raccourci » ; `null` if unknown. */
    fun shortLinkApp(link: String): String? {
        val lower = link.lowercase()
        return when {
            "goo.gl" in lower -> "Google Maps"
            "maps.apple" in lower -> "Plans"
            else -> null
        }
    }
}
