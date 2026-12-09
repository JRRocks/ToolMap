package fr.toolmap.data.weather

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.record.Fix
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.weather.PressurePoint
import fr.toolmap.core.weather.PressureTendency
import fr.toolmap.core.weather.WeatherConfig
import fr.toolmap.core.weather.WeatherMonitor
import fr.toolmap.core.weather.WeatherUpdate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.onFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * What the altitude service gives the weather barometer while positions are listened to (P41.3,
 * `docs/specs/barometer-weather.md` § 7.2): the same readings, the same positions and the same answers of the elevation
 * model as the altitude's own filter. The times are the wall clock's, in milliseconds.
 */
interface WeatherFeed {
    /**
     * The sensor starts at [timeMillis]: readings and positions follow, until [onStop]. Positions are listened to again
     * from then (the map shown again, the screen on): the first one says whether the phone moved meanwhile (spec § 4.3).
     */
    fun onStart(timeMillis: Long)

    /** The sensor stops (no position listened to any more): Android may end the process soon after. */
    fun onStop()

    /** A reading of the barometer, in hPa. */
    fun onPressure(
        hpa: Double,
        timeMillis: Long,
    )

    /** A position with the receiver's own altitude (above the sea level once the geoid applied), never the barometer's. */
    fun onFix(
        fix: Fix,
        timeMillis: Long,
    )

    /** The altitude of the elevation model at a precise position, in meters. */
    fun onTerrain(
        altitudeMeters: Double,
        timeMillis: Long,
    )
}

/** A drop alert of the barometer (spec § 6.3): the sea-level pressure fell by [changeHpa] (negative) in 3 h. */
data class PressureDrop(
    val changeHpa: Double,
    /** The sea-level pressure at that point, in hPa (the median of the last 15 min if the point has none). */
    val seaLevelHpa: Double,
    /** When, in minutes since 1970-01-01 UTC. */
    val minute: Long,
)

/** Shows a drop alert: the notification and the banner (P41.3.6). Called by the service's coroutine. */
fun interface PressureDropListener {
    fun onPressureDrop(drop: PressureDrop)

    companion object {
        /** Nothing shown. */
        val NONE = PressureDropListener { }
    }
}

/** What the screens can show of the weather barometer (P41.3.5). */
data class WeatherStatus(
    /** Whether the files have been read. */
    val loaded: Boolean = false,
    /** The history, oldest first: 72 h at most. */
    val points: List<PressurePoint> = emptyList(),
    /** The sea-level pressure of the weather filter when the last point was made, in hPa, once calibrated. */
    val seaLevelHpa: Double? = null,
    /** The minute of the last drop alert (the bell of the curve), `null` before any. */
    val lastAlertMinute: Long? = null,
    /** Whether the next drop may alert (spec § 6.3): what the testing tools tell (P41.3.7). */
    val alertArmed: Boolean = true,
)

/**
 * The weather barometer of the app (P41.3, `docs/specs/barometer-weather.md` § 5 to § 7): a [WeatherMonitor] fed by
 * the altitude service while positions are listened to ([WeatherFeed], continuous measurement) and by the watch while
 * the GPS is off ([onWatchMeasure]). Each new point is appended to `history.bin` and the state written to `state.json`,
 * so that a process ended by Android starts again where it was; a drop alert goes to [listener], once per episode.
 *
 * The callers' threads only queue their events: one coroutine of [scope] takes them in their order, reads the files at
 * the first one and writes them.
 */
class WeatherService(
    private val settings: StateFlow<AppSettings>,
    private val history: PressureHistoryStore,
    private val state: WeatherStateStore,
    scope: CoroutineScope,
    private val listener: PressureDropListener = PressureDropListener.NONE,
    private val config: WeatherConfig = WeatherConfig(),
) : WeatherFeed {
    private sealed interface Event {
        data object Load : Event

        data object Save : Event

        class Start(
            val millis: Long,
        ) : Event

        class Pressure(
            val hpa: Double,
            val millis: Long,
        ) : Event

        class Position(
            val fix: Fix,
            val millis: Long,
        ) : Event

        class Terrain(
            val meters: Double,
            val millis: Long,
        ) : Event

        class Watch(
            val hpa: Double,
            val moved: Boolean?,
            val millis: Long,
            val done: CompletableDeferred<WeatherUpdate?>,
        ) : Event

        class Replace(
            val points: List<PressurePoint>,
            val then: PressurePoint?,
            val alertArmed: Boolean?,
            val lastAlertMinute: Long?,
            val done: CompletableDeferred<WeatherUpdate?>,
        ) : Event
    }

    private val events = Channel<Event>(Channel.UNLIMITED)
    private var monitor: WeatherMonitor? = null
    private val published = MutableStateFlow(WeatherStatus())
    private val sensorOn = MutableStateFlow(false)

    val status: StateFlow<WeatherStatus> = published.asStateFlow()

    /** Whether the sensor feeds the barometer now (continuous measurement): the watch has nothing to do meanwhile. */
    val measuring: StateFlow<Boolean> = sensorOn.asStateFlow()

    init {
        scope.launch {
            for (event in events) {
                catchReported("weather.event") { handle(event) }
                // A measure of the watch, or the testing tools, wait for their answer: never leave them waiting, even
                // after a bug.
                if (event is Event.Watch) event.done.complete(null)
                if (event is Event.Replace) event.done.complete(null)
            }
        }
    }

    override fun onStart(timeMillis: Long) {
        sensorOn.value = true
        queue(Event.Start(timeMillis))
    }

    /** Writes the state at once: the watch, in a process started again later, goes on from the last reading. */
    override fun onStop() {
        sensorOn.value = false
        queue(Event.Save)
    }

    override fun onPressure(
        hpa: Double,
        timeMillis: Long,
    ) = queue(Event.Pressure(hpa, timeMillis))

    override fun onFix(
        fix: Fix,
        timeMillis: Long,
    ) = queue(Event.Position(fix, timeMillis))

    override fun onTerrain(
        altitudeMeters: Double,
        timeMillis: Long,
    ) = queue(Event.Terrain(altitudeMeters, timeMillis))

    /** Reads the files if not done yet, so that [status] shows the history without waiting for a measure. */
    fun load() = queue(Event.Load)

    /**
     * A measure of the watch, GPS off (spec § 7.3): the median pressure of 2 s, and whether the accelerometer saw the
     * phone carried ([moved], `null` when it could not tell). Taken after the events queued before it; returns once the
     * point and the state are written, with what the measure brought (`null`: no point, or a failure, logged).
     */
    suspend fun onWatchMeasure(
        hpa: Double,
        moved: Boolean?,
        timeMillis: Long,
    ): WeatherUpdate? {
        val done = CompletableDeferred<WeatherUpdate?>()
        queue(Event.Watch(hpa, moved, timeMillis, done))
        return done.await()
    }

    /**
     * The testing tools only (P41.3.7, `BuildConfig.DEV_TOOLS`, `docs/specs/barometer-weather.md` § 11.2): the
     * history becomes [points] (file and screens), then [then], if given, is taken as a new point would be: tendency,
     * alert, notification. [alertArmed], when given, sets the state of the alert first, with [lastAlertMinute] (the
     * bell of the curve). Returns what [then] brought; `null` without it, or when it is not later than [points].
     */
    suspend fun replaceHistory(
        points: List<PressurePoint>,
        then: PressurePoint? = null,
        alertArmed: Boolean? = null,
        lastAlertMinute: Long? = null,
    ): WeatherUpdate? {
        val done = CompletableDeferred<WeatherUpdate?>()
        queue(Event.Replace(points, then, alertArmed, lastAlertMinute, done))
        return done.await()
    }

    private fun queue(event: Event) {
        // Unlimited and never closed: a failure here would be a bug.
        events.trySend(event).onFailure { Problems.report("weather.queue", it ?: IllegalStateException("closed")) }
    }

    private fun handle(event: Event) {
        if (event == Event.Save) {
            this.monitor?.let { state.save(it.snapshot()) }
            return
        }
        val monitor = monitor ?: open()
        val threshold = settings.value.alerts.let { if (it.pressureDropEnabled) it.pressureDropHpa else null }
        if (event is Event.Replace) {
            event.done.complete(replace(event, monitor, threshold))
            return
        }
        val update =
            when (event) {
                Event.Load, Event.Save, is Event.Replace -> {
                    null
                }

                is Event.Start -> {
                    monitor.onListening(event.millis)
                    null
                }

                is Event.Pressure -> {
                    monitor.onPressure(event.hpa, event.millis, threshold)
                }

                is Event.Position -> {
                    monitor.onFix(event.fix, event.millis, threshold)
                }

                is Event.Terrain -> {
                    monitor.onTerrain(event.meters, event.millis)
                    null
                }

                is Event.Watch -> {
                    monitor.onWatchMeasure(event.hpa, event.moved, event.millis, threshold)
                }
            }
        if (update != null) {
            history.write(monitor.points)
            // Written before the alert is shown: a process that ends meanwhile does not alert twice.
            state.save(monitor.snapshot())
            publish(monitor)
            if (update.alert) alert(update, monitor.points)
        } else if (event is Event.Watch) {
            // A measure of the watch moves the filter even without a point: the next one starts from here.
            state.save(monitor.snapshot())
        }
        if (event is Event.Watch) event.done.complete(update)
    }

    private fun alert(
        update: WeatherUpdate,
        points: List<PressurePoint>,
    ) {
        val minute = update.point.minute
        val change = update.tendency?.changeHpa
        // A tendency has sea-level pressures in its last 15 minutes: the level is known whenever the change is.
        val level = update.point.seaLevelHpa ?: PressureTendency.level(points, minute)
        if (change == null || level == null) {
            Problems.unexpected("weather.alert", "alert without a tendency or a level", "minute" to minute)
            return
        }
        listener.onPressureDrop(PressureDrop(change, level, minute))
    }

    /** [replaceHistory]: a new monitor on the points, the state of the barometer kept, the files written whole. */
    private fun replace(
        event: Event.Replace,
        current: WeatherMonitor,
        threshold: Double?,
    ): WeatherUpdate? {
        val kept = current.snapshot()
        val snapshot =
            event.alertArmed?.let { armed -> kept.copy(alertArmed = armed, lastAlertMinute = event.lastAlertMinute) }
                ?: kept
        val replaced = WeatherMonitor(config, snapshot, event.points)
        monitor = replaced
        val update = event.then?.let { replaced.onPoint(it, threshold) }
        history.replace(replaced.points)
        state.save(replaced.snapshot())
        publish(replaced)
        if (update?.alert == true) alert(update, replaced.points)
        return update
    }

    /** Reads the files: the state of the last measure and the history. */
    private fun open(): WeatherMonitor {
        val opened = WeatherMonitor(config, state.load(), history.load())
        monitor = opened
        publish(opened)
        return opened
    }

    private fun publish(monitor: WeatherMonitor) {
        published.value =
            WeatherStatus(
                loaded = true,
                points = monitor.points.toList(),
                seaLevelHpa = monitor.seaLevelHpa,
                lastAlertMinute = monitor.lastAlertMinute,
                alertArmed = monitor.alertArmed,
            )
    }
}
