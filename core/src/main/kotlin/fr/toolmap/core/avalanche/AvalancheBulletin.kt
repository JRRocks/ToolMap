package fr.toolmap.core.avalanche

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * One avalanche bulletin of Météo-France for one massif (P41.1, spec `slope-zone-maps.md` § 5.1), as its XML gives it.
 * Times are French legal time without offset in the XML, kept as such ([issued], [validUntil]…) and placed in
 * Europe/Paris by [zoned].
 */
data class AvalancheBulletin(
    /** Massif number, 1 to 74 for France (EAWS region [eawsRegion]). */
    val massif: Int,
    /** Massif name as the bulletin writes it (« CHABLAIS »), empty when absent. */
    val massifName: String,
    val issued: LocalDateTime,
    /** End of validity (`DATEVALIDITE`, else `DATEECHEANCE`); `null` when the bulletin gives none. */
    val validUntil: LocalDateTime?,
    val nextIssue: LocalDateTime?,
    val published: LocalDateTime?,
    /** A corrected bulletin (`AMENDEMENT`), which replaces the previous one. */
    val amended: Boolean,
    val risk: Risk,
    /** The most dangerous aspects, 8 bits as the terrain conditions (N = 1 … NW = 128); 0 when none is marked. */
    val aspects: Int,
    val aspectsComment: String,
    val natural: String,
    val accidental: String,
    val summary: String,
    /** « Avis » of high risk; empty most days. */
    val notice: String,
    val stabilityTitle: String,
    val stabilityText: String,
    /** Typical avalanche situations (EAWS codes 1 to 6), when the bulletin gives them. */
    val situations: List<Int>,
    val snow: SnowCover?,
) {
    /** The EAWS region of the massif, « FR-01 » to « FR-74 ». */
    val eawsRegion: String get() = "FR-%02d".format(massif)

    /**
     * True when [at] is past the end of validity; for a bulletin that gives none, past the end of the day after its
     * issue ([BulletinSchedule.usableOnMap]). An expired bulletin never colours the map.
     */
    fun isExpiredAt(at: ZonedDateTime): Boolean = !BulletinSchedule.usableOnMap(this, at)

    companion object {
        val FRENCH_TIME: ZoneId = ZoneId.of("Europe/Paris")

        fun zoned(time: LocalDateTime): ZonedDateTime = time.atZone(FRENCH_TIME)
    }
}

/**
 * The danger levels (1 to 5; `null` = not given). Two zones split by [altitude] (m) or by aspect, each with its level,
 * its level after the change during the day, and the zone it covers as the bulletin writes it ([zone1], [zone2]).
 */
data class Risk(
    val level1: Int?,
    val change1: Int?,
    val zone1: String,
    val level2: Int?,
    val change2: Int?,
    val zone2: String,
    val altitude: Int?,
    val highest: Int?,
    val comment: String,
    val highestTomorrow: Int?,
    val tomorrow: LocalDateTime?,
)

/** Snow cover: the lowest continuous snow on north and south slopes (m, `null` when not given), depths by altitude. */
data class SnowCover(
    val northLimit: Int?,
    val southLimit: Int?,
    val levels: List<SnowLevel>,
)

/** Snow depths (cm) at [altitude] (m) on north and south slopes. */
data class SnowLevel(
    val altitude: Int,
    val north: Int?,
    val south: Int?,
)

/** What reading a downloaded bulletin gave. */
sealed interface BulletinRead {
    data class Read(
        val bulletin: AvalancheBulletin,
    ) : BulletinRead

    /** The answer is a lone `<message>`: no bulletin (out of season). */
    data class NoBulletin(
        val message: String,
    ) : BulletinRead

    /** Not a bulletin we can read: the format may have changed (reported as a bug). */
    data object Unreadable : BulletinRead
}
