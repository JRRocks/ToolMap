package fr.toolmap.core.datalayer

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * The age of the open data (spec § 6, « Mises à jour »): past 3 months for the network (an antenna more changes a
 * whole valley) and 6 months for the quiet zones, the date turns to a warning and « Mettre à jour » shows.
 */
object DataAge {
    const val NETWORK_MONTHS = 3L
    const val QUIET_MONTHS = 6L

    /** Whole months from [date] to [today] (0 for a date in the future). */
    fun months(
        date: LocalDate,
        today: LocalDate,
    ): Long = ChronoUnit.MONTHS.between(date, today).coerceAtLeast(0)

    /** True when [date] is more than [limit] months before [today]. */
    fun isOld(
        date: LocalDate,
        today: LocalDate,
        limit: Long,
    ): Boolean = date.plusMonths(limit).isBefore(today)
}
