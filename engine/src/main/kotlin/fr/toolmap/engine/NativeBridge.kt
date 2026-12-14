package fr.toolmap.engine

/**
 * The JNI door of the native engine (`engine/src/main/rust/src/lib.rs`): one function per function of the Rust
 * library, with the same arguments. Nothing here is called before [NativeEngine] has loaded the library and checked
 * its [abiVersion].
 *
 * The functions that work in place return 0 when done and a negative code when they declined ([REFUSED],
 * [JNI_FAILED], [PANICKED]: nothing was written) or broke off after writing a part ([BROKEN]); the others return
 * `null` when they declined.
 */
internal object NativeBridge {
    /** The version of the door this code was written for (`ABI_VERSION` in `lib.rs`). */
    const val ABI_VERSION = 4

    const val OK = 0
    const val REFUSED = -1
    const val JNI_FAILED = -2
    const val PANICKED = -3
    const val BROKEN = -4

    /** `encodePng` effort: rows filtered « Up », the fastest that still compresses. */
    const val PNG_FASTEST = 0

    @JvmStatic
    external fun abiVersion(): Int

    @JvmStatic
    external fun composite(
        below: IntArray,
        above: IntArray,
        mode: Int,
        opacity: Float,
    ): Int

    @JvmStatic
    external fun tint(
        pixels: IntArray,
        tint: Int,
        intensity: Float,
    ): Int

    @JvmStatic
    external fun adjust(
        pixels: IntArray,
        matrix: FloatArray,
    ): Int

    @JvmStatic
    external fun maskAlphas(
        dem: FloatArray,
        demSize: Int,
        depth: Int,
        col: Int,
        row: Int,
        size: Int,
        low: Float,
        high: Float,
    ): ByteArray?

    @JvmStatic
    external fun terrainAlphas(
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

    @JvmStatic
    external fun riskPixels(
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
    ): IntArray?

    @JvmStatic
    external fun applyAlphas(
        pixels: IntArray,
        alphas: ByteArray,
    ): Int

    @JvmStatic
    external fun encodePng(
        pixels: IntArray,
        width: Int,
        height: Int,
        effort: Int,
    ): ByteArray?

    @JvmStatic
    external fun keptIndices(
        xs: DoubleArray,
        ys: DoubleArray,
        tolerance: Double,
    ): BooleanArray?

    @JvmStatic
    external fun reliefShadow(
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
    ): Int

    @JvmStatic
    external fun reliefShade(
        depths: FloatArray,
        cosines: FloatArray,
        size: Int,
        levels: Int,
        col: Int,
        row: Int,
        outSize: Int,
        out: IntArray,
    ): Int

    @JvmStatic
    external fun viewshedRays(
        elevations: FloatArray,
        rays: Int,
        samples: Int,
        distances: DoubleArray,
        drops: DoubleArray,
        eyeAltitude: Double,
        out: FloatArray,
    ): Int

    @JvmStatic
    external fun viewshedClearances(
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
    ): Int

    @JvmStatic
    external fun networkPaint(
        levels: ByteArray,
        classes: ByteArray,
        width: Int,
        height: Int,
        params: IntArray,
        palette: IntArray,
        out: IntArray,
    ): Int

    @JvmStatic
    external fun coverageBudget(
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
    ): Int
}
