package fr.toolmap.photos

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.SystemClock
import android.view.Surface
import android.view.WindowManager
import fr.toolmap.core.track.PhotoCompass
import fr.toolmap.core.track.PhotoExif
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs

/**
 * What the cone of « Direction de la photo » follows (`docs/specs/waypoint-photos.md` § 5): the true bearing of the
 * back camera (of the top of the screen when the phone lies flat), averaged over the last half second, and whether the
 * compass needs calibrating.
 */
data class PhotoHeading(
    val bearingDeg: Double,
    val rough: Boolean,
)

class PhotoHeadingSensor(
    private val context: Context,
) {
    private val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    /**
     * The headings while collected; [declinationDeg] turns the magnetic azimuth into a true one. Emits nothing on a
     * phone without a rotation sensor.
     */
    fun headings(declinationDeg: Double): Flow<PhotoHeading> =
        callbackFlow {
            val sensor = manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            if (manager == null || sensor == null) {
                close()
            } else {
                val rotation = FloatArray(9)
                val window = PhotoCompass.Window()
                var accuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
                var last: PhotoHeading? = null
                val listener =
                    object : SensorEventListener {
                        override fun onSensorChanged(event: SensorEvent) {
                            SensorManager.getRotationMatrixFromVector(rotation, event.values)
                            val azimuth = PhotoCompass.azimuth(rotation, screenRotation()) ?: return
                            val mean =
                                window.add(
                                    SystemClock.elapsedRealtime(),
                                    PhotoExif.normalized(azimuth + declinationDeg),
                                )
                                    ?: return
                            val rough =
                                accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW ||
                                    accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE
                            val previous = last
                            // A tenth of a degree or a change of the compass state reaches the screen: fewer redraws.
                            if (previous == null || previous.rough != rough ||
                                abs(PhotoExif.normalized(mean - previous.bearingDeg + 180.0) - 180.0) >=
                                MIN_CHANGE_DEGREES
                            ) {
                                val heading = PhotoHeading(mean, rough)
                                last = heading
                                trySend(heading)
                            }
                        }

                        override fun onAccuracyChanged(
                            sensor: Sensor?,
                            value: Int,
                        ) {
                            accuracy = value
                        }
                    }
                manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
                awaitClose { manager.unregisterListener(listener) }
            }
        }

    private fun screenRotation(): Int {
        val rotation =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display?.rotation
            } else {
                @Suppress("DEPRECATION")
                (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation
            }
        return when (rotation) {
            Surface.ROTATION_90 -> 1
            Surface.ROTATION_180 -> 2
            Surface.ROTATION_270 -> 3
            else -> 0
        }
    }

    private companion object {
        const val MIN_CHANGE_DEGREES = 0.1
    }
}
