package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BulletinRead
import fr.toolmap.core.avalanche.BulletinReader
import fr.toolmap.core.avalanche.BulletinSchedule
import fr.toolmap.core.avalanche.KeyStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

/**
 * The avalanche bulletins on the phone (P41.1.6, spec § 5.4 and 5.5): downloads those that [BulletinSchedule] says are
 * due, keeps them in the [store] and gives the layers only bulletins still valid. Nothing is asked while the bulletins
 * are off or without a key; a refused key stops the round, since every massif would be refused.
 */
class BulletinRepository(
    private val client: BraClient,
    private val store: BulletinStore,
    private val settings: () -> AvalancheSettings,
    private val clock: () -> Instant = Instant::now,
) {
    private val lock = Mutex()

    /** The newest bulletin kept of each massif read so far (an empty list: none), for [forMapNow]. */
    private val newest = ConcurrentHashMap<Int, List<BulletinStore.Kept>>()

    /** What a round of [refresh] did. */
    data class Refresh(
        /** The massifs whose bulletin is new. */
        val updated: Set<Int> = emptySet(),
        /** Set when Météo-France refused the key (401 or 403): the round stopped there. */
        val keyRefused: KeyStatus? = null,
    )

    /**
     * Asks the bulletins of [massifs] that are due (the visible massifs, those of the favourites, of an offline zone),
     * or all of them when [force]d (« Réessayer »), then deletes the bulletins older than the days kept.
     */
    suspend fun refresh(
        massifs: Collection<Int>,
        force: Boolean = false,
    ): Refresh {
        val avalanche = settings()
        if (!avalanche.enabled || !avalanche.hasKey) return Refresh()
        return lock.withLock {
            val updated = mutableSetOf<Int>()
            for (massif in massifs.distinct()) {
                val now = clock()
                val known = withContext(Dispatchers.IO) { store.known(massif) }
                if (!force && !BulletinSchedule.shouldRequest(known, now)) continue
                when (val fetch = client.bulletin(avalanche.apiKey, massif)) {
                    is BraClient.Fetch.KeyRefused -> {
                        return@withLock Refresh(updated, fetch.status)
                    }

                    BraClient.Fetch.Failed -> {
                        withContext(Dispatchers.IO) {
                            store.noteRequest(massif, now, foundNone = false)
                        }
                    }

                    BraClient.Fetch.NoBulletin -> {
                        withContext(Dispatchers.IO) {
                            store.noteRequest(massif, now, foundNone = true)
                        }
                    }

                    is BraClient.Fetch.Xml -> {
                        if (keep(massif, fetch.bytes, now)) updated += massif
                    }
                }
            }
            withContext(Dispatchers.IO) { store.prune(clock(), avalanche.keepDays) }
            newest.clear()
            Refresh(updated)
        }
    }

    /** The bulletin of [massif] that may colour the map now; never an expired one. */
    suspend fun forMap(massif: Int): AvalancheBulletin? =
        lock.withLock { withContext(Dispatchers.IO) { store.forMap(massif, clock()) } }

    /**
     * [forMap] for the tile interceptor, on its own threads and without waiting for a round: the newest bulletin of
     * each massif is read once and kept in memory until a round or a purge changes it.
     */
    fun forMapNow(massif: Int): AvalancheBulletin? =
        newestNow(massif)?.takeIf { BulletinSchedule.usableOnMap(it, clock().atZone(AvalancheBulletin.FRENCH_TIME)) }

    /** The newest bulletin kept of [massif], valid or not (the banner says « Bulletin du 7 déc. expiré »). */
    fun newestNow(massif: Int): AvalancheBulletin? =
        // computeIfAbsent, not getOrPut: the tile threads that miss at once wait for one read instead of each reading.
        newest.computeIfAbsent(massif) { listOfNotNull(store.newest(massif)) }.firstOrNull()?.bulletin

    /** Whether the last request of [massif] found no bulletin (out of season, spec § 5.4); read without the lock. */
    fun foundNoneNow(massif: Int): Boolean = store.known(massif).lastFoundNone

    /** The bulletins of [massif] kept, newest first, for the sheet and the full page (« Bulletin d'hier »). */
    suspend fun history(massif: Int): List<BulletinStore.Kept> =
        lock.withLock { withContext(Dispatchers.IO) { store.history(massif) } }

    /** Keeps [bytes] as the newest bulletin of [massif], received now (the testing tools' [BulletinTrial]). */
    suspend fun keepNow(
        massif: Int,
        bytes: ByteArray,
    ): Boolean = lock.withLock { keep(massif, bytes, clock()) }

    /** Reads [bytes] and keeps them when they are a bulletin; true when kept. */
    private suspend fun keep(
        massif: Int,
        bytes: ByteArray,
        now: Instant,
    ): Boolean =
        withContext(Dispatchers.IO) {
            when (val read = BulletinReader.read(bytes)) {
                is BulletinRead.Read -> {
                    store.save(massif, bytes, now)
                    newest.remove(massif)
                    store.noteRequest(massif, now, foundNone = false)
                    true
                }

                is BulletinRead.NoBulletin -> {
                    store.noteRequest(massif, now, foundNone = true)
                    false
                }

                // Reported by the reader (a ticket): tried again after the usual gap, not at once.
                BulletinRead.Unreadable -> {
                    store.noteRequest(massif, now, foundNone = false)
                    false
                }
            }
        }
}
