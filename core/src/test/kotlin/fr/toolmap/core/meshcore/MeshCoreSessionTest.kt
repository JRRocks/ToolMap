package fr.toolmap.core.meshcore

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** A radio that answers each command as `companion_protocol.md` says, pumped by the test. */
private class FakeRadio(
    var version: String = "v1.19.0",
    val slots: Int = 4,
) {
    val channels = HashMap<Int, Pair<String, ByteArray>>()
    val inbox = ArrayDeque<ByteArray>()
    val sent = ArrayList<ByteArray>()
    val written = ArrayDeque<ByteArray>()
    var silent = false
    lateinit var session: MeshCoreSession

    fun pump() {
        var guard = 0
        while (written.isNotEmpty()) {
            check(++guard < 1000)
            val command = written.removeFirst()
            if (!silent) answer(command)?.let(session::onFrame)
        }
    }

    private fun answer(c: ByteArray): ByteArray? =
        when (c[0].toInt() and 0xFF) {
            0x01 -> {
                bytes("05 01 16 1E") + ByteArray(32) + le32(0) + le32(0) + bytes("00 00 00 00") + le32(869_618) +
                    le32(62_500) + bytes("08 05") + "MeshCore-C3F2A91B07D4".encodeToByteArray()
            }

            0x16 -> {
                bytes("0D 0A 32") + byteArrayOf(slots.toByte()) + le32(1) + pad("02 Dec 2026", 12) +
                    pad("Seeed Tracker T1000-E", 40) + pad(version, 20) + bytes("00 00")
            }

            0x06 -> {
                bytes("00")
            }

            0x1F -> {
                val i = c[1].toInt()
                val (name, key) = channels[i] ?: ("" to ByteArray(16))
                byteArrayOf(0x12, i.toByte()) + pad(name, 32) + key
            }

            0x20 -> {
                val i = c[1].toInt()
                val name = c.copyOfRange(2, 34).takeWhile { it != 0.toByte() }.toByteArray().decodeToString()
                channels[i] = name to c.copyOfRange(34, 50)
                bytes("00")
            }

            0x14 -> {
                bytes("0C 1A 10")
            }

            0x0A -> {
                inbox.removeFirstOrNull() ?: bytes("0A")
            }

            0x3E -> {
                sent += c
                bytes("00")
            }

            else -> {
                bytes("01 01")
            }
        }

    /** A frame of ToolMap heard on channel [slot]. */
    fun hear(
        slot: Int,
        payload: ByteArray,
        path: Int = 0xFF,
    ) {
        inbox.addLast(
            byteArrayOf(0x1B, 0x10, 0, 0, slot.toByte(), path.toByte(), 0x54, 0xFF.toByte(), payload.size.toByte()) +
                payload,
        )
    }

    private fun bytes(hex: String) = hex.split(' ').map { it.toInt(16).toByte() }.toByteArray()

    private fun le32(v: Int) = ByteArray(4) { (v shr (8 * it)).toByte() }

    private fun pad(
        text: String,
        size: Int,
    ) = text.encodeToByteArray().copyOf(size)
}

class MeshCoreSessionTest {
    private val key = MeshCoreChannel.key(ByteArray(32) { 3 })
    private var now = 1_797_000_000_000L
    private val states = ArrayList<MeshCoreSession.State>()
    private val heard = ArrayList<Triple<ByteArray, Boolean, Int>>()
    private val sentOk = ArrayList<Boolean>()

    private fun open(radio: FakeRadio): MeshCoreSession {
        val session =
            MeshCoreSession(
                write = { radio.written.addLast(it) },
                channelKey = key,
                clockMs = { now },
                listener =
                    object : MeshCoreSession.Listener {
                        override fun onState(state: MeshCoreSession.State) {
                            states += state
                        }

                        override fun onData(
                            payload: ByteArray,
                            direct: Boolean,
                            hops: Int,
                        ) {
                            heard += Triple(payload, direct, hops)
                        }

                        override fun onSent(ok: Boolean) {
                            sentOk += ok
                        }
                    },
            )
        radio.session = session
        session.start()
        radio.pump()
        return session
    }

    @Test
    fun `opening writes the channel of the group in the first free slot and reads what waits`() {
        val radio = FakeRadio()
        radio.channels[0] = "Public" to ByteArray(16) { 9 }
        radio.channels[1] = "Club" to ByteArray(16) { 7 }
        val waiting = ByteArray(20) { 5 }
        radio.hear(2, waiting)
        radio.hear(1, ByteArray(4))
        val session = open(radio)
        val ready = assertIs<MeshCoreSession.State.Ready>(session.state)
        assertEquals(2, ready.info.slot)
        assertEquals("MeshCore-C3F2A91B07D4", ready.info.name)
        assertEquals("EU/UK (Narrow)", ready.info.preset)
        assertEquals(4122, ready.info.batteryMv)
        assertEquals("ToolMap", radio.channels[2]!!.first)
        assertContentEquals(key, radio.channels[2]!!.second)
        assertEquals(1, heard.size, "only the channel of ToolMap")
        assertContentEquals(waiting, heard[0].first)
        assertTrue(heard[0].second)
    }

    @Test
    fun `the slot that holds the channel is kept, frames go one at a time, pushes are read`() {
        val radio = FakeRadio()
        radio.channels[3] = "ToolMap" to key
        val session = open(radio)
        assertEquals(3, assertIs<MeshCoreSession.State.Ready>(session.state).info.slot)
        assertTrue(session.send(ByteArray(63) { 1 }, flood = false))
        assertTrue(session.send(ByteArray(66) { 2 }, flood = true))
        assertTrue(session.isSending)
        radio.pump()
        assertFalse(session.isSending)
        assertEquals(listOf(true, true), sentOk)
        assertEquals(2, radio.sent.size)
        assertEquals(0x00, radio.sent[0][2].toInt() and 0xFF, "without relays")
        assertEquals(0xFF, radio.sent[1][2].toInt() and 0xFF, "by the relays")
        radio.hear(3, ByteArray(10) { 4 }, path = 2)
        session.onFrame(byteArrayOf(0x83.toByte()))
        radio.pump()
        assertEquals(1, heard.size)
        assertFalse(heard[0].second)
        assertEquals(2, heard[0].third)
        assertTrue(session.forgetChannel())
        radio.pump()
        assertEquals("", radio.channels[3]!!.first)
    }

    @Test
    fun `an old firmware, a full radio and a silent radio are told`() {
        assertIs<MeshCoreSession.State.TooOld>(open(FakeRadio(version = "v1.14.2")).state)
        val full = FakeRadio(slots = 2)
        full.channels[0] = "Public" to ByteArray(16) { 9 }
        full.channels[1] = "Club" to ByteArray(16) { 7 }
        assertIs<MeshCoreSession.State.NoSlot>(open(full).state)
        val silent = FakeRadio().also { it.silent = true }
        val session = open(silent)
        now += MeshCoreSession.ANSWER_TIMEOUT_MS + 1
        session.tick()
        assertIs<MeshCoreSession.State.Failed>(session.state)
        assertTrue(MeshCoreSession.supported("v1.15.0"))
        assertTrue(MeshCoreSession.supported("1.19.0-abc"))
        assertFalse(MeshCoreSession.supported("v1.9.9"))
        assertFalse(MeshCoreSession.supported(null))
    }
}
