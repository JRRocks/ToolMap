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

    companion object {
        const val BASE = "https://public-api.meteofrance.fr/public/DPBRA/v1/"
        const val KEY_HEADER = "apikey"
    }
}
