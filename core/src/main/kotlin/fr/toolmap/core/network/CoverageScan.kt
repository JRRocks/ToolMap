package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.relief.DistanceBands
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefMath
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * The levels of the « Calculé » mode over one computation tile (P41.12.4, spec § 4.4): [SIZE] × [SIZE] cells of the
 * zoom [CoverageScan.ZOOM] tile ([x], [y]), one byte per cell for each of the [CoverageLayers.COUNT] layers
 * ([CoverageScan.encode]: 0 when no antenna reaches the cell).
 */
class CoverageTile(
    val x: Int,
    val y: Int,
    val size: Int,
    val levels: Array<ByteArray>,
) {
    /** The gap to « bon » of [layer] at cell ([i], [j]) (dB), `null` when no antenna reaches it. */
    fun gap(
        layer: Int,
        i: Int,
        j: Int,
    ): Double? = CoverageScan.decode(levels[layer][i * size + j])
}

/** The ten layers of the network (spec § 4.1): the four operators and « Tous les réseaux », each for calls and Internet. */
object CoverageLayers {
    const val COUNT = 10

    fun index(
        operator: NetworkParams.Operator,
        use: NetworkParams.Use,
    ): Int = operator.ordinal * 2 + use.ordinal
}

/**
 * The scan of the « Calculé » mode (P41.12.4, spec § 4.2 to § 4.4), Kotlin reference: for each site of the ANFR that
 * reaches the tile, the horizon of its antenna on the brick of the view ([RadioHorizon]), then for each of its systems
 * and each cell the budget of [RadioModel]; each layer keeps the best **gap to « bon »** of its technologies (a 2G and
 * a 4G compare by it, not by their dBm), stored as the 4G level it stands for: the class is decided at the drawing, so
 * changing the thresholds computes nothing again.
 */
object CoverageScan {
    const val ZOOM = 12
    const val SIZE = 256

    /** Levels are kept by steps of 2 dB (spec § 4.4: the error of the model is 6 to 10 dB). */
    const val STEP_DB = 2

    /** A stored byte is `gap + GOOD_LTE + 160` (dBm + 160 of the 4G level the gap stands for), 0 for none. */
    private const val OFFSET = 160.0
    private val GOOD = Technology.LTE.goodDbm

    fun encode(gapDb: Double): Byte {
        val u = (gapDb + GOOD + OFFSET) / STEP_DB
        return (u.roundToInt() * STEP_DB).coerceIn(STEP_DB, 254).toByte()
    }

    fun decode(value: Byte): Double? {
        val u = value.toInt() and 0xFF
        return if (u == 0) null else u - OFFSET - GOOD
    }

    /**
     * The levels of the tile ([x], [y]) of [ZOOM] from [sites], on [relief]; only the first [size] × [size] cells
     * from its north-west corner (the whole tile by default). An operator whose antennas start after [today] is left
     * out (spec § 4.2: the antennas in service).
     */
    fun scan(
        relief: ReliefGrid,
        sites: List<AntennaSite>,
        x: Int,
        y: Int,
        today: LocalDate,
        size: Int = SIZE,
        bands: DistanceBands = DistanceBands.VIEW,
    ): CoverageTile {
        val n = size * size
        val best = Array(CoverageLayers.COUNT) { DoubleArray(n) { Double.NEGATIVE_INFINITY } }
        val grounds = FloatArray(n)
        for (i in 0 until size) {
            for (j in 0 until size) {
                grounds[i * size + j] = relief.pixel(ZOOM, x.toLong() * SIZE + j, y.toLong() * SIZE + i)
            }
        }
        val angles = DoubleArray(n)
        val obstacles = DoubleArray(n)
        for (site in sites) {
            val systems = systemsOf(site, today)
            if (systems.isEmpty()) continue
            val range = systems.maxOf { it.second.rangeMeters }
            val mpp = ReliefMath.metresPerPixel(site.lat, ZOOM)
            val px0 = ReliefMath.pixelX(site.lon, ZOOM)
            val py0 = ReliefMath.pixelY(site.lat, ZOOM)
            val east0 = (x.toDouble() * SIZE + 0.5 - px0) * mpp
            val north0 = -(y.toDouble() * SIZE + 0.5 - py0) * mpp
            val east1 = east0 + (size - 1) * mpp
            val north1 = north0 - (size - 1) * mpp
            val nearE =
                if (0.0 < east0) {
                    east0
                } else if (0.0 > east1) {
                    east1
                } else {
                    0.0
                }
            val nearN =
                if (0.0 > north0) {
                    north0
                } else if (0.0 < north1) {
                    north1
                } else {
                    0.0
                }
            if (sqrt(nearE * nearE + nearN * nearN) > range) continue
            val farE = max(abs(east0), abs(east1))
            val farN = max(abs(north0), abs(north1))
            val radius = min(range, sqrt(farE * farE + farN * farN) + mpp)
            val antennaM = site.heightMeters ?: RadioModel.DEFAULT_SUPPORT_HEIGHT_M
            val horizon = RadioHorizon.of(relief, site.lat, site.lon, antennaM, radius, bands)
            val antennaAlt = horizon.eyeAltitudeM
            if (antennaAlt.isNaN()) continue
            RadioHorizon.shadowsReference(horizon, grounds, size, east0, north0, mpp, angles, obstacles)
            for (i in 0 until size) {
                val north = north0 - i * mpp
                for (j in 0 until size) {
                    val k = i * size + j
                    val angle = angles[k]
                    if (angle.isNaN()) continue
                    val east = east0 + j * mpp
                    val ground = grounds[k].toDouble()
                    val d = max(sqrt(east * east + north * north), 1.0)
                    val dz = antennaAlt - (ground + RadioModel.PHONE_HEIGHT_M)
                    val slant = sqrt(d * d + dz * dz)
                    val bearing = Math.toDegrees(atan2(east, north))
                    val elevation = Math.toDegrees(atan2(-dz, d))
                    for ((operator, system) in systems) {
                        if (d > system.rangeMeters) continue
                        val level =
                            RadioModel.levelDbm(
                                system,
                                RadioModel.patternDb(bearing, elevation, system.azimuths),
                                RadioModel.pathLossDb(d, slant, system.mhz, antennaAlt - ground),
                                RadioHorizon.diffractionDb(angle, obstacles[k], d, system.mhz),
                            )
                        val gap = level - system.technology.goodDbm
                        keep(best, operator, NetworkParams.Use.CALLS, k, gap)
                        if (system.technology.carriesData) keep(best, operator, NetworkParams.Use.INTERNET, k, gap)
                    }
                }
            }
        }
        val levels =
            Array(CoverageLayers.COUNT) { layer ->
                ByteArray(n) { k -> best[layer][k].let { if (it == Double.NEGATIVE_INFINITY) 0 else encode(it) } }
            }
        return CoverageTile(x, y, size, levels)
    }

    private fun keep(
        best: Array<DoubleArray>,
        operator: NetworkParams.Operator,
        use: NetworkParams.Use,
        k: Int,
        gap: Double,
    ) {
        val own = best[CoverageLayers.index(operator, use)]
        if (gap > own[k]) own[k] = gap
        val all = best[CoverageLayers.index(NetworkParams.Operator.ALL, use)]
        if (gap > all[k]) all[k] = gap
    }

    /** The systems of [site] drawn by the network layer, with their operator. */
    fun systemsOf(
        site: AntennaSite,
        today: LocalDate,
    ): List<Pair<NetworkParams.Operator, RadioSystem>> =
        site.operators
            .filter { it.operator != NetworkParams.Operator.ALL && (it.since == null || !it.since.isAfter(today)) }
            .flatMap { op ->
                op.systems.mapNotNull { s ->
                    RadioModel.system(s.label, s.azimuths)?.let {
                        op.operator to
                            it
                    }
                }
            }
}
