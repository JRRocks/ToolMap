package fr.toolmap.core.meshcore

import fr.toolmap.core.p2p.MsgType
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RadioPlanTest {
    private fun ms(
        sealed: Int,
        cr: Int,
    ) = LoRaAirtime.seconds(LoRaAirtime.packetBytes(sealed, flood = false), 8, 62.5, cr) * 1000

    private fun near(
        expected: Double,
        actual: Double,
    ) = assertTrue(abs(actual - expected) <= expected * 0.02, "$actual for $expected")

    @Test
    fun `airtime equals the table of the spec within 2 percent`() {
        // docs/specs/sans-reseau.md § 4.3: sealed bytes → bytes on the air, CR 4/5, CR 4/8.
        val table =
            listOf(
                Triple(63, 85, 632.0 to 902.0),
                Triple(106, 117, 796.0 to 1164.0),
                Triple(
                    42,
                    53,
                    468.0 to 640.0,
                ),
            )
        for ((sealed, air, times) in table) {
            assertEquals(air, LoRaAirtime.packetBytes(sealed, flood = false))
            near(times.first, ms(sealed, 5))
            near(times.second, ms(sealed, 8))
        }
        assertEquals(85, LoRaAirtime.packetBytes(66, flood = false))
        assertEquals(101, LoRaAirtime.packetBytes(84, flood = false))
        assertEquals(181, LoRaAirtime.packetBytes(165, flood = false))
        near(1123.0, ms(165, 5))
        near(1689.0, ms(165, 8))
        // A position every 2 min: 19.0 s an hour (27.1 s in CR 4/8).
        near(19.0, LoRaAirtime.secondsPerHour(2, 63, 8, 62.5, 5))
        near(27.1, LoRaAirtime.secondsPerHour(2, 63, 8, 62.5, 8))
        // By the relays: 4 bytes of scope more.
        assertEquals(89, LoRaAirtime.packetBytes(63, flood = true))
    }

    @Test
    fun `positions go without relays, the alert and its end by the relays`() {
        assertFalse(RadioRoute.flood(MsgType.POS))
        assertTrue(RadioRoute.flood(MsgType.POS, byRelays = true))
        assertTrue(RadioRoute.flood(MsgType.SOS))
        assertTrue(RadioRoute.flood(MsgType.SOS_END))
        assertFalse(RadioRoute.flood(MsgType.MSG))
    }

    @Test
    fun `never more than one position waiting, the alert first, nothing the radio does not carry`() {
        val q = RadioQueue()
        assertTrue(q.offer(MsgType.POS, byteArrayOf(1)))
        assertTrue(q.offer(MsgType.MSG, byteArrayOf(2)))
        assertTrue(q.offer(MsgType.POS, byteArrayOf(3)))
        assertTrue(q.offer(MsgType.SOS, byteArrayOf(4)))
        assertFalse(q.offer(MsgType.PING, byteArrayOf(5)))
        assertFalse(q.offer(MsgType.TRAIL, byteArrayOf(6)))
        assertFalse(q.offer(MsgType.MSG, ByteArray(MeshCoreCodec.MAX_CHANNEL_DATA + 1)))
        assertEquals(3, q.size)
        val sos = q.next()!!
        assertEquals(MsgType.SOS, sos.type)
        assertTrue(sos.flood)
        val pos = q.next()!!
        assertEquals(3.toByte(), pos.frame[0])
        assertFalse(pos.flood)
        assertEquals(MsgType.MSG, q.next()!!.type)
        assertNull(q.next())
    }

    @Test
    fun `a position every 2 min if moved more than 25 m, at least every 10 min, without server only when it is down`() {
        val min = 60_000L
        assertTrue(RadioRhythm.due(0, null, 0.0, 2, onlyWithoutServer = false, serverUp = true))
        assertFalse(RadioRhythm.due(1 * min, 0, 100.0, 2, onlyWithoutServer = false, serverUp = true))
        assertTrue(RadioRhythm.due(2 * min, 0, 26.0, 2, onlyWithoutServer = false, serverUp = true))
        assertFalse(RadioRhythm.due(9 * min, 0, 10.0, 2, onlyWithoutServer = false, serverUp = true))
        assertTrue(RadioRhythm.due(10 * min, 0, 0.0, 2, onlyWithoutServer = false, serverUp = true))
        assertFalse(RadioRhythm.due(5 * min, 0, 30.0, 5, onlyWithoutServer = true, serverUp = true))
        assertTrue(RadioRhythm.due(5 * min, 0, 30.0, 5, onlyWithoutServer = true, serverUp = false))
    }
}
