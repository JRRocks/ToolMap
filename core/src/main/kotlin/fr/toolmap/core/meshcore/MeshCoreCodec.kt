package fr.toolmap.core.meshcore

import java.util.Locale

/** A frame read from a MeshCore radio in the « companion » role (docs/specs/sans-reseau.md § 4.2). */
sealed interface MeshCoreFrame {
    /** `PACKET_OK` (0x00), with its optional 32-bit value. */
    data class Ok(
        val value: Long?,
    ) : MeshCoreFrame

    /** `PACKET_ERROR` (0x01), with its code when given ([MeshCoreCodec.ERR_NOT_FOUND]…). */
    data class Error(
        val code: Int?,
    ) : MeshCoreFrame

    /** `PACKET_SELF_INFO` (0x05), the answer to `CMD_APP_START`: the radio and its settings, shown, never changed. */
    data class SelfInfo(
        val advertType: Int,
        val txPowerDbm: Int,
        val maxTxPowerDbm: Int,
        /** The public key of the radio, in lowercase hexadecimal. */
        val publicKey: String,
        val latitude: Double,
        val longitude: Double,
        val frequencyMhz: Double,
        val bandwidthKhz: Double,
        val spreadingFactor: Int,
        val codingRate: Int,
        val name: String,
    ) : MeshCoreFrame

    /** `PACKET_DEVICE_INFO` (0x0D), the answer to `CMD_DEVICE_QUERY`; its details from protocol version 3 on. */
    data class DeviceInfo(
        val firmwareVersion: Int,
        val maxContacts: Int?,
        val maxChannels: Int?,
        val build: String?,
        val model: String?,
        val version: String?,
    ) : MeshCoreFrame

    /** `PACKET_BATTERY` (0x0C): millivolts, and the storage when given. */
    data class Battery(
        val millivolts: Int,
        val usedKb: Long?,
        val totalKb: Long?,
    ) : MeshCoreFrame

    /** `PACKET_CHANNEL_INFO` (0x12): a channel slot of the radio. */
    data class ChannelInfo(
        val index: Int,
        val name: String,
        val key: ByteArray,
    ) : MeshCoreFrame {
        override fun equals(other: Any?): Boolean =
            other is ChannelInfo && index == other.index && name == other.name && key.contentEquals(other.key)

        override fun hashCode(): Int = 31 * (31 * index + name.hashCode()) + key.contentHashCode()
    }

    /**
     * `PACKET_CHANNEL_DATA_RECV` (0x1B): data received on a channel. On receive, [pathLength] 0xFF says it came
     * straight from a radio in range; any other value is the encoded path of a frame repeated by relays.
     */
    data class ChannelData(
        val snrDb: Double,
        val channel: Int,
        val pathLength: Int,
        val dataType: Int,
        val payload: ByteArray,
    ) : MeshCoreFrame {
        /** Heard without a relay. */
        val direct: Boolean get() = pathLength == MeshCoreCodec.PATH_FLOOD

        /** The number of relays it went through, `0` when [direct]. */
        val hops: Int get() = if (direct) 0 else pathLength and HOP_COUNT_MASK

        override fun equals(other: Any?): Boolean =
            other is ChannelData && snrDb == other.snrDb && channel == other.channel &&
                pathLength == other.pathLength && dataType == other.dataType && payload.contentEquals(other.payload)

        override fun hashCode(): Int = 31 * (31 * channel + dataType) + payload.contentHashCode()

        private companion object {
            const val HOP_COUNT_MASK = 0x3F
        }
    }

    /** `PACKET_MSG_SENT` (0x06). */
    data object Sent : MeshCoreFrame

    /** `PACKET_NO_MORE_MSGS` (0x0A): the queue of the radio is empty. */
    data object NoMoreMessages : MeshCoreFrame

    /** `PACKET_MESSAGES_WAITING` (0x83): frames wait in the radio, read by `CMD_SYNC_NEXT_MESSAGE`. */
    data object MessagesWaiting : MeshCoreFrame

    /** A frame ToolMap does not use (contacts, text messages, adverts, logs…): ignored, never an error. */
    data class Ignored(
        val code: Int,
    ) : MeshCoreFrame

    /** A frame too short for its type, or empty: ignored too, and counted by the caller. */
    data class Malformed(
        val code: Int?,
    ) : MeshCoreFrame
}

/**
 * The frames of the MeshCore « companion » protocol that ToolMap uses (P41.11.1, docs/specs/sans-reseau.md § 4.2),
 * written from its published description (`docs/companion_protocol.md` and `examples/companion_radio/MyMesh.cpp` of
 * MeshCore, MIT): one frame per Bluetooth write or notification, integers little-endian, strings UTF-8. Written anew,
 * without dependency; nothing in it touches the radio. [read] never throws: a frame it does not know is [MeshCoreFrame.Ignored].
 */
object MeshCoreCodec {
    /** The largest frame of the protocol (firmware 1.16+). */
    const val MAX_FRAME = 176

    /** The most data a channel frame carries on the air (`MAX_GROUP_DATA_LENGTH`). */
    const val MAX_CHANNEL_DATA = 165

    const val CHANNEL_NAME_BYTES = 32
    const val CHANNEL_KEY_BYTES = 16
    const val PROTOCOL_VERSION = 3

    /** On send, « par les relais » (flood); on receive, a frame heard straight from a radio in range. */
    const val PATH_FLOOD = 0xFF

    /** On send, « sans relais »: an empty direct path, never repeated (§ 4.2). */
    const val PATH_ZERO_HOP = 0

    /** The data type of ToolMap while it is not registered: in the free range 0xFF00 to 0xFFFE (« T »). */
    const val DATA_TYPE_TOOLMAP_DEV = 0xFF54

    const val ERR_UNSUPPORTED = 1
    const val ERR_NOT_FOUND = 2
    const val ERR_TABLE_FULL = 3
    const val ERR_BAD_STATE = 4
    const val ERR_FILE_IO = 5
    const val ERR_ILLEGAL_ARG = 6

    private const val CMD_APP_START = 0x01
    private const val CMD_SET_DEVICE_TIME = 0x06
    private const val CMD_SYNC_NEXT_MESSAGE = 0x0A
    private const val CMD_GET_BATT_AND_STORAGE = 0x14
    private const val CMD_DEVICE_QUERY = 0x16
    private const val CMD_GET_CHANNEL = 0x1F
    private const val CMD_SET_CHANNEL = 0x20
    private const val CMD_SEND_CHANNEL_DATA = 0x3E

    private const val PACKET_OK = 0x00
    private const val PACKET_ERROR = 0x01
    private const val PACKET_SELF_INFO = 0x05
    private const val PACKET_MSG_SENT = 0x06
    private const val PACKET_NO_MORE_MSGS = 0x0A
    private const val PACKET_BATTERY = 0x0C
    private const val PACKET_DEVICE_INFO = 0x0D
    private const val PACKET_CHANNEL_INFO = 0x12
    private const val PACKET_CHANNEL_DATA_RECV = 0x1B
    private const val PACKET_MESSAGES_WAITING = 0x83

    private const val APP_START_RESERVED = 7
    private const val PUBLIC_KEY_BYTES = 32
    private const val SELF_INFO_NAME_AT = 58
    private const val DEVICE_INFO_DETAILS = 80
    private const val CHANNEL_DATA_HEADER = 9
    private const val MICRODEGREES = 1_000_000.0
    private const val THOUSAND = 1000.0
    private const val SNR_SCALE = 4.0
    private const val BYTE = 0xFF
    private const val UINT32 = 0xFFFF_FFFFL

    // ---- Commands, from the phone to the radio ----

    /** `CMD_APP_START`: must come first; the radio answers [MeshCoreFrame.SelfInfo]. */
    fun appStart(appName: String): ByteArray =
        byteArrayOf(CMD_APP_START.toByte()) + ByteArray(APP_START_RESERVED) + appName.encodeToByteArray()

    /** `CMD_DEVICE_QUERY` with protocol version 3: the radio answers [MeshCoreFrame.DeviceInfo]. */
    fun deviceQuery(): ByteArray = byteArrayOf(CMD_DEVICE_QUERY.toByte(), PROTOCOL_VERSION.toByte())

    /** `CMD_SET_DEVICE_TIME`: the clock of the radio, Unix seconds (it refuses to go back in time). */
    fun setDeviceTime(unixSeconds: Long): ByteArray {
        require(unixSeconds in 0..UINT32) { "time out of range" }
        return byteArrayOf(CMD_SET_DEVICE_TIME.toByte()) + uint32(unixSeconds)
    }

    /** `CMD_GET_BATT_AND_STORAGE`: the radio answers [MeshCoreFrame.Battery]. */
    fun batteryAndStorage(): ByteArray = byteArrayOf(CMD_GET_BATT_AND_STORAGE.toByte())

    /** `CMD_SYNC_NEXT_MESSAGE`: the next frame waiting in the radio, or [MeshCoreFrame.NoMoreMessages]. */
    fun syncNextMessage(): ByteArray = byteArrayOf(CMD_SYNC_NEXT_MESSAGE.toByte())

    /** `CMD_GET_CHANNEL`: the radio answers [MeshCoreFrame.ChannelInfo]. */
    fun getChannel(index: Int): ByteArray {
        requireByte(index, "channel")
        return byteArrayOf(CMD_GET_CHANNEL.toByte(), index.toByte())
    }

    /**
     * `CMD_SET_CHANNEL`: writes the channel [name] (32 bytes at most, UTF-8) with its 16-byte [key] in slot [index].
     * A key of zeros is refused: with a name, it would be a channel anyone reads (`companion_protocol.md`).
     */
    fun setChannel(
        index: Int,
        name: String,
        key: ByteArray,
    ): ByteArray {
        requireByte(index, "channel")
        val nameBytes = name.encodeToByteArray()
        require(nameBytes.isNotEmpty() && nameBytes.size <= CHANNEL_NAME_BYTES) { "channel name of 1 to 32 bytes" }
        require(key.size == CHANNEL_KEY_BYTES) { "channel key of 16 bytes" }
        require(key.any { it != 0.toByte() }) { "a key of zeros is a public channel" }
        return channelFrame(index, nameBytes, key)
    }

    /** Empties slot [index] (no name, no key): the radio skips an unnamed slot. Leaving the group, forgetting the radio. */
    fun clearChannel(index: Int): ByteArray {
        requireByte(index, "channel")
        return channelFrame(index, ByteArray(0), ByteArray(CHANNEL_KEY_BYTES))
    }

    /**
     * `CMD_SEND_CHANNEL_DATA`: [payload] (165 bytes at most) on channel [channel], « par les relais » when [flood], else
     * « sans relais » (an empty direct path). The radio answers [MeshCoreFrame.Ok] or [MeshCoreFrame.Error], never an
     * acknowledgement of the other radios.
     */
    fun sendChannelData(
        channel: Int,
        flood: Boolean,
        dataType: Int,
        payload: ByteArray,
    ): ByteArray {
        requireByte(channel, "channel")
        require(dataType in 1..0xFFFF) { "data type 0x0001 to 0xFFFF" }
        require(payload.size <= MAX_CHANNEL_DATA) { "at most $MAX_CHANNEL_DATA bytes of data" }
        val head =
            byteArrayOf(
                CMD_SEND_CHANNEL_DATA.toByte(),
                channel.toByte(),
                (if (flood) PATH_FLOOD else PATH_ZERO_HOP).toByte(),
                (dataType and BYTE).toByte(),
                (dataType shr Byte.SIZE_BITS and BYTE).toByte(),
            )
        return head + payload
    }

    // ---- Frames from the radio ----

    /** Reads one frame of the radio; never throws. */
    fun read(frame: ByteArray): MeshCoreFrame {
        if (frame.isEmpty()) return MeshCoreFrame.Malformed(null)
        val code = u8(frame, 0)
        return when (code) {
            PACKET_OK -> MeshCoreFrame.Ok(if (frame.size >= 5) u32(frame, 1) else null)
            PACKET_ERROR -> MeshCoreFrame.Error(if (frame.size >= 2) u8(frame, 1) else null)
            PACKET_SELF_INFO -> selfInfo(frame)
            PACKET_MSG_SENT -> MeshCoreFrame.Sent
            PACKET_NO_MORE_MSGS -> MeshCoreFrame.NoMoreMessages
            PACKET_BATTERY -> battery(frame)
            PACKET_DEVICE_INFO -> deviceInfo(frame)
            PACKET_CHANNEL_INFO -> channelInfo(frame)
            PACKET_CHANNEL_DATA_RECV -> channelData(frame)
            PACKET_MESSAGES_WAITING -> MeshCoreFrame.MessagesWaiting
            else -> MeshCoreFrame.Ignored(code)
        }
    }

    private fun selfInfo(f: ByteArray): MeshCoreFrame {
        if (f.size < SELF_INFO_NAME_AT) return MeshCoreFrame.Malformed(PACKET_SELF_INFO)
        val keyAt = 4
        val latAt = keyAt + PUBLIC_KEY_BYTES
        val radioAt = latAt + 12
        return MeshCoreFrame.SelfInfo(
            advertType = u8(f, 1),
            txPowerDbm = f[2].toInt(),
            maxTxPowerDbm = f[3].toInt(),
            publicKey =
                f.copyOfRange(keyAt, latAt).joinToString("") {
                    "%02x".format(Locale.ROOT, it.toInt() and BYTE)
                },
            latitude = i32(f, latAt) / MICRODEGREES,
            longitude = i32(f, latAt + 4) / MICRODEGREES,
            frequencyMhz = u32(f, radioAt) / THOUSAND,
            bandwidthKhz = u32(f, radioAt + 4) / THOUSAND,
            spreadingFactor = u8(f, radioAt + 8),
            codingRate = u8(f, radioAt + 9),
            name = text(f, SELF_INFO_NAME_AT, f.size),
        )
    }

    private fun deviceInfo(f: ByteArray): MeshCoreFrame {
        if (f.size < 2) return MeshCoreFrame.Malformed(PACKET_DEVICE_INFO)
        val version = u8(f, 1)
        if (version < PROTOCOL_VERSION || f.size < DEVICE_INFO_DETAILS) {
            return MeshCoreFrame.DeviceInfo(version, null, null, null, null, null)
        }
        return MeshCoreFrame.DeviceInfo(
            firmwareVersion = version,
            maxContacts = u8(f, 2) * 2,
            maxChannels = u8(f, 3),
            build = text(f, 8, 20),
            model = text(f, 20, 60),
            version = text(f, 60, DEVICE_INFO_DETAILS),
        )
    }

    private fun battery(f: ByteArray): MeshCoreFrame {
        if (f.size < 3) return MeshCoreFrame.Malformed(PACKET_BATTERY)
        val storage = f.size >= 11
        return MeshCoreFrame.Battery(
            millivolts = u8(f, 1) or (u8(f, 2) shl Byte.SIZE_BITS),
            usedKb = if (storage) u32(f, 3) else null,
            totalKb = if (storage) u32(f, 7) else null,
        )
    }

    private fun channelInfo(f: ByteArray): MeshCoreFrame {
        val keyAt = 2 + CHANNEL_NAME_BYTES
        if (f.size < keyAt + CHANNEL_KEY_BYTES) return MeshCoreFrame.Malformed(PACKET_CHANNEL_INFO)
        return MeshCoreFrame.ChannelInfo(u8(f, 1), text(f, 2, keyAt), f.copyOfRange(keyAt, keyAt + CHANNEL_KEY_BYTES))
    }

    private fun channelData(f: ByteArray): MeshCoreFrame {
        if (f.size < CHANNEL_DATA_HEADER) return MeshCoreFrame.Malformed(PACKET_CHANNEL_DATA_RECV)
        val length = u8(f, 8)
        if (CHANNEL_DATA_HEADER + length > f.size) return MeshCoreFrame.Malformed(PACKET_CHANNEL_DATA_RECV)
        return MeshCoreFrame.ChannelData(
            snrDb = f[1] / SNR_SCALE,
            channel = u8(f, 4),
            pathLength = u8(f, 5),
            dataType = u8(f, 6) or (u8(f, 7) shl Byte.SIZE_BITS),
            payload = f.copyOfRange(CHANNEL_DATA_HEADER, CHANNEL_DATA_HEADER + length),
        )
    }

    private fun channelFrame(
        index: Int,
        name: ByteArray,
        key: ByteArray,
    ): ByteArray = byteArrayOf(CMD_SET_CHANNEL.toByte(), index.toByte()) + name.copyOf(CHANNEL_NAME_BYTES) + key

    private fun requireByte(
        value: Int,
        what: String,
    ) = require(value in 0..BYTE) { "$what out of range" }

    /** UTF-8 text up to its first zero byte; a malformed sequence becomes « � », never an error. */
    private fun text(
        f: ByteArray,
        from: Int,
        to: Int,
    ): String {
        var end = from
        while (end < to && f[end] != 0.toByte()) end++
        return f.decodeToString(from, end).trim()
    }

    private fun u8(
        f: ByteArray,
        at: Int,
    ): Int = f[at].toInt() and BYTE

    private fun u32(
        f: ByteArray,
        at: Int,
    ): Long = i32(f, at).toLong() and UINT32

    private fun i32(
        f: ByteArray,
        at: Int,
    ): Int = u8(f, at) or (u8(f, at + 1) shl 8) or (u8(f, at + 2) shl 16) or (u8(f, at + 3) shl 24)

    private fun uint32(value: Long): ByteArray = ByteArray(4) { ((value shr (8 * it)) and BYTE.toLong()).toByte() }
}
