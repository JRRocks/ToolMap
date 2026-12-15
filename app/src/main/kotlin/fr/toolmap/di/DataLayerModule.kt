package fr.toolmap.di

import android.content.Context
import android.net.ConnectivityManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fr.toolmap.core.datalayer.DataArea
import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.download.ZoneJob
import fr.toolmap.data.datasets.AntennaFiles
import fr.toolmap.data.datasets.AntennaStore
import fr.toolmap.data.datasets.ArcepFiles
import fr.toolmap.data.datasets.ArcepStore
import fr.toolmap.data.datasets.BiodivSportsClient
import fr.toolmap.data.datasets.NetworkLevelStore
import fr.toolmap.data.datasets.NetworkTileRenderer
import fr.toolmap.data.datasets.QuietZoneLookup
import fr.toolmap.data.datasets.QuietZoneStore
import fr.toolmap.data.datasets.QuietZones
import fr.toolmap.data.download.ZoneJobStore
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.datalayers.DeviceNetwork
import fr.toolmap.datalayers.simOperator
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
        jobs: ZoneJobStore,
    ): QuietZones {
        // Opened at the first use, off the main thread.
        val store by lazy { QuietZoneStore.open(File(context.filesDir, DATASETS)) }
        // Its own client: the tile client draws the zones (TileModule), it cannot be the one that fetches them.
        return QuietZones(
            store = { store },
            source = BiodivSportsClient(OkHttpClient()),
            isOffline = offline::isOffline,
            keptCells = { keptCells(jobs.jobs.value, DataSet.QUIET_ZONES) },
        )
    }

    /** The zones the route panel checks a route against (P41.13.4): those of [zones], read in their store. */
    @Provides
    fun quietZoneLookup(zones: QuietZones): QuietZoneLookup = zones

    @Provides
    @Singleton
    fun antennaFiles(
        @ApplicationContext context: Context,
        offline: OfflineMode,
    ): AntennaFiles {
        val store by lazy { AntennaStore(File(context.filesDir, DATASETS)) }
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        // Its own client, like the quiet zones: the file is not a tile.
        return AntennaFiles(
            store = { store },
            client = OkHttpClient(),
            isOffline = offline::isOffline,
            isMetered = { connectivity?.isActiveNetworkMetered ?: true },
        )
    }

    /** The ARCEP maps (P41.12.7, ADR-173): index of the quarter, tiles of the zones; drawn by P41.12.5. */
    @Provides
    @Singleton
    fun arcepFiles(
        @ApplicationContext context: Context,
        offline: OfflineMode,
    ): ArcepFiles {
        val store by lazy { ArcepStore(File(context.filesDir, DATASETS)) }
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        return ArcepFiles(
            store = { store },
            client = OkHttpClient(),
            isOffline = offline::isOffline,
            isMetered = { connectivity?.isActiveNetworkMetered ?: true },
        )
    }

    /** The levels of the « Calculé » mode computed on the device (P41.12.4), in `datasets/reseau/`. */
    @Provides
    @Singleton
    fun networkLevels(
        @ApplicationContext context: Context,
    ): NetworkLevelStore = NetworkLevelStore(File(context.filesDir, DATASETS))

    /** The tiles of « Réseau mobile » (P41.12.5): computed levels and ARCEP maps, the operator of the SIM card. */
    @Provides
    @Singleton
    fun networkTiles(
        @ApplicationContext context: Context,
        levels: NetworkLevelStore,
        arcep: ArcepFiles,
    ): NetworkTileRenderer {
        val sim by lazy { NetworkParams.operatorOfSim(simOperator(context)) }
        return NetworkTileRenderer(
            levels = levels::get,
            arcep = arcep::tile,
            arcepLayer = { arcep.index()?.layerIndex(it) ?: -1 },
            sim = { sim },
        )
    }

    /** Whether the phone has a network (P41.12.6): « Calculer ici » and « Télécharger » are greyed without it. */
    @Provides
    @Singleton
    fun deviceNetwork(
        @ApplicationContext context: Context,
    ): DeviceNetwork = DeviceNetwork.of(context)

    /** The cells of the saved zones that keep [set] with them (P41.13.3): their data stays as long as the zone. */
    fun keptCells(
        jobs: List<ZoneJob>,
        set: DataSet,
    ): Set<DataCell> =
        jobs
            .filter { set.key in it.request.dataSets }
            .flatMapTo(HashSet()) { DataGrid.cellsOf(DataArea.boxOf(it.request.shape)) }

    const val DATASETS = "datasets"
}
