package fr.toolmap.data.avalanche

import fr.toolmap.core.avalanche.AvalancheBulletin
import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BulletinDetails
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.MassifLabels
import fr.toolmap.core.avalanche.MassifMap
import fr.toolmap.core.avalanche.RiskLevels
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.avalanche.SnowCover
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.layers.LayerStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap

/**
 * The rounds of bulletins of the risk layer (P41.1.7.3.3, spec § 5.4) and the [stamp] its tile URLs carry (`bra=`): it
 * changes when a round brings a new bulletin, so that the map asks for the tiles of the layer again.
 *
 * - On screen: when the map opens or comes back to the foreground ([forget]), the massifs on screen if a layer follows
 *   the bulletin; then each massif that comes on screen, once until the next [forget]. The schedule of the repository
 *   ([fr.toolmap.core.avalanche.BulletinSchedule]) decides whether a massif is really asked.
 * - An offline zone, when it is downloaded; every offline zone, each day towards 16:30 ([daily]).
 */
class RiskBulletins(
    private val repository: BulletinRepository,
    private val settings: () -> AvalancheSettings,
    /** The shapes of the offline zones, for the daily round. */
    private val zones: () -> List<ZoneShape>,
    private val massifs: () -> MassifMap = { MassifMap.FRANCE },
    private val clock: () -> Long = System::currentTimeMillis,
) {
    // A new process starts with a new stamp: nothing drawn before can be taken for the tiles of now.
    private val mutableStamp = MutableStateFlow(clock())

    /** The `bra=` of the risk layer's tiles. */
    val stamp: StateFlow<Long> = mutableStamp.asStateFlow()

    /** The massifs asked since the map opened or came back to the foreground. */
    private val asked = ConcurrentHashMap.newKeySet<Int>()

    /** The map opened or came back to the foreground: the massifs on screen are asked again. */
    fun forget() = asked.clear()

    /** The massifs on screen (box in degrees), if [stack] shows a layer that follows the bulletin. */
    suspend fun onScreen(
        stack: LayerStack,
        south: Double,
        west: Double,
        north: Double,
        east: Double,
    ): BulletinRepository.Refresh {
        val avalanche = settings()
        // Without bulletins or a key nothing is marked asked: they are asked as soon as the key is there.
        if (!BulletinTargets.needs(stack) || !avalanche.enabled ||
            !avalanche.hasKey
        ) {
            return BulletinRepository.Refresh()
        }
        val wanted = BulletinTargets.inBox(massifs(), south, west, north, east).filter { asked.add(it) }
        return refresh(wanted)
    }

    /** The massifs of an offline zone just downloaded. */
    suspend fun zone(shape: ZoneShape): BulletinRepository.Refresh = refresh(BulletinTargets.ofZone(massifs(), shape))

    /** « Télécharger chaque jour »: the massifs of every offline zone. */
    suspend fun daily(): BulletinRepository.Refresh {
        if (!settings().dailyDownload) return BulletinRepository.Refresh()
        val map = massifs()
        return refresh(zones().flatMap { BulletinTargets.ofZone(map, it) }.toSortedSet())
    }

    /**
     * The numbers of the massifs on [screen] below the layer's pixel zoom (P41.1.7.4.2, aperçu `10-massifs`): the
     * highest level of the day of each massif with a valid bulletin, placed in the [free] part of the screen, as
     * GeoJSON. Reads the kept bulletins: not on the main thread.
     */
    fun labels(
        screen: MassifLabels.Screen,
        free: MassifLabels.Free,
        density: Float,
    ): String {
        val map = massifs()
        val levels =
            map.massifs
                .mapNotNull { m ->
                    val level = repository.forMapNow(m.number)?.let(RiskLevels::highest) ?: 0
                    if (level > 0) m.number to level else null
                }.toMap()
        return MassifLabels.geoJson(MassifLabels.place(map, levels, screen, free, density))
    }

    /**
     * The massif at the centre of the map and the summary of its valid bulletin (`null`: none valid); without one, the
     * time its newest kept bulletin was issued ([expired]), if any.
     */
    data class Centre(
        val massif: Int,
        val summary: RiskSummary?,
        val expired: LocalDateTime? = null,
        /** The snow cover of the valid bulletin (« Neige du bulletin », P41.1.8.3); null without one. */
        val snow: SnowCover? = null,
        /** Why there is no bulletin to show, when there is neither a valid nor an expired one (§ 5.11). */
        val missing: Missing? = null,
    )

    /**
     * The grey banners without any bulletin (answers « Pente 26 » and « Pente 27 », a): no key set, Météo-France said
     * it has none (out of season), or none ever received.
     */
    enum class Missing { NO_KEY, OUT_OF_SEASON, NEVER }

    /**
     * What the banner of the risk layer says at ([lat], [lon]), the centre of the map (P41.1.7.4.3): `null` outside
     * every massif. Reads the kept bulletins: not on the main thread.
     */
    fun centre(
        lat: Double,
        lon: Double,
    ): Centre? {
        val massif = massifs().massifAt(lat, lon) ?: return null
        val bulletin = repository.forMapNow(massif.number)
        val summary = bulletin?.let(RiskSummary::of)
        if (summary != null) return Centre(massif.number, summary, null, bulletin.snow)
        // Without a key nothing can come: its banner says so first, even over an expired bulletin.
        if (!settings().hasKey) return Centre(massif.number, null, missing = Missing.NO_KEY)
        if (repository.foundNoneNow(massif.number)) return Centre(massif.number, null, missing = Missing.OUT_OF_SEASON)
        val expired = repository.newestNow(massif.number)?.issued
        return Centre(massif.number, null, expired, missing = if (expired == null) Missing.NEVER else null)
    }

    /** The massif under [lat], [lon] (a tap on the map opens its bulletin), null outside every massif. */
    fun massifAt(
        lat: Double,
        lon: Double,
    ): Int? = massifs().massifAt(lat, lon)?.number

    /** What the sheet of a bulletin shows: its [details], when the phone received it, and the [bulletin] itself. */
    data class Sheet(
        val details: BulletinDetails,
        val received: LocalDateTime,
        /** The whole bulletin, for its full page (P41.1.7.5.2): its texts, read off the phone. */
        val bulletin: AvalancheBulletin? = null,
    )

    /** The sheet of the newest bulletin kept of [massif] (valid or not: it says until when), null without one. */
    suspend fun sheet(massif: Int): Sheet? {
        val kept = repository.history(massif).firstOrNull() ?: return null
        val details = BulletinDetails.of(kept.bulletin) ?: return null
        return Sheet(details, LocalDateTime.ofInstant(kept.receivedAt, AvalancheBulletin.FRENCH_TIME), kept.bulletin)
    }

    /** « Réessayer » of the banner without a valid bulletin: [massif] asked now, whatever the schedule says. */
    suspend fun retry(massif: Int): BulletinRepository.Refresh {
        val round = repository.refresh(listOf(massif), force = true)
        if (round.updated.isNotEmpty()) mutableStamp.value = maxOf(clock(), mutableStamp.value + 1)
        return round
    }

    /** The testing tools' bulletin of the Mont-Blanc ([BulletinTrial]) kept as just received; true when kept. */
    suspend fun trial(): Boolean {
        val bytes = BulletinTrial.xml(LocalDateTime.now(AvalancheBulletin.FRENCH_TIME))
        val kept = repository.keepNow(BulletinTrial.MASSIF, bytes)
        if (kept) mutableStamp.value = maxOf(clock(), mutableStamp.value + 1)
        return kept
    }

    private suspend fun refresh(massifs: Collection<Int>): BulletinRepository.Refresh {
        if (massifs.isEmpty()) return BulletinRepository.Refresh()
        val round = repository.refresh(massifs)
        if (round.updated.isNotEmpty()) mutableStamp.value = maxOf(clock(), mutableStamp.value + 1)
        return round
    }
}
