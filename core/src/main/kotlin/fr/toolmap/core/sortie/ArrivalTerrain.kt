package fr.toolmap.core.sortie

import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.TerrainSun
import java.time.LocalDate
import java.time.ZoneId

/**
 * What the horizon of the arrival point says of the day's last direct sun (P41.6.8, `docs/specs/sortie.md` § 2.3,
 * choice 15 A): [TerrainSunInfo.Missing] when no elevation was read near the point (not even the first band, 3 km),
 * otherwise the last sun on the horizon read, with the distance it stops at when it is not complete where the sun goes.
 */
object ArrivalTerrain {
    /** The first band of the horizon (zoom 13 up to 3 km, spec of the relief § 4.1). */
    const val FIRST_BAND_M = 3_000.0

    fun of(
        horizon: Horizon?,
        lat: Double,
        lon: Double,
        day: LocalDate,
        zone: ZoneId,
    ): TerrainSunInfo {
        if (horizon == null || !known(horizon)) return TerrainSunInfo.Missing
        val from = day.atStartOfDay(zone).toInstant().toEpochMilli()
        val to = day.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val last = TerrainSun.lastDirectSun(horizon, lat, lon, from, to)
        return TerrainSunInfo.Known(
            lastSun = last.atMs,
            reachKm = if (last.horizonComplete) null else horizon.reachM / 1_000.0,
        )
    }

    /** Whether the relief around the point was read: its ground, and the first band in at least one direction. */
    fun known(horizon: Horizon): Boolean =
        !horizon.groundM.isNaN() && (horizon.readToM.maxOrNull() ?: 0.0) >= FIRST_BAND_M
}
