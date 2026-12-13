package fr.toolmap.core.track

import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The pure rules of the photos of the waypoints (P41.14.1, `docs/specs/waypoint-photos.md` § 3, § 4, § 12). */
class WaypointPhotoTest {
    private fun photo(
        id: Long = 1,
        order: Int = 0,
        access: GalleryAccess = GalleryAccess.OWNED,
        file: String? = null,
        bearing: Double? = 240.0,
    ) = WaypointPhoto(
        id = id,
        waypointId = 7,
        order = order,
        galleryUri = if (access == GalleryAccess.NONE) null else "content://media/external/images/media/$id",
        galleryAccess = access,
        file = file,
        bearingDeg = bearing,
        source = PhotoSource.PHONE_CAMERA,
    )

    @Test
    fun `what the strip shows follows the access to the original and the kept image`() {
        assertEquals(PhotoAvailability.READABLE, photo(access = GalleryAccess.OWNED).availability)
        assertEquals(PhotoAvailability.READABLE, photo(access = GalleryAccess.GRANTED).availability)
        assertEquals(PhotoAvailability.DELETED, photo(access = GalleryAccess.GONE).availability)
        assertEquals(PhotoAvailability.IN_GALLERY, photo(access = GalleryAccess.LOST).availability)
        assertEquals(PhotoAvailability.MISSING, photo(access = GalleryAccess.NONE).availability)
        // Restored after a reinstall with the « Photos » line: the original of the backup is kept privately.
        assertEquals(PhotoAvailability.READABLE, photo(access = GalleryAccess.LOST, file = "x.jpg").availability)
        assertEquals(PhotoAvailability.READABLE, photo(access = GalleryAccess.NONE, file = "x.webp").availability)
    }

    @Test
    fun `a cone needs a bearing and is lost with a deleted or missing photo, not with one in the gallery`() {
        assertTrue(photo().hasCone)
        assertFalse(photo(bearing = null).hasCone)
        assertFalse(photo(access = GalleryAccess.GONE).hasCone)
        assertFalse(photo(access = GalleryAccess.NONE).hasCone)
        assertTrue(photo(access = GalleryAccess.LOST).hasCone)
    }

    @Test
    fun `only files left for more than a day and named by no photo are swept`() {
        val day = WaypointPhotos.ABANDONED_AFTER_MILLIS
        val now = 10 * day
        val files = mapOf("a.jpg" to now - day - 1, "b.jpg" to now - day - 1, "c.jpg" to now - 1000, "d.jpg.tmp" to 0L)
        assertEquals(listOf("a.jpg", "d.jpg.tmp"), WaypointPhotos.orphanFiles(files, setOf("b.jpg"), now))
    }

    @Test
    fun `the start-up check marks a deleted original GONE and a lost right LOST`() {
        val owned = photo(access = GalleryAccess.OWNED)
        val granted = photo(access = GalleryAccess.GRANTED)
        assertNull(WaypointPhotos.checkedAccess(owned, originalExists = true, permissionHeld = false))
        assertEquals(
            GalleryAccess.GONE,
            WaypointPhotos.checkedAccess(owned, originalExists = false, permissionHeld = false),
        )
        assertNull(WaypointPhotos.checkedAccess(granted, originalExists = true, permissionHeld = true))
        assertEquals(
            GalleryAccess.LOST,
            WaypointPhotos.checkedAccess(granted, originalExists = true, permissionHeld = false),
        )
        assertEquals(
            GalleryAccess.GONE,
            WaypointPhotos.checkedAccess(granted, originalExists = false, permissionHeld = true),
        )
        // An original ToolMap does not read is never taken for deleted.
        assertNull(WaypointPhotos.checkedAccess(photo(access = GalleryAccess.LOST), false, false))
    }

    @Test
    fun `moving a photo first renumbers the strip without gap`() {
        val strip = listOf(photo(id = 1, order = 0), photo(id = 2, order = 3), photo(id = 3, order = 5))
        val moved = WaypointPhotos.moved(strip, photoId = 3, to = 0)
        assertEquals(listOf(3L, 1L, 2L), moved.map { it.id })
        assertEquals(listOf(0, 1, 2), moved.map { it.order })
        assertEquals(listOf(2L, 3L, 1L), WaypointPhotos.moved(strip, photoId = 1, to = 99).map { it.id })
    }

    @Test
    fun `images over 64 megapixels are refused`() {
        assertTrue(WaypointPhotos.acceptsSize(4000, 3000))
        assertTrue(WaypointPhotos.acceptsSize(8000, 8000))
        assertFalse(WaypointPhotos.acceptsSize(8001, 8000))
        assertFalse(WaypointPhotos.acceptsSize(0, 10))
    }

    @Test
    fun `26 mm give 67 degrees across a 4 by 3 landscape photo and 53 across a portrait one`() {
        assertEquals(67.0, PhotoExif.fieldOfView(26, 4000, 3000), 0.5)
        assertEquals(53.0, PhotoExif.fieldOfView(26, 3000, 4000), 0.5)
        assertEquals(WaypointPhoto.DEFAULT_FOV_DEG, PhotoExif.fieldOfView(null, 4000, 3000))
    }

    @Test
    fun `the EXIF date is read with its offset, or in the phone's zone`() {
        val paris = ZoneId.of("Europe/Paris")
        // 2026-12-08 10:42 in Paris (UTC+1) = 09:42 UTC.
        assertEquals(1_796_722_920_000L, PhotoExif.parseDate("2026:12:08 10:42:00", null, paris))
        assertEquals(1_796_722_920_000L, PhotoExif.parseDate("2026:12:08 10:42:00", "+01:00", ZoneId.of("UTC")))
        assertNull(PhotoExif.parseDate("0000:00:00 00:00:00", null, paris))
        assertNull(PhotoExif.parseDate("  ", null, paris))
    }
}
