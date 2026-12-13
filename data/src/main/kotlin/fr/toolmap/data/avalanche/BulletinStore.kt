package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.BulletinRead
import fr.toolmap.core.avalanche.BulletinReader
import fr.toolmap.core.avalanche.BulletinSchedule
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import java.io.File
import java.io.IOException
import java.time.Duration
import java.time.Instant

/**
 * The bulletins received, one folder per massif under [dir] (`filesDir/bulletins`, P41.1.6, spec § 5.5): each XML as
 * Météo-France sent it, named by the time it was received, and the last request with what it found. Kept [keepDays]
 * for the sheet and the page of the bulletin, readable offline (« Bulletin d'hier »); never in a backup (it is
 * downloaded again and goes out of date quickly). The newest wins: an amended bulletin replaces the one before.
 *
 * Not thread-safe on its own: [BulletinRepository] calls it under one lock.
 */
class BulletinStore(
    private val dir: File,
) {
    /** One bulletin kept, with the time it came. */
    data class Kept(
        val bulletin: AvalancheBulletin,
        val receivedAt: Instant,
    )

    /** Keeps [xml], a bulletin that [BulletinReader] read, as the newest of [massif]. */
    fun save(
        massif: Int,
        xml: ByteArray,
        receivedAt: Instant,
    ) {
        val folder = folder(massif).apply { mkdirs() }
        write(File(folder, "${receivedAt.toEpochMilli()}$XML"), xml)
    }

    /** Notes the request of [massif] at [at], and whether it found no bulletin (out of season). */
    fun noteRequest(
        massif: Int,
        at: Instant,
        foundNone: Boolean,
    ) {
        val folder = folder(massif).apply { mkdirs() }
        write(File(folder, REQUEST), "${at.toEpochMilli()} ${if (foundNone) NONE else FOUND}".toByteArray())
    }

    /** What is known of [massif] for [BulletinSchedule.shouldRequest]: its last request and its newest bulletin. */
    fun known(massif: Int): BulletinSchedule.Known {
        val request =
            catchExpected("bera.store.read", IOException::class) {
                File(folder(massif), REQUEST).takeIf { it.isFile }?.readText()?.split(' ')
            }.getOrNull()
        val newest = history(massif).firstOrNull()
        return BulletinSchedule.Known(
            lastRequest = request?.firstOrNull()?.toLongOrNull()?.let(Instant::ofEpochMilli),
            lastFoundNone = request?.getOrNull(1) == NONE,
            bulletin = newest?.bulletin,
            receivedAt = newest?.receivedAt,
        )
    }

    /** The bulletins of [massif] kept, newest first. */
    fun history(massif: Int): List<Kept> =
        files(massif).mapNotNull { file ->
            val received =
                file.name.removeSuffix(XML).toLongOrNull()?.let(Instant::ofEpochMilli) ?: return@mapNotNull null
            val bytes = catchExpected("bera.store.read", IOException::class) { file.readBytes() }.getOrNull()
            // It was read before it was saved: a file that no longer reads is damaged, and the reader reported it.
            (bytes?.let(BulletinReader::read) as? BulletinRead.Read)?.let { Kept(it.bulletin, received) }
        }

    /**
     * The bulletin of [massif] that may colour the map at [now]: the newest, if still valid. Never an expired one, even
     * when nothing newer could be downloaded.
     */
    fun forMap(
        massif: Int,
        now: Instant,
    ): AvalancheBulletin? =
        history(massif).firstOrNull()?.bulletin?.takeIf {
            BulletinSchedule.usableOnMap(it, now.atZone(AvalancheBulletin.FRENCH_TIME))
        }

    /** Deletes the bulletins received more than [keepDays] before [now]; the newest of each massif always stays. */
    fun prune(
        now: Instant,
        keepDays: Int,
    ) {
        val limit = now.minus(Duration.ofDays(keepDays.toLong())).toEpochMilli()
        dir.listFiles()?.filter { it.isDirectory }?.forEach { folder ->
            val massif = folder.name.toIntOrNull() ?: return@forEach
            files(massif).drop(1).filter { (it.name.removeSuffix(XML).toLongOrNull() ?: 0) < limit }.forEach { old ->
                if (!old.delete()) Problems.expected("bera.store.prune", IOException("delete failed"))
            }
        }
    }

    private fun folder(massif: Int) = File(dir, massif.toString())

    /** The XML files of [massif], newest first. */
    private fun files(massif: Int): List<File> =
        folder(massif)
            .listFiles { file -> file.isFile && file.name.endsWith(XML) }
            .orEmpty()
            .sortedByDescending { it.name.removeSuffix(XML).toLongOrNull() ?: 0 }

    /** Writes [bytes] to [file] through a temporary file, so that a crash never leaves half a bulletin. */
    private fun write(
        file: File,
        bytes: ByteArray,
    ) {
        val temp = File(file.parentFile, file.name + ".tmp")
        temp.writeBytes(bytes)
        if (!temp.renameTo(file)) {
            file.delete()
            check(temp.renameTo(file)) { "Cannot write a bulletin file" }
        }
    }

    private companion object {
        const val XML = ".xml"
        const val REQUEST = "request"
        const val NONE = "none"
        const val FOUND = "found"
    }
}
