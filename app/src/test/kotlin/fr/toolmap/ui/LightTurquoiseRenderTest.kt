package fr.toolmap.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import fr.toolmap.core.geo.PositionExtractor
import fr.toolmap.map.ReceivedLayers
import fr.toolmap.received.LocalSheetsInPlace
import fr.toolmap.received.ReceivedOverlay
import fr.toolmap.received.ReceivedText
import fr.toolmap.smsshare.SharePositionScreen
import fr.toolmap.smsshare.SharePositionViewModel
import fr.toolmap.smsshare.SharedFix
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
 * The darker teal of the light theme (q-contraste-turquoise, B): numbered discs of the list, markers of the map, link of
 * the SMS. Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*LightTurquoiseRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h800dp-xhdpi")
class LightTurquoiseRenderTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun list() {
        val text = "Parking 45.0921, 6.0703 · télésiège 45.0945, 6.0738"
        val received = ReceivedText(text, PositionExtractor.extract(text), selected = null, serial = 1)
        render("light-sheet-list") {
            CompositionLocalProvider(LocalSheetsInPlace provides true) {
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
                )
            }
        }
    }

    @Test
    fun share() {
        val vm = SharePositionViewModel(ApplicationProvider.getApplicationContext())
        vm.open()
        vm.update(SharedFix(45.0921, 6.0703, 5.0, 1824.0, true, System.currentTimeMillis() - 20_000), false)
        render("light-share") { SharePositionScreen(vm = vm, onBack = {}) }
    }

    @Test
    fun markers() =
        render("light-markers") {
            Row(
                Modifier.background(Color(0xFFCFE1C4)).padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                for (n in 1..2) Image(ReceivedLayers.numbered(n, strong = false).asImageBitmap(), null)
                for (n in 1..2) Image(ReceivedLayers.numbered(n, strong = true).asImageBitmap(), null)
            }
        }

    private fun render(
        name: String,
        content: @Composable () -> Unit,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        Locale.setDefault(Locale.FRANCE)
        rule.mainClock.autoAdvance = false
        rule.setContent { ToolMapTheme(darkTheme = false) { Surface { content() } } }
        repeat(SETTLE_STEPS) {
            rule.mainClock.advanceTimeBy(SETTLE_STEP_MS)
            ShadowLooper.idleMainLooper()
        }
        File(folder).mkdirs()
        val roots = rule.onAllNodes(isRoot()).fetchSemanticsNodes().size
        for (i in 0 until roots) {
            val bitmap = rule.onAllNodes(isRoot())[i].captureToImage().asAndroidBitmap()
            FileOutputStream(File(folder, "$name-$i.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private companion object {
        const val SETTLE_STEPS = 40
        const val SETTLE_STEP_MS = 50L
    }
}
