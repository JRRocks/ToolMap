package fr.toolmap.core.relief

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HorizonBandTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val lat = 45.9237
    private val lon = 6.8694

    /** A horizon with a ridge of [ridgeDeg] in the south-east and a low west. */
    private fun horizon(ridgeDeg: Double): Horizon {
        val n = 720
        val angles =
            DoubleArray(n) { i ->
                val az = i * 0.5
                if (az in 100.0..175.0) ridgeDeg else 4.0
            }
        return Horizon(
            0.5,
            angles,
            DoubleArray(n) { 5000.0 },
            DoubleArray(n) { 3000.0 },
            BooleanArray(n) { true },
            DoubleArray(n) { 60_000.0 },
            1041.0,
            1042.7,
            60_000.0,
        )
    }

    private fun band(
        date: LocalDate,
        h: Horizon,
    ): HorizonBand {
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        return HorizonBand.layout(
            h,
            lat,
            lon,
            start,
            start + 86_400_000L,
            700f,
            260f,
            2.625f,
            lit = { TerrainSun.isLit(h, lat, lon, it) },
            hourOf = { t ->
                Instant.ofEpochMilli(t).atZone(zone).let { it.hour + it.minute / 60.0 + it.second / 3600.0 }
            },
            textSize = { s -> s.length * 14f to 30f },
        )
    }

    @Test
    fun winterBandCoversTheMinimumAndThirtyDegrees() {
        val b = band(LocalDate.of(2026, 12, 8), horizon(22.0))
        assertTrue(b.fromAzimuthDeg <= 95.0 && b.toAzimuthDeg >= 265.0)
        assertTrue(b.topDeg >= 30.0)
        assertEquals(listOf("SE", "S", "SW"), b.directions.map { it.text })
        // The ridge hides the morning: a hidden piece first, then a lit one.
        assertTrue(!b.strokes.first().lit)
        assertTrue(b.strokes.any { it.lit })
        assertTrue(b.marks.map { it.hour }.containsAll(listOf(10, 12, 14)))
    }

    @Test
    fun summerBandWidensToTheDay() {
        val b = band(LocalDate.of(2026, 6, 21), horizon(10.0))
        // Sunrise in the north-east, sunset in the north-west, 10° more on each side.
        assertTrue(b.fromAzimuthDeg < 60.0 && b.toAzimuthDeg > 300.0)
        assertTrue(b.topDeg > 67.0)
        assertTrue(b.directions.map { it.text }.containsAll(listOf("E", "S", "W")))
    }

    @Test
    fun hourLabelsKeepClearOfThePathAndTheMarks() {
        for (date in listOf(LocalDate.of(2026, 12, 8), LocalDate.of(2026, 6, 21), LocalDate.of(2026, 3, 20))) {
            val b = band(date, horizon(18.0))
            val solid = b.strokes.filter { it.lit }.flatMap { it.points }
            val dotted = b.strokes.filter { !it.lit }.flatMap { it.points }
            val boxes = ArrayList<FloatArray>()
            for (m in b.marks) {
                val l = m.label ?: continue
                val box = floatArrayOf(l.x, l.y, l.x + "${m.hour} h".length * 14f, l.y + 30f)
                assertTrue(HorizonBand.clear(box, solid, 3.5f * 2.625f), "label ${m.hour} h on $date over the line")
                assertTrue(HorizonBand.clear(box, dotted, 2.5f * 2.625f), "label ${m.hour} h on $date over the dots")
                assertTrue(HorizonBand.clear(box, b.marks.map { it.at }, 4.5f * 2.625f))
                assertTrue(box[0] >= 0f && box[2] <= 700f && box[1] >= 0f && box[3] <= 260f)
                for (o in boxes) {
                    assertTrue(max(o[0], box[0]) >= min(o[2], box[2]) || max(o[1], box[1]) >= min(o[3], box[3]))
                }
                boxes += box
                // Clear of the scale labels, with room on the sides (second essai: « 8 h » 8 px from « 30° »).
                for (t in b.lineLabels) {
                    val line = floatArrayOf(t.at.x, t.at.y, t.at.x + t.text.length * 14f, t.at.y + 30f)
                    val side = 12f * 2.625f
                    val apart =
                        box[0] >= line[2] + side - 0.01f || box[2] <= line[0] - side + 0.01f ||
                            box[1] >= line[3] || box[3] <= line[1]
                    assertTrue(apart, "label ${m.hour} h on $date against ${t.text}")
                }
            }
            // A label written light is over the relief all along (fifth essai: « 40° » astride a ridge).
            for (t in b.lineLabels.filter { it.overGround } +
                b.marks.mapNotNull { m ->
                    m.label?.takeIf { m.overGround }?.let { BandText("${m.hour} h", it, true) }
                }) {
                val w = t.text.length * 14f
                for (x in listOf(t.at.x, t.at.x + w / 2, t.at.x + w)) {
                    val i =
                        b.horizon.indices.filter { b.horizon[it].y < 259f }.minBy {
                            kotlin.math.abs(b.horizon[it].x - x)
                        }
                    assertTrue(
                        t.at.y >= b.horizon[i].y - 3f,
                        "${t.text} on $date light but not over the relief at x=$x",
                    )
                }
            }
            // Every line inside the band keeps its label (third essai, summer: 40° to 10° gone).
            assertTrue(
                b.lineLabels.size >= b.lines.size - 1,
                "labels of the lines on $date: " + b.lineLabels.map { it.text },
            )
            assertTrue(
                b.marks.count { it.label != null } >= b.marks.size - 1,
                "most hours written on $date: " + b.marks.map { "${it.hour}:${it.at}:${it.label}" } +
                    b.lineLabels.map { it.text },
            )
        }
    }
}
