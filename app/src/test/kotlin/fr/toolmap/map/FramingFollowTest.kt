package fr.toolmap.map

import android.app.Application
import androidx.compose.runtime.snapshots.Snapshot
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** Framing a received position stops following the position (dd4a05f, rapport § 32), in « Suivi » as with the compass. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class FramingFollowTest {
    @Test
    fun `framing a received position stops following the position`() {
        for (mode in listOf(LocationMode.FOLLOW, LocationMode.FOLLOW_COMPASS)) {
            val controller = MapController(RuntimeEnvironment.getApplication())
            // In a snapshot applied at once: a write to the global snapshot would schedule its apply on the dispatcher
            // that Compose shares between the tests of this JVM, and leave it stuck for the next ones.
            Snapshot.withMutableSnapshot {
                controller.assumeFollowing(mode)
                controller.fitBoundsBetween(45.0896, 6.0678, 45.0946, 6.0728, top = 300, bottom = 900)
            }
            assertEquals(LocationMode.FREE, controller.locationMode, "$mode")
        }
    }
}
