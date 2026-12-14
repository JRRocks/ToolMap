package fr.toolmap.ui.theme

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/**
 * A filled button in the red night (P41.16, answer 7 b, `img/code-rouge-bouton.png`): an almost black fill instead of
 * the light primary colour, whose dark text gave 3.0 : 1 under the red filter.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RedNightButtonTest {
    @get:Rule
    val rule = createComposeRule()

    private fun fillOf(
        red: Boolean,
        pill: Boolean,
    ): Int {
        rule.setContent {
            ToolMapTheme(darkTheme = true, redNight = red) {
                val modifier = Modifier.padding(8.dp).size(160.dp, 48.dp).testTag("button")
                if (pill) {
                    PillButton(onClick = {}, modifier = modifier) { Text("OK") }
                } else {
                    Button(onClick = {}, modifier = modifier) { Text("OK") }
                }
            }
        }
        val image = rule.onNodeWithTag("button").captureToImage().asAndroidBitmap()
        // Inside the outline, away from the text: the fill.
        return image.getPixel(image.width / 8, image.height / 2)
    }

    @Test
    fun `a filled button keeps the light primary colour out of the red night`() {
        assertEquals(Color(0xFF7FD6D1).toArgb(), fillOf(red = false, pill = true))
    }

    @Test
    fun `a pill button turns almost black in the red night`() {
        assertEquals(Color(0xFF0B1A20).toArgb(), fillOf(red = true, pill = true))
    }

    @Test
    fun `a square button turns almost black in the red night`() {
        assertEquals(Color(0xFF0B1A20).toArgb(), fillOf(red = true, pill = false))
    }
}
