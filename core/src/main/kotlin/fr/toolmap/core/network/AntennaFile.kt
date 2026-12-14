package fr.toolmap.core.network

import fr.toolmap.core.datalayer.NetworkParams
import fr.toolmap.core.problem.catchExpected
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** One system of an operator on a support: « LTE 800 », « 5G NR 3500 », and its azimuths in degrees (none: unknown). */
data class AntennaSystem(
    val label: String,
    val azimuths: List<Int>,
)

/** What one operator has on a support: its systems, and the first date one of them was put in service. */
data class OperatorAntennas(
    val operator: NetworkParams.Operator,
    val since: LocalDate?,
    val systems: List<AntennaSystem>,
)

/** One support of the ANFR (P41.12.2): position, height of the support, place, operators. */
data class AntennaSite(
    val supportId: Long,
    val lat: Double,
    val lon: Double,
    val heightMeters: Double?,
    val place: String,
    val operators: List<OperatorAntennas>,
)

/** The file is not a France file of the antennas of ToolMap, or a version this app does not read. */
class AntennaFormatException(
    message: String,
) : Exception(message)

/**
 * The France file of the antennas (`antennes-france.tsv.gz`, format 1, written by `tools/data/anfr_compact.py`, ADR-172):
 * a header `toolmap-anfr <TAB> 1 <TAB> <date>`, then one line per support. A line that does not read is left out and
 * counted; the caller reports them (`Problems.expected`).
 */
object AntennaFile {
    const val MAGIC = "toolmap-anfr"
    const val VERSION = 1

    /** The date of the data, from the [header] line. @throws AntennaFormatException */
    fun header(header: String?): LocalDate {
        val parts = header?.split('\t').orEmpty()
        if (parts.size < 3 || parts[0] != MAGIC) throw AntennaFormatException("not a ToolMap antenna file")
        if (parts[1].toIntOrNull() != VERSION) throw AntennaFormatException("antenna file version ${parts[1]}")
        return date(parts[2]) ?: throw AntennaFormatException("antenna file without a date")
    }

    /** One support, or `null` when [line] does not read. */
    fun site(line: String): AntennaSite? {
        val parts = line.split('\t')
        if (parts.size != FIELDS) return null
        val id = parts[0].toLongOrNull() ?: return null
        val lat = parts[1].toDoubleOrNull()?.takeIf { it in -90.0..90.0 } ?: return null
        val lon = parts[2].toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: return null
        val height = if (parts[3].isEmpty()) null else parts[3].toDoubleOrNull() ?: return null
        val operators =
            parts[5].split(';').filter { it.isNotEmpty() }.map { operator(it) ?: return null }
        if (operators.isEmpty()) return null
        return AntennaSite(id, lat, lon, height, parts[4], operators)
    }

    private fun operator(text: String): OperatorAntennas? {
        val parts = text.split('|')
        if (parts.size != 3) return null
        val operator =
            NetworkParams.Operator.entries.firstOrNull { it.key == parts[0] && it != NetworkParams.Operator.ALL }
                ?: return null
        val since = if (parts[1].isEmpty()) null else date(parts[1]) ?: return null
        val systems =
            parts[2].split(',').filter { it.isNotEmpty() }.map { system ->
                val slash = system.lastIndexOf('/')
                if (slash <= 0) return null
                val azimuths =
                    system.substring(slash + 1).split('.').filter { it.isNotEmpty() }.map {
                        it.toIntOrNull()?.takeIf { a -> a in 0..359 } ?: return null
                    }
                AntennaSystem(system.substring(0, slash), azimuths)
            }
        if (systems.isEmpty()) return null
        return OperatorAntennas(operator, since, systems)
    }

    /** A date written by the script: one that does not read (a damaged file) is reported, its line left out. */
    private fun date(text: String): LocalDate? =
        if (!ISO_DATE.matches(text)) {
            null
        } else {
            catchExpected("donnees.reseau.date", DateTimeParseException::class) { LocalDate.parse(text) }.getOrNull()
        }

    private val ISO_DATE = Regex("""\d{4}-\d{2}-\d{2}""")

    private const val FIELDS = 6
}
