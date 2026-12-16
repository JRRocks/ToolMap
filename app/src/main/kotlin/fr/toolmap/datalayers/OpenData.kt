package fr.toolmap.datalayers

import fr.toolmap.core.datalayer.DataArea
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.data.datasets.QuietZones
import fr.toolmap.data.download.ZoneJobStore
import fr.toolmap.di.DataLayerModule
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/** What the open data weigh on the device and how old they are: the « Données ouvertes » line of « Stockage ». */
data class OpenDataFigures(
    /** The quiet zones of wildlife: bytes, and the date of the data of the saved zones (`null`: none saved). */
    val quietBytes: Long = 0L,
    val quietTime: Long? = null,
    /** The mobile network: antennas, computed levels and ARCEP maps; the date of the file of the antennas. */
    val networkBytes: Long = 0L,
    val antennasDate: LocalDate? = null,
) {
    val isEmpty: Boolean get() = quietBytes == 0L && networkBytes == 0L
}

/**
 * The open data of the saved zones (P41.12.6, spec § 6, aperçu 21-stockage-donnees): their weight and date, and
 * « Mettre à jour », which asks the quiet zones of the saved zones again and computes their network again when the
 * file of the antennas changed. Blocking or suspending: called off the main thread.
 */
@Singleton
class OpenData
    @Inject
    constructor(
        private val quietZones: QuietZones,
        private val network: NetworkWork,
        private val jobs: ZoneJobStore,
    ) {
        /** Offline, nothing can be asked again. */
        val offline: StateFlow<Boolean> get() = network.offlineMode

        fun figures(): OpenDataFigures =
            OpenDataFigures(
                quietBytes = quietZones.bytes(),
                quietTime = quietZones.dataTime(DataLayerModule.keptCells(jobs.jobs.value, DataSet.QUIET_ZONES)),
                networkBytes = network.bytes(),
                antennasDate = network.antennasDate(),
            )

        /** Returns whether everything could be fetched. */
        suspend fun update(): Boolean {
            val saved = jobs.jobs.value
            for (job in saved.filter { DataSet.QUIET_ZONES.key in it.request.dataSets }) {
                quietZones.refresh(DataArea.boxOf(job.request.shape), QuietZones.MAX_AREA_CELLS, force = true)
            }
            val computed =
                saved
                    .filter { DataSet.NETWORK.key in it.request.dataSets && !it.request.networkArcep }
                    .map { DataArea.boxOf(it.request.shape) }
            return network.updateZones(computed).failure == null
        }
    }
