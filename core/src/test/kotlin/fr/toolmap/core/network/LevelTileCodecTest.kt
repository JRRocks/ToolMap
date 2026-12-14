package fr.toolmap.core.network

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** A level tile kept on the phone (P41.12.4, spec § 4.4): read back as it was, small, refused when damaged. */
class LevelTileCodecTest {
    private fun smooth(seed: Int): CoverageTile {
        val random = Random(seed)
        val size = CoverageScan.SIZE
        val levels =
            Array(CoverageLayers.COUNT) { l ->
                ByteArray(size * size) { k ->
                    val i = k / size
                    val j = k % size
                    if (l % 3 == 2 && j < 40) {
                        0
                    } else {
                        CoverageScan.encode(20.0 - (i + j) / 12.0 - l + random.nextInt(2) * 2)
                    }
                }
            }
        return CoverageTile(7, 9, size, levels)
    }

    @Test
    fun `a tile is read back as it was`() {
        val tile = smooth(1)
        val back = LevelTileCodec.decode(7, 9, LevelTileCodec.encode(tile))
        assertEquals(tile.size, back.size)
        for (l in tile.levels.indices) assertContentEquals(tile.levels[l], back.levels[l])
    }

    @Test
    fun `a smooth tile weighs a few kilobytes per layer`() {
        val bytes = LevelTileCodec.encode(smooth(2))
        assertTrue(bytes.size < CoverageLayers.COUNT * 20_000, "${bytes.size}")
    }

    @Test
    fun `a damaged or foreign file is refused`() {
        val bytes = LevelTileCodec.encode(smooth(3))
        assertFailsWith<LevelTileFormatException> { LevelTileCodec.decode(0, 0, bytes.copyOf(bytes.size / 2)) }
        assertFailsWith<LevelTileFormatException> { LevelTileCodec.decode(0, 0, ByteArray(40)) }
        val other = bytes.copyOf().also { it[5] = 9 }
        assertFailsWith<LevelTileFormatException> { LevelTileCodec.decode(0, 0, other) }
    }
}
