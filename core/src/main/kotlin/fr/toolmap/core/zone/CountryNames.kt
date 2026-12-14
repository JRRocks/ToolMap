package fr.toolmap.core.zone

import java.text.Collator
import java.text.Normalizer
import java.util.Locale

/**
 * The names of the countries of [CountryMap] in a language (French in the app), from the country names of the system
 * (ISO 3166 alpha-3 to alpha-2, then [Locale.getDisplayCountry]), for the tab Pays of « Zone du calque » (P41.2.3).
 */
class CountryNames(
    private val language: Locale = Locale.FRENCH,
) {
    private val collator = Collator.getInstance(language).apply { strength = Collator.PRIMARY }

    /** The name of [code], the code itself when the system has none. */
    fun of(code: String): String {
        val alpha2 = ALPHA2[code] ?: return code
        return Locale.Builder().setRegion(alpha2).build().getDisplayCountry(language).ifEmpty { code }
    }

    /** [codes] in the alphabetical order of their names (« Égypte » with the E). */
    fun sorted(codes: Collection<String>): List<String> {
        val names = codes.associateWith(::of)
        return codes.sortedWith { a, b -> collator.compare(names.getValue(a), names.getValue(b)) }
    }

    /** Whether the name of [code] holds [query], case and accents aside (« cote » finds « Côte d'Ivoire »). */
    fun matches(
        code: String,
        query: String,
    ): Boolean {
        val wanted = plain(query.trim())
        return wanted.isEmpty() || plain(of(code)).contains(wanted) || code.contains(query.trim(), ignoreCase = true)
    }

    companion object {
        /** Alpha-3 to alpha-2, with Kosovo, which the system lists under its user-assigned codes. */
        private val ALPHA2: Map<String, String> by lazy {
            Locale.getISOCountries().associateBy { Locale.Builder().setRegion(it).build().isO3Country } +
                ("XKX" to "XK")
        }

        /** Lower case, without accents, with straight apostrophes. */
        fun plain(text: String): String =
            Normalizer
                .normalize(text, Normalizer.Form.NFD)
                .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
                .replace('’', '\'')
                .lowercase(Locale.ROOT)
    }
}
