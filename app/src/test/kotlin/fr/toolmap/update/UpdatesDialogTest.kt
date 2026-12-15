package fr.toolmap.update

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import fr.toolmap.core.update.AppVersion
import fr.toolmap.core.update.PublishedApk
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertTrue

/**
 * « Mises à jour » outside an offer (P41.18.7): the three states of the aperçus 45, 47 and 49, validated on 2026-12-13
 * (« a, tels quels »), under « 📱 Vous avez la … ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class UpdatesDialogTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun show(ui: UpdateUi) =
        rule.setContent {
            ToolMapTheme { UpdatesDialog(ui, onCheck = {}, onUpdate = {}, onCheckOnLaunch = {}, onDismiss = {}) }
        }

    private fun apk(version: String) =
        PublishedApk(
            requireNotNull(AppVersion.parse(version)),
            "https://example.invalid/a.apk",
            1,
            "2026-12-15T10:00:00Z",
        )

    /** At a font scale of 1.3 (the user's phone), the text stays 12 dp away from its switch, as in the aperçu. */
    @Test
    fun `the on-launch text keeps its distance from the switch`() {
        RuntimeEnvironment.setFontScale(1.3f)
        show(UpdateUi(installed = "0.4.293", latest = apk("0.4.293")))
        val text = rule.onNodeWithText("Rechercher au lancement", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val switch = rule.onNodeWithTag(UPDATES_ON_LAUNCH_SWITCH_TAG, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(switch.left - text.right >= 12.dp, "${switch.left - text.right}")
    }

    @Test
    fun `while checking, the search line and a disabled button`() {
        show(UpdateUi(installed = "0.4.293", checking = true))
        rule.onNodeWithText("Recherche de la dernière version…").assertExists()
        rule.onNodeWithText("Rechercher").assertIsNotEnabled()
    }

    @Test
    fun `GitHub unreachable`() {
        show(UpdateUi(installed = "0.4.293", unreachable = true, latest = apk("0.4.293")))
        rule.onNodeWithText("GitHub ne répond pas").assertExists()
        rule.onNodeWithText("C'est la dernière version").assertDoesNotExist()
    }

    @Test
    fun `the installed version is the newest`() {
        show(UpdateUi(installed = "0.4.293", latest = apk("0.4.293")))
        rule.onNodeWithText("C'est la dernière version").assertExists()
        rule.onNodeWithText("Rechercher").assertExists()
    }

    @Test
    fun `a newer version left out does not say it is the newest`() {
        show(UpdateUi(installed = "0.4.293", latest = apk("0.4.294")))
        rule.onNodeWithText("C'est la dernière version").assertDoesNotExist()
    }
}
