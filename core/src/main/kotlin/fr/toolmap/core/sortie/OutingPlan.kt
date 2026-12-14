package fr.toolmap.core.sortie

import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.WalkerState
import fr.toolmap.core.p2p.WatcherState
import fr.toolmap.core.track.Geodesy
import java.time.ZoneId

/** The walker's side of an outing entrusted to a watcher (P41.8.2, docs/specs/sortie.md § 4.2 and 4.3). */
object OutingPlan {
    /** « Marge avant l'alarme » (choice 8 A: 30 min by default). */
    val MARGINS = listOf(15, 30, 60, 120)
    const val DEFAULT_MARGIN = 30

    /** A watcher offline for longer receives the outing only once back online: the sheet says so. */
    const val OFFLINE_WARN_MS = 10 * 60_000L

    /** Online that long without « alarme réglée »: « version de ToolMap trop ancienne ? » (§ 4.6). */
    const val NO_ANSWER_S = 2 * 60L

    private const val QUARTER_MS = 15 * 60_000L

    /** The return time proposed by the sheet: rounded up to the quarter hour (16:58 → 17:00, 17:00 stays). */
    fun roundUp(ms: Long): Long = Math.floorDiv(ms + QUARTER_MS - 1, QUARTER_MS) * QUARTER_MS

    /**
     * « D'après « Aller vers » … et votre allure »: the way [ahead] to the objective, then back to the start by the
     * same way ([walked] and [ahead] walked the other way round), rounded up to the quarter hour.
     */
    fun proposedReturnMs(
        nowMs: Long,
        ahead: Leg,
        walked: Leg,
        pace: PaceModel,
    ): Long {
        val back = (walked + ahead).reversed()
        return roundUp(
            nowMs + pace.walkMillis(ahead.meters, ahead.ascent, ahead.descent) +
                pace.walkMillis(back.meters, back.ascent, back.descent),
        )
    }

    /** The night (end of the civil dusk) of the day of [returnMs] at the start; `null` in a polar day or night. */
    fun nightMs(
        returnMs: Long,
        lat: Double,
        lon: Double,
        zone: ZoneId,
    ): Long? = ReturnLimit.sunDay(ReturnLimit.day(returnMs, zone), zone, lat, lon).civilDusk
}

/**
 * « Pour les secours » beyond the persons and the activity (which have fields of their own in the frame): the phone,
 * the vehicle and the equipment, one per line in [Outing.rescueText], so that the watcher's « Que faire » finds each.
 */
data class RescueInfo(
    val phone: String = "",
    val vehicle: String = "",
    val equipment: String = "",
) {
    fun pack(): String = listOf(phone, vehicle, equipment).joinToString("\n") { it.replace('\n', ' ').trim() }

    companion object {
        fun unpack(text: String): RescueInfo {
            val parts = text.split('\n')
            return RescueInfo(parts.getOrElse(0) { "" }, parts.getOrElse(1) { "" }, parts.getOrElse(2) { "" })
        }
    }
}

/** What the walker's phone says of its outing: the line « Ma sortie » and its sheet (images 21a and 21b). */
sealed interface WalkerView {
    /** « Envoyée · en attente de son téléphone ». */
    data object Waiting : WalkerView

    /** Online for 2 min without an answer: « Son téléphone ne répond pas : version de ToolMap trop ancienne ? ». */
    data object NoAnswer : WalkerView

    /** « Confiée à Galaxy A54 · alarme à 17:30 », « ✓ Confiée à Galaxy A54, reçue à 09:08 ». */
    data class Confirmed(
        val alarmSec: Long,
        /** When the watcher's phone set the alarm, 0 when it did not say. */
        val receivedSec: Long,
        val approximate: Boolean,
    ) : WalkerView

    /** A new time was sent and not answered: « Pas encore reçu : son téléphone sonnera à l'ancienne heure (17:30) ». */
    data class ChangePending(
        val oldAlarmSec: Long,
    ) : WalkerView

    /** « Je ne peux pas »: in amber, « Choisir un autre veilleur ». */
    data object Declined : WalkerView

    /** Finished or cancelled, by either side. */
    data object Closed : WalkerView

    companion object {
        /**
         * [watcherOnlineSinceSec]: since when the watcher's phone is linked to the group, `null` while it is not.
         * The watcher writes the second it set the alarm in [Outing.watcherStateSec].
         */
        fun of(
            o: Outing,
            nowSec: Long,
            watcherOnlineSinceSec: Long?,
        ): WalkerView =
            when {
                o.closed || o.walkerState != WalkerState.ONGOING -> {
                    Closed
                }

                o.watcherState == WatcherState.DECLINED -> {
                    Declined
                }

                o.alarmSec == 0L -> {
                    val since = watcherOnlineSinceSec?.let { maxOf(it, o.createdSec) }
                    if (since != null && nowSec - since >= OutingPlan.NO_ANSWER_S) NoAnswer else Waiting
                }

                o.alarmSec != o.alarmDueSec -> {
                    ChangePending(o.alarmSec)
                }

                else -> {
                    Confirmed(o.alarmSec, o.watcherStateSec, o.alarmKind == AlarmKind.APPROXIMATE)
                }
            }
    }
}

/**
 * « De nouveau au départ : terminer la sortie ? » (spec § 4.3): asked once, when the walker comes back within
 * [NEAR_M] of the start after going [AWAY_M] from it. Never ends the outing by itself (choice 12 A).
 */
class StartReturnWatch(
    private val startLat: Double,
    private val startLon: Double,
) {
    private var away = false
    private var asked = false

    /** `true` once, at the first position back near the start after being away. */
    fun update(
        lat: Double,
        lon: Double,
    ): Boolean {
        val d = Geodesy.distance(startLat, startLon, lat, lon)
        if (d >= AWAY_M) away = true
        if (away && !asked && d <= NEAR_M) {
            asked = true
            return true
        }
        return false
    }

    /** The recording stopped here: near the start, the same question (spec § 4.3). */
    fun near(
        lat: Double,
        lon: Double,
    ): Boolean = Geodesy.distance(startLat, startLon, lat, lon) <= NEAR_M

    companion object {
        const val AWAY_M = 1_000.0
        const val NEAR_M = 200.0
    }
}
