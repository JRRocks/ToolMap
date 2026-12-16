package fr.toolmap.map

import android.database.sqlite.SQLiteException
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.toolmap.R
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.DataLayers
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.datalayer.QuietParams
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.download.ZoomLimit
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.Favorites
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.layers.RangeLogic
import fr.toolmap.core.layers.Season
import fr.toolmap.core.layers.Workspace
import fr.toolmap.core.layers.Workspaces
import fr.toolmap.core.maps.MapCatalog
import fr.toolmap.core.network.AntennaSite
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.network.CoverageTile
import fr.toolmap.core.network.NetworkAtPoint
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.quiet.QuietLook
import fr.toolmap.core.quiet.QuietZone
import fr.toolmap.core.relief.ReliefMath
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.source.TileSource
import fr.toolmap.core.state.CameraState
import fr.toolmap.core.state.WorkState
import fr.toolmap.core.tiles.ScalingPolicy
import fr.toolmap.core.zone.ZoneCondition
import fr.toolmap.data.datasets.AntennaFiles
import fr.toolmap.data.datasets.ArcepFiles
import fr.toolmap.data.datasets.NetworkLevelStore
import fr.toolmap.data.datasets.QuietZones
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.data.sources.DuplicatePolicy
import fr.toolmap.data.sources.ImportPreview
import fr.toolmap.data.sources.SourceImportException
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.data.state.WorkStateStore
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.data.tiles.TileStats
import fr.toolmap.data.workspaces.WorkspaceStore
import fr.toolmap.datalayers.NetworkFacts
import fr.toolmap.datalayers.NetworkWork
import fr.toolmap.download.PendingZone
import fr.toolmap.photos.PhotoFix
import fr.toolmap.record.GnssSatellites
import fr.toolmap.record.SatelliteCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.floor

/** A short message for the snackbar: a string resource and its arguments. */
class UiMessage(
    @StringRes val resId: Int,
    val args: List<Any> = emptyList(),
)

/** State and actions behind the main map screen; persists the [WorkState] shortly after each change. */
@OptIn(FlowPreview::class)
@HiltViewModel
class MapViewModel
    @Inject
    constructor(
        private val repository: SourceRepository,
        private val store: WorkStateStore,
        val tileStats: TileStats,
        private val offlineMode: OfflineMode,
        private val workspaceStore: WorkspaceStore,
        private val settingsStore: SettingsStore,
        private val gnss: GnssSatellites,
        private val quietZones: QuietZones,
        private val antennas: AntennaFiles,
        private val networkLevels: NetworkLevelStore,
        private val arcep: ArcepFiles,
        /** « Calculer ici » and « Télécharger » of the mobile network layer (P41.12.6). */
        val networkWork: NetworkWork,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(store.load().withoutRetiredMaps())
        val state: StateFlow<WorkState> = mutableState.asStateFlow()

        /**
         * The phone's last position on the map, given by the map screen while it is composed: the library's « Nouveau
         * waypoint » starts there (P41.15.1, Q14 A).
         */
        var lastFix: () -> PhotoFix? = { null }

        /** The satellites seen and used by the GPS, while the map collects it (the GPS box, the positioning panel). */
        fun satellites(): Flow<SatelliteCount> = gnss.counts()

        /** How far maps borrow tiles of another zoom to never show an empty area (option of the settings, ADR-031). */
        val scaling: StateFlow<ScalingPolicy> =
            settingsStore.settings
                .map { it.maps.scaling }
                .stateIn(viewModelScope, SharingStarted.Eagerly, settingsStore.settings.value.maps.scaling)

        /** Screen pixels per tile pixel chosen in the settings ("map sharpness", ADR-032). */
        val tileMagnification: StateFlow<Double> =
            settingsStore.settings
                .map { it.maps.tileMagnification }
                .stateIn(viewModelScope, SharingStarted.Eagerly, settingsStore.settings.value.maps.tileMagnification)
        val sources: StateFlow<List<TileSource>> = repository.sources
        val offline: StateFlow<Boolean> = offlineMode.enabled

        /** Workspaces saved by the user (the built-in presets are `Workspaces.builtin`). */
        val savedWorkspaces: StateFlow<List<Workspace>> = workspaceStore.workspaces

        /**
         * The favorites: built-in presets the user kept, then the saved workspaces; « Rando Hiver » follows the
         * bulletin while the bulletins are set (spec § 5.9).
         */
        val favorites: StateFlow<List<Workspace>> = workspaceStore.favorites

        /** Ids of the built-in presets the user deleted (they can be shown again). */
        val hiddenBuiltins: StateFlow<Set<String>> = workspaceStore.hiddenBuiltins

        private val mutableCoverage = MutableStateFlow(false)

        /** True while the stored-coverage overlay is shown. */
        val coverage: StateFlow<Boolean> = mutableCoverage.asStateFlow()

        private val mutablePreview = MutableStateFlow<ImportPreview?>(null)

        /** Non-null while the import confirmation dialog is open. */
        val importPreview: StateFlow<ImportPreview?> = mutablePreview.asStateFlow()

        private val mutableMessages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
        val messages: SharedFlow<UiMessage> = mutableMessages.asSharedFlow()

        init {
            offlineMode.set(mutableState.value.offline)
            viewModelScope.launch {
                mutableState.debounce(SAVE_DELAY_MS).collect { value ->
                    withContext(Dispatchers.IO) {
                        catchExpected("map.state.save", IOException::class) { store.save(value) }
                    }
                }
            }
            viewModelScope.launch {
                offlineMode.enabled.collect { value -> mutableState.update { it.copy(offline = value) } }
            }
            // The France file of the antennas, once the « Réseau mobile » layer is in the stack (P41.12.2, spec § 2.1):
            // looked at again when the stack or the offline mode changes.
            viewModelScope.launch {
                combine(
                    mutableState.map { s ->
                        s.stack.layers.any { it.sourceId == DataSet.NETWORK.sourceId }
                    },
                    offlineMode.enabled,
                ) {
                    network,
                    offline,
                    ->
                    network && !offline
                }.distinctUntilChanged().collect { due -> if (due) withContext(Dispatchers.IO) { antennas.ensure() } }
            }
            // « Rando Hiver » follows the bulletin while the bulletins are set (P41.1.8.5, spec § 5.9).
            viewModelScope.launch {
                settingsStore.settings
                    .map { it.avalanche.bulletinsSet }
                    .distinctUntilChanged()
                    .collect(workspaceStore::setBulletins)
            }
        }

        /** A state saved before a built-in map was retired, with its maps put back (ADR-063). */
        private fun WorkState.withoutRetiredMaps(): WorkState {
            val known = { id: String -> repository.find(id) != null }
            return copy(
                stack = Workspaces.replaceRetired(stack, known),
                recentBases = recentBases.filter(known).ifEmpty { listOf("osm") },
            )
        }

        /** A base map is a visible-background source: not a transparent overlay and not elevation data. */
        fun isBase(sourceId: String): Boolean {
            val source = repository.find(sourceId) ?: return false
            return !source.isLayer && source.type != "dem"
        }

        fun setCamera(camera: CameraState) = mutableState.update { it.withCamera(camera) }

        /** Changes each time quiet zones are stored (P41.13.1): the legend reads its date again. */
        val quietZonesVersion: StateFlow<Long> = quietZones.version

        /**
         * Asks Biodiv'Sports for the quiet zones of [area], the screen, while the layer is visible (spec § 3.5: the only
         * download that happens alone; at most one request per cell and per day, nothing offline).
         */
        fun refreshQuietZones(area: LonLatBox) {
            viewModelScope.launch(Dispatchers.IO) { quietZones.refresh(area) }
        }

        /**
         * The quiet zone drawn at [lat], [lon] with the settings [params] of its layer (spec § 3.4), or `null`: a zone in
         * force first, then a regulated area, then a zone out of its period.
         */
        suspend fun quietZoneAt(
            lat: Double,
            lon: Double,
            params: DataParams,
        ): QuietZone? =
            withContext(Dispatchers.IO) {
                val month = QuietParams.month(params) ?: LocalDate.now().monthValue
                val practices = QuietParams.practices(params).mapNotNull { it.toIntOrNull() }.toSet()
                quietZones
                    .zonesIn(LonLatBox(lon, lat, lon, lat))
                    .filter { it.shape.contains(lon, lat) }
                    .map { it to QuietLook.of(it, month, practices) }
                    .filter { it.second != QuietLook.HIDDEN }
                    .minByOrNull { (_, look) ->
                        listOf(QuietLook.ACTIVE, QuietLook.RULE, QuietLook.OTHER_SEASON).indexOf(look)
                    }
                    ?.first
            }

        /** The names of the practices of Biodiv'Sports, by id, and the date of the data at [lat], [lon]. */
        suspend fun quietFacts(
            lat: Double,
            lon: Double,
        ): Pair<Map<Int, String>, Long?> =
            withContext(Dispatchers.IO) {
                // A base that cannot be read leaves the row without its date (the reason goes to the log).
                catchExpected("donnees.quietude.lecture", SQLiteException::class) {
                    quietZones.practices().associate { it.id to it.name } to quietZones.dataTimeAt(lon, lat)
                }.getOrDefault(emptyMap<Int, String>() to null)
            }

        /** The quiet zones stored in the cell under ([lat], [lon]): « Aucune zone ici » when 0 (spec § 3.5). */
        suspend fun quietZonesHere(
            lat: Double,
            lon: Double,
        ): Int? =
            withContext(Dispatchers.IO) {
                catchExpected("donnees.quietude.lecture", SQLiteException::class) {
                    quietZones.zonesIn(DataGrid.boxOf(DataGrid.cellAt(lon, lat))).size
                }.getOrNull()
            }

        /** « Mettre à jour » of the quiet zones (spec § 6): the cells of [area] asked again now. */
        fun updateQuietZones(area: LonLatBox) {
            viewModelScope.launch(Dispatchers.IO) { quietZones.refresh(area, QuietZones.MAX_AREA_CELLS, force = true) }
        }

        /**
         * What the network layer has at ([lat], [lon]) (spec § 4.1): computed levels, an ARCEP map, and the dates of
         * the antennas and of the ARCEP maps.
         */
        suspend fun networkFacts(
            lat: Double,
            lon: Double,
        ): NetworkFacts =
            withContext(Dispatchers.IO) {
                val x = floor(ReliefMath.pixelX(lon, CoverageScan.ZOOM) / CoverageScan.SIZE).toInt()
                val y = floor(ReliefMath.pixelY(lat, CoverageScan.ZOOM) / CoverageScan.SIZE).toInt()
                NetworkFacts(
                    computedHere = networkLevels.has(x, y),
                    arcepHere = arcep.hasTile(x, y),
                    antennasDate = networkLevels.fileDate() ?: antennas.fileDate(),
                    arcepDate = arcep.index()?.date,
                )
            }

        /**
         * The network line of the centre point (P41.12.8, spec § 4.8): the class of each operator under ([lat], [lon]),
         * for the use of [params], [operator] being the one the layer shows.
         */
        suspend fun centerNetwork(
            lat: Double,
            lon: Double,
            params: DataParams,
            operator: NetworkParams.Operator,
        ): CenterNetworkFacts =
            withContext(Dispatchers.IO) {
                val use = NetworkParams.use(params)
                CenterNetworkFacts(
                    operator,
                    NetworkParams.Operator.entries.associateWith {
                        NetworkAtPoint.classAt(lon, lat, it, use, networkLevels::get)
                    },
                )
            }

        /** « Réseau le plus proche » (P41.12.8): the nearest cell where [operator] reaches « moyen », 5 km at most. */
        suspend fun nearestNetwork(
            lat: Double,
            lon: Double,
            params: DataParams,
            operator: NetworkParams.Operator,
        ): NetworkAtPoint.Found? =
            withContext(Dispatchers.Default) {
                val read = HashMap<Long, CoverageTile?>()
                NetworkAtPoint.nearest(lon, lat, operator, NetworkParams.use(params), { x, y ->
                    read.getOrPut((x.toLong() shl 32) or (y.toLong() and 0xFFFF_FFFFL)) { networkLevels.get(x, y) }
                })
            }

        /** The supports of the ANFR in [area] (P41.12.5), kept for the sheet of the one tapped. */
        suspend fun antennasIn(area: LonLatBox): List<AntennaSite> =
            withContext(Dispatchers.IO) { antennas.sitesIn(area) }.also { sites ->
                shownSites =
                    sites.associateBy { it.supportId }
            }

        @Volatile private var shownSites: Map<Long, AntennaSite> = emptyMap()

        /** The support [id] drawn on the map, and the date of the file of the ANFR. */
        suspend fun antennaSite(id: Long): Pair<AntennaSite, LocalDate?>? =
            shownSites[id]?.let { site -> site to withContext(Dispatchers.IO) { antennas.fileDate() } }

        /** The date of the quiet zones of [area] (spec § 5.5), or `null` when there is no data there. */
        suspend fun quietDataTime(area: LonLatBox): Long? = withContext(Dispatchers.IO) { quietZones.dataTime(area) }

        fun addLayer(sourceId: String) {
            val source = repository.find(sourceId) ?: return
            mutableState.update { state ->
                val stack = state.stack.add(sourceId, opacity = source.opacity / PERCENT)
                // A data layer starts with the settings of its data set (P41.12: the network in « Produit »).
                val added = stack.layers.last()
                state.withStack(stack.update(added.id) { DataLayers.initial(it, source) })
            }
        }

        /** The settings of the data layer [id] (P41.12, P41.13): the defaults leave nothing in the stack. */
        fun setDataParams(
            id: String,
            params: DataParams,
        ) = mutableState.update { state ->
            state.withStack(state.stack.update(id) { it.copy(dataParams = params.encode()) })
        }

        fun removeLayer(id: String) = mutableState.update { it.withStack(it.stack.remove(id)) }

        /** Puts back a stack taken before a change: « Annuler » of « Carte affichée » (P29.6). */
        fun restoreStack(stack: LayerStack) = mutableState.update { it.withStack(stack) }

        /** "Stop displaying the others": keeps only the layer [id] in the stack. */
        fun removeOtherLayers(id: String) = mutableState.update { it.withStack(it.stack.removeOthers(id)) }

        /** Takes every layer of the map [sourceId] off the stack. */
        fun hideSource(sourceId: String) {
            mutableState.update { current ->
                val ids = current.stack.layers.filter { it.sourceId == sourceId }.map { it.id }
                current.withStack(ids.fold(current.stack) { stack, id -> stack.remove(id) })
            }
        }

        fun setInverted(
            id: String,
            inverted: Boolean,
        ) = mutableState.update { it.withStack(it.stack.setInverted(id, inverted)) }

        fun setHue(
            id: String,
            hue: Float,
        ) = mutableState.update { it.withStack(it.stack.setHue(id, hue)) }

        fun resetColors(id: String) = mutableState.update { it.withStack(it.stack.resetColors(id)) }

        fun setBlend(
            id: String,
            blend: BlendMode,
        ) = mutableState.update { it.withStack(it.stack.setBlend(id, blend)) }

        /** The tint of [id] (P26.4): a colour `0xRRGGBB` (`null` = none) at [strength] (0..1). */
        fun setTint(
            id: String,
            tint: Int?,
            strength: Float,
        ) = mutableState.update { it.withStack(it.stack.setTint(id, tint, strength)) }

        fun moveLayerUp(id: String) = mutableState.update { it.withStack(it.stack.moveUp(id)) }

        fun moveLayerDown(id: String) = mutableState.update { it.withStack(it.stack.moveDown(id)) }

        fun setVisible(
            id: String,
            visible: Boolean,
        ) = mutableState.update { it.withStack(it.stack.setVisible(id, visible)) }

        fun setOpacity(
            id: String,
            opacity: Float,
        ) = mutableState.update { it.withStack(it.stack.setOpacity(id, opacity)) }

        /** Display range of a layer in displayed zoom, inclusive; `null` = no limit (feature N3). */
        fun setZoomRange(
            id: String,
            min: Int?,
            max: Int?,
        ) = mutableState.update { it.withStack(it.stack.setZoomRange(id, min, max)) }

        /** Elevation band of a layer in metres, inclusive; `null` = no limit (P20). */
        fun setElevationRange(
            id: String,
            min: Int?,
            max: Int?,
            logic: RangeLogic,
        ) = mutableState.update { it.withStack(it.stack.setElevationRange(id, min, max, logic)) }

        /** Slope band of a layer in whole degrees, inclusive; `null` = no limit (P41.1). */
        fun setSlopeRange(
            id: String,
            min: Int?,
            max: Int?,
        ) = mutableState.update { it.withStack(it.stack.setSlopeRange(id, min, max)) }

        /** Aspects a layer is drawn on (8 bits, N = 1 … NW = 128, 0 = all, P41.1). */
        fun setAspects(
            id: String,
            aspects: Int,
        ) = mutableState.update { it.withStack(it.stack.setAspects(id, aspects)) }

        fun setSnowLine(
            id: String,
            on: Boolean,
        ) = mutableState.update { it.withStack(it.stack.setSnowLine(id, on)) }

        /** The zone a layer is drawn in or out of (P41.2.3), `null` to take it away. */
        fun setZone(
            id: String,
            zone: ZoneCondition?,
        ) = mutableState.update { it.withStack(it.stack.setZone(id, zone)) }

        fun setSeason(
            id: String,
            season: Season?,
        ) = mutableState.update { it.withStack(it.stack.setSeason(id, season)) }

        fun setBulletinOpacity(
            id: String,
            on: Boolean,
        ) = mutableState.update { it.withStack(it.stack.setBulletinOpacity(id, on)) }

        /**
         * Replaces the layer stack with [workspace]; layers whose map is not available here are left out. The welcome
         * of the tutorial applies it without saying so ([announce] false, P41.17.2): the map shows at once behind.
         */
        fun applyWorkspace(
            workspace: Workspace,
            announce: Boolean = true,
        ) {
            // A map hidden from the list (F3) is left out like a missing one: « Cartes indisponibles ignorées ».
            val hidden = settingsStore.settings.value.maps.hiddenMaps
            val applied =
                workspace.toStack { id ->
                    repository.find(id)?.isSupported == true && !MapCatalog.isHidden(id, hidden, repository::isImported)
                }
            mutableState.update { current ->
                val next = current.withStack(applied.stack).withFavorite(workspace.id)
                applied.stack.baseLayer(::isBase)?.let { next.withBaseUsed(it.sourceId) } ?: next
            }
            if (announce) mutableMessages.tryEmit(UiMessage(R.string.workspace_applied, listOf(workspace.name)))
            if (applied.skipped.isNotEmpty()) {
                mutableMessages.tryEmit(UiMessage(R.string.workspace_skipped, listOf(applied.skipped.size)))
            }
        }

        /**
         * Saves the current layer stack, with its zoom ranges, as a new workspace called [name]: the favorite the stack
         * now comes from.
         */
        fun saveWorkspace(name: String) {
            if (name.isBlank()) return
            val workspace = Workspace.of(WorkspaceStore.newId(), name.trim(), mutableState.value.stack)
            viewModelScope.launch(Dispatchers.IO) { workspaceStore.save(workspace) }
            mutableState.update { it.withFavorite(workspace.id) }
            mutableMessages.tryEmit(UiMessage(R.string.workspace_saved, listOf(workspace.name)))
        }

        /**
         * « Mettre à jour »: [favorite] takes the current stack, under its id and name (P25.9, ADR-108); a built-in
         * one becomes the user's version of it.
         */
        fun updateFavorite(favorite: Workspace) {
            val updated = Workspace.of(favorite.id, favorite.name, mutableState.value.stack)
            viewModelScope.launch(Dispatchers.IO) { workspaceStore.save(updated) }
            mutableState.update { it.withFavorite(favorite.id) }
        }

        /** « Renommer » (P25.5): [favorite] under [name], its maps unchanged; « Annuler » is [revertFavorite]. */
        fun renameFavorite(
            favorite: Workspace,
            name: String,
        ) {
            if (name.isBlank()) return
            viewModelScope.launch(Dispatchers.IO) { workspaceStore.save(Favorites.renamed(favorite, name)) }
        }

        /** Puts back [previous], the version of a favourite before « Mettre à jour »: « Annuler » of the snackbar. */
        fun revertFavorite(previous: Workspace) {
            viewModelScope.launch(Dispatchers.IO) { workspaceStore.save(previous) }
        }

        /** « Rétablir l'original » of a built-in favourite the user updated (ADR-108). */
        fun restoreOriginalWorkspace(id: String) {
            viewModelScope.launch(Dispatchers.IO) { workspaceStore.restoreOriginal(id) }
        }

        fun deleteWorkspace(id: String) {
            viewModelScope.launch(Dispatchers.IO) { workspaceStore.delete(id) }
        }

        /** Brings back the favourite [workspace] just deleted: « Annuler » of the snackbar (P29.3). */
        fun restoreWorkspace(workspace: Workspace) {
            viewModelScope.launch(Dispatchers.IO) {
                if (workspace.isBuiltin) workspaceStore.unhide(workspace.id) else workspaceStore.save(workspace)
            }
        }

        /** Shows again the built-in favorites the user deleted. */
        fun restoreBuiltinWorkspaces() {
            viewModelScope.launch(Dispatchers.IO) { workspaceStore.restoreBuiltins() }
        }

        fun setAdjustments(
            id: String,
            contrast: Float,
            brightness: Float,
            saturation: Float,
        ) = mutableState.update { it.withStack(it.stack.setAdjustments(id, contrast, brightness, saturation)) }

        /** Shows [sourceId] alone, as the map of a first launch (the welcome of the tutorial, P41.17.2). */
        fun showOnlyMap(sourceId: String) =
            mutableState.update { current ->
                current.withStack(LayerStack().add(sourceId)).withFavorite(null).withBaseUsed(sourceId)
            }

        /** Puts [sourceId] in place of the current base map and remembers the previous one for the quick swap. */
        fun replaceBase(sourceId: String) {
            mutableState.update { current ->
                val newStack = current.stack.replaceBase(sourceId, ::isBase)
                current.withStack(newStack).withBaseUsed(sourceId)
            }
        }

        /** Quick swap between the two last base maps. */
        fun swapBase() {
            val target = mutableState.value.swapTarget() ?: return
            replaceBase(target)
        }

        fun setOffline(value: Boolean) = offlineMode.set(value)

        /** Changes a setting from the main menu; the settings screen reads the same store. */
        fun updateSettings(transform: (AppSettings) -> AppSettings) = settingsStore.update(transform)

        /** A download of [shape] for the visible layers, with the display range of each (feature N3). */
        fun pendingZone(
            shape: ZoneShape,
            minZoom: Int,
            maxZoom: Int,
        ): PendingZone {
            val visible = mutableState.value.stack.layers.filter { it.visible }
            val limits =
                visible
                    .filter { it.displayMinZoom != null || it.displayMaxZoom != null }
                    .associate { it.sourceId to ZoomLimit(it.displayMinZoom, it.displayMaxZoom) }
            return PendingZone(shape, visible.map { it.sourceId }, minZoom, maxZoom, limits)
        }

        fun setCoverage(value: Boolean) {
            mutableCoverage.value = value
        }

        /** Reads an `.aqx` text and opens the confirmation dialog (or reports why it cannot be imported). */
        fun previewImport(
            text: String,
            fileName: String?,
        ) {
            try {
                mutablePreview.value = repository.preview(text, fileName)
            } catch (e: SourceImportException) {
                Problems.expected("map.import.preview", e, "file" to fileName)
                mutableMessages.tryEmit(UiMessage(R.string.import_failed, listOf(e.message.orEmpty())))
            }
        }

        /** Shows a message in the snackbar of the map screen. */
        fun notify(
            @StringRes resId: Int,
            vararg args: Any,
        ) {
            mutableMessages.tryEmit(UiMessage(resId, args.toList()))
        }

        fun reportImportReadError(reason: String) {
            mutableMessages.tryEmit(UiMessage(R.string.import_failed, listOf(reason)))
        }

        fun dismissImport() {
            mutablePreview.value = null
        }

        fun confirmImport(
            policy: DuplicatePolicy,
            selectedIds: Set<String>,
        ) {
            val preview = mutablePreview.value ?: return
            mutablePreview.value = null
            viewModelScope.launch {
                val outcome = withContext(Dispatchers.IO) { repository.import(preview, policy, selectedIds) }
                val count = outcome.added.size + outcome.replaced.size
                mutableMessages.tryEmit(UiMessage(R.string.import_done, listOf(count)))
            }
        }

        fun deleteSource(id: String) {
            if (repository.delete(id)) hideSource(id)
        }

        fun isImported(id: String): Boolean = repository.isImported(id)

        private companion object {
            const val SAVE_DELAY_MS = 400L
            const val PERCENT = 100f
        }
    }
