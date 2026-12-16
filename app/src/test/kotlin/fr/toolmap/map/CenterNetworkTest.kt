package fr.toolmap.map

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.toolmap.core.datalayer.NetworkParams.Operator
import fr.toolmap.core.network.CoverageClass
import fr.toolmap.ui.theme.ToolMapTheme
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
 * The network line of the centre point and its options (P41.12.8, spec § 4.8; aperçus 05-point-central-ligne,
 * -options and -pas-calcule).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w400dp-h900dp-xxhdpi")
class CenterNetworkTest {
    @get:Rule
    val rule = createComposeRule()

    private var nearest = 0
    private var computed = 0
    private var settings = 0

    private val good = Operator.entries.associateWith<Operator, CoverageClass?> { CoverageClass.GOOD }
    private val nothing = Operator.entries.associateWith<Operator, CoverageClass?> { null }

    private fun show(
        classes: Map<Operator, CoverageClass?>,
        computeEnabled: Boolean = true,
    ) {
        val network =
            CenterNetwork(
                facts = { _, _ -> CenterNetworkFacts(Operator.FREE, classes) },
                computeBytes = 4_400_000L,
                computeEnabled = computeEnabled,
                generation = 0L,
                onNearest = { nearest++ },
                onCompute = { computed++ },
                onSettings = { settings++ },
            )
        rule.setContent {
            ToolMapTheme {
                Box(
                    Modifier.fillMaxSize().background(Color(0xFFE6E1D3)).padding(12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CenterQuickMenu(
                        lat = 45.09524,
                        lon = 6.07193,
                        terrainElevation = { _, _ -> 1844.0 },
                        terrainSlope = { _, _ -> null },
                        onTarget = {},
                        onWaypoint = {},
                        onMeasure = {},
                        onRelief = {},
                        onCopy = {},
                        onOpenWith = {},
                        network = network,
                    )
                }
            }
        }
        rule.waitUntil(TIMEOUT) {
            rule.onAllNodes(hasText("Free", substring = true)).fetchSemanticsNodes().isNotEmpty() ||
                rule.onAllNodes(hasText("Réseau pas encore calculé ici")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `the line says the operator then every network, and its options open under it`() {
        show(good)
        rule.onNodeWithText("Free : bon · tous les réseaux : bon").assertExists()
        render("code-05-point-central-ligne")
        rule.onNodeWithText("Free : bon · tous les réseaux : bon").performClick()
        rule.onNodeWithText("Réseau le plus proche").assertExists()
        rule.onNodeWithText("Réseau affiché…").assertExists()
        render("code-05-point-central-options")
        rule.onNodeWithText("Tous les opérateurs ici").performClick()
        for (line in listOf("Orange : bon", "SFR : bon", "Bouygues Telecom : bon", "Free : bon")) {
            rule.onNodeWithText(line).assertExists()
        }
    }

    @Test
    fun `Réseau le plus proche and Réseau affiché call their actions`() {
        show(good)
        rule.onNodeWithText("Free : bon · tous les réseaux : bon").performClick()
        rule.onNodeWithText("Réseau le plus proche").performClick()
        assertEquals(1, nearest)
        rule.onNodeWithText("Free : bon · tous les réseaux : bon").performClick()
        rule.onNodeWithText("Réseau affiché…").performClick()
        assertEquals(1, settings)
    }

    @Test
    fun `nothing computed here, the options offer Calculer ici with the weight`() {
        show(nothing)
        rule.onNodeWithText("Réseau pas encore calculé ici").performClick()
        rule.onNodeWithText("Calculer ici · ≈", substring = true).performClick()
        assertEquals(1, computed)
        render("code-05-point-central-pas-calcule")
    }

    @Test
    fun `offline, Calculer ici is greyed`() {
        show(nothing, computeEnabled = false)
        rule.onNodeWithText("Réseau pas encore calculé ici").performClick()
        rule.onNodeWithText("Calculer ici · ≈", substring = true).assertIsNotEnabled()
    }

    private fun render(name: String) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        rule.waitForIdle()
        val out = File(folder).apply { mkdirs() }
        FileOutputStream(File(out, "$name.png")).use {
            rule.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private companion object {
        const val TIMEOUT = 5_000L
    }
}
