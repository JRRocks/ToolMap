package fr.toolmap.navigate

import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.route.RoutingProfiles
import fr.toolmap.core.settings.AlertSettings
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.sortie.Leg
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TurnaroundOuting
import fr.toolmap.core.sortie.TurnaroundPhase
import fr.toolmap.core.sortie.TurnaroundState
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.record.RecordingUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.ZoneId

/** The turnaround time during « Aller vers », with the clock of its last computation. */
data class TurnaroundUi(
    val state: TurnaroundState,
    val nowMs: Long,
    /** A recording runs: « Revenir par le même chemin » follows it back (otherwise the way back is not offered). */
    val recording: Boolean,
)

/**
 * « Heure de demi-tour » during « Aller vers » (P41.6.6, docs/specs/sortie.md § 2.4 to § 2.6): only when it is on in
 * Réglages ▸ Alertes (off by default, choice 14 B), on foot by the ways. Computed again at each new way and at most
 * every [RECOMPUTE_MILLIS] while walking; the start sheet gets its line from [preview].
 */
class TurnaroundController(
    private val goTo: StateFlow<GoToUi>,
    private val recording: StateFlow<RecordingUi>,
    private val settings: SettingsStore,
    private val pace: () -> PaceModel,
    /** The first point of the track being recorded: where the walker wants to be back. */
    private val firstPoint: suspend (Long) -> TrackPoint?,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
    private val mutableUi = MutableStateFlow<TurnaroundUi?>(null)
    val ui: StateFlow<TurnaroundUi?> = mutableUi.asStateFlow()

    private val mutablePreview = MutableStateFlow<TurnaroundState?>(null)

    /** The line of the start sheet (image 1c); `null` while the alert is off or there is no way yet. */
    val preview: StateFlow<TurnaroundState?> = mutablePreview.asStateFlow()

    private val mutableSheet = MutableStateFlow(false)

    /** « Détails » of a notification asked for the sheet « Heure de demi-tour »; the map opens it and consumes it. */
    val sheetRequested: StateFlow<Boolean> = mutableSheet.asStateFlow()

    fun requestSheet() {
        mutableSheet.value = true
    }

    fun sheetShown() {
        mutableSheet.value = false
    }

    private var outing: TurnaroundOuting? = null
    private var outingTarget: Any? = null

    /** The first way of the outing: what was walked, without a recording (§ 2.1). */
    private var firstWay: List<TrackPoint>? = null
    private var lastAt = 0L
    private var lastWayAt: Long? = null
    private var started = false

    fun start() {
        if (started) return
        started = true
        scope.launch {
            // A choice of the sheet or of the settings counts at once, without waiting for the next 30 s.
            var lastAlerts: AlertSettings? = null
            goTo.combine(
                settings.settings.map { it.alerts }.distinctUntilChanged(),
            ) { ui, a -> ui to a }.collect { (ui, a) ->
                if (lastAlerts != null && a != lastAlerts) lastAt = 0L
                lastAlerts = a
                catchReported("sortie.turn.update") { onGoTo(ui) }
            }
        }
    }

    /** « Continuer » of the banner or the notification: no more notification for this outing. */
    fun silence() {
        outing?.silence()
        mutableUi.value = mutableUi.value?.let { it.copy(state = it.state.copy(silenced = true, notify = null)) }
    }

    private suspend fun onGoTo(ui: GoToUi) {
        val s = settings.settings.value
        val way = ui.way
        val target = ui.target
        if (target == null || !applies(ui, s) || way == null) {
            if (target == null || target != outingTarget) forget()
            mutablePreview.value = null
            mutableUi.value = null
            return
        }
        val now = clock()
        val position = ui.position?.let { TrackPoint(it.lat, it.lon) }
        val ahead = listOfNotNull(position) + (ui.remaining ?: way.points)
        val mode = if (s.alerts.turnaroundOneWay) ReturnMode.ONE_WAY else ReturnMode.ROUND_TRIP
        if (ui.previewing) {
            mutablePreview.value =
                TurnaroundOuting.preview(now, ahead, mode, pace(), s.alerts.turnaroundChoice, zone())
            mutableUi.value = null
            return
        }
        mutablePreview.value = null
        val newWay = way.computedAtMillis != lastWayAt
        if (!newWay && outing != null && now - lastAt < RECOMPUTE_MILLIS) return
        lastWayAt = way.computedAtMillis
        lastAt = now
        val rec = recording.value
        val recordingId = rec.trackId
        val current =
            outing?.takeIf { target == outingTarget && it.mode == mode }
                ?: run {
                    val start = recordingId?.let { firstPoint(it) } ?: position ?: way.points.first()
                    firstWay = way.points
                    outingTarget = target
                    TurnaroundOuting(start, now, mode, zone()).also { outing = it }
                }
        val walked =
            if (recordingId != null) {
                Leg(rec.live.distanceMeters, rec.live.ascentMeters, rec.live.descentMeters)
            } else {
                walkedOnFirstWay(position)
            }
        val state = current.update(now, ahead, walked, pace(), s.alerts.turnaroundChoice) ?: return
        // On arrival, « Aller vers » is over: nothing more to say about turning back before it.
        val shown = if (ui.arrived && state.phase != TurnaroundPhase.TOO_LATE) null else state
        mutableUi.value = shown?.let { TurnaroundUi(it, now, recordingId != null) }
    }

    /** Without a recording: the first way of the outing from its start to the point nearest the walker. */
    private fun walkedOnFirstWay(position: TrackPoint?): Leg {
        val points = firstWay ?: return Leg.ZERO
        if (position == null || points.size < 2) return Leg.ZERO
        val nearest = points.indices.minBy { Geodesy.distance(points[it], position) }
        return Leg.of(points.subList(0, nearest + 1))
    }

    private fun forget() {
        outing = null
        outingTarget = null
        firstWay = null
        lastWayAt = null
        lastAt = 0L
    }

    companion object {
        const val RECOMPUTE_MILLIS = 30_000L

        /** The extra of the intent of « Détails »: open the sheet of the turnaround time. */
        const val EXTRA_DETAILS = "fr.toolmap.TURN_DETAILS"

        /** On, on foot, by the ways (§ 2.4: no turnaround time for the bike and car profiles). */
        fun applies(
            ui: GoToUi,
            s: AppSettings,
        ): Boolean = s.alerts.turnaroundEnabled && ui.routed && ui.profile == RoutingProfiles.HIKING
    }
}
