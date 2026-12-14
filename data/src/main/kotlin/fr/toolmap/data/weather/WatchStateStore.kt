package fr.toolmap.data.weather

import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.weather.WatchState
import fr.toolmap.core.weather.WatchStateCodec
import java.io.File
import java.io.IOException

/**
 * `watch.json`, next to the history (`noBackupFilesDir/barometer`): the watch's [WatchState], read at the first use and
 * written whole at each change. A missing or damaged file is a watch that never ran.
 *
 * Not thread-safe: [BarometerWatch] calls it with its lock held.
 */
class WatchStateStore(
    val file: File,
) {
    private var state: WatchState? = null

    /** The state written last. */
    fun read(): WatchState = state ?: load().also { state = it }

    /** Replaces the state; a failure to write is logged, the state stays in memory for this process. */
    fun write(next: WatchState) {
        if (next == read()) return
        state = next
        catchExpected("weather.watch.write", IOException::class) {
            WeatherFiles.writeAtomically(
                file,
                WatchStateCodec.encode(next).toByteArray(Charsets.UTF_8),
            )
        }
    }

    private fun load(): WatchState {
        if (!file.isFile) return WatchState()
        val text =
            catchExpected("weather.watch.read", IOException::class) { file.readText(Charsets.UTF_8) }.getOrNull()
                ?: return WatchState()
        return WatchStateCodec.decodeOrNull(text) ?: WatchState()
    }
}
