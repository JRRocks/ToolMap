package fr.toolmap.lora

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import fr.toolmap.core.p2p.MemberStatus
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.share.RadioPrefs
import fr.toolmap.share.RadioSendMode
import fr.toolmap.share.RadioSent
import fr.toolmap.share.RadioView
import fr.toolmap.ui.GroupBlock
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The screens of the radio (P41.11.6, `img/i1-1.png` to `img/i1-5.png`): their words, what each button does; with
 * `-Ptoolmap.renders=<folder>`, their images too.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class RadioScreensRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val connected =
        RadioState(
            prefs = RadioPrefs(associated = true),
            btName = "MeshCore-C3F2A91B07D4",
            model = "T1000-E",
            link = RadioLink.CONNECTED,
            batteryPercent = 82,
            preset = "EU/UK (Narrow)",
        )

    @Test
    fun `without a radio the row is open and asks to associate one`() {
        var asked = 0
        render("i1-1") {
            Page {
                GroupBlock(rows = listOf({ RadioSettingsRow(RadioState(), onAssociate = { asked++ }, onOpen = {}) }))
            }
        }
        rule.onNodeWithText("Aucune radio associée").assertIsDisplayed()
        rule.onNodeWithText("Radio MeshCore 868 MHz, micrologiciel « Companion Bluetooth » 1.15 ou plus récent")
            .assertIsDisplayed()
        rule.onNodeWithText("Associer une radio").performScrollTo().performClick()
        assertEquals(1, asked)
    }

    @Test
    fun `with a radio the row says its name and state and opens its page`() {
        var opened = 0
        render("i1-1b") {
            Page { GroupBlock(rows = listOf({ RadioSettingsRow(connected, onAssociate = {}, onOpen = { opened++ }) })) }
        }
        rule.onNodeWithText("T1000-E · connectée").performClick()
        assertEquals(1, opened)
    }

    @Test
    fun `the page to associate gives the code and the three steps`() {
        var searched = 0
        render("i1-2") { Page { RadioPairContent(onSearch = { searched++ }, problem = null) } }
        rule.onNodeWithText("123456").assertIsDisplayed()
        rule.onNodeWithText("Tapez le code ci-dessus quand Android le demande.").assertIsDisplayed()
        rule.onNodeWithText("Chercher la radio").performScrollTo().performClick()
        assertEquals(1, searched)
    }

    @Test
    fun `the page of the radio says its state, its rhythm and its time on the air`() {
        val modes = ArrayList<RadioSendMode>()
        val intervals = ArrayList<Int>()
        val now = System.currentTimeMillis()
        val paul = member(2, "Paul", now - 60_000)
        render("i1-4") {
            Page {
                RadioPageContent(
                    state = connected,
                    heard = listOf(paul),
                    nowMs = now,
                    actions =
                        RadioPageActions(
                            setMode = { modes += it },
                            setInterval = { intervals += it },
                            setUplink = {},
                            forget = {},
                            allow = {},
                        ),
                )
            }
        }
        rule.onNodeWithText("T1000-E · MeshCore-C3F2A91B07D4").assertIsDisplayed()
        rule.onNodeWithText("Connectée · batterie 82 % · EU/UK (Narrow)").assertIsDisplayed()
        rule
            .onNodeWithText(
                "Une position dure 0,6 s à l'antenne : toutes les 2 min, votre radio émet 19 s par heure, " +
                    "0,5 % de l'heure (limite : 10 %).",
            ).performScrollTo()
            .assertIsDisplayed()
        rule.onNodeWithText("Sans serveur").performClick()
        rule.onNodeWithText("5 min").performClick()
        assertEquals(listOf(RadioSendMode.WITHOUT_SERVER), modes)
        assertEquals(listOf(5), intervals)
    }

    @Test
    fun `the card of the sharing tells what the radio sent and heard`() {
        var relays = 0
        val sent = RadioSent(atMs = System.currentTimeMillis(), lat = 0.0, lon = 0.0, byRelays = false)
        render("i1-5") {
            Page {
                RadioShareCard(
                    RadioView(ready = true, sent = sent, heard = listOf("Paul", "Galaxy A54"), selfByRadio = true),
                    "T1000-E",
                    onRelays = { relays++ },
                    onSettings = {},
                )
            }
        }
        rule.onNodeWithText("Radio LoRa reliée").assertIsDisplayed()
        val line = rule.onNodeWithText("T1000-E : position envoyée", substring = true).fetchSemanticsNode()
        val text = line.config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString()
        assertTrue(text.endsWith(", sans relais ; Paul et Galaxy A54 entendus par la radio."), text)
        rule.onNodeWithText("Envoyer par les relais").performClick()
        assertEquals(1, relays)
    }

    @Test
    fun `the card by night`() {
        val sent = RadioSent(atMs = System.currentTimeMillis(), lat = 0.0, lon = 0.0, byRelays = true)
        render("i1-5-sombre", dark = true) {
            Page {
                RadioShareCard(
                    RadioView(ready = true, sent = sent, heard = listOf("Paul"), selfByRadio = true),
                    "T1000-E",
                    onRelays = {},
                    onSettings = {},
                )
            }
        }
        rule.onNodeWithText("par les relais ; Paul entendu par la radio.", substring = true).assertIsDisplayed()
    }

    private fun member(
        id: Long,
        name: String,
        atMs: Long,
    ) = MemberView(
        id = id,
        name = name,
        color = 0xFF1565C0.toInt(),
        status = MemberStatus.RADIO,
        isSelf = false,
        lastHeardMs = atMs,
        fix = PeerFix(45.1, 6.1, timeSec = atMs / 1000),
        trail = emptyList(),
    )

    @Composable
    private fun Page(content: @Composable () -> Unit) {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }

    private fun render(
        name: String,
        dark: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        Locale.setDefault(Locale.FRANCE)
        rule.mainClock.autoAdvance = false
        rule.setContent { ToolMapTheme(darkTheme = dark) { Surface { content() } } }
        settle()
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        File(folder).mkdirs()
        val bitmap = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        FileOutputStream(File(folder, "c-$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun settle() =
        repeat(SETTLE_STEPS) {
            rule.mainClock.advanceTimeBy(SETTLE_STEP_MS)
            ShadowLooper.idleMainLooper()
        }

    private companion object {
        const val SETTLE_STEPS = 20
        const val SETTLE_STEP_MS = 50L
    }
}
