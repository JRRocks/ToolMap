package fr.toolmap.photos

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import fr.toolmap.core.track.GalleryAccess
import fr.toolmap.core.track.PhotoSource
import fr.toolmap.core.track.Waypoint
import fr.toolmap.core.track.WaypointPhoto
import fr.toolmap.data.photos.AndroidPhotoMedia
import fr.toolmap.data.tracks.TrackDatabase
import fr.toolmap.data.tracks.TrackRepository
import fr.toolmap.testing.stopTurningLooper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assume
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Photos of the gallery saved from end to end (P41.14, essai du 2026-12-13 : aucune n'était gardée) : real JPEG files
 * read by the real content resolver and the real image decoder, joined in a real database; and the camera handed a
 * file of ToolMap, never an entry of the gallery that ToolMap holds pending.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class)
class PhotosSaveTest {
    private val app = RuntimeEnvironment.getApplication()
    private lateinit var db: TrackDatabase
    private lateinit var repo: TrackRepository
    private lateinit var vm: PhotosViewModel
    private val folder = createTempDirectory("photos").toFile()

    @Before
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(UnconfinedTestDispatcher())
        db = TrackDatabase.inMemory(app)
        repo = TrackRepository(db)
        vm = PhotosViewModel(app, repo, AndroidPhotoMedia(app))
    }

    @After
    fun tearDown() {
        vm.stopTurningLooper()
        kotlinx.coroutines.Dispatchers.resetMain()
        db.close()
        folder.deleteRecursively()
    }

    private fun jpeg(
        name: String,
        width: Int,
        height: Int,
    ): Uri {
        val file = File(folder, name)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return Uri.fromFile(file)
    }

    private fun waypoint() = runBlocking { repo.createWaypoint(Waypoint(45.3, 5.9, name = "Abri")) }

    private fun photosOf(
        id: Long,
        count: Int,
    ): List<WaypointPhoto> =
        runBlocking {
            try {
                withTimeout(TIMEOUT_MS) {
                    var list = repo.observePhotos(id).first()
                    while (list.size < count) {
                        delay(POLL_MS)
                        list = repo.observePhotos(id).first()
                    }
                    list
                }
            } catch (e: TimeoutCancellationException) {
                throw AssertionError("photos of the waypoint: ${repo.observePhotos(id).first().size} of $count", e)
            }
        }

    @Test
    fun `photos picked for a saved waypoint are kept with their size`() {
        val id = waypoint()
        vm.addFromGallery(id, listOf(jpeg("a.jpg", 640, 480), jpeg("b.jpg", 300, 400)))
        val photos = photosOf(id, 2)
        assertEquals(listOf(640 to 480, 300 to 400), photos.map { it.widthPx to it.heightPx })
        assertTrue(photos.all { it.source == PhotoSource.GALLERY && it.galleryAccess == GalleryAccess.GRANTED })
        assertEquals(listOf(0, 1), photos.map { it.order })
    }

    @Test
    fun `photos picked for a new waypoint follow it once saved`() {
        val host = PhotoHost()
        host.pending = listOf(jpeg("c.jpg", 800, 600))
        val id = waypoint()
        host.settlePending(vm, id)
        assertEquals(800, photosOf(id, 1).single().widthPx)
        assertEquals(0, host.pendingCount)
    }

    // One test for the camera: FileProvider keeps its folders in a static cache, from the data folder of the first test
    // of the JVM, which Robolectric changes for each test.
    // Not on Windows (the unit tests of a workstation, 2026-12-17): FileProvider tells whether a file is under one of
    // its folders by a "/" after the folder's path, which a Windows path (backslashes) never has, so it refuses every
    // file there; Android and the CI (Linux) run it.
    @Test
    fun `the camera writes into a file of ToolMap, kept for a new waypoint until saved, gone when given up`() {
        Assume.assumeFalse("FileProvider needs \"/\" paths", File.separatorChar == '\\')
        val uri = assertNotNull(vm.prepareCapture(PhotoHost.NEW))
        // Never into a pending entry of the gallery (essai du 2026-12-13).
        assertTrue(uri.authority!!.startsWith(app.packageName), "authority ${uri.authority}")
        assertTrue(uri.path!!.startsWith("/camera/"), "path ${uri.path}")
        val file = File(File(app.cacheDir, "camera"), uri.lastPathSegment!!)
        val bitmap = Bitmap.createBitmap(64, 48, Bitmap.Config.ARGB_8888)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        val waiting = ArrayList<Uri>()
        vm.finishCapture(taken = true, fix = null) { waiting += it }
        assertEquals(listOf(uri), waiting)
        assertTrue(file.isFile, "kept until « Enregistrer »")
        val host = PhotoHost()
        host.pendingTaken = waiting
        host.settlePending(vm, null)
        assertFalse(file.exists(), "« Annuler » leaves no photo")
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
        const val POLL_MS = 20L
    }
}
