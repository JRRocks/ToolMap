package fr.toolmap.core.update

/**
 * What « Partager l'app » says under its link (P41.18.10, docs/specs/app-update.md § 3.9, answer 10 A): the link gives
 * the newest release, so the line names what that release asks for; ToolMap's own requirement when it is itself the
 * newest version; nothing when it is not known (no check yet, offline, a release without its hidden line, § 3.8).
 */
data class ShareLine(
    /** The API level the link's version asks for (26: « Android 8 »). */
    val minSdk: Int,
    /** Set when the newest version does not go on this phone: « Ce lien donne la 0.5.0 », and « Envoyer ma version ». */
    val otherVersion: String? = null,
)

object ShareTarget {
    /**
     * The line, from the newest version seen ([latestVersion], [latestMinSdk]: `null` when unknown), whether it goes
     * on this phone ([latestFits]), the [installed] version and its own requirement ([ownMinSdk]).
     */
    fun line(
        latestVersion: String?,
        latestMinSdk: Int?,
        latestFits: Boolean,
        installed: String,
        ownMinSdk: Int,
    ): ShareLine? {
        val latest = latestVersion?.let(AppVersion::parse) ?: return null
        val mine = AppVersion.parse(installed)
        if (mine != null && mine >= latest) return ShareLine(ownMinSdk)
        val minSdk = latestMinSdk ?: return null
        return if (latestFits) ShareLine(minSdk) else ShareLine(minSdk, latest.toString())
    }
}
