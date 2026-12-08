package fr.toolmap.data.weather

import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.weather.WeatherSnapshot
import fr.toolmap.core.weather.WeatherSnapshotCodec
import java.io.File
import java.io.IOException

/**
 * `state.json` (P41.3, `docs/specs/barometer-weather.md` § 5.3): what the weather barometer and its alert keep between
 * two measures ([WeatherSnapshot]), replaced whole after each measure of the watch and at each point. Android ends the
 * process between two measures of the watch: each one starts again from this file.
 */
class WeatherStateStore(
    val file: File,
) {
    /** The state written last; `null` when there is none or it cannot be read (logged): the barometer starts afresh. */
    fun load(): WeatherSnapshot? {
        if (!file.isFile) return null
        val text = catchExpected("weather.state.read", IOException::class) { file.readText(Charsets.UTF_8) }.getOrNull()
        return WeatherSnapshotCodec.decodeOrNull(text)
    }

    /** Replaces the file with [snapshot]; a failure is logged (the next measure starts from the state before). */
    fun save(snapshot: WeatherSnapshot) {
        catchExpected("weather.state.write", IOException::class) {
            WeatherFiles.writeAtomically(file, WeatherSnapshotCodec.encode(snapshot).toByteArray(Charsets.UTF_8))
        }
    }
}
