package fr.toolmap.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.data.altitude.TerrainSlopes
import fr.toolmap.data.elevation.ElevationCompleter
import fr.toolmap.data.elevation.SourceElevationTiles
import fr.toolmap.data.photos.AndroidPhotoMedia
import fr.toolmap.data.photos.ExifPhotoTagger
import fr.toolmap.data.photos.KmzFiles
import fr.toolmap.data.photos.PhotoHousekeeping
import fr.toolmap.data.routing.BRouterEngine
import fr.toolmap.data.tracks.SketchRepository
import fr.toolmap.data.tracks.TrackDatabase
import fr.toolmap.data.tracks.TrackDisplay
import fr.toolmap.data.tracks.TrackRepository
import okhttp3.OkHttpClient
import javax.inject.Singleton

/** Wiring of the tracks library (Room), its map display and the elevation completion. */
@Module
@InstallIn(SingletonComponent::class)
object TrackModule {
    @Provides
    @Singleton
    fun trackDatabase(
        @ApplicationContext context: Context,
    ): TrackDatabase = TrackDatabase.open(context)

    @Provides
    @Singleton
    fun trackRepository(
        db: TrackDatabase,
        media: AndroidPhotoMedia,
    ): TrackRepository = TrackRepository(db, media = media)

    // The photos of the waypoints (P41.14): private folder, gallery links, start-up sweep.
    @Provides
    @Singleton
    fun photoMedia(
        @ApplicationContext context: Context,
    ): AndroidPhotoMedia = AndroidPhotoMedia(context)

    @Provides
    @Singleton
    fun photoHousekeeping(
        @ApplicationContext context: Context,
        repository: TrackRepository,
        media: AndroidPhotoMedia,
    ): PhotoHousekeeping =
        PhotoHousekeeping(
            repository,
            media,
            restoreMarker = java.io.File(context.filesDir, fr.toolmap.data.backup.BackupLocations.PHOTOS_RESTORED),
        )

    // The KMZ with the photos of the waypoints (P41.14.5): copies tagged in the cache, images kept when imported.
    @Provides
    @Singleton
    fun kmzFiles(
        @ApplicationContext context: Context,
        repository: TrackRepository,
        media: AndroidPhotoMedia,
    ): KmzFiles =
        KmzFiles(
            repository,
            media,
            java.io.File(context.cacheDir, "kmz"),
            ExifPhotoTagger,
            imageSize = { bytes ->
                val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                options.takeIf { it.outWidth > 0 && it.outHeight > 0 }?.let { it.outWidth to it.outHeight }
            },
        )

    // The sketches of P28, in the same database: saved and restored with the library.
    @Provides
    @Singleton
    fun sketchRepository(db: TrackDatabase): SketchRepository = SketchRepository(db)

    @Provides
    @Singleton
    fun trackDisplay(repository: TrackRepository): TrackDisplay = TrackDisplay(repository)

    // Elevation tiles go through the tile client: stored tiles first, offline mode respected (ADR-003).
    @Provides
    @Singleton
    fun elevationCompleter(client: OkHttpClient): ElevationCompleter = ElevationCompleter(SourceElevationTiles(client))

    // The slope and aspect of a point (P41.1), from the same elevation tiles.
    @Provides
    @Singleton
    fun terrainSlopes(client: OkHttpClient): TerrainSlopes = TerrainSlopes(SourceElevationTiles(client))

    // Routing through the BRouter app (P19, ADR-064): bound on the first computed leg.
    @Provides
    @Singleton
    fun brouterEngine(
        @ApplicationContext context: Context,
    ): BRouterEngine = BRouterEngine(context)
}
