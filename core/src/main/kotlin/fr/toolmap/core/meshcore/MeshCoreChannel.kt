package fr.toolmap.core.meshcore

import fr.toolmap.core.p2p.GroupCrypto
import java.security.MessageDigest

/**
 * The « ToolMap » channel of a group on a MeshCore radio (P41.11.3, docs/specs/sans-reseau.md § 4.2, question 14 A):
 * its 16-byte key comes from the key of the group (HKDF-SHA256, label `toolmap-meshcore-channel-v1`), so every member's
 * radio writes the same channel without exchanging anything more. It goes in a free slot, never slot 0 (the public
 * channel), and is emptied when the group is left or the radio forgotten.
 */
object MeshCoreChannel {
    const val NAME = "ToolMap"

    /** Slot 0 is the public channel of MeshCore. */
    const val PUBLIC_SLOT = 0

    private val LABEL = "toolmap-meshcore-channel-v1".toByteArray(Charsets.US_ASCII)

    /** The channel key of the group whose key is [groupKey]. */
    fun key(groupKey: ByteArray): ByteArray {
        require(groupKey.isNotEmpty()) { "a group key" }
        val key = GroupCrypto.hkdfSha256(groupKey, ByteArray(0), LABEL, MeshCoreCodec.CHANNEL_KEY_BYTES)
        // A key of zeros would be a public channel (MeshCoreCodec.setChannel refuses it): never seen, 2^-128.
        if (key.all { it == 0.toByte() }) key[0] = 1
        return key
    }

    /** The byte a radio recognises a channel by: the first byte of the SHA-256 of its key. */
    fun hash(key: ByteArray): Int = MessageDigest.getInstance("SHA-256").digest(key)[0].toInt() and 0xFF

    /**
     * The slot for the channel of [key] among the [slots] the radio has (`DEVICE_INFO`, 40 on the T1000-E) and the
     * channels it reported: the slot that already holds it, else the first free one after the public channel, else
     * null (all taken: the user frees one in the app of MeshCore).
     */
    fun slot(
        key: ByteArray,
        slots: Int,
        channels: List<MeshCoreFrame.ChannelInfo>,
    ): Int? {
        channels.firstOrNull { it.index != PUBLIC_SLOT && it.key.contentEquals(key) }?.let { return it.index }
        val taken = channels.filter { it.name.isNotEmpty() }.map { it.index }.toSet()
        return (PUBLIC_SLOT + 1 until slots).firstOrNull { it !in taken }
    }
}
