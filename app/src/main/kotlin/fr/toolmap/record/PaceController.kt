package fr.toolmap.record

import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.record.RecorderProfile
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.data.sortie.PaceRepository
import fr.toolmap.data.tracks.TrackRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Keeps the learned walking pace up to date (P41.6.2, docs/specs/sortie.md § 2.2): learned again at the end of a
 * recording and when the list of tracks changes (the track being recorded is left out until it ends), and the
 * activity chosen for a recording kept with its track.
 */
class PaceController(
    private val pace: PaceRepository,
    private val tracks: TrackRepository,
    private val recording: RecordingController,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private var started = false

    /** The activity of the recording about to start, set by the start dialog before the service starts it. */
    @Volatile private var next: Pair<TrackActivity?, RecorderProfile>? = null

    fun nextRecording(
        activity: TrackActivity?,
        profile: RecorderProfile,
    ) {
        next = activity to profile
    }

    /** Starts watching, once per process. */
    @OptIn(FlowPreview::class)
    fun start() {
        if (started) return
        started = true
        scope.launch {
            recording.state.map { it.trackId to it.finishedTrackId }.distinctUntilChanged().collect { (id, finished) ->
                val chosen = next
                if (id != null && chosen != null) {
                    next = null
                    pace.recordingStarted(id, chosen.first, cycling = chosen.second == RecorderProfile.BIKE)
                }
                if (finished != null) relearn()
            }
        }
        scope.launch {
            tracks.library
                .map { library -> library.tracks.map { it.id to it.pointCount } }
                .distinctUntilChanged()
                .debounce(LIST_QUIET_MILLIS)
                .collect { if (recording.state.value.trackId == null) relearn() }
        }
    }

    private suspend fun relearn() {
        catchReported("sortie.pace.learn") { pace.relearn() }
    }

    private companion object {
        /** The list must stay still this long: an import of many tracks is learned once. */
        const val LIST_QUIET_MILLIS = 5_000L
    }
}
