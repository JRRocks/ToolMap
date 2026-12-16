package fr.toolmap.map

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import fr.toolmap.core.altitude.Altitude
import fr.toolmap.core.altitude.AltitudeSource
import fr.toolmap.core.geo.CoordinateSystem
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.record.LiveStats
import fr.toolmap.core.record.RecorderState
import fr.toolmap.core.state.CameraState
import fr.toolmap.data.altitude.AltitudeStatus
import fr.toolmap.record.RecordingChip
import fr.toolmap.record.RecordingUi
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The « Légende » pill in the top right corner (« Pente 35 » : « mettre legend en haut à droite pour libérer de
 * l'espace au centre de l'écran » ; question V1 of the test version, answer a by default, 2026-12-16): on the line of
 * the boxes, under the recording chip when there is one; under the boxes, on the right, when it does not fit beside
 * them (question 13, answer a by default). With a panel of the map open, the buttons of the right stand beside the
 * boxes, under the pill (question 12, answer a by default). The parts are those of the map screen ([MapTopParts]).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "w411dp-h914dp-xhdpi")
class LegendCornerTest {
    @get:Rule
    val rule = createComposeRule()

    private var boxesRight = 0
    private var cornerBottom = 0
    private var chromeTop = 0
    private var chromeRight = 0

    @Test
    fun `the pill takes the top right corner, on the line of the boxes`() {
        show(scale = 1f)
        val boxes = bounds(BOXES)
        val pill = bounds(PILL)
        assertEquals(boxes.top.value, pill.top.value, 0.5f, "on the line of the boxes")
        assertEquals(bounds(TOP).right.value, pill.right.value, 0.5f, "in the corner")
        assertTrue(pill.left >= boxes.right + GAP, "beside the boxes")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `on 360 dp at the text size of 1,3 it still stands beside the boxes`() {
        show(scale = 1.3f)
        val boxes = bounds(BOXES)
        val pill = bounds(PILL)
        assertEquals(boxes.top.value, pill.top.value, 0.5f, "on the line of the boxes")
        assertEquals(bounds(TOP).right.value, pill.right.value, 0.5f, "in the corner")
    }

    @Test
    fun `with a recording the chip keeps its corner and the pill stands under it, on the right`() {
        show(scale = 1f, recording = true)
        val chip = bounds(RECORDING)
        val pill = bounds(PILL)
        val top = bounds(TOP)
        assertEquals(bounds(BOXES).top.value, chip.top.value, 0.5f, "the chip on the line of the boxes")
        assertEquals(top.right.value, chip.right.value, 0.5f, "the chip in the corner")
        assertTrue(pill.top >= chip.bottom, "the pill under the chip: ${pill.top} ${chip.bottom}")
        assertEquals(top.right.value, pill.right.value, 0.5f, "the pill on the right")
    }

    @Test
    @Config(qualifiers = "w320dp-h711dp-xhdpi")
    fun `when it does not fit beside the boxes it goes under them, on the right`() {
        show(scale = 1f)
        val boxes = bounds(BOXES)
        val pill = bounds(PILL)
        assertTrue(pill.top >= boxes.bottom, "under the boxes: ${pill.top} ${boxes.bottom}")
        assertEquals(bounds(TOP).right.value, pill.right.value, 0.5f, "on the right")
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun `in degrees, minutes, seconds at the text size of 1,3 on 360 dp it goes under the boxes, on the right`() {
        show(scale = 1.3f, dms = true)
        val boxes = bounds(BOXES)
        val pill = bounds(PILL)
        assertTrue(pill.top >= boxes.bottom, "under the boxes: ${pill.top} ${boxes.bottom}")
        assertEquals(bounds(TOP).right.value, pill.right.value, 0.5f, "on the right")
    }

    @Test
    fun `with a panel of the map open the buttons of the right stand beside the boxes, under the pill`() {
        show(scale = 1f)
        val gap = px(GAP)
        val room = ChromePlacement.endRoom(boxesRight, 0, cornerBottom, chromeTop, gap)
        val endLeft = chromeRight - px(END_WIDTH)
        assertTrue(ChromePlacement.endBesidePills(room.pillsRight, endLeft, gap), "beside the boxes: $room")
        assertEquals(cornerBottom + gap, room.roomTop, "under the pill")
        assertEquals(boxesRight, room.pillsRight)
    }

    @Test
    fun `with nothing in the corner the buttons rise beside the pills up to the top of the chrome`() {
        val room =
            ChromePlacement.endRoom(
                boxesRight = 360,
                panelsRight = 500,
                cornerBottom = 0,
                chromeTop = 24,
                gap = 16,
            )
        assertEquals(ChromePlacement.EndRoom(pillsRight = 500, roomTop = 24), room)
        assertFalse(ChromePlacement.endBesidePills(room.pillsRight, endLeft = 510, gap = 16))
    }

    private fun show(
        scale: Float,
        recording: Boolean = false,
        dms: Boolean = false,
    ) {
        rule.setContent {
            val formats = if (dms) Formats(coordinates = CoordinateSystem.DMS) else Formats()
            ToolMapTheme {
                val screen = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(screen.density, scale),
                    LocalFormats provides formats,
                ) {
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        Parts(recording)
                    }
                }
            }
        }
        rule.waitForIdle()
    }

    /** As the map screen lays them out and measures them (MapScreen). */
    @Composable
    private fun Parts(recording: Boolean) {
        val density = LocalDensity.current
        MapTopParts(
            boxesModifier =
                Modifier.onGloballyPositioned { boxesRight = it.boundsInRoot().right.roundToInt() },
            boxes = {
                MapInfoBoxes(
                    camera = CameraState(45.97860, 6.95670, 13.0, 0.0),
                    grid = null,
                    mapping = ZoomMapping.forScreen(density.density.toDouble(), 1.0),
                    baseMaxZoom = null,
                    gps = GPS,
                    satellites = null,
                    targetMeters = null,
                    onAltitudeClick = {},
                    modifier = Modifier.testTag(BOXES),
                )
            },
            legendPill = { LegendPill(onClick = {}, Modifier.testTag(PILL)) },
            panels = {},
            cornerModifier =
                Modifier.onGloballyPositioned {
                    cornerBottom = if (it.size.height > 0) it.boundsInRoot().bottom.roundToInt() else 0
                },
            recording = {
                if (recording) {
                    RecordingChip(RECORDING_UI, onPause = {}, onResume = {}, onStop = {}, Modifier.testTag(RECORDING))
                }
            },
            modifier =
                Modifier.testTag(TOP).onGloballyPositioned {
                    val bounds = it.boundsInRoot()
                    chromeTop = bounds.top.roundToInt()
                    chromeRight = bounds.right.roundToInt()
                },
        )
    }

    private fun bounds(tag: String): DpRect = rule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun px(dp: Dp): Int = (dp.value * rule.density.density).roundToInt()

    private companion object {
        const val TOP = "top"
        const val BOXES = "boxes"
        const val PILL = "pill"
        const val RECORDING = "recording"

        /** The gap between two parts of the map (MapChromeLayout). */
        val GAP = 8.dp

        /** The column of the buttons of the right: a small floating button. */
        val END_WIDTH = 48.dp

        val GPS =
            AltitudeStatus(
                altitude = Altitude(1802.0, AltitudeSource.BAROMETER, 5.0),
                barometerAvailable = true,
                calibrated = true,
                accuracyMeters = 5.0,
            )

        val RECORDING_UI =
            RecordingUi(
                phase = RecorderState.RECORDING,
                trackId = 1L,
                live =
                    LiveStats(
                        pointCount = 2_400,
                        segmentCount = 1,
                        distanceMeters = 5_230.0,
                        elapsedMillis = 95 * 60_000L,
                        movingMillis = 80 * 60_000L,
                        ascentMeters = 520.0,
                        descentMeters = 50.0,
                        currentSpeedMps = 0.8,
                    ),
            )
    }
}
