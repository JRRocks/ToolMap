package fr.toolmap.core.track

import fr.toolmap.core.problem.Problems
import java.time.DateTimeException
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.atan
import kotlin.math.hypot

/** What ToolMap reads in the EXIF of a photo (P41.14, § 3, § 5), and the pure maths behind it. */
data class PhotoExifData(
    val widthPx: Int,
    val heightPx: Int,
    val takenAtMillis: Long? = null,
    val lat: Double? = null,
    val lon: Double? = null,
    /** `GPSImgDirection`, already true or magnetic as `GPSImgDirectionRef` says (§ 5). */
    val bearingDeg: Double? = null,
    val bearingMagnetic: Boolean = false,
    val focal35mm: Int? = null,
)

object PhotoExif {
    /** Diagonal of a 24 × 36 mm frame, the base of `FocalLengthIn35mmFilm`. */
    private val FULL_FRAME_DIAGONAL_MM = hypot(24.0, 36.0)

    private val EXIF_DATE = DateTimeFormatter.ofPattern("yyyy:MM:dd HH:mm:ss")

    /**
     * Field of view along the horizontal side of a [widthPx] × [heightPx] photo (as shown, orientation applied), from
     * its 35 mm equivalent focal length, by the diagonal (§ 3): 26 mm give 67° across a 4:3 landscape photo and 53°
     * across a portrait one. [DEFAULT][WaypointPhoto.DEFAULT_FOV_DEG] when the focal length is unknown.
     */
    fun fieldOfView(
        focal35mm: Int?,
        widthPx: Int,
        heightPx: Int,
    ): Double {
        if (focal35mm == null || focal35mm <= 0 || widthPx <= 0 || heightPx <= 0) return WaypointPhoto.DEFAULT_FOV_DEG
        val side = FULL_FRAME_DIAGONAL_MM * widthPx / hypot(widthPx.toDouble(), heightPx.toDouble())
        return Math.toDegrees(2 * atan(side / (2.0 * focal35mm)))
    }

    /**
     * The time of an EXIF `DateTimeOriginal` (`2026:12:08 10:42:00`), with its `OffsetTimeOriginal` (`+01:00`) when
     * there is one, otherwise in [zone] (the phone's). `null` when it does not parse (`0000:00:00 00:00:00`...).
     */
    fun parseDate(
        dateTime: String?,
        offset: String?,
        zone: ZoneId,
    ): Long? {
        val text = dateTime?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return try {
            val local = LocalDateTime.parse(text, EXIF_DATE)
            val at =
                offset?.trim()?.takeIf {
                    it.isNotEmpty()
                }?.let { OffsetDateTime.of(local, ZoneOffset.of(it)).toInstant() }
                    ?: local.atZone(zone).toInstant()
            at.toEpochMilli()
        } catch (e: DateTimeException) {
            Problems.expected("photos.exif.date", e)
            null
        }
    }

    /** A bearing in [0, 360). */
    fun normalized(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0

    /**
     * Whether `GPSImgDirection` [deg] with `GPSImgDirectionRef` [reference] is the blank Android leaves when it hides the
     * GPS tags of a photo from an app without `ACCESS_MEDIA_LOCATION`: 0 with no reference ("T" true, "M" magnetic). A
     * camera that writes a direction also writes its reference; a real 0° keeps « T » or « M ».
     */
    fun isBlankedDirection(
        deg: Double,
        reference: String?,
    ): Boolean = deg == 0.0 && reference?.trim() != "T" && reference?.trim() != "M"
}
