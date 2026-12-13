package fr.toolmap.core.avalanche

import fr.toolmap.core.problem.Problems
import fr.toolmap.core.terrain.RiskTable
import fr.toolmap.core.terrain.TerrainMask

/**
 * What a bulletin gives the risk layer (spec P41, § 5.6, point 2): the highest level of the day of each zone
 * (`RISQUE` and `EVOLURISQUE`), split by the altitude (`RISQUE1` above `ALTITUDE`, `RISQUE2` below, unless their
 * `LOC` say « <2200 » and « >2200 ») or by aspect
 * (`LOC1`, `LOC2` : N / S or E / O; the sectors between the two halves take the higher level, out of caution).
 */
object RiskLevels {
    /** The bulletins of the zones 1, 2… of a tile (`null`: no valid bulletin, drawn grey) as a [RiskTable]. */
    fun table(bulletins: List<AvalancheBulletin?>): RiskTable {
        val zones = bulletins.size + 1
        val altitudes = FloatArray(zones) { Float.NaN }
        val levels = ByteArray(zones * RiskTable.PER_ZONE)
        val exposed = IntArray(zones)
        bulletins.forEachIndexed { k, bulletin ->
            val zone = k + 1
            if (bulletin == null) return@forEachIndexed
            val split = of(bulletin)
            altitudes[zone] = split.altitude?.toFloat() ?: Float.NaN
            for (sector in 0 until SECTORS) {
                levels[zone * RiskTable.PER_ZONE + sector] = split.above[sector].toByte()
                levels[zone * RiskTable.PER_ZONE + RiskTable.BELOW + sector] = split.below[sector].toByte()
            }
            // No aspect marked: every slope at the strong opacity (out of caution, rather than all of them pale).
            exposed[zone] =
                if (bulletin.aspects == 0) TerrainMask.ALL_ASPECTS else bulletin.aspects and TerrainMask.ALL_ASPECTS
        }
        return RiskTable(altitudes, levels, exposed)
    }

    /** The level (0 = none given, 1 to 5) of each aspect sector (N, NE … NW) above and below [altitude]. */
    class Split(
        val altitude: Int?,
        val above: IntArray,
        val below: IntArray,
    )

    /** The highest level of the day of [bulletin], above and below its altitude, every aspect; 0 for none given. */
    fun highest(bulletin: AvalancheBulletin): Int {
        val split = of(bulletin)
        return maxOf(split.above.max(), split.below.max())
    }

    fun of(bulletin: AvalancheBulletin): Split {
        val risk = bulletin.risk
        val first = dayHighest(risk.level1, risk.change1)
        val second = dayHighest(risk.level2, risk.change2)
        val altitude = risk.altitude
        if (altitude != null) {
            // RISQUE1 above the altitude (spec § 5.6), unless the zones say otherwise (« <2200 » first, « >2200 » then).
            val firstBelow = risk.zone1.trim().startsWith('<') || risk.zone2.trim().startsWith('>')
            val high = (if (firstBelow) second else first) ?: first ?: second ?: 0
            val low = (if (firstBelow) first else second) ?: first ?: second ?: 0
            return Split(altitude, IntArray(SECTORS) { high }, IntArray(SECTORS) { low })
        }
        if (first == null || second == null) {
            val one = first ?: second ?: 0
            return Split(null, IntArray(SECTORS) { one }, IntArray(SECTORS) { one })
        }
        val half1 = half(risk.zone1)
        val half2 = half(risk.zone2)
        if (half1 == 0 || half2 == 0) {
            Problems.expected("avalanche.risk.loc", IllegalArgumentException("two levels without a known aspect split"))
            val higher = maxOf(first, second)
            return Split(null, IntArray(SECTORS) { higher }, IntArray(SECTORS) { higher })
        }
        val levels =
            IntArray(SECTORS) { sector ->
                val bit = 1 shl sector
                val in1 = half1 and bit != 0
                val in2 = half2 and bit != 0
                when {
                    in1 && !in2 -> first
                    in2 && !in1 -> second
                    else -> maxOf(first, second)
                }
            }
        return Split(null, levels, levels.copyOf())
    }

    /** The highest level of the day: the level, or the level it changes to during the day when higher. */
    private fun dayHighest(
        level: Int?,
        change: Int?,
    ): Int? {
        val l = level?.takeIf { it in 1..MAX_LEVEL }
        val c = change?.takeIf { it in 1..MAX_LEVEL }
        return if (l == null) {
            c
        } else if (c == null) {
            l
        } else {
            maxOf(l, c)
        }
    }

    /** The aspect half a `LOC` names: N = NW, N, NE; S = SE, S, SW; E = NE, E, SE; O (or W) = SW, W, NW; else 0. */
    private fun half(loc: String): Int =
        when (loc.trim().uppercase().firstOrNull()) {
            'N' -> TerrainMask.NW or TerrainMask.N or TerrainMask.NE
            'S' -> TerrainMask.SE or TerrainMask.S or TerrainMask.SW
            'E' -> TerrainMask.NE or TerrainMask.E or TerrainMask.SE
            'O', 'W' -> TerrainMask.SW or TerrainMask.W or TerrainMask.NW
            else -> 0
        }

    private const val SECTORS = 8
    private const val MAX_LEVEL = 5
}
