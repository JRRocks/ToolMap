package fr.toolmap.data.backup

import fr.toolmap.core.backup.BackupArea
import fr.toolmap.core.backup.BackupEntry
import fr.toolmap.core.backup.BackupException
import fr.toolmap.core.backup.BackupFailure
import fr.toolmap.core.backup.BackupManifest
import fr.toolmap.core.backup.BackupManifestCodec
import fr.toolmap.core.backup.BackupPaths
import fr.toolmap.core.backup.RestoreReport
import fr.toolmap.core.backup.RestoreReportCodec
import fr.toolmap.core.backup.SqliteHeader
import fr.toolmap.core.problem.catchExpected
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Bytes handled so far out of the total, for a progress bar. */
fun interface BackupProgress {
    fun onBytes(
        done: Long,
        total: Long,
    )
}

/**
 * Backup and restore of the app's data (feature P9.6): one zip whose first entry is the manifest (every file with its
 * size and SHA-256), then the files. Writing reads each file twice (checksums, then content) so that the manifest can
 * come first and a restore can be previewed and checked as the archive is read, without copying it anywhere first.
 *
 * Restoring never touches live data: [stage] unpacks and verifies into a staging folder; [PendingRestore.apply] swaps
 * it in at the next start, before anything opens the database or reads a file.
 */
class BackupService(
    private val locations: BackupLocations,
    private val appVersion: String,
    private val hooks: BackupHooks,
    /** Scratch space for the database snapshot. */
    private val workDir: File,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private class Planned(
        val path: String,
        val open: () -> InputStream,
        val size: Long,
        val sha256: String,
        val crc: Long,
    )

    /** The size of the offline maps, to tell the user what including them costs. */
    fun tilesBytes(): Long = locations.liveFiles(BackupArea.TILES).sumOf { it.second.length() }

    /** Each offline map of the phone: its file name in the tiles folder (`ign-scan25.mbtiles`) and its size (P33). */
    fun tileFiles(): List<Pair<String, Long>> =
        locations.liveFiles(BackupArea.TILES).map { (_, file) -> file.name to file.length() }

    /**
     * What each area of data weighs on the phone now, the offline maps apart ([tileFiles]) (P33). The database counts
     * its log too: it is folded into the file before the copy.
     */
    fun areaBytes(): Map<BackupArea, Long> =
        BackupArea.entries.filterNot { it.optional }.associateWith { area ->
            val files = locations.liveFiles(area).filterNot { it.second.name.endsWith(TEMP_SUFFIX) }
            val log = if (area == BackupArea.DATABASE) File(locations.databaseFile.path + "-wal").length() else 0L
            files.sumOf { it.second.length() } + log
        }

    /** The backup of everything but the offline maps, or with all of them ([includeTiles]). */
    suspend fun create(
        out: OutputStream,
        includeTiles: Boolean,
        progress: BackupProgress = BackupProgress { _, _ -> },
    ): BackupManifest {
        if (includeTiles) checkTilesReady()
        return create(
            out,
            BackupArea.entries.filterNot { it.optional }.toSet(),
            if (includeTiles) tileFiles().mapTo(HashSet()) { it.first } else emptySet(),
            progress,
        )
    }

    /**
     * The backup of the [areas] ticked (P33, ADR-106) and of the offline maps whose file names are in [tiles]
     * ([tileFiles]): [BackupArea.TILES] is covered when at least one is, and the manifest is then of format 2.
     */
    suspend fun create(
        out: OutputStream,
        areas: Set<BackupArea>,
        tiles: Set<String>,
        progress: BackupProgress = BackupProgress { _, _ -> },
    ): BackupManifest =
        withContext(Dispatchers.IO) {
            val withTiles = tiles.isNotEmpty()
            if (withTiles) checkTilesReady()
            workDir.mkdirs()
            val snapshot = File(workDir, "tracks.db.snapshot")
            try {
                // Without a photo, the area is left out and the format stays 1 or 2 (§ 11).
                val photoList = if (BackupArea.PHOTOS in areas) photoSources() else emptyList()
                val covered =
                    BackupArea.entries.filter {
                        when (it) {
                            BackupArea.TILES -> withTiles
                            BackupArea.PHOTOS -> photoList.isNotEmpty()
                            else -> it in areas
                        }
                    }
                if (withTiles) hooks.checkpointTiles()
                val planned = ArrayList<Planned>()
                for (area in covered) {
                    currentCoroutineContext().ensureActive()
                    if (area == BackupArea.PHOTOS) {
                        photoList.forEach { (path, open) -> planned += plan(path, open) }
                        continue
                    }
                    val files = sourcesOf(area, snapshot)
                    val chosen = if (area == BackupArea.TILES) files.filter { it.second.name in tiles } else files
                    for ((path, file) in chosen) planned += plan(path) { file.inputStream() }
                }
                val photos = BackupArea.PHOTOS in covered
                val manifest =
                    BackupManifest(
                        format = BackupManifest.formatFor(covered),
                        appVersion = appVersion,
                        createdAtMillis = clock(),
                        areas = covered.map { it.id },
                        entries = planned.map { BackupEntry(it.path, it.size, it.sha256) },
                        galleryVersion = if (photos) hooks.galleryVersion() else null,
                    )
                write(out, manifest, planned, progress)
                manifest
            } catch (e: IOException) {
                throw BackupException(BackupFailure.IO, e.message ?: "I/O error", e)
            } finally {
                snapshot.delete()
            }
        }

    /** The manifest of the archive in [input], to show before anything is unpacked. */
    suspend fun inspect(input: InputStream): BackupManifest =
        withContext(Dispatchers.IO) {
            try {
                readManifest(ZipInputStream(input))
            } catch (e: IOException) {
                throw BackupException(BackupFailure.NOT_A_BACKUP, "Not a readable archive", e)
            }
        }

    /**
     * Unpacks and checks the archive in [input] into the staging folder; it is applied at the next start. Nothing live
     * is touched, and a bad archive leaves no staging behind. Only the [areas] ticked are unpacked and will be restored
     * (P33, ADR-106; all of them by default): the others are read past, and stay on the phone as they are. Returns
     * what will be restored.
     */
    suspend fun stage(
        input: InputStream,
        areas: Set<BackupArea> = BackupArea.entries.toSet(),
        progress: BackupProgress = BackupProgress { _, _ -> },
    ): BackupManifest =
        withContext(Dispatchers.IO) {
            discardPending()
            var staged = false
            try {
                val zip = ZipInputStream(input)
                val full = readManifest(zip)
                // The photos never without their rows (§ 11): the screen greys the line, this is the guard.
                val manifest = full.only(if (BackupManifest.restorable(areas)) areas else areas - BackupArea.PHOTOS)
                if (locations.filesDir.usableSpace < manifest.totalBytes + SPACE_MARGIN) {
                    throw BackupException(BackupFailure.NO_SPACE, "Not enough free space")
                }
                unpack(zip, full, manifest, progress)
                checkDatabase(manifest)
                atomicWrite(File(locations.stagingDir, BackupLocations.MARKER), BackupManifestCodec.encode(manifest))
                staged = true
                manifest
            } catch (e: IOException) {
                throw BackupException(BackupFailure.IO, e.message ?: "I/O error", e)
            } finally {
                // Whatever went wrong (a bad archive, no space, a cancellation), nothing half-unpacked stays.
                if (!staged) discardPending()
            }
        }

    /**
     * The restore waiting for the next start, if there is one. No marker is the usual case, not a failure; a marker
     * that does not decode is a bug or a corruption: the app wrote it whole ([atomicWrite]) from a checked manifest.
     */
    fun pending(): BackupManifest? {
        val marker = File(locations.stagingDir, BackupLocations.MARKER)
        if (!marker.isFile) return null
        return catchExpected("backup.pending.read", IOException::class) {
            BackupManifestCodec.decode(marker.readText(Charsets.UTF_8))
        }.getOrNull()
    }

    fun discardPending() {
        locations.stagingDir.deleteRecursively()
    }

    /** How the last restore went, until [clearReport]. */
    fun report(): RestoreReport? {
        val file = locations.reportFile
        // No report is the usual case, not a failure.
        if (!file.isFile) return null
        val text = catchExpected("backup.report.read", IOException::class) { file.readText(Charsets.UTF_8) }
        return RestoreReportCodec.decodeOrNull(text.getOrNull())
    }

    fun clearReport() {
        locations.reportFile.delete()
    }

    /**
     * The staged database must be one Room can open: an SQLite file of a schema this app knows (P36 review). A backup
     * made by a later ToolMap, or a crafted one, would otherwise replace the phone's database and crash every start.
     */
    private fun checkDatabase(manifest: BackupManifest) {
        if (manifest.entries.none { it.path == BackupPaths.DATABASE_FILE }) return
        val file = File(File(locations.stagingDir, BackupLocations.PAYLOAD), BackupPaths.DATABASE_FILE)
        val header = ByteArray(SqliteHeader.SIZE)
        var read = 0
        file.inputStream().use { input ->
            while (read < header.size) {
                val n = input.read(header, read, header.size - read)
                if (n < 0) break
                read += n
            }
        }
        val refusal = hooks.databaseRefusal(header.copyOf(read)) ?: return
        throw BackupException(refusal, "${BackupPaths.DATABASE_FILE} cannot be opened by this version")
    }

    /** Without its card the folder is empty: an archive would then silently leave the offline maps out. */
    private fun checkTilesReady() {
        if (!locations.tilesReady()) {
            throw BackupException(BackupFailure.TILES_UNAVAILABLE, "The offline maps are on a card that is not mounted")
        }
    }

    // ---- writing

    private fun sourcesOf(
        area: BackupArea,
        snapshot: File,
    ): List<Pair<String, File>> {
        if (area != BackupArea.DATABASE) {
            return locations.liveFiles(area).filterNot { it.second.name.endsWith(TEMP_SUFFIX) }
        }
        if (!locations.databaseFile.isFile) return emptyList()
        hooks.freezeDatabase { locations.databaseFile.copyTo(snapshot, overwrite = true) }
        return listOf(BackupPaths.DATABASE_FILE to snapshot)
    }

    /**
     * The photos of a backup (§ 11): those the app lists ([BackupHooks.photoSources]), each read through its opener,
     * or the files of the photos folder. A photo that cannot be opened any more (gone from the gallery since it was
     * listed) is left out.
     */
    private suspend fun photoSources(): List<Pair<String, () -> InputStream>> {
        val listed =
            hooks.photoSources()
                ?: return locations.liveFiles(BackupArea.PHOTOS).filterNot {
                    it.second.name.endsWith(TEMP_SUFFIX)
                }.map { (path, file) ->
                    path to { file.inputStream() }
                }
        return listed.mapNotNull { source ->
            if (BackupPaths.areaOf(source.path) != BackupArea.PHOTOS) return@mapNotNull null
            val probe = source.open() ?: return@mapNotNull null
            probe.close()
            source.path to { source.open() ?: throw IOException("photo gone while it was being saved") }
        }
    }

    private fun plan(
        path: String,
        open: () -> InputStream,
    ): Planned {
        val digest = MessageDigest.getInstance("SHA-256")
        val crc = CRC32()
        var size = 0L
        open().use { input ->
            val buffer = ByteArray(BUFFER)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
                crc.update(buffer, 0, n)
                size += n
            }
        }
        return Planned(path, open, size, hex(digest.digest()), crc.value)
    }

    private suspend fun write(
        out: OutputStream,
        manifest: BackupManifest,
        planned: List<Planned>,
        progress: BackupProgress,
    ) {
        val total = planned.sumOf { it.size }
        var done = 0L
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry(BackupPaths.MANIFEST))
            zip.write(BackupManifestCodec.encode(manifest).toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            for (item in planned) {
                currentCoroutineContext().ensureActive()
                val entry = ZipEntry(item.path)
                if (item.path.endsWith(".mbtiles") || BackupPaths.areaOf(item.path) == BackupArea.PHOTOS) {
                    // Tiles and photos are images already: storing them is faster and just as small.
                    entry.method = ZipEntry.STORED
                    entry.size = item.size
                    entry.compressedSize = item.size
                    entry.crc = item.crc
                }
                zip.putNextEntry(entry)
                val digest = MessageDigest.getInstance("SHA-256")
                var copied = 0L
                item.open().use { input ->
                    val buffer = ByteArray(BUFFER)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        if (copied + n > item.size) break
                        digest.update(buffer, 0, n)
                        zip.write(buffer, 0, n)
                        copied += n
                        done += n
                        progress.onBytes(done, total)
                    }
                }
                if (copied != item.size || hex(digest.digest()) != item.sha256) {
                    throw BackupException(BackupFailure.CORRUPT, "${item.path} changed while it was being saved")
                }
                zip.closeEntry()
            }
        }
    }

    // ---- reading

    /**
     * The next entry of the archive. A name that is not UTF-8 (an archive made by another tool) is said by Java with
     * an IllegalArgumentException, which no caller expects: it stopped the app in « Restaurer » (P36 audit).
     */
    private fun ZipInputStream.next(failure: BackupFailure) =
        try {
            nextEntry
        } catch (e: IllegalArgumentException) {
            throw BackupException(failure, "Unreadable entry name", e)
        }

    private fun readManifest(zip: ZipInputStream): BackupManifest {
        val first = zip.next(BackupFailure.NOT_A_BACKUP)
        if (first == null || first.name != BackupPaths.MANIFEST) {
            throw BackupException(BackupFailure.NOT_A_BACKUP, "No manifest at the start of the archive")
        }
        val text = readLimited(zip, MAX_MANIFEST_BYTES)
        return BackupManifestCodec.decode(String(text, Charsets.UTF_8))
    }

    private fun readLimited(
        input: InputStream,
        limit: Int,
    ): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(BUFFER)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            if (out.size() + n > limit) throw BackupException(BackupFailure.NOT_A_BACKUP, "Manifest too large")
            out.write(buffer, 0, n)
        }
        return out.toByteArray()
    }

    /** Unpacks the entries of [manifest] (the areas asked for); the other entries of [full] are read past. */
    private suspend fun unpack(
        zip: ZipInputStream,
        full: BackupManifest,
        manifest: BackupManifest,
        progress: BackupProgress,
    ) {
        val listed = full.entries.mapTo(HashSet()) { it.path }
        val expected = manifest.entries.associateBy { it.path }
        val payload = File(locations.stagingDir, BackupLocations.PAYLOAD).also { it.mkdirs() }
        val payloadRoot = payload.canonicalFile
        val seen = HashSet<String>()
        val total = manifest.totalBytes
        var done = 0L
        while (true) {
            currentCoroutineContext().ensureActive()
            val entry = zip.next(BackupFailure.CORRUPT) ?: break
            if (entry.isDirectory) continue
            if (entry.name !in listed) throw BackupException(BackupFailure.CORRUPT, "Unlisted ${entry.name}")
            if (!seen.add(entry.name)) throw BackupException(BackupFailure.CORRUPT, "${entry.name} twice")
            // An area not asked for: the next entry skips its bytes.
            val declared = expected[entry.name] ?: continue
            val target = File(payload, entry.name)
            val canonical = target.canonicalFile
            if (!canonical.path.startsWith(payloadRoot.path + File.separator)) {
                throw BackupException(BackupFailure.UNSAFE, "${entry.name} leaves the staging folder")
            }
            canonical.parentFile?.mkdirs()
            val digest = MessageDigest.getInstance("SHA-256")
            var size = 0L
            canonical.outputStream().use { sink ->
                val buffer = ByteArray(BUFFER)
                while (true) {
                    val n = zip.read(buffer)
                    if (n < 0) break
                    size += n
                    if (size > declared.size) throw BackupException(BackupFailure.CORRUPT, "${entry.name} is larger")
                    digest.update(buffer, 0, n)
                    sink.write(buffer, 0, n)
                    done += n
                    progress.onBytes(done, total)
                }
            }
            if (size != declared.size || hex(digest.digest()) != declared.sha256) {
                throw BackupException(BackupFailure.CORRUPT, "${entry.name} does not match its checksum")
            }
        }
        val missing = manifest.entries.firstOrNull { it.path !in seen }
        if (missing != null) throw BackupException(BackupFailure.CORRUPT, "${missing.path} is missing")
    }

    private companion object {
        const val BUFFER = 64 * 1024
        const val MAX_MANIFEST_BYTES = 8 * 1024 * 1024
        const val SPACE_MARGIN = 16L * 1024 * 1024
        const val TEMP_SUFFIX = ".tmp"
    }
}

internal fun hex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

internal fun atomicWrite(
    target: File,
    text: String,
) {
    target.parentFile?.mkdirs()
    val temp = File(target.parentFile, target.name + ".tmp")
    temp.writeText(text, Charsets.UTF_8)
    if (!temp.renameTo(target)) {
        target.delete()
        if (!temp.renameTo(target)) throw IOException("Cannot write ${target.name}")
    }
}
