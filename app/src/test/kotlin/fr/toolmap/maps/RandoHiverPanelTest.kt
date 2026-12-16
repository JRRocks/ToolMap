package fr.toolmap.maps

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import fr.toolmap.core.avalanche.RiskLayer
import fr.toolmap.core.layers.Workspaces
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import kotlin.test.assertEquals

/**
 * « Rando Hiver » follows the bulletin while the bulletins are set (P41.1.8.5, aperçus `15-calques-A`,
 * `15-calques-A-modifie`): the grey lines of IGN Pentes and SnowBase Map in « Cartes et calques », and the favorite is
 * « modifié » only once the risk layer is added. With `-Ptoolmap.renders=<folder>`, the render at 2 px per dp.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class RandoHiverPanelTest {
    @get:Rule
    val rule = createComposeRule()

    private val fixture = MapsPanelFixture(builtin = true)

    @After
    fun tearDown() = fixture.close()

    private fun applyRandoHiver(bulletins: Boolean) {
        if (bulletins) fixture.settings.update { it.copy(avalanche = it.avalanche.copy(enabled = true, apiKey = KEY)) }
        val wanted = if (bulletins) Workspaces.randoHiverWithBulletin else Workspaces.randoHiver
        // « Rando Hiver » is the second favourite shipped, before « Couverture » (ADR-170).
        rule.waitUntil(WAIT_MS) { fixture.vm.favorites.value.any { it == wanted } }
        rule.runOnIdle { fixture.vm.applyWorkspace(fixture.vm.favorites.value.first { it.id == wanted.id }) }
    }

    private fun panel() {
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.fillMaxSize().background(MAP)) {
                    val state by fixture.vm.state.collectAsState()
                    MapsRootPanel(
                        state = state,
                        maps = fixture.maps,
                        vm = fixture.vm,
                        actions = MapsRootActions({}, {}, {}, {}),
                        currentZoom = 14.0,
                        maxHeight = 700.dp,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp),
                    )
                }
            }
        }
        rule.waitForIdle()
    }

    @Test
    fun `with the bulletins set, IGN Pentes and SnowBase Map say they follow it, the favorite is not modified`() {
        applyRandoHiver(bulletins = true)
        panel()
        rule.onNodeWithText("selon le bulletin").assertExists()
        rule.onNodeWithText("au-dessus de la neige du bulletin").assertExists()
        rule.onAllNodesWithText("Rando Hiver (modifié)", substring = true).assertCountEquals(0)
        val stack = fixture.vm.state.value.stack
        assertEquals(true, stack.layers.single { it.sourceId == "ign-pentes" }.bulletinOpacity)
        assertEquals(true, stack.layers.single { it.sourceId == "OSMSNOWM" }.displaySnowLine)
    }

    @Test
    fun `with the risk layer added, Rando Hiver is modified and only that layer is new`() {
        applyRandoHiver(bulletins = true)
        rule.runOnIdle { fixture.vm.addLayer(RiskLayer.SOURCE_ID) }
        panel()
        rule.onNodeWithText("Rando Hiver (modifié)", substring = true).assertExists()
        rule.onAllNodesWithText("Ajoutée depuis le favori").assertCountEquals(1)
        rule.onNodeWithText("selon le bulletin").assertExists()
        rule.onNodeWithText("au-dessus de la neige du bulletin").assertExists()
        System.getProperty("toolmap.renders")?.takeIf {
            it.isNotEmpty()
        }?.let { save(it, "53-rando-hiver-modifie.png") }
    }

    @Test
    fun `without the bulletins, Rando Hiver keeps today's settings and no line about the bulletin`() {
        applyRandoHiver(bulletins = false)
        panel()
        rule.onAllNodesWithText("selon le bulletin").assertCountEquals(0)
        rule.onAllNodesWithText("au-dessus de la neige du bulletin").assertCountEquals(0)
        rule.onAllNodesWithText("Rando Hiver (modifié)", substring = true).assertCountEquals(0)
        val stack = fixture.vm.state.value.stack
        assertEquals(false, stack.layers.single { it.sourceId == "ign-pentes" }.bulletinOpacity)
        assertEquals(false, stack.layers.single { it.sourceId == "OSMSNOWM" }.displaySnowLine)
    }

    private fun save(
        folder: String,
        name: String,
    ) {
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, name)).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val KEY = "cle-de-test"
        const val WAIT_MS = 5_000L
        val MAP = Color(0xFFF3EEE4)
    }
}
