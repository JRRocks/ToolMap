package fr.toolmap

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.tutorial.WelcomeCountry
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.map.GuidePanel
import fr.toolmap.settings.FakePressureSource
import fr.toolmap.settings.SettingsCategory
import fr.toolmap.settings.SettingsScreen
import fr.toolmap.settings.SettingsViewModel
import fr.toolmap.tutorial.CountryList
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import okhttp3.OkHttpClient
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * The screens of P41.16 and P41.17 that the tutorial renders do not cover, in the dark theme with a text 1.3 times
 * larger, as on the user's phone (2026-12-14): the list of « Changer », the guide and the pages of the settings that
 * the red night changed. Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*DarkLargeRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h1400dp-xhdpi")
class DarkLargeRenderTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun countryList() =
        shoot("dark13-country-list") {
            Box(Modifier.fillMaxSize().background(Color(0xFF243038)), contentAlignment = Alignment.Center) {
                CountryList(current = WelcomeCountry.FRANCE, onChoose = {}, onDismiss = {})
            }
        }

    @Test
    fun guide() =
        shoot("dark13-guide") {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                GuidePanel(
                    maxHeight = 1200.dp,
                    onStep = {},
                    onClose = {},
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

    @Test
    fun displaySettings() = settings("dark13-settings-display", SettingsCategory.DISPLAY)

    @Test
    fun canvasSettings() = settings("dark13-settings-canvas", SettingsCategory.CANVAS)

    private fun settings(
        name: String,
        category: SettingsCategory,
    ) {
        // The settings with what the other functions of P41 gave them (bulletins of the slope, the barometer): the
        // version for the phone joins them all (P41, version d'essai).
        val vm =
            SettingsViewModel(
                SettingsStore(File.createTempFile("settings", ".json").apply { delete() }),
                BraClient(OkHttpClient()),
                FakePressureSource(available = true),
            )
        // The night on, so that the settings of the red show.
        vm.update { it.copy(maps = it.maps.copy(nightMode = true)) }
        vm.category = category
        shoot(name) {
            val settings: AppSettings by vm.settings.collectAsState()
            CompositionLocalProvider(LocalAppSettings provides settings, LocalFormats provides Formats(settings)) {
                SettingsScreen(vm = vm, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {})
            }
        }
    }

    private fun shoot(
        name: String,
        content: @Composable () -> Unit,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        val out = File(folder).apply { mkdirs() }
        RuntimeEnvironment.setFontScale(LARGE)
        rule.setContent {
            ToolMapTheme(darkTheme = true) {
                Box(Modifier.fillMaxSize().background(Color(0xFF0E1A20))) { content() }
            }
        }
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val LARGE = 1.3f
    }
}
