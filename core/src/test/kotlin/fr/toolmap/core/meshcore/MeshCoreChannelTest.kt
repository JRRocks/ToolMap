package fr.toolmap.core.meshcore

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class MeshCoreChannelTest {
    private val groupKey = ByteArray(32) { it.toByte() }

    @Test
    fun `the same group gives the same channel key, another group another one`() {
        val key = MeshCoreChannel.key(groupKey)
        assertEquals(16, key.size)
        assertContentEquals(key, MeshCoreChannel.key(groupKey.copyOf()))
        assertFalse(key.contentEquals(MeshCoreChannel.key(ByteArray(32) { (it + 1).toByte() })))
        // Not the key of the frames of the group (another label): the channel key reveals nothing of it.
        assertFalse(key.contentEquals(groupKey.copyOf(16)))
        // The codec accepts it.
        MeshCoreCodec.setChannel(1, MeshCoreChannel.NAME, key)
    }

    @Test
    fun `the hash is the first byte of the SHA-256 of the key`() {
        // SHA-256 of 16 zero bytes starts with 0x37.
        assertEquals(0x37, MeshCoreChannel.hash(ByteArray(16)))
    }

    @Test
    fun `the channel keeps its slot, else takes the first free one, never the public channel`() {
        val key = MeshCoreChannel.key(groupKey)
        val other = ByteArray(16) { 7 }
        val public = MeshCoreFrame.ChannelInfo(0, "Public", ByteArray(16) { 9 })
        val taken = MeshCoreFrame.ChannelInfo(1, "Club", other)
        val ours = MeshCoreFrame.ChannelInfo(5, "ToolMap", key)
        assertEquals(5, MeshCoreChannel.slot(key, 40, listOf(public, taken, ours)))
        assertEquals(2, MeshCoreChannel.slot(key, 40, listOf(public, taken)))
        assertEquals(1, MeshCoreChannel.slot(key, 40, listOf(public, MeshCoreFrame.ChannelInfo(1, "", ByteArray(16)))))
        assertNull(MeshCoreChannel.slot(key, 2, listOf(public, taken)))
    }
}
