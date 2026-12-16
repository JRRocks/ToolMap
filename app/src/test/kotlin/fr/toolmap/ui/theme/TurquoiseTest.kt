package fr.toolmap.ui.theme

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.style.TextDecoration
import fr.toolmap.smsshare.SmsAlertActions
import fr.toolmap.smsshare.SmsAlertCard
import fr.toolmap.smsshare.SmsAlertSettings
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The dark turquoises of the day theme (test version report, § 5, point 22; choice by default of the session,
 * 2026-12-16): two, not three. The text of the chosen chips, which the value pill takes too (« Pente 34 » b,
 * #0B5B57), and the strong accent of the white figures on discs and of the links: #107875, which reads at 4.5:1 or
 * more on white and on the grey of the boxes; the SMS example, which had its own turquoise for that grey, takes the
 * strong accent of the theme.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class TurquoiseTest {
    @get:Rule
    val rule = createComposeRule()

    private var strong = Color.Unspecified
    private var grey = Color.Unspecified
    private var chips = Color.Unspecified
    private var pill = Color.Unspecified

    @Test
    fun `by day the strong accent reads at 4,5 to 1 on white and on the grey of the boxes`() {
        card(dark = false)
        assertTrue(contrast(strong, Color.White) >= AA, "on white: ${contrast(strong, Color.White)}")
        assertTrue(contrast(strong, grey) >= AA, "on the grey of the boxes: ${contrast(strong, grey)}")
    }

    @Test
    fun `by day the link of the SMS example is the strong accent of the theme`() {
        card(dark = false)
        assertEquals(strong, link())
    }

    @Test
    fun `by night the link of the SMS example is the strong accent of the theme`() {
        card(dark = true)
        assertEquals(strong, link())
    }

    @Test
    fun `by day the value pill writes in the turquoise of the chosen chips`() {
        card(dark = false)
        assertEquals(chips, pill)
    }

    /** The settings of « Alerte au groupe aussi par SMS », opened: its example shows the link. */
    private fun card(dark: Boolean) {
        Locale.setDefault(Locale.FRANCE)
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                strong = MaterialTheme.toolMap.strongAccent
                grey = MaterialTheme.colorScheme.surfaceContainerHigh
                chips = MaterialTheme.colorScheme.onSecondaryContainer
                pill = MaterialTheme.toolMap.accentText
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    SmsAlertCard(
                        SmsAlertSettings(),
                        SmsAlertActions(recent = { emptyList() }, setOn = {}, add = { _, _ -> }, remove = {}),
                    )
                }
            }
        }
        rule.onNodeWithText("Alerte au groupe aussi par SMS").performClick()
        rule.waitForIdle()
    }

    /** The colour of the underlined link of the example. */
    private fun link(): Color {
        val node = rule.onNode(hasText("ALERTE ToolMap", substring = true)).fetchSemanticsNode()
        val text = node.config.getOrNull(SemanticsProperties.Text).orEmpty().single()
        return text.spanStyles.single { it.item.textDecoration == TextDecoration.Underline }.item.color
    }

    private fun contrast(
        a: Color,
        b: Color,
    ): Double {
        val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (light + 0.05) / (dark + 0.05)
    }

    private companion object {
        /** WCAG AA for text. */
        const val AA = 4.5
    }
}
