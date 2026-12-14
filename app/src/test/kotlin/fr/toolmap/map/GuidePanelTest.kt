package fr.toolmap.map

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import fr.toolmap.core.tutorial.TutorialStep
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

/** « Guide », the page « Où est quoi » (P41.17.5, answer 15 a, aperçu `g-a`). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class GuidePanelTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val steps = mutableListOf<TutorialStep>()
    private var closed = 0

    private fun setContent() {
        rule.setContent {
            GuidePanel(maxHeight = 2000.dp, onStep = { steps += it }, onClose = { closed++ })
        }
    }

    @Test
    fun `the guide lists the six functions with their paths, ending at the night mode`() {
        setContent()
        rule.onNodeWithText("Guide").assertExists()
        rule.onNodeWithText("Où trouver ce que ToolMap ajoute").assertExists()
        for ((title, path) in listOf(
            "Imprimer à l'échelle" to "Menu ▸ Imprimer",
            "Partager sa position" to "Position ▸ Partage de position",
            "Cartes selon l'altitude" to "Cartes ▸ une carte ▸ Conditions d'affichage",
            "Mélanger les cartes" to "Cartes ▸ une carte ▸ Couleurs",
            "Croquis" to "Traces ▸ Croquis",
            "Mode nuit rouge" to "Menu ▸ Mode nuit",
        )) {
            rule.onNodeWithText(title).performScrollTo().assertExists()
            rule.onNodeWithText(path).assertExists()
        }
        rule.onAllNodesWithText("C'est tout !").assertCountEquals(0)
    }

    @Test
    fun `a line plays its step, the cross closes`() {
        setContent()
        rule.onNodeWithText("Croquis").performScrollTo().performClick()
        rule.onNodeWithText("Imprimer à l'échelle").performScrollTo().performClick()
        assertEquals(listOf(TutorialStep.SKETCH, TutorialStep.PRINT), steps)
        rule.onNodeWithContentDescription("Fermer").performClick()
        assertEquals(1, closed)
    }
}
