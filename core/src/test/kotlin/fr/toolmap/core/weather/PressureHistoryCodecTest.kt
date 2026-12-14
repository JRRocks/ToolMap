package fr.toolmap.core.weather

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PressureHistoryCodecTest {
    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    @Test
    fun `the header and a point are laid out as the spec says, little-endian`() {
        assertContentEquals(bytes(0x54, 0x4D, 0x42, 0x48, 1, 0, 16, 0), PressureHistoryCodec.header())
        val point = PressurePoint(0x01020304L, 1013.25, null, WeatherState.REST, fromWatch = true)
        // 1013.25 hPa = 1 013 250 tenths of a pascal = 0x000F7602.
        assertContentEquals(
            bytes(0x04, 0x03, 0x02, 0x01, 0x02, 0x76, 0x0F, 0x00, 0xFF, 0xFF, 0xFF, 0xFF, 1, 1, 0, 0),
            PressureHistoryCodec.encode(point),
        )
    }

    @Test
    fun `points come back as they were written, to the tenth of a pascal`() {
        val points =
            listOf(
                PressurePoint(29_500_000L, 1013.684, 763.381, WeatherState.REST, fromWatch = true),
                PressurePoint(29_500_005L, 1012.0004, 762.9996, WeatherState.WALK),
                PressurePoint(29_500_010L, null, 900.5, WeatherState.BLIND, fromWatch = true),
                PressurePoint(29_500_040L, null, null, WeatherState.NO_MEASURE),
            )
        val decoded = PressureHistoryCodec.decode(PressureHistoryCodec.encode(points))
        assertEquals(0, decoded.ignoredBytes)
        assertEquals(points.size, decoded.points.size)
        val first = decoded.points[0]
        assertEquals(1013.684, first.seaLevelHpa!!, 1e-9)
        assertEquals(763.381, first.pressureHpa!!, 1e-9)
        assertEquals(WeatherState.REST, first.state)
        assertTrue(first.fromWatch)
        assertEquals(1012.0, decoded.points[1].seaLevelHpa!!, 1e-9)
        assertEquals(763.0, decoded.points[1].pressureHpa!!, 1e-9)
        assertEquals(false, decoded.points[1].fromWatch)
        assertNull(decoded.points[2].seaLevelHpa)
        assertEquals(WeatherState.BLIND, decoded.points[2].state)
        assertEquals(points[3], decoded.points[3])
        assertEquals(points.map { it.minute }, decoded.points.map { it.minute })
    }

    @Test
    fun `a last point cut short by the phone stopping is ignored`() {
        val points = (0 until 3).map { PressurePoint(29_500_000L + it * 5, 1015.0 - it, 800.0, WeatherState.REST) }
        val whole = PressureHistoryCodec.encode(points)
        val cut = whole.copyOf(whole.size - 9)
        val decoded = PressureHistoryCodec.decode(cut)
        assertEquals(points.take(2), decoded.points)
        assertEquals(7, decoded.ignoredBytes)
    }

    @Test
    fun `a file with only the header has no point`() {
        assertEquals(DecodedHistory(emptyList(), 0), PressureHistoryCodec.decode(PressureHistoryCodec.header()))
    }

    @Test
    fun `another file, another version or a cut header are refused`() {
        assertFailsWith<PressureHistoryFormatException> { PressureHistoryCodec.decode(ByteArray(0)) }
        assertFailsWith<PressureHistoryFormatException> { PressureHistoryCodec.decode(bytes(0x54, 0x4D, 0x42)) }
        assertFailsWith<PressureHistoryFormatException> {
            PressureHistoryCodec.decode(bytes(0x50, 0x4B, 3, 4, 1, 0, 16, 0))
        }
        assertFailsWith<PressureHistoryFormatException> {
            PressureHistoryCodec.decode(bytes(0x54, 0x4D, 0x42, 0x48, 2, 0, 16, 0))
        }
        assertFailsWith<PressureHistoryFormatException> {
            PressureHistoryCodec.decode(bytes(0x54, 0x4D, 0x42, 0x48, 1, 0, 20, 0))
        }
    }

    @Test
    fun `a state this version does not know is read as a gap`() {
        val bytes = PressureHistoryCodec.encode(listOf(PressurePoint(10L, 1010.0, 1000.0, WeatherState.WALK)))
        bytes[PressureHistoryCodec.HEADER_SIZE + 12] = 9
        assertEquals(WeatherState.NO_MEASURE, PressureHistoryCodec.decode(bytes).points.single().state)
    }

    @Test
    fun `values that are not pressures are written as unknown`() {
        val point = PressurePoint(10L, Double.NaN, -3.0, WeatherState.REST)
        val back = PressureHistoryCodec.decode(PressureHistoryCodec.encode(listOf(point))).points.single()
        assertNull(back.seaLevelHpa)
        assertNull(back.pressureHpa)
    }
}
