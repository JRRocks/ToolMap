package fr.toolmap.weather

import fr.toolmap.alert.AlertNotifier
import fr.toolmap.core.alert.AlertEvent
import fr.toolmap.data.weather.PressureDrop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Where a drop of the weather barometer goes (P41.3.6, `docs/specs/barometer-weather.md` § 9.4): the notification
 * always, the banner when ToolMap is on screen, until « Compris », which takes the notification away too; touching the
 * notification asks for the « Baromètre » screen, even before the screens listen.
 */
class PressureAlertsTest {
    private val raised = mutableListOf<AlertEvent>()
    private var cleared = 0
    private val alerts =
        PressureAlerts(
            object : AlertNotifier {
                override fun raise(event: AlertEvent) {
                    raised += event
                }

                override fun clearPressureDrop() {
                    cleared++
                }
            },
        )

    @Test
    fun `out of sight, a drop is only notified`() {
        alerts.onPressureDrop(PressureDrop(-3.2, 1013.68, MINUTE))
        assertEquals(listOf<AlertEvent>(AlertEvent.PressureDrop(-3.2, 1013.68)), raised)
        assertNull(alerts.banner.value)
    }

    @Test
    fun `on screen, a drop is notified and shows its banner until « Compris »`() {
        alerts.onScreen(true)
        alerts.onPressureDrop(PressureDrop(-3.2, 1013.68, MINUTE))
        assertEquals(1, raised.size)
        assertEquals(AlertEvent.PressureDrop(-3.2, 1013.68), alerts.banner.value)
        // Still there when ToolMap comes back on screen.
        alerts.onScreen(false)
        assertNotNull(alerts.banner.value)
        alerts.dismiss()
        assertNull(alerts.banner.value)
        assertEquals(1, cleared)
    }

    @Test
    fun `a new drop takes the place of the banner, one out of sight leaves it`() {
        alerts.onScreen(true)
        alerts.onPressureDrop(PressureDrop(-3.2, 1013.68, MINUTE))
        alerts.onPressureDrop(PressureDrop(-4.1, 1009.2, MINUTE + 200))
        assertEquals(AlertEvent.PressureDrop(-4.1, 1009.2), alerts.banner.value)
        alerts.onScreen(false)
        alerts.onPressureDrop(PressureDrop(-5.0, 1005.0, MINUTE + 400))
        assertEquals(AlertEvent.PressureDrop(-4.1, 1009.2), alerts.banner.value)
        assertEquals(3, raised.size)
    }

    @Test
    fun `touching the notification takes it away and asks for the curve once`() =
        runBlocking {
            alerts.requestOpen()
            alerts.requestOpen()
            assertEquals(2, cleared)
            withTimeout(TIMEOUT_MILLIS) { alerts.openRequests.first() }
            // Kept until read, but once: two touches before the screens start open one screen.
            assertNull(withTimeoutOrNull(SHORT_MILLIS) { alerts.openRequests.first() })
        }

    private companion object {
        const val MINUTE = 29_430_000L
        const val TIMEOUT_MILLIS = 1_000L
        const val SHORT_MILLIS = 100L
    }
}
