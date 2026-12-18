package fr.toolmap.data.photos

import android.database.sqlite.SQLiteDatabase
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.core.track.WaypointPhotos
import fr.toolmap.data.tracks.ItemKind
import fr.toolmap.data.tracks.ItemRef
import fr.toolmap.data.tracks.TrackDatabase
import fr.toolmap.data.tracks.TrackRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A [PhotoMedia] that remembers what it was asked to do. */
class FakePhotoMedia : PhotoMedia {
    val deleted = mutableListOf<String>()
    val released = mutableListOf<String>()
    val files = mutableMapOf<String, Long>()
    val existing = mutableSetOf<String>()
    val grants = mutableSetOf<String>()
    var pendingSwept = 0
    var gallery: String? = null

    override fun deleteFile(name: String) {
        deleted += name
        files.remove(name)
    }

    override fun releaseGrant(uri: String) {
        released += uri
        grants.remove(uri)
    }

    override fun files(): Map<String, Long> = files.toMap()

    override fun originalExists(uri: String): Boolean = uri in existing

    override fun heldGrants(): Set<String> = grants.toSet()

    override fun deleteAbandonedPending(olderThanMillis: Long): Int = pendingSwept

    override fun galleryVersion(): String? = gallery
}

/** The photos of the waypoints in the library (P41.14.1): migration 3 → 4, add, order, remove, delete, sweep. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WaypointPhotoRepositoryTest {
    private lateinit var db: TrackDatabase
    private lateinit var media: FakePhotoMedia
    private lateinit var repo: TrackRepository
    private var clock = 10 * WaypointPhotos.ABANDONED_AFTER_MILLIS

    @Before
    fun setUp() {
        db = TrackDatabase.inMemory(RuntimeEnvironment.getApplication())
        media = FakePhotoMedia()
        repo = TrackRepository(db, now = { clock }, media = media)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun run(block: suspend () -> Unit) = runBlocking { block() }

    private fun gallery(
        waypointId: Long,
        n: Int,
        access: GalleryAccess = GalleryAccess.OWNED,
    ) = WaypointPhoto(
        waypointId = waypointId,
        order = 0,
        galleryUri = "content://media/external/images/media/$n",
        galleryName = "ToolMap_20261208_10420$n.jpg",
        galleryAccess = access,
        widthPx = 4000,
        heightPx = 3000,
        bytes = 3_600_000,
        bearingDeg = 240.0,
        source = if (access == GalleryAccess.GRANTED) PhotoSource.GALLERY else PhotoSource.PHONE_CAMERA,
    )

    private fun kept(
        waypointId: Long,
        name: String,
    ) = WaypointPhoto(
        waypointId = waypointId,
        order = 0,
        file = name,
        widthPx = 480,
        heightPx = 360,
        bytes = 10_588,
        source = PhotoSource.GROUP,
    )

    private suspend fun waypoint(
        name: String = "Aiguille du Midi",
        folderId: Long? = null,
    ) = repo.createWaypoint(Waypoint(45.87861, 6.88750, ele = 3842.0, name = name), folderId)

    @Test
    fun `photos come back in the order they were added, and the count follows`() =
        run {
            val w = waypoint()
            val ids = (1..3).map { assertNotNull(repo.addPhoto(gallery(w, it))) }
            val photos = repo.photos(w)
            assertEquals(ids, photos.map { it.id })
            assertEquals(listOf(0, 1, 2), photos.map { it.order })
            assertEquals(240.0, photos[0].bearingDeg)
            assertEquals(GalleryAccess.OWNED, photos[0].galleryAccess)
            assertEquals(mapOf(w to 3), repo.photoCounts.first())
        }

    @Test
    fun `a waypoint takes 20 photos at most`() =
        run {
            val w = waypoint()
            repeat(WaypointPhoto.MAX_PER_WAYPOINT) { assertNotNull(repo.addPhoto(gallery(w, it))) }
            assertNull(repo.addPhoto(gallery(w, 99)))
            assertNull(repo.addPhoto(gallery(12345, 1)))
        }

    @Test
    fun `putting a photo first changes the order`() =
        run {
            val w = waypoint()
            val ids = (1..3).map { assertNotNull(repo.addPhoto(gallery(w, it))) }
            repo.movePhoto(ids[2], 0)
            assertEquals(listOf(ids[2], ids[0], ids[1]), repo.photos(w).map { it.id })
            assertEquals(listOf(0, 1, 2), repo.photos(w).map { it.order })
        }

    @Test
    fun `removing a photo deletes its row and kept image, gives back its right, never the original`() =
        run {
            val w = waypoint()
            val owned = assertNotNull(repo.addPhoto(gallery(w, 1)))
            val granted = assertNotNull(repo.addPhoto(gallery(w, 2, GalleryAccess.GRANTED)))
            val group = assertNotNull(repo.addPhoto(kept(w, "0f8fad5b-d9cb-469f-a165-70867728950e.webp")))
            repo.removePhoto(owned)
            assertEquals(emptyList(), media.deleted)
            assertEquals(emptyList(), media.released)
            repo.removePhoto(granted)
            assertEquals(listOf("content://media/external/images/media/2"), media.released)
            repo.removePhoto(group)
            assertEquals(listOf("0f8fad5b-d9cb-469f-a165-70867728950e.webp"), media.deleted)
            assertEquals(emptyList(), repo.photos(w))
        }

    @Test
    fun `removing a photo renumbers the strip`() =
        run {
            val w = waypoint()
            val ids = (1..3).map { assertNotNull(repo.addPhoto(gallery(w, it))) }
            repo.removePhoto(ids[0])
            assertEquals(listOf(0, 1), repo.photos(w).map { it.order })
            val fourth = assertNotNull(repo.addPhoto(gallery(w, 4)))
            assertEquals(2, repo.photos(w).first { it.id == fourth }.order)
        }

    @Test
    fun `deleting a waypoint deletes its photo rows and kept images, the originals stay`() =
        run {
            val w = waypoint()
            val other = waypoint("Refuge")
            repo.addPhoto(gallery(w, 1))
            repo.addPhoto(gallery(w, 2, GalleryAccess.GRANTED))
            repo.addPhoto(kept(w, "a.webp"))
            repo.addPhoto(gallery(other, 3))
            repo.delete(ItemRef(ItemKind.WAYPOINT, w))
            assertEquals(emptyList(), repo.photos(w))
            assertEquals(1, repo.photos(other).size)
            assertEquals(listOf("a.webp"), media.deleted)
            assertEquals(listOf("content://media/external/images/media/2"), media.released)
        }

    @Test
    fun `deleting a folder deletes the photos of the waypoints of its sub-folders`() =
        run {
            val top = assertNotNull(repo.createFolder(null, "Randos"))
            val child = assertNotNull(repo.createFolder(top, "Jour 1"))
            val w = waypoint(folderId = child)
            val outside = waypoint("Ailleurs")
            repo.addPhoto(kept(w, "b.webp"))
            repo.addPhoto(kept(outside, "c.webp"))
            repo.deleteFolder(top)
            assertEquals(listOf("b.webp"), media.deleted)
            assertEquals(1, repo.photos(outside).size)
        }

    @Test
    fun `the start-up sweep deletes old orphan files and marks GONE and LOST photos`() =
        run {
            val w = waypoint()
            val owned = assertNotNull(repo.addPhoto(gallery(w, 1)))
            val gone = assertNotNull(repo.addPhoto(gallery(w, 2)))
            val granted = assertNotNull(repo.addPhoto(gallery(w, 3, GalleryAccess.GRANTED)))
            val lost = assertNotNull(repo.addPhoto(gallery(w, 4, GalleryAccess.GRANTED)))
            repo.addPhoto(kept(w, "kept.webp"))
            media.existing += listOf(1, 3, 4).map { "content://media/external/images/media/$it" }
            media.grants += "content://media/external/images/media/3"
            val day = WaypointPhotos.ABANDONED_AFTER_MILLIS
            media.files += mapOf("kept.webp" to 0L, "old.jpg" to clock - day - 1, "young.jpg" to clock - 1000)
            media.pendingSwept = 1
            val sweep = PhotoHousekeeping(repo, media, now = { clock }).sweep()
            assertEquals(PhotoSweep(filesDeleted = 1, pendingDeleted = 1, gone = 1, lost = 1), sweep)
            assertEquals(listOf("old.jpg"), media.deleted)
            val access = repo.photos(w).associate { it.id to it.galleryAccess }
            assertEquals(GalleryAccess.OWNED, access[owned])
            assertEquals(GalleryAccess.GONE, access[gone])
            assertEquals(GalleryAccess.GRANTED, access[granted])
            assertEquals(GalleryAccess.LOST, access[lost])
        }

    private fun marker(text: String?) =
        File.createTempFile("photos-restored", ".txt").apply {
            if (text == null) delete() else writeText(text)
        }

    @Test
    fun `after a restore on the same gallery, a readable original stays and an unreadable one shows the saved copy`() =
        run {
            val w = waypoint()
            val readable = assertNotNull(repo.photo(assertNotNull(repo.addPhoto(gallery(w, 1)))))
            val unreadable = assertNotNull(repo.photo(assertNotNull(repo.addPhoto(gallery(w, 2)))))
            val missing = assertNotNull(repo.addPhoto(kept(w, "group.webp")))
            media.existing += "content://media/external/images/media/1"
            media.files +=
                mapOf(WaypointPhotos.backupName(readable) to clock, WaypointPhotos.backupName(unreadable) to clock)
            media.gallery = "g1"
            val marker = marker("g1")
            val sweep = PhotoHousekeeping(repo, media, now = { clock }, restoreMarker = marker).sweep()
            assertEquals(2, sweep.restored)
            assertTrue(!marker.exists())
            val photos = repo.photos(w).associateBy { it.id }
            assertEquals(readable, photos[readable.id])
            assertEquals(listOf(WaypointPhotos.backupName(readable)), media.deleted)
            assertEquals(GalleryAccess.LOST, photos[unreadable.id]?.galleryAccess)
            assertEquals(WaypointPhotos.backupName(unreadable), photos[unreadable.id]?.file)
            assertEquals(unreadable.galleryUri, photos[unreadable.id]?.galleryUri)
            assertNull(photos[missing]?.file)
            assertEquals(GalleryAccess.NONE, photos[missing]?.galleryAccess)
        }

    @Test
    fun `after a restore on another gallery, or one the backup did not note, the gallery links go`() =
        run {
            for (noted in listOf("g0", "")) {
                val w = waypoint("Lac $noted")
                val withCopy = assertNotNull(repo.photo(assertNotNull(repo.addPhoto(gallery(w, 1)))))
                val without = assertNotNull(repo.addPhoto(gallery(w, 2)))
                media.existing += "content://media/external/images/media/1"
                media.files.clear()
                media.files += WaypointPhotos.backupName(withCopy) to clock
                media.gallery = ""
                val sweep = PhotoHousekeeping(repo, media, now = { clock }, restoreMarker = marker(noted)).sweep()
                // The second round also sorts again the photos of the first, whose copies were cleared.
                if (noted == "g0") assertEquals(2, sweep.restored)
                val photos = repo.photos(w).associateBy { it.id }
                assertNull(photos[withCopy.id]?.galleryUri)
                assertEquals(WaypointPhotos.backupName(withCopy), photos[withCopy.id]?.file)
                assertNull(photos[without]?.galleryUri)
                assertNull(photos[without]?.file)
                assertEquals(GalleryAccess.NONE, photos[without]?.galleryAccess)
            }
        }

    @Test
    fun `without a restore marker, the sweep leaves the gallery links alone`() =
        run {
            val w = waypoint()
            repo.addPhoto(gallery(w, 1))
            media.existing += "content://media/external/images/media/1"
            val sweep = PhotoHousekeeping(repo, media, now = { clock }, restoreMarker = marker(null)).sweep()
            assertEquals(0, sweep.restored)
            assertNotNull(repo.photos(w).single().galleryUri)
        }

    @Test
    fun `a version 3 library opens as the current version with its data kept`() {
        val context = RuntimeEnvironment.getApplication()
        val name = "tracks-v3-test.db"
        context.deleteDatabase(name)
        val schema = File(System.getProperty("user.dir"), "schemas/fr.toolmap.data.tracks.TrackDatabase/3.json")
        val database = JSONObject(schema.readText()).getJSONObject("database")
        val raw =
            SQLiteDatabase.openOrCreateDatabase(
                context.getDatabasePath(name).apply {
                    parentFile?.mkdirs()
                },
                null,
            )
        val entities = database.getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val entity = entities.getJSONObject(i)
            val table = entity.getString("tableName")
            raw.execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
            val indices = entity.optJSONArray("indices") ?: continue
            for (j in 0 until indices.length()) {
                raw.execSQL(indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
            }
        }
        val setup = database.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) raw.execSQL(setup.getString(i))
        raw.execSQL(
            "INSERT INTO waypoints (id, name, lat, lon, visible, createdAt) VALUES (5, 'Refuge', 45.0, 6.0, 1, 1)",
        )
        raw.version = 3
        raw.close()

        val migrated =
            androidx.room.Room.databaseBuilder(
                context,
                TrackDatabase::class.java,
                name,
            ).allowMainThreadQueries().build()
        try {
            val repository = TrackRepository(migrated, media = media)
            runBlocking {
                assertEquals("Refuge", repository.loadWaypoint(5)?.name)
                assertNotNull(repository.addPhoto(gallery(5, 1)))
                assertEquals(1, repository.photos(5).size)
                // 5 to 6 (2026-12-18): the new setting starts as « comme le dossier » and is kept.
                val kept = assertNotNull(repository.loadWaypoint(5))
                assertNull(kept.fullSizeZoom)
                repository.updateWaypoint(5, kept.copy(fullSizeZoom = 14))
                assertEquals(14, repository.loadWaypoint(5)?.fullSizeZoom)
            }
            assertEquals(TrackDatabase.VERSION, migrated.openHelper.readableDatabase.version)
            assertTrue(TrackDatabase.VERSION == 6, "the icon size of a waypoint and of a folder, 2026-12-18")
        } finally {
            migrated.close()
            context.deleteDatabase(name)
        }
    }
}
