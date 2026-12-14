package fr.toolmap.data.datasets

import fr.toolmap.core.datalayer.DataCell
import fr.toolmap.core.datalayer.DataGrid
import fr.toolmap.core.quiet.BiodivSportsParser
import fr.toolmap.core.quiet.ParsedZone
import fr.toolmap.core.quiet.QuietFormatException
import fr.toolmap.core.quiet.QuietPractice
import fr.toolmap.data.tiles.TileInterceptor
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.Locale
import java.util.concurrent.TimeUnit

/** The service did not answer what was asked (HTTP error): an expected failure. */
class QuietServiceException(
    message: String,
) : IOException(message)

/**
 * Asks Biodiv'Sports for the quiet zones of a cell of the index (P41.13.1, spec § 5.1): the API v2 of Geotrek-admin,
 * `sensitivearea/?format=geojson&in_bbox=…&period=ignore&page_size=1000`, every page. Nothing but the rectangle is
 * sent (spec § 5.5, « Vie privée »), with an identifying `User-Agent` (`docs/specs/performance.md`, rules of use of
 * the servers). Blocking: called off the main thread.
 */
class BiodivSportsClient(
    client: OkHttpClient,
    private val baseUrl: String = BASE_URL,
    private val userAgent: String = TileInterceptor.DEFAULT_USER_AGENT,
) : QuietZoneSource {
    private val client =
        client
            .newBuilder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .callTimeout(CALL_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()

    /**
     * Every zone of [cell], whatever its period. @throws IOException on a network failure or an HTTP error, and
     * [QuietFormatException] when an answer cannot be read: the cell is then not stored.
     */
    override fun zonesOf(cell: DataCell): List<ParsedZone> {
        val box = DataGrid.boxOf(cell)
        var url: HttpUrl? =
            "$baseUrl/api/v2/sensitivearea/".toHttpUrl().newBuilder()
                .addQueryParameter("format", "geojson")
                .addQueryParameter("language", "fr")
                .addQueryParameter(
                    "in_bbox",
                    listOf(box.west, box.south, box.east, box.north)
                        .joinToString(",") { "%.6f".format(Locale.ROOT, it) },
                ).addQueryParameter("period", "ignore")
                .addQueryParameter("page_size", PAGE_SIZE.toString())
                .build()
        val zones = mutableListOf<ParsedZone>()
        var pages = 0
        while (url != null && pages < MAX_PAGES) {
            val page = BiodivSportsParser.parseZones(get(url, GEOJSON))
            zones += page.zones
            pages++
            // Only the pages of the same service are followed.
            url = page.next?.toHttpUrlOrNull()?.takeIf { it.host == url?.host }
        }
        return zones.distinctBy { it.zone.id }
    }

    /** The practices of the service (« Terrestre », « Vertical »…), for the chips of « Zones affichées ». */
    override fun practices(): List<QuietPractice> {
        val url =
            "$baseUrl/api/v2/sensitivearea_practice/".toHttpUrl().newBuilder()
                .addQueryParameter("language", "fr")
                .addQueryParameter("page_size", PAGE_SIZE.toString())
                .build()
        return BiodivSportsParser.parsePractices(get(url, JSON))
    }

    /**
     * [accept]: the type asked. The service refuses `application/json` for a GeoJSON answer (HTTP 406, seen on the
     * emulator on 2026-12-13): the zones are asked as `application/geo+json`, the practices as JSON.
     */
    private fun get(
        url: HttpUrl,
        accept: String,
    ): String {
        val request =
            Request.Builder().url(url).get()
                .header("User-Agent", userAgent)
                .header("Accept", accept)
                .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw QuietServiceException("HTTP ${response.code}")
            return response.peekBody(MAX_BYTES).string()
        }
    }

    companion object {
        const val BASE_URL = "https://biodiv-sports.fr"
        private const val GEOJSON = "application/geo+json"
        private const val JSON = "application/json"
        private const val PAGE_SIZE = 1000
        private const val MAX_PAGES = 20
        private const val MAX_BYTES = 16L * 1024 * 1024
        private const val TIMEOUT_SECONDS = 20L
        private const val CALL_TIMEOUT_SECONDS = 60L
    }
}
