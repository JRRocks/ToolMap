package fr.toolmap.received

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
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
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** « Ouvrir par défaut » (question 24 B): once, for a position that came through the ToolMap page only. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class OpenByDefaultTest {
    @get:Rule
    val rule = createComposeRule()

    private val page = "https://jrrocks.github.io/ToolMap/p#45.09210,6.07030,1824,5,1796736720"

    @Test
    fun `only a link of the page or its button counts`() {
        assertTrue(OpenByDefault.cameThroughPage(page))
        assertTrue(OpenByDefault.cameThroughPage("toolmap://p?d=45.09210,6.07030"))
        assertFalse(OpenByDefault.cameThroughPage("geo:45.0921,6.0703"))
        assertFalse(OpenByDefault.cameThroughPage("Rdv au parking 45.0921, 6.0703"))
        assertFalse(OpenByDefault.cameThroughPage("toolmap://join?d=x"))
    }

    @Test
    fun `offered once`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        assertFalse(OpenByDefault.offer(context, "geo:45.0921,6.0703"))
        assertTrue(OpenByDefault.offer(context, page))
        assertFalse(OpenByDefault.offer(context, page))
    }

    @Test
    @Config(sdk = [26])
    fun `not before Android 12, where the page has no « Ouvrir par défaut » link to add`() {
        assertFalse(OpenByDefault.offer(ApplicationProvider.getApplicationContext(), page))
    }

    @Test
    fun `« Plus tard » and « Réglages » close the card`() {
        val calls = mutableListOf<String>()
        rule.setContent {
            ToolMapTheme { OpenByDefaultCard(onLater = { calls += "later" }, onSettings = { calls += "settings" }) }
        }
        rule.onNodeWithText("Ouvrir ces liens directement dans ToolMap").assertIsDisplayed()
        rule.onNodeWithText("Plus tard").performClick()
        rule.onNodeWithText("Réglages").performClick()
        assertEquals(listOf("later", "settings"), calls)
    }

    @Test
    fun render() {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        rule.setContent {
            ToolMapTheme {
                Box(Modifier.fillMaxSize().background(Color(0xFF8A9A8A)).padding(12.dp)) {
                    OpenByDefaultCard(onLater = {}, onSettings = {})
                }
            }
        }
        rule.waitForIdle()
        val bitmap = rule.onAllNodes(isRoot())[0].captureToImage().asAndroidBitmap()
        File(folder).mkdirs()
        FileOutputStream(File(folder, "open-by-default.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
