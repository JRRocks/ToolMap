package fr.toolmap.core.zone

import fr.toolmap.core.problem.Problems
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.zip.GZIPInputStream

/**
 * The contours of the countries of the world at 100 m (P41.2.2, spec § 6.2), from the resource `countries-100m.bin`
 * built by `tools/p41-pente/countries.py` out of `@geo-maps/countries-maritime-100m`: data © contributeurs
 * OpenStreetMap (ODbL 1.0). Only the index is read at first; a country's contour is read the first time a zone names
 * it, then kept.
 */
class CountryMap private constructor(
    private val open: () -> InputStream?,
    private val blocks: Map<String, Block>,
) {
    private class Block(
        val offset: Long,
        val length: Int,
    )

    private val shapes = ConcurrentHashMap<String, ZoneShape>()

    /** The ISO 3166 alpha-3 codes of the countries known here. */
    val codes: Set<String> get() = blocks.keys

    /** The contour of the country [code] (ISO 3166 alpha-3), or `null` when there is none. */
    fun shape(code: String): ZoneShape? {
        shapes[code]?.let { return it }
        val block = blocks[code] ?: return null
        val rings =
            try {
                read(block)
            } catch (e: IOException) {
                // The file ships in the APK: a damaged one is a bug.
                Problems.report("zone.countries.read_block", e)
                return null
            }
        return ZoneShape(rings).also { shapes[code] = it }
    }

    private fun read(block: Block): List<IntArray> {
        val bytes =
            (open() ?: throw IOException("Missing resource")).use { input ->
                DataInputStream(input).run {
                    skipNBytes(block.offset)
                    ByteArray(block.length).also { readFully(it) }
                }
            }
        val data = GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readBytes() }
        val input = Varints(data, 0)
        val rings = mutableListOf<IntArray>()
        repeat(input.next()) {
            repeat(input.next()) {
                val points = input.next()
                val ring = IntArray(points * 2)
                var x = 0
                var y = 0
                for (i in 0 until points) {
                    x += input.nextSigned()
                    y += input.nextSigned()
                    ring[2 * i] = x
                    ring[2 * i + 1] = y
                }
                rings += ring
            }
        }
        return rings
    }

    companion object {
        private const val RESOURCE = "/countries-100m.bin"
        private val MAGIC = "TMCO".toByteArray(Charsets.US_ASCII)
        private const val VERSION: Byte = 1
        private const val CODE_LENGTH = 3

        /** The countries of the world, the index read once. */
        val WORLD: CountryMap by lazy { read { CountryMap::class.java.getResourceAsStream(RESOURCE) } }

        /** The map behind [open]; a missing or damaged index gives no country, and is reported (it ships in the APK). */
        fun read(open: () -> InputStream?): CountryMap =
            try {
                val head = (open() ?: throw IOException("Missing resource $RESOURCE")).use { it.readNBytes(HEAD_BYTES) }
                CountryMap(open, index(head))
            } catch (e: IOException) {
                Problems.report("zone.countries.read_index", e)
                CountryMap(open, emptyMap())
            }

        private fun index(head: ByteArray): Map<String, Block> {
            if (head.size <= MAGIC.size || !head.copyOfRange(0, MAGIC.size).contentEquals(MAGIC) ||
                head[MAGIC.size] != VERSION
            ) {
                throw IOException("Not a country file")
            }
            val input = Varints(head, MAGIC.size + 1)
            val count = input.next()
            val entries =
                List(count) {
                    if (input.at + CODE_LENGTH > head.size) throw IOException("Index cut short")
                    val code = String(head, input.at, CODE_LENGTH, Charsets.US_ASCII)
                    input.at += CODE_LENGTH
                    code to input.next()
                }
            var offset = input.at.toLong()
            return entries.associate { (code, length) ->
                (code to Block(offset, length)).also { offset += length }
            }
        }

        /** Enough for the index of a few hundred countries (3 bytes and a varint each). */
        private const val HEAD_BYTES = 4096
    }

    private class Varints(
        private val bytes: ByteArray,
        var at: Int,
    ) {
        fun next(): Int {
            var result = 0
            var shift = 0
            while (true) {
                if (at >= bytes.size) throw IOException("Varint cut short")
                val b = bytes[at++].toInt()
                result = result or ((b and LOW) shl shift)
                if (b and HIGH == 0) return result
                shift += SEVEN
                if (shift > MAX_SHIFT) throw IOException("Varint too long")
            }
        }

        fun nextSigned(): Int {
            val n = next()
            return (n ushr 1) xor -(n and 1)
        }

        private companion object {
            const val LOW = 0x7F
            const val HIGH = 0x80
            const val SEVEN = 7
            const val MAX_SHIFT = 28
        }
    }
}
