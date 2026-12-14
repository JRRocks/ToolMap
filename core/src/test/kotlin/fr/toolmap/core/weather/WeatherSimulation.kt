package fr.toolmap.core.weather

import fr.toolmap.core.altitude.Atmosphere
import fr.toolmap.core.record.Fix
import java.util.Random
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * A port of `tools/baro-sim/sim.py`, the simulation of the design (P41.3): the truth (weather, routes, sensor, errors
 * of the GPS and of the elevation model) and three of its cases, played through [WeatherMonitor] as `WeatherService`
 * will (spec § 6.4, § 11.1). The draws are [Random]'s with fixed seeds: not the numbers of the Python script, numbers
 * of the same kind.
 */
internal object WeatherSimulation {
    /** 2026-07-01 08:00 UTC: every case starts at 8 h in the morning, as in the script. */
    const val START_MILLIS = 1_782_892_800_000L
    const val START_HOUR = 8.0
    private const val TRUTH_STEP_SECONDS = 300
    private const val LAT0 = 45.0
    private const val LON0 = 6.5
    private const val METERS_PER_DEGREE = 111_195.0

    class Front(
        val startHour: Double,
        val rateHpaPerHour: Double,
        val durationHours: Double,
    )

    /** A run: the points and alerts of the monitor, and the true sea-level pressure every 5 minutes. */
    class Run(
        val points: List<PressurePoint>,
        val alertMinutes: List<Long>,
        val truth: List<PressurePoint>,
    )

    /**
     * The sea-level pressure, second by second: 1015 hPa, a semidiurnal tide (0.5 hPa, highest at 10 h and 22 h), a
     * slow wander (Ornstein-Uhlenbeck, 1 hPa, 12 h) and fronts.
     */
    class Weather(
        rng: Random,
        hours: Double,
        private val fronts: List<Front>,
    ) {
        private val wander = DoubleArray((hours * 3600).toInt() / 60 + 2)

        init {
            val a = exp(-60.0 / (12 * 3600.0))
            for (i in 1 until wander.size) wander[i] = a * wander[i - 1] + sqrt(1 - a * a) * rng.nextGaussian()
        }

        fun seaLevelHpa(second: Int): Double {
            val hour = second / 3600.0
            val tide = 0.5 * cos(2 * PI * (hour + START_HOUR - 10.0) / 12.0)
            val i = (second / 60).coerceAtMost(wander.size - 2)
            val slow = wander[i] + (wander[i + 1] - wander[i]) * (second - i * 60) / 60.0
            var front = 0.0
            for (f in fronts) front -= (hour - f.startHour).coerceIn(0.0, f.durationHours) * f.rateHpaPerHour
            return 1015.0 + tide + slow + front
        }
    }

    fun stationHpa(
        seaLevelHpa: Double,
        altitudeMeters: Double,
    ): Double = seaLevelHpa / Atmosphere.seaLevelHpa(1.0, altitudeMeters)

    /** One reading: the true pressure, a white noise of 0.02 hPa and the slow offset of the sensor's temperature. */
    fun sensor(
        rng: Random,
        trueHpa: Double,
        driftHpa: Double = 0.0,
    ): Double = trueHpa + 0.02 * rng.nextGaussian() + driftHpa

    /** The median of 10 readings: a measure of the watch. */
    fun burst(
        rng: Random,
        trueHpa: Double,
        driftHpa: Double = 0.0,
    ): Double = PressureTendency.median(List(10) { sensor(rng, trueHpa, driftHpa) })!!

    /** The error of the GPS altitude, every second: correlated over 3 minutes. */
    fun gpsAltitudeError(
        rng: Random,
        seconds: Int,
        sigma: Double = 8.0,
        tau: Double = 180.0,
    ): DoubleArray {
        val a = exp(-1.0 / tau)
        val e = DoubleArray(seconds)
        e[0] = sigma * rng.nextGaussian()
        for (i in 1 until seconds) e[i] = a * e[i - 1] + sigma * sqrt(1 - a * a) * rng.nextGaussian()
        return e
    }

    /** The error of the elevation model along the path: correlated over 200 m. */
    class DemError(
        rng: Random,
        lengthMeters: Double,
        sigma: Double,
        corrMeters: Double = 200.0,
        private val step: Double = 10.0,
    ) {
        private val e = DoubleArray((lengthMeters / step).toInt() + 2)

        init {
            val a = exp(-step / corrMeters)
            e[0] = sigma * rng.nextGaussian()
            for (i in 1 until e.size) e[i] = a * e[i - 1] + sigma * sqrt(1 - a * a) * rng.nextGaussian()
        }

        fun at(x: Double): Double {
            val u = (x / step).coerceIn(0.0, e.size - 1.0)
            val i = u.toInt().coerceAtMost(e.size - 2)
            return e[i] + (e[i + 1] - e[i]) * (u - i)
        }
    }

    /** The shared lookup of the elevation model: every 5 minutes or 500 m (`AltitudeService.maybeLookUpTerrain`). */
    private class TerrainLookup {
        private var lastMillis: Long? = null
        private var lastX = 0.0

        fun due(
            millis: Long,
            x: Double,
        ): Boolean {
            val last = lastMillis
            if (last != null && millis - last < 300_000L && kotlin.math.abs(x - lastX) < 500.0) return false
            lastMillis = millis
            lastX = x
            return true
        }
    }

    private class Recorder(
        val monitor: WeatherMonitor = WeatherMonitor(),
        val thresholdHpa: Double = 3.0,
    ) {
        val alerts = ArrayList<Long>()
        val truth = ArrayList<PressurePoint>()

        fun take(update: WeatherUpdate?) {
            if (update?.alert == true) alerts += update.point.minute
        }

        fun truth(
            second: Int,
            seaLevelHpa: Double,
        ) {
            if (second % TRUTH_STEP_SECONDS == 0) {
                truth += PressurePoint(minuteOf(second), seaLevelHpa, null, WeatherState.REST)
            }
        }

        fun run() = Run(monitor.points.toList(), alerts, truth)
    }

    fun millisOf(second: Int): Long = START_MILLIS + second * 1000L

    fun minuteOf(second: Int): Long = millisOf(second) / 60_000L

    private fun fix(
        x: Double,
        ele: Double,
        millis: Long,
    ) = Fix(
        lat = LAT0 + x / METERS_PER_DEGREE,
        lon = LON0,
        ele = ele,
        timeMillis = millis,
        accuracyMeters = 6.0,
        verticalAccuracyMeters = 8.0,
        eleIsMsl = true,
    )

    /**
     * Case A: arrival at a bivouac at 2300 m with the position on for 30 minutes, then the position off all night,
     * the watch measuring every [everySeconds]; a front of [rateHpaPerHour] for [durationHours] at [frontStartHour]
     * (20: 4 h in the morning). The phone cools down in the tent: up to 0.12 hPa of offset.
     */
    fun bivouac(
        seed: Long,
        rateHpaPerHour: Double,
        durationHours: Double = 4.0,
        frontStartHour: Double = 20.0,
        hours: Double = 36.0,
        everySeconds: Int = 600,
    ): Run {
        val rng = Random(seed)
        val fronts =
            if (rateHpaPerHour >
                0
            ) {
                listOf(Front(frontStartHour, rateHpaPerHour, durationHours))
            } else {
                emptyList()
            }
        val weather = Weather(rng, hours, fronts)
        val ground = 2300.0
        val dem = ground + 10.0 * rng.nextGaussian()
        val gpsError = gpsAltitudeError(rng, 1800)
        val recorder = Recorder()
        val terrain = TerrainLookup()
        val threshold = recorder.thresholdHpa
        for (second in 0..(hours * 3600).toInt()) {
            val hour = second / 3600.0
            val drift = 0.12 * ((hour - 3.0) / 4.0).coerceIn(0.0, 1.0)
            val p0 = weather.seaLevelHpa(second)
            val t = millisOf(second)
            val trueHpa = stationHpa(p0, ground + 1.0)
            if (second < 1800) {
                if (second % 2 == 0) {
                    recorder.take(recorder.monitor.onPressure(sensor(rng, trueHpa, drift), t, threshold))
                    val x = 3.0 * rng.nextGaussian()
                    if (terrain.due(t, x)) recorder.monitor.onTerrain(dem, t)
                    recorder.take(recorder.monitor.onFix(fix(x, ground + 1.0 + gpsError[second], t), t, threshold))
                }
            } else if (second % everySeconds == 0) {
                recorder.take(recorder.monitor.onWatchMeasure(burst(rng, trueHpa, drift), false, t, threshold))
            }
            recorder.truth(second, p0)
        }
        return recorder.run()
    }

    /**
     * Case B: a recorded hike (a position every 2 s): 1200 m up in 4 h, 30 min at the top, down in 3 h 30, a 10-minute
     * break at the end of every hour; then the hut, the position still on.
     */
    fun hike(
        seed: Long,
        fronts: List<Front>,
        demSigma: Double = 10.0,
        gpsSigma: Double = 8.0,
        hours: Double = 10.0,
    ): Run {
        val rng = Random(seed)
        val weather = Weather(rng, hours, fronts)
        val dem = DemError(rng, 30_000.0, demSigma)
        val n = (hours * 3600).toInt() + 1
        val gpsError = gpsAltitudeError(rng, n, sigma = gpsSigma)
        val recorder = Recorder()
        val terrain = TerrainLookup()
        val threshold = recorder.thresholdHpa
        for (second in 0 until n step 2) {
            val (ground, x) = hikeAt(second.toDouble())
            val h = ground + 1.0
            val p0 = weather.seaLevelHpa(second)
            val t = millisOf(second)
            recorder.take(recorder.monitor.onPressure(sensor(rng, stationHpa(p0, h)), t, threshold))
            val gx = x + 4.0 * rng.nextGaussian()
            val demEle = ground + dem.at(gx) + 2.0 * rng.nextGaussian()
            if (terrain.due(t, gx)) recorder.monitor.onTerrain(demEle, t)
            recorder.take(recorder.monitor.onFix(fix(gx, h + gpsError[second], t), t, threshold))
            recorder.truth(second, p0)
        }
        return recorder.run()
    }

    /** The ground altitude and the distance along the path at [second] of the hike of case B. */
    private fun hikeAt(second: Double): Pair<Double, Double> {
        val hoursUp = 4.0
        val gain = 1200.0
        val top = 0.5
        val hoursDown = 3.5
        val start = 1100.0
        val hours = second.toInt() / 3600
        val walked = (hours * 3000.0 + minOf(second - hours * 3600.0, 3000.0)) / 3600.0
        return when {
            walked < hoursUp -> {
                Pair(start + gain * walked / hoursUp, 3000.0 * walked)
            }

            walked < hoursUp + top -> {
                Pair(start + gain, 3000.0 * hoursUp)
            }

            walked < hoursUp + top + hoursDown -> {
                val phase = (walked - hoursUp - top) / hoursDown
                Pair(start + gain * (1 - phase), 3000.0 * hoursUp + 3400.0 * (walked - hoursUp - top))
            }

            else -> {
                Pair(start, 3000.0 * hoursUp + 3400.0 * hoursDown)
            }
        }
    }

    /**
     * Case D: calibrated at a car park (position on for 10 minutes), then a walk with the position off, the phone in a
     * pocket and the watch measuring every 10 minutes: [climbMeters] up in [climbHours], then a hut, position still off.
     * The motion is seen ([WeatherBarometer.onWatchMeasure] is told whether the phone moved since the measure before).
     */
    fun blindWalk(
        seed: Long,
        climbMeters: Double,
        climbHours: Double,
        hours: Double = 12.0,
    ): Run {
        val rng = Random(seed)
        val weather = Weather(rng, hours, emptyList())
        val start = 1000.0
        val gpsError = gpsAltitudeError(rng, 600)
        val recorder = Recorder()
        val terrain = TerrainLookup()
        val threshold = recorder.thresholdHpa
        var moved = false
        for (second in 0..(hours * 3600).toInt()) {
            val hour = second / 3600.0
            val (h, moving) =
                when {
                    hour < 1.0 / 6 -> Pair(start, false)
                    hour < 1.0 / 6 + climbHours -> Pair(start + climbMeters * (hour - 1.0 / 6) / climbHours, true)
                    else -> Pair(start + climbMeters, false)
                }
            moved = moved || moving
            val p0 = weather.seaLevelHpa(second)
            val t = millisOf(second)
            val trueHpa = stationHpa(p0, h + 1.0)
            if (second < 600) {
                if (second % 2 == 0) {
                    recorder.take(recorder.monitor.onPressure(sensor(rng, trueHpa), t, threshold))
                    val x = 3.0 * rng.nextGaussian()
                    val demEle = start + 8.0 * rng.nextGaussian()
                    if (terrain.due(t, x)) recorder.monitor.onTerrain(demEle, t)
                    recorder.take(recorder.monitor.onFix(fix(x, h + 1.0 + gpsError[second], t), t, threshold))
                }
            } else if (second % 600 == 0) {
                recorder.take(recorder.monitor.onWatchMeasure(burst(rng, trueHpa), moved, t, threshold))
                moved = false
            }
            recorder.truth(second, p0)
        }
        return recorder.run()
    }

    /** False alerts, drops seen (with their delay after a perfect barometer) and drops missed, as the script counts. */
    class Score(
        val falseAlerts: Int,
        val detections: Int,
        val misses: Int,
        val delaysMinutes: List<Long>,
    )

    /**
     * A false alert: the true drop at that time was smaller than the threshold minus [toleranceHpa]. A drop seen: an
     * alert of the perfect barometer (the true pressure every 5 minutes, plain rule) with an alert of the monitor in
     * the hour before or the 4 hours after.
     */
    fun score(
        runs: List<Run>,
        thresholdHpa: Double = 3.0,
        toleranceHpa: Double = 1.0,
    ): Score {
        var falseAlerts = 0
        var detections = 0
        var misses = 0
        val delays = ArrayList<Long>()
        for (run in runs) {
            for (minute in run.alertMinutes) {
                val grid = run.truth.lastOrNull { it.minute <= minute }?.minute ?: continue
                val trueChange = PressureTendency.change(run.truth, grid)
                if (trueChange != null && trueChange > -(thresholdHpa - toleranceHpa)) falseAlerts++
            }
            for (ideal in idealAlerts(run.truth, thresholdHpa)) {
                val match = run.alertMinutes.firstOrNull { it in (ideal - 60)..(ideal + 240) }
                if (match != null) {
                    detections++
                    delays += match - ideal
                } else {
                    misses++
                }
            }
        }
        return Score(falseAlerts, detections, misses, delays)
    }

    private fun idealAlerts(
        truth: List<PressurePoint>,
        thresholdHpa: Double,
    ): List<Long> {
        val alert = DropAlert()
        return truth.mapNotNull { p ->
            p.minute.takeIf { alert.onTendency(PressureTendency.change(truth, p.minute), p.minute, thresholdHpa) }
        }
    }
}
