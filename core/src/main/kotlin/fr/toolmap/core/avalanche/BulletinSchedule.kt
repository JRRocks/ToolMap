package fr.toolmap.core.avalanche

import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * When a massif's bulletin is asked again (P41.1.6, `docs/specs/slope-zone-maps.md` § 5.4 and 5.5), from what is known
 * of it: the last request and its answer, and the bulletin kept. Pure rules, the times in French legal time.
 *
 * - A bulletin is asked again once older than the last expected publication (16:00 each day) or expired.
 * - Never more than one request per massif every 10 minutes from 15:30 to 18:30, when the bulletins come out, and
 *   every hour otherwise (camptocamp's durations).
 * - Out of season (the last answer was « no bulletin »): one request a day.
 * - A bulletin is never used on the map after its end of validity ([usableOnMap]).
 */
object BulletinSchedule {
    /** The hour the bulletins come out, every day of the season. */
    val PUBLICATION: LocalTime = LocalTime.of(16, 0)

    /** The busy window around the publication, with requests every [BUSY_GAP]. */
    val BUSY_FROM: LocalTime = LocalTime.of(15, 30)
    val BUSY_UNTIL: LocalTime = LocalTime.of(18, 30)
    val BUSY_GAP: Duration = Duration.ofMinutes(10)
    val QUIET_GAP: Duration = Duration.ofHours(1)

    /** What is known of a massif: its last request (and whether it found no bulletin) and the bulletin kept. */
    data class Known(
        val lastRequest: Instant? = null,
        val lastFoundNone: Boolean = false,
        val bulletin: AvalancheBulletin? = null,
        val receivedAt: Instant? = null,
    )

    /** True when the bulletin of a massif known as [known] should be asked now ([now]). */
    fun shouldRequest(
        known: Known,
        now: Instant,
    ): Boolean {
        val french = now.atZone(AvalancheBulletin.FRENCH_TIME)
        known.lastRequest?.let { last ->
            val time = french.toLocalTime()
            val gap = if (!time.isBefore(BUSY_FROM) && time.isBefore(BUSY_UNTIL)) BUSY_GAP else QUIET_GAP
            if (Duration.between(last, now) < gap) return false
            // Out of season: one request a day, the first of the French day.
            if (known.lastFoundNone &&
                last.atZone(AvalancheBulletin.FRENCH_TIME).toLocalDate() == french.toLocalDate()
            ) {
                return false
            }
        }
        val bulletin = known.bulletin ?: return true
        val received = known.receivedAt ?: return true
        return !usableOnMap(bulletin, french) || received.isBefore(lastPublication(french).toInstant())
    }

    /** The last publication expected at [at]: today at 16:00 once past, yesterday at 16:00 before. */
    fun lastPublication(at: ZonedDateTime): ZonedDateTime {
        val today = at.toLocalDate().atTime(PUBLICATION).atZone(AvalancheBulletin.FRENCH_TIME)
        return if (at.isBefore(today)) today.minusDays(1) else today
    }

    /**
     * True while [bulletin] may colour the map at [at]: before its end of validity, or, for a bulletin that gives none,
     * before the end of the day after its issue (a bulletin of 16:00 is for the next day). Never after.
     */
    fun usableOnMap(
        bulletin: AvalancheBulletin,
        at: ZonedDateTime,
    ): Boolean {
        val end =
            bulletin.validUntil?.let(AvalancheBulletin::zoned)
                ?: bulletin.issued.toLocalDate().plusDays(2).atStartOfDay(AvalancheBulletin.FRENCH_TIME)
        return at.isBefore(end)
    }
}
