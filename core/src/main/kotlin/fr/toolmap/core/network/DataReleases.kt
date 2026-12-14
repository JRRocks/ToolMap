package fr.toolmap.core.network

import fr.toolmap.core.problem.catchExpected
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** A data file published by the CI of ToolMap (P41.12.2, spec § 2.1): its release, its link and its size. */
data class DataRelease(
    val tag: String,
    val url: String,
    val size: Long,
)

/**
 * The data releases of the public repository (`donnees-<set>-<date>`, ADR-172), read from the answer of the GitHub API
 * (`GET /repos/<owner>/<repo>/releases`), like the update of the app (`AppUpdate`).
 */
object DataReleases {
    const val API_URL = "https://api.github.com/repos/JRRocks/ToolMap/releases?per_page=100"
    const val ANFR_PREFIX = "donnees-anfr-"
    const val ANFR_ASSET = "antennes-france.tsv.gz"

    /** The ARCEP maps (ADR-173): `donnees-arcep-<quarter>`, an index and the tiles. */
    const val ARCEP_PREFIX = "donnees-arcep-"
    const val ARCEP_INDEX = "arcep-index.bin.gz"
    const val ARCEP_TILES = "arcep-tuiles.bin"

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * The newest release of [body] whose tag starts with [prefix] and which carries [asset] (the date in the tag
     * orders them), or `null` when there is none or the text is not a list of releases.
     */
    fun newest(
        body: String,
        prefix: String = ANFR_PREFIX,
        asset: String = ANFR_ASSET,
    ): DataRelease? {
        val releases =
            catchExpected(
                "donnees.releases.decode",
                SerializationException::class,
                IllegalArgumentException::class,
            ) { json.decodeFromString<List<Release>>(body) }.getOrNull() ?: return null
        return releases
            .asSequence()
            .filter { !it.draft && it.tag.startsWith(prefix) }
            .mapNotNull { release ->
                release.assets.firstOrNull { it.name == asset }?.let { DataRelease(release.tag, it.url, it.size) }
            }.maxByOrNull { it.tag }
    }

    @Serializable
    private data class Release(
        @SerialName("tag_name") val tag: String = "",
        val draft: Boolean = false,
        val assets: List<Asset> = emptyList(),
    )

    @Serializable
    private data class Asset(
        val name: String = "",
        @SerialName("browser_download_url") val url: String = "",
        val size: Long = 0,
    )
}
