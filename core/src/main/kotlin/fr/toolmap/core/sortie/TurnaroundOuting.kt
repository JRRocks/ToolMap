package fr.toolmap.core.sortie

import fr.toolmap.core.track.TrackPoint
import java.time.LocalDate
import java.time.ZoneId

/** What the screens of the turnaround time show at one moment (docs/specs/sortie.md § 2.5 and § 2.6). */
data class TurnaroundState(
    val phase: TurnaroundPhase,
    val result: TurnaroundResult,
    val limit: ReturnLimitResult,
    val mode: ReturnMode,
    /** Back at the start when turning back right now. */
    val homeIfNow: Long,
    /** The state to notify now (once per state and per outing), or `null`. */
    val notify: TurnaroundPhase?,
    /** « Continuer » was touched: no more notification, the band says the arrival by the objective. */
    val silenced: Boolean,
    /** False when the way carries no elevation: times on the distance alone. */
    val hasElevation: Boolean,
    /** The name of the start (`StartPlace`): the texts say « à « … » » instead of « au départ »; null without one. */
    val startName: String? = null,
)

/**
 * The turnaround time of one outing (« Aller vers » or the following of a track): the time not to pass at its
 * arrival point, the latest turnaround time on the way ahead, and the states of the alert with their hysteresis.
 * Pure: the app gives it the way, what was walked, the pace and the clock; the limit is computed again only when its
 * inputs change (the horizon of the arrival point is computed once per outing, § 2.3).
 */
class TurnaroundOuting(
    /** Where the walker wants to be back: the first point of the recording, or the position at the start. */
    val start: TrackPoint,
    /** When the outing started: the last sun already behind the ridges at that time is said so. */
    val startedAtMs: Long,
    val mode: ReturnMode,
    private val zone: ZoneId,
) {
    private val alert = TurnaroundAlert()

    /** The name of the start, set by the app once it has looked for a waypoint near [start]. */
    var startName: String? = null
    private var lastLimit: ReturnLimitResult? = null
    private var lastKey: LimitKey? = null

    private data class LimitKey(
        val choice: LimitChoice,
        val terrain: TerrainSunInfo,
        val arrival: TrackPoint,
        val day: java.time.LocalDate,
        val watcher: Long?,
    )

    /** « Continuer »: no more notification for this outing; the band stays. */
    fun silence() = alert.silence()

    /**
     * [ahead]: the way from the position to the objective (at least the position). [walked]: the way done from the
     * start to here. [returning]: on the way back (« Revenir par le même chemin »).
     */
    fun update(
        nowMs: Long,
        ahead: List<TrackPoint>,
        walked: Leg,
        pace: PaceModel,
        choice: LimitChoice,
        terrain: TerrainSunInfo = TerrainSunInfo.Missing,
        watcherReturnMs: Long? = null,
        returning: Boolean = false,
        /** The relief at the arrival point for the day of the arrival (P41.6.8); when given, it replaces [terrain]. */
        terrainAt: ((TrackPoint, LocalDate) -> TerrainSunInfo)? = null,
    ): TurnaroundState? {
        if (ahead.isEmpty()) return null
        val way = WayAhead.of(ahead)
        val arrivalPoint = if (mode == ReturnMode.ONE_WAY) ahead.last() else start
        // The day of the planned arrival: an outing past midnight aims at the next day's sun.
        val roughArrival =
            nowMs + pace.walkMillis(way.legTo(way.length)) +
                if (mode == ReturnMode.ONE_WAY) 0L else pace.walkMillis(walked + way.legTo(way.length))
        val day = ReturnLimit.day(roughArrival, zone)
        val terrain = terrainAt?.invoke(arrivalPoint, day) ?: terrain
        val key = LimitKey(choice, terrain, arrivalPoint, day, watcherReturnMs)
        val limit =
            lastLimit?.takeIf { key == lastKey }
                ?: ReturnLimit.compute(
                    choice = choice,
                    sun = ReturnLimit.sunDay(day, zone, arrivalPoint.lat, arrivalPoint.lon),
                    terrain = terrain,
                    day = day,
                    zone = zone,
                    outingStartMs = startedAtMs,
                    watcherReturnMs = watcherReturnMs,
                )
        val previous = lastLimit
        val limitChanged = previous != null && (previous.source != limit.source || previous.time != limit.time)
        lastLimit = limit
        lastKey = key
        val deadline = limit.deadline ?: return null
        val result = Turnaround.compute(nowMs, way, walked, mode, deadline, pace)
        val update = alert.update(nowMs, result, limitChanged = limitChanged, returning = returning)
        return TurnaroundState(
            phase = update.phase,
            result = result,
            limit = limit,
            mode = mode,
            homeIfNow = nowMs + pace.walkMillis(walked.reversed()),
            notify = update.notify,
            silenced = alert.silenced,
            hasElevation = way.hasElevation,
            startName = startName,
        )
    }

    private fun PaceModel.walkMillis(leg: Leg) = walkMillis(leg.meters, leg.ascent, leg.descent)

    companion object {
        /**
         * The start sheet of « Aller vers » (image 1c), before « Partir »: the whole way from here, nothing walked
         * yet, at the usual pace; no alert state is kept.
         */
        fun preview(
            nowMs: Long,
            way: List<TrackPoint>,
            mode: ReturnMode,
            pace: PaceModel,
            choice: LimitChoice,
            zone: ZoneId,
            terrain: TerrainSunInfo = TerrainSunInfo.Missing,
            terrainAt: ((TrackPoint, LocalDate) -> TerrainSunInfo)? = null,
        ): TurnaroundState? {
            if (way.isEmpty()) return null
            return TurnaroundOuting(way.first(), nowMs, mode, zone)
                .update(nowMs, way, Leg.ZERO, pace, choice, terrain, terrainAt = terrainAt)
                ?.copy(notify = null)
        }
    }
}
