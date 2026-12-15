package fr.toolmap.avalanche

import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.avalanche.RiskSummary
import fr.toolmap.core.datalayer.DataParams
import fr.toolmap.core.datalayer.LegendKind
import fr.toolmap.core.datalayer.LegendSection
import fr.toolmap.core.layers.LayerStack
import fr.toolmap.core.terrain.TerrainMask
import fr.toolmap.data.avalanche.RiskBulletins
import org.junit.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The banner put away by its ✕ goes into the « Légende » pill (answer « Pente 35 », b, aperçu `66-B-range`), even when
 * its layer is the only data layer on screen; the same banner as [BulletinBanner] (`BannerHideTest`), and back out when
 * the level at the centre rises, so that the banner, composed again, keeps the choice up to date.
 */
class BannerLegendTest {
    private val example =
        RiskSummary(
            massif = 3,
            name = "Mont-Blanc",
            levels = setOf(2, 3),
            split = RiskSummary.Split.Altitude(3, 2, 2200),
            aspects = TerrainMask.NW or TerrainMask.N or TerrainMask.NE or TerrainMask.E,
            issued = LocalDateTime.of(2026, 12, 8, 16, 0),
        )
    private val centre = RiskBulletins.Centre(3, example)
    private val risk = LayerStack().add(RiskLayer.SOURCE_ID)
    private val slopes = LayerStack().add(BulletinTargets.IGN_SLOPES).setBulletinOpacity("l1", true)

    private fun section(
        id: String,
        kind: LegendKind,
    ) = LegendSection(id, kind, DataParams.parse(null))

    @Test
    fun `a banner on screen keeps it, and no pill for the risk layer alone`() {
        assertNull(putAwayBanner(risk, centre, BannersHidden()))
        assertFalse(showsLegendPill(listOf(section("l1", LegendKind.RISK)), null))
    }

    @Test
    fun `the banner of the risk layer put away shows the pill, alone on screen`() {
        val away = putAwayBanner(risk, centre, BannersHidden(risk = 3))
        assertEquals("l1", away)
        assertTrue(showsLegendPill(listOf(section("l1", LegendKind.RISK)), away))
    }

    @Test
    fun `the level rising above that of the cross takes it out of the pill`() {
        assertNull(putAwayBanner(risk, centre, BannersHidden(risk = 2)))
    }

    @Test
    fun `IGN Pentes has its own choice`() {
        assertNull(putAwayBanner(slopes, centre, BannersHidden(risk = 5)))
        assertEquals("l1", putAwayBanner(slopes, centre, BannersHidden(slopes = 3)))
    }

    @Test
    fun `the banner is that of the highest layer, as on the map`() {
        // Risk under IGN Pentes « selon le bulletin »: the banner of IGN Pentes shows, the choice of the risk is not its.
        val both = LayerStack().add(RiskLayer.SOURCE_ID).add(BulletinTargets.IGN_SLOPES).setBulletinOpacity("l2", true)
        assertNull(putAwayBanner(both, centre, BannersHidden(risk = 5)))
        assertEquals("l2", putAwayBanner(both, centre, BannersHidden(slopes = 5)))
        assertEquals("l1", putAwayBanner(both.setVisible("l2", false), centre, BannersHidden(risk = 5)))
    }

    @Test
    fun `a grey banner, without a level, stays on screen`() {
        val expired = RiskBulletins.Centre(3, null, expired = LocalDateTime.of(2026, 12, 7, 16, 0))
        assertNull(putAwayBanner(risk, expired, BannersHidden(risk = 5)))
        assertNull(putAwayBanner(risk, null, BannersHidden(risk = 5)))
    }

    @Test
    fun `a layer not drawn at this zoom has no section, so no pill of its own`() {
        assertFalse(showsLegendPill(emptyList(), "l1"))
        // With another data layer, the pill shows anyway (choice 19 a).
        assertTrue(showsLegendPill(listOf(section("l2", LegendKind.NETWORK)), null))
    }
}
