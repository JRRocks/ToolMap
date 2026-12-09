package fr.toolmap.core.weather

import fr.toolmap.core.problem.catchReported
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * What the barometer's watch keeps between two processes (P41.3.4, `docs/specs/barometer-weather.md` § 7.3), written to
 * `watch.json`. Never rename a field (one this version does not know is skipped, a missing one takes its default).
 */
@Serializable
data class WatchState(
    /** When ToolMap was last on screen, wall clock in ms; `null`: not since the watch exists. */
    val lastOpenedMillis: Long? = null,
    /**
     * When the alarm set last goes off at the latest, in ms since the phone started (`elapsedRealtime`); `null`: none
     * set. Worth nothing after a restart of the phone, which empties the alarms: the watch sets its alarm again at the
     * restart.
     */
    val nextAlarmElapsedMillis: Long? = null,
)

object WatchStateCodec {
    private val json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            // A value written by a newer version must not make the whole file unreadable.
            coerceInputValues = true
        }

    fun encode(state: WatchState): String = json.encodeToString(WatchState.serializer(), state)

    /** Never throws: no file (or a damaged one) is a watch that never ran. */
    fun decodeOrNull(text: String?): WatchState? =
        if (text.isNullOrBlank()) {
            null
        } else {
            // The app wrote this file itself, atomically: a file it cannot read back is a bug or a damaged disk.
            catchReported("weather.watch.decode") {
                json.decodeFromString(WatchState.serializer(), text)
            }.getOrNull()
        }
}
