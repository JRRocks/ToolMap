package fr.toolmap.data.photos

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.PhotoExif
import fr.toolmap.core.track.PhotoExifData
import java.io.IOException
import java.time.ZoneId

/** What ToolMap learns of an image when it is joined to a waypoint (§ 5, § 6): size, name, weight and EXIF. */
data class PhotoInfo(
    val exif: PhotoExifData,
    val displayName: String?,
    val bytes: Long,
)

/** Reads [PhotoInfo] through the content resolver; the original is only read, never written (Q19 A). */
class PhotoInfoReader(
    private val resolver: ContentResolver,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
    /** `null` when the image cannot be read (§ 4.2 : « Cette image n'a pas pu être lue. »). */
    fun read(uri: Uri): PhotoInfo? =
        catchExpected("photos.info.read", IOException::class, SecurityException::class) { readOrNull(uri) }
            .getOrNull()

    private fun readOrNull(uri: Uri): PhotoInfo? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        // Bounds only: decodeStream gives no bitmap then, only the size in [bounds].
        val stream = resolver.openInputStream(uri)
        if (stream == null) {
            Problems.expected("photos.info.open", IOException("no stream for the image"))
            return null
        }
        stream.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            Problems.expected("photos.info.decode", IOException("not an image"), "mime" to bounds.outMimeType)
            return null
        }
        var name: String? = null
        var size = -1L
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                name = c.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it >= 0 }?.let { c.getString(it) }
                size =
                    c.getColumnIndex(OpenableColumns.SIZE).takeIf { it >= 0 && !c.isNull(it) }?.let { c.getLong(it) }
                        ?: -1L
            }
        }
        val exif = resolver.openInputStream(uri)?.use { readExif(it, bounds.outWidth, bounds.outHeight) }
        return PhotoInfo(
            exif = exif ?: PhotoExifData(bounds.outWidth, bounds.outHeight),
            displayName = name,
            bytes = if (size >= 0) size else 0L,
        )
    }

    private fun readExif(
        input: java.io.InputStream,
        width: Int,
        height: Int,
    ): PhotoExifData? {
        val exif =
            try {
                ExifInterface(input)
            } catch (e: IOException) {
                Problems.expected("photos.exif.read", e)
                return null
            }
        val rotated =
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90, ExifInterface.ORIENTATION_ROTATE_270,
                ExifInterface.ORIENTATION_TRANSPOSE, ExifInterface.ORIENTATION_TRANSVERSE,
                -> true

                else -> false
            }
        // Android blanks the GPS tags of a photo for an app without ACCESS_MEDIA_LOCATION: position 0, 0 and direction 0
        // with no reference. Both then count as unknown, not as true north at the Gulf of Guinea.
        val latLon = FloatArray(2).takeIf { exif.getLatLong(it) && !(it[0] == 0f && it[1] == 0f) }
        val reference = exif.getAttribute(ExifInterface.TAG_GPS_IMG_DIRECTION_REF)?.trim().orEmpty()
        val direction =
            exif
                .getAttributeDouble(ExifInterface.TAG_GPS_IMG_DIRECTION, Double.NaN)
                .takeUnless { PhotoExif.isBlankedDirection(it, reference) } ?: Double.NaN
        val focal = exif.getAttributeInt(ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM, 0)
        return PhotoExifData(
            widthPx = if (rotated) height else width,
            heightPx = if (rotated) width else height,
            takenAtMillis =
                PhotoExif.parseDate(
                    exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL),
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        exif.getAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL)
                    } else {
                        null
                    },
                    zone(),
                ),
            lat = latLon?.get(0)?.toDouble(),
            lon = latLon?.get(1)?.toDouble(),
            bearingDeg = direction.takeIf { !it.isNaN() }?.let { PhotoExif.normalized(it) },
            bearingMagnetic = reference == "M",
            focal35mm = focal.takeIf { it > 0 },
        )
    }
}
