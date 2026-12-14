package fr.toolmap.core.avalanche

import fr.toolmap.core.terrain.TerrainMask
import java.time.LocalDateTime

/**
 * What the banner of the risk layer says of a bulletin (spec P41, § 5.6 and § 5.12, aperçu `05-B-couleurs`): the
 * massif's name, the levels of the bulletin (ringed among 1 to 5), how they split, the aspects it marks and when it was
 * issued. The words are the app's; this is the arithmetic.
 */
data class RiskSummary(
    val massif: Int,
    val name: String,
    /** The levels the bulletin gives today (the highest of the day where it changes, Q5 a). */
    val levels: Set<Int>,
    val split: Split,
    /** The aspects of `PENTE` (TerrainMask bits), 0 when none is marked or all are. */
    val aspects: Int,
    val issued: LocalDateTime,
) {
    /** How the levels of the day split. */
    sealed interface Split {
        /** One level everywhere. */
        data class One(
            val level: Int,
        ) : Split

        /** [above] over [altitude] m, [below] under it. */
        data class Altitude(
            val above: Int,
            val below: Int,
            val altitude: Int,
        ) : Split

        /** [first] on the half of the compass [firstHalf] (N, S, E or W), [second] on [secondHalf]. */
        data class Halves(
            val first: Int,
            val firstHalf: Char,
            val second: Int,
            val secondHalf: Char,
        ) : Split
    }

    companion object {
        /** The summary of [bulletin], or null when it gives no level. */
        fun of(bulletin: AvalancheBulletin): RiskSummary? {
            val split = RiskLevels.of(bulletin)
            val levels = (split.above + split.below).filter { it in 1..MAX_LEVEL }.toSortedSet()
            if (levels.isEmpty()) return null
            val risk = bulletin.risk
            val altitude = split.altitude
            val above = split.above.max()
            val below = split.below.max()
            val half1 = half(risk.zone1)
            val half2 = half(risk.zone2)
            val shape =
                when {
                    altitude != null && above != below && above > 0 && below > 0 -> {
                        Split.Altitude(above, below, altitude)
                    }

                    altitude == null && levels.size == 2 && half1 != null && half2 != null && half1 != half2 -> {
                        Split.Halves(risk.level1Day(), half1, risk.level2Day(), half2)
                    }

                    else -> {
                        Split.One(levels.last())
                    }
                }
            val aspects = bulletin.aspects and TerrainMask.ALL_ASPECTS
            return RiskSummary(
                massif = bulletin.massif,
                name = displayName(bulletin.massifName),
                levels = levels,
                split = shape,
                aspects = if (aspects == TerrainMask.ALL_ASPECTS) 0 else aspects,
                issued = bulletin.issued,
            )
        }

        /**
         * The name of a massif as the bulletin writes it (« MONT-BLANC », « HAUTE-ARIEGE ») in the case and with the
         * accents of the app (« Mont-Blanc », « Haute-Ariège »).
         */
        fun displayName(name: String): String =
            WORD.replace(name.trim().lowercase()) { word ->
                ACCENTS[word.value] ?: if (word.value in SMALL && word.range.first > 0) {
                    word.value
                } else {
                    word.value.replaceFirstChar { it.titlecase() }
                }
            }

        /**
         * « du Mont-Blanc », « des Aravis », « de la Chartreuse », « de l'Oisans », « de Belledonne »: the name of a
         * massif ([displayName]) after « de », for the title of its bulletin (« Bulletin du Mont-Blanc »).
         */
        fun ofMassif(name: String): String {
            val article =
                ARTICLES[name.lowercase()] ?: if (name.firstOrNull()?.lowercaseChar() in VOWELS) "d'" else "de "
            return article + name
        }

        /** The article of the French massifs that is not a plain « de » (or « d' » before a vowel). */
        private val ARTICLES: Map<String, String> =
            listOf(
                "du " to "chablais mont-blanc beaufortain thabor vercors pelvoux queyras dévoluy champsaur " +
                    "haut-var/haut-verdon mercantour cinto-rotondo renoso-incudine pays-basque luchonnais couserans " +
                    "capcir-puymorens",
                "des " to "aravis bauges grandes-rousses",
                "de la " to "haute-tarentaise chartreuse maurienne vanoise haute-maurienne haute-bigorre haute-ariège",
                "de l'" to "oisans embrunais-parpaillon ubaye",
            ).flatMap { (article, names) -> names.split(' ').map { it to article } }.toMap()

        private val VOWELS = "aeiouyéèêàâîôû".toSet()

        /** The words of the French massifs' names that the bulletins write without their accents. */
        private val ACCENTS =
            mapOf(
                "devoluy" to "Dévoluy",
                "ariege" to "Ariège",
                "barthelemy" to "Barthélemy",
                "pyrenees" to "Pyrénées",
            )

        private val WORD = Regex("[a-zà-ÿ]+")

        private val SMALL = setOf("de", "du", "des", "la", "le", "les", "et")

        private fun half(loc: String): Char? =
            when (loc.trim().uppercase().firstOrNull()) {
                'N' -> 'N'
                'S' -> 'S'
                'E' -> 'E'
                'O', 'W' -> 'W'
                else -> null
            }

        private fun Risk.level1Day(): Int = maxOf(level1 ?: 0, change1 ?: 0)

        private fun Risk.level2Day(): Int = maxOf(level2 ?: 0, change2 ?: 0)

        private const val MAX_LEVEL = 5
    }
}
