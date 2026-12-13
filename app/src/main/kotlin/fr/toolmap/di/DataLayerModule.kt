package fr.toolmap.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.data.datasets.BiodivSportsClient
import fr.toolmap.data.datasets.QuietZoneStore
import fr.toolmap.data.datasets.QuietZones
import fr.toolmap.data.tiles.OfflineMode
import okhttp3.OkHttpClient
import java.io.File
import javax.inject.Singleton

/** Wiring of the data layers (P41.12, P41.13, ADR-171): their stores in `datasets/`, one per data set. */
@Module
@InstallIn(SingletonComponent::class)
object DataLayerModule {
    @Provides
    @Singleton
    fun quietZones(
        @ApplicationContext context: Context,
        offline: OfflineMode,
    ): QuietZones {
        // Opened at the first use, off the main thread.
        val store by lazy { QuietZoneStore.open(File(context.filesDir, DATASETS)) }
        // Its own client: the tile client draws the zones (TileModule), it cannot be the one that fetches them.
        return QuietZones(store = {
            store
        }, source = BiodivSportsClient(OkHttpClient()), isOffline = offline::isOffline)
    }

    const val DATASETS = "datasets"
}
