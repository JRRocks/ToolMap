package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DropAlertTest {
    @Test
    fun `one alert per episode, armed again above half the threshold`() {
        val alert = DropAlert()
        assertFalse(alert.onTendency(-2.9, 100, 3.0))
        assertTrue(alert.onTendency(-3.0, 105, 3.0))
        assertEquals(105L, alert.lastAlertMinute)
        assertFalse(alert.armed)
        // The fall goes on: no second alert.
        assertFalse(alert.onTendency(-4.4, 110, 3.0))
        assertFalse(alert.onTendency(-1.6, 115, 3.0))
        assertFalse(alert.armed)
        // Back above −s/2: armed again, without firing at that point.
        assertFalse(alert.onTendency(-1.4, 120, 3.0))
        assertTrue(alert.armed)
        assertTrue(alert.onTendency(-3.2, 125, 3.0))
        assertEquals(125L, alert.lastAlertMinute)
    }

    @Test
    fun `a tendency that cannot be told neither fires nor re-arms`() {
        val alert = DropAlert()
        assertFalse(alert.onTendency(null, 100, 3.0))
        assertTrue(alert.onTendency(-3.5, 105, 3.0))
        assertFalse(alert.onTendency(null, 110, 3.0))
        assertFalse(alert.armed)
    }

    @Test
    fun `the state kept between two measurements is taken back`() {
        val alert = DropAlert(armed = false, lastAlertMinute = 90)
        assertFalse(alert.onTendency(-5.0, 100, 3.0))
        assertEquals(90L, alert.lastAlertMinute)
        assertNull(DropAlert().lastAlertMinute)
    }

    @Test
    fun `the threshold follows the slider, by half hectopascals from 2 to 6`() {
        assertTrue(DropAlert().onTendency(-2.0, 1, 2.0))
        assertFalse(DropAlert().onTendency(-5.9, 1, 6.0))
        assertEquals(2.0, DropAlert.clampThreshold(1.0))
        assertEquals(2.0, DropAlert.clampThreshold(2.2))
        assertEquals(2.5, DropAlert.clampThreshold(2.3))
        assertEquals(3.0, DropAlert.clampThreshold(3.0))
        assertEquals(6.0, DropAlert.clampThreshold(7.5))
        assertEquals(3.0, DropAlert.clampThreshold(Double.NaN))
    }
}
