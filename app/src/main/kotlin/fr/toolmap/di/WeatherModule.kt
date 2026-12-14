package fr.toolmap.di

import android.content.Context
import android.os.SystemClock
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.alert.AlertNotifier
import fr.toolmap.data.altitude.PressureSource
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.weather.BarometerWatch
import fr.toolmap.data.weather.PressureHistoryStore
import fr.toolmap.data.weather.WatchStateStore
import fr.toolmap.data.weather.WeatherFiles
import fr.toolmap.data.weather.WeatherService
import fr.toolmap.data.weather.WeatherStateStore
import fr.toolmap.service.BackgroundNotification
import fr.toolmap.weather.AndroidWatchAlarm
import fr.toolmap.weather.AndroidWatchSensors
import fr.toolmap.weather.PressureAlerts
import fr.toolmap.weather.WeatherRollout
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File
import javax.inject.Singleton

/**
 * Wiring of the weather barometer (P41.3, `docs/specs/barometer-weather.md` § 10): its files in `noBackupFilesDir`
 * (ADR-152), fed by the altitude service ([AltitudeModule]) and by the watch with the GPS off (ADR-151).
 */
@Module
@InstallIn(SingletonComponent::class)
object WeatherModule {
    /** The folder of `history.bin` and `state.json`: out of every backup and of a transfer to another phone. */
    fun folder(context: Context): File = WeatherFiles.folder(context.noBackupFilesDir)

    /** The notification of a drop, and its banner when ToolMap is on screen (P41.3.6). */
    @Provides
    @Singleton
    fun pressureAlerts(notifier: AlertNotifier): PressureAlerts = PressureAlerts(notifier)

    @Provides
    @Singleton
    fun weatherService(
        @ApplicationContext context: Context,
        settings: SettingsStore,
        alerts: PressureAlerts,
    ): WeatherService {
        val folder = folder(context)
        return WeatherService(
            settings.settings,
            PressureHistoryStore(File(folder, WeatherFiles.HISTORY)),
            WeatherStateStore(File(folder, WeatherFiles.STATE)),
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            alerts,
        )
    }

    @Provides
    @Singleton
    fun barometerWatch(
        @ApplicationContext context: Context,
        settings: SettingsStore,
        weather: WeatherService,
        pressure: PressureSource,
    ): BarometerWatch =
        BarometerWatch(
            settings.settings,
            weather,
            pressure.available,
            AndroidWatchAlarm(context),
            AndroidWatchSensors(context),
            WatchStateStore(File(folder(context), WeatherFiles.WATCH)),
            { BackgroundNotification.atWork() },
            CoroutineScope(SupervisorJob() + Dispatchers.Default),
            elapsed = SystemClock::elapsedRealtime,
            settingsShown = WeatherRollout.SETTINGS_ON_SCREEN,
        )
}
