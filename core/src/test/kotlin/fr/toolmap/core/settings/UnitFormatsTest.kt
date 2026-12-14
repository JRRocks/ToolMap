package fr.toolmap.core.settings

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class UnitFormatsTest {
    private val fr = Locale.FRANCE

    @Test
    fun `bearings in degrees, NATO mils and gradians`() {
        assertEquals("90°", BearingFormat.format(90.0, BearingUnit.DEGREES, fr))
        assertEquals("1600 mil", BearingFormat.format(90.0, BearingUnit.MILS, fr))
        assertEquals("100 gon", BearingFormat.format(90.0, BearingUnit.GRADIANS, fr))
    }

    @Test
    fun `a bearing that rounds to a full turn reads as zero`() {
        assertEquals(0, BearingFormat.value(359.7, BearingUnit.DEGREES))
        assertEquals(0, BearingFormat.value(-0.02, BearingUnit.MILS))
        assertEquals(0, BearingFormat.value(399.9 / 400 * 360, BearingUnit.GRADIANS))
    }

    @Test
    fun `negative and large bearings are brought into the turn`() {
        assertEquals(270, BearingFormat.value(-90.0, BearingUnit.DEGREES))
        assertEquals(45, BearingFormat.value(765.0, BearingUnit.DEGREES))
    }

    @Test
    fun `slopes as a percentage or as an angle`() {
        assertEquals("+12 %", SlopeFormat.format(12.0, SlopeUnit.PERCENT, fr))
        assertEquals("-4 %", SlopeFormat.format(-4.0, SlopeUnit.PERCENT, fr))
        // 100 % is 45°.
        assertEquals("+45,0°", SlopeFormat.format(100.0, SlopeUnit.DEGREES, fr))
    }

    @Test
    fun `pressures in hectopascals, millimetres of mercury and inches`() {
        assertEquals("1013,25 hPa", PressureFormat.format(1013.25, PressureUnit.HPA, fr))
        assertEquals("760,00 mmHg", PressureFormat.format(1013.25, PressureUnit.MMHG, fr))
        assertEquals("29,92 inHg", PressureFormat.format(1013.25, PressureUnit.INHG, fr))
    }

    @Test
    fun `sea-level pressures are rounded, to the hundredth in inches`() {
        // The story of the design (spec § 6.2): 1010,41 hPa at 06:30, 1013,68 hPa at the alert.
        assertEquals("1010 hPa", PressureFormat.seaLevel(1010.41, PressureUnit.HPA, fr))
        assertEquals("758 mmHg", PressureFormat.seaLevel(1010.41, PressureUnit.MMHG, fr))
        assertEquals("29,84 inHg", PressureFormat.seaLevel(1010.41, PressureUnit.INHG, fr))
        assertEquals("1014 hPa", PressureFormat.seaLevel(1013.68, PressureUnit.HPA, fr))
        assertEquals("760 mmHg", PressureFormat.seaLevel(1013.68, PressureUnit.MMHG, fr))
        assertEquals("29,93 inHg", PressureFormat.seaLevel(1013.68, PressureUnit.INHG, fr))
        assertEquals("1010", PressureFormat.seaLevelNumber(1010.41, PressureUnit.HPA, fr))
        assertEquals("29,84", PressureFormat.seaLevelNumber(1010.41, PressureUnit.INHG, fr))
        // No thousands separator, whatever the locale.
        assertEquals("1010 hPa", PressureFormat.seaLevel(1010.41, PressureUnit.HPA, Locale.US))
    }

    @Test
    fun `changes are signed with the typographic minus`() {
        assertEquals("−4,4 hPa", PressureFormat.change(-4.4, PressureUnit.HPA, fr))
        assertEquals("−3,3 mmHg", PressureFormat.change(-4.4, PressureUnit.MMHG, fr))
        assertEquals("−0,13 inHg", PressureFormat.change(-4.4, PressureUnit.INHG, fr))
        assertEquals("−3,2 hPa", PressureFormat.change(-3.2, PressureUnit.HPA, fr))
        assertEquals("−2,4 mmHg", PressureFormat.change(-3.2, PressureUnit.MMHG, fr))
        assertEquals("−0,09 inHg", PressureFormat.change(-3.2, PressureUnit.INHG, fr))
        assertEquals("+1,2 hPa", PressureFormat.change(1.2, PressureUnit.HPA, fr))
        assertEquals("+3,4 hPa", PressureFormat.change(3.4, PressureUnit.HPA, fr))
        assertEquals("−0,4 hPa", PressureFormat.change(-0.4, PressureUnit.HPA, fr))
        // A change that rounds to nothing has no sign, either way.
        assertEquals("0,0 hPa", PressureFormat.change(-0.04, PressureUnit.HPA, fr))
        assertEquals("0,0 hPa", PressureFormat.change(0.0, PressureUnit.HPA, fr))
        assertEquals("0,00 inHg", PressureFormat.change(0.1, PressureUnit.INHG, fr))
    }

    @Test
    fun `thresholds are whole or half hectopascals, converted out of hPa`() {
        assertEquals("3 hPa", PressureFormat.threshold(3.0, PressureUnit.HPA, fr))
        assertEquals("3,5 hPa", PressureFormat.threshold(3.5, PressureUnit.HPA, fr))
        assertEquals("2 hPa", PressureFormat.threshold(2.0, PressureUnit.HPA, fr))
        assertEquals("6 hPa", PressureFormat.threshold(6.0, PressureUnit.HPA, fr))
        assertEquals("2,3 mmHg", PressureFormat.threshold(3.0, PressureUnit.MMHG, fr))
        assertEquals("2,6 mmHg", PressureFormat.threshold(3.5, PressureUnit.MMHG, fr))
        assertEquals("0,09 inHg", PressureFormat.threshold(3.0, PressureUnit.INHG, fr))
    }

    @Test
    fun `values read on the curve and labels of its axis`() {
        assertEquals("1011,4 hPa", PressureFormat.curve(1011.4, PressureUnit.HPA, fr))
        assertEquals("758,6 mmHg", PressureFormat.curve(1011.4, PressureUnit.MMHG, fr))
        assertEquals("29,87 inHg", PressureFormat.curve(1011.4, PressureUnit.INHG, fr))
        assertEquals("1016", PressureFormat.axis(1016.0, PressureUnit.HPA, fr))
        assertEquals("762", PressureFormat.axis(762.0, PressureUnit.MMHG, fr))
        assertEquals("29,85", PressureFormat.axis(29.85, PressureUnit.INHG, fr))
        // The pressure read at 2300 m keeps its two decimals, as today.
        assertEquals("572,58 mmHg", PressureFormat.format(763.38, PressureUnit.MMHG, fr))
        assertEquals("22,54 inHg", PressureFormat.format(763.38, PressureUnit.INHG, fr))
    }

    @Test
    fun `magnetic north is the true bearing minus the declination`() {
        // Declination 2° east: a magnetic bearing of 0° is a true bearing of 2°, so true 90° reads 88° magnetic.
        val offset = NorthReferenceMath.offsetDegrees(NorthReference.MAGNETIC, 2.0, 0.0)
        assertEquals(88.0, NorthReferenceMath.relative(90.0, offset), 1e-9)
        assertEquals(358.0, NorthReferenceMath.relative(0.0, offset), 1e-9)
    }

    @Test
    fun `true north changes nothing and grid north uses the convergence`() {
        assertEquals(
            10.0,
            NorthReferenceMath.relative(10.0, NorthReferenceMath.offsetDegrees(NorthReference.TRUE, 5.0, 3.0)),
            1e-9,
        )
        assertEquals(
            7.0,
            NorthReferenceMath.relative(10.0, NorthReferenceMath.offsetDegrees(NorthReference.GRID, 5.0, 3.0)),
            1e-9,
        )
    }

    @Test
    fun `UTM convergence is zero on the central meridian and grows away from it`() {
        // Zone 31 has its central meridian at 3° E.
        assertEquals(0.0, NorthReferenceMath.utmConvergenceDegrees(45.0, 3.0), 1e-9)
        // Grenoble (5.72° E) is 2.72° east of the central meridian: convergence of about +1.93° at 45° N.
        val gamma = NorthReferenceMath.utmConvergenceDegrees(45.19, 5.72)
        assertTrue(gamma in 1.9..2.0, "convergence was $gamma")
        // Longitudes beyond 180° give the same answer as their equivalent.
        assertEquals(gamma, NorthReferenceMath.utmConvergenceDegrees(45.19, 5.72 + 360), 1e-9)
    }
}
