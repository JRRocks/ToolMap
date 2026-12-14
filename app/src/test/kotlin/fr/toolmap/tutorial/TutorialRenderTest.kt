package fr.toolmap.tutorial

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import fr.toolmap.core.tutorial.RecommendedMaps
import fr.toolmap.core.tutorial.TutorialFlow
import fr.toolmap.core.tutorial.TutorialPanel
import fr.toolmap.core.tutorial.TutorialSteps
import fr.toolmap.core.tutorial.WelcomeCountry
import fr.toolmap.map.LocationMode
import fr.toolmap.map.MainMenuPanel
import fr.toolmap.map.MainMenuState
import fr.toolmap.map.MapBottomBar
import fr.toolmap.ui.theme.ToolMapTheme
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
 * PNG renders of the tutorial (P41.17.3) at the size of the validated previews (411 dp, twice): the welcome (`t0`,
 * `code-t0-sombre`), step 1 (`t1-a`, `code-t1-sombre`) and the end (`t7`). Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*TutorialRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h891dp-xhdpi")
class TutorialRenderTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun welcomeDay() = render(night = false, TutorialFlow.tour(), "tuto-welcome-day")

    @Test
    fun welcomeNight() = render(night = true, TutorialFlow.tour(), "tuto-welcome-night")

    @Test
    fun printDay() = render(night = false, TutorialFlow.tour().copy(index = 0), "tuto-step1-day")

    @Test
    fun printNight() = render(night = true, TutorialFlow.tour().copy(index = 0), "tuto-step1-night")

    @Test
    fun printRed() = render(night = true, TutorialFlow.tour().copy(index = 0), "tuto-step1-red", red = true)

    @Test
    fun endDay() = render(night = false, TutorialFlow.tour().copy(index = 6), "tuto-end-day")

    // The phone of the user is in the dark theme with a larger text (2026-12-14): the same screens at 1.3.
    @Test
    fun welcomeNightLarge() = render(night = true, TutorialFlow.tour(), "dark13-tuto-welcome", scale = LARGE)

    @Test
    fun printNightLarge() =
        render(night = true, TutorialFlow.tour().copy(index = 0), "dark13-tuto-step1", scale = LARGE)

    @Test
    fun endNightLarge() = render(night = true, TutorialFlow.tour().copy(index = 6), "dark13-tuto-end", scale = LARGE)

    @Test
    fun guideLineNightLarge() =
        render(night = true, TutorialFlow.line(TutorialSteps.all().first()), "dark13-tuto-guide-line", scale = LARGE)

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun render(
        night: Boolean,
        flow: TutorialFlow,
        name: String,
        red: Boolean = false,
        scale: Float = 1f,
    ) {
        val out = folder()
        RuntimeEnvironment.setFontScale(scale)
        val targets = TutorialTargets()
        rule.setContent {
            ToolMapTheme(darkTheme = night, redNight = red) {
                CompositionLocalProvider(LocalTutorialTargets provides targets) {
                    Box(Modifier.fillMaxSize().background(Color(0xFFE4EBCF))) {
                        val panel = flow.step?.panel
                        Column(Modifier.align(Alignment.BottomCenter)) {
                            if (panel == TutorialPanel.MENU || panel == TutorialPanel.MENU_MORE) {
                                MainMenuPanel(
                                    state =
                                        MainMenuState(
                                            showCoordinates = true,
                                            measureAllowed = true,
                                            printAllowed = true,
                                        ),
                                    onAction = {},
                                    onCoordinates = {},
                                    maxHeight = 640.dp,
                                    unfoldMore = panel == TutorialPanel.MENU_MORE,
                                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                )
                            }
                            MapBottomBar(
                                locationMode = LocationMode.FREE,
                                tracksOpen = false,
                                positionOpen = false,
                                onMenu = {},
                                onMaps = {},
                                onTracks = {},
                                onPosition = {},
                                onPositionLongPress = {},
                                menuOpen = panel != null,
                            )
                        }
                        TutorialLayer(
                            flow = flow,
                            targets = targets,
                            bottomPadding = 80.dp,
                            welcome =
                                WelcomeState(
                                    country = WelcomeCountry.FRANCE,
                                    chosen = RecommendedMaps.RANDO_ETE,
                                    onChoose = {},
                                    onChangeCountry = {},
                                ),
                            pictureOf = { StepPicture.None },
                            onNoRoom = {},
                            onFlow = {},
                            onGuide = {},
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        /** The font scale of the user's phone, larger than the emulator's (2026-12-14). */
        const val LARGE = 1.3f
    }
}
