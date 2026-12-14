package fr.toolmap.tracks

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/** Hands a file written in the cache (a GPX, a `.toolmap`) to another app (mail, messaging, a file manager). */
object TrackSharing {
    const val GPX_MIME = "application/gpx+xml"
    private const val DIRECTORY = "exports"
    private const val MAX_NAME = 60

    /** Where shared files are written; matches `res/xml/file_paths.xml`. */
    fun directory(context: Context): File = File(context.cacheDir, DIRECTORY)

    const val KMZ_EXTENSION = ".kmz"

    /** A safe file name for a track called [name], with [extension] (a GPX by default). */
    fun fileName(
        name: String?,
        extension: String = ".gpx",
    ): String {
        val clean = (name ?: "").replace(Regex("[^\\p{L}\\p{N}._-]+"), "_").trim('_', '.').take(MAX_NAME)
        return (clean.ifEmpty { "trace" }) + extension
    }

    fun share(
        context: Context,
        file: File,
        title: String,
        mime: String = GPX_MIME,
    ) {
        val uri = FileProvider.getUriForFile(context, authority(context), file)
        val send =
            Intent(Intent.ACTION_SEND)
                .setType(mime)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** Hands photos and a text to another app (« Photos et position », P41.14.5, § 9). */
    fun shareImages(
        context: Context,
        files: List<File>,
        text: String,
        title: String,
    ) {
        val uris = ArrayList(files.map { FileProvider.getUriForFile(context, authority(context), it) })
        val send =
            Intent(Intent.ACTION_SEND_MULTIPLE)
                .setType(if (files.all { it.extension == "jpg" }) "image/jpeg" else "image/*")
                .putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                .putExtra(Intent.EXTRA_TEXT, text)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        uris.firstOrNull()?.let { first ->
            send.clipData =
                android.content.ClipData.newRawUri(null, first).apply {
                    uris.drop(1).forEach { addItem(android.content.ClipData.Item(it)) }
                }
        }
        context.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun authority(context: Context) = "${context.packageName}.files"
}
