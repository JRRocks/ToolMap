package fr.toolmap.core.sms

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The SMS of an alert (docs/specs/sans-reseau.md § 3.4, P41.9.5): made-up contacts and numbers only. */
class SmsAlertPlanTest {
    private val home = SmsAlertContact("Maison", "0600000001")
    private val hut = SmsAlertContact("Gardien du refuge", "0600000002")
    private val start = 1_796_736_720_000L
    private val min = 60_000L

    private fun fix(
        lat: Double,
        lon: Double,
    ) = SmsAlertFix(lat, lon, SmsText.link(lat, lon, 1824.0, 5.0, 1_796_736_720L))

    private val here = fix(45.09210, 6.07030)

    /** About [meters] north of [here]. */
    private fun north(meters: Double) = fix(45.09210 + meters / 111_195.0, 6.07030)

    private fun plan(message: String? = null) = SmsAlertPlan(listOf(home, hut), message, here, start)

    private fun SmsAlertPlan.sendAll(
        now: Long,
        result: SmsAlertResult = SmsAlertResult.SENT,
    ): List<SmsAlertSend> = due(now).onEach { onResult(it.id, result, now) }

    @Test
    fun `the texts keep the lengths of longueurs py`() {
        val link = here.link
        assertEquals(87, SmsText.cost(SmsText.alert(null, link)).units)
        assertEquals(128, SmsText.cost(SmsText.alert("Cheville tordue, on redescend doucement.", link)).units)
        assertEquals(106, SmsText.cost(SmsText.alertMoved(link)).units)
        assertEquals(21, SmsText.cost(SmsText.ALERT_END).units)
    }

    @Test
    fun `the alert goes to each contact, alone, at once`() {
        val p = plan("Genou bloqué, on attend sous la tête du télésiège… 🙂")
        val sends = p.due(start)
        assertEquals(listOf(home, hut), sends.map { it.contact })
        assertTrue(sends.all { it.kind == SmsAlertKind.ALERT })
        // No letter outside the GSM alphabet: the SMS stays at 160 characters a part.
        assertTrue(sends.all { s -> s.text.all(SmsText::isGsm) }, sends.first().text)
        assertTrue(
            sends.first().text.startsWith("ALERTE ToolMap : Genou bloqué, on attend sous la tete du télésiège... ?"),
        )
        assertNull(p.line())
        sends.forEach { p.onResult(it.id, SmsAlertResult.SENT, start) }
        assertEquals(SmsAlertLine.Sent(listOf("Maison", "Gardien du refuge")), p.line())
        assertTrue(p.due(start + 1).isEmpty())
    }

    @Test
    fun `a new position only after 100 m, at most every 15 min, for 8 h at most`() {
        val p = plan()
        p.sendAll(start)
        assertFalse(p.onPosition(north(240.0), start + 10 * min), "before 15 min")
        assertFalse(p.onPosition(north(90.0), start + 15 * min), "under 100 m")
        assertTrue(p.onPosition(north(240.0), start + 15 * min))
        val moved = p.sendAll(start + 15 * min)
        assertEquals(2, moved.size)
        assertTrue(
            moved.all {
                it.kind == SmsAlertKind.MOVED &&
                    it.text.startsWith("ALERTE ToolMap, nouvelle position : ")
            },
        )
        assertEquals(SmsAlertLine.PositionSent(start + 15 * min), p.line())
        // Stopped 78 m further: nothing; from the last position sent, not from the start.
        assertFalse(p.onPosition(north(318.0), start + 40 * min))
        assertTrue(p.onPosition(north(500.0), start + 40 * min))
        p.sendAll(start + 40 * min)
        assertFalse(p.onPosition(north(5_000.0), start + 8 * 60 * min + 1), "after 8 h")
    }

    @Test
    fun `one position waits per contact, the newest`() {
        val p = plan()
        p.sendAll(start)
        assertTrue(p.onPosition(north(240.0), start + 15 * min))
        p.sendAll(start + 15 * min, SmsAlertResult.NO_SERVICE)
        assertEquals(SmsAlertLine.WaitingNetwork, p.line())
        assertTrue(p.onPosition(north(600.0), start + 30 * min))
        val sends = p.due(start + 30 * min)
        assertEquals(2, sends.size)
        assertTrue(sends.all { it.text.endsWith(north(600.0).link) })
    }

    @Test
    fun `without network a SMS waits, and goes once the network is back`() {
        val p = plan()
        p.sendAll(start, SmsAlertResult.NO_SERVICE)
        assertEquals(SmsAlertLine.WaitingNetwork, p.line())
        assertEquals(start + SmsAlertPlan.NETWORK_RETRY_MS, p.nextRetryMs())
        p.onNetwork()
        assertEquals(2, p.sendAll(start + 1).size)
        assertEquals(SmsAlertLine.Sent(listOf("Maison", "Gardien du refuge")), p.line())
    }

    @Test
    fun `a failure is tried again after 1 min, 5 min, then 15 min`() {
        val p = SmsAlertPlan(listOf(hut), null, here, start)
        var now = start
        p.sendAll(now, SmsAlertResult.FAILED)
        assertEquals(SmsAlertLine.Failed(listOf("Gardien du refuge")), p.line())
        for (wait in listOf(1, 5, 15, 15)) {
            assertEquals(now + wait * min, p.nextRetryMs())
            assertTrue(p.due(now + wait * min - 1).isEmpty())
            now += wait * min
            p.sendAll(now, SmsAlertResult.FAILED)
        }
    }

    @Test
    fun `an alert cancelled before its SMS went sends nothing`() {
        val p = plan()
        p.sendAll(start, SmsAlertResult.NO_SERVICE)
        assertEquals(SmsAlertCancel(emptyList(), listOf("Maison", "Gardien du refuge")), p.cancel())
        p.onNetwork()
        assertTrue(p.due(start + 60 * min).isEmpty())
        assertTrue(p.done)
    }

    @Test
    fun `after an alert partly refused, the end goes only to the contacts who got it`() {
        val p = plan()
        val sends = p.due(start)
        p.onResult(sends.first { it.contact == home }.id, SmsAlertResult.SENT, start)
        p.onResult(sends.first { it.contact == hut }.id, SmsAlertResult.FAILED, start)
        assertEquals(SmsAlertCancel(listOf("Maison"), listOf("Gardien du refuge")), p.cancelPreview())
        p.cancel()
        val ends = p.due(start + 30 * min)
        assertEquals(listOf(home), ends.map { it.contact })
        assertEquals(SmsAlertKind.END, ends.single().kind)
        assertEquals("Alerte ToolMap levée.", ends.single().text)
        p.onResult(ends.single().id, SmsAlertResult.SENT, start + 30 * min)
        assertTrue(p.done)
    }

    @Test
    fun `an alert being sent as it is cancelled gets its end once it reached the contact`() {
        val p = SmsAlertPlan(listOf(home), null, here, start)
        val alert = p.due(start).single()
        p.cancel()
        assertTrue(p.due(start).isEmpty())
        p.onResult(alert.id, SmsAlertResult.SENT, start + 1)
        assertEquals(SmsAlertKind.END, p.due(start + 2).single().kind)
    }

    @Test
    fun `a contact chosen twice gets one SMS`() {
        val p = SmsAlertPlan(listOf(home, home.copy(number = "06 00 00 00 01")), null, here, start)
        assertEquals(1, p.due(start).size)
    }
}
