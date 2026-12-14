package fr.toolmap.core.sortie

import fr.toolmap.core.sun.SunDay
import fr.toolmap.core.sun.SunDay.Polar
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Where the time not to pass comes from (docs/specs/sortie.md § 2.3); the same words on every screen. */
@Serializable
enum class LimitSource {
    /** The last direct sun behind the ridges at the arrival point: the default (choice of 2026-12-08). */
    LAST_SUN,

    /** Sunset without relief (sun at −0.833°). */
    SUNSET,

    /** End of civil dusk (sun at −6°). */
    CIVIL_DUSK,

    /** A time chosen by the user (last bus, hut closing). */
    CHOSEN,

    /** The return time of an outing entrusted to a watcher (P41.8). Never chosen: it joins when there is one. */
    WATCHER,
}

/** What the relief around the arrival point says of the last direct sun (P41.4 `TerrainSun.lastDirectSun`). */
sealed interface TerrainSunInfo {
    /** No elevation around the point (not even the first band, 3 km), or no relief computation yet. */
    data object Missing : TerrainSunInfo

    /**
     * The relief was read. [lastSun] is the last instant the sun's edge clears it that day, `null` when the sun
     * never does (valley bottom in winter). [reachKm] is set when the elevations stop at that distance.
     */
    data class Known(
        val lastSun: Long?,
        val reachKm: Double? = null,
    ) : TerrainSunInfo
}

/** Why the limit is not the source asked for. */
enum class LimitFallback {
    /** No elevations around the arrival point: the sunset, said everywhere (choice 15 A). */
    NO_RELIEF,

    /** No direct sun at the arrival point that day. */
    NO_SUN_TODAY,

    /** The sun went behind the ridges before the outing started. */
    SUN_ALREADY_GONE,

    /** Polar day: neither sunset nor dusk. */
    POLAR_DAY,

    /** Polar night: no sun at all. */
    POLAR_NIGHT,

    /** "Chosen time" asked without a time. */
    NO_CHOSEN_TIME,
}

/** The user's choices for the limit, kept from one outing to the next (sheet « Heure de demi-tour »). */
data class LimitChoice(
    val source: LimitSource = LimitSource.LAST_SUN,
    /** For [LimitSource.CHOSEN]: minutes after local midnight. */
    val chosenMinuteOfDay: Int? = null,
    /** No margin by default (choice 2 A); 15 or 30 min for one outing. */
    val marginMinutes: Int = 0,
)

/**
 * The time not to pass, [deadline] = [time] − margin; `null` when no source gives one (polar night without a
 * chosen time).
 */
data class ReturnLimitResult(
    val deadline: Long?,
    /** The source's own time, before the margin: the one written (« dernier soleil 16:06 »). */
    val time: Long?,
    val source: LimitSource,
    val requested: LimitSource,
    val fallback: LimitFallback? = null,
    /** When the last sun was computed on a partial horizon: the distance the relief was read to. */
    val reliefReachKm: Double? = null,
    /** When the sun went behind the ridges before the start ([LimitFallback.SUN_ALREADY_GONE]). */
    val sunGoneAt: Long? = null,
    /** End of civil dusk that day: an arrival after it is said « de nuit », whatever the source. */
    val night: Long? = null,
    val marginMinutes: Int = 0,
)

/**
 * Chooses the time not to pass at the arrival point on the day of the outing (docs/specs/sortie.md § 2.3): by
 * default the last direct sun behind the ridges; without elevations, the sunset, and it is said.
 */
object ReturnLimit {
    /** The day of [arrivalMs] in [zone]: an outing past midnight aims at the next day's sun. */
    fun day(
        arrivalMs: Long,
        zone: ZoneId,
    ): LocalDate = Instant.ofEpochMilli(arrivalMs).atZone(zone).toLocalDate()

    /** The sun of [day] at the arrival point. */
    fun sunDay(
        day: LocalDate,
        zone: ZoneId,
        lat: Double,
        lon: Double,
    ): SunDay = SunDay.of(day.atStartOfDay(zone).toInstant().toEpochMilli(), lat, lon)

    fun compute(
        choice: LimitChoice,
        sun: SunDay,
        terrain: TerrainSunInfo,
        day: LocalDate,
        zone: ZoneId,
        outingStartMs: Long,
        watcherReturnMs: Long? = null,
    ): ReturnLimitResult {
        val base = fromChoice(choice, sun, terrain, day, zone, outingStartMs)
        val withWatcher =
            if (watcherReturnMs != null && (base.time == null || watcherReturnMs < base.time)) {
                ReturnLimitResult(
                    deadline = null,
                    time = watcherReturnMs,
                    source = LimitSource.WATCHER,
                    requested = choice.source,
                )
            } else {
                base
            }
        return withWatcher.copy(
            deadline = withWatcher.time?.let { it - choice.marginMinutes * 60_000L },
            night = sun.civilDusk,
            marginMinutes = choice.marginMinutes,
        )
    }

    private fun fromChoice(
        choice: LimitChoice,
        sun: SunDay,
        terrain: TerrainSunInfo,
        day: LocalDate,
        zone: ZoneId,
        outingStartMs: Long,
    ): ReturnLimitResult {
        val requested = choice.source

        fun result(
            time: Long?,
            source: LimitSource,
            fallback: LimitFallback? = null,
            reach: Double? = null,
            gone: Long? = null,
        ) = ReturnLimitResult(
            deadline = null,
            time = time,
            source = source,
            requested = requested,
            fallback = fallback,
            reliefReachKm = reach,
            sunGoneAt = gone,
        )

        /** The sunset, or what is left on a polar day or night. */
        fun sunsetOr(
            fallback: LimitFallback?,
            gone: Long? = null,
        ): ReturnLimitResult =
            when (sun.polar) {
                Polar.NONE -> result(sun.sunset, LimitSource.SUNSET, fallback, gone = gone)
                Polar.DAY -> result(null, LimitSource.SUNSET, LimitFallback.POLAR_DAY)
                Polar.NIGHT -> result(null, LimitSource.SUNSET, LimitFallback.POLAR_NIGHT)
            }
        return when (requested) {
            LimitSource.LAST_SUN, LimitSource.WATCHER -> {
                when (terrain) {
                    TerrainSunInfo.Missing -> {
                        sunsetOr(LimitFallback.NO_RELIEF)
                    }

                    is TerrainSunInfo.Known -> {
                        val last = terrain.lastSun
                        when {
                            last == null -> sunsetOr(LimitFallback.NO_SUN_TODAY)
                            last <= outingStartMs -> sunsetOr(LimitFallback.SUN_ALREADY_GONE, gone = last)
                            else -> result(last, LimitSource.LAST_SUN, reach = terrain.reachKm)
                        }
                    }
                }
            }

            LimitSource.SUNSET -> {
                sunsetOr(null)
            }

            LimitSource.CIVIL_DUSK -> {
                when (sun.polar) {
                    Polar.NONE -> {
                        result(sun.civilDusk, LimitSource.CIVIL_DUSK)
                    }

                    // A polar night still has a civil dusk when the sun comes close enough to the horizon.
                    Polar.NIGHT -> {
                        if (sun.civilDusk != null) {
                            result(sun.civilDusk, LimitSource.CIVIL_DUSK)
                        } else {
                            result(null, LimitSource.CIVIL_DUSK, LimitFallback.POLAR_NIGHT)
                        }
                    }

                    Polar.DAY -> {
                        result(null, LimitSource.CIVIL_DUSK, LimitFallback.POLAR_DAY)
                    }
                }
            }

            LimitSource.CHOSEN -> {
                val minutes = choice.chosenMinuteOfDay
                if (minutes == null) {
                    sunsetOr(LimitFallback.NO_CHOSEN_TIME)
                } else {
                    result(
                        day.atTime(LocalTime.of(minutes / 60, minutes % 60)).atZone(zone).toInstant().toEpochMilli(),
                        LimitSource.CHOSEN,
                    )
                }
            }
        }
    }
}
