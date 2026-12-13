package fr.toolmap.update

import android.content.ClipData
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import fr.toolmap.BuildConfig
import java.io.File
import java.io.FileNotFoundException

/**
 * « 📲 Envoyer ma version » (P41.18.10, docs/specs/app-update.md § 3.9, answer 10 A): serves the APK that is installed
 * (`applicationInfo.sourceDir`, ToolMap has no split APK), read only and without a copy, to the app chosen in the
 * share sheet, which gets a read permission for this one address. Not exported: nothing else can open it.
 */
class ApkProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    private fun apk(uri: Uri): File {
        if (uri.lastPathSegment != fileName()) throw FileNotFoundException("not the APK")
        val path = context?.applicationInfo?.sourceDir ?: throw FileNotFoundException("no APK")
        return File(path)
    }

    override fun openFile(
        uri: Uri,
        mode: String,
    ): ParcelFileDescriptor {
        if (mode != "r") throw SecurityException("read only")
        return ParcelFileDescriptor.open(apk(uri), ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = APK_TYPE

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val file = apk(uri)
        val columns = projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        val row =
            columns.map {
                when (it) {
                    OpenableColumns.DISPLAY_NAME -> fileName()
                    OpenableColumns.SIZE -> file.length()
                    else -> null
                }
            }
        return MatrixCursor(columns, 1).apply { addRow(row) }
    }

    override fun insert(
        uri: Uri,
        values: ContentValues?,
    ): Uri? = throw UnsupportedOperationException("read only")

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = throw UnsupportedOperationException("read only")

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<out String>?,
    ): Int = throw UnsupportedOperationException("read only")

    companion object {
        const val APK_TYPE = "application/vnd.android.package-archive"

        /** « ToolMap-0.4.293.apk »: the name the other phone sees. */
        fun fileName(): String = "ToolMap-${BuildConfig.VERSION_NAME}.apk"

        fun uri(context: Context): Uri = Uri.parse("content://${context.packageName}.apk/${fileName()}")

        /** The share sheet of Android with the installed APK, readable by the app chosen. */
        fun share(
            context: Context,
            title: String,
        ) {
            val uri = uri(context)
            val send =
                Intent(Intent.ACTION_SEND)
                    .setType(APK_TYPE)
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            send.clipData = ClipData.newRawUri(fileName(), uri)
            context.startActivity(
                Intent.createChooser(send, title).addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION,
                ),
            )
        }
    }
}
