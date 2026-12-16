package fr.toolmap.navigate

import fr.toolmap.alert.AlertUi
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.route.RoutingProfiles
import fr.toolmap.core.settings.AlertSettings
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.sortie.Leg
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TerrainSunInfo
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
import java.time.LocalDate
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
    /** The followed line: « Retour au départ » gets the arrival of the way back (P41.7, image 14). */
    private val alerts: StateFlow<AlertUi> = MutableStateFlow(AlertUi()),
    /** The name of the start (`TrackRepository.startPlace`): the nearest waypoint within 200 m, or null. */
    private val startPlace: suspend (Double, Double) -> String? = { _, _ -> null },
    /** The horizon of a point (P41.4 `Horizon.of` on the elevation tiles), for the last sun (P41.6.8); `null`: none. */
    horizonAt: (suspend (Double, Double) -> Horizon)? = null,
) {
    /** The relief at the arrival point of « Aller vers » (and of its start sheet), and at the start of the way back. */
    private val goRelief = ArrivalHorizon(scope, horizonAt, clock)
    private val returnRelief = ArrivalHorizon(scope, horizonAt, clock)

    private val mutableReturn = MutableStateFlow<TurnaroundUi?>(null)

    /** The band of « Retour au départ »: « Au départ vers 16:05 · dernier soleil 16:06 »; `null` while off. */
    val returnUi: StateFlow<TurnaroundUi?> = mutableReturn.asStateFlow()

    private var returnOuting: TurnaroundOuting? = null
    private var returnId: Long? = null
    private var returnOut: Leg = Leg.ZERO
    private var returnAt = 0L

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

    /** The last start looked up and its name: the start sheet asks again at each change of « Aller vers ». */
    private var lastPlace: Pair<TrackPoint, String?>? = null

    /** The name of [start], looked up again only when it moved more than [PLACE_MOVE_M]. */
    private suspend fun placeOf(start: TrackPoint): String? {
        lastPlace?.let { (at, name) -> if (Geodesy.distance(at, start) < PLACE_MOVE_M) return name }
        val name = startPlace(start.lat, start.lon)
        lastPlace = start to name
        return name
    }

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
            var lastRelief = goRelief.version.value
            combine(
                goTo,
                settings.settings.map { it.alerts }.distinctUntilChanged(),
                goRelief.version,
            ) { ui, a, v -> Triple(ui, a, v) }.collect { (ui, a, v) ->
                if (lastAlerts != null && a != lastAlerts) lastAt = 0L
                // The horizon of the arrival point came (spec § 2.3): the turnaround time follows at once.
                if (v != lastRelief) lastAt = 0L
                lastAlerts = a
                lastRelief = v
                catchReported("sortie.turn.update") { onGoTo(ui) }
            }
        }
        scope.launch {
            var lastRelief = returnRelief.version.value
            combine(
                alerts,
                settings.settings.map { it.alerts }.distinctUntilChanged(),
                returnRelief.version,
            ) { ui, a, v -> Triple(ui, a, v) }.collect { (ui, a, v) ->
                if (v != lastRelief) returnAt = 0L
                lastRelief = v
                catchReported("sortie.turn.return") { onFollow(ui, a) }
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
            val name = ahead.firstOrNull()?.let { placeOf(it) }
            mutablePreview.value =
                TurnaroundOuting
                    .preview(now, ahead, mode, pace(), s.alerts.turnaroundChoice, zone(), terrainAt = goTerrain)
                    ?.copy(startName = name)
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
                    TurnaroundOuting(start, now, mode, zone()).also {
                        it.startName = placeOf(start)
                        outing = it
                    }
                }
        val walked =
            if (recordingId != null) {
                // The way « Revenir par le même chemin » would follow, so that both give the same return.
                rec.wayBack
            } else {
                walkedOnFirstWay(position)
            }
        val state =
            current.update(now, ahead, walked, pace(), s.alerts.turnaroundChoice, terrainAt = goTerrain) ?: return
        // On arrival, « Aller vers » is over: nothing more to say about turning back before it.
        val shown = if (ui.arrived && state.phase != TurnaroundPhase.TOO_LATE) null else state
        mutableUi.value = shown?.let { TurnaroundUi(it, now, recordingId != null) }
    }

    /**
     * On the way back: the start is the first point of the frozen track, what is left is the way out, scaled down to
     * the distance left along the line (its climbs become descents when walked back).
     */
    private suspend fun onFollow(
        ui: AlertUi,
        a: AlertSettings,
    ) {
        val follow = ui.follow?.takeIf { it.returning }
        if (follow == null || !a.turnaroundEnabled) {
            returnOuting = null
            returnId = null
            mutableReturn.value = null
            return
        }
        val now = clock()
        if (returnOuting == null || returnId != follow.id) {
            val start = firstPoint(follow.id) ?: return
            returnOut = recording.value.wayBack
            returnOuting =
                TurnaroundOuting(start, now, ReturnMode.ROUND_TRIP, zone()).also { it.startName = placeOf(start) }
            returnId = follow.id
            returnAt = 0L
        }
        val status = follow.status ?: return
        if (mutableReturn.value != null && now - returnAt < RECOMPUTE_MILLIS) return
        returnAt = now
        val outing = returnOuting ?: return
        val f = if (status.totalMeters > 0) (status.remainingMeters / status.totalMeters).coerceIn(0.0, 1.0) else 0.0
        val left = Leg(status.remainingMeters, returnOut.ascent * f, returnOut.descent * f)
        val state =
            outing.update(
                now,
                listOf(outing.start),
                left,
                pace(),
                a.turnaroundChoice,
                returning = true,
                terrainAt = { p, d -> returnRelief.terrain(p, d, zone()) },
            )
        mutableReturn.value = state?.let { TurnaroundUi(it, now, recording = true) }
    }

    private val goTerrain: (TrackPoint, LocalDate) -> TerrainSunInfo = { p, d -> goRelief.terrain(p, d, zone()) }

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

        /** A start that moved less than this keeps its name (the start sheet follows the position). */
        const val PLACE_MOVE_M = 50.0

        /** The extra of the intent of « Détails »: open the sheet of the turnaround time. */
        const val EXTRA_DETAILS = "fr.toolmap.TURN_DETAILS"

        /** On, on foot, by the ways (§ 2.4: no turnaround time for the bike and car profiles). */
        fun applies(
            ui: GoToUi,
            s: AppSettings,
        ): Boolean = s.alerts.turnaroundEnabled && ui.routed && ui.profile == RoutingProfiles.HIKING
    }
}
