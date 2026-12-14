package fr.toolmap.core.avalanche

import fr.toolmap.core.terrain.TerrainMask
import java.time.LocalDateTime

/**
 * What the sheet of a bulletin says (spec P41, § 5.6, aperçu `06-bulletin`), beyond the banner's [summary]: until when
 * it is valid, the aspects it marks, how the level changes in the day (Q5 a: the map keeps the highest), the snow and
 * tomorrow. The words are the app's; this is the arithmetic.
 */
data class BulletinDetails(
    val summary: RiskSummary,
    val validUntil: LocalDateTime?,
    /** The aspects of `PENTE` as the bulletin marks them (TerrainMask bits; 0: none). */
    val markedAspects: Int,
    /** The zones whose level changes in the day (`EVOLURISQUE`), in the order of the bulletin. */
    val dayChanges: List<DayChange>,
    /** The highest level of the day, the one the map shows. */
    val dayHighest: Int,
    val snow: Snow?,
    val tomorrow: Tomorrow?,
) {
    /** Where a level applies. */
    sealed interface Zone {
        data class Above(
            val altitude: Int,
        ) : Zone

        data class Below(
            val altitude: Int,
        ) : Zone

        /** The half of the compass N, S, E or W. */
        data class Half(
            val half: Char,
        ) : Zone

        data object Everywhere : Zone
    }

    /** [morning] then [afternoon] in [zone]. */
    data class DayChange(
        val morning: Int,
        val afternoon: Int,
        val zone: Zone,
    )

    /** The lowest altitude of the snow on the north and the south slopes (m; null: not given). */
    data class Snow(
        val north: Int?,
        val south: Int?,
    )

    /** The highest level of tomorrow, and how it compares with today's: -1 lower, 0 the same, 1 higher. */
    data class Tomorrow(
        val level: Int,
        val trend: Int,
    )

    companion object {
        /** The details of [bulletin], or null when it gives no level. */
        fun of(bulletin: AvalancheBulletin): BulletinDetails? {
            val summary = RiskSummary.of(bulletin) ?: return null
            val risk = bulletin.risk
            val dayHighest = summary.levels.max()
            val zones = zones(risk, summary.split)
            val changes =
                listOf(
                    Triple(risk.level1, risk.change1, zones.first),
                    Triple(risk.level2, risk.change2, zones.second),
                ).mapNotNull { (level, change, zone) ->
                    if (level == null || change == null || change == level || zone == null) return@mapNotNull null
                    if (level !in LEVELS || change !in LEVELS) return@mapNotNull null
                    DayChange(level, change, zone)
                }.distinct()
            val snow =
                bulletin.snow
                    ?.let { Snow(it.northLimit?.takeIf { m -> m >= 0 }, it.southLimit?.takeIf { m -> m >= 0 }) }
                    ?.takeIf { it.north != null || it.south != null }
            val today = risk.highest?.takeIf { it in LEVELS } ?: dayHighest
            val tomorrow =
                risk.highestTomorrow?.takeIf { it in LEVELS }?.let { Tomorrow(it, (it - today).coerceIn(-1, 1)) }
            return BulletinDetails(
                summary = summary,
                validUntil = bulletin.validUntil,
                markedAspects = bulletin.aspects and TerrainMask.ALL_ASPECTS,
                dayChanges = changes,
                dayHighest = dayHighest,
                snow = snow,
                tomorrow = tomorrow,
            )
        }

        /** The zones of `RISQUE1` and `RISQUE2`, as [RiskLevels] reads them; null for a zone of no use. */
        private fun zones(
            risk: Risk,
            split: RiskSummary.Split,
        ): Pair<Zone?, Zone?> =
            when (split) {
                is RiskSummary.Split.Altitude -> {
                    val firstBelow = risk.zone1.trim().startsWith('<') || risk.zone2.trim().startsWith('>')
                    val above = Zone.Above(split.altitude)
                    val below = Zone.Below(split.altitude)
                    if (firstBelow) below to above else above to below
                }

                is RiskSummary.Split.Halves -> {
                    Zone.Half(split.firstHalf) to Zone.Half(split.secondHalf)
                }

                is RiskSummary.Split.One -> {
                    Zone.Everywhere to (if (risk.level2 == null) null else Zone.Everywhere)
                }
            }

        private val LEVELS = 1..5
    }
}
