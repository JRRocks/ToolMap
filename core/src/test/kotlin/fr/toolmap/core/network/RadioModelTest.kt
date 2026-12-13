package fr.toolmap.core.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The radio budget of the « Calculé » mode (P41.12.4, spec § 4.2): textbook cases. */
class RadioModelTest {
    @Test
    fun `the systems of the ANFR file`() {
        assertEquals(RadioSystem(Technology.LTE, 800, listOf(90)), RadioModel.system("LTE 800", listOf(90)))
        assertEquals(Technology.NR, RadioModel.system("5G NR 3500", emptyList())!!.technology)
        assertEquals(Technology.NR, RadioModel.system("NR 700", emptyList())!!.technology)
        assertEquals(Technology.UMTS, RadioModel.system("UMTS 2100", emptyList())!!.technology)
        assertEquals(1800, RadioModel.system("GSM 1800", emptyList())!!.mhz)
        assertNull(RadioModel.system("FM", emptyList()))
        assertNull(RadioModel.system("LTE", emptyList()))
        assertEquals(30_000.0, RadioModel.system("LTE 800", emptyList())!!.rangeMeters)
        assertEquals(5_000.0, RadioModel.system("5G NR 3500", emptyList())!!.rangeMeters)
        assertEquals(15_000.0, RadioModel.rangeMeters(2100))
        assertEquals(10_000.0, RadioModel.rangeMeters(2600))
        assertEquals(20_000.0, RadioModel.rangeMeters(1800))
    }

    @Test
    fun `free space at 1 km and 900 MHz`() {
        assertEquals(91.525, RadioModel.freeSpaceDb(1000.0, 900), 0.01)
        // Twice as far: 6 dB more.
        assertEquals(6.02, RadioModel.freeSpaceDb(2000.0, 900) - RadioModel.freeSpaceDb(1000.0, 900), 0.01)
    }

    @Test
    fun `Hata, published values`() {
        // Urban Hata at 900 MHz, base 30 m, mobile 1.5 m, 1 km: 126.4 dB; the open-area correction takes 28.5 dB off.
        assertEquals(97.9, RadioModel.hataOpenDb(1000.0, 900, 30.0), 0.05)
        // 10 km: + (44.9 − 6.55 log 30) = 35.2 dB.
        assertEquals(97.9 + 35.22, RadioModel.hataOpenDb(10_000.0, 900, 30.0), 0.05)
        // Under 1 km, taken at 1 km; antenna height kept to 30–300 m.
        assertEquals(RadioModel.hataOpenDb(1000.0, 900, 30.0), RadioModel.hataOpenDb(200.0, 900, 5.0))
        // COST-231 above 1 500 MHz: 46.3 + 33.9 log f, same corrections.
        val lf = kotlin.math.log10(1800.0)
        val cost = 46.3 + 33.9 * lf - 13.82 * kotlin.math.log10(30.0) - ((1.1 * lf - 0.7) * 1.5 - (1.56 * lf - 0.8))
        assertEquals(cost - 4.78 * lf * lf + 18.33 * lf - 40.94, RadioModel.hataOpenDb(1000.0, 1800, 30.0), 1e-9)
        // The budget takes the larger loss: free space very near, Hata farther.
        assertEquals(RadioModel.freeSpaceDb(1000.0, 900), RadioModel.pathLossDb(1000.0, 1000.0, 900, 300.0))
    }

    @Test
    fun `knife edge, values of ITU-R P526`() {
        assertEquals(0.0, RadioModel.knifeEdgeDb(-1.0))
        assertEquals(6.03, RadioModel.knifeEdgeDb(0.0), 0.01)
        assertEquals(13.93, RadioModel.knifeEdgeDb(1.0), 0.01)
        assertEquals(22.42, RadioModel.knifeEdgeDb(3.0), 0.01)
        // An obstacle halfway on 10 km hiding by 50 m, at 900 MHz: v ≈ 2.45.
        assertEquals(2.450, RadioModel.knifeEdgeV(50.0, 5000.0, 10_000.0, 900), 0.001)
    }

    @Test
    fun `the sector pattern`() {
        // In the axis of a sector, tilted 3° down: 0 dB at −3° of elevation.
        assertEquals(0.0, RadioModel.patternDb(200.0, -3.0, listOf(200, 320)), 1e-9)
        // 32.5° off the axis: −3 dB.
        assertEquals(-3.0, RadioModel.patternDb(232.5, -3.0, listOf(200)), 1e-9)
        // Behind: the floor, −25 dB, even with the vertical loss.
        assertEquals(-25.0, RadioModel.patternDb(20.0, 30.0, listOf(200)), 1e-9)
        // The best sector; the bearing wraps around north.
        assertEquals(0.0, RadioModel.patternDb(355.0, -3.0, listOf(200, 355)), 1e-9)
        assertEquals(
            RadioModel.patternDb(10.0, -3.0, listOf(350)),
            RadioModel.patternDb(330.0, -3.0, listOf(350)),
            1e-9,
        )
        // No azimuth: omnidirectional.
        assertEquals(0.0, RadioModel.patternDb(123.0, -3.0, emptyList()), 1e-9)
    }

    @Test
    fun `levels and classes`() {
        val lte = RadioSystem(Technology.LTE, 800, emptyList())
        // 32 dBm + 0 − 120 − 0 − 4 = −92 dBm: « bon » for 4G (−100).
        val level = RadioModel.levelDbm(lte, 0.0, 120.0, 0.0)
        assertEquals(-92.0, level)
        assertEquals(CoverageClass.GOOD, RadioModel.coverageClass(level, Technology.LTE))
        assertEquals(CoverageClass.FAIR, RadioModel.coverageClass(-105.0, Technology.LTE))
        assertEquals(CoverageClass.WEAK, RadioModel.coverageClass(-115.0, Technology.NR))
        assertEquals(CoverageClass.NONE, RadioModel.coverageClass(-121.0, Technology.LTE))
        assertEquals(CoverageClass.GOOD, RadioModel.coverageClass(-85.0, Technology.GSM))
        assertEquals(CoverageClass.NONE, RadioModel.coverageClass(-111.0, Technology.UMTS))
    }
}
