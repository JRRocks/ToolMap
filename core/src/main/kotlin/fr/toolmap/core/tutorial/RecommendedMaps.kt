package fr.toolmap.core.tutorial

import fr.toolmap.core.layers.Workspaces

/** The countries of the welcome's « Changer » (P41.17, `docs/specs/first-launch.md` § 3.3): France first, by default. */
enum class WelcomeCountry { FRANCE, SWITZERLAND, GERMANY, USA, UK, OTHER }

/** The box a country of « Changer » fills on the map, in degrees. */
data class CountryArea(
    val south: Double,
    val west: Double,
    val north: Double,
    val east: Double,
)

/** A map offered by the welcome: a favorite of the app, or a map of the provided or online catalogue. */
sealed interface WelcomeMap {
    /** Stable key of the map, for its name and its line in the app's texts. */
    val key: String

    /** A favorite shipped with the app ([Workspaces.builtin]), applied as from the list of favorites. */
    data class Favorite(
        override val key: String,
        val workspaceId: String,
    ) : WelcomeMap

    /** A map of the catalogue, added to the maps as from « Cartes disponibles ». */
    data class Source(
        override val key: String,
        val sourceId: String,
    ) : WelcomeMap
}

/**
 * The maps the welcome recommends for each country (answer 9 c: France by default, no detection of the country; the
 * others under « Changer »). The first one is « Conseillée ».
 */
object RecommendedMaps {
    val RANDO_ETE = WelcomeMap.Favorite("rando-ete", Workspaces.randoEte.id)
    val RANDO_HIVER = WelcomeMap.Favorite("rando-hiver", Workspaces.randoHiver.id)
    val IGN_MAPS = WelcomeMap.Source("ign-maps", "ign-maps")
    val OSM = WelcomeMap.Source("osm", "osm")
    val OPENTOPOMAP = WelcomeMap.Source("opentopomap", "opentopomap")
    val SWISSTOPO = WelcomeMap.Source("swisstopo", "cat-swisstopo-color")
    val BKG_TOPPLUS = WelcomeMap.Source("bkg-topplus", "cat-bkg-topplus")
    val USGS_TOPO = WelcomeMap.Source("usgs-topo", "cat-usgs-topo")
    val OS_OUTDOOR = WelcomeMap.Source("os-outdoor", "cat-os-outdoor")
    val CYCLOSM = WelcomeMap.Source("cyclosm", "cat-osm-cyclosm")

    /** The country shown first, without asking the phone (answer 9 c). */
    val DEFAULT_COUNTRY = WelcomeCountry.FRANCE

    /** The maps for [country], the recommended one first. */
    fun forCountry(country: WelcomeCountry): List<WelcomeMap> =
        when (country) {
            WelcomeCountry.FRANCE -> listOf(RANDO_ETE, RANDO_HIVER, IGN_MAPS, OSM)
            WelcomeCountry.SWITZERLAND -> listOf(SWISSTOPO, OPENTOPOMAP, OSM)
            WelcomeCountry.GERMANY -> listOf(BKG_TOPPLUS, OPENTOPOMAP, OSM)
            WelcomeCountry.USA -> listOf(USGS_TOPO, OPENTOPOMAP, OSM)
            WelcomeCountry.UK -> listOf(OPENTOPOMAP, OS_OUTDOOR, OSM)
            WelcomeCountry.OTHER -> listOf(OPENTOPOMAP, OSM, CYCLOSM)
        }

    /**
     * Where the map goes when [country] is chosen under « Changer », so that its maps show behind the welcome;
     * `null` for « un autre pays », which keeps the view.
     */
    fun area(country: WelcomeCountry): CountryArea? =
        when (country) {
            WelcomeCountry.FRANCE -> CountryArea(41.3, -5.2, 51.1, 9.6)
            WelcomeCountry.SWITZERLAND -> CountryArea(45.8, 5.9, 47.8, 10.5)
            WelcomeCountry.GERMANY -> CountryArea(47.3, 5.9, 55.1, 15.0)
            WelcomeCountry.USA -> CountryArea(24.5, -125.0, 49.4, -66.9)
            WelcomeCountry.UK -> CountryArea(49.9, -8.2, 58.7, 1.8)
            WelcomeCountry.OTHER -> null
        }

    /** The recommended map of [country], chosen and shown as soon as the welcome opens. */
    fun recommended(country: WelcomeCountry): WelcomeMap = forCountry(country).first()

    /** Every map the welcome can offer, for the checks against the catalogues. */
    val all: List<WelcomeMap> get() = WelcomeCountry.entries.flatMap(::forCountry).distinct()
}
