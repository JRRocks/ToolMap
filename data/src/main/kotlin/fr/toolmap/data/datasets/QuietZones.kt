package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.quiet.ParsedZone
import fr.toolmap.core.quiet.QuietFormatException
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.core.quiet.QuietZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/** The quiet zones a saved zone keeps: how many, what they weigh, when they were asked. */
data class QuietAreaFigures(
    val zones: Int,
    val bytes: Long,
    val dataTime: Long,
)

/** Where the zones come from: the service, or a fake one in the tests. */
interface QuietZoneSource {
    /** Every zone of [cell], whatever its period. @throws IOException, [QuietFormatException] */
    fun zonesOf(cell: DataCell): List<ParsedZone>

    /** The practices of the service. @throws IOException, [QuietFormatException] */
    fun practices(): List<QuietPractice>
}

/** The quiet zones stored on the device over an area: what the route panel checks a route against (P41.13.4). */
fun interface QuietZoneLookup {
    /** The zones stored whose rectangle meets [area]. Blocking: called off the main thread. */
    fun zonesIn(area: LonLatBox): List<QuietZone>

    companion object {
        /** No zone anywhere: a test, or a device without the data. */
        val NONE: QuietZoneLookup = QuietZoneLookup { emptyList() }
    }
}

/**
 * The quiet zones for wildlife of ToolMap (P41.13.1, spec § 3.3 and § 3.5): what the store holds, and the zones of the
 * screen asked to the service while the layer is visible and the app online, by cells of the index, **at most one
 * request per cell and per day** (a failure waits an hour before the next try). What was seen online out of a saved
 * zone is a cache, forgotten after 7 days. The whole cell is asked again rather than `updated_after`: that one would
 * not tell the zones taken off by Biodiv'Sports, and a cell weighs a few KB. Blocking: called off the main thread.
 */
class QuietZones(
    private val store: () -> QuietZoneStore,
    private val source: QuietZoneSource,
    private val isOffline: () -> Boolean,
    private val now: () -> Long = System::currentTimeMillis,
    /** The cells of the saved zones that keep the zones (P41.13.3, spec § 6): never forgotten after 7 days. */
    private val keptCells: () -> Set<DataCell> = { emptySet() },
) : QuietZoneLookup {
    private val failedAt = ConcurrentHashMap<DataCell, Long>()
    private val changes = MutableStateFlow(0L)
    private var practicesAt = 0L

    /** Goes up each time zones are stored: the layer redraws its tiles, the legend reads its date again. */
    val version: StateFlow<Long> = changes.asStateFlow()

    /**
     * Asks the service for the cells of [area] not asked for a day, unless offline or the area is too wide (zoomed out
     * on a whole country: nothing is asked, and nothing drawn there will need it before the user zooms in). Returns the
     * number of cells stored. A saved zone asks for its own cells with a wider [maxCells] (P41.13.3).
     */
    fun refresh(
        area: LonLatBox,
        maxCells: Int = MAX_CELLS,
        /** « Mettre à jour » of the user (spec § 6): every cell of [area] asked again now. */
        force: Boolean = false,
    ): Int {
        if (isOffline() || !area.isValid) return 0
        val cells = DataGrid.cellsOf(area)
        if (cells.size > maxCells) return 0
        val time = now()
        var stored = 0
        val s = store()
        for (cell in cells) {
            val fetched = s.fetchedAt(cell)
            if (!force && fetched != null && time - fetched < DAY_MILLIS) continue
            if (!force && (failedAt[cell] ?: Long.MIN_VALUE) > time - RETRY_MILLIS) continue
            try {
                s.putCell(cell, source.zonesOf(cell), time)
                failedAt.remove(cell)
                stored++
            } catch (e: IOException) {
                failedAt[cell] = time
                Problems.expected("donnees.quietude.telechargement", e)
            } catch (e: QuietFormatException) {
                failedAt[cell] = time
                Problems.expected("donnees.quietude.format", e)
            }
        }
        if (stored > 0) {
            refreshPractices(s, time)
            s.purge(before = time - CACHE_MILLIS, keep = keptCells())
            changes.value = time
        }
        return stored
    }

    private fun refreshPractices(
        s: QuietZoneStore,
        time: Long,
    ) {
        if (time - practicesAt < PRACTICES_MILLIS && s.practices().isNotEmpty()) return
        try {
            val practices = source.practices()
            if (practices.isNotEmpty()) s.putPractices(practices)
            practicesAt = time
        } catch (e: IOException) {
            Problems.expected("donnees.quietude.pratiques", e)
        } catch (e: QuietFormatException) {
            Problems.expected("donnees.quietude.pratiques", e)
        }
    }

    /** The zones stored whose rectangle meets [area]. */
    override fun zonesIn(area: LonLatBox): List<QuietZone> = store().zonesIn(area)

    /** The date of the data of [area] (spec § 3.3 and § 5.5): the oldest of its cells, `null` when one has none. */
    fun dataTime(area: LonLatBox): Long? = store().dataTime(DataGrid.cellsOf(area))

    /** The date of the data at [lon], [lat]: the cell under it. */
    fun dataTimeAt(
        lon: Double,
        lat: Double,
    ): Long? = store().fetchedAt(DataGrid.cellAt(lon, lat))

    fun practices(): List<QuietPractice> = store().practices()

    /** What the zones weigh on the device (« Stockage », spec § 6). */
    fun bytes(): Long = store().let { if (it.isEmpty()) 0L else it.bytes() }

    /** The date of the data of the saved zones (« Stockage »): the oldest of [cells], `null` when one has none. */
    fun dataTime(cells: Collection<DataCell>): Long? = if (cells.isEmpty()) null else store().dataTime(cells.toList())

    /**
     * What a zone to save over [area] keeps (« Enregistrer une zone », spec § 6): its zones and their weight, the date
     * of the data, or `null` when a cell of [area] has none yet (the service was not reached).
     */
    fun figures(area: LonLatBox): QuietAreaFigures? {
        val s = store()
        val time = s.dataTime(DataGrid.cellsOf(area)) ?: return null
        val (count, bytes) = s.weightIn(area)
        return QuietAreaFigures(count, bytes, time)
    }

    companion object {
        const val DAY_MILLIS = 24L * 3600 * 1000
        private const val RETRY_MILLIS = 3600L * 1000
        private const val CACHE_MILLIS = 7 * DAY_MILLIS
        private const val PRACTICES_MILLIS = 30 * DAY_MILLIS

        /** About two screens of a phone at zoom 9: wider, nothing is asked. */
        const val MAX_CELLS = 16

        /** A saved zone: up to a département or two (≈ 150 km square); wider, its zones are not asked. */
        const val MAX_AREA_CELLS = 36
    }
}
