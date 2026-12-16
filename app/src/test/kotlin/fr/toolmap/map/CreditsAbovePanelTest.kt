package fr.toolmap.map

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertTrue

/**
 * The credits stand above a panel of the map from the image the panel opens in (essai du 2026-12-15, D2: after a
 * change of theme or of text size, « © OSM · ANFR » stood half under the bottom of « Réseau affiché » until they faded,
 * the image held while the new map was set up). The panel reports its height while it is measured; the credits read it
 * where they are placed, in the same pass, as `MapScreen` gives it to [MapBottomChrome]. Read when the chrome is
 * composed, as before, the height came one image late: in the image where the panel opens, the credits were under it.
 * Pixels are dp here (density 1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w400dp-h800dp")
class CreditsAbovePanelTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `the credits stand above the panel in the image it opens in`() {
        val (credits, panel) = firstImage(readWhenPlaced = true)
        assertTrue(credits.bottom <= panel.top, "credits $credits under the panel $panel")
    }

    @Test
    fun `read when the chrome is composed the height came one image late`() {
        val (credits, panel) = firstImage(readWhenPlaced = false)
        assertTrue(credits.overlaps(panel), "credits $credits clear of the panel $panel")
    }

    @Test
    fun `the credits stand above the panel in the image it grows in`() {
        // Essai de la 0.4.1214 (D2 bis): after a change of theme, « Réseau mobile » open, what the panel says arrives
        // later (the network at the centre, the ARCEP notice) and makes it taller; the credits must follow at once.
        val (credits, panel) = grownImage(forChrome = true)
        assertTrue(credits.bottom <= panel.top, "credits $credits under the panel $panel")
    }

    @Test
    fun `with a plain onSizeChanged the credits followed the panel that grows one image late`() {
        val (credits, panel) = grownImage(forChrome = false)
        assertTrue(credits.overlaps(panel), "credits $credits clear of the panel $panel")
    }

    /** The bounds of the credits and of the panel in the image where the open panel grows, the clock stopped after. */
    private fun grownImage(forChrome: Boolean): Pair<Rect, Rect> {
        var tall by mutableStateOf(false)
        var credits: Rect? = null
        var panel: Rect? = null
        rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                var panelHeight by remember { mutableIntStateOf(0) }
                val density = LocalDensity.current
                Box(Modifier.size(400.dp, 800.dp)) {
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        MapBottomChrome(
                            attribution = {
                                Box(Modifier.size(200.dp, 16.dp).onGloballyPositioned { credits = it.boundsInRoot() })
                            },
                            bar = { Box(Modifier.size(376.dp, BAR)) },
                            end = { },
                            lift = { with(density) { panelHeight.toDp() } + PANEL_GAP },
                        )
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp)
                            .padding(bottom = BAR + PANEL_GAP)
                            .then(
                                if (forChrome) {
                                    Modifier.onHeightForChrome { panelHeight = it }
                                } else {
                                    Modifier.onSizeChanged { panelHeight = it.height }
                                },
                            ).onGloballyPositioned { panel = it.boundsInRoot() },
                    ) {
                        // The content of the panel, which grows when its facts arrive.
                        Box(Modifier.size(376.dp, if (tall) 360.dp else 300.dp))
                    }
                }
            }
        }
        repeat(3) { rule.mainClock.advanceTimeByFrame() }
        rule.runOnUiThread {
            tall = true
            Snapshot.sendApplyNotifications()
        }
        rule.mainClock.advanceTimeByFrame()
        return rule.runOnUiThread { checkNotNull(credits) to checkNotNull(panel) }
    }

    /** The bounds of the credits and of the panel in the image where the panel opens, the clock stopped after it. */
    private fun firstImage(readWhenPlaced: Boolean): Pair<Rect, Rect> {
        var open by mutableStateOf(false)
        // Where each one stands after the last pass that placed it.
        var credits: Rect? = null
        var panel: Rect? = null
        rule.mainClock.autoAdvance = false
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                var panelHeight by remember { mutableIntStateOf(0) }
                val density = LocalDensity.current
                val shown = open
                // As `MapScreen` did before: the height read in the composition, here 0 in the image the panel opens in.
                val composed = if (shown) with(density) { panelHeight.toDp() } + PANEL_GAP else 0.dp
                Box(Modifier.size(400.dp, 800.dp)) {
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        MapBottomChrome(
                            attribution = {
                                Box(Modifier.size(200.dp, 16.dp).onGloballyPositioned { credits = it.boundsInRoot() })
                            },
                            bar = { Box(Modifier.size(376.dp, BAR)) },
                            end = { },
                            lift =
                                if (readWhenPlaced) {
                                    { if (shown) with(density) { panelHeight.toDp() } + PANEL_GAP else 0.dp }
                                } else {
                                    { composed }
                                },
                        )
                    }
                    if (shown) {
                        // A panel of the map above the bar (`aboveBarPanel`), reporting its height as it is measured.
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                                .padding(bottom = BAR + PANEL_GAP)
                                .size(376.dp, 300.dp)
                                .onSizeChanged { panelHeight = it.height }
                                .onGloballyPositioned { panel = it.boundsInRoot() },
                        )
                    }
                }
            }
        }
        rule.mainClock.advanceTimeByFrame()
        rule.runOnUiThread {
            open = true
            Snapshot.sendApplyNotifications()
        }
        rule.mainClock.advanceTimeByFrame()
        return rule.runOnUiThread { checkNotNull(credits) to checkNotNull(panel) }
    }

    private companion object {
        val BAR: Dp = 56.dp
        val PANEL_GAP: Dp = 12.dp
    }
}
