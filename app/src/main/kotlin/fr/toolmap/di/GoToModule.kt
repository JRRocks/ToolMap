package fr.toolmap.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.alert.AlertController
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.relief.Horizon
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.data.routing.BRouterEngine
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.navigate.AndroidGoToPlatform
import fr.toolmap.navigate.GoToController
import fr.toolmap.navigate.GoToPlatform
import fr.toolmap.navigate.TurnaroundController
import fr.toolmap.outing.AndroidOutingNotifier
import fr.toolmap.outing.AndroidWatchPlatform
import fr.toolmap.outing.OutingController
import fr.toolmap.outing.WatchController
import fr.toolmap.record.LocationSource
import fr.toolmap.record.RecordingController
import fr.toolmap.record.WalkPace
import fr.toolmap.share.ShareController
import fr.toolmap.share.ShareService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext
import javax.inject.Singleton

/** Wiring of « Aller vers un point » (P30.3, ADR-093): one navigation for the whole process. */
@Module
@InstallIn(SingletonComponent::class)
object GoToModule {
    @Provides
    @Singleton
    fun goToPlatform(
        @ApplicationContext context: Context,
    ): GoToPlatform = AndroidGoToPlatform(context)

    @Provides
    @Singleton
    fun goToController(
        location: LocationSource,
        brouter: BRouterEngine,
        settings: SettingsStore,
        platform: GoToPlatform,
        walkPace: WalkPace,
    ): GoToController =
        GoToController(location, brouter, settings, platform, CoroutineScope(SupervisorJob() + Dispatchers.Default))
            .also { controller -> controller.pace = { walkPace.model.value } }

    @Provides
    @Singleton
    fun turnaroundController(
        goTo: GoToController,
        recording: RecordingController,
        tracks: TrackRepository,
        settings: SettingsStore,
        walkPace: WalkPace,
        alerts: AlertController,
        relief: ReliefSampler,
    ): TurnaroundController =
        TurnaroundController(
            goTo = goTo.ui,
            recording = recording.state,
            settings = settings,
            pace = { walkPace.model.value },
            firstPoint = { id -> tracks.loadTrack(id)?.segments?.firstOrNull { it.isNotEmpty() }?.first() },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            alerts = alerts.ui,
            startPlace = {
                lat,
                lon,
                ->
                catchReported("turnaround.start.place") { tracks.startPlace(lat, lon) }.getOrNull()
            },
            // The last sun behind the ridges at the arrival point (P41.6.8): its horizon, read off the main thread.
            horizonAt = { lat, lon -> withContext(Dispatchers.Default) { Horizon.of(ReliefGrid(relief), lat, lon) } },
        )

    @Provides
    @Singleton
    fun outingController(
        @ApplicationContext context: Context,
        share: ShareController,
        goTo: GoToController,
        recording: RecordingController,
        tracks: TrackRepository,
        settings: SettingsStore,
        walkPace: WalkPace,
    ): OutingController =
        OutingController(
            share = share.state,
            send = share::sendOuting,
            goTo = goTo.ui,
            recording = recording.state,
            settings = settings,
            pace = { walkPace.model.value },
            firstPoint = { id -> tracks.loadTrack(id)?.segments?.firstOrNull { it.isNotEmpty() }?.first() },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            notifier = AndroidOutingNotifier(context, settings),
            outingPosition = { on ->
                share.setOutingPosition(on)
                if (on) ShareService.outing(context)
            },
            startPlace = {
                lat,
                lon,
                ->
                catchReported("outing.start.place") { tracks.startPlace(lat, lon) }.getOrNull()
            },
        )

    @Provides
    @Singleton
    fun watchController(
        @ApplicationContext context: Context,
        share: ShareController,
    ): WatchController =
        WatchController(
            share = share.state,
            send = share::sendOuting,
            platform = AndroidWatchPlatform(context),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        )
}
