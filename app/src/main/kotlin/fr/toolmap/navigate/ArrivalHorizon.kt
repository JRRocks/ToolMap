package fr.toolmap.navigate

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.MissingElevationException
import fr.toolmap.core.sortie.ArrivalTerrain
import fr.toolmap.core.sortie.TerrainSunInfo
import fr.toolmap.core.track.Geodesy
import fr.toolmap.core.track.TrackPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

/**
 * The horizon of the arrival point of an outing (P41.6.8, `docs/specs/sortie.md` § 2.3): computed once, off the
 * caller, when the point is first asked; computed again while elevations are missing, since they may come with the
 * network during the outing (at the next recomputation while none is known, every [PARTIAL_RETRY_MILLIS] while some
 * are). [version] changes when a horizon arrives, so that the turnaround time is computed again at once.
 */
class ArrivalHorizon(
    private val scope: CoroutineScope,
    /** `Horizon.of` on the elevation tiles; `null` without relief (the sunset then, said: choice 15 A). */
    private val horizonAt: (suspend (Double, Double) -> Horizon)?,
    private val clock: () -> Long,
) {
    private val mutableVersion = MutableStateFlow(0)
    val version: StateFlow<Int> = mutableVersion.asStateFlow()

    private var point: TrackPoint? = null
    private var horizon: Horizon? = null
    private var known = false
    private var complete = false
    private var finishedAt = 0L
    private var job: Job? = null
    private val infos = HashMap<LocalDate, TerrainSunInfo>()

    /** What the relief at [at] says of the last sun of [day]; [TerrainSunInfo.Missing] until its horizon is read. */
    @Synchronized
    fun terrain(
        at: TrackPoint,
        day: LocalDate,
        zone: ZoneId,
    ): TerrainSunInfo {
        if (horizonAt == null) return TerrainSunInfo.Missing
        val p = point
        if (p == null || Geodesy.distance(p, at) > MOVE_M) {
            job?.cancel()
            point = at
            horizon = null
            known = false
            complete = false
            infos.clear()
            read(at)
        } else if (job?.isActive != true && !complete) {
            val wait = if (known) PARTIAL_RETRY_MILLIS else RETRY_MILLIS
            if (clock() - finishedAt >= wait) read(p)
        }
        val h = horizon ?: return TerrainSunInfo.Missing
        val here = point ?: return TerrainSunInfo.Missing
        return infos.getOrPut(day) { ArrivalTerrain.of(h, here.lat, here.lon, day, zone) }
    }

    private fun read(at: TrackPoint) {
        val compute = horizonAt ?: return
        job =
            scope.launch {
                val h = catchReported("sortie.limit.horizon") { compute(at.lat, at.lon) }.getOrNull()
                val isKnown = h != null && ArrivalTerrain.known(h)
                if (h != null && !isKnown) {
                    // No elevation around the arrival point: the sunset, said everywhere (spec § 2.3, choice 15 A).
                    Problems.expected(
                        "sortie.limit.relief",
                        MissingElevationException("no elevation near the arrival point"),
                    )
                }
                val changed =
                    synchronized(this@ArrivalHorizon) {
                        if (point != at) return@launch
                        finishedAt = clock()
                        // A horizon read less far than the previous one is not taken (the network went again).
                        val better = h != null && isKnown && (!known || h.reachM >= (horizon?.reachM ?: 0.0))
                        if (better) {
                            horizon = h
                            known = true
                            complete = h.allComplete
                            infos.clear()
                        }
                        better
                    }
                if (changed) mutableVersion.value += 1
            }
    }

    companion object {
        /** An arrival point that moved less than this keeps its horizon (the start sheet follows the position). */
        const val MOVE_M = 100.0

        /** No elevation yet: tried again at the next recomputation (spec § 2.3). */
        const val RETRY_MILLIS = TurnaroundController.RECOMPUTE_MILLIS

        /** Part of the elevations only: tried again less often, a saved zone being smaller than the 60 km read. */
        const val PARTIAL_RETRY_MILLIS = 5 * 60_000L
    }
}
