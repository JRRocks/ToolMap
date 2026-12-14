package fr.toolmap.core.network

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.util.zip.DataFormatException
import java.util.zip.Deflater
import java.util.zip.Inflater

/** A stored level tile is not what [LevelTileCodec] writes (another version, cut short, damaged). */
class LevelTileFormatException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

/**
 * How a computed level tile is kept on the phone (P41.12.4, spec § 4.4): a header (`TMNL`, version, side, layers),
 * then each layer as the difference of each byte with the one on its left (rows start from 0), the whole deflated.
 * Measured in the design (rapport § 4.5): ≈ 13 Ko for a full tile and a layer by steps of 2 dB.
 */
object LevelTileCodec {
    private const val MAGIC = 0x544D4E4C // "TMNL"
    private const val VERSION = 1
    private const val HEADER = 12

    fun encode(tile: CoverageTile): ByteArray {
        val size = tile.size
        val raw = ByteArray(tile.levels.size * size * size)
        var o = 0
        for (layer in tile.levels) {
            for (i in 0 until size) {
                var left = 0
                for (j in 0 until size) {
                    val v = layer[i * size + j].toInt()
                    raw[o++] = (v - left).toByte()
                    left = v
                }
            }
        }
        val deflater = Deflater(Deflater.BEST_COMPRESSION)
        val out = ByteArrayOutputStream(raw.size / 8 + HEADER)
        out.write(
            ByteBuffer.allocate(
                HEADER,
            ).putInt(MAGIC).putShort(VERSION.toShort()).putShort(size.toShort()).putInt(tile.levels.size).array(),
        )
        try {
            deflater.setInput(raw)
            deflater.finish()
            val buffer = ByteArray(16_384)
            while (!deflater.finished()) out.write(buffer, 0, deflater.deflate(buffer))
        } finally {
            deflater.end()
        }
        return out.toByteArray()
    }

    fun decode(
        x: Int,
        y: Int,
        bytes: ByteArray,
    ): CoverageTile {
        if (bytes.size < HEADER) throw LevelTileFormatException("too short")
        val head = ByteBuffer.wrap(bytes, 0, HEADER)
        if (head.int != MAGIC) throw LevelTileFormatException("not a level tile")
        val version = head.short.toInt()
        if (version != VERSION) throw LevelTileFormatException("version $version")
        val size = head.short.toInt()
        val layers = head.int
        if (size !in 1..CoverageScan.SIZE || layers !in 1..CoverageLayers.COUNT) {
            throw LevelTileFormatException("size $size, $layers layers")
        }
        val raw = ByteArray(layers * size * size)
        val inflater = Inflater()
        try {
            inflater.setInput(bytes, HEADER, bytes.size - HEADER)
            var o = 0
            while (o < raw.size) {
                val n = inflater.inflate(raw, o, raw.size - o)
                if (n == 0 && (inflater.finished() || inflater.needsInput())) break
                o += n
            }
            if (o != raw.size) throw LevelTileFormatException("cut short: $o of ${raw.size}")
        } catch (e: DataFormatException) {
            throw LevelTileFormatException("damaged", e)
        } finally {
            inflater.end()
        }
        val levels =
            Array(layers) { l ->
                val layer = ByteArray(size * size)
                val base = l * size * size
                for (i in 0 until size) {
                    var left = 0
                    for (j in 0 until size) {
                        val v = (left + raw[base + i * size + j]).toByte().toInt()
                        layer[i * size + j] = v.toByte()
                        left = v
                    }
                }
                layer
            }
        return CoverageTile(x, y, size, levels)
    }
}
