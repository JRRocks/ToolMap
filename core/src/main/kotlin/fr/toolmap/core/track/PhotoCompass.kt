package fr.toolmap.core.track

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The direction a photo looks to, from the phone's rotation (`docs/specs/waypoint-photos.md` § 5, « Direction de la
 * photo »): the axis of the back camera when the phone is held upright, the top of the screen when it lies flat
 * (tilted by less than 45°). What `SensorManager.remapCoordinateSystem(AXIS_X, AXIS_Z)` and `getOrientation` give,
 * written as plain vector maths so it can be tested on the JVM.
 */
object PhotoCompass {
    /** Half a second of headings, averaged (§ 5). */
    const val WINDOW_MILLIS = 500L

    /** Below this tilt from the horizontal (cosine of 45°), the phone counts as lying flat. */
    private const val FLAT_COS = 0.7071067811865476

    /** A camera axis this close to vertical gives no azimuth. */
    private const val MIN_HORIZONTAL = 1e-6

    /**
     * The azimuth in degrees, clockwise from the north of [rotation] (magnetic for the rotation-vector sensor), of the
     * direction the photo looks to. [rotation] is the 3 × 3 row-major matrix of `SensorManager.getRotationMatrix*`:
     * device coordinates (x to the right of the screen, y to its top, z out of the screen) to world coordinates
     * (east, north, up). [screenRotation] is the display rotation in quarter turns (`Surface.ROTATION_*`), used only
     * when the phone lies flat. `null` for a matrix of the wrong size or an axis pointing straight up or down.
     */
    fun azimuth(
        rotation: FloatArray,
        screenRotation: Int = 0,
    ): Double? {
        if (rotation.size < 9) return null
        // The world coordinates of a device axis are the matching column of the matrix.
        val zUp = rotation[8].toDouble()
        val (east, north) =
            if (abs(zUp) > FLAT_COS) {
                // Flat: the top of the screen as the user sees it.
                when (Math.floorMod(screenRotation, 4)) {
                    0 -> rotation[1].toDouble() to rotation[4].toDouble()
                    1 -> rotation[0].toDouble() to rotation[3].toDouble()
                    2 -> -rotation[1].toDouble() to -rotation[4].toDouble()
                    else -> -rotation[0].toDouble() to -rotation[3].toDouble()
                }
            } else {
                // Upright: the back camera looks along −z.
                -rotation[2].toDouble() to -rotation[5].toDouble()
            }
        if (hypot(east, north) < MIN_HORIZONTAL) return null
        return PhotoExif.normalized(Math.toDegrees(atan2(east, north)))
    }

    /** The circular mean of [degrees] (350° and 10° give 0°); `null` when empty or when they cancel out. */
    fun circularMean(degrees: Collection<Double>): Double? {
        if (degrees.isEmpty()) return null
        var x = 0.0
        var y = 0.0
        for (d in degrees) {
            val r = Math.toRadians(d)
            x += cos(r)
            y += sin(r)
        }
        if (sqrt(x * x + y * y) < MIN_HORIZONTAL * degrees.size) return null
        return PhotoExif.normalized(Math.toDegrees(atan2(y, x)))
    }

    /**
     * The headings of the last [WINDOW_MILLIS], and their [circular mean][circularMean]: what the cone of « Direction
     * de la photo » shows.
     */
    class Window(
        private val spanMillis: Long = WINDOW_MILLIS,
    ) {
        private val times = ArrayDeque<Long>()
        private val values = ArrayDeque<Double>()

        fun add(
            timeMillis: Long,
            degrees: Double,
        ): Double? {
            times.addLast(timeMillis)
            values.addLast(degrees)
            while (times.isNotEmpty() && timeMillis - times.first() > spanMillis) {
                times.removeFirst()
                values.removeFirst()
            }
            return circularMean(values)
        }

        fun clear() {
            times.clear()
            values.clear()
        }
    }
}
