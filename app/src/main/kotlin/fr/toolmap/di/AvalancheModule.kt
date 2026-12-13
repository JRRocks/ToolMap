package fr.toolmap.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.avalanche.BulletinRepository
import fr.toolmap.data.avalanche.BulletinStore
import fr.toolmap.data.settings.SettingsStore
import okhttp3.OkHttpClient
import java.io.File
import javax.inject.Singleton

/** Wiring of the avalanche bulletins of Météo-France (P41.1): the API, called with the user's own key, and the store. */
@Module
@InstallIn(SingletonComponent::class)
object AvalancheModule {
    @Provides
    @Singleton
    fun braClient(client: OkHttpClient): BraClient = BraClient(client)

    // `filesDir/bulletins`: kept 7 days, readable offline, outside the backup areas (spec § 5.5).
    @Provides
    @Singleton
    fun bulletins(
        @ApplicationContext context: Context,
        client: BraClient,
        settings: SettingsStore,
    ): BulletinRepository =
        BulletinRepository(client, BulletinStore(File(context.filesDir, "bulletins")), {
            settings.settings.value.avalanche
        })
}
