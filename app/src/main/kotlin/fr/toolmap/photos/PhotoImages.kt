package fr.toolmap.photos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.annotation.VisibleForTesting
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.data.photos.AndroidPhotoMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream

/**
 * The images of the photos of the waypoints (`docs/specs/waypoint-photos.md` § 4.2): read from the original in the
 * gallery (ToolMap keeps no copy, Q17 B) or from the image ToolMap keeps, reduced, upright, and the thumbnails kept in
 * an 8 MB memory cache.
 */
object PhotoImages {
    private const val CACHE_BYTES = 8 * 1024 * 1024

    private val cache =
        object : LruCache<String, Bitmap>(CACHE_BYTES) {
            override fun sizeOf(
                key: String,
                value: Bitmap,
            ): Int = value.allocationByteCount
        }

    /** Test renders only: draws the photos without a gallery (Robolectric reads no `content://` image). */
    @VisibleForTesting
    internal var testImages: ((WaypointPhoto) -> Bitmap?)? = null

    /** Where the image of [photo] is read: the original when ToolMap reads it, else the image it keeps. */
    fun source(
        context: Context,
        photo: WaypointPhoto,
    ): Uri? =
        when {
            photo.galleryAccess.readsOriginal && photo.galleryUri != null -> Uri.parse(photo.galleryUri)
            photo.file != null -> Uri.fromFile(File(File(context.filesDir, AndroidPhotoMedia.FOLDER), photo.file))
            else -> null
        }

    /** A thumbnail of about [sizePx] on its smaller side; `null` when it cannot be read. Blocking. */
    fun thumbnail(
        context: Context,
        photo: WaypointPhoto,
        sizePx: Int,
    ): Bitmap? {
        testImages?.let { return it(photo) }
        val uri = source(context, photo) ?: return null
        val key = "$uri@$sizePx"
        cache.get(key)?.let { return it }
        val bitmap =
            catchExpected(
                "photos.thumbnail",
                IOException::class,
                SecurityException::class,
                IllegalArgumentException::class,
            ) {
                // An original of the gallery may be gone or no longer readable: § 4.3, § 11.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content") {
                    context.contentResolver.loadThumbnail(uri, Size(sizePx, sizePx), null)
                } else {
                    decode(context, uri, sizePx, smallerSide = true)
                }
            }.getOrNull() ?: return null
        cache.put(key, bitmap)
        return bitmap
    }

    /** The photo for the viewer, at most [maxPx] on its larger side; `null` when it cannot be read. Blocking. */
    fun full(
        context: Context,
        photo: WaypointPhoto,
        maxPx: Int,
    ): Bitmap? {
        testImages?.let { return it(photo) }
        val uri = source(context, photo) ?: return null
        return catchExpected(
            "photos.full",
            IOException::class,
            SecurityException::class,
            IllegalArgumentException::class,
        ) {
            // Same as the thumbnail: the original may have left the gallery since.
            decode(context, uri, maxPx, smallerSide = false)
        }.getOrNull()
    }

    /** Forgets the cached thumbnails (a photo relinked, removed...). */
    fun clear() = cache.evictAll()

    private fun decode(
        context: Context,
        uri: Uri,
        targetPx: Int,
        smallerSide: Boolean,
    ): Bitmap? {
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source =
                if (uri.scheme ==
                    "file"
                ) {
                    ImageDecoder.createSource(File(requireNotNull(uri.path)))
                } else {
                    ImageDecoder.createSource(resolver, uri)
                }
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val side =
                    if (smallerSide) {
                        minOf(
                            info.size.width,
                            info.size.height,
                        )
                    } else {
                        maxOf(info.size.width, info.size.height)
                    }
                decoder.setTargetSampleSize(sampleFor(side, targetPx))
            }
        }
        val open = { resolver.openInputStream(uri) }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val side =
            if (smallerSide) {
                minOf(
                    bounds.outWidth,
                    bounds.outHeight,
                )
            } else {
                maxOf(bounds.outWidth, bounds.outHeight)
            }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleFor(side, targetPx) }
        val decoded = open()?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val rotation = open()?.use { degrees(it) } ?: 0
        if (rotation == 0) return decoded
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
    }

    private fun sampleFor(
        side: Int,
        targetPx: Int,
    ): Int {
        var sample = 1
        while (side / (sample * 2) >= targetPx) sample *= 2
        return sample
    }

    private fun degrees(input: InputStream): Int =
        when (ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
}

/** The thumbnail of [photo], loaded off the main thread; `null` while it loads or when it cannot be read. */
@Composable
fun rememberThumbnail(
    photo: WaypointPhoto,
    sizePx: Int,
): State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(null, photo.galleryUri, photo.file, photo.galleryAccess, sizePx) {
        value = withContext(Dispatchers.IO) { PhotoImages.thumbnail(context, photo, sizePx) }?.asImageBitmap()
    }
}

/** The photo for the viewer, loaded off the main thread. */
@Composable
fun rememberFullPhoto(
    photo: WaypointPhoto,
    maxPx: Int,
): State<ImageBitmap?> {
    val context = LocalContext.current
    return produceState<ImageBitmap?>(null, photo.galleryUri, photo.file, photo.galleryAccess, maxPx) {
        value = withContext(Dispatchers.IO) { PhotoImages.full(context, photo, maxPx) }?.asImageBitmap()
    }
}
