package fr.toolmap.weather

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import android.os.PowerManager
import android.os.SystemClock
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.weather.MotionTest
import fr.toolmap.core.weather.PressureTendency
import fr.toolmap.data.weather.WatchReading
import fr.toolmap.data.weather.WatchSensors
import kotlinx.coroutines.delay

/** The barometer gave nothing during a measure of the watch. */
class WatchSensorException(
    message: String,
) : Exception(message)

/**
 * One measure of the watch (P41.3, spec § 7.3): the barometer (≈ 25 readings a second) and the accelerometer (≈ 50)
 * on for 2 s, the first 0.3 s left out (the sensors settle); the median pressure, and whether the phone was carried
 * ([MotionTest]). The phone is kept awake meanwhile (a partial wake lock of 10 s at most).
 */
class AndroidWatchSensors(
    private val context: Context,
) : WatchSensors {
    override suspend fun measure(): WatchReading? {
        val manager = context.getSystemService(SensorManager::class.java)
        val barometer = manager?.getDefaultSensor(Sensor.TYPE_PRESSURE) ?: return null
        val accelerometer = manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val pressures = ArrayList<Double>()
        val motion = MotionTest()
        val lock = Any()
        val start = SystemClock.elapsedRealtime()
        val listener =
            object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (SystemClock.elapsedRealtime() - start < SETTLE_MILLIS) return
                    synchronized(lock) {
                        when (event.sensor.type) {
                            Sensor.TYPE_PRESSURE -> {
                                pressures.add(event.values[0].toDouble())
                            }

                            Sensor.TYPE_ACCELEROMETER -> {
                                motion.add(
                                    event.values[0].toDouble(),
                                    event.values[1].toDouble(),
                                    event.values[2].toDouble(),
                                )
                            }
                        }
                    }
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int,
                ) = Unit
            }
        val wake =
            context
                .getSystemService(PowerManager::class.java)
                ?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_TAG)
                ?.apply { acquire(WAKE_TIMEOUT_MILLIS) }
        val thread = HandlerThread("barometer-watch").apply { start() }
        try {
            val handler = Handler(thread.looper)
            if (!manager.registerListener(listener, barometer, PRESSURE_PERIOD_MICROS, handler)) {
                Problems.expected("weather.watch.sensor", WatchSensorException("barometer refused"))
                return null
            }
            if (accelerometer != null) manager.registerListener(listener, accelerometer, MOTION_PERIOD_MICROS, handler)
            delay(MEASURE_MILLIS)
        } finally {
            manager.unregisterListener(listener)
            thread.quitSafely()
            wake?.let { if (it.isHeld) it.release() }
        }
        val (median, moved, count) =
            synchronized(lock) {
                Triple(PressureTendency.median(pressures), motion.moved, pressures.size)
            }
        if (median == null) {
            Problems.expected("weather.watch.sensor", WatchSensorException("no reading in 2 s"), "readings" to count)
            return null
        }
        return WatchReading(median, moved)
    }

    private companion object {
        const val MEASURE_MILLIS = 2_000L
        const val SETTLE_MILLIS = 300L
        const val PRESSURE_PERIOD_MICROS = 40_000
        const val MOTION_PERIOD_MICROS = 20_000
        const val WAKE_TIMEOUT_MILLIS = 10_000L
        const val WAKE_TAG = "ToolMap:barometer-watch"
    }
}
