package fr.toolmap.core.avalanche

/**
 * The page of Météo-France for a massif's bulletin (spec P41, § 5.2): the page of the bulletins of its region, the one
 * N1 gives for the Alps of the North, opened in the browser by « Sur meteofrance.com » of the full bulletin. The
 * regions' addresses follow N1's, not read on the site (closed to the coding session): to check on the phone.
 */
object BulletinPage {
    /** The address of the page of the region of [massif] (numbers of the bulletins, 1 to 74). */
    fun url(massif: Int): String = "https://meteofrance.com/meteo-montagne/${region(massif)}/risques-avalanche"

    /** The region of [massif]: Alpes du Nord (1 to 15), Alpes du Sud (16 to 23), Corse (40, 41), Pyrénées (64 to 74). */
    fun region(massif: Int): String =
        when (massif) {
            in NORTH -> "alpes-du-nord"
            in SOUTH -> "alpes-du-sud"
            in CORSICA -> "corse"
            else -> "pyrenees"
        }

    /** The page of all the bulletins, for a place out of every massif: the root of N1's addresses, not checked. */
    const val GENERAL = "https://meteofrance.com/meteo-montagne"

    private val NORTH = 1..15
    private val SOUTH = 16..23
    private val CORSICA = 40..41
}
