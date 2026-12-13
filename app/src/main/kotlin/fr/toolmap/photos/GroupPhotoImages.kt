package fr.toolmap.photos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import fr.toolmap.core.p2p.GroupPhoto
import fr.toolmap.core.p2p.GroupPhotos
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.track.WaypointPhoto
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

/** What the send dialog tells of the photo that goes with the point: « 480 × 360 · 10 Ko ». */
data class GroupPhotoFit(
    val photo: GroupPhoto,
    val widthPx: Int,
    val heightPx: Int,
)

/**
 * The reduced photo of a waypoint sent to the group (P41.14.6, `docs/specs/waypoint-photos.md` § 10): a lossy WebP
 * without EXIF, of 480 px on its long side, then 400, 320 or 240, at a quality of 60 down to 20, until it fits
 * [GroupPhotos.MAX_IMAGE_BYTES]; and the careful decoding of a photo received.
 */
object GroupPhotoImages {
    /** The image of the original is read at about twice the largest side tried. */
    private const val READ_PX = 960

    /** A received image larger than this is decoded reduced (a few KB of WebP can claim a huge size). */
    private const val RECEIVED_MAX_PX = 1024

    /** The photo of [photo] for the group; `null` when it cannot be read or does not fit. Blocking. */
    fun encode(
        context: Context,
        photo: WaypointPhoto,
    ): GroupPhotoFit? {
        val upright = PhotoImages.full(context, photo, READ_PX) ?: return null
        return encode(upright, photo)
    }

    /** [upright] reduced and compressed for the group, with the bearing, field, place and time of [photo]. */
    fun encode(
        upright: Bitmap,
        photo: WaypointPhoto,
    ): GroupPhotoFit? {
        val long = maxOf(upright.width, upright.height)
        if (long <= 0) return null
        var size = 0 to 0
        val scaled = HashMap<Int, Bitmap>()
        val fit =
            GroupPhotos.fit { side, quality ->
                val target = minOf(side, long)
                val bitmap =
                    scaled.getOrPut(target) {
                        val scale = target.toFloat() / long
                        val w = (upright.width * scale).roundToInt().coerceAtLeast(1)
                        val h = (upright.height * scale).roundToInt().coerceAtLeast(1)
                        Bitmap.createScaledBitmap(upright, w, h, true)
                    }
                size = bitmap.width to bitmap.height
                webp(bitmap, quality)
            } ?: return null
        return GroupPhotoFit(
            GroupPhoto(
                image = fit.first,
                bearingDeg = photo.bearingDeg,
                fovDeg = photo.fovDeg,
                originLat = photo.originLat,
                originLon = photo.originLon,
                takenSec = photo.takenAtMillis?.let { it / MS_PER_S },
            ),
            size.first,
            size.second,
        )
    }

    /** The image of a photo received from a member; `null` when it does not decode. */
    fun decode(image: ByteArray): Bitmap? =
        catchExpected("photos.group.decode", IllegalArgumentException::class) {
            // Bytes sent by another member: the size is read first, a larger image is decoded reduced.
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(image, 0, image.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > RECEIVED_MAX_PX) sample *= 2
            BitmapFactory.decodeByteArray(image, 0, image.size, BitmapFactory.Options().apply { inSampleSize = sample })
        }.getOrNull()

    /** Width and height of a received image, without decoding it; `null` when it is not an image. */
    fun size(image: ByteArray): Pair<Int, Int>? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(image, 0, image.size, bounds)
        return if (bounds.outWidth > 0 && bounds.outHeight > 0) bounds.outWidth to bounds.outHeight else null
    }

    @Suppress("DEPRECATION")
    private fun webp(
        bitmap: Bitmap,
        quality: Int,
    ): ByteArray? {
        val format =
            if (Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.R
            ) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                Bitmap.CompressFormat.WEBP
            }
        val out = ByteArrayOutputStream()
        return if (bitmap.compress(format, quality, out)) out.toByteArray() else null
    }

    private const val MS_PER_S = 1000L
}
