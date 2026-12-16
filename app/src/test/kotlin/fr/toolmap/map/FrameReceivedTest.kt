package fr.toolmap.map

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.junit4.createComposeRule
import fr.toolmap.core.geo.PositionExtractor
import fr.toolmap.received.ReceivedText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/**
 * At the first link the sheet can be measured before the boxes of the map (card « Ouvrir par défaut », essai of
 * 0.4.1214, C2-a): the map frames again once the right of the boxes is known, so that the position lands right of them,
 * not under them; it does not frame again each time that right moves by a pixel.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class FrameReceivedTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `the map frames again once the right of the boxes is known`() {
        val text = "45.08000, 6.06000"
        val received = ReceivedText(text, PositionExtractor.extract(text), selected = 0, serial = 1, sheetPx = 900)
        val room = mutableStateOf(ReceivedRoom(top = 300, chromeTop = 200, boxesRight = 0))
        val framed = mutableListOf<ReceivedRoom>()
        rule.setContent {
            FrameReceived(ready = true, locationOn = false, receivedText = received, room = room.value) { _, r, _ ->
                framed += r
            }
        }
        rule.waitForIdle()
        Snapshot.withMutableSnapshot { room.value = room.value.copy(boxesRight = 420) }
        rule.waitForIdle()
        assertEquals(ReceivedRoom(300, 200, 420), framed.last(), "framed with the right of the boxes: $framed")
        val count = framed.size
        Snapshot.withMutableSnapshot { room.value = room.value.copy(boxesRight = 421) }
        rule.waitForIdle()
        assertEquals(count, framed.size, "not framed again for one pixel: $framed")
    }
}
