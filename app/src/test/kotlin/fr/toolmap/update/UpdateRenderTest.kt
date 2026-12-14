package fr.toolmap.update

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import fr.toolmap.core.update.ShareLine
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Assume.assumeTrue
import org.junit.Before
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
 * PNG renders of the screens of the update (P41.18), in the dark theme and with a font scale of 1.3 (the phone of the
 * user, 2026-12-14), for the check of contrasts and cut texts where no emulator is at hand. Skipped unless the folder
 * is given: `./gradlew :app:testDebugUnitTest --tests '*UpdateRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h760dp-night-xxhdpi")
class UpdateRenderTest {
    @get:Rule
    val rule = createComposeRule()

    /** The scale of the whole configuration: the dialogs, in their own window, follow it too. */
    @Before
    fun fontScale() = RuntimeEnvironment.setFontScale(FONT_SCALE)

    @Test
    fun texts() {
        val out = folder()
        rule.setContent { Themed { UpdateTextsScreen(onBack = {}) } }
        rule.waitForIdle()
        save(out, "texts-top")
        rule.onNodeWithText("Notifications").performScrollTo()
        rule.waitForIdle()
        save(out, "texts-bottom")
    }

    @Test
    fun offer() = dialog(SampleDialog.OFFER)

    @Test
    fun checking() = dialog(SampleDialog.CHECKING)

    @Test
    fun unreachable() = dialog(SampleDialog.UNREACHABLE)

    @Test
    fun upToDate() = dialog(SampleDialog.UP_TO_DATE)

    @Test
    fun unfit() = dialog(SampleDialog.UNFIT)

    @Test
    fun permission() = dialog(SampleDialog.PERMISSION)

    @Test
    fun cut() = dialog(SampleDialog.CUT)

    @Test
    fun installing() = dialog(SampleDialog.INSTALLING)

    @Test
    fun held() = dialog(SampleDialog.HELD)

    @Test
    fun notForPhone() = dialog(SampleDialog.NOT_FOR_PHONE)

    @Test
    fun refused() = dialog(SampleDialog.REFUSED)

    private fun dialog(shown: SampleDialog) {
        val out = folder()
        rule.setContent { Themed { UpdateTextsScreen(onBack = {}, shown = shown) } }
        rule.waitForIdle()
        val bitmap = rule.onNode(isDialog()).captureToImage().asAndroidBitmap()
        val name = "dialog-${shown.name.lowercase()}"
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun whatsNew() {
        val out = folder()
        rule.setContent { Themed { WhatsNewScreen(onBack = {}) } }
        rule.waitForIdle()
        save(out, "whatsnew")
    }

    @Test
    fun shareApp() {
        val out = folder()
        rule.setContent { Themed { ShareAppScreen(onBack = {}, line = ShareLine(28, "0.5.0")) } }
        rule.waitForIdle()
        save(out, "share-top")
        rule.onNodeWithText("Envoyer ma version", substring = true).performScrollTo()
        rule.waitForIdle()
        save(out, "share-bottom")
    }

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun save(
        out: File,
        name: String,
    ) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}

@Composable
private fun Themed(content: @Composable () -> Unit) {
    ToolMapTheme(darkTheme = true) {
        CompositionLocalProvider(LocalFormats provides Formats(), content = content)
    }
}

private const val FONT_SCALE = 1.3f
