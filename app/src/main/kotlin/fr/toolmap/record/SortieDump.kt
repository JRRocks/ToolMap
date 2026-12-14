package fr.toolmap.record

import fr.toolmap.core.sortie.LearnedPace
import fr.toolmap.core.sortie.Leg
import fr.toolmap.core.sortie.LimitChoice
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.core.sortie.PaceFile
import fr.toolmap.core.sortie.PaceGroup
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.ReturnLimit
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TerrainSunInfo
import fr.toolmap.core.sortie.Turnaround
import fr.toolmap.core.sortie.TurnaroundResult
import fr.toolmap.core.sortie.WayAhead
import fr.toolmap.core.track.TrackPoint
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/**
 * `adb shell dumpsys activity fr.toolmap/.MainActivity sortie [relearn]` (debug only, `BuildConfig.DEV_TOOLS`): the
 * learned walking pace of `files/pace.json`, and the turnaround time computed on the newest timed track, so that the
 * calculations of P41.6 can be checked on an emulator before their screens exist. No coordinate is written.
 */
object SortieDump {
    const val DUMP_ARGUMENT = "sortie"
    const val RELEARN_ARGUMENT = "relearn"

    fun lines(
        file: PaceFile,
        track: Pair<Long, List<TrackPoint>>?,
        nowMs: Long,
        zone: ZoneId,
    ): List<String> {
        val out = ArrayList<String>()
        out += "sortie pace.json: registered=${file.recorded.size} other=${file.other.size}"
        for (group in PaceGroup.entries) {
            val learned = file.learned(group)
            out += "sortie pace ${group.name}: ${describe(learned)} used=${file.used[group]?.size ?: 0}"
        }
        if (track == null) {
            out += "sortie turnaround: no timed track"
            return out
        }
        val (id, points) = track
        // The trial: walking the track from its first point now, its last point as the objective, back the same way,
        // before the sunset at its start (no relief: the fallback the screens will tell).
        val start = points.first()
        val day = ReturnLimit.day(nowMs, zone)
        val sun = ReturnLimit.sunDay(day, zone, start.lat, start.lon)
        val limit =
            ReturnLimit.compute(
                LimitChoice(LimitSource.LAST_SUN),
                sun,
                TerrainSunInfo.Missing,
                day,
                zone,
                nowMs,
            )
        out +=
            "sortie limit: track=$id source=${limit.source} fallback=${limit.fallback} " +
            "time=${clock(limit.time, zone)} night=${clock(limit.night, zone)}"
        val deadline = limit.deadline
        if (deadline == null) {
            out += "sortie turnaround: no deadline"
            return out
        }
        val ahead = WayAhead.of(points)
        out +=
            "sortie way: track=$id ${"%.2f".format(
                Locale.ROOT,
                ahead.length / 1000,
            )} km to the objective, back the same way"
        val models = listOf("din" to PaceModel.DIN, "learned" to file.learned(PaceGroup.HIKE).model())
        for ((name, model) in models) {
            val r = Turnaround.compute(nowMs, ahead, Leg.ZERO, ReturnMode.ROUND_TRIP, deadline, model)
            out += "sortie turnaround $name: ${describe(r, zone)}"
        }
        return out
    }

    private fun describe(p: LearnedPace): String =
        String.format(
            Locale.ROOT,
            "flat=%.2f km/h%s up=%.0f m/h%s down=%.0f m/h%s pauses=%.0f%% tracks=%d",
            p.pace.flatMetersPerHour / 1000,
            if (p.flatLearned) " (learned)" else " (DIN)",
            p.pace.upMetersPerHour,
            if (p.upLearned) " (learned)" else " (DIN)",
            p.pace.downMetersPerHour,
            if (p.downLearned) " (learned)" else " (DIN)",
            p.pace.pauseRatio * 100,
            p.trackCount,
        )

    private fun describe(
        r: TurnaroundResult,
        zone: ZoneId,
    ): String =
        when (r) {
            is TurnaroundResult.ReachTarget -> {
                "reach target=${clock(r.targetArrival, zone)} leaveBy=${clock(r.leaveBy, zone)} " +
                    "(exact ${clock(r.leaveByExact, zone)}) home=${clock(r.homeViaTarget, zone)}"
            }

            is TurnaroundResult.TurnBefore -> {
                "turn by=${clock(r.turnBy, zone)} (exact ${clock(r.turnByExact, zone)}) " +
                    "ahead=${"%.2f".format(Locale.ROOT, r.metersAhead / 1000)} km " +
                    "elevation=${r.elevation?.let { "%.0f".format(Locale.ROOT, it) }} home=${clock(r.home, zone)}"
            }

            is TurnaroundResult.TooLate -> {
                "too late homeIfNow=${clock(r.homeIfNow, zone)}"
            }

            is TurnaroundResult.Arrival -> {
                "arrival=${clock(r.arrival, zone)} late=${r.late}"
            }
        }

    private fun clock(
        ms: Long?,
        zone: ZoneId,
    ): String =
        ms?.let {
            val t = Instant.ofEpochMilli(it).atZone(zone)
            String.format(Locale.ROOT, "%02d:%02d", t.hour, t.minute)
        } ?: "-"
}
