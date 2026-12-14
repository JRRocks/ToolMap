package fr.toolmap.core.geo

/**
 * Decodes a full Plus Code (Open Location Code, `8FQ833RC+R4`) to the centre of its area, offline (P41.10,
 * docs/specs/sans-reseau.md § 2.2). Written from the published specification, without a dependency. A short
 * code (`33RC+R4 Grenoble`) needs a place to recover its first digits: it is not read.
 */
object PlusCode {
    private const val ALPHABET = "23456789CFGHJMPQRVWX"
    private const val BASE = 20
    private const val PAIR_LENGTH = 10
    private const val SEPARATOR_AT = 8
    private const val GRID_ROWS = 5
    private const val GRID_COLUMNS = 4

    /** The latitude, then the longitude, of the code's centre; `null` when [code] is not a full Plus Code. */
    fun decode(code: String): Pair<Double, Double>? {
        val upper = code.trim().uppercase()
        if (upper.indexOf('+') != SEPARATOR_AT || upper.lastIndexOf('+') != SEPARATOR_AT) return null
        val digits = upper.removeRange(SEPARATOR_AT, SEPARATOR_AT + 1)
        if (digits.length == SEPARATOR_AT + 1 || digits.length > MAX_DIGITS) return null
        val values = digits.map { ALPHABET.indexOf(it) }
        if (values.any { it < 0 }) return null
        if (values[0] * BASE >= LAT_SPAN || values[1] * BASE >= LON_SPAN) return null
        var lat = -LAT_SPAN / 2.0
        var lon = -LON_SPAN / 2.0
        var size = BASE.toDouble()
        for (i in 0 until minOf(PAIR_LENGTH, values.size) step 2) {
            lat += values[i] * size
            lon += values[i + 1] * size
            size /= BASE
        }
        var latSize = size * BASE
        var lonSize = size * BASE
        for (i in PAIR_LENGTH until values.size) {
            latSize /= GRID_ROWS
            lonSize /= GRID_COLUMNS
            lat += (values[i] / GRID_COLUMNS) * latSize
            lon += (values[i] % GRID_COLUMNS) * lonSize
        }
        return (lat + latSize / 2) to (lon + lonSize / 2)
    }

    private const val LAT_SPAN = 180.0
    private const val LON_SPAN = 360.0
    private const val MAX_DIGITS = 15
}
