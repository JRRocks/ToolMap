package fr.toolmap.core.weather

import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToLong

/** The history file is not one this code can read (another file, another version, a damaged header). */
class PressureHistoryFormatException(
    message: String,
) : IllegalArgumentException(message)

/** What [PressureHistoryCodec.decode] read. */
data class DecodedHistory(
    val points: List<PressurePoint>,
    /** Bytes after the last whole point, ignored: the phone stopped while a point was being written. */
    val ignoredBytes: Int,
)

/**
 * The pressure history file `history.bin` (P41.3, `docs/specs/barometer-weather.md` § 5.2), little-endian:
 *
 * - header (8 bytes): `TMBH`, version (u16 = 1), size of a point (u16 = 16);
 * - one point (16 bytes): minute since 1970-01-01 UTC (u32); sea-level pressure in 0.1 Pa (i32, −1 = unknown); pressure
 *   read in 0.1 Pa (i32, −1 = unknown); state (u8, [WeatherState.code]), flags (u8, bit 0: measured by the watch),
 *   reserved (u16 = 0).
 *
 * Points are appended one by one: the file is the header followed by any number of points.
 */
object PressureHistoryCodec {
    const val VERSION = 1
    const val HEADER_SIZE = 8
    const val POINT_SIZE = 16

    private val MAGIC = byteArrayOf('T'.code.toByte(), 'M'.code.toByte(), 'B'.code.toByte(), 'H'.code.toByte())
    private const val UNKNOWN = -1
    private const val FLAG_WATCH = 1

    /** 0.1 Pa per hPa. */
    private const val UNITS_PER_HPA = 1000.0
    private const val MAX_MINUTE = 0xFFFF_FFFFL

    /** The 8 bytes a new file starts with. */
    fun header(): ByteArray =
        ByteBuffer
            .allocate(HEADER_SIZE)
            .order(ByteOrder.LITTLE_ENDIAN)
            .put(MAGIC)
            .putShort(VERSION.toShort())
            .putShort(POINT_SIZE.toShort())
            .array()

    /** The 16 bytes of [point]. */
    fun encode(point: PressurePoint): ByteArray {
        require(point.minute in 0..MAX_MINUTE) { "minute out of range: ${point.minute}" }
        return ByteBuffer
            .allocate(POINT_SIZE)
            .order(ByteOrder.LITTLE_ENDIAN)
            .putInt(point.minute.toInt())
            .putInt(units(point.seaLevelHpa))
            .putInt(units(point.pressureHpa))
            .put(point.state.code.toByte())
            .put((if (point.fromWatch) FLAG_WATCH else 0).toByte())
            .putShort(0)
            .array()
    }

    /** A whole file: the header and [points]. */
    fun encode(points: List<PressurePoint>): ByteArray {
        val out = ByteArray(HEADER_SIZE + POINT_SIZE * points.size)
        header().copyInto(out)
        points.forEachIndexed { i, point -> encode(point).copyInto(out, HEADER_SIZE + i * POINT_SIZE) }
        return out
    }

    /**
     * The points of a file. A last incomplete point is ignored ([DecodedHistory.ignoredBytes]).
     *
     * @throws PressureHistoryFormatException when the header is not that of this format.
     */
    fun decode(bytes: ByteArray): DecodedHistory {
        if (bytes.size < HEADER_SIZE) throw PressureHistoryFormatException("file of ${bytes.size} bytes, no header")
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val magic = ByteArray(MAGIC.size).also { buffer.get(it) }
        if (!magic.contentEquals(MAGIC)) throw PressureHistoryFormatException("not a pressure history")
        val version = buffer.short.toInt() and 0xFFFF
        if (version != VERSION) throw PressureHistoryFormatException("version $version")
        val pointSize = buffer.short.toInt() and 0xFFFF
        if (pointSize != POINT_SIZE) throw PressureHistoryFormatException("point of $pointSize bytes")
        val body = bytes.size - HEADER_SIZE
        val count = body / POINT_SIZE
        val points = ArrayList<PressurePoint>(count)
        repeat(count) {
            val minute = buffer.int.toLong() and 0xFFFF_FFFFL
            val seaLevel = hpa(buffer.int)
            val pressure = hpa(buffer.int)
            val state = WeatherState.of(buffer.get().toInt() and 0xFF)
            val flags = buffer.get().toInt() and 0xFF
            buffer.short // reserved
            points.add(PressurePoint(minute, seaLevel, pressure, state, fromWatch = flags and FLAG_WATCH != 0))
        }
        return DecodedHistory(points, body - count * POINT_SIZE)
    }

    private fun units(hpa: Double?): Int {
        if (hpa == null || !hpa.isFinite() || hpa <= 0.0) return UNKNOWN
        val units = (hpa * UNITS_PER_HPA).roundToLong()
        return if (units > Int.MAX_VALUE) UNKNOWN else units.toInt()
    }

    private fun hpa(units: Int): Double? = if (units < 0) null else units / UNITS_PER_HPA
}
