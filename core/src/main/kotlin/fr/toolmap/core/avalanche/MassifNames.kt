package fr.toolmap.core.avalanche

/**
 * The names of the massifs of Météo-France, for the tab Massif of « Zone du calque » (P41.2.3), where no bulletin may
 * have been read yet: those of the EAWS regions (CC0 1.0, `micro-regions_names/fr.json`), written as the app writes
 * the names of the bulletins ([RiskSummary.displayName]: « Dévoluy », « Haute-Ariège »).
 */
object MassifNames {
    private val FRANCE: Map<Int, String> =
        mapOf(
            1 to "Chablais",
            2 to "Aravis",
            3 to "Mont-Blanc",
            4 to "Bauges",
            5 to "Beaufortain",
            6 to "Haute-Tarentaise",
            7 to "Chartreuse",
            8 to "Belledonne",
            9 to "Maurienne",
            10 to "Vanoise",
            11 to "Haute-Maurienne",
            12 to "Grandes-Rousses",
            13 to "Thabor",
            14 to "Vercors",
            15 to "Oisans",
            16 to "Pelvoux",
            17 to "Queyras",
            18 to "Dévoluy",
            19 to "Champsaur",
            20 to "Embrunais-Parpaillon",
            21 to "Ubaye",
            22 to "Haut-Var/Haut-Verdon",
            23 to "Mercantour",
            40 to "Cinto-Rotondo",
            41 to "Renoso-Incudine",
            64 to "Pays-Basque",
            65 to "Aspe-Ossau",
            66 to "Haute-Bigorre",
            67 to "Aure-Louron",
            68 to "Luchonnais",
            69 to "Couserans",
            70 to "Haute-Ariège",
            72 to "Orlu St Barthélemy",
            73 to "Capcir-Puymorens",
            74 to "Cerdagne-Canigou",
        )

    /** The name of the massif [number] of Météo-France, or `null` for a number it does not use. */
    fun of(number: Int): String? = FRANCE[number]

    /** The name of the massif of the EAWS region [region] (« FR-03 »: « Mont-Blanc »), or `null` for another one. */
    fun ofRegion(region: String): String? =
        region.takeIf { it.startsWith(FRANCE_PREFIX) }?.removePrefix(FRANCE_PREFIX)?.toIntOrNull()?.let(::of)

    private const val FRANCE_PREFIX = "FR-"
}
