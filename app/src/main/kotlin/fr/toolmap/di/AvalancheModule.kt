package fr.toolmap.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import fr.toolmap.data.avalanche.BraClient
import okhttp3.OkHttpClient
import javax.inject.Singleton

/** Wiring of the avalanche bulletins of Météo-France (P41.1): the API, called with the user's own key. */
@Module
@InstallIn(SingletonComponent::class)
object AvalancheModule {
    @Provides
    @Singleton
    fun braClient(client: OkHttpClient): BraClient = BraClient(client)
}
