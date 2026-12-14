package fr.toolmap.core.update

import fr.toolmap.core.problem.catchExpected
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/*
 * The update of the app from its GitHub releases (P31, ADR-094, ADR-104): the CI publishes the release APK of every
 * push as a release `android-<version>` carrying `ToolMap-release-<version>.apk` (the two newest are kept, ADR-099,
 * ADR-121; docs/specs/release.md §1). The app reads the list of releases, keeps the highest version and offers it when
 * it is above its own. Releases published before ADR-121 carried `ToolMap-debug-<version>.apk`: still read.
 */

/** A version name `MAJOR.MINOR.PATCH` (ADR-040), compared number by number; a missing number counts as 0. */
data class AppVersion(
    val numbers: List<Int>,
) : Comparable<AppVersion> {
    override fun compareTo(other: AppVersion): Int {
        for (i in 0 until maxOf(numbers.size, other.numbers.size)) {
            val diff = numbers.getOrElse(i) { 0 }.compareTo(other.numbers.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }

    override fun toString(): String = numbers.joinToString(".")

    companion object {
        /** `0.4.126` → its numbers; `null` for anything else (a suffix, an empty part, a negative number). */
        fun parse(text: String): AppVersion? {
            val parts = text.trim().split('.')
            if (parts.size !in 1..MAX_PARTS) return null
            val numbers = parts.map { part -> part.toIntOrNull()?.takeIf { part.all(Char::isDigit) } ?: return null }
            return AppVersion(numbers)
        }

        private const val MAX_PARTS = 4
    }
}

/** The APK of a published version: where to download it, its size, and when it was published (ISO 8601). */
data class PublishedApk(
    val version: AppVersion,
    val url: String,
    val sizeBytes: Long,
    val publishedAt: String?,
    /** The SHA-256 GitHub gives for the file (`digest`, « sha256:… »), as 64 hex characters; `null` when absent. */
    val sha256: String? = null,
    /** What the version asks of the phone, from the hidden line of its release note (P41.18.9); `null`: unknown. */
    val requirements: ApkRequirements? = null,
    /** The note of its release (`body`): « Ce qui change » comes from its block (P41.18.7). */
    val note: String? = null,
)

/** Reads the answer of the GitHub API (`GET /repos/<owner>/<repo>/releases`). */
object GitHubReleases {
    /** The releases of the public repository, newest first; ten are plenty (the CI keeps one debug, two Android). */
    const val API_URL = "https://api.github.com/repos/JRRocks/ToolMap/releases?per_page=10"

    /**
     * The link of « Partager l'app » (P40.1, ADR-137): GitHub sends it to the `ToolMap.apk` of the newest release, a
     * copy of its `ToolMap-release-<version>.apk` that the CI adds to every release `android-<version>`. It never goes
     * stale and needs no network to be shown. [latestApk] does not read that copy: it has no version in its name.
     */
    const val LATEST_APK_LINK = "https://github.com/JRRocks/ToolMap/releases/latest/download/ToolMap.apk"

    private val APK_NAME = Regex("""ToolMap-(?:release|debug)-(\d+(?:\.\d+)+)\.apk""")
    private val json = Json { ignoreUnknownKeys = true }

    /** The highest Android APK of [body], or `null` when there is none or the text is not a list of releases. */
    fun latestApk(body: String): PublishedApk? = apks(body).maxByOrNull { it.version }

    /** Every Android APK of [body] (one per release), in no order; empty when the text is not a list of releases. */
    fun apks(body: String): List<PublishedApk> {
        val releases =
            catchExpected(
                "update.releases.decode",
                SerializationException::class,
                IllegalArgumentException::class,
            ) { json.decodeFromString<List<Release>>(body) }.getOrNull() ?: return emptyList()
        return releases
            .asSequence()
            .filter { release -> !release.draft && APK_TAGS.any { release.tag.startsWith(it) } }
            .flatMap { release ->
                release.assets.asSequence().mapNotNull { asset ->
                    val version = APK_NAME.matchEntire(asset.name)?.groupValues?.get(1)?.let(AppVersion::parse)
                    version?.let {
                        PublishedApk(
                            version = it,
                            url = asset.url,
                            sizeBytes = asset.size,
                            publishedAt = release.publishedAt,
                            sha256 = DIGEST.matchEntire(asset.digest.orEmpty())?.groupValues?.get(1)?.lowercase(),
                            requirements = ApkRequirements.fromNote(release.body),
                            note = release.body,
                        )
                    }
                }
            }.toList()
    }

    private val DIGEST = Regex("""sha256:([0-9a-fA-F]{64})""")

    /** `android-<version>` (every branch, ADR-099) and the former `debug-<sha7>`; `ios-<version>` carries no APK. */
    private val APK_TAGS = listOf("android-", "debug-")

    @Serializable
    private data class Release(
        @SerialName("tag_name") val tag: String = "",
        val draft: Boolean = false,
        @SerialName("published_at") val publishedAt: String? = null,
        val body: String? = null,
        val assets: List<Asset> = emptyList(),
    )

    @Serializable
    private data class Asset(
        val name: String = "",
        @SerialName("browser_download_url") val url: String = "",
        val size: Long = 0,
        val digest: String? = null,
    )
}

/** What a check found, seen from the version [installed]. */
object UpdateDecision {
    /** [published] when it is strictly above [installed]; an app whose own version cannot be read is offered nothing. */
    fun offer(
        installed: String,
        published: PublishedApk?,
    ): PublishedApk? {
        val own = AppVersion.parse(installed) ?: return null
        return published?.takeIf { it.version > own && it.url.startsWith("https://") }
    }

    /**
     * The room an update of an APK of [apkBytes] needs once [writtenBytes] are already in the installer's session
     * (P41.19.1, docs/specs/app-update.md § 4.4): what is left to download, plus as much again for the native
     * libraries Android extracts from the APK at install (compressed in it). Twice the APK for a new download.
     */
    fun neededBytes(
        apkBytes: Long,
        writtenBytes: Long = 0,
    ): Long {
        if (apkBytes <= 0) return 0
        return (apkBytes - writtenBytes.coerceIn(0, apkBytes)) + apkBytes
    }

    /** The room « Pas assez de place » asks for [bytes]: rounded up to 10 MB (« environ 90 Mo » for 87). */
    fun roomFor(bytes: Long): Long = (bytes.coerceAtLeast(1) + ROOM_STEP - 1) / ROOM_STEP * ROOM_STEP

    private const val ROOM_STEP = 10_000_000L
}
