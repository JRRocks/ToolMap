package fr.toolmap.data.photos

import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.TrackImporter
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.data.tracks.TrackDatabase
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.data.tracks.TrackSelection
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The KMZ with the photos of the waypoints (P41.14.5, § 9.1): written from the library, read back into it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class KmzFilesTest {
    @get:Rule
    val temp = TemporaryFolder()

    private val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte()) + "JPEG-A".toByteArray()
    private val webp = "RIFF\u0000\u0000\u0000\u0000WEBPVP8 ".toByteArray(Charsets.ISO_8859_1)
    private val heic = "\u0000\u0000\u0000\u0018ftypheic".toByteArray(Charsets.ISO_8859_1)

    /** Images by gallery address or kept name; [kept] what came in. */
    private class Store : PhotoStore {
        val images = HashMap<String, ByteArray>()
        val kept = LinkedHashMap<String, ByteArray>()

        override fun open(photo: WaypointPhoto): InputStream? =
            (images[photo.galleryUri.orEmpty()] ?: images[photo.file.orEmpty()])?.let { ByteArrayInputStream(it) }

        override fun keep(
            extension: String,
            source: InputStream,
        ): Pair<String, Long> {
            val bytes = source.readBytes()
            val name = "%08d-0000-0000-0000-000000000000.$extension".format(kept.size)
            kept[name] = bytes
            return name to bytes.size.toLong()
        }
    }

    private lateinit var db: TrackDatabase
    private lateinit var repo: TrackRepository
    private val store = Store()
    private val tagged = ArrayList<List<Any?>>()

    @Before
    fun setUp() {
        db = TrackDatabase.inMemory(RuntimeEnvironment.getApplication())
        repo = TrackRepository(db, media = PhotoMedia.None)
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun kmz() =
        KmzFiles(
            repo,
            store,
            temp.newFolder(),
            tagger = { file, lat, lon, bearing -> tagged += listOf(file.length(), lat, lon, bearing) },
            imageSize = { if (KmzFiles.extensionOf(it) != null) 400 to 300 else null },
        )

    private fun gallery(
        waypointId: Long,
        n: Int,
        bearing: Double?,
        originLat: Double? = null,
    ) = WaypointPhoto(
        waypointId = waypointId,
        order = 0,
        galleryUri = "content://media/external/images/media/$n",
        galleryAccess = GalleryAccess.OWNED,
        bytes = 1000L * n,
        bearingDeg = bearing,
        originLat = originLat,
        originLon = originLat?.let { 6.0 },
        source = PhotoSource.PHONE_CAMERA,
    )

    @Test
    fun `a waypoint goes out with its photos, tagged copies stored as they are, and comes back with them`() =
        runBlocking {
            val w = repo.createWaypoint(Waypoint(45.87861, 6.8875, ele = 3842.0, name = "Aiguille du Midi"), null)
            repo.addPhoto(gallery(w, 1, 240.0))
            repo.addPhoto(gallery(w, 2, null, originLat = 45.5))
            repo.addPhoto(gallery(w, 3, 10.0))
            // Unreadable: left out.
            repo.addPhoto(gallery(w, 4, 20.0).copy(galleryAccess = GalleryAccess.GONE))
            store.images["content://media/external/images/media/1"] = jpeg
            store.images["content://media/external/images/media/2"] = webp
            store.images["content://media/external/images/media/3"] = heic
            store.images["content://media/external/images/media/4"] = jpeg

            val selection = TrackSelection(waypointIds = listOf(w))
            assertEquals(6000L, kmz().photoBytes(selection))
            val out = ByteArrayOutputStream()
            assertEquals(2, kmz().export(out, selection))
            val bytes = out.toByteArray()

            val entries = LinkedHashMap<String, ZipEntry>()
            ZipInputStream(ByteArrayInputStream(bytes)).use { z ->
                while (true) {
                    val e = z.nextEntry ?: break
                    entries[e.name] = e
                }
            }
            assertEquals(
                listOf("doc.kml", "files/Aiguille_du_Midi-1.jpg", "files/Aiguille_du_Midi-2.webp"),
                entries.keys.toList(),
            )
            assertEquals(ZipEntry.STORED, entries.getValue("files/Aiguille_du_Midi-1.jpg").method)
            // Only the JPEG is tagged, with the waypoint's position (no place of its own) and its bearing.
            assertEquals<List<List<Any?>>>(listOf(listOf(jpeg.size.toLong(), 45.87861, 6.8875, 240.0)), tagged)

            val document = TrackImporter.read(bytes, "Aiguille du Midi.kmz")
            val summary = repo.import(document, "Aiguille du Midi.kmz")
            assertEquals(2, kmz().importPhotos(bytes, document, summary))
            val imported = assertNotNull(summary.waypointIds[0])
            val photos = repo.photos(imported)
            assertEquals(listOf(240.0, null), photos.map { it.bearingDeg })
            assertTrue(photos.all { it.source == PhotoSource.IMPORT && it.galleryUri == null })
            assertEquals(listOf(jpeg.toList(), webp.toList()), store.kept.values.map { it.toList() })
            assertEquals(photos.map { it.file }, store.kept.keys.toList())
        }

    @Test
    fun `a waypoint without photos is a plain KMZ, and the names of the files stay safe`() =
        runBlocking {
            val w = repo.createWaypoint(Waypoint(45.0, 6.0, name = "Refuge"), null)
            val out = ByteArrayOutputStream()
            assertEquals(0, kmz().export(out, TrackSelection(waypointIds = listOf(w))))
            val document = TrackImporter.read(out.toByteArray())
            assertEquals(listOf("Refuge"), document.waypoints.map { it.name })
            assertTrue(document.waypointPhotos.isEmpty())
            assertEquals("Lac_de_l_Eychauda", KmzFiles.fileBase("Lac de l'Eychauda"))
            assertEquals("photo", KmzFiles.fileBase("../"))
        }

    @Test
    fun `the names of the private folder are the ones it gives`() {
        val folder = temp.newFolder()
        val (name, size) = PhotoFiles.write(folder, "jpg", ByteArrayInputStream(jpeg))
        assertTrue(PhotoFiles.isSafeName(name), name)
        assertEquals(jpeg.size.toLong(), size)
        assertTrue(File(folder, name).isFile)
        assertFalse(PhotoFiles.isSafeName("../$name"))
        assertFalse(PhotoFiles.isSafeName("photo.jpg"))
    }
}
