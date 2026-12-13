package fr.toolmap.core.network

import java.time.LocalDate
import java.util.zip.Deflater
import java.util.zip.GZIPInputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ArcepTilesTest {
    private fun resource(name: String): ByteArray =
        checkNotNull(javaClass.getResourceAsStream("/arcep/$name")).use { it.readBytes() }

    // Written by tools/data/arcep_pack.py (2 × 1 tiles from (2000, 1400)): the same format on both sides.
    private val index = ArcepIndex.parse(GZIPInputStream(resource("arcep-index.bin.gz").inputStream()).readBytes())
    private val tiles = resource("arcep-tuiles.bin")

    private fun tile(
        x: Int,
        y: Int,
    ): ArcepTile {
        val range = checkNotNull(index.range(x, y))
        return ArcepTile.decode(tiles.copyOfRange(range.first.toInt(), range.last.toInt() + 1), index.layers.size)
    }

    @Test
    fun the_index_of_the_python_script_reads() {
        assertEquals(12, index.zoom)
        assertEquals(listOf(2000, 1400, 2, 1), listOf(index.x0, index.y0, index.nx, index.ny))
        assertEquals(LocalDate.of(2026, 6, 30), index.date)
        assertEquals(10, index.layers.size)
        assertEquals(ArcepLayer("orange", ArcepLayer.VOICE), index.layers[0])
        assertEquals(9, index.layerIndex(ArcepLayer(ArcepLayer.ALL, ArcepLayer.INTERNET)))
        assertNull(index.range(1999, 1400))
        assertNull(index.range(2000, 1401))
    }

    @Test
    fun the_classes_of_the_python_script_read() {
        val first = tile(2000, 1400)
        assertEquals(CoverageClass.GOOD, first.classOf(0, 0, 0))
        assertEquals(CoverageClass.GOOD, first.classOf(8, 0, 0)) // tous voix: the best of the four
        assertEquals(CoverageClass.NONE, first.classOf(0, 1, 0))
        val second = tile(2001, 1400)
        val sfrInternet = index.layerIndex(ArcepLayer("sfr", ArcepLayer.INTERNET))
        assertEquals(CoverageClass.FAIR, second.classOf(sfrInternet, 44, 10))
        assertEquals(CoverageClass.FAIR, second.classOf(9, 44, 10))
        assertEquals(
            CoverageClass.WEAK,
            second.classOf(index.layerIndex(ArcepLayer("free", ArcepLayer.VOICE)), 255, 255),
        )
        assertEquals(CoverageClass.NONE, second.classOf(sfrInternet, 43, 10))
    }

    @Test
    fun a_tile_without_coverage_has_no_range() {
        val empty = ArcepIndex.parse(header(nx = 1, ny = 1) + ByteArray(12))
        assertNull(empty.range(2000, 1400))
    }

    @Test
    fun broken_files_are_refused() {
        assertFailsWith<ArcepFormatException> { ArcepIndex.parse("TMAX".toByteArray()) }
        assertFailsWith<ArcepFormatException> { ArcepIndex.parse(header(nx = 2, ny = 1) + ByteArray(12)) }
        assertFailsWith<ArcepFormatException> { ArcepIndex.parse(header(nx = 1, ny = 1).copyOf(20)) }
        assertFailsWith<ArcepFormatException> { ArcepTile.decode(byteArrayOf(1, 2, 3), 10) }
        assertFailsWith<ArcepFormatException> { ArcepTile.decode(deflate(ByteArray(100)), 10) }
    }

    private fun header(
        nx: Int,
        ny: Int,
    ): ByteArray {
        val label = (1..10).joinToString(",") { "op$it-voix" }.toByteArray()
        val head = java.nio.ByteBuffer.allocate(28 + label.size)
        head.put("TMAR".toByteArray()).put(1).put(12).put(10).put(0)
        head.putShort(2000).putShort(1400).putShort(nx.toShort()).putShort(ny.toShort())
        head.put("2026-06-30".toByteArray()).putShort(label.size.toShort()).put(label)
        return head.array()
    }

    private fun deflate(bytes: ByteArray): ByteArray {
        val deflater = Deflater()
        deflater.setInput(bytes)
        deflater.finish()
        val out = ByteArray(bytes.size + 64)
        val n = deflater.deflate(out)
        deflater.end()
        return out.copyOf(n)
    }
}
