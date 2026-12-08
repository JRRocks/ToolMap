package fr.toolmap.data.weather

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Where the weather barometer keeps its files (P41.3, `docs/specs/barometer-weather.md` § 5): a folder of the app's
 * `noBackupFilesDir`, so that neither ToolMap's backup (ADR-026) nor Android's backup or transfer to another phone
 * takes them (ADR-152): these data are only worth something for a few days.
 */
object WeatherFiles {
    const val FOLDER = "barometer"
    const val HISTORY = "history.bin"
    const val STATE = "state.json"
    const val WATCH = "watch.json"

    /** The folder of the files, in [noBackupDir] (`Context.noBackupFilesDir`). */
    fun folder(noBackupDir: File): File = File(noBackupDir, FOLDER)

    /**
     * Writes [bytes] to [target] whole or not at all: a temporary file of its own in the same folder, flushed to the
     * disk, then renamed over the target. A process killed in between leaves the previous version.
     */
    internal fun writeAtomically(
        target: File,
        bytes: ByteArray,
    ) {
        val dir = target.parentFile ?: throw IOException("no folder for ${target.name}")
        if (!dir.mkdirs() && !dir.isDirectory) throw IOException("cannot make the folder of ${target.name}")
        val temp = File.createTempFile(".${target.name}.", ".tmp", dir)
        try {
            FileOutputStream(temp).use {
                it.write(bytes)
                it.fd.sync()
            }
            // Not File.renameTo: on Windows (the unit tests of a workstation) it refuses to replace an existing file.
            Files.move(
                temp.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } finally {
            if (temp.exists()) temp.delete()
        }
    }
}
