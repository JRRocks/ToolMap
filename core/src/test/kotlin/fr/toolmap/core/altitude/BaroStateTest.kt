package fr.toolmap.core.altitude

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

/** What [BarometricAltimeter] keeps between two processes (P41.3), and the rest reference. */
class BaroStateTest {
    private val t0 = 1_782_892_800_000L

    @Test
    fun `a filter started again from its state reads the same altitude`() {
        val filter = BarometricAltimeter()
        filter.onPressure(900.0, t0)
        filter.onReference(1000.0, 5.0, t0, ReferenceSource.TERRAIN)
        filter.onPressure(900.0, t0 + 60_000L)
        assertEquals(ReferenceResult.ACCEPTED, filter.onReference(1010.0, 10.0, t0 + 60_000L, ReferenceSource.GPS_MSL))
        val again = BarometricAltimeter()
        again.restore(filter.state())
        assertEquals(filter.state(), again.state())
        val later = t0 + 600_000L
        filter.onPressure(899.0, later)
        again.onPressure(899.0, later)
        assertEquals(filter.reading(later), again.reading(later))
        val other = BarometricAltimeter()
        other.restore(filter.state())
        other.onPressure(900.0, t0 + 70_000L)
        assertEquals(
            ReferenceResult.THROTTLED,
            other.onReference(1000.0, 5.0, t0 + 70_000L, ReferenceSource.GPS_MSL),
            "the last reference of each source is kept",
        )
    }

    @Test
    fun `the state has no pressure reading`() {
        val filter = BarometricAltimeter()
        filter.onPressure(900.0, t0)
        filter.onReference(1000.0, 5.0, t0, ReferenceSource.TERRAIN)
        val again = BarometricAltimeter()
        again.restore(filter.state())
        assertNull(again.pressureHpa(t0), "a reading is current for 30 s only: the next one comes with the measure")
        assertNull(again.reading(t0))
        assertEquals(900.0, filter.pressureHpa(t0))
    }

    @Test
    fun `a state that cannot be right leaves the filter uncalibrated`() {
        for (sea in listOf(Double.NaN, Double.POSITIVE_INFINITY, 0.0, 5000.0)) {
            val filter = BarometricAltimeter()
            filter.restore(BaroState(sea, 0.01, t0, 0, emptyMap()))
            assertFalse(filter.calibrated, "sea level $sea")
        }
        val filter = BarometricAltimeter()
        filter.restore(BaroState(1013.0, Double.NaN, t0, 0, emptyMap()))
        assertFalse(filter.calibrated, "variance NaN")
    }

    @Test
    fun `the rest is a source like the others, with its own gap`() {
        val filter = BarometricAltimeter(BaroConfig(minReferenceGapMillis = 120_000L))
        filter.onPressure(900.0, t0)
        assertEquals(ReferenceResult.ACCEPTED, filter.onReference(1000.0, 1.5, t0, ReferenceSource.REST))
        filter.onPressure(900.0, t0 + 60_000L)
        assertEquals(ReferenceResult.THROTTLED, filter.onReference(1000.0, 1.5, t0 + 60_000L, ReferenceSource.REST))
        assertEquals(
            ReferenceResult.ACCEPTED,
            filter.onReference(1000.0, 20.0, t0 + 60_000L, ReferenceSource.TERRAIN),
        )
    }
}
