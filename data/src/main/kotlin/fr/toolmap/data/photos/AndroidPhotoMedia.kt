package fr.toolmap.data.photos

import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import java.io.File
import java.io.IOException

/**
 * [PhotoMedia] on a phone: the private folder `filesDir/photos/`, the persisted rights of the content resolver and the
 * album « ToolMap » of the gallery (`DCIM/ToolMap`, choice Q17 bis A).
 */
class AndroidPhotoMedia(
    context: Context,
    private val now: () -> Long = System::currentTimeMillis,
) : PhotoMedia {
    private val resolver: ContentResolver = context.applicationContext.contentResolver

    /** The private folder of the images ToolMap keeps itself (§ 4.2). */
    val folder: File = File(context.applicationContext.filesDir, FOLDER)

    override fun deleteFile(name: String) {
        if (!PhotoFiles.isSafeName(name)) return
        val file = File(folder, name)
        if (file.exists() &&
            !file.delete()
        ) {
            Problems.expected("photos.file.delete", IOException("photo file not deleted"))
        }
    }

    override fun releaseGrant(uri: String) {
        catchExpected("photos.grant.release", SecurityException::class) {
            resolver.releasePersistableUriPermission(Uri.parse(uri), Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    override fun files(): Map<String, Long> =
        folder.listFiles()?.filter { it.isFile }?.associate { it.name to it.lastModified() } ?: emptyMap()

    override fun originalExists(uri: String): Boolean =
        catchExpected("photos.original.check", SecurityException::class, IllegalArgumentException::class) {
            resolver.query(Uri.parse(uri), arrayOf(MediaStore.MediaColumns._ID), null, null, null)?.use {
                it.moveToFirst()
            } ?: false
        }.getOrDefault(true)

    override fun heldGrants(): Set<String> =
        resolver.persistedUriPermissions.filter { it.isReadPermission }.map { it.uri.toString() }.toSet()

    override fun deleteAbandonedPending(olderThanMillis: Long): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return 0
        val limitSeconds = (now() - olderThanMillis) / 1000
        return catchExpected("photos.pending.sweep", SecurityException::class, IllegalArgumentException::class) {
            val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            val args =
                android.os.Bundle().apply {
                    putInt(MediaStore.QUERY_ARG_MATCH_PENDING, MediaStore.MATCH_ONLY)
                    putString(
                        ContentResolver.QUERY_ARG_SQL_SELECTION,
                        "${MediaStore.MediaColumns.RELATIVE_PATH} = ? AND ${MediaStore.MediaColumns.DATE_ADDED} < ?",
                    )
                    putStringArray(
                        ContentResolver.QUERY_ARG_SQL_SELECTION_ARGS,
                        arrayOf(RELATIVE_PATH, limitSeconds.toString()),
                    )
                }
            val ids = mutableListOf<Long>()
            resolver.query(collection, arrayOf(MediaStore.MediaColumns._ID), args, null)?.use { cursor ->
                while (cursor.moveToNext()) ids += cursor.getLong(0)
            }
            ids.count { id -> resolver.delete(Uri.withAppendedPath(collection, id.toString()), null, null) > 0 }
        }.getOrDefault(0)
    }

    companion object {
        const val FOLDER = "photos"

        /** The album « ToolMap » of the gallery (§ 4.1). */
        const val RELATIVE_PATH = "DCIM/ToolMap/"
    }
}
