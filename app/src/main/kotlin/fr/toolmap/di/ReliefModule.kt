package fr.toolmap.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.data.relief.DemReliefSampler
import fr.toolmap.data.tiles.BitmapElevationMasker
import okhttp3.OkHttpClient
import javax.inject.Singleton

/** The relief of the « Soleil et vue » tool (P41.4.5): elevation tiles through the tile client, decoded once. */
@Module
@InstallIn(SingletonComponent::class)
object ReliefModule {
    @Provides
    @Singleton
    fun reliefSampler(
        masker: BitmapElevationMasker,
        client: OkHttpClient,
    ): ReliefSampler = DemReliefSampler(masker, fetch = DemReliefSampler.fetcher(client))
}
