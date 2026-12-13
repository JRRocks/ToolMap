package fr.toolmap.core.alert

import fr.toolmap.core.quiet.QuietGeometry
import fr.toolmap.core.quiet.QuietPeriod
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.record.Fix
import fr.toolmap.core.route.ZoneCrossing
import fr.toolmap.core.track.Geodesy

/**
 * The entry into a quiet zone during an outing (P41.13.5, spec `calques-donnees.md` § 5.4, choice 12 a): positions go
 * in, the zones entered come out, **once per zone and per outing** ([reset] starts a new one).
 *
 * - Only zones in force in the month and concerning the practices on land (or naming none), as for the route
 *   (`ZoneCrossing`); the regulated areas have their own rules, read in their sheet.
 * - Fixes less precise than [MAX_ACCURACY_METERS] are ignored.
 * - **Hysteresis**: a zone is entered after [CONFIRM_FIXES] fixes in a row inside it; a fix outside counts against it
 *   only when it is more than [EXIT_METERS] from the edge, so that a position wandering along the edge is not taken for
 *   coming and going.
 */
class QuietEntryWatch {
    private val announced = HashSet<Long>()
    private val insideInARow = HashMap<Long, Int>()

    /** A new outing: every zone can be announced again. */
    fun reset() {
        announced.clear()
        insideInARow.clear()
    }

    /** The zones of [zones] (those around the position) entered with [fix], in [month] (1 to 12). */
    fun onFix(
        fix: Fix,
        zones: List<QuietZone>,
        month: Int,
    ): List<QuietZone> {
        val accuracy = fix.accuracyMeters
        if (accuracy != null && accuracy > MAX_ACCURACY_METERS) return emptyList()
        val entered = ArrayList<QuietZone>()
        for (zone in zones) {
            if (zone.id in announced || !watched(zone, month)) continue
            if (zone.shape.contains(fix.lon, fix.lat)) {
                val count = (insideInARow[zone.id] ?: 0) + 1
                insideInARow[zone.id] = count
                if (count >= CONFIRM_FIXES) {
                    announced += zone.id
                    insideInARow -= zone.id
                    entered += zone
                }
            } else if (zone.id in insideInARow) {
                val edge = QuietGeometry.nearestEdge(zone, fix.lat, fix.lon)
                if (edge == null || Geodesy.distance(fix.lat, fix.lon, edge.first, edge.second) > EXIT_METERS) {
                    insideInARow -= zone.id
                }
            }
        }
        return entered
    }

    private fun watched(
        zone: QuietZone,
        month: Int,
    ): Boolean =
        !zone.isRegulatory &&
            zone.inForce(month) &&
            (zone.practices.isEmpty() || ZoneCrossing.PRACTICE_LAND in zone.practices)

    companion object {
        const val MAX_ACCURACY_METERS = 150.0
        const val CONFIRM_FIXES = 2
        const val EXIT_METERS = 25.0

        /** The last month of the period in force in [month], for « à préserver jusqu'au 30 juin »; `null` all year. */
        fun untilMonth(
            zone: QuietZone,
            month: Int,
        ): Int? = if (zone.months == QuietPeriod.ALL_MONTHS) null else ZoneCrossing.untilMonth(zone, month)
    }
}
