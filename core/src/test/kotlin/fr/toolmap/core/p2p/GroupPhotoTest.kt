package fr.toolmap.core.p2p

import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The photo of a waypoint in the shape of its point (P41.14.6, `docs/specs/waypoint-photos.md` § 10). */
class GroupPhotoTest {
    private fun webp(size: Int): ByteArray =
        ByteArray(size).also {
            "RIFF".toByteArray().copyInto(it)
            "WEBP".toByteArray().copyInto(it, 8)
        }

    @Test
    fun `a photo goes and comes back with its bearing, field, place and time`() {
        val image = webp(10_588)
        val block =
            GroupPhotos.pack(
                GroupPhoto(
                    image,
                    bearingDeg = 240.04,
                    fovDeg = 66.4,
                    originLat = 45.8786123,
                    originLon = 6.8875,
                    takenSec = 1_765_000_000L,
                ),
            )
        assertEquals(1 + 1 + 2 + 1 + 8 + 4 + image.size, block.size)
        assertTrue(block.size <= GroupShape.MAX_BYTES)
        val back = GroupPhotos.unpack(block)
        assertContentEquals(image, back.image)
        assertEquals(240.0, back.bearingDeg)
        assertEquals(66.0, back.fovDeg)
        assertEquals(45.8786123, assertNotNull(back.originLat), 1e-7)
        assertEquals(6.8875, assertNotNull(back.originLon), 1e-7)
        assertEquals(1_765_000_000L, back.takenSec)
    }

    @Test
    fun `what is not known stays unknown, and a bearing turns into 0 to 359,9`() {
        val back = GroupPhotos.unpack(GroupPhotos.pack(GroupPhoto(webp(20))))
        assertNull(back.bearingDeg)
        assertNull(back.fovDeg)
        assertNull(back.originLat)
        assertNull(back.takenSec)
        assertEquals(350.0, GroupPhotos.unpack(GroupPhotos.pack(GroupPhoto(webp(20), bearingDeg = -10.0))).bearingDeg)
        assertEquals(0.0, GroupPhotos.unpack(GroupPhotos.pack(GroupPhoto(webp(20), bearingDeg = 359.98))).bearingDeg)
    }

    @Test
    fun `another version, a bearing out of range or an image that is not a WebP do not read`() {
        val good = GroupPhotos.pack(GroupPhoto(webp(20), bearingDeg = 10.0))
        assertFailsWith<WireException> { GroupPhotos.unpack(good.copyOf().also { it[0] = 2 }) }
        assertFailsWith<WireException> {
            GroupPhotos.unpack(
                good.copyOf().also {
                    it[2] = 0x0E
                    it[3] = 0x10
                },
            )
        }
        assertFailsWith<WireException> { GroupPhotos.unpack(good.copyOf().also { it[17] = 'X'.code.toByte() }) }
        assertFailsWith<WireException> { GroupPhotos.unpack(good.copyOf(10)) }
        assertFailsWith<IllegalArgumentException> {
            GroupPhotos.pack(GroupPhoto(webp(GroupPhotos.MAX_IMAGE_BYTES + 1)))
        }
    }

    @Test
    fun `the image is made smaller side by side and quality by quality until it fits`() {
        val tried = ArrayList<Pair<Int, Int>>()
        val fit =
            GroupPhotos.fit { side, quality ->
                tried += side to quality
                ByteArray(side * quality / 2)
            }
        // 480 × 40 / 2 = 9 600 bytes: the first that fits.
        assertEquals(listOf(480 to 60, 480 to 50, 480 to 40), tried)
        assertEquals(480 to 40, assertNotNull(fit).second to fit.third)
        assertNull(GroupPhotos.fit { _, _ -> ByteArray(GroupPhotos.MAX_IMAGE_BYTES + 1) })
        assertNull(GroupPhotos.fit { _, _ -> null })
    }

    @Test
    fun `a point carries its photo, a version before sees a waypoint, a bad block gives none`() {
        val block = GroupPhotos.pack(GroupPhoto(webp(30), bearingDeg = 70.0))
        val point =
            GroupPoint(
                1,
                2,
                1,
                45.0,
                6.0,
                name = "Crevasse ouverte",
                createdSec = 10,
                shape = Base64.getEncoder().encodeToString(block),
            )
        assertEquals(70.0, point.photo()?.bearingDeg)
        assertNull(point.copy(shape = Base64.getEncoder().encodeToString(byteArrayOf(9, 9, 9))).photo())
        assertNull(point.copy(shape = "").photo())
        assertNull(point.copy(kind = GroupItemKind.TRACK).photo())
    }

    @Test
    fun `ten points with a photo per member at once`() {
        val shape = Base64.getEncoder().encodeToString(GroupPhotos.pack(GroupPhoto(webp(20))))
        val points =
            listOf(
                GroupPoint(1, 7, 1, 45.0, 6.0, name = "a", createdSec = 10, shape = shape),
                GroupPoint(2, 7, 1, 45.0, 6.0, name = "b", createdSec = 10),
                GroupPoint(3, 7, 1, 45.0, 6.0, name = "c", createdSec = 10, shape = shape, removedBy = 7),
                GroupPoint(4, 7, 1, 45.0, 6.0, name = "d", createdSec = 10, shape = shape, expiresSec = 20),
                GroupPoint(5, 8, 1, 45.0, 6.0, name = "e", createdSec = 10, shape = shape),
            )
        assertEquals(1, GroupPhotos.countOf(points, author = 7, nowSec = 30))
        assertEquals(2, GroupPhotos.countOf(points, author = 7, nowSec = 15))
    }
}
