package fr.toolmap.record

import androidx.compose.runtime.compositionLocalOf
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.settings.WalkPaceChoice
import fr.toolmap.core.sortie.PaceFile
import fr.toolmap.core.sortie.PaceGroup
import fr.toolmap.core.sortie.PaceLearner
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.sortie.PaceRepository
import fr.toolmap.data.tracks.TrackRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * The one walking pace of every walking time of the app (P41.6.5, docs/specs/sortie.md § 2.2, choice 4 A): learned on
 * my hiking tracks, today's rhythm included while a recording runs, unless « Allure de marche » says « Règle DIN ».
 * The start sheet and pill of « Aller vers », the route summary and the track sheet all read it, so that two screens
 * never give two times for the same line.
 */
class WalkPace(
    private val pace: PaceRepository,
    private val settings: SettingsStore,
    private val recording: RecordingController,
    private val tracks: TrackRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
) {
    private val dayFactor = MutableStateFlow(1.0)
    private var started = false

    val model: StateFlow<PaceModel> =
        combine(pace.paces, settings.settings.map { it.placemarks.goToPace }, dayFactor) { file, choice, factor ->
            modelOf(file, choice, factor)
        }.distinctUntilChanged()
            .stateIn(
                scope,
                SharingStarted.Eagerly,
                modelOf(pace.paces.value, settings.settings.value.placemarks.goToPace, 1.0),
            )

    /** Follows the recording for today's rhythm, once per process. */
    fun start() {
        if (started) return
        started = true
        scope.launch {
            recording.state.map { it.trackId }.distinctUntilChanged().collectLatest { id ->
                dayFactor.value = 1.0
                while (id != null) {
                    catchReported("sortie.pace.day") { dayFactor.value = rhythm(id) }
                    delay(DAY_REFRESH_MILLIS)
                }
            }
        }
    }

    private suspend fun rhythm(trackId: Long): Double {
        val segments = tracks.loadTrack(trackId)?.segments ?: return 1.0
        val factor = PaceLearner.dayFactor(segments, pace.pace(PaceGroup.HIKE).pace) ?: return 1.0
        // Hundredths: a change of a few thousandths does not redraw the screens every minute.
        return (factor * 100).roundToInt() / 100.0
    }

    companion object {
        /** Today's rhythm is measured again this often while a recording runs. */
        const val DAY_REFRESH_MILLIS = 60_000L

        fun modelOf(
            file: PaceFile,
            choice: WalkPaceChoice,
            dayFactor: Double,
        ): PaceModel =
            when (choice) {
                WalkPaceChoice.DIN -> PaceModel.DIN
                WalkPaceChoice.LEARNED -> file.learned(PaceGroup.HIKE).model(dayFactor)
            }
    }
}

/** The walking pace of the screens ([WalkPace.model]), given at the root of the activity. */
val LocalWalkPace = compositionLocalOf { PaceModel.DIN }
