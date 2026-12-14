package fr.toolmap.maps

import android.database.sqlite.SQLiteException
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.geo.Bounds
import fr.toolmap.core.maps.AreaCorner
import fr.toolmap.core.maps.AreaSelection
import fr.toolmap.core.maps.PurgeZooms
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.data.storage.AreaFigures
import fr.toolmap.data.storage.PurgeOutcome
import fr.toolmap.data.storage.StorageManager
import fr.toolmap.storage.AreaPurge
import fr.toolmap.storage.PurgeProgress
import fr.toolmap.storage.TilePurgeScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * One storage offered by « Effacer une zone »: its maps' names, how many maps share it, whether it is checked, its
 * stored zooms and its tiles in the frame (`null` while counted).
 */
data class PurgeRow(
    val storageId: String,
    val name: String,
    val sharedBy: Int,
    val checked: Boolean,
    val zooms: Set<Int>,
    val figures: AreaFigures? = null,
)

/**
 * State of « Effacer une zone » (`docs/specs/library-create-purge.md` § 2, Q15 A, preview `12-purge-A.png`): the frame,
 * the storages that have tiles in it (the one it was opened for first, checked), the zooms between [zoomFloor] and
 * [zoomCeiling] (the stored ones of the checked storages), what the checked storages hold in the frame at those zooms
 * (`null` while counted), and the erasing once started.
 */
data class PurgeAreaUi(
    val selection: AreaSelection,
    val rows: List<PurgeRow>,
    val zooms: IntRange,
    val zoomFloor: Int,
    val zoomCeiling: Int,
    val figures: AreaFigures? = null,
    val progress: PurgeProgress? = null,
) {
    val checked: List<PurgeRow> get() = rows.filter { it.checked }

    val canErase: Boolean get() = progress == null && (figures?.tiles ?: 0L) > 0L && checked.isNotEmpty()

    /** The number of maps that lose the tiles besides the ones named: a shared storage says so in the confirmation. */
    val sharedBy: Int get() = checked.maxOfOrNull { it.sharedBy } ?: 1
}

/**
 * Behind « Effacer une zone »: opened from the storage screen for one storage, it follows the frame and the zooms,
 * counts the tiles of each storage in the frame, and starts the erasing in the background ([TilePurgeScheduler]).
 */
@OptIn(FlowPreview::class)
class PurgeAreaController(
    private val scope: CoroutineScope,
    private val storage: StorageManager,
    private val purges: TilePurgeScheduler,
) {
    private val mutableUi = MutableStateFlow<PurgeAreaUi?>(null)
    val ui: StateFlow<PurgeAreaUi?> = mutableUi.asStateFlow()

    private val mutableAsked = MutableStateFlow<String?>(null)

    /** The storage the storage screen asked to erase a zone of, until the map opens the frame. */
    val asked: StateFlow<String?> = mutableAsked.asStateFlow()

    /** Each erasing finished. */
    val results: SharedFlow<PurgeOutcome> = purges.results

    init {
        scope.launch {
            mutableUi
                .map { ui ->
                    ui?.let { Count(it.selection, it.rows.map(PurgeRow::storageId), it.checkedIds(), it.zooms) }
                }
                .distinctUntilChanged()
                .debounce(COUNT_DEBOUNCE_MS)
                .collect { count -> if (count != null) recount(count) }
        }
        scope.launch {
            purges.progress.collect { progress -> mutableUi.update { it?.copy(progress = progress) } }
        }
    }

    fun ask(storageId: String) {
        mutableAsked.value = storageId
    }

    /** Opens the frame over the upper part of [visible], for the storage asked. */
    fun open(visible: ZoneShape.Rectangle) {
        val storageId = mutableAsked.value ?: return
        mutableAsked.value = null
        val upper =
            ZoneShape.Rectangle(
                visible.west,
                visible.north - (visible.north - visible.south) * UPPER_PART,
                visible.east,
                visible.north,
            )
        val selection = AreaSelection.centered(upper, START_FRACTION)
        scope.launch {
            val usages =
                withContext(Dispatchers.IO) {
                    catchExpected("maps.purge.usage", SQLiteException::class, IllegalStateException::class) {
                        storage.usage()
                    }.getOrDefault(emptyList())
                }
            // The storage asked first, then the others: shown once they have tiles in the frame.
            val rows =
                usages
                    .sortedBy { if (it.sourceId == storageId) 0 else 1 }
                    .map {
                        PurgeRow(
                            it.sourceId,
                            it.name,
                            it.usedBy.size.coerceAtLeast(1),
                            it.sourceId == storageId,
                            it.perZoom.keys,
                        )
                    }
            val first = rows.firstOrNull { it.storageId == storageId } ?: return@launch
            val zooms = PurgeZooms.defaultRange(selection, first.zooms) ?: return@launch
            mutableUi.value =
                PurgeAreaUi(
                    selection = selection,
                    rows = rows,
                    zooms = zooms,
                    zoomFloor = first.zooms.min(),
                    zoomCeiling = first.zooms.max(),
                )
        }
    }

    fun close() {
        mutableUi.value = null
    }

    fun dragCorner(
        corner: AreaCorner,
        lat: Double,
        lon: Double,
    ) = mutableUi.update { ui ->
        val moved = ui?.selection?.drag(corner, lat, lon)
        if (ui == null || ui.progress != null ||
            moved == ui.selection
        ) {
            ui
        } else {
            ui.copy(selection = moved!!, figures = null)
        }
    }

    fun setZooms(range: IntRange) =
        mutableUi.update { ui ->
            if (ui == null || ui.progress != null) return@update ui
            val clamped =
                range.first.coerceIn(ui.zoomFloor, ui.zoomCeiling)..range.last.coerceIn(ui.zoomFloor, ui.zoomCeiling)
            if (clamped == ui.zooms || clamped.isEmpty()) ui else ui.copy(zooms = clamped, figures = null)
        }

    fun setChecked(
        storageId: String,
        checked: Boolean,
    ) = mutableUi.update { ui ->
        if (ui == null || ui.progress != null) return@update ui
        val rows = ui.rows.map { if (it.storageId == storageId) it.copy(checked = checked) else it }
        val zooms = rows.filter { it.checked }.flatMap { it.zooms }
        if (zooms.isEmpty()) {
            ui.copy(rows = rows, figures = AreaFigures.NONE)
        } else {
            val floor = zooms.min()
            val ceiling = zooms.max()
            ui.copy(
                rows = rows,
                zoomFloor = floor,
                zoomCeiling = ceiling,
                zooms = ui.zooms.first.coerceIn(floor, ceiling)..ui.zooms.last.coerceIn(floor, ceiling),
                figures = null,
            )
        }
    }

    /** « Confirmer »: the erasing starts in the background; the sheet shows its progress. */
    fun erase() {
        val ui = mutableUi.value ?: return
        if (!ui.canErase) return
        val area = with(ui.selection) { Bounds(west, south, east, north) }
        mutableUi.value = ui.copy(progress = PurgeProgress(0, ui.figures?.tiles?.toInt() ?: 0))
        purges.start(AreaPurge(ui.checked.map { it.storageId }, area, ui.zooms))
    }

    private suspend fun recount(count: Count) {
        val area = with(count.selection) { Bounds(west, south, east, north) }
        val perStorage =
            withContext(Dispatchers.IO) {
                count.storageIds.associateWith { id ->
                    catchExpected("maps.purge.count", SQLiteException::class, IllegalStateException::class) {
                        storage.areaFigures(id, area, count.zooms)
                    }.getOrDefault(AreaFigures.NONE)
                }
            }
        mutableUi.update { ui ->
            if (ui == null || !count.matches(ui)) return@update ui
            val rows = ui.rows.map { it.copy(figures = perStorage[it.storageId]) }
            val total =
                rows.filter { it.checked }.fold(AreaFigures.NONE) { sum, row ->
                    sum +
                        (row.figures ?: AreaFigures.NONE)
                }
            ui.copy(rows = rows, figures = total)
        }
    }

    private fun PurgeAreaUi.checkedIds() = checked.map { it.storageId }

    private data class Count(
        val selection: AreaSelection,
        val storageIds: List<String>,
        val checked: List<String>,
        val zooms: IntRange,
    ) {
        fun matches(ui: PurgeAreaUi) =
            ui.selection == selection && ui.zooms == zooms && ui.checked.map { it.storageId } == checked
    }

    private companion object {
        const val COUNT_DEBOUNCE_MS = 250L
        const val UPPER_PART = 0.55
        const val START_FRACTION = 0.7
    }
}

/** The storages a sheet lists: the checked ones, and the others that have tiles in the frame. */
fun PurgeAreaUi.shownRows(): List<PurgeRow> = rows.filter { it.checked || (it.figures?.tiles ?: 0L) > 0L }
