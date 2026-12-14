package fr.toolmap.data.sortie

import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.sortie.LearnedPace
import fr.toolmap.core.sortie.PaceCandidate
import fr.toolmap.core.sortie.PaceFile
import fr.toolmap.core.sortie.PaceGroup
import fr.toolmap.core.sortie.PaceLearner
import fr.toolmap.core.sortie.PaceSelection
import fr.toolmap.core.sortie.PaceTrack
import fr.toolmap.core.sortie.StoredPace
import fr.toolmap.core.track.TrackPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.IOException

/**
 * The learned walking pace, kept in `files/pace.json` (docs/specs/sortie.md § 2.2, P41.6.2). Learned again in the
 * background at the end of a recording and when the list of tracks changes; read by every screen that times a walk.
 * An absent or damaged file means the DIN rule (a damaged one is told to the debugger by `Problems.expected`).
 */
class PaceRepository(
    private val file: File,
    private val candidates: suspend () -> List<PaceCandidate>,
    private val loadSegments: suspend (Long) -> List<List<TrackPoint>>?,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val mutex = Mutex()
    private val state = MutableStateFlow(read())

    /** The file as last read or written. */
    val paces: StateFlow<PaceFile> = state.asStateFlow()

    /** The pace of [group], or the DIN rule. */
    fun pace(group: PaceGroup?): LearnedPace = state.value.learned(group)

    /** A recording starts on [trackId] with [activity] (`null` when none was asked). */
    suspend fun recordingStarted(
        trackId: Long,
        activity: TrackActivity?,
        cycling: Boolean,
    ) {
        mutex.withLock {
            val current = state.value
            val group = PaceGroup.of(activity)
            val next =
                when {
                    group != null -> current.copy(recorded = current.recorded + (trackId to group))
                    activity != null || cycling -> current.copy(other = current.other + trackId)
                    else -> return
                }
            save(next)
        }
    }

    /**
     * Learns again when the tracks offered to the learning changed since the last time (or [force]). Returns the
     * new file. A few tens of milliseconds for 10 tracks of a few thousand points: run off the main thread.
     */
    suspend fun relearn(force: Boolean = false): PaceFile =
        mutex.withLock {
            val current = state.value
            val now = clock()
            val chosen = PaceSelection.candidates(candidates(), current, now)
            if (!force && chosen == current.used) return current
            val learned =
                chosen.mapValues { (_, used) ->
                    val tracks =
                        used.mapNotNull { u -> loadSegments(u.id)?.let { PaceTrack(it, u.end) } }
                    StoredPace.of(PaceLearner.learn(tracks, now))
                }
            val known = chosen.values.flatten().map { it.id }.toSet()
            val next =
                current.copy(
                    learned = learned.filterValues { !it.learned().isDin },
                    used = chosen,
                    // Deleted tracks leave the registry; the tracks still listed keep their activity.
                    recorded = current.recorded.filterKeys { it in known || it !in current.usedIds() },
                )
            save(next)
            next
        }

    private fun PaceFile.usedIds(): Set<Long> = used.values.flatten().map { it.id }.toSet()

    private fun read(): PaceFile {
        val text =
            catchExpected("sortie.pace.read", IOException::class) {
                file.takeIf { it.isFile }?.readText(Charsets.UTF_8)
            }.getOrNull() ?: return PaceFile()
        return PaceFile.decodeOrNull(text) ?: PaceFile()
    }

    private fun save(next: PaceFile) {
        state.value = next
        catchExpected("sortie.pace.write", IOException::class) {
            file.parentFile?.mkdirs()
            val temp = File(file.parentFile, file.name + ".tmp")
            temp.writeText(PaceFile.encode(next), Charsets.UTF_8)
            if (!temp.renameTo(file)) {
                file.delete()
                if (!temp.renameTo(file)) throw IOException("Cannot write ${file.name}")
            }
        }
    }
}
