package fr.toolmap.outing

import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.core.p2p.WatcherState
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.sortie.WatchPlan
import fr.toolmap.share.ShareUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What the watcher's phone remembers between two launches (spec § 4.4). */
data class WatchMemory(
    /** The outings whose « vous confie sa sortie » was shown. */
    val told: Set<Long> = emptySet(),
    /** For each outing refused here, the walker's revision at the refusal ([WatchPlan.watched]). */
    val declinedAtRev: Map<Long, Long> = emptyMap(),
    /** « Reporter 30 min » (P41.8.4): the second the alarm of each outing was put off to. */
    val postponedToSec: Map<Long, Long> = emptyMap(),
    /** The other members (P41.8.6): the time each outing last rang here, so that it rings once after a restart. */
    val groupRungSec: Map<Long, Long> = emptyMap(),
)

/** What the platform does for the watcher: the alarms, the notifications, the memory. The tests give a fake one. */
interface WatchPlatform {
    /**
     * Sets the alarm of [o] at [ringMs] (`setAlarmClock`, or `setAndAllowWhileIdle` without the permission) and the
     * plain notification at its return time; returns what was set.
     */
    fun set(
        o: Outing,
        ringMs: Long,
    ): AlarmKind

    /** Takes the alarms and the notifications of outing [id] away. */
    fun cancel(id: Long)

    /** « Pixel 7 vous confie sa sortie », « Retour prévu 17:00. Sans nouvelles à 17:30, ce téléphone sonnera. » */
    fun received(
        o: Outing,
        walkerName: String,
        kind: AlarmKind,
    )

    /** « Pixel 7 devait être de retour à 17:00 · alarme à 17:30 ». */
    fun returnPassed(
        o: Outing,
        walkerName: String,
    )

    /** The alarm of [o] (P41.8.4): its sound goes on until [stopRing]. [lastFix] is the walker's last position. */
    fun ring(
        o: Outing,
        walkerName: String,
        lastFix: PeerFix?,
    )

    /** The first button touched stops the alarm. */
    fun stopRing(id: Long)

    fun read(): WatchMemory

    fun write(memory: WatchMemory)
}

/** One outing this phone watches, as the block « Vous veillez sur … » of the sharing screen shows it (image 22). */
data class Watched(
    val outing: Outing,
    val walkerName: String,
    /** The alarm set on this phone, `null` while it is not (yet). */
    val alarm: AlarmKind?,
    val ringSec: Long,
    /** « Refus envoyé · votre alarme reste réglée tant que Pixel 7 ne l'a pas reçu ». */
    val declineSent: Boolean,
    /** The walker's last position received, `null` without one. */
    val lastFix: PeerFix?,
) {
    /** Epoch seconds of [lastFix]. */
    val lastFixSec: Long? get() = lastFix?.timeSec
}

/**
 * The watcher's side of an outing (P41.8.3, docs/specs/sortie.md § 4.4): on reception, the alarm is set at once,
 * without waiting for the watcher to open anything, and « alarme réglée pour 17:30 » goes back to the walker; « Je ne
 * peux pas » and « Sortie terminée ». [rearm] sets every alarm again (start of the phone, update, change of time).
 *
 * [send] is the group's ([fr.toolmap.share.ShareController.sendOuting]); the tests give a fake one, nothing goes to
 * the coordination server.
 */
class WatchController(
    private val share: StateFlow<ShareUi>,
    private val send: (Outing) -> Outing?,
    private val platform: WatchPlatform,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val mutableWatched = MutableStateFlow<List<Watched>>(emptyList())

    /** The outings this phone watches, for the sharing screen. */
    val watched: StateFlow<List<Watched>> = mutableWatched.asStateFlow()

    /** The outings of other watchers this phone rings for, 15 min after them (choice 11 A, P41.8.6). */
    private val mutableGroup = MutableStateFlow<List<Watched>>(emptyList())
    private val mutableAll = MutableStateFlow<List<Watched>>(emptyList())

    /** Every outing this phone rings for: its own watches and the group's (choice 11 A). */
    val alarms: StateFlow<List<Watched>> = mutableAll.asStateFlow()

    private val lock = Any()
    private var memory: WatchMemory? = null

    /** The alarm set for each outing: its time and its kind, to set it again only when it changes. */
    private val set = HashMap<Long, Pair<Long, AlarmKind>>()

    fun start() {
        scope.launch {
            share.collect { ui -> catchReported("outing.watch.update") { update(ui) } }
        }
    }

    /** After the start of the phone, an update of ToolMap or a change of time: Android forgot the alarms. */
    fun rearm() {
        synchronized(lock) { set.clear() }
        update(share.value)
    }

    private fun memory(): WatchMemory = memory ?: platform.read().also { memory = it }

    private fun remember(edit: (WatchMemory) -> WatchMemory) {
        val next = edit(memory())
        if (next == memory) return
        memory = next
        platform.write(next)
    }

    private fun update(ui: ShareUi) {
        val answers = ArrayList<Outing>()
        val due = ArrayList<Watched>()
        synchronized(lock) {
            if (!ui.inGroup) {
                set.keys.toList().forEach(platform::cancel)
                set.clear()
                mutableWatched.value = emptyList()
                mutableGroup.value = emptyList()
                mutableAll.value = emptyList()
                return
            }
            val mem = memory()
            val list = WatchPlan.watched(ui.outings, ui.selfId, mem.declinedAtRev)
            val group = WatchPlan.groupWatched(ui.outings, ui.selfId)
            val ids = (list + group).map { it.id }.toSet()
            for (id in set.keys - ids) {
                platform.cancel(id)
                set.remove(id)
            }
            val nowMs = clock()
            val nowSec = nowMs / MS_PER_S
            mutableWatched.value =
                list.map { o ->
                    val ringSec = WatchPlan.ringSec(o, mem.postponedToSec[o.id])
                    val ringMs = ringSec * MS_PER_S
                    val kept = set[o.id]?.takeIf { it.first == ringSec }?.second
                    val kind =
                        when {
                            kept != null -> kept

                            ringMs > nowMs -> platform.set(o, ringMs).also { set[o.id] = ringSec to it }

                            // Its time passed: kept, so that its ring is taken away with it.
                            else -> (set[o.id]?.second ?: AlarmKind.EXACT).also { set[o.id] = ringSec to it }
                        }
                    WatchPlan.answer(o, kind, nowSec)?.let(answers::add)
                    val name = nameOf(ui, o.walker)
                    if (o.id !in mem.told && o.watcherState != WatcherState.DECLINED) {
                        platform.received(o, name, kind)
                        remember { it.copy(told = it.told + o.id) }
                    }
                    Watched(
                        outing = o,
                        walkerName = name,
                        alarm = kind,
                        ringSec = ringSec,
                        declineSent = o.watcherState == WatcherState.DECLINED,
                        lastFix = ui.members.firstOrNull { it.id == o.walker }?.fix,
                    ).also { w ->
                        // Its time came (the alarm, or the phone started after it): rings once (§ 4.4).
                        if (ringMs <= nowMs + EARLY_MS && rings(o, ringSec) && rung.add(o.id to ringSec)) due += w
                    }
                }
            mutableGroup.value =
                group.map { o ->
                    val ringSec = WatchPlan.groupRingSec(o, mem.postponedToSec[o.id])
                    val ringMs = ringSec * MS_PER_S
                    val kind =
                        set[o.id]?.takeIf { it.first == ringSec }?.second
                            ?: if (ringMs > nowMs) {
                                platform.set(o, ringMs)
                            } else {
                                set[o.id]?.second ?: AlarmKind.EXACT
                            }.also { set[o.id] = ringSec to it }
                    Watched(
                        outing = o,
                        walkerName = nameOf(ui, o.walker),
                        alarm = kind,
                        ringSec = ringSec,
                        declineSent = false,
                        lastFix = ui.members.firstOrNull { it.id == o.walker }?.fix,
                    ).also { w ->
                        // Nothing told at the reception, nothing answered: only the ring, once for each time.
                        val time = ringMs <= nowMs + EARLY_MS
                        if (time && (mem.groupRungSec[o.id] ?: 0L) < ringSec && rung.add(o.id to ringSec)) {
                            due += w
                            remember { it.copy(groupRungSec = it.groupRungSec + (o.id to ringSec)) }
                        }
                    }
                }
            mutableAll.value = mutableWatched.value + mutableGroup.value
            // Forget what was remembered of outings no longer in the group (none while the group is not read yet).
            val known = ui.outings.map { it.id }.toSet()
            if (known.isNotEmpty()) {
                remember {
                    it.copy(
                        told = it.told intersect known,
                        declinedAtRev = it.declinedAtRev.filterKeys(known::contains),
                        postponedToSec = it.postponedToSec.filterKeys(known::contains),
                        groupRungSec = it.groupRungSec.filterKeys(known::contains),
                    )
                }
            }
        }
        // Outside the lock: the group's state changes, and comes back here.
        answers.forEach { send(it) }
        for (w in due) {
            platform.ring(w.outing, w.walkerName, w.lastFix)
            val o = share.value.outings.firstOrNull { it.id == w.outing.id } ?: w.outing
            // « A sonné » is the watcher's to say; the other members only ring.
            if (o.watcher == share.value.selfId && o.watcherState == WatcherState.NONE) {
                send(WatchPlan.rang(o, clock() / MS_PER_S))
            }
        }
    }

    /** Not rung yet, or put off by « Reporter 30 min » to [ringSec]; a refusal not yet received rings too. */
    private fun rings(
        o: Outing,
        ringSec: Long,
    ): Boolean =
        o.watcherState == WatcherState.NONE || ringSec > o.alarmDueSec || o.watcherState == WatcherState.DECLINED

    /** The rings done here, by outing and time, so that one time rings once. */
    private val rung = HashSet<Pair<Long, Long>>()

    private fun find(id: Long): Outing? = share.value.outings.firstOrNull { it.id == id }

    /** ⋮ « Je ne peux pas » ▸ « Prévenir »: the alarm stays until the walker's phone received it. */
    fun decline(id: Long) {
        val o = find(id) ?: return
        synchronized(lock) { remember { it.copy(declinedAtRev = it.declinedAtRev + (id to o.walkerRev)) } }
        send(WatchPlan.decline(o, clock() / MS_PER_S))
    }

    /** « Sortie terminée »: the walker called; the outing is closed for everyone. */
    fun finish(id: Long) {
        platform.stopRing(id)
        val o = find(id) ?: return
        send(WatchPlan.finish(o, clock() / MS_PER_S))
    }

    /** « Je m'en occupe » (P41.8.4): the alarm stops, the group is told. */
    fun handle(id: Long) {
        platform.stopRing(id)
        val o = find(id) ?: return
        if (o.watcherState != WatcherState.HANDLING) send(WatchPlan.handle(o, clock() / MS_PER_S))
    }

    /** « Reporter 30 min »: the alarm stops and rings again 30 min from now. */
    fun postpone(id: Long) {
        platform.stopRing(id)
        val toSec = clock() / MS_PER_S + WatchPlan.POSTPONE_S
        synchronized(lock) { remember { it.copy(postponedToSec = it.postponedToSec + (id to toSec)) } }
        update(share.value)
    }

    /** The outing [id] as this phone watches it, or rings for it, for the screen of the alarm. */
    fun watchedOf(id: Long): Watched? = (mutableWatched.value + mutableGroup.value).firstOrNull { it.outing.id == id }

    /** The plain notification of the return time, if the outing is still on. */
    fun onReturnTime(id: Long) {
        update(share.value)
        val w = mutableWatched.value.firstOrNull { it.outing.id == id } ?: return
        if (!w.declineSent && clock() / MS_PER_S < w.ringSec) platform.returnPassed(w.outing, w.walkerName)
    }

    /** The alarm of outing [id]: it rings if the outing is still on and its time came. */
    fun onAlarm(id: Long) {
        synchronized(lock) { set.remove(id) }
        update(share.value)
    }

    private fun nameOf(
        ui: ShareUi,
        id: Long,
    ) = ui.members.firstOrNull { it.id == id }?.name ?: "?"

    private companion object {
        const val MS_PER_S = 1_000L

        /** An approximate alarm may come a little early: it still rings. */
        const val EARLY_MS = 60_000L
    }
}
