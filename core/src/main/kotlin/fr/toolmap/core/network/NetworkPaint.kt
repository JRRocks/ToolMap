package fr.toolmap.core.network

import fr.toolmap.core.compute.Compute

/**
 * The drawing of a tile of « Réseau mobile » (P41.12.5, spec § 4.4 and § 4.7): the classes are decided here, at the
 * drawing, so that changing the palette or the thresholds computes nothing again.
 *
 * The caller reads a window of cells at zoom 12 ([CoverageScan.ZOOM]) around the tile: [levels] (the computed levels,
 * 1 byte per cell as [CoverageScan.encode] writes them, [NO_LEVEL] where nothing was computed) and [classes] (the
 * classes of the ARCEP map, 0 « aucune » to 3 « très bonne », [NO_CLASS] where no map is stored). For each pixel, a
 * class of the ARCEP map under it wins (« Auto », choice 14 a: the caller leaves [classes] empty for « Calculé » and
 * [levels] empty for « Carte ARCEP »); otherwise the levels around it are interpolated (bilinear) and compared to the
 * thresholds. Class 0 is hatched (« Interdit » of the sketches), anchored on the world so that tiles join.
 *
 * Integer arithmetic only, so that the native engine gives the same pixels to the bit (ADR-119, `EngineParityTest`).
 */
object NetworkPaint {
    /** A cell where nothing was computed: the pixels nearest to it are left transparent. */
    const val NO_LEVEL: Byte = 1

    /** A cell with no ARCEP map: the computed levels are drawn there. */
    const val NO_CLASS: Byte = 4

    /** Side of a drawn tile, in pixels. */
    const val SIZE = 256

    /** Hatches: one line every [HATCH_PERIOD] pixels along x + y, [HATCH_BAND] wide (as the quiet zones' rules). */
    const val HATCH_PERIOD = 14
    const val HATCH_BAND = 4

    /** Lowest zoom drawn: below, a tile would read more than 1 000 cells a side. */
    const val MIN_ZOOM = 10

    /** Highest zoom drawn: the fixed-point steps stay exact up to it. */
    const val MAX_ZOOM = 22

    /** Fixed point of the cell coordinates: 16 bits of fraction. */
    private const val ONE = 65_536

    /** The thresholds of « bon », « moyen », « faible » as stored levels (gap 0, −10, −20 dB: spec § 4.2). */
    val THRESHOLDS: IntArray = intArrayOf(gapLevel(0), gapLevel(-10), gapLevel(-20))

    /** The palette (spec § 4.7): « aucun » background, « faible », « moyen », « bon », then the hatches of « aucun ». */
    val PALETTE: IntArray =
        intArrayOf(
            0xFFFCEBEB.toInt(),
            0xFFEBF5FE.toInt(),
            0xFFD6EAFC.toInt(),
            0xFFBDD9FA.toInt(),
            0xFFEA6161.toInt(),
        )

    /** The stored level of a gap to « bon » (dBm + 160 of the 4G level it stands for). */
    private fun gapLevel(gap: Int): Int = CoverageScan.encode(gap.toDouble()).toInt() and 0xFF

    /**
     * Where the window lies under the tile: [u0] and [v0], the cell coordinates (16.16 fixed point, from the window's
     * first cell) of the middle of the tile's first pixel, minus half a cell; [step], the cells between two pixels;
     * [phase], the hatch phase of the first pixel. [originX] and [originY] are the window's first cell at zoom 12.
     */
    class Placement(
        val u0: Int,
        val v0: Int,
        val step: Int,
        val phase: Int,
        val originX: Long,
        val originY: Long,
        val width: Int,
        val height: Int,
    )

    /** The window of cells to read for tile [z]/[x]/[y] (one cell of margin all round), and its placement. */
    fun placement(
        z: Int,
        x: Int,
        y: Int,
    ): Placement {
        require(z in MIN_ZOOM..MAX_ZOOM)
        // Middle of pixel i at zoom 12, in 16.16 cells: (2·(256·x + i) + 1) · 2^15 · 2^(12 − z).
        val first = (2L * SIZE * x + 1) * (ONE / 2)
        val firstY = (2L * SIZE * y + 1) * (ONE / 2)
        val shift = CoverageScan.ZOOM - z
        val start = if (shift >= 0) first shl shift else first shr -shift
        val startY = if (shift >= 0) firstY shl shift else firstY shr -shift
        val step = if (shift >= 0) ONE shl shift else ONE shr -shift
        val ox = (start shr 16) - 1
        val oy = (startY shr 16) - 1
        val span = ((step.toLong() * (SIZE - 1)) shr 16).toInt() + 3
        val phase = Math.floorMod(SIZE.toLong() * x + SIZE.toLong() * y, HATCH_PERIOD.toLong()).toInt()
        return Placement(
            u0 = (start - (ox shl 16) - ONE / 2).toInt(),
            v0 = (startY - (oy shl 16) - ONE / 2).toInt(),
            step = step,
            phase = phase,
            originX = ox,
            originY = oy,
            width = span,
            height = span,
        )
    }

    /** The tile's [SIZE] × [SIZE] ARGB pixels, by the native engine when it is there; `false` when nothing is drawn. */
    fun paint(
        levels: ByteArray,
        classes: ByteArray,
        at: Placement,
        thresholds: IntArray = THRESHOLDS,
        palette: IntArray = PALETTE,
        out: IntArray,
    ): Boolean {
        val params = params(at, thresholds)
        val native = Compute.accelerator?.networkPaint(levels, classes, at.width, at.height, params, palette, out)
        return if (native ==
            true
        ) {
            out.any { it != 0 }
        } else {
            paintReference(levels, classes, at.width, at.height, params, palette, out)
        }
    }

    /** The integers the kernel takes: u0, v0, step, phase, then the three thresholds. */
    fun params(
        at: Placement,
        thresholds: IntArray,
    ): IntArray {
        require(thresholds.size == 3)
        return intArrayOf(at.u0, at.v0, at.step, at.phase, thresholds[0], thresholds[1], thresholds[2])
    }

    /**
     * Kotlin reference of the kernel: [width] × [height] cells, [params] as [params] gives them, [palette] as
     * [PALETTE]. Returns whether any pixel is drawn. An empty [levels] or [classes] counts as all absent.
     */
    fun paintReference(
        levels: ByteArray,
        classes: ByteArray,
        width: Int,
        height: Int,
        params: IntArray,
        palette: IntArray,
        out: IntArray,
    ): Boolean {
        val n = width * height
        require(
            width > 0 && height > 0 && (levels.isEmpty() || levels.size == n) &&
                (classes.isEmpty() || classes.size == n),
        )
        require(params.size == PARAMS && palette.size == COLORS && out.size == SIZE * SIZE)
        val u0 = params[0]
        val v0 = params[1]
        val step = params[2]
        val phase = params[3]
        val good = params[4].toLong() shl 32
        val fair = params[5].toLong() shl 32
        val weak = params[6].toLong() shl 32
        var any = false
        for (j in 0 until SIZE) {
            val v = v0 + j * step
            val cy = clamp(v shr 16, height)
            val cy1 = clamp((v shr 16) + 1, height)
            val fy = (v and 0xFFFF).toLong()
            val ny = clamp((v + ONE / 2) shr 16, height)
            for (i in 0 until SIZE) {
                val u = u0 + i * step
                val nx = clamp((u + ONE / 2) shr 16, width)
                val nearest = ny * width + nx
                var cls = if (classes.isEmpty()) NO_CLASS.toInt() else classes[nearest].toInt()
                if (cls == NO_CLASS.toInt()) {
                    val own = if (levels.isEmpty()) NO_LEVEL.toInt() else levels[nearest].toInt() and 0xFF
                    if (own == NO_LEVEL.toInt()) {
                        out[j * SIZE + i] = 0
                        continue
                    }
                    val cx = clamp(u shr 16, width)
                    val cx1 = clamp((u shr 16) + 1, width)
                    val fx = (u and 0xFFFF).toLong()
                    val a = level(levels, cy * width + cx, own)
                    val b = level(levels, cy * width + cx1, own)
                    val c = level(levels, cy1 * width + cx, own)
                    val d = level(levels, cy1 * width + cx1, own)
                    val top = a * (ONE - fx) + b * fx
                    val bottom = c * (ONE - fx) + d * fx
                    val value = top * (ONE - fy) + bottom * fy
                    cls =
                        when {
                            value >= good -> 3
                            value >= fair -> 2
                            value >= weak -> 1
                            else -> 0
                        }
                }
                out[j * SIZE + i] =
                    if (cls == 0 &&
                        (phase + i + j) % HATCH_PERIOD < HATCH_BAND
                    ) {
                        palette[COLORS - 1]
                    } else {
                        palette[cls and 3]
                    }
                any = true
            }
        }
        return any
    }

    private fun level(
        levels: ByteArray,
        at: Int,
        own: Int,
    ): Long {
        val l = levels[at].toInt() and 0xFF
        return (if (l == NO_LEVEL.toInt()) own else l).toLong()
    }

    private fun clamp(
        c: Int,
        size: Int,
    ): Int =
        if (c < 0) {
            0
        } else if (c >= size) {
            size - 1
        } else {
            c
        }

    const val PARAMS = 7
    const val COLORS = 5
}
