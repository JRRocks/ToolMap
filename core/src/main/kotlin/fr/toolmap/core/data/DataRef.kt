package fr.toolmap.core.data

/**
 * The `<server>` of a data layer (P41.12, ADR-171): `toolmap-data:<set>` (`toolmap-data:quietude`). Such a layer has
 * no tile server: the app draws its tiles from the data it keeps (`datasets/`), and they are never stored.
 */
object DataRef {
    const val PREFIX = "toolmap-data:"

    private val SET = Regex("[a-z0-9-]+")

    /** The data set named in [server], or `null` when it is not a data reference (or a malformed one). */
    fun parse(server: String): String? =
        server
            .takeIf { it.startsWith(PREFIX) }
            ?.removePrefix(PREFIX)
            ?.trim()
            ?.takeIf { SET.matches(it) }

    /** The `<server>` value of the data set [set]. */
    fun server(set: String): String {
        require(SET.matches(set)) { "A data set name is made of lower-case letters, digits and dashes: $set" }
        return PREFIX + set
    }
}
