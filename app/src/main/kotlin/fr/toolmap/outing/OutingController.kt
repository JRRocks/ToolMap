package fr.toolmap.outing

import fr.toolmap.core.geo.LonLat
import fr.toolmap.core.p2p.MemberStatus
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.OutingWay
import fr.toolmap.core.p2p.WalkerState
import fr.toolmap.core.p2p.WatcherState
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.settings.OutingSettings
import fr.toolmap.core.sortie.Leg
import fr.toolmap.core.sortie.OutingPlan
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.RescueInfo
import fr.toolmap.core.sortie.StartReturnWatch
import fr.toolmap.core.sortie.WalkerView
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.navigate.GoToUi
import fr.toolmap.record.RecordingUi
import fr.toolmap.share.ShareUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.security.SecureRandom
import java.time.ZoneId

/** What « Confier ma sortie » proposes and what the walker changes in it (images 19 and 20). */
data class EntrustDraft(
    val watcher: Long?,
    val returnMs: Long,
    /** The objective of « Aller vers » the time was proposed from (« D'après « Aller vers » … et votre allure »). */
    val proposedFrom: String?,
    val proposed: Boolean,
    val marginMinutes: Int,
    /** « Aller vers Pointe de la Combe »: what « Itinéraire » shows, `null` without a way. */
    val wayTitle: String?,
    /** The way there (« 8,26 km · ↑ 941 m · retour par le même chemin »). */
    val wayLeg: Leg?,
    /** The line drawn in the small picture of the way, from the start to the objective. */
    val wayPoints: List<TrackPoint>,
    val target: LonLat?,
    val wayText: String = "",
    val persons: Int,
    val activity: TrackActivity?,
    val rescue: RescueInfo,
    val sendPosition: Boolean,
    val warnGroup: Boolean,
    val startLat: Double,
    val startLon: Double,
    /** The night (end of the civil dusk) of the return day at the start: past it, the line is amber. */
    val nightMs: Long?,
    /** The name of the start: the nearest waypoint within 200 m (`StartPlace`), or null. */
    val startName: String? = null,
) {
    val alarmMs: Long get() = returnMs + marginMinutes * 60_000L
}

/** The questions the walker's phone asks by itself, without network (spec § 4.3); never an end of outing. */
enum class OutingReminder {
    /** « Il est 17:00 : la sortie est-elle terminée ? », with « Terminer la sortie » and « +1 h ». */
    RETURN_TIME,

    /** « De nouveau au départ : terminer la sortie ? », back within 200 m after going 1 km away. */
    BACK_AT_START,

    /** The same question, the recording stopped near the start. */
    STOPPED_NEAR_START,
}

/** What the platform does for the walker's outing: the line of the background notification, reminders, an alarm. */
interface OutingNotifier {
    /** « Sortie confiée · retour 17:00 » and « Terminer la sortie » in ToolMap's notification; `null` takes it out. */
    fun line(returnMs: Long?) {}

    /** Wakes the phone at [atMs] to ask [OutingReminder.RETURN_TIME]; `null` cancels it. */
    fun schedule(atMs: Long?) {}

    fun ask(
        reminder: OutingReminder,
        returnMs: Long,
    ) {}

    fun clearAsk() {}

    /** « Galaxy A54 ne peut pas veiller sur votre sortie ». */
    fun declined(watcherName: String) {}

    companion object {
        val NONE = object : OutingNotifier {}
    }
}

/** The walker's own outing as the line « Ma sortie » and its sheet show it (images 21a and 21b). */
data class MyOuting(
    val outing: Outing,
    val watcherName: String,
    val view: WalkerView,
)

/**
 * The walker's side of an outing entrusted to a watcher (P41.8.2, docs/specs/sortie.md § 4.2 and 4.3): builds the
 * proposal of the sheet, sends the outing to the group and its changes (« Terminer la sortie », « Changer l'heure »,
 * « Annuler la sortie »), and tells what the watcher's phone answered. The watcher's side is P41.8.3.
 *
 * [send] is the group's ([fr.toolmap.share.ShareController.sendOuting]); the tests give a fake one, nothing goes to
 * the coordination server.
 */
class OutingController(
    private val share: StateFlow<ShareUi>,
    private val send: (Outing) -> Outing?,
    private val goTo: StateFlow<GoToUi>,
    private val recording: StateFlow<RecordingUi>,
    private val settings: SettingsStore,
    private val pace: () -> PaceModel,
    /** The first point of the track being recorded: the start of an outing entrusted on the way. */
    private val firstPoint: suspend (Long) -> TrackPoint?,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
    private val random: () -> Long = { SecureRandom().nextLong() },
    private val notifier: OutingNotifier = OutingNotifier.NONE,
    /** « Ma position pendant la sortie » (P41.8.6): on while an outing of this phone asks it. */
    private val outingPosition: (Boolean) -> Unit = {},
    /** The name of the start of an outing (`TrackRepository.startPlace`), or null. */
    private val startPlace: suspend (Double, Double) -> String? = { _, _ -> null },
) {
    private val mutableMine = MutableStateFlow<MyOuting?>(null)

    /** This phone's outing while it is not over; `null` without one. */
    val mine: StateFlow<MyOuting?> = mutableMine.asStateFlow()

    /** Since when each member is linked to the group, to tell « pas de réponse » after 2 min online. */
    private val onlineSince = HashMap<Long, Long>()

    fun start() {
        scope.launch {
            share.collect { ui -> catchReported("outing.mine.update") { update(ui) } }
        }
        scope.launch {
            recording.collect { rec -> catchReported("outing.reminder.recording") { onRecording(rec) } }
        }
    }

    /** The return time last told to the platform, to schedule and show it again only when it changes. */
    private var shownReturnMs: Long? = null
    private var watch: Pair<Long, StartReturnWatch>? = null
    private var recordingBefore: Boolean = false

    /** The refusals this phone answered by a new revision, which tells the watcher's phone it was received. */
    private val ackedDeclines = HashSet<Long>()

    private var positionOn = false

    private fun tell(mine: MyOuting?) {
        val position = mine != null && settings.settings.value.outing.sendPosition
        if (position != positionOn) {
            positionOn = position
            outingPosition(position)
        }
        val returnMs = mine?.outing?.returnSec?.times(MS_PER_S)
        if (returnMs == shownReturnMs) return
        shownReturnMs = returnMs
        notifier.line(returnMs)
        notifier.schedule(returnMs)
        if (returnMs == null) notifier.clearAsk()
    }

    /** The alarm of [OutingNotifier.schedule] rang: the question, if the outing is still on. */
    fun onReturnTime() {
        val mine = mutableMine.value ?: return
        val returnMs = mine.outing.returnSec * MS_PER_S
        if (clock() >= returnMs - EARLY_MS) notifier.ask(OutingReminder.RETURN_TIME, returnMs)
    }

    /** « +1 h » of the reminder: the new time goes to the watcher like « Changer l'heure ». */
    fun plusHour() {
        val own = mutableMine.value?.outing ?: return
        notifier.clearAsk()
        changeReturn((own.returnSec + PLUS_S) * MS_PER_S)
    }

    private fun onRecording(rec: RecordingUi) {
        val mine = mutableMine.value
        val running = rec.phase != fr.toolmap.core.record.RecorderState.IDLE
        val fix = rec.live.lastFix
        if (mine == null) {
            recordingBefore = running
            return
        }
        val o = mine.outing
        val w =
            watch?.takeIf { it.first == o.id }?.second ?: StartReturnWatch(o.startLat, o.startLon).also {
                watch = o.id to it
            }
        val returnMs = o.returnSec * MS_PER_S
        if (fix != null && w.update(fix.lat, fix.lon)) notifier.ask(OutingReminder.BACK_AT_START, returnMs)
        if (recordingBefore && !running && fix != null && w.near(fix.lat, fix.lon)) {
            notifier.ask(OutingReminder.STOPPED_NEAR_START, returnMs)
        }
        recordingBefore = running
    }

    /** « Confier ma sortie » is offered in a group with at least one other member (§ 4.2). */
    fun canEntrust(ui: ShareUi = share.value): Boolean = ui.inGroup && ui.others.any { it.status != MemberStatus.LEFT }

    private fun update(ui: ShareUi) {
        val now = clock()
        for (m in ui.members) {
            val online = m.status == MemberStatus.DIRECT || m.status == MemberStatus.RELAYED
            if (online) onlineSince.putIfAbsent(m.id, now) else onlineSince.remove(m.id)
        }
        val own =
            ui.outings
                .filter { it.walker == ui.selfId && it.walkerState == WalkerState.ONGOING && !it.closed }
                .maxByOrNull { it.createdSec }
        // « Je ne peux pas » received: a new revision tells the watcher's phone, which then takes its alarm away (§ 4.4).
        if (own != null && own.watcherState == WatcherState.DECLINED && ackedDeclines.add(own.id)) {
            notifier.declined(nameOf(ui, own.watcher))
            send(next(own))
        }
        mutableMine.value =
            own?.let { o ->
                val since = onlineSince[o.watcher]?.let { it / MS_PER_S }
                MyOuting(o, nameOf(ui, o.watcher), WalkerView.of(o, now / MS_PER_S, since))
            }
        tell(mutableMine.value)
    }

    /** Called again by the screens every few seconds: « pas de réponse » comes with time alone. */
    fun refresh() = update(share.value)

    private fun nameOf(
        ui: ShareUi,
        id: Long,
    ) = ui.members.firstOrNull { it.id == id }?.name ?: "?"

    /** The watchers the sheet offers: the other members still in the group. */
    fun watchers(ui: ShareUi = share.value): List<MemberView> = ui.others.filter { it.status != MemberStatus.LEFT }

    /**
     * What the sheet shows when it opens: last time's choices, the time proposed from « Aller vers » and the pace.
     * [position] (the map's, now) is the start of an outing entrusted before any recording.
     */
    suspend fun draft(position: LonLat?): EntrustDraft? {
        val ui = share.value
        val members = watchers(ui)
        if (members.isEmpty()) return null
        val kept: OutingSettings = settings.settings.value.outing
        val now = clock()
        val g = goTo.value
        val rec = recording.value
        val first = rec.trackId?.let { firstPoint(it) }?.let { LonLat(it.lon, it.lat) }
        val start = first ?: position ?: g.livePosition?.let { LonLat(it.lon, it.lat) } ?: return null
        val ahead = g.remaining?.takeIf { g.target != null && !g.previewing && it.size >= 2 }
        val walked = Leg(rec.whole.distanceMeters, rec.whole.ascentMeters, rec.whole.descentMeters)
        val proposed = ahead?.let { OutingPlan.proposedReturnMs(now, Leg.of(it), walked, pace()) }
        val returnMs = proposed ?: OutingPlan.roundUp(now + DEFAULT_OUTING_MS)
        val target = g.target?.takeIf { !g.previewing }
        return EntrustDraft(
            watcher = kept.watcher?.takeIf { id -> members.any { it.id == id } } ?: members.first().id,
            returnMs = returnMs,
            proposedFrom = target?.name?.takeIf { proposed != null },
            proposed = proposed != null,
            marginMinutes = kept.marginMinutes.takeIf { it in OutingPlan.MARGINS } ?: OutingPlan.DEFAULT_MARGIN,
            wayTitle = target?.name,
            wayLeg = g.way?.points?.let(Leg::of),
            wayPoints = g.way?.points.orEmpty(),
            target = target?.let { LonLat(it.lon, it.lat) },
            persons = kept.persons,
            activity = kept.activity?.let { name -> TrackActivity.entries.firstOrNull { it.name == name } },
            rescue = RescueInfo(kept.phone, kept.vehicle, kept.equipment),
            sendPosition = kept.sendPosition,
            warnGroup = kept.warnGroup,
            startLat = start.lat,
            startLon = start.lon,
            nightMs = OutingPlan.nightMs(returnMs, start.lat, start.lon, zone()),
            startName = startPlace(start.lat, start.lon),
        )
    }

    /** The night of the day of [returnMs] at the start of [draft], for a time changed in the sheet. */
    fun withReturn(
        draft: EntrustDraft,
        returnMs: Long,
    ): EntrustDraft =
        draft.copy(
            returnMs = returnMs,
            proposed = false,
            proposedFrom = null,
            nightMs = OutingPlan.nightMs(returnMs, draft.startLat, draft.startLon, zone()),
        )

    /** « Confier à … »: the outing goes to the group; the choices are kept for the next one. */
    fun entrust(draft: EntrustDraft): Outing? {
        val ui = share.value
        val watcher = draft.watcher ?: return null
        val nowSec = clock() / MS_PER_S
        // One outing at a time (§ 4.5): one refused by its watcher gives way to the new one.
        mutableMine.value?.let { send(next(it.outing).copy(walkerState = WalkerState.CANCELLED)) }
        val outing =
            Outing(
                id = random(),
                walker = ui.selfId,
                watcher = watcher,
                walkerRev = 1,
                createdSec = nowSec,
                startSec = nowSec,
                returnSec = draft.returnMs / MS_PER_S,
                marginMin = draft.marginMinutes,
                warnGroup = draft.warnGroup,
                startLat = draft.startLat,
                startLon = draft.startLon,
                activity = draft.activity?.let { it.ordinal + 1 } ?: 0,
                persons = draft.persons,
                wayText = draft.wayText.trim(),
                way = draft.target?.let { OutingWay.Target(it) } ?: OutingWay.None,
                rescueText = draft.rescue.pack(),
                startName = draft.startName.orEmpty(),
            )
        settings.update {
            it.copy(
                outing =
                    it.outing.copy(
                        watcher = watcher,
                        marginMinutes = draft.marginMinutes,
                        persons = draft.persons,
                        activity = draft.activity?.name,
                        phone = draft.rescue.phone,
                        vehicle = draft.rescue.vehicle,
                        equipment = draft.rescue.equipment,
                        sendPosition = draft.sendPosition,
                        warnGroup = draft.warnGroup,
                    ),
            )
        }
        val sent = send(outing)
        update(share.value)
        return sent
    }

    /** « Terminer la sortie »: final, for the watcher too (choice 12 A: only by hand). */
    fun finish() {
        notifier.clearAsk()
        change { it.copy(walkerState = WalkerState.FINISHED) }
    }

    /** ⋮ « Annuler la sortie ». */
    fun cancel() = change { it.copy(walkerState = WalkerState.CANCELLED) }

    /** « Changer l'heure »: the watcher's phone keeps the old alarm until it answers (§ 4.6). */
    fun changeReturn(returnMs: Long) = change { it.copy(returnSec = returnMs / MS_PER_S) }

    private fun change(edit: (Outing) -> Outing) {
        val own = mutableMine.value?.outing ?: return
        send(edit(next(own)))
        update(share.value)
    }

    private fun next(o: Outing) = o.copy(walkerRev = o.walkerRev + 1)

    private companion object {
        const val MS_PER_S = 1_000L

        /** The alarm of the return time may come a little early (inexact alarm): still asked. */
        const val EARLY_MS = 60_000L
        const val PLUS_S = 3_600L

        /** Without « Aller vers », the sheet proposes 4 h from now, to be changed. */
        const val DEFAULT_OUTING_MS = 4 * 3_600_000L
    }
}
