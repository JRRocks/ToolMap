package fr.toolmap.smsshare

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import fr.toolmap.core.sms.SmsAlertCancel
import fr.toolmap.core.sms.SmsAlertLine
import fr.toolmap.core.sms.SmsRecipient
import fr.toolmap.share.OwnAlertCard
import fr.toolmap.ui.GroupBlock
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * « Alerte au groupe aussi par SMS » (P41.9.5): the setting and the card of the alert in progress, with made-up contacts.
 * The renders (`-Ptoolmap.renders=<folder>`) are compared with `docs/previews/p41-sans-reseau/img/n12-8*.png`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class SmsAlertSettingsTest {
    @get:Rule
    val rule = createComposeRule()

    private val home = SmsRecipient("Maison", "0600000078", null)
    private val hut = SmsRecipient("Gardien du refuge", "0400000080", null)

    private class Calls {
        val on = mutableListOf<Boolean>()
        val added = mutableListOf<String>()
        val removed = mutableListOf<String>()
    }

    private fun content(
        settings: SmsAlertSettings,
        calls: Calls = Calls(),
        recent: List<SmsRecipient> = emptyList(),
        dark: Boolean = false,
    ) {
        Locale.setDefault(Locale.FRANCE)
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                // As in the settings of the sharing: a block on the page's background (n12-8).
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                        GroupBlock(
                            rows =
                                listOf({
                                    SmsAlertCard(
                                        settings,
                                        SmsAlertActions(
                                            recent = { recent },
                                            setOn = { calls.on += it },
                                            add = { _, number -> calls.added += number },
                                            remove = { calls.removed += it },
                                        ),
                                    )
                                }),
                        )
                    }
                }
            }
        }
        rule.onNodeWithText("Alerte au groupe aussi par SMS").performClick()
        rule.waitForIdle()
    }

    @Test
    fun `off by default, and the switch stays off without a contact`() {
        val calls = Calls()
        content(SmsAlertSettings(), calls)
        rule.onNodeWithText("Désactivé").assertIsDisplayed()
        rule.onNode(isToggleable()).performClick()
        rule.onNodeWithText("Choisissez au moins un contact").assertIsDisplayed()
        assertTrue(calls.on.isEmpty())
    }

    @Test
    fun `recent contacts offered but none ticked keep the switch off, then a tick clears the line`() {
        val calls = Calls()
        content(SmsAlertSettings(), calls, recent = listOf(hut))
        rule.onNode(isToggleable()).performClick()
        rule.onNodeWithText("Choisissez au moins un contact").assertIsDisplayed()
        assertTrue(calls.on.isEmpty())
        rule.onNodeWithText("Gardien du refuge").performClick()
        assertEquals(listOf("0400000080"), calls.added)
    }

    @Test
    fun `the chosen contacts are ticked, masked, and the recent ones offered unticked`() {
        val calls = Calls()
        content(SmsAlertSettings(on = true, contacts = listOf(home)), calls, recent = listOf(hut))
        rule.onNodeWithText("À Maison").assertIsDisplayed()
        rule.onNodeWithText("06 •• •• •• 78").assertIsDisplayed()
        rule.onNodeWithText("Gardien du refuge").performClick()
        assertEquals(listOf("0400000080"), calls.added)
        rule.onNodeWithText("Maison").performClick()
        assertEquals(listOf("0600000078"), calls.removed)
        rule.onNode(isToggleable()).performClick()
        assertEquals(listOf(false), calls.on)
    }

    @Test
    fun `the card of the alert says what became of the SMS`() {
        Locale.setDefault(Locale.FRANCE)
        rule.setContent {
            ToolMapTheme {
                OwnAlertCard(
                    sinceMs = System.currentTimeMillis(),
                    myName = "Pixel 7",
                    onCancel = {},
                    smsLine = SmsAlertLine.Failed(listOf("Gardien du refuge")),
                    smsCancel = { SmsAlertCancel(listOf("Maison"), listOf("Gardien du refuge")) },
                )
            }
        }
        rule.onNodeWithText("SMS non envoyé à Gardien du refuge · nouvel essai").assertIsDisplayed()
    }

    @Test
    fun renderDay() = render("sms-alert-settings-day", dark = false)

    @Test
    fun renderNight() = render("sms-alert-settings-night", dark = true)

    @Test
    fun renderCard() {
        val folder = folder()
        Locale.setDefault(Locale.FRANCE)
        rule.setContent {
            ToolMapTheme {
                Column(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainerLow).padding(16.dp),
                ) {
                    OwnAlertCard(
                        sinceMs = System.currentTimeMillis() - 20_000,
                        myName = "Pixel 7",
                        onCancel = {},
                        smsLine = SmsAlertLine.Sent(listOf("Maison", "Gardien du refuge")),
                    )
                }
            }
        }
        save(folder, "sms-alert-card")
    }

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun render(
        name: String,
        dark: Boolean,
    ) {
        val folder = folder()
        content(SmsAlertSettings(on = true, contacts = listOf(home, hut)), dark = dark)
        save(folder, name)
    }

    private fun save(
        folder: File,
        name: String,
    ) {
        rule.waitForIdle()
        val bitmap = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        FileOutputStream(File(folder, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
