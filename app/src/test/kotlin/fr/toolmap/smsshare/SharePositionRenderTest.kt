package fr.toolmap.smsshare

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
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

/**
 * The screen « Partager ma position » drawn for comparison with `docs/previews/p41-sans-reseau/img/n12-2b.png`. Skipped
 * unless the folder is given: `./gradlew :app:testDebugUnitTest --tests '*SharePositionRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class SharePositionRenderTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun day() = render("share-position-day", dark = false)

    @Test
    fun night() = render("share-position-night", dark = true)

    private fun render(
        name: String,
        dark: Boolean,
    ) {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        Locale.setDefault(Locale.FRANCE)
        val vm = SharePositionViewModel(ApplicationProvider.getApplicationContext())
        vm.open()
        vm.update(SharedFix(45.0921, 6.0703, 5.0, 1824.0, true, System.currentTimeMillis() - 20_000), false)
        vm.pick("Maison", "06 00 00 00 78")
        vm.pick("Gardien du refuge", "04 00 00 00 80")
        vm.toggle("04 00 00 00 80")
        rule.setContent { ToolMapTheme(darkTheme = dark) { SharePositionScreen(vm = vm, onBack = {}) } }
        rule.waitForIdle()
        val bitmap = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
