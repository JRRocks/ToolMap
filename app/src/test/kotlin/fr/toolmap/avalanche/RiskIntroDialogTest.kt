package fr.toolmap.avalanche

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import fr.toolmap.DarkLargeText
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
 * The window of the first activation of the risk layer (P41.1.7.5.5, aperçu `16-icones-B`): its sentences with the
 * minimum slope set, the frame of the full bulletin, Annuler and Afficher; with `-Ptoolmap.renders=<folder>`, its render.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class RiskIntroDialogTest {
    @get:Rule
    val rule = createComposeRule()

    private val touched = mutableListOf<String>()

    private fun show(minSlope: Int = 30) {
        rule.setContent {
            ToolMapTheme {
                RiskIntroDialog(
                    minSlope = minSlope,
                    onBulletin = { touched += "bulletin" },
                    onShow = { touched += "show" },
                    onDismiss = { touched += "cancel" },
                )
            }
        }
    }

    @Test
    fun `the sentences say the minimum slope and that a slope without colour is not safe`() {
        show(minSlope = 28)
        rule
            .onNodeWithText(
                "Cette couche colore les pentes de 28°\u00A0et plus selon le bulletin de Météo-France de leur " +
                    "massif et de leur altitude.",
            ).assertExists()
        rule
            .onNodeWithText(
                "Une pente sans couleur n'est pas sûre\u00A0: le bulletin ne voit ni les plaques locales ni la " +
                    "neige du jour, et le relief est calculé au pas de 30\u00A0m.",
            ).assertExists()
    }

    @Test
    fun `the frame opens the bulletin, Afficher and Annuler answer`() {
        show()
        rule.onNodeWithText("Lisez le bulletin complet avant de partir.").performClick()
        rule.onNodeWithText("Afficher").performClick()
        rule.onNodeWithText("Annuler").performClick()
        assertEquals(listOf("bulletin", "show", "cancel"), touched)
    }

    @Test
    fun render() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        show()
        rule.waitForIdle()
        val bitmap = rule.onNode(isDialog()).captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "48-premiere-activation.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    /** Dark theme, text 1.3 times larger (the user's phone, 2026-12-14). */
    @Test
    @Config(qualifiers = "w320dp-h914dp-night-xhdpi")
    fun darkLargeIntro() {
        DarkLargeText.largeText()
        show()
        DarkLargeText.save(rule, "premiere-activation", dialog = true)
    }
}
