package fr.toolmap.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.weather.PressureDropListener
import fr.toolmap.data.weather.PressureHistoryStore
import fr.toolmap.data.weather.WeatherFiles
import fr.toolmap.data.weather.WeatherService
import fr.toolmap.data.weather.WeatherStateStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File
import javax.inject.Singleton

/**
 * Wiring of the weather barometer (P41.3, `docs/specs/barometer-weather.md` § 10): its files in `noBackupFilesDir`
 * (ADR-152), fed by the altitude service ([AltitudeModule]).
 */
@Module
@InstallIn(SingletonComponent::class)
object WeatherModule {
    /** The folder of `history.bin` and `state.json`: out of every backup and of a transfer to another phone. */
    fun folder(context: Context): File = WeatherFiles.folder(context.noBackupFilesDir)

    @Provides
    @Singleton
    fun weatherService(
        @ApplicationContext context: Context,
        settings: SettingsStore,
    ): WeatherService {
        val folder = folder(context)
        return WeatherService(
            settings.settings,
            PressureHistoryStore(File(folder, WeatherFiles.HISTORY)),
            WeatherStateStore(File(folder, WeatherFiles.STATE)),
            CoroutineScope(SupervisorJob() + Dispatchers.IO),
            // The notification and the banner come with P41.3.6.
            PressureDropListener.NONE,
        )
    }
}
