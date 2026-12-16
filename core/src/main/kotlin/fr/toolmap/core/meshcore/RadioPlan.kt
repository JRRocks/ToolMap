package fr.toolmap.core.meshcore

import fr.toolmap.core.p2p.MsgType
import kotlin.math.ceil
import kotlin.math.max

/**
 * How long a frame of ToolMap stays on the air with a MeshCore radio (P41.11.5, docs/specs/sans-reseau.md § 4.3): the
 * LoRa formula of Semtech (explicit header, CRC on, low data rate optimisation when a symbol lasts 16 ms or more), as
 * `tools/sans-reseau/temps-antenne.py`.
 */
object LoRaAirtime {
    /** The preamble of MeshCore for SF 8 or less since 1.16.0. */
    const val PREAMBLE = 32

    private const val HEADER = 2
    private const val SCOPE = 4
    private const val CHANNEL_AND_MAC = 3
    private const val TYPE_AND_LENGTH = 3
    private const val BLOCK = 16
    private const val LDRO_SYMBOL_S = 0.016
    private const val HEADER_SYMBOLS = 8
    private const val PREAMBLE_EXTRA = 4.25

    /**
     * Bytes on the air of a sealed frame of [sealed] bytes in a `GRP_DATA` packet: header, the scope when it goes « par
     * les relais » ([flood]), channel hash and MAC, then type, length and frame ciphered by blocks of 16.
     */
    fun packetBytes(
        sealed: Int,
        flood: Boolean,
    ): Int {
        val ciphered = ceil((sealed + TYPE_AND_LENGTH) / BLOCK.toDouble()).toInt() * BLOCK
        return HEADER + (if (flood) SCOPE else 0) + CHANNEL_AND_MAC + ciphered
    }

    /** Seconds on the air of [payload] bytes at spreading factor [sf], [bandwidthKhz] and coding rate 4/[cr]. */
    fun seconds(
        payload: Int,
        sf: Int,
        bandwidthKhz: Double,
        cr: Int,
        preamble: Int = PREAMBLE,
    ): Double {
        val symbol = (1 shl sf) / (bandwidthKhz * 1000.0)
        val ldro = if (symbol >= LDRO_SYMBOL_S) 1 else 0
        val blocks = ceil((8.0 * payload - 4 * sf + 28 + 16) / (4 * (sf - 2 * ldro))).toInt()
        val symbols = HEADER_SYMBOLS + max(blocks * cr, 0)
        return (preamble + PREAMBLE_EXTRA) * symbol + symbols * symbol
    }

    /** Seconds of emission in an hour for one position every [intervalMin] minutes, sealed POS of [sealed] bytes. */
    fun secondsPerHour(
        intervalMin: Int,
        sealed: Int,
        sf: Int,
        bandwidthKhz: Double,
        cr: Int,
    ): Double = 60.0 / intervalMin * seconds(packetBytes(sealed, flood = false), sf, bandwidthKhz, cr)
}

/**
 * What ToolMap sends by the radio and how (§ 4.4 and § 5, question 21 A): positions « sans relais » (zero hop), the
 * alert, its end and « Envoyer par les relais » « par les relais » (flood); short messages without relays. Nothing
 * else (no PING, no trail, no picture).
 */
object RadioRoute {
    val ADMITTED = setOf(MsgType.POS, MsgType.SOS, MsgType.SOS_END, MsgType.MSG)

    /** Whether a frame of [type] goes « par les relais »; [byRelays] is « Envoyer par les relais » on a position. */
    fun flood(
        type: MsgType,
        byRelays: Boolean = false,
    ): Boolean = type == MsgType.SOS || type == MsgType.SOS_END || (type == MsgType.POS && byRelays)
}

/**
 * The frames waiting for the radio (§ 5): a new position replaces the one still waiting (never a stale position); the
 * alert and its end go first; messages in order. One frame at a time leaves by [next].
 */
class RadioQueue {
    /** A sealed frame and how it goes. */
    data class Item(
        val type: MsgType,
        val frame: ByteArray,
        val flood: Boolean,
    ) {
        override fun equals(other: Any?): Boolean =
            other is Item && type == other.type && flood == other.flood && frame.contentEquals(other.frame)

        override fun hashCode(): Int = 31 * (31 * type.hashCode() + frame.contentHashCode()) + flood.hashCode()
    }

    private val alerts = ArrayDeque<Item>()
    private val messages = ArrayDeque<Item>()
    private var position: Item? = null

    val size: Int get() = synchronized(this) { alerts.size + messages.size + (if (position != null) 1 else 0) }

    /** Queues [frame] of [type]; false when the radio does not carry that type or the frame is too long. */
    fun offer(
        type: MsgType,
        frame: ByteArray,
        byRelays: Boolean = false,
    ): Boolean =
        synchronized(this) {
            if (type !in RadioRoute.ADMITTED || frame.size > MeshCoreCodec.MAX_CHANNEL_DATA) return false
            val item = Item(type, frame, RadioRoute.flood(type, byRelays))
            when (type) {
                MsgType.SOS, MsgType.SOS_END -> alerts.addLast(item)
                MsgType.POS -> position = item
                else -> messages.addLast(item)
            }
            true
        }

    /** The next frame to send: an alert first, then the position, then the messages. */
    fun next(): Item? =
        synchronized(this) {
            alerts.removeFirstOrNull() ?: position?.also { position = null } ?: messages.removeFirstOrNull()
        }

    fun clear() =
        synchronized(this) {
            alerts.clear()
            messages.clear()
            position = null
        }
}

/**
 * When the radio sends a position on its own (§ 4.3, question 13 A): « Toujours » or « Sans serveur » (only while the
 * server does not answer), every 2, 5 or 10 minutes if one moved more than 25 m, at least every 10 minutes.
 */
object RadioRhythm {
    val INTERVALS_MIN = listOf(2, 5, 10)
    const val DEFAULT_INTERVAL_MIN = 2
    const val MOVED_M = 25.0
    const val AT_LEAST_EVERY_MIN = 10

    private const val MINUTE_MS = 60_000L

    /**
     * Whether a position is due at [nowMs]: never sent, or [intervalMin] elapsed and moved [movedM] metres or more than
     * [MOVED_M], or [AT_LEAST_EVERY_MIN] elapsed; with [onlyWithoutServer], only while [serverUp] is false.
     */
    fun due(
        nowMs: Long,
        lastSentMs: Long?,
        movedM: Double,
        intervalMin: Int,
        onlyWithoutServer: Boolean,
        serverUp: Boolean,
    ): Boolean {
        if (onlyWithoutServer && serverUp) return false
        val since = lastSentMs?.let { nowMs - it } ?: return true
        return (since >= intervalMin * MINUTE_MS && movedM > MOVED_M) || since >= AT_LEAST_EVERY_MIN * MINUTE_MS
    }
}
