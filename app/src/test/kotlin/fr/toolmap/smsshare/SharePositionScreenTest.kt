package fr.toolmap.smsshare

import android.app.Application
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * « Partager ma position » (P41.9.3, `img/n12-2b.png`): the position of the GPS, the link alone with its length, the
 * recent recipients (invented numbers), and nothing sent from ToolMap itself. Sample position of the spec only.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h760dp-xxhdpi")
class SharePositionScreenTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()

    @Before
    fun setUp() = Locale.setDefault(Locale.FRANCE)

    @After
    fun tearDown() = Locale.setDefault(locale)

    private fun vm(): SharePositionViewModel {
        val vm = SharePositionViewModel(ApplicationProvider.getApplicationContext())
        vm.open()
        return vm
    }

    @Test
    fun `the screen shows the position, the link and its length`() {
        val vm = vm()
        vm.update(
            SharedFix(45.0921, 6.0703, 5.0, 1824.0, true, System.currentTimeMillis() - 20_000),
            locationOff = false,
        )
        vm.pick("Maison", "06 00 00 00 78")
        rule.setContent { ToolMapTheme(darkTheme = false) { SharePositionScreen(vm = vm, onBack = {}) } }
        rule.onNodeWithText("Partager ma position").assertExists()
        rule.onNodeWithText("45.09210, 6.07030").assertExists()
        rule.onNodeWithText("± 5 m · alt. 1824 m · GPS + baromètre · il y a ", substring = true).assertExists()
        rule.onNodeWithText(
            "https://jrrocks.github.io/ToolMap/p#45.09210,6.07030,1824,5,",
            substring = true,
        ).assertExists()
        rule.onNodeWithText("70 caractères · 1 SMS").assertExists()
        rule.onNodeWithText("Maison").assertExists()
        rule.onNodeWithText("06 •• •• •• 78").assertExists()
        rule.onNodeWithText("Choisir dans les contacts").assertExists()
        rule.onNodeWithText("Autre application").assertIsEnabled()
        assertEquals(listOf("06 00 00 00 78"), vm.sendingTo(1_000L))
        // Unticked, then forgotten by a long press.
        rule.onNodeWithText("Maison").performClick()
        assertEquals(emptyList(), vm.sendingTo(2_000L))
        rule.onNodeWithText("Maison").performTouchInput { longClick() }
        rule.waitForIdle()
        assertTrue(vm.ui.value.recipients.isEmpty())
    }

    @Test
    fun `an old position offers the last one known, a position off offers to turn it on`() {
        val vm = vm()
        vm.update(SharedFix(45.0921, 6.0703, null, null, false, System.currentTimeMillis() - 12 * 60_000), false)
        rule.setContent { ToolMapTheme(darkTheme = false) { SharePositionScreen(vm = vm, onBack = {}) } }
        rule.onNodeWithText("Position en attente…").assertExists()
        rule.onNodeWithText("Envoyer la dernière position connue (il y a 12 min)").assertExists()
        vm.update(null, locationOff = true)
        rule.waitForIdle()
        rule.onNodeWithText("Activer la position").performClick()
        assertEquals(1, vm.locationRequests.value)
    }
}
