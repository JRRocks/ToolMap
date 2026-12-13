package fr.toolmap.search

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import fr.toolmap.ui.theme.ToolMapTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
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
 * What « Recherche » does with a position received by SMS (P41.10.3, `docs/previews/p41-sans-reseau/img/a4-2d.png` and
 * `a4-3c.png`): the coordinates alone are found, and so are the same coordinates inside a sentence, « Dans le texte :
 * parking » (nothing is sent online: the text is not submitted). Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*ReceivedTextRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h760dp-xxhdpi")
class ReceivedTextRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()
    private var samples: SearchSamples? = null

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        samples?.close()
        Dispatchers.resetMain()
        Locale.setDefault(locale)
    }

    @Test
    fun coordinatesAlone() = render("search-coords-day", "45.0921, 6.0703", found = true)

    @Test
    fun coordinatesInSentence() = render("search-sms-day", "Rdv au parking 45.0921, 6.0703 à 8h", found = true)

    private fun render(
        name: String,
        typed: String,
        found: Boolean,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        val out = File(folder).apply { mkdirs() }
        val s = SearchSamples().also { samples = it }
        // The caret of a focused field blinks for ever: the clock is moved by hand, or the rule would never be idle.
        rule.mainClock.autoAdvance = false
        rule.setContent {
            ToolMapTheme(darkTheme = false) { SearchScreen(vm = s.vm, onBack = {}, onShow = {}, onGoTo = {}) }
        }
        settle()
        s.vm.onQueryChange(typed)
        settle()
        if (found) check(s.vm.ui.value.here.isNotEmpty()) { "nothing found in '$typed'" }
        // Only the screen: Robolectric does not draw the windows of menus and dialogs (compared on the emulator).
        val bitmap = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun settle() {
        repeat(SETTLE_STEPS) {
            rule.mainClock.advanceTimeBy(SETTLE_STEP_MS)
            ShadowLooper.idleMainLooper()
        }
    }

    private companion object {
        const val SETTLE_STEPS = 40
        const val SETTLE_STEP_MS = 50L
    }
}
