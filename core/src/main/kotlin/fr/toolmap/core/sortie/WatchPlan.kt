package fr.toolmap.core.sortie

import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.WalkerState
import fr.toolmap.core.p2p.WatcherState

/**
 * The watcher's side of an outing (P41.8.3, docs/specs/sortie.md § 4.4): which outings this phone watches, when its
 * alarm rings, and what it answers to the walker. Pure: the alarms, the notifications and the group are the app's.
 */
object WatchPlan {
    /**
     * The outings entrusted to [selfId] and still on. [declinedAtRev] holds, for each outing refused here, the
     * walker's revision at the refusal: once the walker's phone wrote a later one, it received the refusal, and the
     * outing is no longer watched. Without that record, the alarm stays (one alarm too many is better than one less).
     */
    fun watched(
        outings: List<Outing>,
        selfId: Long,
        declinedAtRev: Map<Long, Long>,
    ): List<Outing> =
        outings.filter { o ->
            o.watcher == selfId &&
                o.walker != selfId &&
                !o.closed &&
                o.walkerState == WalkerState.ONGOING &&
                !declineReceived(o, declinedAtRev)
        }

    /** Whether the walker's phone received this phone's « Je ne peux pas » (§ 4.4). */
    fun declineReceived(
        o: Outing,
        declinedAtRev: Map<Long, Long>,
    ): Boolean = o.watcherState == WatcherState.DECLINED && declinedAtRev[o.id]?.let { o.walkerRev > it } == true

    /** The second the alarm rings: the return time plus the margin, or later when « Reporter 30 min » was touched. */
    fun ringSec(
        o: Outing,
        postponedToSec: Long?,
    ): Long = maxOf(o.alarmDueSec, postponedToSec ?: 0L)

    /**
     * « Alarme réglée pour 17:30 »: the watcher half to send once the alarm of [o] is set ([kind]), or `null` when the
     * walker already has this answer. A refusal is not answered again: the alarm stays set, silently.
     */
    fun answer(
        o: Outing,
        kind: AlarmKind,
        nowSec: Long,
    ): Outing? =
        when {
            o.watcherState == WatcherState.DECLINED -> {
                null
            }

            o.alarmSec == o.alarmDueSec && o.alarmKind == kind -> {
                null
            }

            else -> {
                o.copy(
                    watcherRev = o.watcherRev + 1,
                    alarmSec = o.alarmDueSec,
                    alarmKind = kind,
                    watcherStateSec = nowSec,
                )
            }
        }

    /** ⋮ « Je ne peux pas »: the watcher half that tells the refusal. */
    fun decline(
        o: Outing,
        nowSec: Long,
    ): Outing = o.copy(watcherRev = o.watcherRev + 1, watcherState = WatcherState.DECLINED, watcherStateSec = nowSec)

    /** « Sortie terminée » touched by the watcher (the walker called): final for everyone. */
    fun finish(
        o: Outing,
        nowSec: Long,
    ): Outing = o.copy(watcherRev = o.watcherRev + 1, watcherState = WatcherState.FINISHED, watcherStateSec = nowSec)

    /** The alarm rang here: « a sonné », which keeps the outing up to 7 days (§ 4.5). */
    fun rang(
        o: Outing,
        nowSec: Long,
    ): Outing = o.copy(watcherRev = o.watcherRev + 1, watcherState = WatcherState.RANG, watcherStateSec = nowSec)

    /** « Je m'en occupe »: the group knows someone handles it, and the others do not ring (§ 4.4, P41.8.6). */
    fun handle(
        o: Outing,
        nowSec: Long,
    ): Outing = o.copy(watcherRev = o.watcherRev + 1, watcherState = WatcherState.HANDLING, watcherStateSec = nowSec)

    /** « Reporter 30 min ». */
    const val POSTPONE_S = 30 * 60L

    /** Choice 11 A: the other members ring this long after the watcher. */
    const val GROUP_DELAY_S = 15 * 60L

    /**
     * The outings this phone does not watch but rings for, [GROUP_DELAY_S] after the watcher, when the walker asked
     * it (« Si … ne réagit pas », choice 11 A) and nobody answered « Je m'en occupe » or « Sortie terminée » meanwhile.
     */
    fun groupWatched(
        outings: List<Outing>,
        selfId: Long,
    ): List<Outing> =
        outings.filter { o ->
            o.warnGroup &&
                o.walker != selfId &&
                o.watcher != selfId &&
                !o.closed &&
                o.walkerState == WalkerState.ONGOING &&
                o.watcherState != WatcherState.HANDLING
        }

    /** When the other members ring: the watcher's alarm plus [GROUP_DELAY_S], or later when put off here. */
    fun groupRingSec(
        o: Outing,
        postponedToSec: Long?,
    ): Long = maxOf(o.alarmDueSec + GROUP_DELAY_S, postponedToSec ?: 0L)
}
