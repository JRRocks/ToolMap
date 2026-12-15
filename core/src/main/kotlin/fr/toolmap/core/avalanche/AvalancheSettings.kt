package fr.toolmap.core.avalanche

import kotlinx.serialization.Serializable

/**
 * The settings of the avalanche bulletins (P41.1.5, `docs/specs/slope-zone-maps.md` § 5.3), in the « Avalanche » tab:
 * the user's own Météo-France key (no key of ToolMap anywhere, no server of ToolMap in between, Q9), the last answer of
 * « Vérifier », the daily download and how long a bulletin is kept.
 *
 * The key is kept with the other settings, so that a backup carries it like the keys of the maps; it never goes into a
 * log, a ticket ([toString] hides it, `ProblemScrubber` removes what looks like a key) or a shared favourite.
 */
@Serializable
data class AvalancheSettings(
    /** « Bulletins d'avalanche »: off, no bulletin is downloaded and the layers that follow it draw nothing new. */
    val enabled: Boolean = true,
    /** The user's key of the « Données Publiques BRA » API, sent in the `apikey` header; empty when none is set. */
    val apiKey: String = "",
    /** The answer of the last « Vérifier » for [apiKey]; null before any, and again as soon as the key changes. */
    val keyCheck: KeyCheck? = null,
    /** « Télécharger chaque jour »: the bulletins of the massifs of the offline zones, around 16:30. */
    val dailyDownload: Boolean = true,
    /** « Garder »: days a downloaded bulletin is kept; an expired one is never drawn. */
    val keepDays: Int = KEEP_DAYS,
    /** « Pente minimale » of the risk layer (Q4, answer c): gentler slopes stay uncoloured, whatever the bulletin. */
    val minSlope: Int = RiskLayer.DEFAULT_MIN_SLOPE,
    /** « Afficher » of the window of the first activation was touched (P41.1.7.5.5): it is not shown again. */
    val introSeen: Boolean = false,
    /** The banner of the risk layer put away by its ✕: the level of then ([BannerHiding], answer « Pente 35 », b). */
    val riskBannerHiddenAt: Int = BannerHiding.SHOWN,
    /** The same for the banner of IGN Pentes « selon le bulletin », a choice of its own. */
    val slopesBannerHiddenAt: Int = BannerHiding.SHOWN,
) {
    /** [minSlope] within 25° to 35°: a value from an older or edited file never leaves the range. */
    val slope: Int get() = minSlope.coerceIn(RiskLayer.MIN_SLOPES)

    val hasKey: Boolean get() = apiKey.isNotBlank()

    /** The bulletins are set: switched on, with a key. « Rando Hiver » then follows them (spec § 5.9). */
    val bulletinsSet: Boolean get() = enabled && hasKey

    /** These settings with [key] as the key: the answer of « Vérifier » belonged to the old one. */
    fun withKey(key: String): AvalancheSettings = if (key == apiKey) this else copy(apiKey = key, keyCheck = null)

    /** Never the key itself: these settings may end up in a log through the data class of the settings. */
    override fun toString(): String =
        "AvalancheSettings(enabled=$enabled, apiKey=${if (hasKey) "<clé>" else "<aucune>"}, keyCheck=$keyCheck, " +
            "dailyDownload=$dailyDownload, keepDays=$keepDays, minSlope=$minSlope, introSeen=$introSeen, " +
            "riskBannerHiddenAt=$riskBannerHiddenAt, slopesBannerHiddenAt=$slopesBannerHiddenAt)"

    companion object {
        const val KEEP_DAYS = 7

        /** The bullets shown before the end of the key, whatever its length (aperçu `07`). */
        const val MASK_BULLETS = 16

        /** The characters of the key left visible at its end, so that the user knows which key is set. */
        const val VISIBLE_END = 4
    }
}

/** The answer of « Vérifier » ([status]) and when it came ([atMillis], epoch milliseconds). */
@Serializable
data class KeyCheck(
    val status: KeyStatus,
    val atMillis: Long,
)

/** What Météo-France answered about a key (spec § 5.2). */
enum class KeyStatus {
    /** 200: « Valable ». */
    VALID,

    /** 401: « Clé refusée », the key does not exist or was mistyped. */
    REFUSED,

    /** 403: « Abonnement manquant », a valid key without the « Données Publiques BRA » subscription (code 900908). */
    NO_SUBSCRIPTION,
    ;

    companion object {
        /** The status an HTTP answer [code] gives; null for any other answer (server down, page moved): not about the key. */
        fun ofHttp(code: Int): KeyStatus? =
            when (code) {
                in 200..299 -> VALID
                401 -> REFUSED
                403 -> NO_SUBSCRIPTION
                else -> null
            }
    }
}
