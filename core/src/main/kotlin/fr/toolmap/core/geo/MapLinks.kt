package fr.toolmap.core.geo

/** The positions carried by the map links of a text, read offline (docs/specs/sans-reseau.md § 2.2, step 1). */
object MapLinks {
    data class Found(
        val positions: List<FoundPosition>,
        val unresolved: UnresolvedLink?,
    )

    fun find(text: String): Found = Found(emptyList(), null)
}
