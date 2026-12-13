package fr.toolmap.core.tutorial

import fr.toolmap.core.layers.Workspaces
import fr.toolmap.core.maps.OnlineCatalog
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.settings.AppSettingsCodec
import fr.toolmap.core.source.BuiltinSources
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TutorialTest {
    @Test
    fun `France comes first and recommends Rando ete, then Rando Hiver, IGN Cartes and OpenStreetMap`() {
        assertEquals(WelcomeCountry.FRANCE, RecommendedMaps.DEFAULT_COUNTRY)
        val france = RecommendedMaps.forCountry(WelcomeCountry.FRANCE)
        assertEquals(RecommendedMaps.RANDO_ETE, france.first())
        assertEquals(Workspaces.randoEte.id, (france.first() as WelcomeMap.Favorite).workspaceId)
        assertEquals(listOf("rando-ete", "rando-hiver", "ign-maps", "osm"), france.map { it.key })
    }

    @Test
    fun `each country of Changer has its recommended map first`() {
        assertEquals(RecommendedMaps.SWISSTOPO, RecommendedMaps.recommended(WelcomeCountry.SWITZERLAND))
        assertEquals(RecommendedMaps.BKG_TOPPLUS, RecommendedMaps.recommended(WelcomeCountry.GERMANY))
        assertEquals(RecommendedMaps.USGS_TOPO, RecommendedMaps.recommended(WelcomeCountry.USA))
        assertEquals(RecommendedMaps.OPENTOPOMAP, RecommendedMaps.recommended(WelcomeCountry.UK))
        assertEquals(RecommendedMaps.OPENTOPOMAP, RecommendedMaps.recommended(WelcomeCountry.OTHER))
        assertEquals(
            listOf("opentopomap", "os-outdoor", "osm"),
            RecommendedMaps.forCountry(WelcomeCountry.UK).map { it.key },
        )
    }

    @Test
    fun `every map offered exists in the provided or online catalogue, every favorite is a built-in one`() {
        val ids =
            (
                BuiltinSources.load().map { it.id } +
                    OnlineCatalog.load().flatMap { g -> g.entries.map { it.source.id } }
            ).toSet()
        for (map in RecommendedMaps.all) {
            when (map) {
                is WelcomeMap.Source -> assertTrue(map.sourceId in ids, map.sourceId)
                is WelcomeMap.Favorite -> assertTrue(Workspaces.builtin.any { it.id == map.workspaceId })
            }
        }
    }

    @Test
    fun `six steps with the red night, five without it, the end last`() {
        assertEquals(
            listOf(
                TutorialStep.PRINT,
                TutorialStep.SHARE,
                TutorialStep.ELEVATION,
                TutorialStep.COLOURS,
                TutorialStep.SKETCH,
                TutorialStep.RED_NIGHT,
            ),
            TutorialSteps.tour(),
        )
        assertEquals(5, TutorialSteps.tour(redNight = false).size)
        assertFalse(TutorialStep.RED_NIGHT in TutorialSteps.tour(redNight = false))
        assertEquals(TutorialStep.END, TutorialSteps.all().last())
        assertEquals(TutorialSteps.tour(), TutorialSteps.guide())
    }

    @Test
    fun `each step shows the tab of its panel first, and the end the guide line`() {
        for (step in TutorialSteps.all()) {
            assertTrue(step.targets.first().name.startsWith("TAB_"), step.name)
        }
        assertEquals(TutorialTarget.MORE_GUIDE, TutorialStep.END.targets.last())
        assertNull(TutorialStep.END.illustration)
        assertEquals(6, TutorialSteps.tour().mapNotNull { it.illustration }.distinct().size)
    }

    @Test
    fun `the files are taken in the order of the steps and checked by size and hash`() {
        val bytes = "image".toByteArray()
        val a = TutorialAssets.Asset("illus-partage.webp", bytes.size.toLong(), TutorialAssets.sha256(bytes), "©")
        val b = TutorialAssets.Asset("illus-imprimer.webp", 3, "00", "©")
        val files = mapOf(a.name to a, b.name to b)
        assertEquals(listOf(b, a), TutorialAssets.queue(TutorialSteps.tour(), files))
        assertEquals(TutorialAssets.Check.OK, TutorialAssets.check(bytes, a))
        assertEquals(TutorialAssets.Check.TRUNCATED, TutorialAssets.check(bytes.copyOf(3), a))
        assertEquals(TutorialAssets.Check.WRONG_HASH, TutorialAssets.check("imagf".toByteArray(), a))
        assertEquals(
            "https://github.com/JRRocks/ToolMap/releases/download/tuto-1/illus-partage.webp",
            TutorialAssets.url(a),
        )
        // Nothing is published before the user's « oui » on the pictures (P41.17.4).
        assertTrue(TutorialAssets.queue(TutorialSteps.tour()).isEmpty())
    }

    @Test
    fun `the tutorial shows after a first installation only, and once`() {
        assertTrue(FirstLaunch.showTutorial(1000, 1000, welcomeSeen = false))
        assertFalse(FirstLaunch.showTutorial(1000, 2000, welcomeSeen = false))
        assertFalse(FirstLaunch.showTutorial(1000, 1000, welcomeSeen = true))
    }

    @Test
    fun `an old settings file reads with the welcome not seen`() {
        assertFalse(AppSettingsCodec.decodeOrDefault("""{"theme":"DARK"}""").welcomeSeen)
        val seen = AppSettings(welcomeSeen = true)
        assertEquals(seen, AppSettingsCodec.decodeOrDefault(AppSettingsCodec.encode(seen)))
    }

    @Test
    fun `each country of Changer but the last has a box around it`() {
        for (country in WelcomeCountry.entries - WelcomeCountry.OTHER) {
            val area = assertNotNull(RecommendedMaps.area(country), country.name)
            assertTrue(area.south < area.north && area.west < area.east, country.name)
        }
        assertNull(RecommendedMaps.area(WelcomeCountry.OTHER))
        // Bern is in the box of Switzerland.
        val ch = assertNotNull(RecommendedMaps.area(WelcomeCountry.SWITZERLAND))
        assertTrue(46.95 in ch.south..ch.north && 7.45 in ch.west..ch.east)
    }
}
