package fr.toolmap.maps

import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.Uri
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.aqx.AqxWriter
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.datalayer.DataArea
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.DataLayers
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.download.ZoneJob
import fr.toolmap.core.download.ZoneMargin
import fr.toolmap.core.download.ZoneRequest
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.download.ZoomLimit
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.maps.AreaCorner
import fr.toolmap.core.maps.AreaCorridor
import fr.toolmap.core.maps.AreaSelection
import fr.toolmap.core.maps.CatalogEntry
import fr.toolmap.core.maps.CatalogGroup
import fr.toolmap.core.maps.CorridorWidth
import fr.toolmap.core.maps.MapCatalog
import fr.toolmap.core.maps.MapGroup
import fr.toolmap.core.maps.OnlineCatalog
import fr.toolmap.core.maps.ZoneStrips
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.relief.DistanceBands
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.core.wizard.SourceIds
import fr.toolmap.data.datasets.QuietAreaFigures
import fr.toolmap.data.datasets.QuietZones
import fr.toolmap.data.download.ZoneJobStore
import fr.toolmap.data.elevation.SourceElevationTiles
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.data.storage.StorageManager
import fr.toolmap.data.tiles.ForcedRefresh
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.datalayers.NetworkWork
import fr.toolmap.download.ZoneEstimate
import fr.toolmap.download.ZoneEstimator
import fr.toolmap.download.ZoneQueue
import fr.toolmap.storage.TilePurgeScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

/**
 * The panel of the map screen that is open (`NONE` = only the map). `CONDITIONS` is the « Conditions d'affichage »
 * panel of the layer [MapsViewModel.conditionsLayer] (P20).
 */
enum class MapsPage { NONE, ROOT, SAVE_AREA, CONDITIONS, DATA }

/**
 * What the panel `ROOT` shows (P34): the list of the maps ([layerId] `null`, [page] `MAIN`), the « Hors ligne » page,
 * the sheet of the layer [layerId] or its « Couleurs » page.
 */
data class RootView(
    val layerId: String? = null,
    val page: RootPage = RootPage.MAIN,
) {
    /** One step back: a page of the sheet to the sheet, the sheet or « Hors ligne » to the list. */
    fun back(): RootView = if (layerId != null && page != RootPage.MAIN) RootView(layerId) else RootView()
}

enum class RootPage { MAIN, COLORS, OFFLINE }

/** Disk figures behind the gauge of the "Available maps" screen. */
data class StorageFigures(
    val tilesBytes: Long,
    val freeBytes: Long,
    val totalBytes: Long,
    /** Tiles and disk size stored for each map (shared tile sets count for every map showing them). */
    val perSource: Map<String, Pair<Long, Long>>,
)

/**
 * One row of the "Select and save an area" list, named by [key] (a map's id, or [RELIEF_ROW]): two rows can read the
 * same source (P41.4.6). A map is saved at the zooms [minZoom]..[maxZoom] it serves. The « Altitudes (pour …) » row
 * (P20) has [forMaps]: the maps drawn in an elevation band, whose masks need these elevation tiles offline; it saves
 * only the zooms the masks read. The « Altitudes (soleil, vue) » row has [margins]: the zone grown around it at each
 * zoom, for the relief tools (spec relief-soleil-vue § 9); it counts only the tiles it adds to the rows above.
 */
data class AreaRow(
    val source: TileSource,
    val checked: Boolean,
    val forMaps: List<String> = emptyList(),
    val minZoom: Int = source.minZoom,
    val maxZoom: Int = source.maxZoom,
    val margins: Map<Int, Double> = emptyMap(),
    val key: String = if (margins.isEmpty()) source.id else RELIEF_ROW,
) {
    /** « Altitudes (pour …) » (P20). */
    val isElevation: Boolean get() = forMaps.isNotEmpty()

    /** « Altitudes (soleil, vue) » (P41.4.6). */
    val isRelief: Boolean get() = margins.isNotEmpty()

    /** A map, named and counted in the summary of « Cartes »; the two elevation rows are not. */
    val isMap: Boolean get() = !isElevation && !isRelief

    companion object {
        /** Key of « Altitudes (soleil, vue) ». */
        const val RELIEF_ROW = "relief-tools"
    }
}

/** A data layer of the stack offered with the zone (« Données », P41.13.3, spec § 6): no zoom, checked by default. */
data class DataAreaRow(
    val set: DataSet,
    val name: String,
    val checked: Boolean = true,
    /** « Réseau mobile · carte ARCEP » rather than « · calculé »: the mode of the layer (spec § 6). */
    val arcep: Boolean = false,
)

/** What the data of one row would keep over the zone. */
sealed interface DataAreaFigures {
    data object Computing : DataAreaFigures

    /** Wider than [QuietZones.MAX_AREA_CELLS]: its data are not asked. */
    data object TooWide : DataAreaFigures

    /** A cell of the zone has no data: the service was not reached. */
    data object NoAnswer : DataAreaFigures

    data class Quiet(
        val figures: QuietAreaFigures,
    ) : DataAreaFigures

    /**
     * The mobile network of the zone (P41.12.6, spec § 6): computed, [tiles] of elevations to fetch ([bytes]), erased
     * after the computation, and [kept] bytes of levels; or the ARCEP maps, [tiles] to fetch ([bytes]) of [arcepDate].
     */
    data class Network(
        val tiles: Int,
        val bytes: Long,
        val kept: Long = 0L,
        val arcepDate: LocalDate? = null,
    ) : DataAreaFigures
}

/**
 * State of the "Select and save an area" mode. With a [corridor] (« Télécharger autour », P30.2), the zone is the band
 * around a track or a route instead of the rectangle; [selection] is then the rectangle around the band.
 */
data class SaveAreaUi(
    val selection: AreaSelection,
    val rows: List<AreaRow>,
    val maxZoom: Int,
    val sliderMax: Int,
    /** `null` while the figures are being computed. */
    val estimate: ZoneEstimate? = null,
    val estimating: Boolean = true,
    val corridor: AreaCorridor? = null,
    /** The data layers of the stack (« Données », P41.13.3), and what each would keep. */
    val dataRows: List<DataAreaRow> = emptyList(),
    val dataFigures: Map<DataSet, DataAreaFigures> = emptyMap(),
) {
    /** Something to fetch: a zone already stored in full has nothing left to save, but for its data. */
    val canSave: Boolean
        get() =
            estimate is ZoneEstimate.Ready && rows.any { it.checked } &&
                (estimate.missing > 0 || dataRows.any { it.checked })

    /** The ground of the zone for its data: the rectangle around the zone or the band. */
    val dataBox: LonLatBox get() = DataArea.boxOf(corridor?.toShape() ?: selection.toShape())

    /** What the checked data fetch beyond the maps: tiles and bytes, in the total (spec § 6: elevations included). */
    val dataFetch: Pair<Long, Long>
        get() =
            dataRows
                .filter { it.checked }
                .mapNotNull { dataFigures[it.set] as? DataAreaFigures.Network }
                .fold(0L to 0L) { (n, b), f -> (n + f.tiles) to (b + f.bytes) }
}

/** Why a save could not start. */
enum class SaveRefusal { OFFLINE, NOTHING }

/**
 * State behind the "Maps & layers" panels: which page is open, the catalogue, the disk figures and the area
 * being selected for an offline save. The layer stack itself stays in the map view model.
 */
@OptIn(FlowPreview::class)
@HiltViewModel
class MapsViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val repository: SourceRepository,
        private val storage: StorageManager,
        private val estimator: ZoneEstimator,
        private val queue: ZoneQueue,
        private val offlineMode: OfflineMode,
        val forcedRefresh: ForcedRefresh,
        val thumbnails: MapThumbnails,
        private val settingsStore: SettingsStore,
        jobStore: ZoneJobStore,
        private val quietZones: QuietZones,
        purges: TilePurgeScheduler,
        private val networkWork: NetworkWork,
    ) : ViewModel() {
        /** « Effacer une zone » (P41.15.2), opened from the storage screen. */
        val purge = PurgeAreaController(viewModelScope, storage, purges)

        /** The zone downloads, newest first: their state on the « Hors ligne » page of the panel (P34). */
        val jobs: StateFlow<List<ZoneJob>> = jobStore.jobs

        private val mutablePage = MutableStateFlow(MapsPage.NONE)
        val page: StateFlow<MapsPage> = mutablePage.asStateFlow()

        private val mutableConditionsLayer = MutableStateFlow<String?>(null)

        /** The layer whose « Conditions d'affichage » are open (page `CONDITIONS`). */
        val conditionsLayer: StateFlow<String?> = mutableConditionsLayer.asStateFlow()

        private val mutableView = MutableStateFlow(RootView())

        /**
         * What « Cartes et calques » shows (P34, style 4 « Fiche du calque »): the list, the sheet of a layer or one
         * of its pages. Kept while the conditions of the layer are open, so that closing them comes back to its sheet,
         * and while a full screen opened from the panel covers it; closing the panel goes back to the list.
         */
        val view: StateFlow<RootView> = mutableView.asStateFlow()

        fun show(view: RootView) {
            mutableView.value = view
        }

        val sources: StateFlow<List<TileSource>> = repository.sources

        /** Maps whose stored tiles are fetched again when the map asks for them (this session only). */
        val forced: StateFlow<Set<String>> = forcedRefresh.sourceIds

        /**
         * The catalogue by family, recomputed when a map is added or removed. Built when the maps panel first asks for it
         * (P15.6): the map screen creates this view model at every start, and the catalogue is not needed to draw the map.
         */
        val groups: StateFlow<List<MapGroup>> by lazy {
            combine(repository.sources, settingsStore.settings, mutableShowHidden) { list, settings, show ->
                MapCatalog.groups(list, settings.maps.hiddenMaps, show, repository::isImported)
            }.stateIn(viewModelScope, SharingStarted.Eagerly, catalogue(repository.sources.value))
        }

        private fun catalogue(list: List<TileSource>) =
            MapCatalog.groups(
                list,
                settingsStore.settings.value.maps.hiddenMaps,
                mutableShowHidden.value,
                repository::isImported,
            )

        private val mutableShowHidden = MutableStateFlow(false)

        /** « N cartes masquées · Afficher » is on: the hidden maps are listed too, greyed (F3). */
        val showHidden: StateFlow<Boolean> = mutableShowHidden.asStateFlow()

        /** The provided maps the user hid from the list (F3), among those the app still ships. */
        val hidden: StateFlow<Set<String>> by lazy {
            combine(repository.sources, settingsStore.settings) { list, settings ->
                hiddenAmong(list, settings.maps.hiddenMaps)
            }.stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                hiddenAmong(repository.sources.value, settingsStore.settings.value.maps.hiddenMaps),
            )
        }

        private fun hiddenAmong(
            list: List<TileSource>,
            ids: Set<String>,
        ): Set<String> = list.map { it.id }.filter { MapCatalog.isHidden(it, ids, repository::isImported) }.toSet()

        fun setShowHidden(show: Boolean) {
            mutableShowHidden.value = show
        }

        /** « Masquer de la liste »: the map leaves the catalogue and the favorites (the map view model stops showing it). */
        fun hideFromList(sourceId: String) =
            settingsStore.update { it.copy(maps = it.maps.copy(hiddenMaps = it.maps.hiddenMaps + sourceId)) }

        /** « Remettre dans la liste ». The last hidden map back in the list also turns « Afficher » off. */
        fun showInList(sourceId: String) {
            settingsStore.update { it.copy(maps = it.maps.copy(hiddenMaps = it.maps.hiddenMaps - sourceId)) }
            if (hiddenAmong(repository.sources.value, settingsStore.settings.value.maps.hiddenMaps).isEmpty()) {
                mutableShowHidden.value = false
            }
        }

        /** « Vider les tuiles stockées » of a map of the catalogue (F4): its tile file emptied, then the figures read again. */
        suspend fun clearTiles(sourceId: String): Boolean {
            val done =
                withContext(Dispatchers.IO) {
                    catchExpected(
                        "maps.tiles.clear",
                        SQLiteException::class,
                        IllegalStateException::class,
                    ) { storage.purge(sourceId) }.isSuccess
                }
            refreshStorage()
            return done
        }

        /** The file name offered when a map is exported as `.aqx`. */
        fun aqxFileName(source: TileSource): String = SourceIds.fromName(source.name) + ".aqx"

        /**
         * « Exporter en .aqx… » (F4): the map alone in an `.aqx` file. The keys of a map the user added are left out,
         * as the wizard does by default; a provided map keeps the public key it ships with.
         */
        suspend fun exportAqx(
            sourceId: String,
            uri: Uri,
        ): Result<Unit> =
            withContext(Dispatchers.IO) {
                catchExpected("maps.aqx.export", IOException::class, SecurityException::class) {
                    val source = repository.find(sourceId) ?: throw IOException("Unknown map $sourceId")
                    val text =
                        AqxWriter.write(
                            listOf(source),
                            name = source.name,
                            redactedParams = if (repository.isImported(sourceId)) source.params.keys else emptySet(),
                        )
                    val out =
                        context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open $uri")
                    out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                }
            }

        /** The online catalogue (P16.4): read once, it ships with the app. */
        val onlineCatalog: List<CatalogGroup> by lazy { OnlineCatalog.load() }

        /** The ids of the maps of the online catalogue that the user's catalogue already gives (same id or tiles). */
        val catalogAdded: StateFlow<Set<String>> by lazy {
            repository.sources
                .map { _ -> alreadyAdded() }
                .stateIn(viewModelScope, SharingStarted.Eagerly, alreadyAdded())
        }

        private fun alreadyAdded(): Set<String> =
            onlineCatalog
                .flatMap { it.entries }
                .filter { entry -> repository.alreadyHave(entry.source) != null }
                .map { entry -> entry.source.id }
                .toSet()

        /** The maps of the online catalogue whose name holds every word of [query] (P29.6). */
        fun catalogMatches(query: String): List<CatalogEntry> =
            onlineCatalog.flatMap { it.entries }.filter { MapCatalog.matches(it.source.name, query) }

        // A channel, not a shared flow: the message is sent while « Cartes disponibles » is not composed (the
        // multi-zoom editor is in front) and must wait for it.
        private val noticeChannel = Channel<String>(Channel.BUFFERED)

        /**
         * Messages for « Cartes disponibles » from the screens it opens (a multi-zoom map saved and shown, P29.6),
         * shown when it is back in front.
         */
        val notices: Flow<String> = noticeChannel.receiveAsFlow()

        fun notice(text: String) {
            noticeChannel.trySend(text)
        }

        /** Adds a map of the online catalogue, with the API keys the user gave for it. */
        fun addFromCatalog(
            entry: CatalogEntry,
            keys: Map<String, String>,
        ) {
            repository.addFromCatalog(OnlineCatalog.withKeys(entry.source, keys))
        }

        private val mutableStorage = MutableStateFlow<StorageFigures?>(null)
        val storageFigures: StateFlow<StorageFigures?> = mutableStorage.asStateFlow()

        private val mutableArea = MutableStateFlow<SaveAreaUi?>(null)
        val area: StateFlow<SaveAreaUi?> = mutableArea.asStateFlow()

        init {
            viewModelScope.launch {
                mutableArea
                    .map { ui ->
                        ui?.let {
                            EstimateInput(it.selection, it.rows.filter(AreaRow::checked), it.maxZoom, it.corridor)
                        }
                    }
                    .distinctUntilChanged()
                    .debounce(ESTIMATE_DEBOUNCE_MS)
                    .collect { input -> if (input != null) recompute(input) }
            }
            viewModelScope.launch {
                mutableArea
                    .map { ui -> ui?.takeIf { row -> row.dataRows.any { it.set == DataSet.QUIET_ZONES } }?.dataBox }
                    .distinctUntilChanged()
                    .debounce(ESTIMATE_DEBOUNCE_MS)
                    .collect { box -> if (box != null) recomputeQuiet(box) }
            }
            viewModelScope.launch {
                mutableArea
                    .map { ui ->
                        ui?.dataRows?.firstOrNull { it.set == DataSet.NETWORK }?.let { ui.dataBox to it.arcep }
                    }.distinctUntilChanged()
                    .debounce(ESTIMATE_DEBOUNCE_MS)
                    .collect { input -> if (input != null) recomputeNetwork(input.first, input.second) }
            }
        }

        /**
         * The quiet zones of the zone (P41.13.3): asked to Biodiv'Sports for its cells not asked for a day, then
         * counted; the zone will keep them once saved.
         */
        private suspend fun recomputeQuiet(box: LonLatBox) {
            setDataFigures(box, DataAreaFigures.Computing)
            val figures =
                withContext(Dispatchers.IO) {
                    if (DataGrid.cellsOf(box).size > QuietZones.MAX_AREA_CELLS) {
                        DataAreaFigures.TooWide
                    } else {
                        quietZones.refresh(box, QuietZones.MAX_AREA_CELLS)
                        quietZones.figures(box)?.let(DataAreaFigures::Quiet) ?: DataAreaFigures.NoAnswer
                    }
                }
            setDataFigures(box, figures)
        }

        /**
         * The mobile network of the zone (P41.12.6, spec § 6): the elevations its computation fetches and the levels it
         * keeps, or the ARCEP tiles it lacks. Nothing is fetched to count them.
         */
        private suspend fun recomputeNetwork(
            box: LonLatBox,
            arcep: Boolean,
        ) {
            setDataFigures(box, DataAreaFigures.Computing, DataSet.NETWORK)
            val figures =
                withContext(Dispatchers.IO) {
                    if (arcep) {
                        val (tiles, bytes) = networkWork.arcepEstimate(box)
                        DataAreaFigures.Network(tiles, bytes, arcepDate = networkWork.arcepDate())
                    } else {
                        val (tiles, bytes) = networkWork.reliefEstimate(box)
                        DataAreaFigures.Network(tiles, bytes, kept = CoverageScan.levelBytes(box))
                    }
                }
            setDataFigures(box, figures, DataSet.NETWORK)
        }

        private fun setDataFigures(
            box: LonLatBox,
            figures: DataAreaFigures,
            set: DataSet = DataSet.QUIET_ZONES,
        ) = mutableArea.update { ui ->
            // The zone moved meanwhile: its own figures are on the way.
            if (ui == null ||
                ui.dataBox != box
            ) {
                ui
            } else {
                ui.copy(dataFigures = ui.dataFigures + (set to figures))
            }
        }

        /** Checks or unchecks the data layer [set] in « Données ». */
        fun setDataChecked(
            set: DataSet,
            checked: Boolean,
        ) = mutableArea.update { ui ->
            ui?.copy(dataRows = ui.dataRows.map { if (it.set == set) it.copy(checked = checked) else it })
        }

        /** The data layers of [stack] that a zone keeps: the network (in the mode of its layer) and the quiet zones. */
        private fun dataRows(stack: LayerStack): List<DataAreaRow> =
            stack.layers
                .mapNotNull { layer -> repository.find(layer.sourceId)?.let { layer to it } }
                .distinctBy { (_, source) -> source.id }
                .mapNotNull { (layer, source) ->
                    DataLayers.dataSetOf(source)?.let { set ->
                        val arcep =
                            set == DataSet.NETWORK &&
                                NetworkParams.mode(DataParams.parse(layer.dataParams)) == NetworkParams.Mode.ARCEP
                        DataAreaRow(set, source.name, arcep = arcep)
                    }
                }.asReversed()

        fun open(page: MapsPage) {
            if (page != MapsPage.SAVE_AREA) mutableArea.value = null
            if (page == MapsPage.NONE) mutableView.value = RootView()
            mutablePage.value = page
        }

        fun close() = open(MapsPage.NONE)

        /** Opens the « Conditions d'affichage » panel of layer [layerId] over the map, the maps panel closing. */
        fun openConditions(layerId: String) {
            mutableConditionsLayer.value = layerId
            mutableView.value = RootView(layerId)
            open(MapsPage.CONDITIONS)
        }

        /**
         * Opens the settings of a data layer (« Zones affichées », P41.13.2; « Réseau affiché », P41.12.5): a panel at the
         * bottom of the map like the conditions; closed, back to the sheet of the layer.
         */
        fun openDataSettings(layerId: String) {
            mutableConditionsLayer.value = layerId
            mutableView.value = RootView(layerId)
            open(MapsPage.DATA)
        }

        /** Closes the conditions: back to the maps panel, at the sheet of the layer (P34). */
        fun closeConditions() = open(MapsPage.ROOT)

        private val mutableSaveAreaAsked = MutableStateFlow(false)

        /**
         * Another screen asked the map to start a zone selection: « Cartes hors ligne » with nothing in it, or
         * « Télécharger une zone… » of a map of the catalogue (F4).
         */
        val saveAreaAsked: StateFlow<Boolean> = mutableSaveAreaAsked.asStateFlow()

        /** The one map to check in the next zone selection, asked by the catalogue. */
        private var onlyMap: String? = null

        fun askSaveArea(only: String? = null) {
            onlyMap = only
            mutableSaveAreaAsked.value = true
        }

        fun saveAreaStarted() {
            mutableSaveAreaAsked.value = false
        }

        fun isImported(id: String): Boolean = repository.isImported(id)

        fun setForced(
            sourceId: String,
            forced: Boolean,
        ) = forcedRefresh.set(sourceId, forced)

        /** Reads the disk figures (a few queries on the tile files, so off the main thread). */
        fun refreshStorage() {
            viewModelScope.launch {
                mutableStorage.value =
                    withContext(Dispatchers.IO) {
                        val usages =
                            catchExpected(
                                "maps.storage.usage",
                                SQLiteException::class,
                                IllegalStateException::class,
                            ) { storage.usage() }.getOrDefault(emptyList())
                        val stat =
                            catchExpected("maps.storage.space", IllegalArgumentException::class) {
                                StatFs(context.filesDir.path)
                            }.getOrNull()
                        StorageFigures(
                            tilesBytes = usages.sumOf { it.diskBytes },
                            freeBytes = stat?.availableBytes ?: 0L,
                            totalBytes = stat?.totalBytes ?: 0L,
                            // A tile set shown by several maps (ADR-031) counts for each of them.
                            perSource =
                                catchReported("maps.storage.by_source") {
                                    storage.usageBySource(usages)
                                }.getOrDefault(emptyMap()),
                        )
                    }
            }
        }

        // ---- Select and save an area ----

        /**
         * Opens the mode over the part of the map that stays visible above the panel. The maps offered are those
         * of [stack] that have a server; the visible ones start checked. Asked from the catalogue for one map, that
         * map comes first and alone checked.
         */
        fun openSaveArea(
            visible: ZoneShape.Rectangle,
            tileZoom: Int,
            stack: LayerStack,
        ) {
            val (all, sliderMax) = areaRows(stack)
            val upper =
                ZoneShape.Rectangle(
                    visible.west,
                    visible.north - (visible.north - visible.south) * UPPER_PART,
                    visible.east,
                    visible.north,
                )
            mutableArea.value =
                SaveAreaUi(
                    selection = AreaSelection.centered(upper, START_FRACTION),
                    rows = all,
                    maxZoom = ZoneStrips.defaultMax(tileZoom, EXTRA_ZOOMS, sliderMax),
                    sliderMax = sliderMax,
                    dataRows = dataRows(stack),
                )
            mutablePage.value = MapsPage.SAVE_AREA
            // The room left on the phone, beside the weight of the zone (P29.7).
            refreshStorage()
        }

        /**
         * « Télécharger autour » of a track or a route (P30.2, variant B of `docs/previews/p30-itineraires.html`): the
         * same panel as for a rectangle, over the band of the last width around [path] (thinned for the planner), up to
         * zoom 16. The map is fitted to the band by the screen.
         */
        fun openCorridor(
            name: String,
            path: List<TrackPoint>,
            stack: LayerStack,
        ) {
            if (path.size < 2) return
            onlyMap = null
            val (all, sliderMax) = areaRows(stack)
            val radius = CorridorWidth.clamp(settingsStore.settings.value.maps.corridorRadius)
            val corridor = AreaCorridor(name, path.map { ZoneShape.Point(it.lon, it.lat) }, radius)
            mutableArea.value =
                SaveAreaUi(
                    selection = corridor.bounds(),
                    rows = all,
                    maxZoom = CORRIDOR_MAX_ZOOM.coerceAtMost(sliderMax),
                    sliderMax = sliderMax,
                    corridor = corridor,
                    dataRows = dataRows(stack),
                )
            mutablePage.value = MapsPage.SAVE_AREA
            refreshStorage()
        }

        /** The width of the band on each side, from its slider or typed: kept for the next band. */
        fun setCorridorRadius(meters: Int) {
            val radius = CorridorWidth.clamp(meters)
            mutableArea.update { ui ->
                val band = ui?.corridor
                if (ui == null || band == null || band.radiusMeters == radius) {
                    ui
                } else {
                    ui.copy(
                        corridor = band.copy(radiusMeters = radius),
                        selection = band.bounds(radius),
                        estimating = true,
                    )
                }
            }
            settingsStore.update { s -> s.copy(maps = s.maps.copy(corridorRadius = radius)) }
        }

        /**
         * The maps offered to save and the end of the zoom slider: those of [stack] that have a server, the visible
         * ones checked; asked from the catalogue for one map, that map comes first and alone checked. The « Altitudes »
         * row follows them when maps are drawn in an elevation band.
         */
        private fun areaRows(stack: LayerStack): Pair<List<AreaRow>, Int> {
            val only =
                onlyMap?.let(repository::find)?.takeIf {
                    it.isSupported && !it.isLocalOnly && !it.isDataLayer && !it.isComputed
                }
            onlyMap = null
            val shown =
                stack.layers
                    .distinctBy { it.sourceId }
                    .mapNotNull { layer ->
                        val source = repository.find(layer.sourceId) ?: return@mapNotNull null
                        if (!source.isSupported || source.isLocalOnly || source.isDataLayer || source.isComputed) {
                            return@mapNotNull null
                        }
                        AreaRow(source, checked = layer.visible && only == null)
                    }.asReversed()
            val rows =
                if (only ==
                    null
                ) {
                    shown
                } else {
                    listOf(AreaRow(only, checked = true)) + shown.filter { it.source.id != only.id }
                }
            val sliderMax = ZoneStrips.sliderMax(rows.map { it.source.maxZoom })
            return rows + listOfNotNull(elevationRow(stack, rows, only == null), reliefRow(rows)) to sliderMax
        }

        /**
         * « Altitudes (soleil, vue) » (P41.4.6, spec relief-soleil-vue § 9): the elevation tiles the shadow and the view
         * read around the zone, checked once « Soleil et vue » has been opened, and while « Heure de demi-tour » is on
         * (choice 17 A of the outing, spec sortie: its last sun behind the ridges reads them offline); always unchecked
         * by hand.
         */
        private fun reliefRow(rows: List<AreaRow>): AreaRow? {
            val dem =
                repository
                    .find(SourceElevationTiles.TERRARIUM_SOURCE_ID)
                    ?.takeIf { it.isSupported && !it.isLocalOnly && rows.none { row -> row.source.id == it.id } }
                    ?: return null
            val margins = DistanceBands.OFFLINE_MARGINS.filterKeys { it in dem.minZoom..dem.maxZoom }
            if (margins.isEmpty()) return null
            return AreaRow(
                source = dem,
                checked = settingsStore.settings.value.let { it.maps.reliefUsed || it.alerts.turnaroundEnabled },
                minZoom = margins.keys.min(),
                maxZoom = margins.keys.max(),
                margins = margins,
            )
        }

        /**
         * The « Altitudes » row: offered when maps of [rows] are drawn in an elevation band, checked when one of them
         * is, from their first zoom to the deepest the masks read ([DemWindow.MAX_DEM_ZOOM]).
         */
        private fun elevationRow(
            stack: LayerStack,
            rows: List<AreaRow>,
            stackChecked: Boolean,
        ): AreaRow? {
            val dem =
                repository
                    .find(SourceElevationTiles.TERRARIUM_SOURCE_ID)
                    ?.takeIf { it.isSupported && !it.isLocalOnly && rows.none { row -> row.source.id == it.id } }
                    ?: return null
            // Elevation, slope and aspect conditions all read the elevation tiles (P41.1).
            val banded = stack.layers.filter { it.hasTerrainConditions }.map { it.sourceId }.toSet()
            // A layer drawn on the phone (avalanche risk) is not saved, but it reads the elevations from its pixel zoom.
            val computed =
                stack.layers
                    .distinctBy { it.sourceId }
                    .mapNotNull { layer ->
                        repository
                            .find(layer.sourceId)
                            ?.takeIf { it.isComputed && it.isSupported }
                            ?.let { AreaRow(it, checked = layer.visible && stackChecked) }
                    }.asReversed()
            val maps = (rows.filter { it.source.id in banded } + computed).takeIf { it.isNotEmpty() } ?: return null
            val deepest = minOf(DemWindow.MAX_DEM_ZOOM, dem.maxZoom)
            return AreaRow(
                source = dem,
                checked = maps.any { it.checked },
                forMaps = maps.map { it.source.name },
                minZoom =
                    maps
                        .minOf { if (it.source.isComputed) RiskLayer.PIXEL_ZOOM else it.source.minZoom }
                        .coerceIn(dem.minZoom, deepest),
                maxZoom = deepest,
            )
        }

        fun dragCorner(
            corner: AreaCorner,
            lat: Double,
            lon: Double,
        ) = mutableArea.update { ui ->
            val moved = ui?.selection?.drag(corner, lat, lon)
            if (ui == null || moved == ui.selection) ui else ui.copy(selection = moved!!, estimating = true)
        }

        fun setAreaChecked(
            key: String,
            checked: Boolean,
        ) = mutableArea.update { ui ->
            val rows = ui?.rows?.map { if (it.key == key) it.copy(checked = checked) else it }
            if (ui == null || rows == ui.rows) ui else ui.copy(rows = rows!!, estimating = true)
        }

        fun setAreaMaxZoom(zoom: Int) =
            mutableArea.update { ui ->
                val value = zoom.coerceIn(0, ui?.sliderMax ?: 0)
                if (ui == null || value == ui.maxZoom) ui else ui.copy(maxZoom = value, estimating = true)
            }

        /** Queues the download of the selected area; returns why it could not, or `null` once queued. */
        fun saveArea(name: String): SaveRefusal? {
            val ui = mutableArea.value ?: return SaveRefusal.NOTHING
            val checked = ui.rows.filter { it.checked }
            if (checked.isEmpty() || !ui.canSave) return SaveRefusal.NOTHING
            if (offlineMode.isOffline()) return SaveRefusal.OFFLINE
            val sets =
                ui.dataRows
                    .filter { it.checked && ui.dataFigures[it.set] != DataAreaFigures.TooWide }
                    .map { it.set }
            queue.start(
                request(ui.selection, checked, ui.maxZoom, name, ui.corridor).copy(
                    dataSets =
                        sets.map {
                            it.key
                        },
                ),
            )
            if (DataSet.NETWORK in sets) {
                // Computed or fetched now, in the background of the application (one work at a time, spec § 6).
                val box = ui.dataBox
                val arcep = ui.dataRows.firstOrNull { it.set == DataSet.NETWORK }?.arcep == true
                if (arcep) networkWork.downloadArcep(box) else networkWork.computeHere(box)
            }
            if (DataSet.QUIET_ZONES in sets) {
                // Already asked by the figures, unless the service did not answer then.
                val box = ui.dataBox
                viewModelScope.launch(Dispatchers.IO) { quietZones.refresh(box, QuietZones.MAX_AREA_CELLS) }
            }
            return null
        }

        /** Figures of the last estimate for one row, or `null` when it has none (not checked, nothing to fetch). */
        fun rowFigures(
            ui: SaveAreaUi,
            key: String,
        ) = (ui.estimate as? ZoneEstimate.Ready)?.perSource?.get(key)

        private suspend fun recompute(input: EstimateInput) {
            // Only « Altitudes (soleil, vue) » checked, with a « Zoom maximal » below its zooms: nothing to count.
            val nothing = input.rows.all { it.isRelief && it.margins.keys.none { z -> z <= input.maxZoom } }
            if (input.rows.isEmpty() || nothing) {
                mutableArea.update { it?.copy(estimate = ZoneEstimate.Empty, estimating = false) }
                return
            }
            val result =
                estimator.estimate(
                    request(input.selection, input.rows, input.maxZoom, "estimate", input.corridor),
                )
            mutableArea.update { ui ->
                // A newer edit already replaced the inputs: its own estimate is on the way.
                if (ui != null && input.matches(ui)) ui.copy(estimate = result, estimating = false) else ui
            }
        }

        private fun request(
            selection: AreaSelection,
            rows: List<AreaRow>,
            maxZoom: Int,
            name: String,
            corridor: AreaCorridor?,
        ) = ZoneRequest(
            id = UUID.randomUUID().toString(),
            name = name,
            sourceIds = rows.filterNot(AreaRow::isRelief).map { it.source.id },
            minZoom = 0,
            maxZoom = maxZoom.coerceIn(0, ZoneRequest.MAX_ZOOM),
            shape = corridor?.toShape() ?: selection.toShape(),
            createdAtMillis = System.currentTimeMillis(),
            // The « Altitudes » row keeps to the zooms the masks read.
            zoomLimits =
                rows
                    .filter { !it.isRelief && (it.minZoom != it.source.minZoom || it.maxZoom != it.source.maxZoom) }
                    .associate { it.source.id to ZoomLimit(it.minZoom, it.maxZoom) },
            // « Altitudes (soleil, vue) »: the zone grown at each zoom, up to the « Zoom maximal » as every row.
            margins =
                rows.filter(AreaRow::isRelief).map { row ->
                    ZoneMargin(row.key, row.source.id, row.margins.filterKeys { it <= maxZoom })
                },
        )

        private data class EstimateInput(
            val selection: AreaSelection,
            val rows: List<AreaRow>,
            val maxZoom: Int,
            val corridor: AreaCorridor?,
        ) {
            fun matches(ui: SaveAreaUi) =
                selection == ui.selection && maxZoom == ui.maxZoom && rows == ui.rows.filter(AreaRow::checked) &&
                    corridor == ui.corridor
        }

        private companion object {
            const val ESTIMATE_DEBOUNCE_MS = 250L
            const val UPPER_PART = 0.55
            const val START_FRACTION = 0.7
            const val EXTRA_ZOOMS = 3

            /** The deepest zoom a band starts with, as the old form around a track did (`MainActivity`, 12 to 16). */
            const val CORRIDOR_MAX_ZOOM = 16
        }
    }
