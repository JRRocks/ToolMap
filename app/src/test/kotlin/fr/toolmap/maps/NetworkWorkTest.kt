package fr.toolmap.maps

import android.app.Application
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.data.sources.SourceRepository
import fr.toolmap.data.tiles.MbTilesStore
import fr.toolmap.data.tiles.OfflineMode
import fr.toolmap.datalayers.NetworkWork
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The network of a saved zone (P41.12.6, « Calcul du réseau mobile » of the downloads). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class NetworkWorkTest {
    private val root = Files.createTempDirectory("network-work").toFile()
    private val store = MbTilesStore(File(root, "tiles"), SourceRepository(File(root, "sources"), emptyList()))
    private val work = offlineNetworkWork(File(root, "datasets"), store, OfflineMode())
    private val box = LonLatBox(6.8632, 45.9190, 6.8756, 45.9284)

    @After
    fun tearDown() {
        store.close()
        root.deleteRecursively()
    }

    @Test
    fun `without the file of the antennas, the step stops and says what is missing`() {
        val outcome = runBlocking { work.forZone(box, arcep = false) { _, _ -> } }
        assertEquals(NetworkWork.Outcome(failed = true, failure = NetworkWork.Failure.ANTENNAS), outcome)
        // The card of the layer says it too, until the next try.
        assertEquals(NetworkWork.Failure.ANTENNAS, work.state.value.failure)
        assertNull(work.state.value.running)
    }

    @Test
    fun `without the ARCEP maps, the step says they could not be downloaded`() {
        val outcome = runBlocking { work.forZone(box, arcep = true) { _, _ -> } }
        assertEquals(NetworkWork.Failure.ARCEP, outcome.failure)
    }
}
