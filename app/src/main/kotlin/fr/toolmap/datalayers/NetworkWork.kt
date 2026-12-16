package fr.toolmap.datalayers

import fr.toolmap.core.datalayer.DataArea
import fr.toolmap.core.datalayer.DataSet
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.network.CoverageScan
import fr.toolmap.core.problem.Problems
import fr.toolmap.data.datasets.AntennaFiles
import fr.toolmap.data.datasets.ArcepFiles
import fr.toolmap.data.datasets.NetworkCompute
import fr.toolmap.data.datasets.NetworkLevelStore
import fr.toolmap.data.datasets.NetworkTileRenderer
import fr.toolmap.data.download.ZoneJobStore
import fr.toolmap.data.relief.DemReliefSampler
import fr.toolmap.data.tiles.BitmapElevationMasker
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.data.tiles.TileStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.OkHttpClient
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * What the mobile network layer does on demand (P41.12.6, spec § 3.5, choice 7 a: nothing is fetched alone):
 * « Calculer ici » computes the levels of the screen with the elevations of the screen and of 30 km around, fetched
 * for the computation and not kept; « Télécharger » adds the ARCEP tiles of the screen. Both run in the background of
 * the application, one at a time; when they are done, the network tiles are drawn again ([State.generation]).
 */
@Singleton
class NetworkWork
    @Inject
    constructor(
        private val antennas: AntennaFiles,
        private val arcep: ArcepFiles,
        private val levels: NetworkLevelStore,
        private val tiles: NetworkTileRenderer,
        private val masker: BitmapElevationMasker,
        private val client: OkHttpClient,
        private val store: TileStore,
        private val offline: OfflineMode,
        private val device: DeviceNetwork,
        private val jobs: ZoneJobStore,
    ) {
        /** A work under way: [done] steps out of [total] (0 while it starts). */
        data class Running(
            val kind: Kind,
            val done: Int = 0,
            val total: Int = 0,
        )

        enum class Kind { COMPUTE, ARCEP }

        /** Data that could not be fetched (choice Couches 32 a): the card says so and offers « Réessayer ». */
        enum class Failure { ANTENNAS, ARCEP }

        /** A work stopped because [failure] could not be fetched. */
        class MissingData(
            val failure: Failure,
            message: String,
        ) : IOException(message)

        data class State(
            val running: Running? = null,
            /** The data the last work could not fetch, until the next work starts. */
            val failure: Failure? = null,
            /** Goes up each time stored levels or ARCEP tiles change: the layer asks its tiles again. */
            val generation: Long = 0L,
        )

        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        private val mutable = MutableStateFlow(State())
        val state: StateFlow<State> = mutable.asStateFlow()

        /**
         * Offline, nothing can be fetched: « Calculer ici » and « Télécharger » are greyed (spec § 3.5), in the offline
         * mode of ToolMap and when the phone has no network.
         */
        val offlineMode: StateFlow<Boolean> =
            combine(offline.enabled, device.online) { mode, online -> mode || !online }
                .stateIn(scope, SharingStarted.Eagerly, offline.isOffline() || !device.online.value)

        /** The elevations a computation of [box] fetches: tiles and bytes (spec § 4.4). */
        fun reliefEstimate(box: LonLatBox): Pair<Int, Long> {
            val n = CoverageScan.reliefTiles(box)
            return n to n * CoverageScan.RELIEF_TILE_BYTES
        }

        /** What « Télécharger » would add for [box]: ARCEP tiles and bytes. Blocking. */
        fun arcepEstimate(box: LonLatBox): Pair<Int, Long> = arcep.estimate(box)

        /** The date of the ARCEP maps on the phone, `null` before their index is downloaded. */
        fun arcepDate(): LocalDate? = arcep.index()?.date

        /** Computes the levels of [box] (the screen) in the background. */
        fun computeHere(box: LonLatBox) = start(Kind.COMPUTE) { compute(box) }

        /** Downloads the ARCEP tiles of [box] in the background. */
        fun downloadArcep(box: LonLatBox) = start(Kind.ARCEP) { fetchArcep(box) }

        /**
         * « Mettre à jour » (spec § 6): a newer file of the antennas, then the levels of [box] computed again with it.
         */
        fun update(box: LonLatBox) =
            start(Kind.COMPUTE) {
                antennas.ensure(force = true)
                compute(box, again = levels.fileDate() != antennas.fileDate())
            }

        /**
         * « Mettre à jour » of « Stockage » (spec § 6): a newer file of the antennas, then the levels of the saved zones
         * [boxes] computed again if the file changed. Returns how it ended.
         */
        suspend fun updateZones(boxes: List<LonLatBox>): Outcome =
            oneAtATime.withLock {
                execute(Kind.COMPUTE) {
                    antennas.ensure(force = true)
                    val again = levels.fileDate() != antennas.fileDate()
                    boxes.fold(false) { changed, box -> compute(box, again) || changed }
                }
            }

        /** What the network weighs on the device: antennas, computed levels and ARCEP maps (« Stockage »). Blocking. */
        fun bytes(): Long = antennas.bytes() + levels.bytes() + arcep.bytes()

        /** The date of the file of the antennas on the device, `null` before it is downloaded. */
        fun antennasDate(): LocalDate? = antennas.fileDate()

        /**
         * The network of a saved zone (P41.12.6, « Calcul du réseau mobile » of the downloads): computed, or its ARCEP
         * maps when [arcep], after the work under way if any; [progress] is told each step. Returns what could not be
         * fetched, `null` when done (or stopped by an error noted in the log).
         */
        suspend fun forZone(
            box: LonLatBox,
            arcep: Boolean,
            progress: (done: Int, total: Int) -> Unit,
        ): Outcome {
            val kind = if (arcep) Kind.ARCEP else Kind.COMPUTE
            return oneAtATime.withLock {
                execute(kind) {
                    if (arcep) {
                        fetchArcep(box)
                    } else {
                        compute(box) { done, total ->
                            mutable.update { it.copy(running = Running(Kind.COMPUTE, done, total)) }
                            progress(done, total)
                        }
                    }
                }
            }
        }

        /** How a work ended: [failed] when it stopped, [failure] when that was data not found. */
        data class Outcome(
            val failed: Boolean,
            val failure: Failure?,
        )

        private fun compute(
            box: LonLatBox,
            again: Boolean = false,
            progress: (Int, Int) -> Unit = { done, total ->
                mutable.update { it.copy(running = Running(Kind.COMPUTE, done, total)) }
            },
        ): Boolean {
            antennas.ensure()
            val date = antennas.fileDate() ?: throw MissingData(Failure.ANTENNAS, "no antenna file")
            val relief =
                DemReliefSampler(
                    masker,
                    fetch = DemReliefSampler.transientFetcher(client, stored = { store.get(it)?.bytes }),
                )
            val compute = NetworkCompute(antennas::sitesIn, { relief }, levels)
            val outcome = compute.compute(box, date, LocalDate.now(), again = again, progress = progress)
            return outcome.tiles > 0
        }

        private fun fetchArcep(box: LonLatBox): Boolean {
            arcep.ensureIndex()
            val added = arcep.fetch(box) ?: throw MissingData(Failure.ARCEP, "ARCEP tiles not downloaded")
            return added > 0
        }

        private val oneAtATime = Mutex()

        /** Levels out of the saved zones that keep the computed network, written more than 7 days ago (spec § 3.3). */
        private fun forgetOldLevels() {
            val kept =
                jobs.jobs.value
                    .filter { DataSet.NETWORK.key in it.request.dataSets && !it.request.networkArcep }
                    .map { CoverageScan.tilesOf(DataArea.boxOf(it.request.shape)) }
            levels.purge(System.currentTimeMillis() - LEVELS_CACHE_MILLIS) { x, y ->
                kept.any { (xs, ys) -> x in xs && y in ys }
            }
        }

        /** Runs [work] once the work under way, if any, is done: a saved zone waits for « Calculer ici ». */
        private fun start(
            kind: Kind,
            work: () -> Boolean,
        ) {
            // Shown at once: the button greys before the work starts.
            mutable.update { if (it.running == null) it.copy(running = Running(kind), failure = null) else it }
            scope.launch {
                oneAtATime.withLock { execute(kind, work) }
            }
        }

        private fun execute(
            kind: Kind,
            work: () -> Boolean,
        ): Outcome {
            mutable.update { it.copy(running = Running(kind), failure = null) }
            forgetOldLevels()
            var failure: Failure? = null
            var stopped = false
            val changed =
                try {
                    work()
                } catch (e: IOException) {
                    // Offline meanwhile, server or storage: what was done is kept, the card stays (spec § 3.5); data
                    // not found is said in the card (choice Couches 32 a).
                    Problems.expected("donnees.reseau.demande", e, "kind" to kind.name)
                    failure = (e as? MissingData)?.failure
                    stopped = true
                    true
                }
            if (changed) tiles.forget()
            mutable.update {
                State(
                    running = null,
                    failure = failure,
                    generation = if (changed) it.generation + 1 else it.generation,
                )
            }
            return Outcome(stopped, failure)
        }

        private companion object {
            const val LEVELS_CACHE_MILLIS = 7L * 24 * 3600 * 1000
        }
    }
