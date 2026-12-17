package fr.toolmap.core.track

/**
 * A waypoint drawn in a colour of its own (2026-12-17, the colour wheel of the members' icons): the disc takes the
 * colour, and the glyph on it is white on a dark colour and near-black on a light one, as the members' icons are, so
 * that it stays readable. Without a colour of its own, a waypoint keeps the colour of its icon and its white glyph.
 */
object WaypointInk {
    /** Ends the name of the near-black glyph of an icon, for the map. */
    const val DARK_SUFFIX = "~dark"

    /** The ready colours under the colour wheel, for a waypoint and for a folder. */
    val PALETTE: List<Int> =
        listOf(
            PathStyle.DEFAULT_COLOR,
            0xFF1E88E5.toInt(),
            0xFF43A047.toInt(),
            0xFFFDD835.toInt(),
            0xFFFB8C00.toInt(),
            0xFF8E24AA.toInt(),
            0xFF00ACC1.toInt(),
            0xFFD81B60.toInt(),
            0xFF6D4C41.toInt(),
            0xFF202124.toInt(),
        )

    /** Colour of the glyph on a light disc. */
    const val NEAR_BLACK: Int = 0xFF202124.toInt()

    private const val LUMA_R = 0.299
    private const val LUMA_G = 0.587
    private const val LUMA_B = 0.114
    private const val LUMA_THRESHOLD = 140

    /** Whether a white glyph reads on [argb] (the rule of the members' icons, `MemberLook.isDark`). */
    fun isDark(argb: Int): Boolean {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return r * LUMA_R + g * LUMA_G + b * LUMA_B < LUMA_THRESHOLD
    }

    /** The map glyph of icon [iconId] on a disc of colour [discArgb]: the white one, or the near-black one. */
    fun glyphId(
        iconId: String,
        discArgb: Int,
    ): String = if (isDark(discArgb)) iconId else iconId + DARK_SUFFIX
}
