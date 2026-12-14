package fr.toolmap.core.network

import fr.toolmap.core.compute.Compute
import fr.toolmap.core.datalayer.NetworkParams
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * The per-cell loop of the scan of the « Calculé » mode (P41.12.4, spec § 4.3, point 4): the budget of [RadioModel]
 * for each cell of a grid and each system of a site, with only +, −, ×, ÷, √ and readings of tables computed here
 * once ([LOG10] and [ATAN]), so that the native engine (ADR-119) gives the same levels to the bit. The constants of
 * each system are computed by Kotlin ([systemsOf]). [budgetReference] is the reference; [budget] goes through the
 * engine when it is there.
 */
object CoverageBudget {
    /** Values per system in the array of [systemsOf]. */
    const val STRIDE = 6

    /** Layers per system in the array of [systemsOf]: own calls, own Internet, all calls, all Internet (−1: none). */
    const val LAYERS = 4

    private const val TABLE = 4096
    private const val LOG10_2 = 0.30102999566398120
    private const val BODY_LOSS_DB = RadioModel.BODY_LOSS_DB
    private const val PHONE_M = RadioModel.PHONE_HEIGHT_M

    /** log10(1 + i / 4096), i = 0 … 4096. */
    val LOG10 = DoubleArray(TABLE + 1) { StrictMath.log10(1.0 + it.toDouble() / TABLE) }

    /** atan(i / 4096) in degrees, i = 0 … 4096. */
    val ATAN = DoubleArray(TABLE + 1) { Math.toDegrees(StrictMath.atan(it.toDouble() / TABLE)) }

    /** log10 of a positive normal [x]: exponent, then the mantissa between two entries of [log10]. */
    fun log10(
        x: Double,
        log10: DoubleArray = LOG10,
    ): Double {
        val bits = x.toRawBits()
        val e = ((bits ushr 52) and 0x7FF).toInt() - 1023
        val m = Double.fromBits((bits and 0x000F_FFFF_FFFF_FFFFL) or 0x3FF0_0000_0000_0000L)
        val t = (m - 1.0) * TABLE
        val i = t.toInt()
        val f = t - i
        return e * LOG10_2 + (log10[i] + (log10[i + 1] - log10[i]) * f)
    }

    /** The angle of ([x], [y]) from the x axis, degrees in −180 … 180, from [atan]; 0 at the origin. */
    fun atan2Deg(
        y: Double,
        x: Double,
        atan: DoubleArray = ATAN,
    ): Double {
        val ax = abs(x)
        val ay = abs(y)
        if (ax == 0.0 && ay == 0.0) return 0.0
        var a =
            if (ay <= ax) {
                lerp(atan, ay / ax)
            } else {
                90.0 - lerp(atan, ax / ay)
            }
        if (x < 0.0) a = 180.0 - a
        if (y < 0.0) a = -a
        return a
    }

    private fun lerp(
        table: DoubleArray,
        r: Double,
    ): Double {
        val t = r * TABLE
        val i = t.toInt()
        if (i >= TABLE) return table[TABLE]
        val f = t - i
        return table[i] + (table[i + 1] - table[i]) * f
    }

    /** The systems of a site for [budget]: constants ([STRIDE] per system), layers ([LAYERS]), azimuths. */
    class Systems(
        val values: DoubleArray,
        val layers: IntArray,
        /** Start of the azimuths of each system in [azimuths], and the end of the last one. */
        val azimuthStarts: IntArray,
        val azimuths: DoubleArray,
    ) {
        val count: Int get() = layers.size / LAYERS
    }

    fun systemsOf(list: List<Pair<NetworkParams.Operator, RadioSystem>>): Systems {
        val values = DoubleArray(list.size * STRIDE)
        val layers = IntArray(list.size * LAYERS)
        val starts = IntArray(list.size + 1)
        val azimuths = ArrayList<Double>()
        list.forEachIndexed { s, (operator, system) ->
            val mhz = system.mhz.toDouble()
            val lf = StrictMath.log10(mhz)
            val mobile = (1.1 * lf - 0.7) * PHONE_M - (1.56 * lf - 0.8)
            val base = if (system.mhz <= 1500) 69.55 + 26.16 * lf else 46.3 + 33.9 * lf
            val o = s * STRIDE
            values[o] = system.technology.eirpDbm - BODY_LOSS_DB
            values[o + 1] = system.technology.goodDbm
            values[o + 2] = system.rangeMeters
            // Free space: 32.44 + 20 log10(km) + 20 log10(MHz), the slant in metres.
            values[o + 3] = 32.44 - 60.0 + 20.0 * lf
            // Hata over open ground, all but the terms of the antenna height and the distance.
            values[o + 4] = base - mobile - 4.78 * lf * lf + 18.33 * lf - 40.94
            values[o + 5] = 299.792458 / mhz
            val l = s * LAYERS
            layers[l] = CoverageLayers.index(operator, NetworkParams.Use.CALLS)
            layers[l + 1] =
                if (system.technology.carriesData) CoverageLayers.index(operator, NetworkParams.Use.INTERNET) else -1
            layers[l + 2] = CoverageLayers.index(NetworkParams.Operator.ALL, NetworkParams.Use.CALLS)
            layers[l + 3] =
                if (system.technology.carriesData) {
                    CoverageLayers.index(NetworkParams.Operator.ALL, NetworkParams.Use.INTERNET)
                } else {
                    -1
                }
            starts[s] = azimuths.size
            system.azimuths.forEach { azimuths += it.toDouble() }
        }
        starts[list.size] = azimuths.size
        return Systems(values, layers, starts, azimuths.toDoubleArray())
    }

    /** [budgetReference], by the native engine when it is there. */
    fun budget(
        grounds: FloatArray,
        angles: DoubleArray,
        obstacles: DoubleArray,
        size: Int,
        east0: Double,
        north0: Double,
        pixelM: Double,
        antennaAlt: Double,
        systems: Systems,
        best: DoubleArray,
    ) {
        val accelerator = Compute.accelerator
        if (accelerator != null &&
            accelerator.coverageBudget(
                grounds,
                angles,
                obstacles,
                size,
                east0,
                north0,
                pixelM,
                antennaAlt,
                systems.values,
                systems.layers,
                systems.azimuthStarts,
                systems.azimuths,
                LOG10,
                ATAN,
                best,
            )
        ) {
            return
        }
        budgetReference(
            grounds,
            angles,
            obstacles,
            size,
            east0,
            north0,
            pixelM,
            antennaAlt,
            systems.values,
            systems.layers,
            systems.azimuthStarts,
            systems.azimuths,
            LOG10,
            ATAN,
            best,
        )
    }

    /**
     * For each cell (i, j) of a [size] × [size] grid at (east, north) = ([east0] + j × [pixelM], [north0] − i ×
     * [pixelM]) from the antenna at [antennaAlt], ground [grounds], under the horizon by [angles] with its obstacle at
     * [obstacles] ([RadioHorizon.shadowsReference]; NaN angle: left out), and each system: the gap to « bon » of the
     * level, kept in [best] (layer × size² + cell) when higher.
     */
    fun budgetReference(
        grounds: FloatArray,
        angles: DoubleArray,
        obstacles: DoubleArray,
        size: Int,
        east0: Double,
        north0: Double,
        pixelM: Double,
        antennaAlt: Double,
        values: DoubleArray,
        layers: IntArray,
        azimuthStarts: IntArray,
        azimuths: DoubleArray,
        log10: DoubleArray,
        atan: DoubleArray,
        best: DoubleArray,
    ) {
        val n = size * size
        val count = layers.size / LAYERS
        for (i in 0 until size) {
            val north = north0 - i * pixelM
            for (j in 0 until size) {
                val k = i * size + j
                val angle = angles[k]
                if (angle.isNaN()) continue
                val east = east0 + j * pixelM
                val ground = grounds[k].toDouble()
                var d = sqrt(east * east + north * north)
                if (d < 1.0) d = 1.0
                val dz = antennaAlt - (ground + PHONE_M)
                val slant = sqrt(d * d + dz * dz)
                val bearing = atan2Deg(east, north, atan)
                val elevation = atan2Deg(-dz, d, atan)
                var height = antennaAlt - ground
                if (height < 30.0) height = 30.0
                if (height > 300.0) height = 300.0
                val lh = log10(height, log10)
                val km = d / 1000.0
                val ld = log10(if (km > 1.0) km else 1.0, log10)
                val ls = log10(slant, log10)
                val e = (elevation + 3.0) / 10.0
                var vertical = 12.0 * e * e
                if (vertical > 25.0) vertical = 25.0
                val obstacle = obstacles[k]
                for (s in 0 until count) {
                    val o = s * STRIDE
                    if (d > values[o + 2]) continue
                    var horizontal = 0.0
                    val from = azimuthStarts[s]
                    val to = azimuthStarts[s + 1]
                    if (to > from) {
                        horizontal = Double.NEGATIVE_INFINITY
                        for (a in from until to) {
                            val off = abs(((bearing - azimuths[a] + 180.0) % 360.0 + 360.0) % 360.0 - 180.0)
                            val q = off / 65.0
                            var loss = 12.0 * q * q
                            if (loss > 25.0) loss = 25.0
                            if (-loss > horizontal) horizontal = -loss
                        }
                    }
                    var pattern = -(horizontal - vertical)
                    if (pattern > 25.0) pattern = 25.0
                    pattern = -pattern
                    val free = values[o + 3] + 20.0 * ls
                    val hata = values[o + 4] - 13.82 * lh + (44.9 - 6.55 * lh) * ld
                    val path = if (free > hata) free else hata
                    var diffraction = 0.0
                    if (angle > 0.0 && !obstacle.isNaN()) {
                        val d1 = if (obstacle > 1.0) obstacle else 1.0
                        val rest = d - obstacle
                        val d2 = if (rest > 1.0) rest else 1.0
                        val v = angle * obstacle * sqrt(2.0 * d / (d1 * d2)) / sqrt(values[o + 5])
                        if (v > -0.78) {
                            val w = v - 0.1
                            diffraction = 6.9 + 20.0 * log10(sqrt(w * w + 1.0) + w, log10)
                        }
                    }
                    val gap = values[o] + pattern - path - diffraction - values[o + 1]
                    for (l in 0 until LAYERS) {
                        val layer = layers[s * LAYERS + l]
                        if (layer < 0) continue
                        val at = layer * n + k
                        if (gap > best[at]) best[at] = gap
                    }
                }
            }
        }
    }
}
