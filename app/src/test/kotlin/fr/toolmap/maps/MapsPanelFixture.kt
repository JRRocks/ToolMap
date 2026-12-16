package fr.toolmap.maps

import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataLayers
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.quiet.ParsedZone
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.core.source.BuiltinSources
import fr.toolmap.core.source.LevelDef
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.source.ZoomSet
import fr.toolmap.data.datasets.AntennaFiles
import fr.toolmap.data.datasets.AntennaStore
import fr.toolmap.data.datasets.ArcepFiles
import fr.toolmap.data.datasets.ArcepStore
import fr.toolmap.data.datasets.NetworkLevelStore
import fr.toolmap.data.datasets.NetworkTileRenderer
import fr.toolmap.data.datasets.QuietZoneSource
import fr.toolmap.data.datasets.QuietZoneStore
import fr.toolmap.data.datasets.QuietZones
import fr.toolmap.data.download.ZoneDownloader
import fr.toolmap.data.download.ZoneJobStore
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.data.state.WorkStateStore
import fr.toolmap.data.storage.StorageManager
import fr.toolmap.data.tiles.BitmapElevationMasker
import fr.toolmap.data.tiles.ForcedRefresh
import fr.toolmap.data.tiles.MbTilesStore
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.data.tiles.TileStats
import fr.toolmap.data.tiles.TileStore
import fr.toolmap.data.workspaces.WorkspaceStore
import fr.toolmap.datalayers.DeviceNetwork
import fr.toolmap.datalayers.NetworkWork
import fr.toolmap.download.ZoneEstimator
import fr.toolmap.map.MapViewModel
import fr.toolmap.record.GnssSatellites
import fr.toolmap.storage.TilePurgeScheduler
import fr.toolmap.testing.stopTurningLooper
import okhttp3.OkHttpClient
import org.robolectric.RuntimeEnvironment
import java.io.File
import kotlin.io.path.createTempDirectory

/**
 * The two view models behind « Cartes et calques », on three maps of its own (IGN Cartes, OpenStreetMap, the IGN
 * slopes overlay) and the favourites provided with the app: for the tests and renders of the panel (P29.3). With
 * [builtin], the maps provided with the app instead, IGN Cartes shown under the IGN slopes: the renders of « Cartes
 * disponibles » (P29.6).
 */
class MapsPanelFixture(
    private val builtin: Boolean = false,
    /** The data layers of « Données ouvertes » too (P41.12.6). */
    private val dataLayers: Boolean = false,
) {
    val root: File = createTempDirectory("maps-panel").toFile()

    private fun source(
        id: String,
        name: String,
        zooms: ZoomSet,
        isLayer: Boolean = false,
    ) = TileSource(
        id = id,
        name = name,
        isLayer = isLayer,
        levels = listOf(LevelDef(zooms, listOf("https://t/$id/{\$z}/{\$x}/{\$y}.png"))),
    )

    val repository =
        SourceRepository(
            File(root, "sources"),
            if (builtin) {
                BuiltinSources.load()
            } else {
                listOf(
                    source("ign-maps", "IGN Cartes", ZoomSet.range(1, 18)),
                    source("osm", "OpenStreetMap", ZoomSet.range(0, 19)),
                    source("ign-slopes", "IGN Pentes montagne", ZoomSet.range(8, 17), isLayer = true),
                )
            } + if (dataLayers) DataLayers.sources else emptyList(),
        )
    val store = MbTilesStore(File(root, "tiles"), repository)
    private val offline = OfflineMode()

    /** Whether the phone has a network (P41.12.6). */
    val deviceOnline = kotlinx.coroutines.flow.MutableStateFlow(true)

    /** The settings both view models read: the tests of the bulletins set a key there (P41.1.8.5). */
    val settings = SettingsStore(File(root, "settings.json"))

    /** The zone downloads the « Hors ligne » page of the panel counts (P34). */
    val jobs = ZoneJobStore(File(root, "jobs"))

    val maps =
        MapsViewModel(
            context = RuntimeEnvironment.getApplication(),
            repository = repository,
            storage = StorageManager(store, repository),
            estimator = ZoneEstimator(ZoneDownloader(OkHttpClient(), repository, store, offline), repository, store),
            queue = {},
            offlineMode = offline,
            forcedRefresh = ForcedRefresh(),
            thumbnails = MapThumbnails(OkHttpClient(), repository),
            settingsStore = settings,
            jobStore = jobs,
            quietZones = offlineQuietZones(File(root, "datasets-maps")),
            purges = TilePurgeScheduler { error("no WorkManager in this test") },
            networkWork = offlineNetworkWork(File(root, "datasets-maps"), store, offline),
        )

    val vm =
        MapViewModel(
            repository = repository,
            store = WorkStateStore(File(root, "state.json")),
            tileStats = TileStats(),
            offlineMode = offline,
            workspaceStore = WorkspaceStore(File(root, "workspaces")),
            settingsStore = settings,
            gnss = GnssSatellites(RuntimeEnvironment.getApplication()),
            quietZones = offlineQuietZones(File(root, "datasets")),
            antennas = offlineAntennas(File(root, "datasets")),
            networkLevels = NetworkLevelStore(File(root, "datasets")),
            arcep = offlineArcep(File(root, "datasets")),
            networkWork = offlineNetworkWork(File(root, "datasets"), store, offline, DeviceNetwork(deviceOnline)),
        ).apply {
            for (layer in state.value.stack.topToBottom()) removeLayer(layer.id)
            if (builtin) {
                addLayer("ign-maps")
                addLayer("ign-pentes")
            } else {
                // A stack of three maps, top first: the slopes, OpenStreetMap kept to zooms 1 to 8, IGN Cartes.
                addLayer("ign-maps")
                addLayer("osm")
                addLayer("ign-slopes")
                val osm = state.value.stack.topToBottom().first { it.sourceId == "osm" }
                setZoomRange(osm.id, 1, 8)
            }
        }

    fun close() {
        // The view models write their files on Dispatchers.IO (a favourite deleted): they stop before the folder goes.
        maps.stopTurningLooper()
        vm.stopTurningLooper()
        store.close()
        root.deleteRecursively()
    }
}

/** The antenna file that never reaches a service: the tests of the panels draw no network. */
fun offlineAntennas(dir: File): AntennaFiles = AntennaFiles({ AntennaStore(dir) }, OkHttpClient(), { true }, { true })

fun offlineArcep(dir: File): ArcepFiles = ArcepFiles({ ArcepStore(dir) }, OkHttpClient(), { true }, { true })

/** « Calculer ici » and « Télécharger » on stores that never reach a service. */
fun offlineNetworkWork(
    dir: File,
    store: TileStore,
    offline: OfflineMode,
    device: DeviceNetwork = DeviceNetwork(kotlinx.coroutines.flow.MutableStateFlow(true)),
): NetworkWork {
    val levels = NetworkLevelStore(dir)
    val arcep = offlineArcep(dir)
    return NetworkWork(
        antennas = offlineAntennas(dir),
        arcep = arcep,
        levels = levels,
        tiles = NetworkTileRenderer(levels::get, arcep::tile, { -1 }, { NetworkParams.Operator.ALL }),
        masker = BitmapElevationMasker(),
        client = OkHttpClient(),
        store = store,
        offline = offline,
        device = device,
        jobs = ZoneJobStore(File(dir, "jobs")),
    )
}

/** Quiet zones that never reach a service: the tests of the panels draw no zone. */
fun offlineQuietZones(dir: File): QuietZones =
    QuietZones(
        store = { QuietZoneStore(File(dir, QuietZoneStore.FILE)) },
        source =
            object : QuietZoneSource {
                override fun zonesOf(cell: DataCell): List<ParsedZone> = emptyList()

                override fun practices(): List<QuietPractice> = emptyList()
            },
        isOffline = { true },
    )

/** The open data of « Stockage » with nothing reached: the quiet zones and the network of [dir]. */
fun offlineOpenData(
    dir: File,
    store: TileStore,
): fr.toolmap.datalayers.OpenData {
    val jobs = ZoneJobStore(File(dir, "jobs"))
    return fr.toolmap.datalayers.OpenData(offlineQuietZones(dir), offlineNetworkWork(dir, store, OfflineMode()), jobs)
}
