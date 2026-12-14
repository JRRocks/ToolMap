package fr.toolmap.data.photos

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * The photo of the phone's camera app, in the album « ToolMap » (`docs/specs/waypoint-photos.md` § 4.1, § 5, § 14): the
 * camera writes into a file of ToolMap ([newCacheFile]), which ToolMap then pours into a new entry of the album
 * ([publish]: `IS_PENDING = 1` from Android 10 while ToolMap writes, then 0). A pending entry is never handed to the
 * camera: Android lets only its owner write into it (the camera of the emulator crashed on it, 2026-12-13). ToolMap
 * owns the entry, so it can read it again later.
 */
class CameraCapture(
    context: Context,
    private val now: () -> Long = System::currentTimeMillis,
    private val lengthOf: (ContentResolver, Uri) -> Long = ::entryLength,
) {
    private val resolver: ContentResolver = context.applicationContext.contentResolver
    private val cacheFolder = File(context.applicationContext.cacheDir, CACHE_FOLDER)

    /** A new, empty entry of the album « ToolMap », or `null` when the gallery refuses it. */
    fun createEntry(): Uri? =
        catchExpected(
            "photos.capture.create",
            SecurityException::class,
            IllegalStateException::class,
            IOException::class,
        ) {
            val name = displayName()
            val values =
                ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(MediaStore.MediaColumns.RELATIVE_PATH, AndroidPhotoMedia.RELATIVE_PATH)
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    } else {
                        @Suppress("DEPRECATION")
                        val album =
                            File(
                                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                                ALBUM,
                            )
                        if (!album.isDirectory && !album.mkdirs()) throw IOException("album not created")
                        @Suppress("DEPRECATION")
                        put(MediaStore.MediaColumns.DATA, File(album, name).path)
                    }
                }
            resolver.insert(collection(), values) ?: throw IOException("gallery entry not created")
        }.getOrNull()

    /**
     * After the camera came back with a photo: publishes the entry when the camera wrote something into it (`true`),
     * deletes it otherwise (`false`, a camera app that does not honour `EXTRA_OUTPUT`).
     */
    fun confirm(uri: Uri): Boolean {
        if (lengthOf(resolver, uri) <= 0L) {
            discard(uri)
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            catchExpected("photos.capture.publish", SecurityException::class, IllegalStateException::class) {
                resolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
            }
        }
        return true
    }

    /** The camera was cancelled: the empty entry goes. */
    fun discard(uri: Uri) {
        catchExpected("photos.capture.discard", SecurityException::class, IllegalStateException::class) {
            resolver.delete(uri, null, null)
        }
    }

    /** A new file of ToolMap for the camera to write into (fallback of § 14), shared through the `FileProvider`. */
    fun newCacheFile(): File? {
        if (!cacheFolder.isDirectory && !cacheFolder.mkdirs()) {
            Problems.expected("photos.capture.cache", IOException("camera folder not created"))
            return null
        }
        return File(cacheFolder, "${UUID.randomUUID()}.jpg")
    }

    /**
     * The file of the camera named [name] (the last segment of its `FileProvider` link), or `null`: a photo taken for a
     * waypoint being created waits there until the waypoint is saved (« Enregistrer », answer 22 of 2026-12-13).
     */
    fun cacheFile(name: String?): File? {
        if (name.isNullOrEmpty() || name.contains('/') || name.startsWith(".")) return null
        return File(cacheFolder, name).takeIf { it.isFile }
    }

    /** Pours [file] into a new entry of the album, then deletes it; the entry, or `null` when [file] is empty. */
    fun publish(file: File): Uri? {
        if (!file.isFile || file.length() <= 0L) {
            deleteQuietly(file)
            return null
        }
        val uri = createEntry() ?: return null.also { deleteQuietly(file) }
        val copied =
            catchExpected("photos.capture.copy", IOException::class, SecurityException::class) {
                resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
                    ?: throw IOException("gallery entry not writable")
            }.isSuccess
        deleteQuietly(file)
        if (!copied) {
            discard(uri)
            return null
        }
        return if (confirm(uri)) uri else null
    }

    private fun deleteQuietly(file: File) {
        if (file.exists() && !file.delete()) Problems.expected("photos.capture.cache", IOException("camera file kept"))
    }

    private fun collection(): Uri =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

    private fun displayName(): String =
        "ToolMap_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT).format(Date(now())) + ".jpg"

    companion object {
        /** The number of bytes the camera wrote into [uri]; `0` when it cannot be read. */
        fun entryLength(
            resolver: ContentResolver,
            uri: Uri,
        ): Long =
            catchExpected("photos.capture.length", SecurityException::class, IOException::class) {
                resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
            }.getOrDefault(0L)

        const val ALBUM = "ToolMap"
        const val CACHE_FOLDER = "camera"
    }
}
