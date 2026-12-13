package fr.toolmap.core.avalanche

import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.layers.LayerStack
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.cos

/**
 * Which massifs a round of bulletins asks for, and when (spec P41, § 5.4): those on screen when the map opens or comes
 * back to the foreground, if a layer follows the bulletin; those of an offline zone when it is downloaded, and every
 * day towards 16:30 (French time), just after the bulletins of the next day are published.
 */
object BulletinTargets {
    /** Daily round, French time: the bulletins come out towards 16:00. */
    val DAILY_TIME: LocalTime = LocalTime.of(16, 30)

    private const val METERS_PER_DEGREE = 111_320.0

    /** « IGN Pentes (montagne) »: its sheet offers « Selon le bulletin » (spec § 5.9). */
    const val IGN_SLOPES = "ign-pentes"

    /** « SnowBase Map », drawn above the snow line of the bulletin in « Rando Hiver » (spec § 5.9). */
    const val SNOWBASE = "OSMSNOWM"

    /** Whether [stack] shows a layer that follows the bulletin: the risk layer, visible. */
    fun follows(stack: LayerStack): Boolean = stack.layers.any { it.visible && it.sourceId == RiskLayer.SOURCE_ID }

    /**
     * Whether [stack] needs the bulletins of the massifs on screen: the risk layer, or a layer of the user that follows
     * them (« Neige du bulletin », « Selon le bulletin », P41.1.8), visible.
     */
    fun needs(stack: LayerStack): Boolean = stack.layers.any { it.visible && it.followsBulletin } || follows(stack)

    /** The massifs that meet the box (degrees). */
    fun inBox(
        map: MassifMap,
        south: Double,
        west: Double,
        north: Double,
        east: Double,
    ): Set<Int> = map.massifsIn(south, west, north, east).map { it.number }.toSet()

    /** The massifs that meet an offline zone, by its box (a corridor widened by its radius). */
    fun ofZone(
        map: MassifMap,
        shape: ZoneShape,
    ): Set<Int> =
        when (shape) {
            is ZoneShape.Rectangle -> {
                inBox(map, shape.south, shape.west, shape.north, shape.east)
            }

            is ZoneShape.Polygon -> {
                boxOf(map, shape.points, 0.0)
            }

            is ZoneShape.Corridor -> {
                boxOf(map, shape.points, shape.radiusMeters)
            }
        }

    /** The next daily round after [now]: today at [DAILY_TIME] French time if still ahead, else tomorrow. */
    fun nextDaily(now: Instant): Instant {
        val here = now.atZone(AvalancheBulletin.FRENCH_TIME)
        val today = ZonedDateTime.of(here.toLocalDate(), DAILY_TIME, AvalancheBulletin.FRENCH_TIME)
        return (if (today.toInstant().isAfter(now)) today else today.plusDays(1)).toInstant()
    }

    private fun boxOf(
        map: MassifMap,
        points: List<ZoneShape.Point>,
        radiusMeters: Double,
    ): Set<Int> {
        if (points.isEmpty()) return emptySet()
        val south = points.minOf { it.lat }
        val north = points.maxOf { it.lat }
        val dLat = radiusMeters / METERS_PER_DEGREE
        val widest = maxOf(abs(south), abs(north)) + dLat
        val dLon = radiusMeters / (METERS_PER_DEGREE * cos(Math.toRadians(widest.coerceAtMost(89.0))))
        return inBox(
            map,
            south - dLat,
            points.minOf { it.lon } - dLon,
            north + dLat,
            points.maxOf { it.lon } + dLon,
        )
    }
}
