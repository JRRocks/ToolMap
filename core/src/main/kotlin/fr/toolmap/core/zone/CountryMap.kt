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
        /** West, south, east, north, in millionths of a degree. */
        val box: IntArray,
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

    /**
     * The countries less than [radiusKm] from the point ([lat], [lon]), nearest first, with their distance in km (0 for
     * the country the point is in). Only the countries whose bounding box comes that near are read, and their contours
     * are not kept: this is for a list, not for tiles.
     */
    fun nearby(
        lat: Double,
        lon: Double,
        radiusKm: Double,
    ): List<Pair<String, Double>> =
        blocks
            .filter { (_, block) -> ZoneDistance.toBox(lat, lon, block.box) < radiusKm }
            .mapNotNull { (code, block) ->
                val rings =
                    shapes[code]?.rings ?: try {
                        read(block)
                    } catch (e: IOException) {
                        Problems.report("zone.countries.read_near", e)
                        return@mapNotNull null
                    }
                val km = ZoneDistance.toRings(lat, lon, rings)
                (code to km).takeIf { km < radiusKm }
            }.sortedWith(compareBy({ it.second }, { it.first }))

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
        private const val VERSION: Byte = 2
        private const val CODE_LENGTH = 3

        /** The countries of the world, the index read once. */
        val WORLD: CountryMap by lazy { read { CountryMap::class.java.getResourceAsStream(RESOURCE) } }

        /** The map behind [open]; a missing or damaged index gives no country, and is reported (it ships in the APK). */
        fun read(open: () -> InputStream?): CountryMap =
            try {
                val blocks = (open() ?: throw IOException("Missing resource $RESOURCE")).use(::index)
                CountryMap(open, blocks)
            } catch (e: IOException) {
                Problems.report("zone.countries.read_index", e)
                CountryMap(open, emptyMap())
            }

        private fun index(stream: InputStream): Map<String, Block> {
            val start = stream.readNBytes(MAGIC.size + 1)
            if (start.size <= MAGIC.size || !start.copyOfRange(0, MAGIC.size).contentEquals(MAGIC) ||
                start[MAGIC.size] != VERSION
            ) {
                throw IOException("Not a country file")
            }
            val length = varint(stream)
            if (length > MAX_INDEX) throw IOException("Index too long")
            val head = stream.readNBytes(length)
            if (head.size < length) throw IOException("Index cut short")
            val input = Varints(head, 0)
            val entries =
                List(input.next()) {
                    if (input.at + CODE_LENGTH > head.size) throw IOException("Index cut short")
                    val code = String(head, input.at, CODE_LENGTH, Charsets.US_ASCII)
                    input.at += CODE_LENGTH
                    Triple(code, input.next(), IntArray(BOX) { input.nextSigned() })
                }
            var offset = (start.size + varintSize(length) + length).toLong()
            return entries.associate { (code, size, box) ->
                (code to Block(offset, size, box)).also { offset += size }
            }
        }

        private fun varint(stream: InputStream): Int {
            var result = 0
            var shift = 0
            while (shift <= MAX_SHIFT) {
                val b = stream.read()
                if (b < 0) throw IOException("Varint cut short")
                result = result or ((b and LOW) shl shift)
                if (b and HIGH == 0) return result
                shift += SEVEN
            }
            throw IOException("Varint too long")
        }

        private fun varintSize(n: Int): Int {
            var size = 1
            var rest = n ushr SEVEN
            while (rest != 0) {
                size++
                rest = rest ushr SEVEN
            }
            return size
        }

        /** Far more than the index of a few hundred countries (3 bytes and five varints each). */
        private const val MAX_INDEX = 1 shl 16
        private const val BOX = 4
        private const val LOW = 0x7F
        private const val HIGH = 0x80
        private const val SEVEN = 7
        private const val MAX_SHIFT = 28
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
