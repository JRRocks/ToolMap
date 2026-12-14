package fr.toolmap.core.tutorial

import java.security.MessageDigest

/**
 * The illustrations of the tutorial (P41.17, `docs/specs/first-launch.md` § 3.4): not in the APK, downloaded from the
 * fixed GitHub release [TAG] while the tutorial shows, checked by their size and SHA-256 written here, then deleted.
 */
object TutorialAssets {
    /** One published file of the release [TAG]. */
    data class Asset(
        val name: String,
        val size: Long,
        val sha256: String,
        /** The credit of its maps, written in the image, read by TalkBack with it. */
        val credit: String,
    )

    /** What a downloaded file is worth. */
    enum class Check { OK, TRUNCATED, WRONG_HASH }

    /**
     * The release that holds the files. It is created by hand only after the user's « oui » on the six pictures
     * redone on the app (P41.17.4): until then [published] is empty and every step goes without its picture.
     */
    const val TAG = "tuto-1"

    private const val BASE = "https://github.com/JRRocks/ToolMap/releases/download/"

    /** The published files, by name. Empty until the release [TAG] exists (P41.17.4). */
    val published: Map<String, Asset> = emptyMap()

    /** Seconds allowed for one file (§ 3.4), and the wait of a step for its picture before it shows without it. */
    const val TIMEOUT_SECONDS = 10L
    const val STEP_WAIT_MILLIS = 5_000L

    fun url(
        asset: Asset,
        tag: String = TAG,
    ): String = "$BASE$tag/${asset.name}"

    /** The files to download, in the order of the steps. */
    fun queue(
        steps: List<TutorialStep>,
        files: Map<String, Asset> = published,
    ): List<Asset> = steps.mapNotNull { step -> step.illustration?.let(files::get) }

    fun check(
        bytes: ByteArray,
        asset: Asset,
    ): Check =
        when {
            bytes.size.toLong() != asset.size -> Check.TRUNCATED
            sha256(bytes) != asset.sha256.lowercase() -> Check.WRONG_HASH
            else -> Check.OK
        }

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
