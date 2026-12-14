package fr.toolmap.core.p2p

import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * The photo of a waypoint shared with the group (P41.14.6, `docs/specs/waypoint-photos.md` § 10): carried in the shape
 * of the point itself, its kind staying [GroupItemKind.WAYPOINT], so that a version before reads the waypoint and
 * ignores the photo. [image] is a small WebP without EXIF.
 */
class GroupPhoto(
    val image: ByteArray,
    /** True bearing of the shot, clockwise from north, in degrees. */
    val bearingDeg: Double? = null,
    /** Field of view of the photo's horizontal side, in degrees. */
    val fovDeg: Double? = null,
    val originLat: Double? = null,
    val originLon: Double? = null,
    /** Epoch seconds of the shot. */
    val takenSec: Long? = null,
)

/** The block of a [GroupPhoto] in the shape of a point, and the rules of the photos of the group (§ 10). */
object GroupPhotos {
    const val VERSION = 1

    /** The WebP at most: room left for the header and fields to come, under [GroupShape.MAX_BYTES]. */
    const val MAX_IMAGE_BYTES = 11_776

    /** Points with a photo one member may have in the group at once (Q10 A). */
    const val MAX_PER_MEMBER = 10

    /** The long sides tried, then for each the qualities, until the image fits [MAX_IMAGE_BYTES]. */
    val SIDES = listOf(480, 400, 320, 240)
    val QUALITIES = listOf(60, 50, 40, 30, 20)

    private const val FLAG_BEARING = 1
    private const val FLAG_ORIGIN = 2
    private const val COORD_SCALE = 1e7
    private const val TENTHS = 10.0
    private const val FULL_TURN_TENTHS = 3600
    private const val MAX_FOV = 255
    private const val MAX_U32 = 0xFFFFFFFFL
    private const val WEBP_HEADER = 12

    fun pack(photo: GroupPhoto): ByteArray {
        require(photo.image.size <= MAX_IMAGE_BYTES) { "photo image too large" }
        val bearing = photo.bearingDeg?.takeIf { it.isFinite() }
        val origin = photo.originLat?.let { lat -> photo.originLon?.let { lon -> lat to lon } }
        var flags = 0
        if (bearing != null) flags = flags or FLAG_BEARING
        if (origin != null) flags = flags or FLAG_ORIGIN
        val tenths =
            bearing?.let { ((it * TENTHS).roundToInt() % FULL_TURN_TENTHS + FULL_TURN_TENTHS) % FULL_TURN_TENTHS } ?: 0
        return ByteWriter()
            .u8(VERSION)
            .u8(flags)
            .u16(tenths)
            .u8(photo.fovDeg?.takeIf { it.isFinite() }?.roundToInt()?.coerceIn(0, MAX_FOV) ?: 0)
            .i32(origin?.let { (it.first * COORD_SCALE).roundToLong().toInt() } ?: 0)
            .i32(origin?.let { (it.second * COORD_SCALE).roundToLong().toInt() } ?: 0)
            .u32(photo.takenSec?.coerceIn(0, MAX_U32) ?: 0)
            .bytes(photo.image)
            .toByteArray()
    }

    /** Reads a block; throws [WireException] for another version, a field out of range or anything but a WebP. */
    fun unpack(bytes: ByteArray): GroupPhoto {
        val r = ByteReader(bytes)
        val version = r.u8()
        if (version != VERSION) throw WireException("photo block version $version")
        val flags = r.u8()
        val tenths = r.u16()
        if (tenths >= FULL_TURN_TENTHS) throw WireException("photo bearing out of range")
        val fov = r.u8()
        val lat = r.i32() / COORD_SCALE
        val lon = r.i32() / COORD_SCALE
        val taken = r.u32()
        val image = r.rest()
        if (image.size > MAX_IMAGE_BYTES || !isWebp(image)) throw WireException("photo image not a WebP")
        val origin = flags and FLAG_ORIGIN != 0
        if (origin && (lat !in -90.0..90.0 || lon !in -180.0..180.0)) throw WireException("photo origin out of range")
        return GroupPhoto(
            image = image,
            bearingDeg = if (flags and FLAG_BEARING != 0) tenths / TENTHS else null,
            fovDeg = fov.takeIf { it > 0 }?.toDouble(),
            originLat = if (origin) lat else null,
            originLon = if (origin) lon else null,
            takenSec = taken.takeIf { it > 0 },
        )
    }

    /**
     * The first image [encode] gives that fits [MAX_IMAGE_BYTES], trying the long sides of [SIDES] and, for each, the
     * qualities of [QUALITIES]; `null` when none does (or [encode] gives nothing). Returns the image, side and quality.
     */
    fun fit(encode: (side: Int, quality: Int) -> ByteArray?): Triple<ByteArray, Int, Int>? {
        for (side in SIDES) {
            for (quality in QUALITIES) {
                val image = encode(side, quality) ?: return null
                if (image.size <= MAX_IMAGE_BYTES) return Triple(image, side, quality)
            }
        }
        return null
    }

    /** Points of [author] with a photo still in the group at [nowSec]: against [MAX_PER_MEMBER]. */
    fun countOf(
        points: Collection<GroupPoint>,
        author: Long,
        nowSec: Long,
    ): Int =
        points.count {
            it.author == author && it.kind == GroupItemKind.WAYPOINT && it.shape.isNotEmpty() && !it.removed &&
                !it.isOver(nowSec)
        }

    private fun isWebp(image: ByteArray): Boolean =
        image.size >= WEBP_HEADER &&
            String(image, 0, 4, Charsets.US_ASCII) == "RIFF" &&
            String(image, 8, 4, Charsets.US_ASCII) == "WEBP"
}
