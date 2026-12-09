package fr.toolmap.data.weather

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/** The alarm of the watch: inexact and allowed while the phone sleeps (spec § 7.3), one at a time. */
interface WatchAlarm {
    /**
     * Sets the alarm to go off by [elapsedMillis] at the latest (ms since the phone started), maybe a little earlier
     * (the window of an inexact alarm), in place of the one set before.
     */
    fun set(elapsedMillis: Long)

    fun cancel()
}

/** What 2 s of barometer and accelerometer said (spec § 7.3). */
data class WatchReading(
    /** The median pressure, in hPa. */
    val pressureHpa: Double,
    /** Whether the phone was carried ([fr.toolmap.core.weather.MotionTest]); `null` when it could not tell. */
    val moved: Boolean?,
)

/** The sensors of one measure of the watch. */
fun interface WatchSensors {
    /** Two seconds of barometer and accelerometer; `null` when the barometer gave nothing (logged). */
    suspend fun measure(): WatchReading?
}

/**
 * The watch with the GPS off (P41.3, `docs/specs/barometer-weather.md` § 7.3, ADR-151): while no position is listened
 * to, an inexact alarm allowed while the phone sleeps wakes it every 10 min for one measure of 2 s ([WatchSensors]),
 * given to the [weather] barometer, which writes a point, the tendency and, maybe, the alert.
 *
 * The alarm is set only while the watch is [wanted]: a barometer, the drop alert and « Mesurer aussi GPS éteint » on,
 * no continuous measurement (positions listened to: the sensor then runs anyway), and ToolMap on screen in the last
 * 48 h or one of its services at work. Otherwise it is cancelled, or not set again after it went off: an app no longer
 * opened stops waking the phone. « Mesurer aussi GPS éteint » off is the option B of the design: no alarm at all.
 *
 * The times: [clock] the wall clock (the 48 h), [elapsed] the time since the phone started (the alarm, `elapsedRealtime`).
 * [settingsShown]: whether ToolMap shows the settings that stop the watch; without them, it never runs (nothing may run
 * on the phone that the user cannot stop), and an alarm set by an earlier version is cancelled.
 */
class BarometerWatch(
    private val settings: StateFlow<AppSettings>,
    private val weather: WeatherService,
    private val barometerAvailable: Boolean,
    private val alarm: WatchAlarm,
    private val sensors: WatchSensors,
    private val store: WatchStateStore,
    private val servicesAtWork: () -> Boolean,
    private val scope: CoroutineScope,
    private val clock: () -> Long = System::currentTimeMillis,
    private val elapsed: () -> Long,
    private val settingsShown: Boolean = true,
) {
    private val lock = Any()
    private var started = false

    /**
     * Follows the settings and the continuous measurement for as long as the process lives (the start of the main
     * process): the alarm is set or cancelled as they change.
     */
    fun start() {
        synchronized(lock) {
            if (started) return
            started = true
        }
        scope.launch {
            combine(settings, weather.measuring) { s, measuring ->
                Triple(s.alerts.pressureDropEnabled, s.alerts.pressureWatchWithoutGps, measuring)
            }.distinctUntilChanged()
                .collect { catchReported("weather.watch.update") { update(force = false) } }
        }
    }

    /** ToolMap came on screen: the 48 h start again. */
    fun onAppOpened() {
        val now = clock()
        scope.launch {
            catchReported("weather.watch.open") {
                synchronized(lock) { store.write(store.read().copy(lastOpenedMillis = now)) }
                update(force = false)
            }
        }
    }

    /** The phone started again, or ToolMap was updated: Android forgot the alarm. [done] once set (or not). */
    fun onBoot(done: () -> Unit) {
        scope.launch {
            try {
                catchReported("weather.watch.boot") { update(force = true) }
            } finally {
                done()
            }
        }
    }

    /**
     * The alarm went off: one measure if the watch is still wanted, the next alarm set before it (a measure that fails
     * must not end the watch). [done] once finished, at most [ALARM_BUDGET_MILLIS] later. Here and in the other entries,
     * a failure the code did not expect is reported and ends this measure only: never the process woken for it.
     */
    fun onAlarm(done: () -> Unit) {
        scope.launch {
            try {
                withTimeout(ALARM_BUDGET_MILLIS) { catchReported("weather.watch.measure") { measure() } }
            } catch (e: TimeoutCancellationException) {
                Problems.expected("weather.watch.timeout", e)
            } finally {
                done()
            }
        }
    }

    /** Whether the watch should measure now (see the class). */
    fun wanted(): Boolean {
        val alerts = settings.value.alerts
        if (!settingsShown || !barometerAvailable) return false
        if (!alerts.pressureDropEnabled || !alerts.pressureWatchWithoutGps) return false
        if (weather.measuring.value) return false
        if (servicesAtWork()) return true
        val opened = synchronized(lock) { store.read().lastOpenedMillis } ?: return false
        // A clock set back counts as a recent opening.
        return clock() - opened <= IDLE_LIMIT_MILLIS
    }

    private suspend fun measure() {
        // This alarm is spent.
        synchronized(lock) { store.write(store.read().copy(nextAlarmElapsedMillis = null)) }
        if (!wanted()) {
            disarm()
            return
        }
        arm(force = true)
        val reading = sensors.measure() ?: return
        weather.onWatchMeasure(reading.pressureHpa, reading.moved, clock())
    }

    private fun update(force: Boolean) {
        if (wanted()) arm(force) else disarm()
    }

    /**
     * Sets the alarm to go off within 10 min, unless one is already due within that time ([force]: whatever is
     * recorded). What is recorded is the latest time the alarm goes off.
     */
    private fun arm(force: Boolean) {
        synchronized(lock) {
            val now = elapsed()
            val next = store.read().nextAlarmElapsedMillis
            if (!force && next != null && next > now && next <= now + INTERVAL_MILLIS) return
            val at = now + INTERVAL_MILLIS
            alarm.set(at)
            store.write(store.read().copy(nextAlarmElapsedMillis = at))
        }
    }

    private fun disarm() {
        synchronized(lock) {
            alarm.cancel()
            store.write(store.read().copy(nextAlarmElapsedMillis = null))
        }
    }

    companion object {
        /** A measure every 10 min (spec § 7.3): Android allows one alarm every 9 min at most while the phone sleeps. */
        const val INTERVAL_MILLIS = 10 * 60_000L

        /** ToolMap not opened for 48 h, and none of its services at work: the watch stops (Q1 A). */
        const val IDLE_LIMIT_MILLIS = 48 * 3_600_000L

        /** Android gives a receiver 10 s: the measure (2 s) and the files must be done before. */
        const val ALARM_BUDGET_MILLIS = 9_000L
    }
}
