package fr.toolmap.core.meshcore

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * The frames of the MeshCore companion protocol (P41.11.1): the commands as `docs/companion_protocol.md` of MeshCore
 * writes them, and a sequence of answers built after its layouts. Sample values only (invented radio name and key).
 */
class MeshCoreCodecTest {
    private fun hex(text: String): ByteArray =
        text.split(" ").filter { it.isNotEmpty() }.map { it.toInt(16).toByte() }.toByteArray()

    @Test
    fun `the commands are those of the protocol`() {
        // The examples of companion_protocol.md.
        assertContentEquals(hex("01 00 00 00 00 00 00 00 6d 63 63 6c 69"), MeshCoreCodec.appStart("mccli"))
        assertContentEquals(hex("16 03"), MeshCoreCodec.deviceQuery())
        assertContentEquals(hex("1F 01"), MeshCoreCodec.getChannel(1))
        assertContentEquals(hex("0A"), MeshCoreCodec.syncNextMessage())
        assertContentEquals(hex("14"), MeshCoreCodec.batteryAndStorage())
        assertContentEquals(
            hex("3E 01 FF FF FF A1 B2 C3"),
            MeshCoreCodec.sendChannelData(1, flood = true, dataType = 0xFFFF, payload = hex("A1 B2 C3")),
        )
        // « Sans relais »: an empty direct path, nothing between it and the data type.
        assertContentEquals(
            hex("3E 02 00 54 FF 07"),
            MeshCoreCodec.sendChannelData(
                2,
                flood = false,
                dataType = MeshCoreCodec.DATA_TYPE_TOOLMAP_DEV,
                payload = hex("07"),
            ),
        )
        assertContentEquals(hex("06 D2 02 96 49"), MeshCoreCodec.setDeviceTime(1_234_567_890))
        val key = ByteArray(16) { (it + 1).toByte() }
        val channel = MeshCoreCodec.setChannel(3, "ToolMap", key)
        assertEquals(50, channel.size)
        assertContentEquals(hex("20 03 54 6F 6F 6C 4D 61 70 00"), channel.copyOfRange(0, 10))
        assertContentEquals(key, channel.copyOfRange(34, 50))
        val cleared = MeshCoreCodec.clearChannel(3)
        assertEquals(50, cleared.size)
        assertTrue(cleared.drop(2).all { it == 0.toByte() })
    }

    @Test
    fun `the commands refuse what the radio would refuse`() {
        assertFailsWith<IllegalArgumentException> { MeshCoreCodec.setChannel(1, "ToolMap", ByteArray(16)) }
        assertFailsWith<IllegalArgumentException> { MeshCoreCodec.setChannel(1, "x".repeat(33), ByteArray(16) { 1 }) }
        assertFailsWith<IllegalArgumentException> { MeshCoreCodec.setChannel(1, "ToolMap", ByteArray(32) { 1 }) }
        assertFailsWith<IllegalArgumentException> { MeshCoreCodec.sendChannelData(1, true, 0, ByteArray(1)) }
        assertFailsWith<IllegalArgumentException> { MeshCoreCodec.sendChannelData(1, true, 0xFF54, ByteArray(166)) }
        assertFailsWith<IllegalArgumentException> { MeshCoreCodec.getChannel(256) }
        assertEquals(170, MeshCoreCodec.sendChannelData(1, true, 0xFF54, ByteArray(165)).size)
    }

    @Test
    fun `a sequence of answers is read`() {
        val key = ByteArray(32) { it.toByte() }
        val name = "MeshCore-C3F2A91B07D4".encodeToByteArray()
        val selfInfo =
            hex("05 01 16 1E") + key + le32(45_092_100) + le32(-6_070_300) + hex("00 00 00 00") +
                le32(869_618) + le32(62_500) + hex("08 05") + name
        val deviceInfo =
            hex("0D 0A 32 28") + le32(123_456) + pad("02 Dec 2026", 12) + pad("Seeed Tracker T1000-E", 40) +
                pad("v1.19.0", 20) + hex("00 00")
        val payload = ByteArray(40) { (it * 7).toByte() }
        val heard = hex("1B F6 00 00 03 FF 54 FF") + byteArrayOf(payload.size.toByte()) + payload
        val relayed = hex("1B 10 00 00 03 02 54 FF 01 AA")
        val frames =
            listOf(
                selfInfo,
                deviceInfo,
                hex("0C 1A 10 10 00 00 00 00 01 00 00"),
                hex("00"),
                hex("83"),
                heard,
                relayed,
                hex("08 00 00 00"),
                hex("0A"),
                hex("01 02"),
                hex("12 03") + pad("ToolMap", 32) + ByteArray(16) { 9 },
            ).map(MeshCoreCodec::read)

        val self = assertIs<MeshCoreFrame.SelfInfo>(frames[0])
        assertEquals("MeshCore-C3F2A91B07D4", self.name)
        assertEquals(45.0921, self.latitude, 1e-9)
        assertEquals(-6.0703, self.longitude, 1e-9)
        assertEquals(869.618, self.frequencyMhz, 1e-9)
        assertEquals(62.5, self.bandwidthKhz, 1e-9)
        assertEquals(8, self.spreadingFactor)
        assertEquals(5, self.codingRate)
        assertEquals(22, self.txPowerDbm)
        assertEquals(64, self.publicKey.length)
        assertTrue(self.publicKey.startsWith("000102"))

        val device = assertIs<MeshCoreFrame.DeviceInfo>(frames[1])
        assertEquals(10, device.firmwareVersion)
        assertEquals(100, device.maxContacts)
        assertEquals(40, device.maxChannels)
        assertEquals("Seeed Tracker T1000-E", device.model)
        assertEquals("v1.19.0", device.version)

        val battery = assertIs<MeshCoreFrame.Battery>(frames[2])
        assertEquals(4122, battery.millivolts)
        assertEquals(16, battery.usedKb)
        assertEquals(256, battery.totalKb)

        assertEquals(MeshCoreFrame.Ok(null), frames[3])
        assertEquals(MeshCoreFrame.MessagesWaiting, frames[4])
        val data = assertIs<MeshCoreFrame.ChannelData>(frames[5])
        assertEquals(-2.5, data.snrDb)
        assertEquals(3, data.channel)
        assertTrue(data.direct)
        assertEquals(0, data.hops)
        assertEquals(MeshCoreCodec.DATA_TYPE_TOOLMAP_DEV, data.dataType)
        assertContentEquals(payload, data.payload)
        val far = assertIs<MeshCoreFrame.ChannelData>(frames[6])
        assertEquals(false, far.direct)
        assertEquals(2, far.hops)
        assertEquals(4.0, far.snrDb)
        assertEquals(MeshCoreFrame.Ignored(0x08), frames[7])
        assertEquals(MeshCoreFrame.NoMoreMessages, frames[8])
        assertEquals(MeshCoreFrame.Error(MeshCoreCodec.ERR_NOT_FOUND), frames[9])
        assertEquals(MeshCoreFrame.ChannelInfo(3, "ToolMap", ByteArray(16) { 9 }), frames[10])
    }

    @Test
    fun `an old device info and short frames are read without error`() {
        assertEquals(MeshCoreFrame.DeviceInfo(2, null, null, null, null, null), MeshCoreCodec.read(hex("0D 02")))
        assertEquals(MeshCoreFrame.Malformed(null), MeshCoreCodec.read(ByteArray(0)))
        assertEquals(MeshCoreFrame.Malformed(0x05), MeshCoreCodec.read(hex("05 01 02")))
        assertEquals(MeshCoreFrame.Malformed(0x1B), MeshCoreCodec.read(hex("1B 00 00 00 01 FF 54 FF 05 01")))
        assertEquals(MeshCoreFrame.Error(null), MeshCoreCodec.read(hex("01")))
        assertEquals(MeshCoreFrame.Ok(7), MeshCoreCodec.read(hex("00 07 00 00 00")))
    }

    @Test
    fun `no frame makes an error`() {
        val random = Random(41)
        repeat(20_000) {
            val frame = ByteArray(random.nextInt(0, MeshCoreCodec.MAX_FRAME + 1)) { random.nextInt(256).toByte() }
            MeshCoreCodec.read(frame)
        }
        // A received payload goes back to the same bytes whatever its length.
        for (length in 0..MeshCoreCodec.MAX_CHANNEL_DATA) {
            val payload = random.nextBytes(length)
            val frame = hex("1B 00 00 00 00 FF 54 FF") + byteArrayOf(length.toByte()) + payload
            assertContentEquals(payload, assertIs<MeshCoreFrame.ChannelData>(MeshCoreCodec.read(frame)).payload)
        }
    }

    private fun le32(value: Int): ByteArray = ByteArray(4) { (value shr (8 * it)).toByte() }

    private fun pad(
        text: String,
        size: Int,
    ): ByteArray = text.encodeToByteArray().copyOf(size)
}
