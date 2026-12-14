package fr.toolmap.ui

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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import fr.toolmap.core.geo.PositionExtractor
import fr.toolmap.core.sms.SmsAlertLine
import fr.toolmap.core.sms.SmsRecipient
import fr.toolmap.received.LocalSheetsInPlace
import fr.toolmap.received.OpenByDefaultCard
import fr.toolmap.received.ReceivedOverlay
import fr.toolmap.received.ReceivedText
import fr.toolmap.share.OwnAlertCard
import fr.toolmap.share.ServerDownCard
import fr.toolmap.smsshare.SharePositionScreen
import fr.toolmap.smsshare.SharePositionViewModel
import fr.toolmap.smsshare.SharedFix
import fr.toolmap.smsshare.SmsAlertActions
import fr.toolmap.smsshare.SmsAlertCard
import fr.toolmap.smsshare.SmsAlertSettings
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Assume.assumeTrue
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

/**
 * The screens of P41 « sans réseau » in the dark theme with the font at 1.3 (a phone in dark theme, large text): what is
 * unreadable or cut. Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*DarkLargeFontRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h800dp-night-xhdpi")
class DarkLargeFontRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val home = SmsRecipient("Maison", "0600000078", null)
    private val hut = SmsRecipient("Gardien du refuge", "0400000080", null)

    private fun shareScreen(
        name: String,
        fix: Boolean,
        off: Boolean,
    ) {
        val vm = SharePositionViewModel(ApplicationProvider.getApplicationContext())
        vm.open()
        if (fix) vm.update(SharedFix(45.0921, 6.0703, 5.0, 1824.0, true, System.currentTimeMillis() - 20_000), false)
        if (off) vm.update(null, true)
        vm.pick("Maison", "06 00 00 00 78")
        vm.pick("Gardien du refuge", "04 00 00 00 80")
        vm.toggle("04 00 00 00 80")
        render(name) { SharePositionScreen(vm = vm, onBack = {}) }
    }

    @Test
    fun shareFix() = shareScreen("dark-share-fix", fix = true, off = false)

    @Test
    fun shareWaiting() = shareScreen("dark-share-waiting", fix = false, off = false)

    @Test
    fun shareOff() = shareScreen("dark-share-off", fix = true, off = true)

    @Test
    fun cards() =
        render("dark-cards") {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ServerDownCard(3)
                OpenByDefaultCard({}, {})
                val since = System.currentTimeMillis() - 20_000
                OwnAlertCard(since, "Pixel 7", {}, smsLine = SmsAlertLine.Sent(listOf(home.name, hut.name)))
                OwnAlertCard(since, "Pixel 7", {}, smsLine = SmsAlertLine.WaitingNetwork)
                OwnAlertCard(since, "Pixel 7", {}, smsLine = SmsAlertLine.Failed(listOf(hut.name)))
                OwnAlertCard(since, "Pixel 7", {}, smsLine = SmsAlertLine.PositionSent(since))
            }
        }

    private fun smsSetting(
        name: String,
        settings: SmsAlertSettings,
    ) = render(name, open = "Alerte au groupe aussi par SMS") {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            GroupBlock(
                rows =
                    listOf({
                        SmsAlertCard(
                            settings,
                            SmsAlertActions(recent = { listOf(hut) }, setOn = {}, add = {
                                _,
                                _,
                                ->
                            }, remove = {}),
                        )
                    }),
            )
        }
    }

    @Test
    fun smsSettingOn() = smsSetting("dark-sms-setting", SmsAlertSettings(on = true, contacts = listOf(home)))

    @Test
    fun smsSettingOff() = smsSetting("dark-sms-setting-off", SmsAlertSettings())

    private fun sheet(
        name: String,
        text: String,
    ) {
        val found = PositionExtractor.extract(text)
        val received = ReceivedText(text, found, selected = if (found.positions.size == 1) 0 else null, serial = 1)
        render(name) {
            CompositionLocalProvider(LocalSheetsInPlace provides true) { ReceivedOverlayIn(received) }
        }
    }

    @Composable
    private fun ReceivedOverlayIn(received: ReceivedText) =
        ReceivedOverlay(
            received = received,
            from = 45.0800 to 6.0600,
            terrainElevation = { _, _ -> 1824.0 },
            onSelect = {},
            onGoTo = {},
            onSave = {},
            onSaveAll = {},
            onCopy = {},
            onOpenWith = {},
            onOpenLink = {},
            onSearch = {},
            onDismiss = {},
            banner = if (received.text.startsWith("https")) ({ OpenByDefaultCard({}, {}) }) else null,
        )

    @Test
    fun sheetPage() = sheet("dark-sheet-page", "https://jrrocks.github.io/ToolMap/p#45.0921,6.0703,1824,5,1796736720")

    @Test
    fun sheetText() = sheet("dark-sheet-text", "Rdv au parking du télésiège des Marmottes 45.0921, 6.0703 à 8h")

    @Test
    fun sheetList() =
        sheet("dark-sheet-list", "Parking 45.0921, 6.0703 · télésiège 45.0945, 6.0738 · lac 45.0962, 6.0683")

    private fun render(
        name: String,
        open: String? = null,
        content: @Composable () -> Unit,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        Locale.setDefault(Locale.FRANCE)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = FONT_SCALE)) {
                // On the background of the app, as under its Scaffold: the text takes the colour of the theme.
                ToolMapTheme(darkTheme = true) { Surface { content() } }
            }
        }
        settle()
        open?.let {
            rule.onNodeWithText(it).performClick()
            settle()
        }
        val roots = rule.onAllNodes(isRoot()).fetchSemanticsNodes().size
        File(folder).mkdirs()
        for (i in 0 until roots) {
            val bitmap = rule.onAllNodes(isRoot())[i].captureToImage().asAndroidBitmap()
            FileOutputStream(File(folder, "$name-$i.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private fun settle() =
        repeat(SETTLE_STEPS) {
            rule.mainClock.advanceTimeBy(SETTLE_STEP_MS)
            ShadowLooper.idleMainLooper()
        }

    private companion object {
        const val FONT_SCALE = 1.3f
        const val SETTLE_STEPS = 40
        const val SETTLE_STEP_MS = 50L
    }
}
