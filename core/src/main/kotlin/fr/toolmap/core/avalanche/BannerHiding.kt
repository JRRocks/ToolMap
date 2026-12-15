package fr.toolmap.core.avalanche

/**
 * The banner of the risk layer or of IGN Pentes « selon le bulletin », put away by its ✕ into the « Légende » pill
 * (answer « Pente 35 », b, 2026-12-15, aperçus `66-B-*`). The choice is kept from one launch to the next as the level
 * at the centre when the ✕ was touched ([hiddenAt], 1 to 5; [SHOWN] while the banner is shown). Nothing changes on a
 * new massif or a new bulletin; when the level at the centre rises above [hiddenAt], the banner comes back, once.
 */
object BannerHiding {
    /** The banner is shown. */
    const val SHOWN = 0

    /** What the ✕ keeps: the highest level at the centre, at least 1, so that a banner put away is never [SHOWN]. */
    fun hiddenAt(level: Int?): Int = (level ?: 1).coerceIn(1, MAX_LEVEL)

    /** The banner stays put away: it was, and the level at the centre ([level], null without one) has not risen. */
    fun hidden(
        hiddenAt: Int,
        level: Int?,
    ): Boolean = hiddenAt != SHOWN && !reopens(hiddenAt, level)

    /** The level at the centre rose above that of the ✕: the banner comes back, and [hiddenAt] goes back to [SHOWN]. */
    fun reopens(
        hiddenAt: Int,
        level: Int?,
    ): Boolean = hiddenAt != SHOWN && level != null && level > hiddenAt

    private const val MAX_LEVEL = 5
}
