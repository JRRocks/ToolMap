package fr.toolmap.datalayers

import android.app.Application
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import fr.toolmap.data.relief.ReliefTiles
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

/**
 * The shadow of now of the sun layer « Ombre du soleil » (relief spec § 13, P41 test version 0.4.1206): when the layer
 * comes on, its first query is already that of now, never that of the time the map was opened, whose tiles would be
 * computed for nothing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class SunQueryTest {
    @get:Rule
    val rule = createComposeRule()

    /** 2025-12-09 12:03 UTC, at Chamonix. */
    private val noon = 1_765_281_780_000L
    private val lat = 45.92
    private val lon = 6.87

    @Test
    fun `the layer comes on with the shadow of now, not of when the map opened`() {
        var clock = noon - 2 * 3_600_000L
        var shown by mutableStateOf(false)
        val seen = ArrayList<String?>()
        rule.setContent {
            val query = rememberSunQuery(shown, lat, lon) { clock }
            SideEffect { seen += query }
        }
        rule.waitForIdle()
        clock = noon
        shown = true
        rule.waitForIdle()
        val now = assertNotNull(ReliefTiles.nowQuery(noon, lat, lon))
        assertNotEquals(ReliefTiles.nowQuery(noon - 2 * 3_600_000L, lat, lon), now)
        assertEquals(listOf(null, now), seen.distinct())
    }

    @Test
    fun `off, the layer asks for nothing`() {
        val seen = ArrayList<String?>()
        rule.setContent {
            val query = rememberSunQuery(false, lat, lon) { noon }
            SideEffect { seen += query }
        }
        rule.waitForIdle()
        assertEquals(listOf<String?>(null), seen.distinct())
    }
}
