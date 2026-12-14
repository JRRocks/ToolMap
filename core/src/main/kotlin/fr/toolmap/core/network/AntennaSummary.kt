package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams.Operator
import java.time.LocalDate
import java.util.Locale

/**
 * What the map and the sheet of an antenna say of a support of the ANFR (P41.12.5, spec § 4.7, aperçu
 * 06-fiche-antenne): operators grouped by the same generations (« Bouygues Telecom et SFR : 2G, 3G, 4G, 5G »), the
 * sectors, the dates of service, and the points of the map.
 */
object AntennaSummary {
    /** Operators that have the same generations on the support, in alphabetical order. */
    data class Group(
        val operators: List<Operator>,
        val generations: List<Int>,
    )

    /** 2 to 5 for 2G to 5G. */
    fun generationOf(technology: Technology): Int =
        when (technology) {
            Technology.GSM -> 2
            Technology.UMTS -> 3
            Technology.LTE -> 4
            Technology.NR -> 5
        }

    /** The generations an operator has on the support, ascending; systems the layer does not read are left out. */
    fun generations(antennas: OperatorAntennas): List<Int> =
        antennas.systems
            .mapNotNull { RadioModel.system(it.label, it.azimuths)?.technology?.let(::generationOf) }
            .distinct()
            .sorted()

    /**
     * The operators of [site] grouped by generations: the group of [first] (the operator drawn) first, then the others
     * in the alphabetical order of their first operator. An operator with no generation read is left out.
     */
    fun groups(
        site: AntennaSite,
        first: Operator?,
    ): List<Group> =
        site.operators
            .map { it.operator to generations(it) }
            .filter { it.second.isNotEmpty() }
            .groupBy({ it.second }, { it.first })
            .map { (generations, operators) -> Group(operators.distinct().sortedBy { it.name }, generations) }
            .sortedWith(compareBy<Group>({ first == null || first !in it.operators }, { it.operators.first().name }))

    /** The azimuths of the sectors of [site], all systems together, ascending. */
    fun sectors(site: AntennaSite): List<Int> =
        site.operators
            .flatMap { o -> o.systems.flatMap { it.azimuths } }
            .map { Math.floorMod(it, FULL_TURN) }
            .distinct()
            .sorted()

    /** The dates of service: the operator drawn first, then the newest first. */
    fun since(
        site: AntennaSite,
        first: Operator?,
    ): List<Pair<Operator, LocalDate>> =
        site.operators
            .mapNotNull { o -> o.since?.let { o.operator to it } }
            .groupBy({ it.first }, { it.second })
            .map { (operator, dates) -> operator to dates.min() }
            .sortedWith(compareBy({ it.first != first }, { -it.second.toEpochDay() }))

    /** Whether [site] carries [operator] (« Tous les réseaux »: any operator). */
    fun carries(
        site: AntennaSite,
        operator: Operator,
    ): Boolean = operator == Operator.ALL || site.operators.any { it.operator == operator }

    /**
     * The points of the map: one per support, `on` when it carries [operator] (turquoise disc) or not (grey disc),
     * `id` its number for a tap.
     */
    fun geoJson(
        sites: List<AntennaSite>,
        operator: Operator,
    ): String =
        sites.joinToString(",", """{"type":"FeatureCollection","features":[""", "]}") { s ->
            String.format(
                Locale.ROOT,
                """{"type":"Feature","geometry":{"type":"Point","coordinates":[%.6f,%.6f]},""" +
                    """"properties":{"id":%d,"on":%b}}""",
                s.lon,
                s.lat,
                s.supportId,
                carries(s, operator),
            )
        }

    private const val FULL_TURN = 360
}
