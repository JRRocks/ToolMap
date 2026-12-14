package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.KeyStatus
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.problem.catchExpected
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

/**
 * Météo-France's « Données Publiques BRA » API (P41.1.5, `docs/specs/slope-zone-maps.md` § 5.2), called straight from
 * the phone with the user's own key in the `apikey` header: no server of ToolMap in between. The key goes in a header,
 * never in the address, so that no log of an address can carry it.
 */
class BraClient(
    private val client: OkHttpClient,
    private val base: HttpUrl = BASE.toHttpUrl(),
) {
    /**
     * Asks Météo-France about [key] with the list of the massifs (« Vérifier » of the « Avalanche » tab): 200, 401 and 403
     * give their [KeyStatus]; null when the answer says nothing about the key (no network, server down, another code),
     * which is logged for the debugger and leaves the last answer shown. A [key] with a space or a character outside
     * ASCII is refused without calling.
     */
    suspend fun checkKey(key: String): KeyStatus? =
        withContext(Dispatchers.IO) {
            // A key is printable ASCII: anything else could not even go in a header, and Météo-France would refuse it.
            if (key.isEmpty() || key.any { it !in '!'..'~' }) return@withContext KeyStatus.REFUSED
            val request =
                Request
                    .Builder()
                    .url(base.newBuilder().addPathSegment("liste-massifs").build())
                    .header(KEY_HEADER, key)
                    .build()
            catchExpected("bera.key.check", IOException::class) {
                client.newCall(request).execute().use { response ->
                    KeyStatus.ofHttp(response.code).also { status ->
                        if (status == null) {
                            Problems.expected("bera.key.check", IOException("HTTP ${response.code}"))
                        }
                    }
                }
            }.getOrNull()
        }

    /**
     * The bulletin of [massif] as Météo-France sends it (XML), asked with [key]. 404 is « no bulletin » (out of season),
     * like an answer made of a lone `<message>`, which the reader tells; 401 and 403 say the key is refused.
     */
    suspend fun bulletin(
        key: String,
        massif: Int,
    ): Fetch =
        withContext(Dispatchers.IO) {
            if (key.isEmpty() || key.any { it !in '!'..'~' }) return@withContext Fetch.KeyRefused(KeyStatus.REFUSED)
            val request =
                Request
                    .Builder()
                    .url(
                        base
                            .newBuilder()
                            .addPathSegments("massif/BRA")
                            .addQueryParameter("id-massif", massif.toString())
                            .addQueryParameter("format", "xml")
                            .build(),
                    ).header(KEY_HEADER, key)
                    .build()
            catchExpected("bera.fetch", IOException::class) {
                client.newCall(request).execute().use { response ->
                    when {
                        response.isSuccessful -> {
                            Fetch.Xml(response.body?.bytes() ?: ByteArray(0))
                        }

                        response.code == HTTP_NOT_FOUND -> {
                            Fetch.NoBulletin
                        }

                        else -> {
                            val status = KeyStatus.ofHttp(response.code)
                            if (status != null && status != KeyStatus.VALID) {
                                Fetch.KeyRefused(status)
                            } else {
                                Problems.expected(
                                    "bera.fetch",
                                    IOException("HTTP ${response.code}"),
                                    "massif" to massif,
                                )
                                Fetch.Failed
                            }
                        }
                    }
                }
            }.getOrDefault(Fetch.Failed)
        }

    /** What a request for a bulletin gave. */
    sealed interface Fetch {
        /** The XML of the answer, to be read ([fr.toolmap.core.avalanche.BulletinReader]). */
        class Xml(
            val bytes: ByteArray,
        ) : Fetch

        /** 404: no bulletin for this massif now (out of season). */
        data object NoBulletin : Fetch

        /** 401 or 403: the key, not the massif, is at fault; no other massif is asked. */
        data class KeyRefused(
            val status: KeyStatus,
        ) : Fetch

        /** No network, server down or another answer: logged, tried again later. */
        data object Failed : Fetch
    }

    companion object {
        private const val HTTP_NOT_FOUND = 404
        const val BASE = "https://public-api.meteofrance.fr/public/DPBRA/v1/"
        const val KEY_HEADER = "apikey"
    }
}
