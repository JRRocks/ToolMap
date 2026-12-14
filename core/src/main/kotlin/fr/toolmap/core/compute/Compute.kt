package fr.toolmap.core.compute

/**
 * A faster engine for the heavy computations of this module (ADR-119, `docs/specs/native-engine.md`): the native
 * library of `:engine`, when the app has loaded it. Each function stands for one piece of Kotlin code and gives exactly
 * what that code gives, bit for bit; it may also decline (`false`, `null`), and the Kotlin code then does the work.
 * A function that declines has changed nothing.
 */
interface Accelerator {
    /** [fr.toolmap.core.layers.Blend.compositeReference], [mode] being the ordinal of the blend mode. */
    fun composite(
        below: IntArray,
        above: IntArray,
        mode: Int,
        opacity: Float,
    ): Boolean

    /** [fr.toolmap.core.layers.Blend.tintReference]. */
    fun tint(
        pixels: IntArray,
        tint: Int,
        intensity: Float,
    ): Boolean

    /** [fr.toolmap.core.layers.Blend.adjustReference]. */
    fun adjust(
        pixels: IntArray,
        matrix: FloatArray,
    ): Boolean

    /**
     * [fr.toolmap.core.elevation.MaskRaster.alphas] of [fr.toolmap.core.elevation.MaskRaster.elevations], for the cell
     * ([col], [row]) of a 2^[depth] grid of the elevation tile. [low] and [high] are the bounds of the band in metres,
     * NaN for none.
     */
    fun maskAlphas(
        dem: FloatArray,
        demSize: Int,
        depth: Int,
        col: Int,
        row: Int,
        size: Int,
        low: Float,
        high: Float,
    ): ByteArray?

    /**
     * [fr.toolmap.core.terrain.TerrainRaster.tileAlphasReference]: from the [padded] elevation tile (([demSize] + 2)²,
     * a one pixel border) and its row [spans] (8 × the pixel size), the opacity of each pixel of a [size] px map tile
     * under the cell ([col], [row]) of a 2^[depth] grid. [low] and [high] are the elevation band in metres, NaN for
     * none; [limits] holds, in this order, the tangent and ramp width of the lower and of the upper slope bound (NaN
     * for none), tan 22.5° and tan² 5°; [aspects] the sectors drawn (0 = all).
     */
    fun terrainAlphas(
        padded: FloatArray,
        demSize: Int,
        spans: FloatArray,
        depth: Int,
        col: Int,
        row: Int,
        size: Int,
        low: Float,
        high: Float,
        limits: FloatArray,
        aspects: Int,
    ): ByteArray?

    /**
     * [fr.toolmap.core.terrain.RiskRaster.tilePixelsReference]: the ARGB of each pixel of the avalanche risk layer on a
     * [size] px map tile under the cell ([col], [row]) of a 2^[depth] grid of the [padded] elevation tile (as
     * [terrainAlphas]); [zones] gives the zone of each pixel (0 outside every massif), [altitudes], [levels] and
     * [exposed] the bulletin of each zone (`RiskTable`), [colors] and [alphas] the style (`RiskStyle`), [slope] the
     * tangent and ramp width of the minimum slope, tan 22.5° and tan² 5°.
     */
    fun riskPixels(
        padded: FloatArray,
        demSize: Int,
        spans: FloatArray,
        depth: Int,
        col: Int,
        row: Int,
        size: Int,
        zones: ByteArray,
        altitudes: FloatArray,
        levels: ByteArray,
        exposed: IntArray,
        colors: IntArray,
        alphas: FloatArray,
        slope: FloatArray,
    ): IntArray? = null

    /** [fr.toolmap.core.elevation.MaskRaster.applyAlphasReference]. */
    fun applyAlphas(
        pixels: IntArray,
        alphas: ByteArray,
    ): Boolean

    /**
     * The PNG of [pixels] ([width] × [height] ARGB ints with straight colours), written fast rather than small: for an
     * image that is shown and never stored. The Kotlin code has no such writer (`null` without an accelerator).
     */
    fun encodePng(
        pixels: IntArray,
        width: Int,
        height: Int,
    ): ByteArray?

    /** [fr.toolmap.core.track.PathSimplifier.keptIndicesReference]. */
    fun keptIndices(
        xs: DoubleArray,
        ys: DoubleArray,
        tolerance: Double,
    ): BooleanArray?

    /** [fr.toolmap.core.relief.ShadowSweep.sweepReference]; `false` (the default) leaves the work to Kotlin. */
    fun reliefShadow(
        grid: FloatArray,
        rows: Int,
        cols: Int,
        uLo: Int,
        vLo: Int,
        curvature: Double,
        rise: Double,
        ux: Double,
        uy: Double,
        dem: FloatArray,
        size: Int,
        cell: Double,
        sunX: Double,
        sunY: Double,
        sunZ: Double,
        depthOut: FloatArray,
        cosOut: FloatArray,
    ): Boolean = false

    /** [fr.toolmap.core.network.CoverageBudget.budgetReference]; `false` (the default) leaves the work to Kotlin. */
    fun coverageBudget(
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
    ): Boolean = false

    /** [fr.toolmap.core.network.NetworkPaint.paintReference]; `false` (the default) leaves the work to Kotlin. */
    fun networkPaint(
        levels: ByteArray,
        classes: ByteArray,
        width: Int,
        height: Int,
        params: IntArray,
        palette: IntArray,
        out: IntArray,
    ): Boolean = false

    /** [fr.toolmap.core.relief.Viewshed.raysReference]; `false` (the default) leaves the work to Kotlin. */
    fun viewshedRays(
        elevations: FloatArray,
        rays: Int,
        samples: Int,
        distances: DoubleArray,
        drops: DoubleArray,
        eyeAltitude: Double,
        out: FloatArray,
    ): Boolean = false

    /** [fr.toolmap.core.relief.Viewshed.clearancesReference]; `false` (the default) leaves the work to Kotlin. */
    fun viewshedClearances(
        grounds: FloatArray,
        size: Int,
        east0: Double,
        north0: Double,
        pixelM: Double,
        half: Int,
        distances: DoubleArray,
        runningMax: FloatArray,
        eyeAltitude: Double,
        target: Double,
        dropCoefficient: Double,
        radius: Double,
        out: DoubleArray,
    ): Boolean = false

    /** [fr.toolmap.core.relief.ShadowSweep.shadeReference]; `false` (the default) leaves the work to Kotlin. */
    fun reliefShade(
        depths: FloatArray,
        cosines: FloatArray,
        size: Int,
        levels: Int,
        col: Int,
        row: Int,
        outSize: Int,
        out: IntArray,
    ): Boolean = false
}

/** The engine in use for the heavy computations: the Kotlin code alone unless an [Accelerator] was installed. */
object Compute {
    /** Set once at start by the app (`NativeEngine.install`), `null` in the JVM tests of this module. */
    @Volatile
    var accelerator: Accelerator? = null

    /**
     * The PNG of an image that is shown and never stored (a tile drawn here), or `null` without an accelerator: the
     * caller then writes it with the platform's own encoder.
     */
    fun fastPng(
        pixels: IntArray,
        width: Int,
        height: Int,
    ): ByteArray? = accelerator?.encodePng(pixels, width, height)
}
