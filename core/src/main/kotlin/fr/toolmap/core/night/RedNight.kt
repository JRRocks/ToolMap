package fr.toolmap.core.night

import kotlin.math.roundToInt

/**
 * The red night (P41.16, `docs/specs/red-night-mode.md`): every pixel the app draws keeps its luminance and carries
 * it on the red channel alone, so that no green or blue light undoes the eye's adaptation to the dark.
 */
object RedNight {
    /** Weights of `ColorMatrix.setSaturation(0)`, applied to the sRGB values as they are (§ 3.1). */
    const val WEIGHT_R = 0.2126f
    const val WEIGHT_G = 0.7152f
    const val WEIGHT_B = 0.0722f

    /**
     * The 4 × 5 colour matrix of the filter, row-major, as `android.graphics.ColorMatrix` reads it:
     * `R' = 0.2126 R + 0.7152 G + 0.0722 B`, `G' = B' = 0`, `A' = A`.
     */
    val MATRIX: FloatArray
        get() =
            floatArrayOf(
                WEIGHT_R,
                WEIGHT_G,
                WEIGHT_B,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                0f,
                1f,
                0f,
            )

    /** What the filter makes of an ARGB colour (for the tests and the measures of the contrasts). */
    fun apply(argb: Int): Int {
        val r = (argb shr RED_SHIFT) and CHANNEL
        val g = (argb shr GREEN_SHIFT) and CHANNEL
        val b = argb and CHANNEL
        val red = (WEIGHT_R * r + WEIGHT_G * g + WEIGHT_B * b).roundToInt().coerceIn(0, CHANNEL)
        return (argb and ALPHA_MASK) or (red shl RED_SHIFT)
    }

    /**
     * The brightness of the app's window while red (`WindowManager.LayoutParams.screenBrightness`): `null` keeps the
     * phone's (returned as [PHONE_BRIGHTNESS], `BRIGHTNESS_OVERRIDE_NONE`), 0 to 100 % gives 0 to 1.
     */
    fun windowBrightness(redBrightness: Int?): Float =
        redBrightness?.let { it.coerceIn(0, MAX_PERCENT) / MAX_PERCENT.toFloat() } ?: PHONE_BRIGHTNESS

    /** `WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE`: the phone's own brightness. */
    const val PHONE_BRIGHTNESS = -1f

    const val MAX_PERCENT = 100

    /** Step of the brightness slider, in percent. */
    const val BRIGHTNESS_STEP = 5

    /** The tracks while red (§ 3.5): a light line on a dark border, the brightest stroke of the negative map. */
    const val TRACK_LINE_COLOR = "#ffffff"
    const val TRACK_CASING_COLOR = "#000000"

    /** Where no tile is drawn, the style's background is black while red (§ 3.5). */
    const val MAP_BACKGROUND = "#000000"

    private const val CHANNEL = 0xFF
    private const val RED_SHIFT = 16
    private const val GREEN_SHIFT = 8
    private const val ALPHA_MASK = -0x1000000
}
