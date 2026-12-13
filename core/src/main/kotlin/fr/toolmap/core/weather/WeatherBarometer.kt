package fr.toolmap.core.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.altitude.BaroConfig
import fr.toolmap.core.altitude.BaroState
import fr.toolmap.core.altitude.BarometricAltimeter
import fr.toolmap.core.altitude.ReferenceResult
import fr.toolmap.core.altitude.ReferenceSource
import fr.toolmap.core.record.Fix
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max

/** The tuning of [WeatherBarometer] (`docs/specs/barometer-weather.md` § 4, § 5.1). */
data class WeatherConfig(
    /**
     * The weather filter: the altitude's own, slower. The sea-level pressure drifts 0.7 hPa/h, and a source gives one
     * reference every 2 minutes at most: the errors of the GPS and of the elevation model last minutes.
     */
    val filter: BaroConfig = BaroConfig(driftHpaPerHour = 0.7, minReferenceGapMillis = 2 * 60_000L),
    /** A GPS altitude is never taken as truer than this, whatever the receiver says. */
    val minGpsSigmaMeters: Double = 15.0,
    /** A GPS altitude that may be above the ellipsoid (up to ±100 m off the sea level) is a vague hint... */
    val unknownDatumSigmaMeters: Double = 60.0,
    /** ... and none at all while the elevation model has calibrated the filter within this time. */
    val terrainFreshMillis: Long = 10 * 60_000L,
    /** The elevation model at the position: the lookup the altitude makes (every 5 min or 500 m), shared. */
    val terrainSigmaMeters: Double = 20.0,
    /** Positions less precise than this tell nothing of the altitude, nor of a rest. */
    val maxAccuracyMeters: Double = 50.0,
    /** The rest reference: the phone moves a little in the tent or on the table. */
    val restSigmaMeters: Double = 1.5,
    /** GPS on: at rest once every position of this window is within [restRadiusMeters] of the last one... */
    val restWindowMillis: Long = 3 * 60_000L,
    /** ... or within twice its accuracy. */
    val restRadiusMeters: Double = 30.0,
    /** After this long without a measure the rest starts again from the altitude of the moment. */
    val restartRestAfterMillis: Long = 30 * 60_000L,
    /** A change of pressure of more than this per [jumpMillis] is a move (car, cable car, lift), never the weather. */
    val jumpHpa: Double = 1.0,
    val jumpMillis: Long = 10 * 60_000L,
    /** While the pressure is read continuously, one point at most this often. */
    val pointEveryMillis: Long = 5 * 60_000L,
    /** No measure for longer than this: [WeatherState.NO_MEASURE]. */
    val noMeasureAfterMillis: Long = 15 * 60_000L,
)

/**
 * The weather barometer (P41.3, `docs/specs/barometer-weather.md` § 4): a second Kalman filter of the altitude's class
 * ([BarometricAltimeter]), slower, that follows the sea-level pressure for the weather, and the state of the phone at
 * each measure (at rest, walking, moving without position).
 *
 * - **At rest** the altitude does not change: the altitude of the filter at the start of the rest is given back to it
 *   at each measure ([ReferenceSource.REST], ±1.5 m), so every change of pressure goes to the weather. GPS on, the phone
 *   is at rest when the positions of the last 3 minutes stay within 30 m (or twice the accuracy) of the last one; GPS
 *   off, when the accelerometer saw no motion during the measure. Either way, not when the pressure jumped by more than
 *   1 hPa in 10 min (a car, a cable car, a lift: the weather never goes that fast).
 * - **Walking**, the GPS and the elevation model calibrate it as they calibrate the altitude, with less weight.
 * - **Moving without position** ([WeatherState.BLIND]), it gets nothing: its sea-level pressure is kept as it is. GPS
 *   on, when no position came for 3 minutes, counted from the last one or from when positions were listened to again
 *   ([onListening]), whichever is later.
 * - **Back after a pause** (the map shown again, the screen on): no state and no point until the first position. The
 *   rest goes on, with the same altitude, when that position is where the phone rested and the pressure did not jump
 *   since the last measure: the change of pressure of the pause goes to the weather. Otherwise it is a walk.
 * - **The first point after positions are listened to again** waits until the state is known: at rest, blind, or
 *   3 minutes after the first position. Until then a phone that does not move would show as walking, and a calibration
 *   brought from elsewhere may still be overturned by the first references (5 outliers in a row: [BarometricAltimeter]
 *   starts again from the reference), a step that the curve would take for the weather.
 *
 * The altitude shown is not this filter's: the altitude's own is unchanged. A calibration by hand is not given here: it
 * corrects the altitude shown; in the curve it would make a step taken for the weather.
 *
 * Measures come either continuously, while positions are listened to ([onPressure], [onFix], [onTerrain]; a point
 * every 5 minutes), or from the watch with the GPS off ([onWatchMeasure]; a point each). Android ends the process
 * between two measures of the watch: [snapshot] is what to keep, and a new instance starts again from it.
 *
 * Times are those of the wall clock (milliseconds since 1970), like the points'. Not thread-safe: the caller serialises
 * the calls.
 */
class WeatherBarometer(
    private val config: WeatherConfig = WeatherConfig(),
    snapshot: WeatherSnapshot? = null,
) {
    private val filter = BarometricAltimeter(config.filter)

    private var state = WeatherState.NO_MEASURE
    private var restAltitude: Double? = null
    private var restSince: Long? = null
    private var lastMeasureMillis: Long? = null
    private var lastMeasureHpa: Double? = null
    private var lastPointMillis: Long? = null
    private var lastTerrainMillis: Long? = null

    // GPS on: the positions and the pressures of the rest window, since when positions come without a break, the last.
    private val positions = ArrayDeque<Position>()
    private val pressures = ArrayDeque<Sample>()
    private var positionsSince: Long? = null
    private var lastFixMillis: Long? = null

    // Positions listened to again from then (the map shown again, the screen on): "no position for 3 min" counts from
    // it too, and the first position after it says whether the rest went on during the pause (spec § 4.3).
    private var listeningSince: Long? = null
    private var pauseMillis: Long? = null
    private var pauseHpa: Double? = null

    // Since positions are listened to again, no point has been made yet: the first one waits until the state is known,
    // at rest, blind, or decided by a position 3 minutes after the first one.
    private var settling = false
    private var firstFixMillis: Long? = null
    private var windowSeen = false

    // The last position at rest: a measure of the watch forgets the window of positions, not this; kept in the snapshot.
    private var restPlace: Place? = null

    private class Position(
        val millis: Long,
        val lat: Double,
        val lon: Double,
    )

    private class Sample(
        val millis: Long,
        val hpa: Double,
    )

    private class Place(
        val lat: Double,
        val lon: Double,
    )

    init {
        if (snapshot != null) restore(snapshot)
    }

    /** Whether the weather filter has a sea-level pressure. */
    val calibrated: Boolean get() = filter.calibrated

    /** The sea-level pressure of the weather filter, in hPa. */
    val seaLevelHpa: Double? get() = filter.seaLevelHpa

    /** The state at [timeMillis]: that of the last measure, or [WeatherState.NO_MEASURE] after 15 minutes without. */
    fun state(timeMillis: Long): WeatherState {
        val last = lastMeasureMillis ?: return WeatherState.NO_MEASURE
        return if (timeMillis - last > config.noMeasureAfterMillis) WeatherState.NO_MEASURE else state
    }

    /** A reading of the sensor in hPa while positions are listened to (about one a second); a point every 5 min. */
    fun onPressure(
        hpa: Double,
        timeMillis: Long,
    ): PressurePoint? {
        if (!plausible(hpa)) return null
        startMeasure(timeMillis)
        filter.onPressure(hpa, timeMillis)
        val pressure = filter.pressureHpa(timeMillis) ?: return null
        val fixAt = lastFixMillis
        val since = listeningSince
        // No position yet since the listening started again: the first one says whether the phone moved meanwhile.
        val waiting = since != null && (fixAt == null || fixAt < since)
        val from = if (waiting) since else fixAt
        // Positions are listened to but none comes (no signal yet, a tunnel): whether the phone moves is unknown.
        val noPosition = from == null || timeMillis < from || timeMillis - from > config.restWindowMillis
        if (noPosition) forgetPositions()
        notePressure(pressure, timeMillis)
        if (noPosition) {
            setState(WeatherState.BLIND, timeMillis)
        } else if (waiting) {
            return null
        }
        return pointIfDue(timeMillis)
    }

    /**
     * Positions are listened to again from [timeMillis] (the map shown again, the screen on; spec § 4.3): no state and
     * no point until the first position, or until 3 minutes without any; the first point then waits until the state is
     * known (at rest, blind, or decided by a position 3 minutes after the first one).
     */
    fun onListening(timeMillis: Long) {
        listeningSince = timeMillis
        pauseMillis = lastMeasureMillis
        pauseHpa = lastMeasureHpa
        settling = true
        firstFixMillis = null
        windowSeen = false
    }

    /** A position, the pressure being read alongside ([onPressure]); a point every 5 min. */
    fun onFix(
        fix: Fix,
        timeMillis: Long,
    ): PressurePoint? {
        val accurate = fix.accuracyMeters.let { it == null || it <= config.maxAccuracyMeters }
        val since = listeningSince
        val firstAfterPause = since != null && lastFixMillis.let { it == null || it < since }
        lastFixMillis = timeMillis
        if (firstAfterPause) firstFixMillis = timeMillis
        val atRest =
            if (accurate) {
                feedGps(fix, timeMillis)
                if (firstAfterPause && restWentOn(fix, timeMillis)) carryRest(timeMillis)
                notePosition(fix, timeMillis) && !pressureJumped(timeMillis)
            } else {
                // A position this vague may hide a walk: the rest starts again after it.
                forgetPositions()
                false
            }
        setState(if (atRest) WeatherState.REST else WeatherState.WALK, timeMillis)
        if (atRest) restPlace = Place(fix.lat, fix.lon)
        val first = firstFixMillis
        if (first != null && (timeMillis < first || timeMillis - first >= config.restWindowMillis)) windowSeen = true
        return pointIfDue(timeMillis)
    }

    /**
     * The first position after a pause: the rest went on if there was one, the phone is where it rested, and the
     * pressure did not jump since the last measure before the pause (the watch's rule).
     */
    private fun restWentOn(
        fix: Fix,
        timeMillis: Long,
    ): Boolean {
        val place = restPlace ?: return false
        if (restAltitude == null) return false
        val beforeMillis = pauseMillis ?: return false
        val beforeHpa = pauseHpa ?: return false
        val now = filter.pressureHpa(timeMillis) ?: return false
        if (timeMillis < beforeMillis || jump(now - beforeHpa, timeMillis - beforeMillis)) return false
        return near(place.lat, place.lon, fix, max(config.restRadiusMeters, 2.0 * (fix.accuracyMeters ?: 0.0)))
    }

    /** The window of positions taken as full at the rest's place: the rest goes on from this position. */
    private fun carryRest(timeMillis: Long) {
        val place = restPlace ?: return
        positions.clear()
        positions.addLast(Position(timeMillis - config.restWindowMillis, place.lat, place.lon))
        positionsSince = timeMillis - config.restWindowMillis
    }

    /** The altitude of the elevation model at the position, from the lookup the altitude makes (every 5 min or 500 m). */
    fun onTerrain(
        altitudeMeters: Double,
        timeMillis: Long,
    ): ReferenceResult {
        val result =
            filter.onReference(altitudeMeters, config.terrainSigmaMeters, timeMillis, ReferenceSource.TERRAIN)
        if (result == ReferenceResult.ACCEPTED) lastTerrainMillis = timeMillis
        return result
    }

    /**
     * A measure of the watch, with the GPS off (spec § 7.3): the median pressure of 2 seconds, and whether the
     * accelerometer saw the phone carried meanwhile ([MotionTest]; `null` when it could not tell, taken as moving).
     * Always a point, unless the pressure is not plausible.
     */
    fun onWatchMeasure(
        hpa: Double,
        moved: Boolean?,
        timeMillis: Long,
    ): PressurePoint? {
        if (!plausible(hpa)) return null
        val previousMillis = lastMeasureMillis
        val previousHpa = lastMeasureHpa
        startMeasure(timeMillis)
        forgetPositions()
        lastFixMillis = null
        listeningSince = null
        settling = false
        firstFixMillis = null
        windowSeen = false
        filter.onPressure(hpa, timeMillis)
        val pressure = filter.pressureHpa(timeMillis) ?: return null
        val jumped =
            previousMillis != null &&
                previousHpa != null &&
                timeMillis > previousMillis &&
                jump(pressure - previousHpa, timeMillis - previousMillis)
        lastMeasureMillis = timeMillis
        lastMeasureHpa = pressure
        setState(if (moved == false && !jumped) WeatherState.REST else WeatherState.BLIND, timeMillis)
        return point(timeMillis, fromWatch = true)
    }

    /** What to keep between two measures of the watch (spec § 5.3); the alert's part is the caller's. */
    fun snapshot(): WeatherSnapshot {
        val baro = filter.state()
        return WeatherSnapshot(
            seaLevelHpa = baro.seaLevelHpa,
            varianceHpa2 = baro.varianceHpa2,
            filterMillis = baro.filterMillis,
            rejections = baro.rejections,
            lastReferenceMillis = baro.lastReferenceMillis.mapKeys { it.key.name },
            state = state.code,
            restAltitudeMeters = restAltitude,
            restSinceMillis = restSince,
            restLatitude = restPlace?.lat,
            restLongitude = restPlace?.lon,
            lastMeasureMillis = lastMeasureMillis,
            lastMeasureHpa = lastMeasureHpa,
            lastPointMillis = lastPointMillis,
            lastTerrainMillis = lastTerrainMillis,
        )
    }

    private fun restore(snapshot: WeatherSnapshot) {
        val sources =
            snapshot.lastReferenceMillis
                .mapNotNull { (name, millis) -> ReferenceSource.entries.firstOrNull { it.name == name }?.to(millis) }
                .toMap()
        filter.restore(
            BaroState(snapshot.seaLevelHpa, snapshot.varianceHpa2, snapshot.filterMillis, snapshot.rejections, sources),
        )
        state = WeatherState.of(snapshot.state)
        restAltitude = snapshot.restAltitudeMeters?.takeIf { it.isFinite() && filter.calibrated }
        restSince = snapshot.restSinceMillis.takeIf { restAltitude != null }
        restPlace = place(snapshot.restLatitude, snapshot.restLongitude).takeIf { restAltitude != null }
        lastMeasureMillis = snapshot.lastMeasureMillis
        lastMeasureHpa = snapshot.lastMeasureHpa?.takeIf { plausible(it) }
        lastPointMillis = snapshot.lastPointMillis
        lastTerrainMillis = snapshot.lastTerrainMillis
    }

    /** After a long gap (or a clock set back) the phone may have moved unseen: the rest starts again. */
    private fun startMeasure(timeMillis: Long) {
        val last = lastMeasureMillis ?: return
        if (timeMillis < last || timeMillis - last > config.restartRestAfterMillis) {
            restAltitude = null
            restSince = null
            restPlace = null
        }
    }

    private fun setState(
        newState: WeatherState,
        timeMillis: Long,
    ) {
        state = newState
        if (newState != WeatherState.REST) {
            restAltitude = null
            restSince = null
            restPlace = null
            return
        }
        val altitude =
            restAltitude
                ?: filter.reading(timeMillis)?.altitudeMeters?.also {
                    restAltitude = it
                    restSince = timeMillis
                }
                ?: return
        filter.onReference(altitude, config.restSigmaMeters, timeMillis, ReferenceSource.REST)
    }

    /** The GPS altitude, as the altitude takes it (`AltitudeService.feedFromGps`), with less weight. */
    private fun feedGps(
        fix: Fix,
        timeMillis: Long,
    ) {
        val ele = fix.ele ?: return
        if (fix.eleIsMsl) {
            val sigma = max(fix.verticalAccuracyMeters ?: config.minGpsSigmaMeters, config.minGpsSigmaMeters)
            filter.onReference(ele, sigma, timeMillis, ReferenceSource.GPS_MSL)
        } else {
            val terrainAt = lastTerrainMillis
            if (terrainAt == null || timeMillis - terrainAt > config.terrainFreshMillis) {
                filter.onReference(ele, config.unknownDatumSigmaMeters, timeMillis, ReferenceSource.GPS_UNKNOWN_DATUM)
            }
        }
    }

    /** Keeps the position; `true` when the positions of the whole rest window stay close to this one. */
    private fun notePosition(
        fix: Fix,
        timeMillis: Long,
    ): Boolean {
        val previous = positions.lastOrNull()
        if (previous == null || timeMillis < previous.millis ||
            timeMillis - previous.millis > config.restWindowMillis
        ) {
            positions.clear()
            positionsSince = timeMillis
        }
        positions.addLast(Position(timeMillis, fix.lat, fix.lon))
        while (positions.first().millis < timeMillis - config.restWindowMillis) positions.removeFirst()
        val since = positionsSince ?: return false
        if (timeMillis - since < config.restWindowMillis) return false
        val radius = max(config.restRadiusMeters, 2.0 * (fix.accuracyMeters ?: 0.0))
        return positions.all { near(it.lat, it.lon, fix, radius) }
    }

    /** Whether a position is within [radiusMeters] of [fix]. */
    private fun near(
        lat: Double,
        lon: Double,
        fix: Fix,
        radiusMeters: Double,
    ): Boolean {
        // A few tens of meters: the plane approximation is exact to well under a meter.
        val metersPerDegreeLon = METERS_PER_DEGREE * cos(Math.toRadians(fix.lat))
        val dy = (lat - fix.lat) * METERS_PER_DEGREE
        val dx = wrapDegrees(lon - fix.lon) * metersPerDegreeLon
        return dx * dx + dy * dy <= radiusMeters * radiusMeters
    }

    /** Keeps the pressure of the measure, and one every 10 s over the rest window for [pressureJumped]. */
    private fun notePressure(
        hpa: Double,
        timeMillis: Long,
    ) {
        lastMeasureMillis = timeMillis
        lastMeasureHpa = hpa
        val last = pressures.lastOrNull()
        if (last != null && timeMillis < last.millis) pressures.clear()
        if (last == null || timeMillis < last.millis || timeMillis - last.millis >= SAMPLE_EVERY_MILLIS) {
            pressures.addLast(Sample(timeMillis, hpa))
        }
        while (pressures.first().millis < timeMillis - config.restWindowMillis) pressures.removeFirst()
    }

    private fun pressureJumped(timeMillis: Long): Boolean {
        val now = filter.pressureHpa(timeMillis) ?: return false
        return pressures.any { it.millis <= timeMillis && jump(now - it.hpa, timeMillis - it.millis) }
    }

    private fun jump(
        changeHpa: Double,
        millis: Long,
    ): Boolean = abs(changeHpa) > config.jumpHpa * max(1.0, millis.toDouble() / config.jumpMillis)

    private fun forgetPositions() {
        positions.clear()
        pressures.clear()
        positionsSince = null
    }

    private fun pointIfDue(timeMillis: Long): PressurePoint? {
        val last = lastPointMillis
        if (last != null && timeMillis - last < config.pointEveryMillis) return null
        if (settling && !settled()) return null
        settling = false
        return point(timeMillis, fromWatch = false)
    }

    /**
     * Since positions are listened to again, the state is known: at rest, blind, or decided by a position 3 minutes
     * after the first one (the readings in between wait for it: one of them may come just before that position).
     */
    private fun settled(): Boolean = state == WeatherState.REST || state == WeatherState.BLIND || windowSeen

    private fun point(
        timeMillis: Long,
        fromWatch: Boolean,
    ): PressurePoint? {
        val pressure = filter.pressureHpa(timeMillis) ?: return null
        lastPointMillis = timeMillis
        return PressurePoint(
            minute = Math.floorDiv(timeMillis, MILLIS_PER_MINUTE),
            seaLevelHpa = filter.seaLevelHpa,
            pressureHpa = pressure,
            state = state,
            fromWatch = fromWatch,
        )
    }

    private fun place(
        lat: Double?,
        lon: Double?,
    ): Place? =
        if (lat != null && lon != null && lat.isFinite() && lon.isFinite() && abs(lat) <= QUARTER_TURN &&
            abs(lon) <= HALF_TURN
        ) {
            Place(lat, lon)
        } else {
            null
        }

    private fun plausible(hpa: Double): Boolean =
        hpa.isFinite() && hpa >= Atmosphere.MIN_PLAUSIBLE_HPA && hpa <= Atmosphere.MAX_PLAUSIBLE_HPA

    private fun wrapDegrees(degrees: Double): Double =
        when {
            degrees > HALF_TURN -> degrees - FULL_TURN
            degrees < -HALF_TURN -> degrees + FULL_TURN
            else -> degrees
        }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
        const val SAMPLE_EVERY_MILLIS = 10_000L

        /** Meters in a degree of latitude (and of longitude at the equator), on the mean Earth radius. */
        const val METERS_PER_DEGREE = 111_195.0
        const val QUARTER_TURN = 90.0
        const val HALF_TURN = 180.0
        const val FULL_TURN = 360.0
    }
}
