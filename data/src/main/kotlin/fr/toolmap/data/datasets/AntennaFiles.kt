package fr.toolmap.data.datasets

import android.database.sqlite.SQLiteException
import fr.toolmap.core.datalayer.LonLatBox
import fr.toolmap.core.network.AntennaFormatException
import fr.toolmap.core.network.AntennaSite
import fr.toolmap.core.network.DataReleases
import fr.toolmap.core.problem.Problems
import fr.toolmap.data.tiles.TileInterceptor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

/**
 * The France file of the antennas (P41.12.2, spec § 2.1): downloaded once, in full, from the newest release
 * `donnees-anfr-<date>` of the public repository, as soon as the « Réseau mobile » layer is in the stack and the app
 * online; then, when the file is more than a month old, looked for again once a day, on a network that is not metered
 * only (spec § 6 : « Rien ne se met à jour tout seul en données mobiles »). A failure waits an hour. Blocking: called
 * off the main thread.
 */
class AntennaFiles(
    private val store: () -> AntennaStore,
    private val client: OkHttpClient,
    private val isOffline: () -> Boolean,
    private val isMetered: () -> Boolean,
    private val now: () -> Long = System::currentTimeMillis,
    private val apiUrl: String = DataReleases.API_URL,
) {
    @Volatile private var failedAt: Long? = null
    private val changes = MutableStateFlow(0L)

    /** Goes up each time a new file is in place: the layer redraws, the sheet reads its date again. */
    val version: StateFlow<Long> = changes.asStateFlow()

    /** The date of the file of the ANFR on the device, or `null` before the first download. */
    fun fileDate(): LocalDate? = store().fileDate()

    /** What the file weighs on the device (« Stockage », spec § 6). */
    fun bytes(): Long = store().bytes()

    /** The supports of the file in [box] (none before the first download). */
    fun sitesIn(box: LonLatBox): List<AntennaSite> = store().sitesIn(box)

    /**
     * Downloads the file when it is missing or due; returns true when a new one is in place. [force] (« Mettre à jour »
     * of the user, spec § 6) looks for a newer one now, on any network.
     */
    @Synchronized
    fun ensure(force: Boolean = false): Boolean {
        if (isOffline()) return false
        val time = now()
        if (!force && failedAt?.let { time - it < RETRY_MILLIS } == true) return false
        val s = store()
        val date = s.fileDate()
        if (date != null && !force) {
            val age = ChronoUnit.DAYS.between(date, Instant.ofEpochMilli(time).atOffset(ZoneOffset.UTC).toLocalDate())
            if (age < MAX_AGE_DAYS || isMetered()) return false
            if (time - (s.checkedAt() ?: 0L) < DAY_MILLIS) return false
        }
        return try {
            val release =
                DataReleases.newest(
                    get(apiUrl).use {
                        it.body?.string() ?: throw IOException("empty answer")
                    },
                )
            when {
                release == null -> {
                    Problems.expected("donnees.reseau.release", AntennaFormatException("no antenna release"))
                    failedAt = time
                    false
                }

                release.tag == s.tag() -> {
                    s.setCheckedAt(time)
                    false
                }

                else -> {
                    get(release.url).use {
                        s.import(it.body?.byteStream() ?: throw IOException("empty file"), release.tag, time)
                    }
                    changes.value = time
                    true
                }
            }
        } catch (e: IOException) {
            failedAt = time
            Problems.expected("donnees.reseau.telechargement", e)
            false
        } catch (e: AntennaFormatException) {
            failedAt = time
            Problems.expected("donnees.reseau.format", e)
            false
        } catch (e: SQLiteException) {
            // The base could not be written (full storage): the previous file stays.
            failedAt = time
            Problems.expected("donnees.reseau.ecriture", e)
            false
        }
    }

    private fun get(url: String): Response {
        val request = Request.Builder().url(url).header("User-Agent", TileInterceptor.DEFAULT_USER_AGENT).build()
        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            response.close()
            throw IOException("HTTP ${response.code}")
        }
        return response
    }

    companion object {
        const val MAX_AGE_DAYS = 31L
        private const val DAY_MILLIS = 24L * 3600 * 1000
        private const val RETRY_MILLIS = 3600L * 1000
    }
}
