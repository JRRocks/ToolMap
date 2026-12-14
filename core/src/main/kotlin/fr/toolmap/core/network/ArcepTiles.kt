package fr.toolmap.core.network

import java.nio.BufferUnderflowException
import java.nio.ByteBuffer
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.zip.DataFormatException
import java.util.zip.Inflater

/** The tiles of the ARCEP maps are not in the expected format (ADR-173). */
class ArcepFormatException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

/** One layer of the ARCEP tiles: an operator (or « tous », the best of the four) and a use (P41.12.7, spec § 4.5). */
data class ArcepLayer(
    val operator: String,
    val use: String,
) {
    val key: String get() = "$operator-$use"

    companion object {
        const val VOICE = "voix"
        const val INTERNET = "internet"
        const val ALL = "tous"
    }
}

/**
 * Where each tile of the ARCEP maps is in `arcep-tuiles.bin` (`arcep-index.bin.gz` once unzipped, ADR-173): the grid
 * of tiles at [zoom] from ([x0], [y0]), [nx] × [ny] tiles, the date of the maps and the names of the layers.
 */
class ArcepIndex(
    val zoom: Int,
    val x0: Int,
    val y0: Int,
    val nx: Int,
    val ny: Int,
    val date: LocalDate,
    val layers: List<ArcepLayer>,
    private val offsets: LongArray,
    private val lengths: IntArray,
) {
    /** The range (offset, length) of the tile ([x], [y]) in the tiles file, `null` outside the grid or without coverage. */
    fun range(
        x: Int,
        y: Int,
    ): LongRange? {
        if (x !in x0 until x0 + nx || y !in y0 until y0 + ny) return null
        val i = (y - y0) * nx + (x - x0)
        val length = lengths[i]
        return if (length == 0) null else offsets[i] until offsets[i] + length
    }

    /** The index of [layer] in a tile, or -1. */
    fun layerIndex(layer: ArcepLayer): Int = layers.indexOf(layer)

    companion object {
        private val MAGIC = "TMAR".toByteArray(Charsets.US_ASCII)
        const val VERSION = 1

        /** Reads an unzipped index. @throws ArcepFormatException */
        fun parse(bytes: ByteArray): ArcepIndex {
            val buffer = ByteBuffer.wrap(bytes)
            try {
                val magic = ByteArray(4).also { buffer.get(it) }
                if (!magic.contentEquals(MAGIC)) throw ArcepFormatException("not an ARCEP index")
                val version = buffer.get().toInt() and 0xFF
                if (version != VERSION) throw ArcepFormatException("ARCEP index version $version")
                val zoom = buffer.get().toInt() and 0xFF
                val layerCount = buffer.get().toInt() and 0xFF
                buffer.get()
                val x0 = buffer.short.toInt() and 0xFFFF
                val y0 = buffer.short.toInt() and 0xFFFF
                val nx = buffer.short.toInt() and 0xFFFF
                val ny = buffer.short.toInt() and 0xFFFF
                val dateText = String(ByteArray(10).also { buffer.get(it) }, Charsets.US_ASCII)
                val date = LocalDate.parse(dateText)
                val label = ByteArray(buffer.short.toInt() and 0xFFFF).also { buffer.get(it) }
                val layers = String(label, Charsets.UTF_8).split(',').map(::layerOf)
                if (layers.size !=
                    layerCount
                ) {
                    throw ArcepFormatException("${layers.size} layer names, $layerCount layers")
                }
                val count = nx * ny
                if (buffer.remaining() !=
                    count * ENTRY
                ) {
                    throw ArcepFormatException("index of ${buffer.remaining()} bytes for $count tiles")
                }
                val offsets = LongArray(count)
                val lengths = IntArray(count)
                for (i in 0 until count) {
                    offsets[i] = buffer.long
                    lengths[i] = buffer.int
                    if (offsets[i] < 0 || lengths[i] < 0) throw ArcepFormatException("tile $i out of range")
                }
                return ArcepIndex(zoom, x0, y0, nx, ny, date, layers, offsets, lengths)
            } catch (e: BufferUnderflowException) {
                throw ArcepFormatException("ARCEP index cut short", e)
            } catch (e: DateTimeParseException) {
                throw ArcepFormatException("ARCEP index without a date", e)
            }
        }

        private const val ENTRY = 12

        private fun layerOf(name: String): ArcepLayer {
            val parts = name.split('-')
            if (parts.size != 2) throw ArcepFormatException("ARCEP layer « $name »")
            return ArcepLayer(parts[0], parts[1])
        }
    }
}

/** One tile of the ARCEP maps: [layers] grids of 256 × 256 classes (ADR-173). */
class ArcepTile private constructor(
    val layers: Int,
    private val raw: ByteArray,
) {
    /** The class of the case ([col], [row]) of [layer], rows from the north. */
    fun classOf(
        layer: Int,
        col: Int,
        row: Int,
    ): CoverageClass {
        require(layer in 0 until layers && col in 0 until SIZE && row in 0 until SIZE)
        val case = row * SIZE + col
        val byte = raw[layer * PLANE + case / 4].toInt() and 0xFF
        return CoverageClass.entries[byte shr (6 - 2 * (case % 4)) and 3]
    }

    companion object {
        const val SIZE = 256
        private const val PLANE = SIZE * SIZE / 4

        /** Inflates one block of `arcep-tuiles.bin`. @throws ArcepFormatException */
        fun decode(
            blob: ByteArray,
            layers: Int,
        ): ArcepTile {
            val raw = ByteArray(layers * PLANE)
            val inflater = Inflater()
            try {
                inflater.setInput(blob)
                var done = 0
                while (done < raw.size && !inflater.finished()) {
                    val n = inflater.inflate(raw, done, raw.size - done)
                    if (n == 0 && (inflater.needsInput() || inflater.needsDictionary())) break
                    done += n
                }
                if (done != raw.size ||
                    !inflater.finished()
                ) {
                    throw ArcepFormatException("ARCEP tile of $done bytes, ${raw.size} expected")
                }
            } catch (e: DataFormatException) {
                throw ArcepFormatException("ARCEP tile not inflated", e)
            } finally {
                inflater.end()
            }
            return ArcepTile(layers, raw)
        }
    }
}
