package fr.toolmap.map

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tiles made as high as each other by `IntrinsicSize.Min` (the sheet « Position reçue » of « Sans réseau ») whose names
 * fit their width (`TileLabel`, from the interface): the row asks each name its height before laying it out, which the
 * `BoxWithConstraints` of the name could not answer. Together, the sheet failed to open (version d'essai 0.4.1213). The
 * height a name gives must be the one it then takes: the higher tile is not cut, the other grows to it. Pixels are dp
 * here (density 1).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h800dp")
class TileLabelIntrinsicTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `two names on two lines at 1,3 make both tiles as high as the higher one`() =
        check(fontScale = 1.3f, rowWidth = 360, first = "Enregistrer comme waypoint", second = "Copier les coordonnées")

    @Test
    fun `a name made smaller to fit its tile gives the height it then takes`() =
        check(fontScale = 2f, rowWidth = 160, first = "Verrouiller", second = "Copier les coordonnées")

    /**
     * The same two tiles in a row of [rowWidth] dp, first each at its own height, then as high as each other: the second
     * row takes the height of the higher tile of the first.
     */
    private fun check(
        fontScale: Float,
        rowWidth: Int,
        first: String,
        second: String,
    ) {
        val own = IntArray(2)
        val equal = IntArray(2)
        rule.setContent {
            ToolMapTheme(darkTheme = false) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    Column(Modifier.width(rowWidth.dp)) {
                        ActionTiles {
                            listOf(first, second).forEachIndexed { i, label ->
                                ActionTile(
                                    MenuIcons.Copy,
                                    label,
                                    modifier = Modifier.onSizeChanged { own[i] = it.height },
                                    alignTop = true,
                                ) {}
                            }
                        }
                        ActionTiles(Modifier.height(IntrinsicSize.Min)) {
                            listOf(first, second).forEachIndexed { i, label ->
                                ActionTile(
                                    MenuIcons.Copy,
                                    label,
                                    modifier = Modifier.fillMaxHeight().onSizeChanged { equal[i] = it.height },
                                    alignTop = true,
                                ) {}
                            }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        assertTrue(own.max() > TILE_MIN_DP, "the higher tile ${own.max()} dp is above the least height of a tile")
        assertEquals(equal[0], equal[1], "tiles as high as each other: ${equal.toList()}")
        assertEquals(own.max(), equal[0], "the height of the higher tile ${own.toList()}, not ${equal.toList()}")
    }

    private companion object {
        /** `TILE_HEIGHT`: below it, every tile would be as high without asking its name. */
        const val TILE_MIN_DP = 70
    }
}
