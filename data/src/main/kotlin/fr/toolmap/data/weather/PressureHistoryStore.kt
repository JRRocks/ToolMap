package fr.toolmap.data.weather

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.weather.PressureHistory
import fr.toolmap.core.weather.PressureHistoryCodec
import fr.toolmap.core.weather.PressureHistoryFormatException
import fr.toolmap.core.weather.PressurePoint
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * The pressure history file `history.bin` (P41.3, `docs/specs/barometer-weather.md` § 5.2, format of
 * [PressureHistoryCodec]): read once, then each new point appended at its end. The whole history kept in memory (72 h
 * at most) is written again, in a temporary file renamed over the old one, when the file spans more than twice
 * [keepMinutes], when there is no file yet, and when the file cannot take a point at its end (unreadable, or a last
 * point cut by the phone stopping).
 *
 * Not thread-safe: [WeatherService] calls it from one coroutine at a time.
 */
class PressureHistoryStore(
    val file: File,
    private val keepMinutes: Long = PressureHistory.KEEP_MINUTES,
) {
    /** The minute of the first point of the file; `null` when the next [write] has to write the whole history. */
    private var firstMinute: Long? = null

    /**
     * The points of the file, oldest first. None when there is no file yet or when it cannot be read (logged; the next
     * [write] replaces it). A last point cut by the phone stopping is left out (logged), and the next [write] writes
     * the file again whole.
     */
    fun load(): List<PressurePoint> {
        firstMinute = null
        if (!file.isFile) return emptyList()
        val decoded =
            catchExpected("weather.history.read", IOException::class, PressureHistoryFormatException::class) {
                PressureHistoryCodec.decode(file.readBytes())
            }.getOrNull() ?: return emptyList()
        if (decoded.ignoredBytes > 0) {
            Problems.expected(
                "weather.history.read",
                PressureHistoryFormatException("last point cut"),
                "bytes" to decoded.ignoredBytes,
                "points" to decoded.points.size,
            )
        } else {
            firstMinute = decoded.points.firstOrNull()?.minute
        }
        return decoded.points
    }

    /**
     * Writes [history] whole in place of the file, whatever it held (the testing tools, P41.3.7): an empty history
     * leaves a file without points. A failure is logged, and the next [write] starts a new file.
     */
    fun replace(history: List<PressurePoint>) {
        firstMinute = null
        catchExpected("weather.history.write", IOException::class) {
            WeatherFiles.writeAtomically(file, PressureHistoryCodec.encode(history))
            firstMinute = history.firstOrNull()?.minute
        }
    }

    /**
     * Writes the last point of [history], the whole history kept in memory (oldest first, the new point last): at the
     * end of the file, or the whole history in a new file (see the class). A failure is logged, and the next write
     * starts a new file.
     */
    fun write(history: List<PressurePoint>) {
        val point = history.lastOrNull() ?: return
        val first = firstMinute
        // Until this write succeeds, the file may end with part of a point: the next one writes it again whole.
        firstMinute = null
        catchExpected("weather.history.write", IOException::class) {
            if (first == null || point.minute - first > 2 * keepMinutes || !file.isFile) {
                WeatherFiles.writeAtomically(file, PressureHistoryCodec.encode(history))
                firstMinute = history.first().minute
            } else {
                FileOutputStream(file, true).use { it.write(PressureHistoryCodec.encode(point)) }
                firstMinute = first
            }
        }
    }
}
