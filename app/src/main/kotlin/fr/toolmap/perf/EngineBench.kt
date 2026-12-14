package fr.toolmap.perf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.SystemClock
import android.util.Log
import fr.toolmap.BuildConfig
import fr.toolmap.core.avalanche.RiskLevels
import fr.toolmap.core.compute.Accelerator
import fr.toolmap.core.compute.Compute
import fr.toolmap.core.elevation.DemWindow
import fr.toolmap.core.elevation.MaskRaster
import fr.toolmap.core.layers.Blend
import fr.toolmap.core.layers.BlendMode
import fr.toolmap.core.layers.LayerConfig
import fr.toolmap.core.layers.RasterAdjust
import fr.toolmap.core.problem.catchReported
import fr.toolmap.core.relief.ReliefGrid
import fr.toolmap.core.relief.ReliefSampler
import fr.toolmap.core.relief.ShadowSweep
import fr.toolmap.core.relief.Viewshed
import fr.toolmap.core.terrain.Horn
import fr.toolmap.core.terrain.RiskRaster
import fr.toolmap.core.terrain.RiskStyle
import fr.toolmap.core.terrain.RiskTable
import fr.toolmap.core.terrain.TerrainLimits
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.core.terrain.TerrainRaster
import fr.toolmap.core.track.PathSimplifier
import fr.toolmap.data.tiles.BitmapElevationMasker
import fr.toolmap.data.tiles.BitmapTileBlender
import fr.toolmap.data.tiles.DemGrid
import fr.toolmap.data.tiles.TerrainGrid
import fr.toolmap.engine.NativeEngine
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.Random
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.cos
import kotlin.math.sin

/**
 * Times the Kotlin code against the native engine on the device itself (ADR-119, `docs/specs/native-engine.md` § 4):
 * each step of a drawn tile, then whole tiles, on tiles drawn here (no network, no stored map needed). Lines go to
 * logcat under [TAG], `bench …`, for `tools/emulator/smoke.sh` and `tools/perf/E-engine.sh`.
 *
 * Runs only when asked, off the main thread, by `adb shell dumpsys activity fr.toolmap/.MainActivity engine-bench`
 * (`MainActivity.dump`): only `adb` and the system may make an activity dump, whatever the build, debuggable or not.
 * Builds with the timing lines listen (debug and benchmark); a release never does.
 */
object EngineBench {
    const val TAG = "ToolMapEngine"

    /** The word after the activity's name in the `dumpsys` command that asks for the measure. */
    const val DUMP_ARGUMENT = "engine-bench"
    private const val SIZE = 256
    private const val WARMUP = 4
    private const val ROUNDS = 9
    private const val PATH_POINTS = 20_000

    private val running = AtomicBoolean(false)

    /** Starts the measure on a thread of its own; false when one is already running. */
    fun start(): Boolean {
        if (!running.compareAndSet(false, true)) return false
        Thread({
            try {
                // A failure of the measure is a bug to report, never a crash of the app it measures.
                catchReported("engine.bench") { run() }
            } finally {
                running.set(false)
            }
        }, "engine-bench").start()
        return true
    }

    private fun say(line: String) {
        Log.i(TAG, "bench $line")
    }

    /** Median time of [work], in milliseconds, after a warm-up (the first runs are interpreted, then compiled). */
    private fun time(work: () -> Unit): Double {
        repeat(WARMUP) { work() }
        val times =
            DoubleArray(ROUNDS) {
                val start = SystemClock.elapsedRealtimeNanos()
                work()
                (SystemClock.elapsedRealtimeNanos() - start) / 1e6
            }
        times.sort()
        return times[ROUNDS / 2]
    }

    private fun ms(value: Double): String = String.format(Locale.ROOT, "%.3f", value)

    private fun step(
        name: String,
        kotlin: () -> Unit,
        native: () -> Unit,
    ) {
        val kotlinMs = time(kotlin)
        val nativeMs = time(native)
        say("step=$name kotlin_ms=${ms(kotlinMs)} native_ms=${ms(nativeMs)} gain=${ms(kotlinMs / nativeMs)}")
    }

    private fun run() {
        val started = SystemClock.elapsedRealtimeNanos()
        // Asked for at launch, the measure may come before the engine is in charge: wait for it (install is locked).
        if (BuildConfig.NATIVE_ENGINE) NativeEngine.install()
        val accelerator = Compute.accelerator
        if (accelerator == null) {
            say("skipped engine=${NativeEngine.state.name.lowercase()}")
            return
        }
        say(
            "start device=${Build.MODEL.replace(
                ' ',
                '_',
            )} sdk=${Build.VERSION.SDK_INT} abi=${Build.SUPPORTED_ABIS.firstOrNull()} " +
                "cores=${Runtime.getRuntime().availableProcessors()} tile=$SIZE",
        )
        val plan = mapTile(seed = 1, photo = false)
        val photo = mapTile(seed = 2, photo = true)
        val slopes = overlayTile()
        steps(accelerator, pixels(photo), pixels(plan), pixels(slopes))
        pngs(accelerator, plan, photo)
        wholeTiles(plan, photo, slopes)
        relief(accelerator)
        say("done ms=${(SystemClock.elapsedRealtimeNanos() - started) / 1_000_000}")
    }

    /**
     * The relief (P41.4.3, P41.5.1): a shadow tile at zoom 13 with its colours, and a viewshed of 5 km, on a synthetic
     * mountain relief read from memory, the whole computation with the engine and with the Kotlin code alone.
     */
    private fun relief(accelerator: Accelerator) {
        val sampler =
            ReliefSampler { _, x, y ->
                FloatArray(SIZE * SIZE) { i ->
                    val gx = (x.toLong() * SIZE + i % SIZE).toDouble()
                    val gy = (y.toLong() * SIZE + i / SIZE).toDouble()
                    (1_800.0 + 1_200.0 * sin(gx / 61.0) * cos(gy / 83.0) + 300.0 * sin(gy / 17.0)).toFloat()
                }
            }
        val grid = ReliefGrid(sampler)

        fun shadow() {
            val field = ShadowSweep.tile(grid, 13, 4_252, 2_930, 152.6, 16.7) ?: return
            ShadowSweep.shade(field, 0, 0, 0, SIZE)
        }

        fun view() {
            Viewshed.compute(grid, 45.9786, 6.9567, radiusM = 5_000.0)
        }
        for ((name, work) in listOf("relief_shadow_tile" to ::shadow, "relief_viewshed_5km" to ::view)) {
            step(
                name,
                kotlin = {
                    Compute.accelerator = null
                    try {
                        work()
                    } finally {
                        Compute.accelerator = accelerator
                    }
                },
                native = { work() },
            )
        }
    }

    /** Each computation alone, on one tile: the Kotlin reference, then the same call through the engine. */
    private fun steps(
        accelerator: Accelerator,
        below: IntArray,
        above: IntArray,
        slopes: IntArray,
    ) {
        val scratch = IntArray(below.size)

        fun fresh() = System.arraycopy(below, 0, scratch, 0, below.size)
        val blends =
            listOf(
                Blending("blend_multiply_opaque", above, BlendMode.MULTIPLY, 1f),
                Blending("blend_normal_opaque_60", above, BlendMode.NORMAL, 0.6f),
                Blending("blend_softlight_opaque", above, BlendMode.SOFT_LIGHT, 1f),
                Blending("blend_normal_overlay", slopes, BlendMode.NORMAL, 1f),
                Blending("blend_overlay_overlay_80", slopes, BlendMode.OVERLAY, 0.8f),
                Blending("blend_colour_opaque", above, BlendMode.COLOR, 1f),
            )
        for (b in blends) {
            step(
                b.name,
                {
                    fresh()
                    Blend.compositeReference(scratch, b.source, b.mode, b.opacity)
                },
                {
                    fresh()
                    accelerator.composite(scratch, b.source, b.mode.ordinal, b.opacity)
                },
            )
        }
        step(
            "tint",
            {
                fresh()
                Blend.tintReference(scratch, TINT, 0.5f)
            },
            {
                fresh()
                accelerator.tint(scratch, TINT, 0.5f)
            },
        )
        RasterAdjust.colorMatrix(LayerConfig("l", "s", contrast = 0.3f, saturation = -0.5f))?.let { matrix ->
            step(
                "colour_matrix",
                {
                    fresh()
                    Blend.adjustReference(scratch, matrix)
                },
                {
                    fresh()
                    accelerator.adjust(scratch, matrix)
                },
            )
        }
        val dem = dem()
        val window = DemWindow.of(DemWindow.MAX_DEM_ZOOM + 2, 3, 1)
        val band = TerrainMask(BAND_LOW, null)
        step(
            "elevation_mask",
            { MaskRaster.alphas(MaskRaster.elevations(dem, SIZE, window, SIZE), SIZE, band) },
            {
                accelerator.maskAlphas(
                    dem,
                    SIZE,
                    window.depth,
                    window.col,
                    window.row,
                    SIZE,
                    BAND_LOW.toFloat(),
                    Float.NaN,
                )
            },
        )
        // Slopes and aspects (P41.1.2): Horn's gradient, its interpolation and the opacities, one tile.
        val padded = Horn.pad(dem, SIZE, List(8) { null })
        val spans = Horn.rowSpans(DemWindow.MAX_DEM_ZOOM, DEM_Y, SIZE)
        val terrainMask = TerrainMask(BAND_LOW, null, minSlope = 30, aspects = TerrainMask.N or TerrainMask.NE)
        val limits = TerrainLimits.of(terrainMask)
        step(
            "terrain_mask",
            { TerrainRaster.tileAlphasReference(padded, SIZE, spans, window, SIZE, terrainMask, limits) },
            {
                accelerator.terrainAlphas(
                    padded,
                    SIZE,
                    spans,
                    window.depth,
                    window.col,
                    window.row,
                    SIZE,
                    BAND_LOW.toFloat(),
                    Float.NaN,
                    limits.toArray(),
                    limits.aspects,
                )
            },
        )
        // Avalanche risk (P41.1.7.2): the same gradient, two massifs split by a diagonal, a bulletin split at 2200 m.
        val riskZones = ByteArray(SIZE * SIZE) { p -> if (p % SIZE > p / SIZE) 1 else 2 }
        val riskTable =
            RiskLevels.table(
                listOf(null, null),
            ).let { blank ->
                val levels = blank.levels.copyOf()
                for (s in 0 until 8) {
                    levels[RiskTable.PER_ZONE + s] = 3
                    levels[RiskTable.PER_ZONE + RiskTable.BELOW + s] = 2
                }
                RiskTable(
                    floatArrayOf(Float.NaN, BAND_LOW.toFloat(), Float.NaN),
                    levels,
                    intArrayOf(0, TerrainMask.N, 0),
                )
            }
        val minTan = TerrainLimits.tangent(30)
        val minWidth = TerrainLimits.rampWidth(30)
        val style = RiskStyle.B
        step(
            "risk_pixels",
            {
                RiskRaster.tilePixelsReference(
                    padded,
                    SIZE,
                    spans,
                    window,
                    SIZE,
                    riskZones,
                    riskTable,
                    style,
                    minTan,
                    minWidth,
                )
            },
            {
                accelerator.riskPixels(
                    padded,
                    SIZE,
                    spans,
                    window.depth,
                    window.col,
                    window.row,
                    SIZE,
                    riskZones,
                    riskTable.altitudes,
                    riskTable.levels,
                    riskTable.exposed,
                    style.colors,
                    style.alphas,
                    floatArrayOf(minTan, minWidth, TerrainLimits.SECTOR_TAN, TerrainLimits.FLAT_TAN2),
                )
            },
        )
        val xs = DoubleArray(PATH_POINTS)
        val ys = DoubleArray(PATH_POINTS)
        val walk = Random(11)
        var heading = 0.2
        for (i in 1 until PATH_POINTS) {
            if (walk.nextInt(40) == 0) heading += walk.nextGaussian()
            xs[i] = xs[i - 1] + cos(heading) * 8.0 + walk.nextGaussian() * 0.6
            ys[i] = ys[i - 1] + sin(heading) * 8.0 + walk.nextGaussian() * 0.6
        }
        step(
            "simplify_${PATH_POINTS}_points",
            { PathSimplifier.keptIndicesReference(xs, ys, 2.0) },
            { accelerator.keptIndices(xs, ys, 2.0) },
        )
    }

    /** The PNG of a tile: Android's own writer (what a drawn tile cost before) against the engine's. */
    private fun pngs(
        accelerator: Accelerator,
        plan: Bitmap,
        photo: Bitmap,
    ) {
        for ((name, tile) in listOf("plan" to plan, "photo" to photo)) {
            val argb = pixels(tile)
            val androidMs = time { androidPng(tile) }
            val nativeMs = time { accelerator.encodePng(argb, SIZE, SIZE) }
            say(
                "png=$name android_ms=${ms(androidMs)} native_ms=${ms(nativeMs)} gain=${ms(androidMs / nativeMs)} " +
                    "android_bytes=${androidPng(
                        tile,
                    ).size} native_bytes=${accelerator.encodePng(argb, SIZE, SIZE)?.size}",
            )
        }
    }

    /**
     * Whole tiles, image bytes in, PNG out, as the map asks for them: with the engine, then with the Kotlin code alone
     * (the engine is put back at the end; tiles the map asks for meanwhile are drawn by the Kotlin code).
     */
    private fun wholeTiles(
        plan: Bitmap,
        photo: Bitmap,
        slopes: Bitmap,
    ) {
        val layers =
            listOf(
                LayerConfig("a", "photo") to androidPng(photo),
                LayerConfig("b", "slopes", opacity = 0.7f) to androidPng(slopes),
                LayerConfig("c", "plan", blend = BlendMode.MULTIPLY) to androidPng(plan),
            )
        val blender = BitmapTileBlender()
        val masker = BitmapElevationMasker()
        val grid = DemGrid(SIZE, dem())
        val window = DemWindow.of(DemWindow.MAX_DEM_ZOOM + 2, 3, 1)
        val band = TerrainMask(BAND_LOW, null)
        val photoBytes = layers[0].second
        val nativeBlend = time { blender.blend(layers) }
        val nativeMask = time { masker.mask(photoBytes, grid, window, band) }
        val terrain = TerrainGrid.of(window, grid) { _, _ -> grid }
        val slopeMask = TerrainMask(BAND_LOW, null, minSlope = 30, aspects = TerrainMask.N or TerrainMask.NE)
        val nativeTerrain = time { masker.mask(photoBytes, grid, window, slopeMask, terrain) }
        NativeEngine.uninstall()
        try {
            val kotlinBlend = time { blender.blend(layers) }
            val kotlinMask = time { masker.mask(photoBytes, grid, window, band) }
            val kotlinTerrain = time { masker.mask(photoBytes, grid, window, slopeMask, terrain) }
            say(
                "tile=slope_aspect kotlin_ms=${ms(
                    kotlinTerrain,
                )} native_ms=${ms(nativeTerrain)} gain=${ms(kotlinTerrain / nativeTerrain)}",
            )
            say(
                "tile=blended_3_layers kotlin_ms=${ms(
                    kotlinBlend,
                )} native_ms=${ms(nativeBlend)} gain=${ms(kotlinBlend / nativeBlend)}",
            )
            say(
                "tile=elevation_band kotlin_ms=${ms(
                    kotlinMask,
                )} native_ms=${ms(nativeMask)} gain=${ms(kotlinMask / nativeMask)}",
            )
        } finally {
            NativeEngine.install()
        }
    }

    private fun androidPng(bitmap: Bitmap): ByteArray =
        ByteArrayOutputStream(64 * 1024).also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()

    private fun pixels(bitmap: Bitmap): IntArray =
        IntArray(SIZE * SIZE).also {
            bitmap.getPixels(it, 0, SIZE, 0, 0, SIZE, SIZE)
        }

    /** A tile that looks like a map: flat areas and lines (a plan), with a grain over it for a [photo] or a scan. */
    private fun mapTile(
        seed: Int,
        photo: Boolean,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(232, 238, 216))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val random = Random(seed.toLong())
        repeat(18) {
            paint.color = Color.rgb(170 + random.nextInt(80), 190 + random.nextInt(60), 150 + random.nextInt(90))
            canvas.drawCircle(
                random.nextInt(SIZE).toFloat(),
                random.nextInt(SIZE).toFloat(),
                20f + random.nextInt(70),
                paint,
            )
        }
        repeat(70) {
            paint.color = Color.rgb(random.nextInt(200), random.nextInt(200), random.nextInt(200))
            paint.strokeWidth = 1f + random.nextInt(4)
            canvas.drawLine(
                random.nextInt(SIZE).toFloat(),
                random.nextInt(SIZE).toFloat(),
                random.nextInt(SIZE).toFloat(),
                random.nextInt(SIZE).toFloat(),
                paint,
            )
        }
        if (photo) {
            val argb = pixels(bitmap)
            for (i in argb.indices) {
                val grain = random.nextInt(GRAIN) - GRAIN / 2
                val p = argb[i]
                val r = (((p shr 16) and 0xFF) + grain).coerceIn(0, 255)
                val g = (((p shr 8) and 0xFF) + grain).coerceIn(0, 255)
                val b = ((p and 0xFF) + grain).coerceIn(0, 255)
                argb[i] = OPAQUE or (r shl 16) or (g shl 8) or b
            }
            bitmap.setPixels(argb, 0, SIZE, 0, 0, SIZE, SIZE)
        }
        return bitmap
    }

    /** A slope overlay: transparent, with partly transparent coloured patches. */
    private fun overlayTile(): Bitmap {
        val bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val random = Random(3)
        repeat(25) {
            paint.color = Color.argb(90 + random.nextInt(120), 255, random.nextInt(200), random.nextInt(60))
            canvas.drawCircle(
                random.nextInt(SIZE).toFloat(),
                random.nextInt(SIZE).toFloat(),
                10f + random.nextInt(45),
                paint,
            )
        }
        return bitmap
    }

    /** Elevations with slopes and hollows, in metres, as a decoded elevation tile holds them. */
    private fun dem(): FloatArray =
        FloatArray(SIZE * SIZE) { i -> (1200.0 + 600.0 * sin((i % SIZE) / 37.0) * sin((i / SIZE) / 23.0)).toFloat() }

    private class Blending(
        val name: String,
        val source: IntArray,
        val mode: BlendMode,
        val opacity: Float,
    )

    private const val TINT = 0x3366CC
    private const val BAND_LOW = 1300

    /** The row of the elevation tile of the measures (Chamonix, zoom 13): the size of its pixels. */
    private const val DEM_Y = 2915
    private const val GRAIN = 24
    private const val OPAQUE = -0x1000000
}
