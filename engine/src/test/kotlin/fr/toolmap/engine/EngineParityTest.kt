package fr.toolmap.engine

import fr.toolmap.core.compute.Compute
import fr.toolmap.core.datalayer.NetworkParams.Operator
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.ElevationMask
import fr.toolmap.core.elevation.MaskRaster
import fr.toolmap.core.elevation.PngDecoder
import fr.toolmap.core.layers.Blend
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.RasterAdjust
import fr.toolmap.core.network.CoverageBudget
import fr.toolmap.core.network.CoverageLayers
import fr.toolmap.core.network.NetworkPaint
import fr.toolmap.core.network.RadioSystem
import fr.toolmap.core.network.Technology
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.core.relief.ShadowSweep
import fr.toolmap.core.relief.Viewshed
import fr.toolmap.core.track.PathSimplifier
import org.junit.Assume.assumeTrue
import org.junit.Before
import java.util.Random
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The native engine against the Kotlin code it stands for (ADR-119): the same results, bit for bit, on every blend
 * mode, opacity and kind of pixel, on elevation bands and on paths. Runs on the library built for this machine
 * (`cargoBuildHost`); skipped where Rust is not installed, unless the engine is required (CI).
 */
class EngineParityTest {
    @Before
    fun load() {
        val state = NativeEngine.install()
        if (System.getProperty("toolmap.engine.required") == "true") {
            assertEquals(NativeEngine.State.ACTIVE, state, "the native engine is required here")
        }
        assumeTrue("no native engine on this machine (Rust not installed)", state == NativeEngine.State.ACTIVE)
    }

    private val random = Random(20261109)

    /** Pixels of every kind: any colour, alpha any value, with runs of opaque and of fully transparent ones. */
    private fun pixels(count: Int): IntArray =
        IntArray(count) {
            val argb = random.nextInt()
            when (random.nextInt(8)) {
                0, 1, 2 -> argb or OPAQUE
                3 -> argb and RGB
                else -> argb
            }
        }

    /** Every pair of channel values, opaque: what the native table of opaque pixels is read for. */
    private fun everyPair(): Pair<IntArray, IntArray> {
        val below = IntArray(65536) { i -> OPAQUE or ((i shr 8) * 0x010101) }
        val above = IntArray(65536) { i -> OPAQUE or ((i and 0xFF) * 0x010101) }
        return below to above
    }

    @Test
    fun `every blend mode gives the pixels of the Kotlin code`() {
        val below = pixels(40_000)
        val above = pixels(40_000)
        for (mode in BlendMode.entries) {
            for (opacity in floatArrayOf(1f, 0.5f, 0.35f, 0f, 1.5f, -1f)) {
                val expected = below.copyOf().also { Blend.compositeReference(it, above, mode, opacity) }
                val actual = below.copyOf()
                assertEquals(NativeBridge.OK, NativeBridge.composite(actual, above, mode.ordinal, opacity))
                assertContentEquals(expected, actual, "$mode at $opacity")
            }
        }
    }

    @Test
    fun `opaque pixels give the pixels of the Kotlin code for every pair of values`() {
        // More opacities than the engine keeps tables for: the oldest ones are made again.
        val (below, above) = everyPair()
        for (mode in BlendMode.entries) {
            for (opacity in floatArrayOf(1f, 0.6f, 0.35f, 0.004f)) {
                val expected = below.copyOf().also { Blend.compositeReference(it, above, mode, opacity) }
                val actual = below.copyOf()
                assertEquals(NativeBridge.OK, NativeBridge.composite(actual, above, mode.ordinal, opacity))
                assertContentEquals(expected, actual, "$mode at $opacity")
            }
        }
    }

    @Test
    fun `an image larger than one piece is blended whole`() {
        // The door reads and writes 65 536 pixels at a time: more than two pieces, the last one partial.
        val below = pixels(150_001)
        val above = pixels(150_001)
        val expected = below.copyOf().also { Blend.compositeReference(it, above, BlendMode.OVERLAY, 0.8f) }
        assertEquals(NativeBridge.OK, NativeBridge.composite(below, above, BlendMode.OVERLAY.ordinal, 0.8f))
        assertContentEquals(expected, below)
    }

    @Test
    fun `tint and colour matrix give the pixels of the Kotlin code`() {
        val source = pixels(30_000)
        for (tint in intArrayOf(0xFF0000, 0x3366CC, 0x000000, 0xFFFFFF, 0x808080)) {
            for (intensity in floatArrayOf(1f, 0.5f, 0.01f, 0f, 2f)) {
                val expected = source.copyOf().also { Blend.tintReference(it, tint, intensity) }
                val actual = source.copyOf()
                assertEquals(NativeBridge.OK, NativeBridge.tint(actual, tint, intensity))
                assertContentEquals(expected, actual, "tint $tint at $intensity")
            }
        }
        val layers =
            listOf(
                LayerConfig("l", "s", inverted = true),
                LayerConfig("l", "s", contrast = 0.6f, brightness = -0.3f, saturation = -1f),
                LayerConfig("l", "s", contrast = -0.8f, brightness = 0.9f, saturation = 1f, hue = 137f),
            )
        for (layer in layers) {
            val matrix = assertNotNull(RasterAdjust.colorMatrix(layer))
            val expected = source.copyOf().also { Blend.adjustReference(it, matrix) }
            val actual = source.copyOf()
            assertEquals(NativeBridge.OK, NativeBridge.adjust(actual, matrix))
            assertContentEquals(expected, actual, "$layer")
        }
    }

    /** A 256 px elevation tile with slopes, a ridge and a flat: metres as a Terrarium tile gives them. */
    private fun dem(size: Int = 256): FloatArray =
        FloatArray(size * size) { i ->
            val x = i % size
            val y = i / size
            (1200.0 + 600.0 * sin(x / 37.0) * sin(y / 23.0) + (x - y) * 1.7).toFloat().let {
                if (x in
                    90..110
                ) {
                    1500f
                } else {
                    it
                }
            }
        }

    @Test
    fun `elevation bands give the opacities of the Kotlin code`() {
        val dem = dem()
        val masks =
            listOf(
                ElevationMask(1500, null),
                ElevationMask(null, 1200),
                ElevationMask(1000, 1600),
                ElevationMask(-50, 9000),
                ElevationMask(1500, 1500),
            )
        // A tile as fine as the elevations, finer ones (a part of the elevation tile), and other tile sizes.
        val cases =
            listOf(
                Triple(DemWindow.of(13, 4200, 2900), 256, "same zoom"),
                Triple(DemWindow.of(15, 16803, 11601), 256, "two zooms finer"),
                Triple(DemWindow.of(18, 134431, 92815), 256, "five zooms finer"),
                Triple(DemWindow.of(14, 8401, 5800), 512, "512 px tile"),
                Triple(DemWindow.of(9, 262, 181), 64, "64 px tile"),
            )
        for ((window, size, name) in cases) {
            for (mask in masks) {
                val expected = MaskRaster.alphas(MaskRaster.elevations(dem, 256, window, size), size, mask)
                val actual =
                    NativeBridge.maskAlphas(
                        dem,
                        256,
                        window.depth,
                        window.col,
                        window.row,
                        size,
                        mask.min?.toFloat() ?: Float.NaN,
                        mask.max?.toFloat() ?: Float.NaN,
                    )
                assertContentEquals(expected, actual, "$name, $mask")
            }
        }
    }

    @Test
    fun `the mask scales the opacity as the Kotlin code does`() {
        val source = pixels(70_000)
        val alphas = ByteArray(source.size).also { random.nextBytes(it) }
        val expected = source.copyOf().also { MaskRaster.applyAlphasReference(it, alphas) }
        assertEquals(NativeBridge.OK, NativeBridge.applyAlphas(source, alphas))
        assertContentEquals(expected, source)
    }

    @Test
    fun `the fast PNG holds the pixels it was given`() {
        // Opaque: written without alpha. With transparency: a fully transparent pixel loses its hidden colour.
        val opaque = IntArray(256 * 256) { random.nextInt() or OPAQUE }
        val decoded =
            PngDecoder.decode(
                assertNotNull(NativeBridge.encodePng(opaque, 256, 256, NativeBridge.PNG_FASTEST)),
            )
        assertEquals(3, decoded.channels)
        for (i in opaque.indices) {
            val rgb =
                (decoded.sample(i % 256, i / 256, 0) shl 16) or (decoded.sample(i % 256, i / 256, 1) shl 8) or
                    decoded.sample(i % 256, i / 256, 2)
            assertEquals(opaque[i] and RGB, rgb, "pixel $i")
        }
        val mixed = pixels(96 * 64)
        val image = PngDecoder.decode(assertNotNull(NativeBridge.encodePng(mixed, 96, 64, NativeBridge.PNG_FASTEST)))
        assertEquals(4, image.channels)
        assertEquals(96 to 64, image.width to image.height)
        for (i in mixed.indices) {
            val x = i % 96
            val y = i / 96
            val argb =
                (image.sample(x, y, 3) shl 24) or (image.sample(x, y, 0) shl 16) or
                    (image.sample(x, y, 1) shl 8) or image.sample(x, y, 2)
            val expected = if (mixed[i] ushr 24 == 0) 0 else mixed[i]
            assertEquals(expected, argb, "pixel $i")
        }
    }

    @Test
    fun `paths keep the points the Kotlin code keeps`() {
        for (count in intArrayOf(0, 1, 2, 3, 300, 5_000, 60_000)) {
            // A walk with straight stretches, bends, repeated points and a loop back to the start.
            var x = 0.0
            var y = 0.0
            var heading = 0.3
            val xs = DoubleArray(count)
            val ys = DoubleArray(count)
            for (i in 0 until count) {
                if (random.nextInt(40) == 0) heading += random.nextGaussian()
                if (random.nextInt(25) != 0) {
                    x += Math.cos(heading) * 8.0 + random.nextGaussian() * 0.6
                    y += Math.sin(heading) * 8.0 + random.nextGaussian() * 0.6
                }
                xs[i] = x
                ys[i] = y
            }
            if (count > 2) {
                xs[count - 1] = xs[0]
                ys[count - 1] = ys[0]
            }
            for (tolerance in doubleArrayOf(0.5, 5.0, 50.0, 0.0, Double.NaN)) {
                val expected = PathSimplifier.keptIndicesReference(xs, ys, tolerance)
                assertContentEquals(
                    expected,
                    NativeBridge.keptIndices(xs, ys, tolerance),
                    "$count points, $tolerance m",
                )
            }
        }
    }

    @Test
    fun `arguments the engine does not work on are declined and nothing is written`() {
        val below = pixels(10)
        val copy = below.copyOf()
        assertEquals(NativeBridge.REFUSED, NativeBridge.composite(below, pixels(9), BlendMode.MULTIPLY.ordinal, 1f))
        assertEquals(NativeBridge.REFUSED, NativeBridge.composite(below, pixels(10), 99, 1f))
        assertEquals(NativeBridge.REFUSED, NativeBridge.adjust(below, FloatArray(19)))
        assertEquals(NativeBridge.REFUSED, NativeBridge.applyAlphas(below, ByteArray(11)))
        assertContentEquals(copy, below)
        assertEquals(null, NativeBridge.encodePng(below, 5, 3, NativeBridge.PNG_FASTEST))
        assertEquals(null, NativeBridge.encodePng(below, 0, 10, NativeBridge.PNG_FASTEST))
        assertEquals(null, NativeBridge.maskAlphas(FloatArray(15), 4, 0, 0, 0, 8, Float.NaN, 1000f))
        assertEquals(null, NativeBridge.maskAlphas(FloatArray(16), 4, 31, 0, 0, 8, Float.NaN, 1000f))
        assertEquals(null, NativeBridge.keptIndices(DoubleArray(3), DoubleArray(4), 1.0))
    }

    @Test
    fun `once installed the engine does the work of the core functions`() {
        assertTrue(NativeEngine.isActive)
        assertNotNull(Compute.accelerator)
        val below = pixels(20_000)
        val above = pixels(20_000)
        val expected = below.copyOf().also { Blend.compositeReference(it, above, BlendMode.SCREEN, 0.7f) }
        Blend.composite(below, above, BlendMode.SCREEN, 0.7f)
        assertContentEquals(expected, below)
        assertNotNull(Compute.fastPng(below, 200, 100))
        NativeEngine.uninstall()
        assertEquals(null, Compute.accelerator)
        assertEquals(null, Compute.fastPng(below, 200, 100))
    }

    /** Float arrays equal bit for bit, NaNs counted equal whatever their payload. */
    private fun assertSameFloats(
        expected: FloatArray,
        actual: FloatArray,
        what: String,
    ) {
        assertEquals(expected.size, actual.size, what)
        for (i in expected.indices) {
            assertEquals(expected[i].toBits(), actual[i].toBits(), "$what at $i: ${expected[i]} vs ${actual[i]}")
        }
    }

    @Test
    fun `the relief shadow gives the depths and incidences of the Kotlin code`() {
        repeat(12) { round ->
            val size = if (round % 3 == 0) 256 else 8 + random.nextInt(40)
            val az = random.nextDouble() * 2 * Math.PI
            val ux = kotlin.math.sin(az)
            val uy = -kotlin.math.cos(az)
            val half = size / 2.0
            val reach = random.nextInt(300)
            val uLo = kotlin.math.floor(-half * (kotlin.math.abs(ux) + kotlin.math.abs(uy))).toInt() - 1
            val vLo = uLo
            val rows = -2 * uLo + reach + 2
            val cols = -2 * vLo + 2
            val grid =
                FloatArray(rows * cols) {
                    if (random.nextInt(97) == 0) Float.NaN else 800f + random.nextFloat() * 2_500f
                }
            val dem =
                FloatArray((size + 2) * (size + 2)) {
                    if (random.nextInt(211) == 0) Float.NaN else 1_000f + random.nextFloat() * 900f
                }
            val el = 0.02 + random.nextDouble() * 1.2
            val cell = 5.0 + random.nextDouble() * 200.0
            val args = doubleArrayOf(1e-8 * random.nextDouble(), cell * kotlin.math.tan(el), cell)
            val sun = doubleArrayOf(ux * kotlin.math.cos(el), -uy * kotlin.math.cos(el), kotlin.math.sin(el))
            val expectedDepth = FloatArray(size * size)
            val expectedCos = FloatArray(size * size)
            ShadowSweep.sweepReference(
                grid,
                rows,
                cols,
                uLo,
                vLo,
                args[0],
                args[1],
                ux,
                uy,
                dem,
                size,
                args[2],
                sun[0],
                sun[1],
                sun[2],
                expectedDepth,
                expectedCos,
            )
            val depth = FloatArray(size * size)
            val cos = FloatArray(size * size)
            assertEquals(
                NativeBridge.OK,
                NativeBridge.reliefShadow(
                    grid,
                    rows,
                    cols,
                    uLo,
                    vLo,
                    args[0],
                    args[1],
                    ux,
                    uy,
                    dem,
                    size,
                    args[2],
                    sun[0],
                    sun[1],
                    sun[2],
                    depth,
                    cos,
                ),
            )
            assertSameFloats(expectedDepth, depth, "depth, round $round")
            assertSameFloats(expectedCos, cos, "incidence, round $round")
            for ((levels, col, row) in listOf(Triple(0, 0, 0), Triple(1, 1, 0), Triple(3, 5, 2), Triple(4, 15, 15))) {
                val outSize = if (levels == 0) size else 256
                val expected = IntArray(outSize * outSize)
                ShadowSweep.shadeReference(expectedDepth, expectedCos, size, levels, col, row, outSize, expected)
                val actual = IntArray(outSize * outSize)
                assertEquals(
                    NativeBridge.OK,
                    NativeBridge.reliefShade(expectedDepth, expectedCos, size, levels, col, row, outSize, actual),
                )
                assertContentEquals(expected, actual, "shade $levels/$col/$row, round $round")
            }
        }
    }

    @Test
    fun `the relief shadow of a synthetic tile is the same through the door of the core`() {
        val sampler =
            ReliefSampler { _, x, y ->
                FloatArray(ReliefSampler.TILE_SIZE * ReliefSampler.TILE_SIZE) { i ->
                    val gx = (x * 256 + i % 256).toDouble()
                    val gy = (y * 256 + i / 256).toDouble()
                    (1_500.0 + 900.0 * kotlin.math.sin(gx / 37.0) * kotlin.math.cos(gy / 53.0)).toFloat()
                }
            }
        val native = assertNotNull(ShadowSweep.tile(ReliefGrid(sampler), 13, 4252, 2930, 152.6, 16.7))
        NativeEngine.uninstall()
        val kotlin = assertNotNull(ShadowSweep.tile(ReliefGrid(sampler), 13, 4252, 2930, 152.6, 16.7))
        assertSameFloats(kotlin.depth, native.depth, "depth")
        assertSameFloats(kotlin.cosIncidence, native.cosIncidence, "incidence")
        assertTrue(kotlin.depth.count { it > 0f } > 1_000)
    }

    @Test
    fun `the viewshed gives the slopes and clearances of the Kotlin code`() {
        repeat(6) { round ->
            val rays = 8 * (5 + random.nextInt(200))
            val samples = 10 + random.nextInt(500)
            var d = 0.0
            val distances =
                DoubleArray(samples) {
                    d += 0.5 + random.nextDouble() * 30.0
                    d
                }
            val drops = DoubleArray(samples) { distances[it] * distances[it] * 6.8e-8 }
            val elevations =
                FloatArray(rays * samples) {
                    if (random.nextInt(53) ==
                        0
                    ) {
                        Float.NaN
                    } else {
                        900f + random.nextFloat() * 1_500f
                    }
                }
            // The rays outside a sector (Viewshed.compute): an endless wall, same input for both.
            if (round % 2 == 1) {
                val first = random.nextInt(rays)
                for (r in first until minOf(rays, first + rays / 3)) {
                    elevations.fill(Float.POSITIVE_INFINITY, r * samples, (r + 1) * samples)
                }
            }
            val eye = 1_500.0 + random.nextDouble() * 500.0
            val expected = FloatArray(rays * samples)
            Viewshed.raysReference(elevations, rays, samples, distances, drops, eye, expected)
            val actual = FloatArray(rays * samples)
            assertEquals(
                NativeBridge.OK,
                NativeBridge.viewshedRays(elevations, rays, samples, distances, drops, eye, actual),
            )
            assertSameFloats(expected, actual, "rays, round $round")
            val size = if (round == 0) 256 else 17 + random.nextInt(60)
            val grounds =
                FloatArray(size * size) {
                    if (random.nextInt(97) ==
                        0
                    ) {
                        Float.NaN
                    } else {
                        900f + random.nextFloat() * 1_500f
                    }
                }
            val pixel = 1.0 + random.nextDouble() * 40.0
            val east0 = -size * pixel * random.nextDouble()
            val north0 = size * pixel * random.nextDouble()
            val radius = d * 0.9
            val half = rays / 8
            val target = if (round % 2 == 0) 1.7 else 0.0
            val want = DoubleArray(size * size)
            Viewshed.clearancesReference(
                grounds,
                size,
                east0,
                north0,
                pixel,
                half,
                distances,
                expected,
                eye,
                target,
                6.8e-8,
                radius,
                want,
            )
            val got = DoubleArray(size * size)
            assertEquals(
                NativeBridge.OK,
                NativeBridge.viewshedClearances(
                    grounds,
                    size,
                    east0,
                    north0,
                    pixel,
                    half,
                    distances,
                    expected,
                    eye,
                    target,
                    6.8e-8,
                    radius,
                    got,
                ),
            )
            for (i in want.indices) assertEquals(want[i].toBits(), got[i].toBits(), "clearance $i, round $round")
        }
    }

    @Test
    fun `the drawing of the mobile network gives the pixels of the Kotlin code`() {
        val tiles =
            listOf(Triple(12, 2120, 1460), Triple(14, 8483, 5843), Triple(10, 530, 365), Triple(17, 67871, 46751))
        for ((round, tile) in tiles.withIndex()) {
            val at = NetworkPaint.placement(tile.first, tile.second, tile.third)
            val n = at.width * at.height
            val levels =
                when (round) {
                    3 -> {
                        ByteArray(0)
                    }

                    else -> {
                        ByteArray(n) {
                            when (random.nextInt(8)) {
                                0 -> NetworkPaint.NO_LEVEL
                                1 -> 0
                                else -> (2 * (1 + random.nextInt(127))).toByte()
                            }
                        }
                    }
                }
            val classes =
                when (round) {
                    0 -> {
                        ByteArray(0)
                    }

                    else -> {
                        ByteArray(n) {
                            if (random.nextInt(3) ==
                                0
                            ) {
                                random.nextInt(4).toByte()
                            } else {
                                NetworkPaint.NO_CLASS
                            }
                        }
                    }
                }
            val params = NetworkPaint.params(at, NetworkPaint.THRESHOLDS)
            val expected = IntArray(NetworkPaint.SIZE * NetworkPaint.SIZE)
            NetworkPaint.paintReference(levels, classes, at.width, at.height, params, NetworkPaint.PALETTE, expected)
            val actual = IntArray(expected.size)
            assertEquals(
                NativeBridge.OK,
                NativeBridge.networkPaint(levels, classes, at.width, at.height, params, NetworkPaint.PALETTE, actual),
            )
            assertTrue(expected.contentEquals(actual), "tile $tile")
        }
        // A window too small for its step is refused rather than read past.
        val at = NetworkPaint.placement(12, 2120, 1460)
        val small = ByteArray(4)
        assertEquals(
            NativeBridge.REFUSED,
            NativeBridge.networkPaint(
                small,
                ByteArray(0),
                2,
                2,
                NetworkPaint.params(at, NetworkPaint.THRESHOLDS),
                NetworkPaint.PALETTE,
                IntArray(NetworkPaint.SIZE * NetworkPaint.SIZE),
            ),
        )
    }

    @Test
    fun `the budget of the mobile network gives the levels of the Kotlin code`() {
        val technologies = Technology.entries
        val operators = listOf(Operator.ORANGE, Operator.SFR, Operator.BOUYGUES, Operator.FREE)
        val bands = intArrayOf(700, 800, 900, 1800, 2100, 2600, 3500)
        repeat(6) { round ->
            val size = if (round == 0) 256 else 9 + random.nextInt(60)
            val n = size * size
            val systems =
                List(1 + random.nextInt(8)) {
                    val azimuths = List(random.nextInt(4)) { random.nextInt(360) }
                    operators[random.nextInt(4)] to
                        RadioSystem(
                            technologies[random.nextInt(technologies.size)],
                            bands[random.nextInt(bands.size)],
                            azimuths,
                        )
                }
            val table = CoverageBudget.systemsOf(systems)
            val grounds = FloatArray(n) { 800f + random.nextFloat() * 1_200f }
            val angles =
                DoubleArray(n) {
                    when (random.nextInt(5)) {
                        0 -> Double.NaN
                        1, 2 -> 0.0
                        else -> random.nextDouble() * 0.08
                    }
                }
            val obstacles =
                DoubleArray(n) {
                    if (angles[it] >
                        0.0
                    ) {
                        20.0 + random.nextDouble() * 4_000.0
                    } else {
                        Double.NaN
                    }
                }
            val pixel = 10.0 + random.nextDouble() * 30.0
            val east0 = (random.nextDouble() - 0.5) * 20_000.0
            val north0 = (random.nextDouble() - 0.5) * 20_000.0
            val antenna = 900.0 + random.nextDouble() * 1_500.0
            val expected = DoubleArray(CoverageLayers.COUNT * n) { Double.NEGATIVE_INFINITY }
            CoverageBudget.budgetReference(
                grounds,
                angles,
                obstacles,
                size,
                east0,
                north0,
                pixel,
                antenna,
                table.values,
                table.layers,
                table.azimuthStarts,
                table.azimuths,
                CoverageBudget.LOG10,
                CoverageBudget.ATAN,
                expected,
            )
            val actual = DoubleArray(CoverageLayers.COUNT * n) { Double.NEGATIVE_INFINITY }
            assertEquals(
                NativeBridge.OK,
                NativeBridge.coverageBudget(
                    grounds,
                    angles,
                    obstacles,
                    size,
                    east0,
                    north0,
                    pixel,
                    antenna,
                    table.values,
                    table.layers,
                    table.azimuthStarts,
                    table.azimuths,
                    CoverageBudget.LOG10,
                    CoverageBudget.ATAN,
                    actual,
                ),
            )
            for (k in expected.indices) {
                assertEquals(
                    expected[k].toRawBits(),
                    actual[k].toRawBits(),
                    "round $round at $k: ${expected[k]} vs ${actual[k]}",
                )
            }
        }
        // What the engine cannot read is declined, nothing written.
        val best = DoubleArray(CoverageLayers.COUNT) { Double.NEGATIVE_INFINITY }
        assertEquals(
            NativeBridge.REFUSED,
            NativeBridge.coverageBudget(
                floatArrayOf(1f),
                doubleArrayOf(0.0),
                doubleArrayOf(Double.NaN),
                1,
                0.0,
                0.0,
                1.0,
                1_000.0,
                DoubleArray(5),
                IntArray(4),
                intArrayOf(0, 0),
                DoubleArray(0),
                CoverageBudget.LOG10,
                CoverageBudget.ATAN,
                best,
            ),
        )
        assertTrue(best.all { it == Double.NEGATIVE_INFINITY })
    }

    @Test
    fun `the relief kernels refuse what they cannot read`() {
        val out = FloatArray(16)
        assertEquals(
            NativeBridge.REFUSED,
            NativeBridge.reliefShadow(
                FloatArray(10),
                5,
                3,
                -1,
                -1,
                0.0,
                1.0,
                0.0,
                -1.0,
                FloatArray(36),
                4,
                1.0,
                0.0,
                0.0,
                1.0,
                out,
                out,
            ),
        )
        assertEquals(
            NativeBridge.REFUSED,
            NativeBridge.reliefShade(FloatArray(16), FloatArray(15), 4, 0, 0, 0, 4, IntArray(16)),
        )
    }

    private companion object {
        const val OPAQUE = -0x1000000
        const val RGB = 0x00FFFFFF
    }
}
