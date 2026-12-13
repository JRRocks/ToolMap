package fr.toolmap.data.tiles

import fr.toolmap.core.avalanche.MassifMap
import fr.toolmap.core.problem.Problems
import fr.toolmap.core.zone.CountryMap
import fr.toolmap.core.zone.ZoneArea
import fr.toolmap.core.zone.ZoneForms
import fr.toolmap.core.zone.ZoneKind
import fr.toolmap.core.zone.ZoneRef
import fr.toolmap.core.zone.ZoneShape
import java.util.concurrent.ConcurrentHashMap

/**
 * The contours behind the zones of the tile URLs (P41.2, spec § 6): the massifs of the bulletins, the countries
 * ([countries], the contours shipped with the app: [CountryMap.WORLD], P41.2.2) and the Croquis zones of the layers on screen
 * ([ZoneForms]). Each zone is cut once, and kept while it is in use.
 */
class ZoneAreas(
    private val massifs: () -> MassifMap = { MassifMap.FRANCE },
    private val countries: (String) -> ZoneShape? = { CountryMap.WORLD.shape(it) },
) {
    private val areas = ConcurrentHashMap<ZoneRef, ZoneArea>()
    private val reported = ConcurrentHashMap.newKeySet<String>()

    /**
     * The zone [ref] names, or `null` when one of its contours is unknown here: the layer is then drawn without its
     * zone, and the bug is reported once per contour (the app wrote a URL it cannot read back).
     */
    fun area(ref: ZoneRef): ZoneArea? {
        areas[ref]?.let { return it }
        val shapes =
            ref.keys.map { key ->
                shape(ref.kind, key) ?: run {
                    if (reported.add("${ref.kind.code}:$key")) {
                        Problems.report(
                            "tiles.zone.unknown",
                            IllegalStateException("Unknown zone contour"),
                            "kind" to ref.kind.name,
                        )
                    }
                    return null
                }
            }
        // The zones of the layers on screen: a handful. Past a bound, start again.
        if (areas.size > MAX_AREAS) areas.clear()
        return ZoneArea(shapes, ref.inside).also { areas[ref] = it }
    }

    private fun shape(
        kind: ZoneKind,
        key: String,
    ): ZoneShape? =
        when (kind) {
            ZoneKind.COUNTRY -> countries(key)
            ZoneKind.MASSIF -> massifs().massifs.firstOrNull { it.region == key }?.let { ZoneShape(it.rings) }
            ZoneKind.FORM -> ZoneForms.shape(key)
        }

    private companion object {
        const val MAX_AREAS = 64
    }
}
