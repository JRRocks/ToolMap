package fr.toolmap.core.weather

import kotlin.math.sqrt

/**
 * Whether the phone was carried during a measure of the watch, GPS off (P41.3, `docs/specs/barometer-weather.md`
 * § 4.3): the standard deviation of the norm of the acceleration (gravity included, `TYPE_ACCELEROMETER`) over the
 * 2 seconds of the measure. On a table or in a tent it stays near the sensor noise (a few hundredths of m/s²); in a
 * pocket or a bag, a walk shakes it by a few m/s². The threshold (about 0.3 m/s²) is to be set on a real phone (P41.3.8).
 * The accelerometer needs no permission: Android asks one (« Activité physique ») only for the step counter.
 *
 * Readings are added one by one as the sensor gives them (Welford's running variance: nothing kept). Not thread-safe.
 */
class MotionTest(
    private val thresholdMps2: Double = DEFAULT_THRESHOLD_MPS2,
) {
    private var count = 0
    private var mean = 0.0
    private var squares = 0.0

    /** One reading of the accelerometer, in m/s² on each axis. */
    fun add(
        x: Double,
        y: Double,
        z: Double,
    ) {
        val norm = sqrt(x * x + y * y + z * z)
        if (!norm.isFinite()) return
        count++
        val delta = norm - mean
        mean += delta / count
        squares += delta * (norm - mean)
    }

    /** How many readings were added. */
    val samples: Int get() = count

    /** The standard deviation of the norm, in m/s²; `null` with fewer than [MIN_SAMPLES] readings. */
    val deviationMps2: Double? get() = if (count < MIN_SAMPLES) null else sqrt(squares / (count - 1))

    /** Whether the phone was carried; `null` when the readings are too few to tell. */
    val moved: Boolean? get() = deviationMps2?.let { it > thresholdMps2 }

    companion object {
        /** About 0.3 m/s² (spec § 4.3), to be checked in a pocket, a bag, a tent, on a table and in a car. */
        const val DEFAULT_THRESHOLD_MPS2 = 0.3

        /** At 50 readings a second, 1.7 s give 85: fewer than this means the sensor hardly answered. */
        const val MIN_SAMPLES = 20
    }
}
