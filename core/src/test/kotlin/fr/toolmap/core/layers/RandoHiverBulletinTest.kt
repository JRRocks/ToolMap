package fr.toolmap.core.layers

import fr.toolmap.core.avalanche.AvalancheSettings
import fr.toolmap.core.avalanche.BulletinTargets
import fr.toolmap.core.avalanche.RiskLayer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** « Rando Hiver » follows the bulletin while the bulletins are set (P41.1.8.5, spec § 5.9, Q8 answer a). */
class RandoHiverBulletinTest {
    private val winter = Workspaces.randoHiver
    private val following = Workspaces.randoHiverWithBulletin
    private val list = Favorites.list(emptySet(), emptyMap(), emptyList())

    private fun stackOf(favorite: Workspace) = favorite.toStack { true }.stack

    @Test
    fun `with the bulletins set, IGN Pentes and SnowBase Map follow the bulletin, nothing else changes`() {
        val slopes = following.layers.single { it.sourceId == BulletinTargets.IGN_SLOPES }
        val snow = following.layers.single { it.sourceId == BulletinTargets.SNOWBASE }
        assertTrue(slopes.bulletinOpacity)
        assertFalse(slopes.displaySnowLine)
        assertTrue(snow.displaySnowLine)
        assertFalse(snow.bulletinOpacity)
        // The opacity, the zoom range and the « dès 1550 m » stay: they are what is drawn without a valid bulletin.
        assertEquals(0.3f, slopes.opacity)
        assertEquals(13, slopes.displayMinZoom)
        assertEquals(1550, snow.displayMinElevation)
        val others =
            following.layers.filterNot {
                it.sourceId in
                    setOf(BulletinTargets.IGN_SLOPES, BulletinTargets.SNOWBASE)
            }
        assertEquals(
            winter.layers.filterNot {
                it.sourceId in
                    setOf(BulletinTargets.IGN_SLOPES, BulletinTargets.SNOWBASE)
            },
            others,
        )
        assertEquals(winter.id, following.id)
        assertEquals(winter.name, following.name)
    }

    @Test
    fun `the list shows Rando Hiver following the bulletin only while the bulletins are set`() {
        assertSame(list, Favorites.followingBulletins(list, bulletins = false))
        val shown = Favorites.followingBulletins(list, bulletins = true)
        // « Couverture » (ADR-170) has neither IGN Pentes nor SnowBase Map: shown as shipped.
        assertEquals(listOf(Workspaces.randoEte, following, Workspaces.couverture), shown)
    }

    @Test
    fun `the user's version of Rando Hiver keeps what the user saved`() {
        val mine = winter.copy(name = "Mon hiver")
        val shown = Favorites.followingBulletins(Favorites.list(emptySet(), mapOf(mine.id to mine), emptyList()), true)
        assertEquals(mine, shown.single { it.id == winter.id })
    }

    @Test
    fun `applied, it is not modified, and with the risk layer added only that layer is new`() {
        val shown = Favorites.followingBulletins(list, true)
        val stack = stackOf(following)
        assertEquals(following, Favorites.applied(shown, following.id, stack))
        assertNull(Favorites.modified(shown, following.id, stack))
        // Preview 15-calques-A-modifie: « Rando Hiver (modifié) · 6 cartes », only « Ajoutée depuis le favori ».
        val withRisk = stack.add(RiskLayer.SOURCE_ID)
        assertEquals(following, Favorites.modified(shown, following.id, withRisk))
        val change = FavoriteChanges.of(following, withRisk).single()
        assertEquals(FavoriteChange.Added(withRisk.layers.last().id, RiskLayer.SOURCE_ID), change)
    }

    @Test
    fun `following the bulletin is still the shipped preset, not the user's version`() {
        assertTrue(Favorites.isShipped(winter))
        assertTrue(Favorites.isShipped(following))
        assertFalse(Favorites.isOverridden(following))
        assertTrue(Favorites.isOverridden(winter.copy(name = "Mon hiver")))
        // Only « Rando Hiver » follows the bulletin: « Rando été » with its slopes following it is the user's version.
        val summer = Workspaces.randoEte
        val summerFollowing =
            summer.copy(
                layers =
                    summer.layers.map {
                        if (it.sourceId ==
                            BulletinTargets.IGN_SLOPES
                        ) {
                            it.copy(bulletinOpacity = true)
                        } else {
                            it
                        }
                    },
            )
        assertTrue(Favorites.isOverridden(summerFollowing))
        assertFalse(Favorites.isShipped(Workspace(id = "mine", name = "Rando Hiver", layers = winter.layers)))
    }

    @Test
    fun `the bulletins are set when they are switched on with a key`() {
        assertTrue(AvalancheSettings(enabled = true, apiKey = "k").bulletinsSet)
        assertFalse(AvalancheSettings(enabled = false, apiKey = "k").bulletinsSet)
        assertFalse(AvalancheSettings(enabled = true, apiKey = " ").bulletinsSet)
    }
}
