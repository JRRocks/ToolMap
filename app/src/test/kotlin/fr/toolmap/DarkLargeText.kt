package fr.toolmap

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import org.junit.Assume.assumeTrue
import org.robolectric.RuntimeEnvironment
import java.io.File
import java.io.FileOutputStream

/**
 * Renders in the dark theme with the text 1.3 times larger, the settings of the user's phone (2026-12-14): a test
 * class adds `@Config(qualifiers = "+night")` to one test, calls [largeText] before its content, then [saveDarkLarge].
 * Only with `-Ptoolmap.renders=<folder>`, to `<folder>/sombre-13/<name>.png`.
 */
internal object DarkLargeText {
    const val FONT_SCALE = 1.3f

    /** Skips the test without the render folder, then sets the font scale; to call before `setContent`. */
    fun largeText() {
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder().isNotEmpty())
        RuntimeEnvironment.setFontScale(FONT_SCALE)
    }

    fun save(
        rule: ComposeContentTestRule,
        name: String,
        dialog: Boolean = false,
    ) {
        rule.waitForIdle()
        val node = if (dialog) rule.onNode(isDialog()) else rule.onRoot()
        val bitmap = node.captureToImage().asAndroidBitmap()
        val out = File(folder(), "sombre-13").apply { mkdirs() }
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun folder() = System.getProperty("toolmap.renders").orEmpty()
}
