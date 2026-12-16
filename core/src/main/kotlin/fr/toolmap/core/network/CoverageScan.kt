package fr.toolmap.core.network

import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.relief.DistanceBands
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefMath
import fr.toolmap.core.relief.Sector
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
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

    /** The relief of the scan (spec § 4.4): zoom 12 near the antenna and in the zone, zoom 11 beyond 6 km. */
    val BANDS = DistanceBands(doubleArrayOf(6_000.0, 30_000.0), intArrayOf(ZOOM, ZOOM - 1))

    /** The farthest an antenna is taken from (the range of 700 to 900 MHz, spec § 4.2). */
    const val MARGIN_M = 30_000.0

    /** The computation tiles ([ZOOM]) that cover [box]: x then y ranges. */
    fun tilesOf(box: LonLatBox): Pair<IntRange, IntRange> {
        val x0 = floor(ReliefMath.pixelX(box.west, ZOOM) / SIZE).toInt()
        val x1 = floor(ReliefMath.pixelX(box.east, ZOOM) / SIZE).toInt()
        val y0 = floor(ReliefMath.pixelY(box.north, ZOOM) / SIZE).toInt()
        val y1 = floor(ReliefMath.pixelY(box.south, ZOOM) / SIZE).toInt()
        return x0..x1 to y0..y1
    }

    /** Where the antennas that can reach [box] stand: [box] and [MARGIN_M] around it. */
    fun sitesBox(box: LonLatBox): LonLatBox {
        val dLat = MARGIN_M / METERS_PER_DEGREE
        val dLon = dLat / cos(Math.toRadians(max(abs(box.south), abs(box.north)).coerceAtMost(85.0)))
        return LonLatBox(box.west - dLon, box.south - dLat, box.east + dLon, box.north + dLat)
    }

    private const val METERS_PER_DEGREE = 111_320.0

    /**
     * The elevation tiles a computation of [box] asks (spec § 4.4, « Poids d'une zone »): those of [ZOOM] over [box],
     * and those of the zoom below over [sitesBox], the 30 km where the antennas stand (37 for a screen of 1 km at
     * Chamonix: 1 and 36).
     */
    fun reliefTiles(box: LonLatBox): Int {
        val (xs, ys) = tilesOf(box)
        val around = sitesBox(box)
        val z = ZOOM - 1
        val x0 = floor(ReliefMath.pixelX(around.west, z) / SIZE).toInt()
        val x1 = floor(ReliefMath.pixelX(around.east, z) / SIZE).toInt()
        val y0 = floor(ReliefMath.pixelY(around.north, z) / SIZE).toInt()
        val y1 = floor(ReliefMath.pixelY(around.south, z) / SIZE).toInt()
        return xs.count() * ys.count() + (x1 - x0 + 1) * (y1 - y0 + 1)
    }

    /** The bytes of a Terrarium tile of the mountains, on average (spec § 4.4: 37 tiles, 5,3 Mo). */
    const val RELIEF_TILE_BYTES = 143_000L

    /** The bytes of a full computed tile, per layer, compressed at the step of 2 dB (spec § 4.4: 13 Ko). */
    const val LEVEL_TILE_BYTES = 13_000L

    /**
     * The bytes of levels a computation of [box] keeps: its cells at zoom 12, the ten layers (spec § 4.4: ≈ 3 Ko for
     * the 37 × 41 cells of the frame of aperçu 10).
     */
    fun levelBytes(box: LonLatBox): Long {
        val w = ReliefMath.pixelX(box.east, ZOOM) - ReliefMath.pixelX(box.west, ZOOM)
        val h = ReliefMath.pixelY(box.south, ZOOM) - ReliefMath.pixelY(box.north, ZOOM)
        val cells = (ceil(w) * ceil(h)).coerceAtLeast(1.0)
        return (cells * CoverageLayers.COUNT * LEVEL_TILE_BYTES / (SIZE * SIZE)).toLong()
    }

    fun encode(gapDb: Double): Byte {
        val u = (gapDb + GOOD + OFFSET) / STEP_DB
        return (u.roundToInt() * STEP_DB).coerceIn(STEP_DB, 254).toByte()
    }

    fun decode(value: Byte): Double? {
        val u = value.toInt() and 0xFF
        return if (u == 0) null else u - OFFSET - GOOD
    }

    /**
     * The directions, seen from the antenna (at 0, 0), of the box [eastMin]..[eastMax] × [northMin]..[northMax] that
     * does not hold it: the arc between its corners, less than 180°.
     */
    fun sectorOf(
        eastMin: Double,
        eastMax: Double,
        northMin: Double,
        northMax: Double,
    ): Sector {
        val centre = Math.toDegrees(atan2((eastMin + eastMax) / 2, (northMin + northMax) / 2))
        var low = 0.0
        var high = 0.0
        for (e in doubleArrayOf(eastMin, eastMax)) {
            for (n in doubleArrayOf(northMin, northMax)) {
                val offset = ((Math.toDegrees(atan2(e, n)) - centre + 540.0) % 360.0) - 180.0
                low = min(low, offset)
                high = max(high, offset)
            }
        }
        return Sector(centre + low, centre + high)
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
        bands: DistanceBands = BANDS,
        /** Only the rays that cross the tile (spec § 4.3, point 3): 3 to 10 times less work for a far antenna. */
        useSector: Boolean = true,
    ): CoverageTile {
        val n = size * size
        val best = DoubleArray(CoverageLayers.COUNT * n) { Double.NEGATIVE_INFINITY }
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
            // Out of the tile, the antenna reads only the rays towards it.
            val half = mpp / 2
            val sector =
                if (!useSector || (nearE == 0.0 && nearN == 0.0)) {
                    null
                } else {
                    sectorOf(east0 - half, east1 + half, north1 - half, north0 + half)
                }
            val horizon = RadioHorizon.of(relief, site.lat, site.lon, antennaM, radius, bands, sector)
            val antennaAlt = horizon.eyeAltitudeM
            if (antennaAlt.isNaN()) continue
            RadioHorizon.shadowsReference(horizon, grounds, size, east0, north0, mpp, angles, obstacles)
            CoverageBudget.budget(
                grounds,
                angles,
                obstacles,
                size,
                east0,
                north0,
                mpp,
                antennaAlt,
                CoverageBudget.systemsOf(systems),
                best,
            )
        }
        val levels =
            Array(CoverageLayers.COUNT) { layer ->
                ByteArray(n) { k -> best[layer * n + k].let { if (it == Double.NEGATIVE_INFINITY) 0 else encode(it) } }
            }
        return CoverageTile(x, y, size, levels)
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
