package fr.toolmap.storage

import android.content.Context
import android.database.sqlite.SQLiteException
import android.net.Uri
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.source.TileSource
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.data.storage.ImportTarget
import fr.toolmap.data.storage.PackageException
import fr.toolmap.data.storage.PackageInfo
import fr.toolmap.data.storage.PurgeOutcome
import fr.toolmap.data.storage.SourceUsage
import fr.toolmap.data.storage.StagedPackage
import fr.toolmap.data.storage.StorageManager
import fr.toolmap.data.tiles.TileLocation
import fr.toolmap.datalayers.OpenData
import fr.toolmap.datalayers.OpenDataFigures
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

/** A package waiting for the user to choose where it goes. */
data class PendingImport(
    val info: PackageInfo,
    /** The source the package was exported from, when it still exists here. */
    val knownSourceId: String?,
)

/** One-shot outcome shown in a snackbar. */
sealed interface StorageMessage {
    data class Exported(
        val bytes: Long,
    ) : StorageMessage

    data class Imported(
        val sourceName: String,
    ) : StorageMessage

    data object Purged : StorageMessage

    data class PurgedTiles(
        val count: Int,
    ) : StorageMessage

    /** A zone erased (P41.15.2): « Tuiles effacées : 36 · 1,0 Mo libérés », or the place given back later. */
    data class PurgedArea(
        val outcome: PurgeOutcome,
    ) : StorageMessage

    data object MapDeleted : StorageMessage

    /** « Mettre à jour » of the open data (spec § 6): [complete] when nothing was missing. */
    data class OpenDataUpdated(
        val complete: Boolean,
    ) : StorageMessage

    data class Refused(
        val reason: PackageException.Reason,
        val detail: String,
    ) : StorageMessage

    data class Failed(
        val detail: String,
    ) : StorageMessage
}

data class StorageUiState(
    val usages: List<SourceUsage> = emptyList(),
    /** Size and room left of the storage that holds the tiles (P29.7: the gauge at the top); 0 while unknown. */
    val spaceTotal: Long = 0L,
    val spaceFree: Long = 0L,
    val busy: Boolean = false,
    val pendingImport: PendingImport? = null,
    /** The « Données ouvertes » line (P41.12.6, spec § 6): hidden while [OpenDataFigures.isEmpty]. */
    val openData: OpenDataFigures = OpenDataFigures(),
    val message: StorageMessage? = null,
)

@HiltViewModel
class StorageViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val manager: StorageManager,
        private val repository: SourceRepository,
        purges: TilePurgeScheduler,
        private val openData: OpenData,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(StorageUiState())
        val state: StateFlow<StorageUiState> = mutableState.asStateFlow()
        val sources: StateFlow<List<TileSource>> = repository.sources

        /** Offline, « Mettre à jour » of the open data is greyed. */
        val offline: StateFlow<Boolean> = openData.offline

        private var staged: StagedPackage? = null

        init {
            refresh()
            // An erasing of a zone finished, the sheet closed or not: the list and its message (P41.15.2).
            viewModelScope.launch {
                purges.results.collect { outcome ->
                    launchBusy { StorageMessage.PurgedArea(outcome) }
                }
            }
        }

        fun refresh() {
            // launchBusy reloads the usage list after the (empty) work.
            launchBusy { null }
        }

        fun isLocalMap(sourceId: String): Boolean =
            repository.find(sourceId)?.let { it.isLocalOnly && repository.isImported(it.id) } == true

        fun purge(sourceId: String) =
            launchBusy {
                manager.purge(sourceId)
                StorageMessage.Purged
            }

        fun purgeOlderThan(
            sourceId: String,
            days: Int,
        ) = launchBusy {
            val cutoff = System.currentTimeMillis() - days * MILLIS_PER_DAY
            StorageMessage.PurgedTiles(manager.purgeOlderThan(sourceId, cutoff))
        }

        /** Asks the open data of the saved zones again (spec § 6). */
        fun updateOpenData() = launchBusy { StorageMessage.OpenDataUpdated(openData.update()) }

        fun deleteLocalMap(sourceId: String) =
            launchBusy {
                manager.deleteLocalMap(sourceId)
                StorageMessage.MapDeleted
            }

        fun export(
            sourceId: String,
            uri: Uri,
        ) = launchBusy {
            val out = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open $uri")
            StorageMessage.Exported(out.use { manager.exportTo(sourceId, it) })
        }

        /** Copies the picked file and checks it; the dialog then asks where it goes. */
        fun stage(uri: Uri) =
            launchBusy {
                discardStaged()
                val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open $uri")
                val pack = input.use { manager.stage(it) }
                staged = pack
                mutableState.update {
                    it.copy(
                        pendingImport =
                            PendingImport(
                                pack.info,
                                pack.info.sourceId?.takeIf { id -> repository.find(id) != null },
                            ),
                    )
                }
                null
            }

        fun cancelImport() {
            viewModelScope.launch(Dispatchers.IO) { discardStaged() }
        }

        fun commitImport(target: ImportTarget) {
            val pack = staged ?: return
            launchBusy {
                val id = manager.commit(pack, target)
                staged = null
                mutableState.update { it.copy(pendingImport = null) }
                StorageMessage.Imported(repository.find(id)?.name ?: id)
            }
        }

        fun consumeMessage() = mutableState.update { it.copy(message = null) }

        override fun onCleared() {
            staged?.let(manager::discard)
            staged = null
        }

        private fun discardStaged() {
            staged?.let(manager::discard)
            staged = null
            mutableState.update { it.copy(pendingImport = null) }
        }

        /** Runs [work] off the main thread with the busy flag up, then reloads the usage list and posts its message. */
        private fun launchBusy(work: suspend () -> StorageMessage?) {
            viewModelScope.launch {
                mutableState.update { it.copy(busy = true) }
                val message =
                    try {
                        withContext(Dispatchers.IO) { work() }
                    } catch (e: PackageException) {
                        Problems.expected("storage.task.refused", e, "reason" to e.reason)
                        StorageMessage.Refused(e.reason, e.message.orEmpty())
                    } catch (e: IOException) {
                        Problems.expected("storage.task.io", e)
                        StorageMessage.Failed(e.message ?: e.javaClass.simpleName)
                    } catch (e: SecurityException) {
                        Problems.expected("storage.task.denied", e)
                        StorageMessage.Failed(e.message ?: e.javaClass.simpleName)
                    } catch (e: SQLiteException) {
                        Problems.expected("storage.task.sqlite", e)
                        StorageMessage.Failed(e.message ?: e.javaClass.simpleName)
                    }
                val usages =
                    withContext(Dispatchers.IO) {
                        catchExpected(
                            "storage.usage",
                            SQLiteException::class,
                            IllegalStateException::class,
                        ) { manager.usage() }.getOrDefault(emptyList())
                    }
                val stat =
                    withContext(Dispatchers.IO) {
                        val dir = TileLocation(context.filesDir).active().takeIf { it.exists() } ?: context.filesDir
                        catchExpected("storage.space", IllegalArgumentException::class) { StatFs(dir.path) }.getOrNull()
                    }
                val open = withContext(Dispatchers.IO) { openData.figures() }
                mutableState.update {
                    it.copy(
                        busy = false,
                        usages = usages,
                        openData = open,
                        spaceTotal = stat?.totalBytes ?: 0L,
                        spaceFree = stat?.availableBytes ?: 0L,
                        message = message ?: it.message,
                    )
                }
            }
        }

        private companion object {
            const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000
        }
    }
