package fr.toolmap.navigate

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import fr.toolmap.alert.AlertUi
import fr.toolmap.alert.FollowHud
import fr.toolmap.alert.FollowUi
import fr.toolmap.core.alert.FollowKind
import fr.toolmap.core.alert.FollowStatus
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.record.Fix
import fr.toolmap.core.route.GoToProgress
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale
import java.util.TimeZone

/**
 * PNG renders of the guidance pills as they are before P41.6 and P41.7 (`docs/previews/p41-sortie/`): « Vers … » of
 * « Aller vers un point » and « Suivi : … » of « Suivre cette trace », on a plain map colour, by day and by night.
 * Made-up places and times. Skipped unless the folder is given:
 * `./gradlew :app:testDebugUnitTest --tests '*GuidanceRenderTest*' -Ptoolmap.renders=<folder>`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w360dp-h300dp-xxhdpi")
class GuidanceRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()
    private val zone = TimeZone.getDefault()

    /** 12:05 on a winter day, in the zone of the renders. */
    private val now =
        LocalDateTime
            .of(2026, 12, 8, 12, 5)
            .atZone(ZoneId.of(PARIS))
            .toInstant()
            .toEpochMilli()

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
        TimeZone.setDefault(TimeZone.getTimeZone(PARIS))
    }

    @After
    fun tearDown() {
        Locale.setDefault(locale)
        TimeZone.setDefault(zone)
    }

    @Test
    fun goToDay() = renderGoTo(night = false, "goto-day")

    @Test
    fun goToNight() = renderGoTo(night = true, "goto-night")

    @Test
    fun followDay() = renderFollow(night = false, "follow-day")

    @Test
    fun followNight() = renderFollow(night = true, "follow-night")

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder).apply { mkdirs() }
    }

    private fun renderGoTo(
        night: Boolean,
        name: String,
    ) {
        val out = folder()
        val ui =
            GoToUi(
                target = NavTarget(lat = 45.0, lon = 6.0, name = "Pointe de la Combe"),
                position = Fix(lat = 44.99, lon = 5.99, timeMillis = now, accuracyMeters = 5.0),
                progress =
                    GoToProgress(
                        offMeters = 4.0,
                        alongMeters = 2_400.0,
                        remainingMeters = 3_060.0,
                        remainingAscentMeters = 421.0,
                        remainingMillis = 107 * MINUTE,
                        headingDegrees = 40.0,
                        offRoute = false,
                        arrived = false,
                    ),
                askedAtMillis = now - 20_000L,
                nowMillis = now,
            )
        rule.setContent {
            Themed(night) {
                OnMap { TargetHud(ui = ui, mapBearing = 0.0, onStop = {}, onProfile = {}) }
            }
        }
        rule.waitForIdle()
        save(out, name)
    }

    private fun renderFollow(
        night: Boolean,
        name: String,
    ) {
        val out = folder()
        val ui =
            AlertUi(
                follow =
                    FollowUi(
                        kind = FollowKind.TRACK,
                        id = 1L,
                        name = "Tour du Grand Plateau",
                        reversed = false,
                        status =
                            FollowStatus(
                                offMeters = 12.0,
                                alongMeters = 6_300.0,
                                remainingMeters = 8_100.0,
                                totalMeters = 14_400.0,
                                offTrack = false,
                                arrived = false,
                            ),
                    ),
            )
        rule.setContent {
            Themed(night) {
                OnMap { FollowHud(ui = ui, onReverse = {}, onStop = {}, onDismissBanner = {}) }
            }
        }
        rule.waitForIdle()
        save(out, name)
    }

    private fun save(
        out: File,
        name: String,
    ) {
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private companion object {
        const val PARIS = "Europe/Paris"
        const val MINUTE = 60_000L
    }
}

private val MAP = Color(0xFFE4EBCF)

@Composable
private fun Themed(
    night: Boolean,
    content: @Composable () -> Unit,
) {
    ToolMapTheme(darkTheme = night) {
        CompositionLocalProvider(LocalFormats provides Formats(), content = content)
    }
}

/** A plain map colour, the pill near the top as on the map. */
@Composable
private fun OnMap(pill: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(MAP)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp)) { pill() }
    }
}
