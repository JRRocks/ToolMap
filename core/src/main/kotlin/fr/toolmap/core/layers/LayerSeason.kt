package fr.toolmap.core.layers

import kotlinx.serialization.Serializable
import java.time.LocalDate

/**
 * The season of a layer (P41.2.4, spec § 7): from one day of the year to another, every year, both days included.
 * [from] and [to] are written `month × 100 + day` (`1201` = 1 December, `430` = 30 April); a season can run over
 * 1 January (from 1 December to 30 April). The year never counts: 29 February is a day like the others, met only in
 * leap years (a season ending on it ends on 28 February in other years, one starting on it starts on 1 March).
 */
@Serializable
data class Season(
    val from: Int,
    val to: Int,
) {
    val fromMonth: Int get() = from / MONTH
    val fromDay: Int get() = from % MONTH
    val toMonth: Int get() = to / MONTH
    val toDay: Int get() = to % MONTH

    /** True when the day [day] of the month [month] (1 to 12) is in the season. */
    fun contains(
        month: Int,
        day: Int,
    ): Boolean {
        val date = month * MONTH + day
        return if (from <= to) date in from..to else date >= from || date <= to
    }

    fun contains(date: LocalDate): Boolean = contains(date.monthValue, date.dayOfMonth)

    companion object {
        private const val MONTH = 100
        private const val FEBRUARY = 2
        private const val LEAP_FEBRUARY = 29

        /** « Hiver », « Été », « Saison des bulletins »: the presets of the dialog, in its order (spec § 7). */
        val WINTER = Season(1201, 430)
        val SUMMER = Season(601, 930)
        val BULLETINS = Season(1101, 531)

        fun of(
            fromMonth: Int,
            fromDay: Int,
            toMonth: Int,
            toDay: Int,
        ): Season = Season(fromMonth * MONTH + fromDay, toMonth * MONTH + toDay)

        /** True when `month × 100 + day` names a day of the year (29 February included). */
        fun isDay(code: Int): Boolean {
            val month = code / MONTH
            val day = code % MONTH
            if (month !in 1..12) return false
            val days = if (month == FEBRUARY) LEAP_FEBRUARY else java.time.Month.of(month).maxLength()
            return day in 1..days
        }
    }
}

/** How the season of a layer turns it on or off in the style (spec § 7): no cost per pixel, nothing in the URL. */
object LayerSeason {
    /** True when [layer] has no season, or [today] is in it; `null` [today] counts as in season. */
    fun inSeason(
        layer: LayerConfig,
        today: LocalDate?,
    ): Boolean = today == null || layer.displaySeason?.contains(today) != false

    /**
     * Out of season, the layer is off, as outside its zoom range (ET, or no zoom range); with OU, only its zoom range
     * shows it, whole: the other conditions are those of the other zooms, and the season is one of them.
     */
    fun hidden(
        layer: LayerConfig,
        today: LocalDate?,
    ): Boolean = !inSeason(layer, today) && !(layer.rangeLogic == RangeLogic.OR && layer.hasZoomRange)

    /** Whether the layer is hidden outside its zoom range on [today] ([LayerElevation.limitsZoom], then the season). */
    fun limitsZoom(
        layer: LayerConfig,
        today: LocalDate?,
    ): Boolean = LayerElevation.limitsZoom(layer) || !inSeason(layer, today)

    /** True when [layer] is drawn at the displayed zoom [displayedZoom] on [today]. */
    fun isDrawnAt(
        layer: LayerConfig,
        displayedZoom: Double,
        today: LocalDate?,
    ): Boolean = !hidden(layer, today) && (!limitsZoom(layer, today) || LayerZoom.isActiveAt(layer, displayedZoom))
}
