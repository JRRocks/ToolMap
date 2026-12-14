package fr.toolmap.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.R
import fr.toolmap.altitude.AltitudeAwareLocationSource
import fr.toolmap.core.sortie.PaceCandidate
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.track.NameDates
import fr.toolmap.data.altitude.AltitudeService
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.sortie.PaceRepository
import fr.toolmap.data.tracks.RecordingSessionStore
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.record.AndroidLocationSource
import fr.toolmap.record.LocationSource
import fr.toolmap.record.PaceController
import fr.toolmap.record.RecordingController
import fr.toolmap.record.WalkPace
import kotlinx.coroutines.flow.first
import java.io.File
import javax.inject.Singleton

/** Wiring of the GPS recorder: one controller for the whole process, shared by the service and the screens. */
@Module
@InstallIn(SingletonComponent::class)
object RecordingModule {
    @Provides
    @Singleton
    fun locationSource(
        @ApplicationContext context: Context,
        altitude: AltitudeService,
    ): LocationSource = AltitudeAwareLocationSource(AndroidLocationSource(context), altitude)

    @Provides
    @Singleton
    fun recordingSessionStore(
        @ApplicationContext context: Context,
    ): RecordingSessionStore = RecordingSessionStore(File(context.filesDir, "recording/session.json"))

    @Provides
    @Singleton
    fun recordingController(
        @ApplicationContext context: Context,
        repository: TrackRepository,
        store: RecordingSessionStore,
        location: LocationSource,
        settings: SettingsStore,
    ): RecordingController =
        RecordingController(
            repository,
            store,
            location,
            options = { settings.settings.value.recorder },
            defaultName = { context.getString(R.string.record_default_name, NameDates.format(it)) },
        )

    @Provides
    @Singleton
    fun paceRepository(
        @ApplicationContext context: Context,
        tracks: TrackRepository,
    ): PaceRepository =
        PaceRepository(
            File(context.filesDir, "pace.json"),
            candidates = {
                tracks.library.first().tracks.map {
                    PaceCandidate(it.id, it.startTimeMillis, it.endTimeMillis, it.distanceMeters, it.pointCount)
                }
            },
            loadSegments = { id -> tracks.loadTrack(id)?.segments },
        )

    @Provides
    @Singleton
    fun paceController(
        pace: PaceRepository,
        tracks: TrackRepository,
        recording: RecordingController,
    ): PaceController = PaceController(pace, tracks, recording)

    @Provides
    @Singleton
    fun walkPace(
        pace: PaceRepository,
        settings: SettingsStore,
        recording: RecordingController,
        tracks: TrackRepository,
    ): WalkPace = WalkPace(pace, settings, recording, tracks)

    /** The walking pace of the moment, for a view model that reads it when it computes ([WalkPace.model]). */
    @Provides
    fun paceModel(walkPace: WalkPace): PaceModel = walkPace.model.value
}
