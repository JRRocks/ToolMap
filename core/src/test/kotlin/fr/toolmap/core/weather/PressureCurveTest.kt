package fr.toolmap.core.weather

import fr.toolmap.core.settings.PressureFormat
import fr.toolmap.core.settings.PressureUnit
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PressureCurveTest {
    private val paris = ZoneId.of("Europe/Paris")

    /** The minute (since 1970 UTC) of a time in Paris. */
    private fun at(
        day: Int,
        hour: Int,
        minute: Int,
    ): Long =
        LocalDateTime
            .of(2026, 12, day, hour, minute)
            .atZone(paris)
            .toEpochSecond() / 60

    /** A point every [step] minutes from [from] to [to], the sea-level pressure by [hpa] (minutes from [from]). */
    private fun series(
        from: Long,
        to: Long,
        step: Long = 10,
        hpa: (Long) -> Double?,
    ): List<PressurePoint> =
        (from..to step step).map { m -> PressurePoint(m, hpa(m - from), 763.38, WeatherState.REST, fromWatch = true) }

    @Test
    fun `the scales of the story of the design`() {
        // 24 h: from 1017,4 down to 1010,41 hPa at 06:30 (preview 06).
        val day = PressureCurves.scale(listOf(1017.4, 1016.2, 1010.41), PressureUnit.HPA, ChartSpan.DAY)
        assertEquals(1008.0, day.min, 1e-9)
        assertEquals(1018.0, day.max, 1e-9)
        assertEquals(listOf(1008.0, 1010.0, 1012.0, 1014.0, 1016.0, 1018.0), day.lines.map { it.value })
        assertTrue(day.lines.all { it.labelled })
        // 3 days: up to 1020,6 hPa on the 6th (preview 09), a label every other line.
        val three = PressureCurves.scale(listOf(1020.6, 1010.41), PressureUnit.HPA, ChartSpan.THREE_DAYS)
        assertEquals(1008.0, three.min, 1e-9)
        assertEquals(1022.0, three.max, 1e-9)
        assertEquals(listOf(1008.0, 1012.0, 1016.0, 1020.0), three.lines.filter { it.labelled }.map { it.value })
        // In millimetres of mercury: 756 to 764 (preview 06, third phone).
        val mmHg =
            PressureCurves.scale(
                listOf(1017.4, 1010.41).map { PressureFormat.value(it, PressureUnit.MMHG) },
                PressureUnit.MMHG,
                ChartSpan.DAY,
            )
        assertEquals(756.0, mmHg.min, 1e-9)
        assertEquals(764.0, mmHg.max, 1e-9)
    }

    @Test
    fun `a steady pressure is shown on 10 hPa at least, around it`() {
        val scale = PressureCurves.scale(listOf(1015.0, 1015.2), PressureUnit.HPA, ChartSpan.DAY)
        assertEquals(1010.0, scale.min, 1e-9)
        assertEquals(1020.0, scale.max, 1e-9)
        val inches =
            PressureCurves.scale(
                listOf(PressureFormat.value(1015.0, PressureUnit.INHG)),
                PressureUnit.INHG,
                ChartSpan.DAY,
            )
        assertTrue(inches.max - inches.min >= PressureFormat.value(10.0, PressureUnit.INHG) - 1e-9)
        // Lines every 0,05 inHg, on round values.
        assertEquals(0.05, inches.lines[1].value - inches.lines[0].value, 1e-9)
        assertEquals(0.0, Math.round(inches.min * 100) - inches.min * 100, 1e-6)
    }

    @Test
    fun `the window ends at the last measure, and a hole cuts the curve`() {
        val end = at(9, 6, 30)
        val before = series(at(8, 6, 0), at(8, 20, 0)) { 1015.0 }
        // Nothing from 20:00 to 21:00: the watch was stopped.
        val after = series(at(8, 21, 0), end) { 1014.0 }
        val curve = assertNotNull(PressureCurves.of(before + after, ChartSpan.DAY, PressureUnit.HPA))
        assertEquals(end, curve.endMinute)
        assertEquals(end - 24 * 60, curve.startMinute)
        assertEquals(2, curve.pieces.size)
        // The points before the window are left out.
        assertTrue(curve.points.all { it.minute >= curve.startMinute })
        assertEquals(at(8, 20, 0), curve.pieces[0].last().minute)
        assertEquals(at(8, 21, 0), curve.pieces[1].first().minute)
    }

    @Test
    fun `a point without sea-level pressure cuts the curve, and none at all draws nothing`() {
        val start = at(9, 0, 0)
        val points = series(start, start + 60) { m -> if (m == 30L) null else 1012.0 }
        val curve = assertNotNull(PressureCurves.of(points, ChartSpan.DAY, PressureUnit.HPA))
        assertEquals(2, curve.pieces.size)
        assertNull(PressureCurves.of(series(start, start + 60) { null }, ChartSpan.DAY, PressureUnit.HPA))
        assertNull(PressureCurves.of(emptyList(), ChartSpan.DAY, PressureUnit.HPA))
    }

    @Test
    fun `the value under the finger is that of the nearest point`() {
        val start = at(9, 0, 0)
        val points = series(start, start + 60) { m -> 1010.0 + m / 10.0 }
        val curve = assertNotNull(PressureCurves.of(points, ChartSpan.DAY, PressureUnit.HPA))
        assertEquals(start + 30, curve.nearest(start + 33)?.minute)
        assertEquals(start + 40, curve.nearest(start + 36)?.minute)
        assertEquals(start, curve.nearest(start - 500)?.minute)
        assertEquals(start + 60, curve.nearest(start + 500)?.minute)
    }

    @Test
    fun `marks every 6 hours over 24 h, and the days over 3 days`() {
        val end = at(9, 6, 30)
        val day = PressureCurves.timeMarks(end - 24 * 60, end, ChartSpan.DAY, paris)
        assertEquals(listOf("09:00", "15:00", "21:00", "03:00"), day.map { it.label })
        assertEquals(at(8, 9, 0), day.first().minute)
        assertEquals("06:30", PressureCurves.time(end, paris))
        val three = PressureCurves.timeMarks(end - 72 * 60, end, ChartSpan.THREE_DAYS, paris)
        assertEquals(listOf("6 déc.", "7 déc.", "8 déc.", "9 déc."), three.map { it.label })
        assertEquals(listOf(end - 72 * 60, at(7, 0, 0), at(8, 0, 0), at(9, 0, 0)), three.map { it.minute })
    }

    @Test
    fun `the marks follow the local time through a change of hour`() {
        // The night of 25 October 2026: 03:00 summer time becomes 02:00 winter time in Paris.
        val end =
            LocalDateTime
                .of(2026, 10, 25, 12, 0)
                .atZone(paris)
                .toEpochSecond() / 60
        val marks = PressureCurves.timeMarks(end - 24 * 60, end, ChartSpan.DAY, paris)
        assertEquals(listOf("15:00", "21:00", "03:00", "09:00"), marks.map { it.label })
    }

    @Test
    fun `the time of a measure says its day when it is not that of the reference`() {
        assertEquals("06:30", PressureCurves.stamp(at(9, 6, 30), at(9, 23, 59), paris))
        assertEquals("8 déc. 21:10", PressureCurves.stamp(at(8, 21, 10), at(9, 6, 30), paris))
        assertEquals("05:30", PressureCurves.time(at(9, 5, 30), paris))
    }
}
