package fr.toolmap.core.weather

import fr.toolmap.core.problem.catchReported
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * What the weather barometer and its alert keep between two measures of the watch (P41.3,
 * `docs/specs/barometer-weather.md` § 5.3), written to `state.json`: Android ends the process in between, and each
 * measure starts again from it. Never rename a field (one this version does not know is skipped, a missing one takes
 * its default).
 */
@Serializable
data class WeatherSnapshot(
    /** The weather filter: its sea-level pressure (hPa), its variance (hPa²), when it was last corrected, its refusals. */
    val seaLevelHpa: Double? = null,
    val varianceHpa2: Double = 0.0,
    val filterMillis: Long = 0L,
    val rejections: Int = 0,
    /** When each source last gave a reference, by the name of the source. */
    val lastReferenceMillis: Map<String, Long> = emptyMap(),
    /** The state at the last measure ([WeatherState.code]). */
    val state: Int = 0,
    /** The rest: the altitude given back at each measure, and since when. */
    val restAltitudeMeters: Double? = null,
    val restSinceMillis: Long? = null,
    /** The last position at rest, in degrees: back there after a pause, the rest goes on (spec § 4.3). */
    val restLatitude: Double? = null,
    val restLongitude: Double? = null,
    /** The last measure: when, and the pressure read (hPa). */
    val lastMeasureMillis: Long? = null,
    val lastMeasureHpa: Double? = null,
    val lastPointMillis: Long? = null,
    val lastTerrainMillis: Long? = null,
    /** The alert episode ([DropAlert]): armed or not, and the minute of the last alert. */
    val alertArmed: Boolean = true,
    val lastAlertMinute: Long? = null,
)

object WeatherSnapshotCodec {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            // A value written by a newer version must not make the whole file unreadable.
            coerceInputValues = true
        }

    fun encode(snapshot: WeatherSnapshot): String = json.encodeToString(WeatherSnapshot.serializer(), snapshot)

    /** Never throws: no file (or a damaged one) means the barometer starts again from nothing. */
    fun decodeOrNull(text: String?): WeatherSnapshot? =
        if (text.isNullOrBlank()) {
            null
        } else {
            // The app wrote this file itself, atomically: a file it cannot read back is a bug or a damaged disk.
            catchReported("weather.state.decode") {
                json.decodeFromString(WeatherSnapshot.serializer(), text)
            }.getOrNull()
        }
}
