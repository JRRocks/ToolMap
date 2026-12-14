package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams.Operator
import fr.toolmap.core.datalayer.NetworkParams.Use
import kotlin.math.atan2
import kotlin.math.log10
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/** The tabled budget (P41.12.4, spec § 4.3, point 4) against the formulas of [RadioModel]. */
class CoverageBudgetTest {
    private val random = Random(41124)

    @Test
    fun `the tables give log10 and atan2 to a few millionths`() {
        repeat(2_000) {
            val x = 1.0 + random.nextDouble() * 1e6
            assertEquals(log10(x), CoverageBudget.log10(x), 1e-6)
            val y = (random.nextDouble() - 0.5) * 2e4
            val z = (random.nextDouble() - 0.5) * 2e4
            assertEquals(Math.toDegrees(atan2(y, z)), CoverageBudget.atan2Deg(y, z), 1e-5)
        }
        assertEquals(0.0, CoverageBudget.atan2Deg(0.0, 0.0))
        assertEquals(90.0, CoverageBudget.atan2Deg(5.0, 0.0), 1e-9)
    }

    @Test
    fun `the budget of a cell is that of the radio model, to a hundredth of a dB`() {
        val systems =
            listOf(
                Operator.ORANGE to RadioSystem(Technology.LTE, 800, listOf(0, 120, 240)),
                Operator.SFR to RadioSystem(Technology.GSM, 900, emptyList()),
                Operator.FREE to RadioSystem(Technology.NR, 3500, listOf(45)),
            )
        val antennaAlt = 1_230.0
        repeat(200) {
            val east = (random.nextDouble() - 0.5) * 8_000.0
            val north = (random.nextDouble() - 0.5) * 8_000.0
            val ground = 900.0 + random.nextDouble() * 400.0
            val angle = if (random.nextBoolean()) 0.0 else random.nextDouble() * 0.05
            val obstacle = if (angle == 0.0) Double.NaN else random.nextDouble() * 3_000.0 + 50.0
            val best = DoubleArray(CoverageLayers.COUNT) { Double.NEGATIVE_INFINITY }
            CoverageBudget.budgetReference(
                floatArrayOf(ground.toFloat()),
                doubleArrayOf(angle),
                doubleArrayOf(obstacle),
                1,
                east,
                north,
                1.0,
                antennaAlt,
                CoverageBudget.systemsOf(systems).values,
                CoverageBudget.systemsOf(systems).layers,
                CoverageBudget.systemsOf(systems).azimuthStarts,
                CoverageBudget.systemsOf(systems).azimuths,
                CoverageBudget.LOG10,
                CoverageBudget.ATAN,
                best,
            )
            val g = ground.toFloat().toDouble()
            val d = maxOf(kotlin.math.sqrt(east * east + north * north), 1.0)
            val dz = antennaAlt - (g + RadioModel.PHONE_HEIGHT_M)
            val slant = kotlin.math.sqrt(d * d + dz * dz)
            for ((operator, system) in systems) {
                if (d > system.rangeMeters) continue
                val level =
                    RadioModel.levelDbm(
                        system,
                        RadioModel.patternDb(
                            Math.toDegrees(atan2(east, north)),
                            Math.toDegrees(atan2(-dz, d)),
                            system.azimuths,
                        ),
                        RadioModel.pathLossDb(d, slant, system.mhz, antennaAlt - g),
                        RadioHorizon.diffractionDb(angle, obstacle, d, system.mhz),
                    )
                val layer = CoverageLayers.index(operator, Use.CALLS)
                assertEquals(level - system.technology.goodDbm, best[layer], 0.01, "$operator at $east, $north")
            }
        }
    }
}
