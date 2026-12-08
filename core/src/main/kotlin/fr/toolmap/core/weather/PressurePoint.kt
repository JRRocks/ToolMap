package fr.toolmap.core.weather

/**
 * What the phone was doing when a point of the pressure history was measured (P41.3, `docs/specs/barometer-weather.md`
 * § 4.3). [code] is the byte written in the history file (§ 5.2): never renumber.
 */
enum class WeatherState(
    val code: Int,
) {
    /** Nothing measured for a while: a gap in the curve. */
    NO_MEASURE(0),

    /** At rest: every change of pressure is the weather's, the surest measurement. */
    REST(1),

    /** Walking with the GPS on: the altitude comes from the GPS and the elevation model. */
    WALK(2),

    /** Moving with the GPS off: the sea-level pressure is kept as it was, the altitude follows the pressure read. */
    BLIND(3),
    ;

    companion object {
        /** The state of a code read from the file; a code this version does not know counts as a gap. */
        fun of(code: Int): WeatherState = entries.firstOrNull { it.code == code } ?: NO_MEASURE
    }
}

/** One point of the pressure history (spec § 5.1). */
data class PressurePoint(
    /** Minutes since 1970-01-01 00:00 UTC. */
    val minute: Long,
    /** Sea-level pressure of the weather filter, in hPa; `null` while it is not known (not calibrated yet). */
    val seaLevelHpa: Double?,
    /** The pressure the barometer read, in hPa; `null` when not known. */
    val pressureHpa: Double?,
    val state: WeatherState,
    /** Measured by the watch with the GPS off (spec § 7.3), not during a continuous measurement. */
    val fromWatch: Boolean = false,
)

/**
 * The points of the last hours, oldest first, at most [keepMinutes] old (72 h: spec § 5.2). A point that is not later
 * than the last one is dropped: the history always goes forward (a clock set back by hand loses a few points).
 *
 * Not thread-safe: the caller serialises the calls.
 */
class PressureHistory(
    points: List<PressurePoint> = emptyList(),
    val keepMinutes: Long = KEEP_MINUTES,
) {
    private val list = ArrayList<PressurePoint>()

    init {
        points.sortedBy { it.minute }.forEach { add(it) }
    }

    /** The points, oldest first. */
    val points: List<PressurePoint> get() = list

    val last: PressurePoint? get() = list.lastOrNull()

    /** Adds [point] after the last one; `false` (and nothing added) when it is not later than the last point. */
    fun add(point: PressurePoint): Boolean {
        val last = list.lastOrNull()
        if (last != null && point.minute <= last.minute) return false
        list.add(point)
        trim(point.minute)
        return true
    }

    /** Forgets the points older than [keepMinutes] before [nowMinute]. */
    fun trim(nowMinute: Long) {
        val oldest = nowMinute - keepMinutes
        var drop = 0
        while (drop < list.size && list[drop].minute < oldest) drop++
        if (drop > 0) list.subList(0, drop).clear()
    }

    companion object {
        /** 72 h (answer to Q8 of the design: « 72 h avec « 3 jours » »). */
        const val KEEP_MINUTES = 72 * 60L
    }
}
