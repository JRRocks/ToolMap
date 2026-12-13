package fr.toolmap.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.core.download.ZoneStatus
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.avalanche.BulletinRepository
import fr.toolmap.data.avalanche.BulletinStore
import fr.toolmap.data.avalanche.RiskBulletins
import fr.toolmap.data.download.ZoneJobStore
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

    // The rounds of the risk layer (P41.1.7.3.3): on screen, offline zones, each day; the `bra=` of its tiles.
    @Provides
    @Singleton
    fun riskBulletins(
        repository: BulletinRepository,
        settings: SettingsStore,
        jobs: ZoneJobStore,
    ): RiskBulletins =
        RiskBulletins(repository, { settings.settings.value.avalanche }, {
            jobs.jobs.value.filter { it.status == ZoneStatus.DONE }.map { it.request.shape }
        })
}
