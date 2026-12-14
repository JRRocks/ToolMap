package fr.toolmap.outing

import android.app.Application
import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fr.toolmap.R
import fr.toolmap.alert.AlertUi
import fr.toolmap.alert.FollowHud
import fr.toolmap.alert.FollowUi
import fr.toolmap.core.alert.FollowKind
import fr.toolmap.core.alert.FollowStatus
import fr.toolmap.core.altitude.Altitude
import fr.toolmap.core.altitude.AltitudeSource
import fr.toolmap.core.download.ZoneShape
import fr.toolmap.core.geo.Bounds
import fr.toolmap.core.geo.CoordinateFormat
import fr.toolmap.core.geo.NavTarget
import fr.toolmap.core.geo.ZoomMapping
import fr.toolmap.core.layers.RangeLogic
import fr.toolmap.core.maps.AreaCorner
import fr.toolmap.core.maps.AreaSelection
import fr.toolmap.core.p2p.AlarmKind
import fr.toolmap.core.p2p.MemberLook
import fr.toolmap.core.p2p.MemberStatus
import fr.toolmap.core.p2p.MemberView
import fr.toolmap.core.p2p.Outing
import fr.toolmap.core.p2p.PeerFix
import fr.toolmap.core.p2p.ServerState
import fr.toolmap.core.p2p.ShareSettings
import fr.toolmap.core.record.Fix
import fr.toolmap.core.record.LiveStats
import fr.toolmap.core.record.RecorderProfile
import fr.toolmap.core.record.RecorderState
import fr.toolmap.core.record.TrackActivity
import fr.toolmap.core.route.GoToProgress
import fr.toolmap.core.route.RoutingProfiles
import fr.toolmap.core.settings.AppSettings
import fr.toolmap.core.sortie.Leg
import fr.toolmap.core.sortie.LimitFallback
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.core.sortie.Pace
import fr.toolmap.core.sortie.PaceModel
import fr.toolmap.core.sortie.RescueInfo
import fr.toolmap.core.sortie.ReturnLimitResult
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TurnaroundPhase
import fr.toolmap.core.sortie.TurnaroundResult
import fr.toolmap.core.sortie.TurnaroundState
import fr.toolmap.core.sortie.WalkerView
import fr.toolmap.core.state.CameraState
import fr.toolmap.core.tiles.DownloadArea
import fr.toolmap.core.tiles.TilePlanner
import fr.toolmap.core.track.TrackPoint
import fr.toolmap.data.altitude.AltitudeStatus
import fr.toolmap.data.avalanche.BraClient
import fr.toolmap.data.settings.SettingsStore
import fr.toolmap.download.SourceEstimate
import fr.toolmap.download.ZoneEstimate
import fr.toolmap.map.FollowChoice
import fr.toolmap.map.MemberMarkerBitmap
import fr.toolmap.map.MenuRow
import fr.toolmap.map.PanelChevron
import fr.toolmap.map.PositionMenuPanel
import fr.toolmap.map.PositionMenuState
import fr.toolmap.maps.AreaRow
import fr.toolmap.maps.MapsPanelFixture
import fr.toolmap.maps.SaveAreaUi
import fr.toolmap.navigate.GoToStartSheet
import fr.toolmap.navigate.GoToUi
import fr.toolmap.navigate.TargetHud
import fr.toolmap.navigate.TurnChoices
import fr.toolmap.navigate.TurnaroundSheetContent
import fr.toolmap.navigate.TurnaroundTexts
import fr.toolmap.navigate.TurnaroundUi
import fr.toolmap.outing.EntrustDraft
import fr.toolmap.outing.EntrustSheetContent
import fr.toolmap.outing.MyOuting
import fr.toolmap.outing.MyOutingSheetContent
import fr.toolmap.outing.outingLine
import fr.toolmap.record.RecordStartDialog
import fr.toolmap.record.RecordingUi
import fr.toolmap.settings.FakePressureSource
import fr.toolmap.settings.SettingRow
import fr.toolmap.settings.SettingsCategory
import fr.toolmap.settings.SettingsIcons
import fr.toolmap.settings.SettingsScreen
import fr.toolmap.settings.SettingsViewModel
import fr.toolmap.settings.SwitchRow
import fr.toolmap.share.MainPage
import fr.toolmap.share.ShareMessage
import fr.toolmap.share.ShareUi
import fr.toolmap.ui.Formats
import fr.toolmap.ui.LocalAppSettings
import fr.toolmap.ui.LocalFormats
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.OutlinedButton
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowStatFs
import org.robolectric.shadows.ShadowSystemClock
import java.io.File
import java.io.FileOutputStream
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import fr.toolmap.navigate.TurnBand as CodeTurnBand

/**
 * The screens of the previews of P41.6 to P41.8 (`docs/previews/p41-sortie/`), at the size of the phone of the
 * emulator check (411 dp wide, 914 dp tall): the map screen put together with the real chrome of MapScreen (boxes,
 * recording chip, pills, bar), the real panels, dialogs and screens of today, and what the proposals add. The map is
 * the made-up one of `tools/sortie/carte.py`, placed on Chamonix, drawn by `tools/sortie/scenes.py`; the figures are
 * those of `tools/sortie/demi_tour.py` (Tuesday 8 December 2026 for P41.6 and P41.7, Saturday 12 December for P41.8).
 * Raw renders go to `<folder>/r/`, with the bounds that `tools/sortie/assemble.py` needs to put them together.
 * Skipped unless the folder is given: `bash tools/sortie/rendus.sh` does it all.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [35],
    application = Application::class,
    qualifiers = "w411dp-h914dp-xhdpi",
    // The dialog « Enregistrer une trace » names the track after System.currentTimeMillis(): instrumented, the call
    // reads Robolectric's clock, set to the time of the example.
    instrumentedPackages = ["fr.toolmap.record"],
)
class OutingSceneRenderTest {
    @get:Rule
    val rule = createComposeRule()

    private val locale = Locale.getDefault()
    private val zone = TimeZone.getDefault()

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Paris"))
    }

    @After
    fun tearDown() {
        Locale.setDefault(locale)
        TimeZone.setDefault(zone)
    }

    // ---- P41.6 ------------------------------------------------------------------------------------------------------

    /** 1: « Aller vers » at 12:05, as today: the DIN figures, nothing about the night. */
    @Test
    fun goToToday() =
        shot("01-vers-actuel", night = false) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                TargetHud(ui = goTo(tue(12, 5), "midi", 3_060.0, 421.0, 107), mapBearing = 0.0, onStop = {
                }, onProfile = {})
            }
        }

    /** 1b: the start sheet of « Aller vers » at 09:07 at the car park, as today (the sheet is a dialog of its own). */
    @Test
    fun startSheetToday() = startSheet("01b-depart-actuel", minutes = 256)

    /** 1c: the same at your pace, with the time back at the car park (the band is added from 01c-bande). */
    @Test
    fun startSheetProposed() = startSheet("01c-depart-propose", minutes = 265)

    /**
     * 1d: what ToolMap shows by default (question 14, B: « Heure de demi-tour » is off until you turn it on): the
     * figures at your pace of 1c (question 4, A), without the line of the way back.
     */
    @Test
    fun startSheetDefault() = startSheet("01d-depart-office", minutes = 265)

    @Test
    fun startSheetDefaultNight() = startSheet("01d-depart-office", minutes = 265, night = true)

    /**
     * The status bar of 1b, 1c and 1d, put on them by tools/sortie/assemble.py: Android draws it over the scrim of the
     * sheet, with dark icons by day (emulator check, aller-vers-feuille-depart.jpg), light ones by night, as the app
     * sets them. The top 24 dp of the map only show the map.
     */
    @Test
    fun startStatus() = startStatus(night = false)

    @Test
    fun startStatusNight() = startStatus(night = true)

    private fun startStatus(night: Boolean) {
        val out = folder()
        rule.setContent {
            Themed(night) {
                Box(Modifier.fillMaxSize()) {
                    Image(
                        map("start"),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM)))
                    StatusStrip("09:07", light = night, color = Color.Transparent)
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, if (night) "01-statut-nuit" else "01-statut")
    }

    /** 2: following a planned track at 12:05, as today: distances only. */
    @Test
    fun followToday() =
        shot("02-suivi-actuel", night = false) {
            MapScene(map("follow-plan"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                FollowHud(
                    ui =
                        AlertUi(
                            follow =
                                FollowUi(
                                    kind = FollowKind.TRACK,
                                    id = 7L,
                                    name = "Pointe de la Combe",
                                    reversed = false,
                                    status =
                                        FollowStatus(
                                            12.0,
                                            5_200.0,
                                            3_060.0,
                                            8_260.0,
                                            offTrack = false,
                                            arrived = false,
                                        ),
                                ),
                        ),
                    onReverse = {},
                    onStop = {},
                    onDismissBanner = {},
                )
            }
        }

    @Test
    fun turnA() = turnA(night = false)

    @Test
    fun turnANight() = turnA(night = true)

    /** 3: variant A, the band under the figures of « Aller vers », at 12:05 and at your pace. */
    private fun turnA(night: Boolean) =
        shot("03-demi-tour-A", night) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                TargetPillWithBand(goTo(tue(12, 5), "midi", 3_060.0, 421.0, 127)) {
                    TurnBand(
                        Turn.CALM,
                        "Demi-tour avant 13:00 · dernier soleil 16:06",
                        Modifier.newMark(outset = (-2).dp),
                    )
                }
            }
        }

    @Test
    fun turnAWholeDuration() = turnAWholeDuration(night = false)

    @Test
    fun turnAWholeDurationNight() = turnAWholeDuration(night = true)

    /** 3b: image 3 with the duration in one block (P41.6.5), to set beside image 3 before any code. */
    private fun turnAWholeDuration(night: Boolean) =
        shot("03b-demi-tour-A-duree", night) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                TargetPillWithBand(goTo(tue(12, 5), "midi", 3_060.0, 421.0, 127), durationInOneBlock = true) {
                    TurnBand(
                        Turn.CALM,
                        "Demi-tour avant 13:00 · dernier soleil 16:06",
                        Modifier.newMark(outset = (-2).dp),
                    )
                }
            }
        }

    @Test
    fun turnASoon() = turnASoon(night = false)

    @Test
    fun turnASoonNight() = turnASoon(night = true)

    /**
     * 5a: variant A at 12:30, half an hour before (« Bientôt »): the same band, amber; nothing else on the map. The
     * notification is image 5b.
     */
    private fun turnASoon(night: Boolean) =
        shot("05a-demi-tour-A-bientot", night) {
            MapScene(map("soon"), CAMERA, gps(1594.0), recording(203, 5_800.0, ascent = 603.0)) {
                TargetPillWithBand(goTo(tue(12, 30), "bientot", 2_460.0, 338.0, 102)) {
                    TurnBand(
                        Turn.SOON,
                        "Demi-tour avant 13:00 · dernier soleil 16:06",
                        Modifier.newMark(outset = (-2).dp),
                    )
                }
            }
        }

    @Test
    fun turnB() = turnB(night = false)

    @Test
    fun turnBNight() = turnB(night = true)

    /** 4: variant B, a chip of its own where « Hors du chemin » shows today. */
    private fun turnB(night: Boolean) =
        shot("04-demi-tour-B", night) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TargetHud(
                        ui = goTo(tue(12, 5), "midi", 3_060.0, 421.0, 127),
                        mapBearing = 0.0,
                        onStop = {},
                        onProfile = {},
                    )
                    TurnChip(Turn.CALM, "Demi-tour 13:00 · dernier soleil 16:06", Modifier.newMark())
                }
            }
        }

    @Test
    fun turnC() = turnC(night = false)

    @Test
    fun turnCNight() = turnC(night = true)

    /**
     * 5: variant C at 12:30, half an hour before: the notice of the map under the pill, where TargetHud stacks
     * « Hors du chemin »; nothing else on the map. The notification is image 5b.
     */
    private fun turnC(night: Boolean) =
        shot("05-demi-tour-C", night) {
            MapScene(map("soon"), CAMERA, gps(1594.0), recording(203, 5_800.0, ascent = 603.0)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TargetHud(
                        ui = goTo(tue(12, 30), "bientot", 2_460.0, 338.0, 102),
                        mapBearing = 0.0,
                        onStop = {},
                        onProfile = {},
                    )
                    // The title of the notification (5b): the time, as everywhere else on the way.
                    MapBanner(
                        "Demi-tour à 13:00",
                        "Pour rentrer au parking au soleil (jusqu'à 16:06).",
                        urgent = false,
                        modifier = Modifier.newMark(),
                    )
                }
            }
        }

    /** 5b: the same moment, phone locked: the notification, with « Revenir par le même chemin ». */
    @Test
    fun turnCNotification() =
        shot("05b-demi-tour-C-notification", night = true, suffix = false) {
            LockScreen("12:30", "mardi 8 décembre") {
                NotificationCard(
                    time = "maintenant",
                    // The time, not « dans 30 min », which would go stale on the lock screen; it fits before the time.
                    title = "Demi-tour à 13:00",
                    text =
                        "Pour rentrer au parking au soleil (jusqu'à 16:06). " +
                            "Par le sommet (14:12), au parking vers 18:11.",
                    actions = listOf("Revenir par le même chemin", "Détails"),
                    dark = true,
                    modifier = Modifier.newMark(),
                )
            }
        }

    @Test
    fun turnNow() = turnNow(night = false)

    @Test
    fun turnNowNight() = turnNow(night = true)

    /**
     * 6: at 13:00, the band of variant A in red, and the banner of the map under the pill (where TargetHud stacks
     * « Hors du chemin »), in the style of the banners of FollowHud; only its row of buttons is new.
     */
    private fun turnNow(night: Boolean) =
        shot("06-demi-tour-maintenant", night) {
            MapScene(map("turn"), CAMERA, gps(1694.0), recording(233, 6_530.0, ascent = 703.0)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TargetPillWithBand(goTo(tue(13, 0), "demi-tour", 1_730.0, 238.0, 72)) {
                        TurnBand(
                            Turn.NOW,
                            "Demi-tour maintenant · dernier soleil 16:06",
                            Modifier.newMark(outset = (-2).dp),
                        )
                    }
                    MapBanner(
                        "Il est 13:00 : faites demi-tour",
                        "En revenant maintenant, au parking vers 16:05.",
                        urgent = true,
                        actions = {
                            TextButton(onClick = {}) { Text("Continuer") }
                            TextButton(onClick = {}) { Text("Revenir par le même chemin") }
                        },
                        actionsModifier = Modifier.newMark(outset = (-2).dp),
                    )
                }
            }
        }

    @Test
    fun turnSheet() = turnSheet(night = false)

    @Test
    fun turnSheetNight() = turnSheet(night = true)

    /** 7: the detail, opened by the band, the chip or the notification; a sheet over the map at 12:05. */
    private fun turnSheet(night: Boolean) =
        shot("07-feuille-demi-tour", night) {
            TurnSheetScreen(night, "Demi-tour avant 13:00 · dernier soleil 16:06", TurnLimit())
        }

    /**
     * 7b: the same sheet without the altitudes around the car park: the time falls back on the sunset (16:48), and the
     * band, the sheet and its note say so (spec § 2.3).
     */
    @Test
    fun turnSheetWithoutRelief() =
        shot("07b-feuille-sans-altitudes", night = false) {
            TurnSheetScreen(false, "Demi-tour avant 13:20 · coucher 16:48", TURN_WITHOUT_RELIEF)
        }

    @Composable
    private fun TurnSheetScreen(
        night: Boolean,
        band: String,
        limit: TurnLimit,
    ) {
        Box(Modifier.fillMaxSize()) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0), topInset = 24.dp) {
                TargetPillWithBand(goTo(tue(12, 5), "midi", 3_060.0, 421.0, 127)) { TurnBand(Turn.CALM, band) }
            }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM)))
            StatusStrip("12:05", light = night, color = Color.Transparent)
            Column(Modifier.align(Alignment.BottomCenter).newMark(outset = (-3).dp, corner = 28.dp)) {
                TurnSheet(limit = limit) { TurnChart(limit = limit) }
                GestureStrip(MaterialTheme.colorScheme.surfaceContainerLow)
            }
        }
    }

    /** 7, code: the real sheet « Heure de demi-tour » over the map (P41.6.7). */
    @Test
    fun codeTurnSheet() =
        shot("code-07-feuille-demi-tour", night = false) {
            CodeTurnSheetScreen(turnUi(TurnaroundPhase.LARGE, tue(12, 5), tue(14, 28)))
        }

    /** 7n, code: leaving at night, the titles of the chart over the night on the colour of the sheet (Demi-tour 25 B). */
    @Test
    fun codeTurnSheetAtNight() =
        shot("code-07n-feuille-de-nuit", night = false) {
            val base = turnUi(TurnaroundPhase.TOO_LATE, tue(17, 45), tue(19, 40), homeViaTarget = tue(23, 35))
            val late =
                TurnaroundResult.TooLate(
                    targetArrival = tue(21, 0),
                    homeIfNow = tue(19, 40),
                    homeViaTarget = tue(23, 35),
                )
            CodeTurnSheetScreen(base.copy(state = base.state.copy(result = late)))
        }

    /** 7r, code: the sheet on the way back: only the arrival at the start, no objective behind (essai of 0.4.717). */
    @Test
    fun codeTurnSheetReturning() =
        shot("code-07r-feuille-retour", night = false) {
            CodeTurnSheetScreen(turnUi(TurnaroundPhase.RETURNING, tue(16, 3), tue(16, 8), homeViaTarget = tue(16, 2)))
        }

    /** 7b, code: without the altitudes around the start, the sunset and its note. */
    @Test
    fun codeTurnSheetWithoutRelief() =
        shot("code-07b-feuille-sans-altitudes", night = false) {
            val base = turnUi(TurnaroundPhase.LARGE, tue(12, 5), tue(14, 28))
            val sunset =
                ReturnLimitResult(
                    deadline = tue(16, 48),
                    time = tue(16, 48),
                    source = LimitSource.SUNSET,
                    requested = LimitSource.LAST_SUN,
                    fallback = LimitFallback.NO_RELIEF,
                    night = tue(17, 22),
                )
            val result =
                TurnaroundResult.TurnBefore(
                    targetArrival = tue(14, 12),
                    turnBy = tue(13, 20),
                    turnByExact = tue(13, 24),
                    metersAhead = 1_900.0,
                    elevation = 1_774.0,
                    home = tue(16, 40),
                    homeViaTarget = tue(18, 11),
                )
            CodeTurnSheetScreen(base.copy(state = base.state.copy(limit = sunset, result = result)))
        }

    @Composable
    private fun CodeTurnSheetScreen(turn: TurnaroundUi) {
        val pace =
            PaceModel(
                pace = Pace(4_200.0, 330.0, 480.0, 0.12),
                learnedFrom = 8,
                dayFactor = 1.15,
            )
        Box(Modifier.fillMaxSize()) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0), topInset = 24.dp) {
                TargetHud(
                    ui = goTo(tue(12, 5), "midi", 3_060.0, 421.0, 127),
                    mapBearing = 0.0,
                    onStop = {},
                    onProfile = {},
                    turn = turn,
                )
            }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM)))
            StatusStrip("12:05", light = false, color = Color.Transparent)
            Column(Modifier.align(Alignment.BottomCenter)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 6.dp,
                ) {
                    Column {
                        Box(
                            Modifier
                                .padding(top = 16.dp, bottom = 12.dp)
                                .size(width = 32.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                                .align(Alignment.CenterHorizontally),
                        )
                        TurnaroundSheetContent(
                            turn = turn,
                            choices = TurnChoices(LimitSource.LAST_SUN, null, 0, false),
                            pace = pace,
                            onChange = {},
                        )
                    }
                }
                GestureStrip(MaterialTheme.colorScheme.surfaceContainerLow)
            }
        }
    }

    /** 9a and 9, code: the real « Réglages ▸ Alertes », the turnaround time off then on. */
    @Test
    fun codeAlertsOff() = codeAlerts("code-09a-reglages-coupee", on = false)

    @Test
    fun codeAlertsOn() = codeAlerts("code-09-reglages", on = true)

    private fun codeAlerts(
        name: String,
        on: Boolean,
    ) {
        val out = folder()
        val store = SettingsStore(File.createTempFile("settings", ".json").apply { delete() })
        if (on) store.update { it.copy(alerts = it.alerts.copy(turnaroundEnabled = true)) }
        val vm = settingsViewModel(store)
        vm.category = SettingsCategory.ALERTS
        rule.setContent {
            val settings: AppSettings by vm.settings.collectAsState()
            Themed(false) {
                CompositionLocalProvider(LocalAppSettings provides settings, LocalFormats provides Formats(settings)) {
                    Page("12:05") { SettingsScreen(vm = vm, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {}) }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, name)
    }

    /** 8: « Réglages ▸ Alertes » as today, default settings. */
    @Test
    fun alertsToday() {
        val out = folder()
        val vm = settingsViewModel(SettingsStore(File.createTempFile("settings", ".json").apply { delete() }))
        vm.category = SettingsCategory.ALERTS
        rule.setContent {
            val settings: AppSettings by vm.settings.collectAsState()
            Themed(false) {
                CompositionLocalProvider(LocalAppSettings provides settings, LocalFormats provides Formats(settings)) {
                    Page("12:05") { SettingsScreen(vm = vm, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {}) }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "08-reglages-actuel")
        bounds(out, "08-reglages-actuel", "ecart" to row("Écart toléré"), "vibration" to row("Vibration"))
    }

    /** 9: the two rows the proposal adds to « Alertes », between « Écart toléré » and « Vibration ». */
    @Test
    fun alertsRows() =
        part("09-lignes", width = 411.dp) {
            Column(Modifier.background(MaterialTheme.colorScheme.background).newMark(outset = (-3).dp, corner = 8.dp)) {
                SwitchRow(
                    icon = OperationIconsAlias.Hourglass,
                    title = "Heure de demi-tour",
                    hint = "Prévient quand il faut revenir pour être au départ à temps",
                    checked = true,
                    onChange = {},
                )
                SettingRow(
                    TwilightIcon,
                    "Rentrer avant",
                    subtitle = "Le dernier soleil, derrière les crêtes, au point d'arrivée",
                )
            }
        }

    /**
     * 9a: the first of these rows as it comes (question 14, B: off by default); « Rentrer avant » only shows once it
     * is on (image 9).
     */
    @Test
    fun alertsRowOff() =
        part("09a-ligne", width = 411.dp) {
            Column(Modifier.background(MaterialTheme.colorScheme.background).newMark(outset = (-3).dp, corner = 8.dp)) {
                SwitchRow(
                    icon = OperationIconsAlias.Hourglass,
                    title = "Heure de demi-tour",
                    hint = "Prévient quand il faut revenir pour être au départ à temps",
                    checked = false,
                    onChange = {},
                )
            }
        }

    /** 9b: « Réglages ▸ Repères », section « Aller vers un point », as today. */
    @Test
    fun marksToday() {
        val out = folder()
        val vm = settingsViewModel(SettingsStore(File.createTempFile("settings", ".json").apply { delete() }))
        vm.category = SettingsCategory.PLACEMARKS
        rule.setContent {
            val settings: AppSettings by vm.settings.collectAsState()
            Themed(false) {
                CompositionLocalProvider(LocalAppSettings provides settings, LocalFormats provides Formats(settings)) {
                    Page("12:05") { SettingsScreen(vm = vm, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {}) }
                }
            }
        }
        rule.waitForIdle()
        rule.onNode(hasText("Ombres des repères")).performScrollTo()
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "09b-reperes-actuel")
        bounds(out, "09b-reperes-actuel", "profil" to row("Profil", merged = false, clickable = true))
    }

    /** 9c: « Allure de marche » under « Profil »: the pace that gives the times, apart from the profile of BRouter. */
    @Test
    fun paceRow() =
        part("09b-ligne", width = 411.dp) {
            Column(Modifier.background(MaterialTheme.colorScheme.background).newMark(outset = (-3).dp, corner = 8.dp)) {
                SettingRow(SettingsIcons.Hiking, "Allure de marche", subtitle = "Apprise sur mes traces")
            }
        }

    // ---- Code (session de codage p41-sortie), set beside the validated previews -----------------------------------

    /** 3b, code: the real pill of « Aller vers » (P41.6.5: the duration in one block), before the band of P41.6.6. */
    @Test
    fun codePill() = codePill("code-03b-pastille", fontScale = 1f)

    /** The same at the largest font size of Android (200 %): the duration still in one block. */
    @Test
    fun codePillLargestFont() = codePill("code-03b-pastille-police-max", fontScale = 2f)

    private fun codePill(
        name: String,
        fontScale: Float,
    ) = shot(name, night = false) {
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                TargetHud(ui = goTo(tue(12, 5), "midi", 3_060.0, 421.0, 127), mapBearing = 0.0, onStop = {
                }, onProfile = {})
            }
        }
    }

    /** The state of the turnaround time at a moment of the example (§ 2.4), the last sun as the relief gives it. */
    private fun turnUi(
        phase: TurnaroundPhase,
        now: Long,
        homeIfNow: Long,
        homeViaTarget: Long = tue(18, 11),
    ) = TurnaroundUi(
        state =
            TurnaroundState(
                phase = phase,
                result =
                    TurnaroundResult.TurnBefore(
                        targetArrival = tue(14, 12),
                        turnBy = tue(13, 0),
                        turnByExact = tue(13, 0),
                        metersAhead = 1_300.0,
                        elevation = 1_696.0,
                        home = tue(16, 5),
                        homeViaTarget = homeViaTarget,
                    ),
                limit =
                    ReturnLimitResult(
                        deadline = tue(16, 6),
                        time = tue(16, 6),
                        source = LimitSource.LAST_SUN,
                        requested = LimitSource.LAST_SUN,
                        night = tue(17, 22),
                    ),
                mode = ReturnMode.ROUND_TRIP,
                homeIfNow = homeIfNow,
                notify = null,
                silenced = false,
                hasElevation = true,
            ),
        nowMs = now,
        recording = true,
    )

    /** 3, code: the real pill of « Aller vers » with the band of the turnaround time (P41.6.6). */
    @Test
    fun codeTurn() =
        shot("code-03-demi-tour", night = false) {
            MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                TargetHud(
                    ui = goTo(tue(12, 5), "midi", 3_060.0, 421.0, 127),
                    mapBearing = 0.0,
                    onStop = {},
                    onProfile = {},
                    turn = turnUi(TurnaroundPhase.LARGE, tue(12, 5), tue(14, 28)),
                )
            }
        }

    /** 5a, code: half an hour before, the band in amber. */
    @Test
    fun codeTurnSoon() =
        shot("code-05a-demi-tour-bientot", night = false) {
            MapScene(map("soon"), CAMERA, gps(1594.0), recording(203, 5_800.0, ascent = 603.0)) {
                TargetHud(
                    ui = goTo(tue(12, 30), "bientot", 2_460.0, 338.0, 102),
                    mapBearing = 0.0,
                    onStop = {},
                    onProfile = {},
                    turn = turnUi(TurnaroundPhase.SOON, tue(12, 30), tue(15, 20)),
                )
            }
        }

    /** 6, code: at 13:00, the band in red and the banner under the pill. */
    @Test
    fun codeTurnNow() =
        shot("code-06-demi-tour-maintenant", night = false) {
            MapScene(map("turn"), CAMERA, gps(1694.0), recording(233, 6_530.0, ascent = 703.0)) {
                TargetHud(
                    ui = goTo(tue(13, 0), "demi-tour", 1_730.0, 238.0, 72),
                    mapBearing = 0.0,
                    onStop = {},
                    onProfile = {},
                    turn = turnUi(TurnaroundPhase.NOW, tue(13, 0), tue(16, 5)),
                    onReturn = {},
                )
            }
        }

    /** 1c, code: the real start sheet with the line of the way back. */
    @Test
    fun codeStartSheetTurn() =
        startSheet(
            "code-01c-depart",
            minutes = 265,
            turn = turnUi(TurnaroundPhase.LARGE, tue(9, 7), tue(9, 7), homeViaTarget = tue(17, 0)).state,
        )

    /** 1d, code: the real start sheet (the figures at the learned pace come from GoTo, WalkTimeAgreementTest). */
    @Test
    fun codeStartSheet() = startSheet("code-01d-depart", minutes = 265)

    /** 9c, code: the real « Réglages ▸ Repères » with « Allure de marche » under « Profil ». */
    @Test
    fun codeMarks() {
        val out = folder()
        val vm = settingsViewModel(SettingsStore(File.createTempFile("settings", ".json").apply { delete() }))
        vm.category = SettingsCategory.PLACEMARKS
        rule.setContent {
            val settings: AppSettings by vm.settings.collectAsState()
            Themed(false) {
                CompositionLocalProvider(LocalAppSettings provides settings, LocalFormats provides Formats(settings)) {
                    Page("12:05") { SettingsScreen(vm = vm, onBack = {}, onOpenBackup = {}, onOpenMultiZoom = {}) }
                }
            }
        }
        rule.waitForIdle()
        rule.onNode(hasText("Bordures des repères")).performScrollTo()
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "code-09c-reperes")
    }

    // ---- P41.7 ------------------------------------------------------------------------------------------------------

    /** 10: the Position menu while recording at 12:05, as today. */
    @Test
    fun positionToday() = position("10-position-actuel", lift = 0.dp)

    /** 11 (with the row below): the same menu raised by one row, to make room for « Revenir par le même chemin ». */
    @Test
    fun positionRaised() = position("11-position-haut", lift = ROW)

    /** The row of variant A of question 5. */
    @Test
    fun returnRow() =
        part("11-ligne", width = PANEL) {
            Surface(color = MaterialTheme.toolMap.panel) {
                Box(Modifier.newMark(outset = (-2).dp, corner = 8.dp)) {
                    MenuRow(
                        "Revenir par le même chemin",
                        subtitle = "Vers le départ · 5,20 km · 2 h 23",
                        trailing = { PanelChevron() },
                        onClick = {},
                    )
                }
            }
        }

    /** 12 and 13: the recording chip opened at 12:05; its detail is a popup of its own. */
    @Test
    fun recordingOpen() {
        val out = folder()
        rule.setContent {
            Themed(night = false) {
                MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0)) {
                    TargetHud(
                        ui = goTo(tue(12, 5), "midi", 3_060.0, 421.0, 107),
                        mapBearing = 0.0,
                        onStop = {},
                        onProfile = {},
                    )
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "12-carte")
        bounds(out, "12-carte", "puce" to chipBounds())
        rule.onNode(hasClickAction() and hasText("2 h 58", substring = true)).performClick()
        rule.waitForIdle()
        val popup = rule.onNode(isPopup())
        save(popup.captureToImage(), out, "12-detail")
        val node = popup.fetchSemanticsNode()
        val stop =
            rule.onNode(hasText("Arrêter") and hasClickAction() and hasAnyAncestor(isPopup())).fetchSemanticsNode()
        val json =
            JSONObject()
                .put("screen", JSONArray(listOf(node.positionOnScreen.x, node.positionOnScreen.y)))
                .put("window", JSONArray(listOf(node.positionInWindow.x, node.positionInWindow.y)))
                .put("size", JSONArray(listOf(node.size.width, node.size.height)))
                .put("stop", rect(stop.boundsInRoot))
                .put("stopScreen", JSONArray(listOf(stop.positionOnScreen.x, stop.positionOnScreen.y)))
        File(out, "12-detail.json").writeText(json.toString(2))
    }

    /** The button of variant B of question 5, at the width of the detail of the chip. */
    @Test
    fun returnButton() =
        part("13-bouton", width = DETAIL) {
            Surface(color = MaterialTheme.toolMap.popup) {
                Box(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp)) {
                    // Its bounds hold the 4 dp touch margin above and below, not at the sides: 4 dp of space all round.
                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth().newMark(outset = 2.dp, across = 6.dp),
                    ) {
                        Text("Revenir par le même chemin")
                    }
                }
            }
        }

    /** 14: the way back, followed from 13:00; at 13:55. */
    @Test
    fun returnPill() =
        returnShot(
            "14-retour-pastille",
            "return",
            "1,82 km parcourus · 4,71 km restants",
            0.278f,
            "Au parking vers 16:05 · dernier soleil 16:06",
            Turn.CALM,
        )

    /**
     * 14a and 14b, an example of their own (tools/sortie/demi_tour.py, detour_story): the way out went to the shore of
     * Lac Vert and back at 3.35 km (0.64 km, 12 min), and the turnaround time counts the way back of the variant. 14a:
     * the out-and-back left out of the way back (question 6, A): turnaround at 13:05 at 6.36 km of the trail; at 14:00.
     */
    @Test
    fun returnDetourSkipped() =
        returnShot(
            "14a-detour-saute",
            "return-detour-a",
            "1,84 km parcourus · 4,52 km restants",
            0.289f,
            "Au parking vers 16:05 · dernier soleil 16:06",
            Turn.CALM,
            altitude = 1450.0,
            walked = recording(293, 8_840.0, ascent = 687.0, descent = 278.0),
        )

    /**
     * 14b: the out-and-back walked again (question 6, B): turnaround at 12:55 at 6.12 km of the trail; at 13:51, 56 min
     * after it (55 in 14a), so that the rounded figures add up (detour_story).
     */
    @Test
    fun returnDetourKept() =
        returnShot(
            "14b-detour-suivi",
            "return-detour-b",
            "1,91 km parcourus · 4,85 km restants",
            0.282f,
            "Au parking vers 15:59 · dernier soleil 16:06",
            Turn.CALM,
            altitude = 1422.0,
            walked = recording(284, 8_670.0, ascent = 656.0, descent = 276.0),
        )

    /** 14, code: the real pill of « Retour au départ » (FollowHud, returning) with the band of the arrival (P41.7.2). */
    @Test
    fun codeReturn() =
        shot("code-14-retour-pastille", night = false) {
            MapScene(map("return"), CAMERA, gps(1467.0), recording(288, 8_350.0, ascent = 707.0, descent = 282.0)) {
                val turn = turnUi(TurnaroundPhase.RETURNING, tue(13, 55), tue(16, 5))
                FollowHud(
                    ui =
                        AlertUi(
                            follow =
                                FollowUi(
                                    kind = FollowKind.TRACK,
                                    id = 7L,
                                    name = "Sortie",
                                    reversed = true,
                                    status =
                                        FollowStatus(
                                            6.0,
                                            1_820.0,
                                            4_710.0,
                                            6_530.0,
                                            offTrack = false,
                                            arrived = false,
                                        ),
                                    returning = true,
                                ),
                        ),
                    onReverse = {},
                    onStop = {},
                    onDismissBanner = {},
                    band = {
                        val texts = TurnaroundTexts(LocalResources.current)
                        CodeTurnBand(texts.tone(turn.state), texts.band(turn.state), onClick = {})
                    },
                )
            }
        }

    /** 14c, code: the band of the way back with a named start, too long for one line: cut before its « · » (Demi-tour 21 C). */
    @Test
    fun codeReturnNamed() =
        shot("code-14c-retour-nomme", night = false) {
            MapScene(map("return"), CAMERA, gps(1467.0), recording(288, 8_350.0, ascent = 707.0, descent = 282.0)) {
                val base = turnUi(TurnaroundPhase.RETURNING, tue(13, 55), tue(16, 5))
                val turn = base.copy(state = base.state.copy(startName = "Parking des Granges"))
                FollowHud(
                    ui =
                        AlertUi(
                            follow =
                                FollowUi(
                                    kind = FollowKind.TRACK,
                                    id = 7L,
                                    name = "Sortie",
                                    reversed = true,
                                    status =
                                        FollowStatus(
                                            6.0,
                                            1_820.0,
                                            4_710.0,
                                            6_530.0,
                                            offTrack = false,
                                            arrived = false,
                                        ),
                                    returning = true,
                                ),
                        ),
                    onReverse = {},
                    onStop = {},
                    onDismissBanner = {},
                    band = {
                        val texts = TurnaroundTexts(LocalResources.current)
                        CodeTurnBand(texts.tone(turn.state), texts.band(turn.state), onClick = {})
                    },
                )
            }
        }

    /** 11, code: the real Position menu at 12:05 with « Revenir par le même chemin » under the recorder (P41.7.2). */
    @Test
    fun codePositionReturn() {
        val out = folder()
        rule.setContent {
            Themed(night = false) {
                Box(Modifier.fillMaxSize()) {
                    MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0), positionOpen = true) {
                        TargetHud(goTo(tue(12, 5), "midi", 3_060.0, 421.0, 107), 0.0, onStop = {}, onProfile = {})
                    }
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        PositionMenuPanel(
                            state =
                                PositionMenuState(
                                    realTime = true,
                                    follow = FollowChoice.FREE,
                                    recording = true,
                                    recordedMeters = 5_200.0,
                                    recordedMillis = 178 * MIN,
                                    // As MapScreen.returnLine: 5,20 km walked back at the learned pace of the example.
                                    returnLine =
                                        LocalResources.current.getString(
                                            R.string.position_return_sub,
                                            "5,20\u00a0km",
                                            "2\u00a0h\u00a023",
                                        ),
                                    barometerAvailable = true,
                                    barometer = true,
                                    accuracyMeters = 4.0,
                                    altitudeMeters = 1511.0,
                                    altitudeFromBarometer = true,
                                    barometerCalibrated = true,
                                ),
                            onFollow = {},
                            onRealTime = {},
                            onRecorder = {},
                            onShare = {},
                            onHelp = {},
                            maxHeight = 914.dp - BAR - 96.dp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = BAR + 12.dp),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "code-11-position")
    }

    private fun returnShot(
        name: String,
        scene: String,
        progress: String,
        fraction: Float,
        band: String,
        turn: Turn,
        altitude: Double = 1467.0,
        walked: RecordingUi = recording(288, 8_350.0, ascent = 707.0, descent = 282.0),
    ) = shot(name, night = false) {
        MapScene(map(scene), CAMERA, gps(altitude), walked) {
            ReturnPill(
                title = "Retour au départ",
                fraction = fraction,
                progress = progress,
                off = "Écart : 6 m",
                band = { TurnBand(turn, band, Modifier.newMark(outset = (-2).dp)) },
                // The progress bar starts 4 dp under the title: the line keeps 3 dp from it.
                titleModifier = Modifier.newMark(corner = 8.dp, below = 1.dp),
            )
        }
    }

    // ---- P41.8 ------------------------------------------------------------------------------------------------------

    /** 15: the sharing screen of the hiker, Saturday 09:05, as today. */
    @Test
    fun shareToday() = share("15-partage-actuel", hiker(sat(9, 5)), "09:05", night = false)

    /** 16 (with the block below): where « Confier ma sortie » goes, under the alert of the group. */
    @Test
    fun entrustLine() =
        part("16-bloc", width = 387.dp) {
            Box(Modifier.background(MaterialTheme.colorScheme.background)) {
                EntrustLine(Modifier.newMark(outset = (-2).dp))
            }
        }

    /** 17: the Position menu at the car park, Saturday 09:05, before the start (variant B of question 7). */
    @Test
    fun positionSaturday() = position("17-position-actuel", lift = 0.dp, saturday = true)

    @Test
    fun positionSaturdayRaised() = position("17-position-haut", lift = ROW, saturday = true)

    /**
     * The new last row of the Position menu, with the bottom of the panel under it (BarPanel: 8 dp of padding, the
     * 18 dp corners of ToolMap's extraLarge shape): tools/sortie/assemble.py puts it in, and the grown panel is one
     * panel, rounded at the bottom only.
     */
    @Test
    fun entrustRow() =
        part("17-ligne", width = PANEL) {
            Surface(
                color = MaterialTheme.toolMap.panel,
                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
            ) {
                Box(Modifier.padding(bottom = 8.dp)) {
                    Box(Modifier.newMark(outset = (-2).dp, corner = 8.dp)) {
                        MenuRow(
                            "Confier ma sortie",
                            icon = OperationIconsAlias.Shield,
                            subtitle = "Un membre est prévenu si vous ne rentrez pas",
                            trailing = { PanelChevron() },
                            onClick = {},
                        )
                    }
                }
            }
        }

    /** 18: « Enregistrer une trace » at 09:05 on Saturday, « Randonnée » chosen; its window is 320 dp wide. */
    @Test
    @Config(qualifiers = "w320dp-h914dp-xhdpi")
    fun recordStart() {
        val out = folder()
        ShadowSystemClock.advanceBy(Duration.ofMillis(sat(9, 5) - SystemClock.uptimeMillis()))
        rule.setContent {
            Themed(night = false) {
                RecordStartDialog(
                    initialProfile = RecorderProfile.WALK,
                    onStart = { _, _, _ -> },
                    onDismiss = {},
                    askActivity = true,
                    recentActivities =
                        listOf(TrackActivity.WALK, TrackActivity.HIKE, TrackActivity.RUN, TrackActivity.TRAIL_RUN),
                    initialActivity = TrackActivity.HIKE,
                )
            }
        }
        rule.waitForIdle()
        val dialog = rule.onNode(isDialog())
        save(dialog.captureToImage(), out, "18-dialogue")
        bounds(out, "18-dialogue", "precision" to row("Précision des points", merged = false))
    }

    /** The line of variant C of question 7, at the width of the text of the dialog. */
    @Test
    fun watcherRow() =
        part("18-ligne", width = 272.dp) {
            Surface(color = MaterialTheme.toolMap.panel) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp).newMark(corner = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        OperationIconsAlias.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text("Veilleur : aucun", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Un membre est prévenu si vous ne rentrez pas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    PanelChevron()
                }
            }
        }

    /** The Position menu behind the dialog of image 18. */
    @Test
    fun positionBehindDialog() = position("18-fond", lift = 0.dp, saturday = true)

    /**
     * 19 and 20: the sheet « Confier ma sortie », at its top, then scrolled. The row of the Position menu (question 7,
     * B, image 17) closes the menu and opens it over the map, where Android shows its status bar over the scrim, with
     * dark icons, as over the start sheet of « Aller vers » (1b, 1c).
     */
    @Test
    fun entrustSheet() = entrustSheet(1, "19-confier-feuille")

    @Test
    fun entrustSheetEnd() = entrustSheet(2, "20-confier-feuille-suite")

    private fun entrustSheet(
        part: Int,
        name: String,
    ) = shot(name, night = false) {
        Box(Modifier.fillMaxSize()) {
            MapScene(map("start"), CAMERA_START, gps(1041.0), recording = null, topInset = 24.dp) {
                TargetHud(goTo(sat(9, 5), "depart", 8_260.0, 941.0, 265), 0.0, onStop = {}, onProfile = {})
            }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM)))
            StatusStrip("09:05", light = false, color = Color.Transparent)
            Column(Modifier.align(Alignment.BottomCenter).newMark(outset = (-3).dp, corner = 28.dp)) {
                EntrustSheet(part, map("start"))
                GestureStrip(MaterialTheme.colorScheme.surfaceContainerLow)
            }
        }
    }

    // ---- P41.8.2, code ----------------------------------------------------------------------------------------------

    private val galaxy =
        MemberView(
            id = 22L,
            name = "Galaxy A54",
            color = MemberLook.pack(MemberLook.ICONS.indexOf("octopus"), 0xFFEF6C00.toInt()),
            status = MemberStatus.DIRECT,
            isSelf = false,
            lastHeardMs = sat(9, 4),
            fix = PeerFix(45.92, 6.87, timeSec = sat(9, 4) / 1000),
            trail = emptyList(),
        )

    private fun entrustDraft() =
        EntrustDraft(
            watcher = 22L,
            returnMs = sat(17, 0),
            proposedFrom = "Pointe de la Combe",
            proposed = true,
            marginMinutes = 30,
            wayTitle = "Pointe de la Combe",
            wayLeg = Leg(8_260.0, 941.0, 0.0),
            wayPoints = Trace.trailPoints(),
            target = null,
            wayText = "Par le Lac Vert ; voiture grise au parking des Granges",
            persons = 1,
            activity = TrackActivity.HIKE,
            rescue = RescueInfo("", "Voiture grise, parking des Granges", "Lampe frontale, couverture de survie"),
            sendPosition = true,
            warnGroup = true,
            startLat = 45.9237,
            startLon = 6.8694,
            nightMs = sat(17, 22),
        )

    /** 19 and 20, code: the real sheet « Confier ma sortie », at its top and scrolled to its end (P41.8.2). */
    @Test
    fun codeEntrust() = codeEntrust(top = true, "code-19-confier-feuille")

    @Test
    fun codeEntrustEnd() = codeEntrust(top = false, "code-20-confier-feuille-suite")

    private fun codeEntrust(
        top: Boolean,
        name: String,
    ) = shot(name, night = false) {
        Box(Modifier.fillMaxSize()) {
            MapScene(map("start"), CAMERA_START, gps(1041.0), recording = null, topInset = 24.dp) {
                TargetHud(goTo(sat(9, 5), "depart", 8_260.0, 941.0, 265), 0.0, onStop = {}, onProfile = {})
            }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM)))
            StatusStrip("09:05", light = false, color = Color.Transparent)
            Column(Modifier.align(Alignment.BottomCenter).padding(top = if (top) 140.dp else 300.dp)) {
                CodeSheet(Modifier.weight(1f, fill = false)) {
                    EntrustSheetContent(
                        draft = entrustDraft(),
                        watchers = listOf(galaxy),
                        nowMs = sat(9, 5),
                        serverUp = true,
                        onChange = {},
                        onReturn = {},
                        onSend = {},
                        scroll = rememberScrollState(if (top) 0 else 100_000),
                    )
                }
                GestureStrip(MaterialTheme.colorScheme.surfaceContainerLow)
            }
        }
    }

    /** The surface of a ModalBottomSheet as Material draws it: 28 dp corners, the handle. */
    @Composable
    private fun CodeSheet(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 6.dp,
        ) {
            Column {
                Box(
                    Modifier
                        .padding(top = 22.dp, bottom = 22.dp)
                        .size(width = 32.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                        .align(Alignment.CenterHorizontally),
                )
                content()
            }
        }
    }

    private fun myOuting(view: WalkerView) =
        MyOuting(
            Outing(
                id = 1L,
                walker = 11L,
                watcher = 22L,
                walkerRev = 1,
                createdSec = sat(9, 7) / 1000,
                startSec = sat(9, 7) / 1000,
                returnSec = sat(17, 0) / 1000,
                marginMin = 30,
                startLat = 45.9237,
                startLon = 6.8694,
            ),
            "Galaxy A54",
            view,
        )

    private val confirmed = WalkerView.Confirmed(sat(17, 30) / 1000, sat(9, 8) / 1000, approximate = false)

    /** 21b, code: the real sheet « Ma sortie » at 12:05 (P41.8.2). */
    @Test
    fun codeMyOutingSheet() =
        shot("code-21b-ma-sortie-feuille", night = false) {
            Box(Modifier.fillMaxSize()) {
                MapScene(
                    map("noon"),
                    CAMERA,
                    gps(1511.0),
                    recording(178, 5_200.0),
                    topInset = 24.dp,
                    mapShift = (-10).dp,
                ) {
                    TargetHud(goTo(sat(12, 5), "midi", 3_060.0, 421.0, 127), 0.0, onStop = {}, onProfile = {})
                }
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM)))
                StatusStrip("12:05", light = false, color = Color.Transparent)
                Column(Modifier.align(Alignment.BottomCenter)) {
                    CodeSheet { MyOutingSheetContent(myOuting(confirmed), sat(12, 5), {}, {}, {}, {}) }
                    GestureStrip(MaterialTheme.colorScheme.surfaceContainerLow)
                }
            }
        }

    /** 17 and 21a, code: the real Position menu with « Confier ma sortie », then « Ma sortie » (P41.8.2). */
    @Test
    fun codePositionEntrust() = codePositionOuting("code-17-position", mine = null)

    @Test
    fun codePositionMyOuting() = codePositionOuting("code-21a-position", mine = myOuting(confirmed))

    private fun codePositionOuting(
        name: String,
        mine: MyOuting?,
    ) {
        val out = folder()
        rule.setContent {
            Themed(night = false) {
                val during = mine != null
                Box(Modifier.fillMaxSize()) {
                    if (during) {
                        MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0), positionOpen = true) {
                            TargetHud(goTo(sat(12, 5), "midi", 3_060.0, 421.0, 127), 0.0, onStop = {}, onProfile = {})
                        }
                    } else {
                        MapScene(map("start"), CAMERA_START, gps(1041.0), recording = null, positionOpen = true) {
                            TargetHud(goTo(sat(9, 5), "depart", 8_260.0, 941.0, 265), 0.0, onStop = {}, onProfile = {})
                        }
                    }
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        PositionMenuPanel(
                            state =
                                PositionMenuState(
                                    realTime = true,
                                    follow = FollowChoice.FREE,
                                    recording = during,
                                    recordedMeters = if (during) 5_200.0 else 0.0,
                                    recordedMillis = if (during) 178 * MIN else 0,
                                    returnLine =
                                        if (during) {
                                            LocalResources.current.getString(
                                                R.string.position_return_sub,
                                                "5,20\u00a0km",
                                                "2\u00a0h\u00a023",
                                            )
                                        } else {
                                            null
                                        },
                                    outingLine = outingLine(mine, canEntrust = true),
                                    sharing = true,
                                    groupMembers = 3,
                                    barometerAvailable = true,
                                    barometer = true,
                                    accuracyMeters = 4.0,
                                    altitudeMeters = if (during) 1511.0 else 1041.0,
                                    altitudeFromBarometer = true,
                                    barometerCalibrated = true,
                                ),
                            onFollow = {},
                            onRealTime = {},
                            onRecorder = {},
                            onShare = {},
                            onHelp = {},
                            maxHeight = 914.dp - BAR - 96.dp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = BAR + 12.dp),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, name)
    }

    /** 21: the hiker's sharing screen at 12:05, the outing entrusted. */
    @Test
    fun hikerDuring() = share("21-ecran", hiker(sat(12, 5)), "12:05", night = false)

    @Test
    fun hikerDuringNight() = share("21-ecran", hiker(sat(12, 5)), "12:05", night = true)

    @Test
    fun hikerCard() = outingCard("21-carte", night = false, watcher = false)

    @Test
    fun hikerCardNight() = outingCard("21-carte", night = true, watcher = false)

    /**
     * 21a: the Position menu at 12:05 on Saturday, the outing entrusted (question 7, B): its last row, « Confier ma
     * sortie » in image 17, has become « Ma sortie »; the recording runs, so « Revenir par le même chemin » is there
     * too (question 5, A). tools/sortie/assemble.py puts the two rows in, as in images 11 and 17.
     */
    @Test
    fun positionDuring() = positionDuring("21a-position", lift = 0.dp, night = false)

    @Test
    fun positionDuringNight() = positionDuring("21a-position", lift = 0.dp, night = true)

    @Test
    fun positionDuringRaised() = positionDuring("21a-position-haut", lift = ROW, night = false)

    @Test
    fun positionDuringRaisedNight() = positionDuring("21a-position-haut", lift = ROW, night = true)

    @Test
    fun positionDuringRaisedTwice() = positionDuring("21a-position-haut2", lift = ROW * 2, night = false)

    @Test
    fun positionDuringRaisedTwiceNight() = positionDuring("21a-position-haut2", lift = ROW * 2, night = true)

    /** The row « Revenir par le même chemin » of image 11, for image 21a. */
    @Test
    fun returnRowDuring() = returnRowDuring(night = false)

    @Test
    fun returnRowDuringNight() = returnRowDuring(night = true)

    private fun returnRowDuring(night: Boolean) =
        part(if (night) "21a-revenir-nuit" else "21a-revenir", width = PANEL, night = night) {
            Surface(color = MaterialTheme.toolMap.panel) {
                Box(Modifier.newMark(outset = (-2).dp, corner = 8.dp)) {
                    MenuRow(
                        "Revenir par le même chemin",
                        subtitle = "Vers le départ · 5,20 km · 2 h 23",
                        trailing = { PanelChevron() },
                        onClick = {},
                    )
                }
            }
        }

    /**
     * The row of image 17 once the outing is entrusted, still the last of the menu, with the bottom of the panel under
     * it (as 17-ligne). A touch opens the sheet « Ma sortie » (image 21b).
     */
    @Test
    fun outingRow() = outingRow(night = false)

    @Test
    fun outingRowNight() = outingRow(night = true)

    private fun outingRow(night: Boolean) =
        part(if (night) "21a-sortie-nuit" else "21a-sortie", width = PANEL, night = night) {
            Surface(
                color = MaterialTheme.toolMap.panel,
                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
            ) {
                Box(Modifier.padding(bottom = 8.dp)) { OutingMenuRow() }
            }
        }

    /** The same row for image 21c, where the bottom of the panel cuts it: the row alone, without that bottom. */
    @Test
    fun outingRowCut() = outingRowCut(night = false)

    @Test
    fun outingRowCutNight() = outingRowCut(night = true)

    private fun outingRowCut(night: Boolean) =
        part(if (night) "21c-sortie-nuit" else "21c-sortie", width = PANEL, night = night) {
            Surface(color = MaterialTheme.toolMap.panel) { OutingMenuRow() }
        }

    @Composable
    private fun OutingMenuRow() {
        Box(Modifier.newMark(outset = (-2).dp, corner = 8.dp)) {
            MenuRow(
                "Ma sortie · retour prévu 17:00",
                icon = OperationIconsAlias.Shield,
                subtitle = "Confiée à Galaxy A54 · alarme à 17:30",
                trailing = { PanelChevron() },
                onClick = {},
            )
        }
    }

    /**
     * 21b: the sheet « Ma sortie », opened by its row (image 21a) over the map, at 12:05 on Saturday. The map is 10 dp
     * higher than in 21a: the name « Bois des Fayes » (682 to 693 dp on it, with its halo) lay across the top of the
     * sheet (688 dp); it now ends 5 dp above it, whole.
     */
    @Test
    fun outingSheet() = outingSheet(night = false)

    @Test
    fun outingSheetNight() = outingSheet(night = true)

    private fun outingSheet(night: Boolean) =
        shot("21b-ma-sortie-feuille", night) {
            Box(Modifier.fillMaxSize()) {
                MapScene(
                    map("noon"),
                    CAMERA,
                    gps(1511.0),
                    recording(178, 5_200.0),
                    topInset = 24.dp,
                    mapShift = (-10).dp,
                ) {
                    TargetHud(goTo(sat(12, 5), "midi", 3_060.0, 421.0, 127), 0.0, onStop = {}, onProfile = {})
                }
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = SCRIM)))
                StatusStrip("12:05", light = night, color = Color.Transparent)
                Column(Modifier.align(Alignment.BottomCenter).newMark(outset = (-3).dp, corner = 28.dp)) {
                    OutingSheet()
                    GestureStrip(MaterialTheme.colorScheme.surfaceContainerLow)
                }
            }
        }

    /** The Position menu of image 21a: recording for 2 h 58, sharing with the group, as [position] otherwise. */
    private fun positionDuring(
        name: String,
        lift: Dp,
        night: Boolean,
    ) {
        val out = folder()
        rule.setContent {
            Themed(night) {
                Box(Modifier.fillMaxSize()) {
                    MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0), positionOpen = true) {
                        TargetHud(goTo(sat(12, 5), "midi", 3_060.0, 421.0, 127), 0.0, onStop = {}, onProfile = {})
                    }
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        PositionMenuPanel(
                            state = duringState(),
                            onFollow = {},
                            onRealTime = {},
                            onRecorder = {},
                            onShare = {},
                            onHelp = {},
                            maxHeight = 914.dp - BAR - 96.dp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = BAR + 12.dp + lift),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val file = if (night) "$name-nuit" else name
        save(rule.onRoot().captureToImage(), out, file)
        bounds(out, file, "enregistreur" to row("Enregistreur de trace"), "partage" to row("Partage de position"))
    }

    /** The Position menu of 21a and 21c: recording for 2 h 58, sharing with the group, the barometer on. */
    private fun duringState() =
        PositionMenuState(
            realTime = true,
            follow = FollowChoice.FREE,
            recording = true,
            recordedMeters = 5_200.0,
            recordedMillis = 178 * MIN,
            sharing = true,
            groupMembers = 3,
            barometerAvailable = true,
            barometer = true,
            accuracyMeters = 4.0,
            altitudeMeters = 1511.0,
            altitudeFromBarometer = true,
            barometerCalibrated = true,
        )

    /**
     * 21c, the other way of question 16: the menu of 21a stops 8 dp under the pill of « Aller vers » and scrolls the
     * rest (BarPanel scrolls what it cannot show, without a scroll bar). The panel keeps the bottom of 21a and is drawn
     * at that height, the rows of today at its top; tools/sortie/assemble.py puts in the two rows of 21a and cuts what
     * goes past the bottom.
     */
    @Test
    fun positionStopped() = positionStopped(night = false)

    @Test
    fun positionStoppedNight() = positionStopped(night = true)

    private fun positionStopped(night: Boolean) {
        val out = folder()
        var pill by mutableStateOf(Rect.Zero)
        rule.setContent {
            Themed(night) {
                Box(Modifier.fillMaxSize()) {
                    MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0), positionOpen = true) {
                        Box(Modifier.onGloballyPositioned { pill = it.boundsInRoot() }) {
                            TargetHud(goTo(sat(12, 5), "midi", 3_060.0, 421.0, 127), 0.0, onStop = {}, onProfile = {})
                        }
                    }
                    // As in 21a: the screen less 12 dp, the bar and 12 dp under the panel.
                    val bottom = 914.dp - 12.dp - BAR - 12.dp
                    val height = bottom - with(LocalDensity.current) { pill.bottom.toDp() } - 8.dp
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        PositionMenuPanel(
                            state = duringState(),
                            onFollow = {},
                            onRealTime = {},
                            onRecorder = {},
                            onShare = {},
                            onHelp = {},
                            maxHeight = height,
                            modifier =
                                Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(bottom = BAR + 12.dp)
                                    .height(height)
                                    .testTag(PANEL_TAG),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val file = if (night) "21c-position-nuit" else "21c-position"
        save(rule.onRoot().captureToImage(), out, file)
        val panel = rule.onNodeWithTag(PANEL_TAG, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        bounds(
            out,
            file,
            "enregistreur" to row("Enregistreur de trace"),
            "partage" to row("Partage de position"),
            "panneau" to panel,
            "pastille" to pill,
        )
    }

    /** 22: the watcher's sharing screen when the outing comes, 09:08. */
    @Test
    fun watcherReceives() = share("22-ecran", watcher(sat(9, 8)), "09:08", night = false)

    @Test
    fun watcherReceivesNight() = share("22-ecran", watcher(sat(9, 8)), "09:08", night = true)

    @Test
    fun watcherCard() = outingCard("22-carte", night = false, watcher = true)

    /** 22, code: the real block « Vous veillez sur Pixel 7 » in the sharing screen (P41.8.3). */
    @Test
    fun codeWatcherReceives() {
        val out = folder()
        val outing =
            Outing(
                id = 0x51L,
                walker = 1L,
                watcher = 2L,
                walkerRev = 1,
                createdSec = sat(9, 7) / 1000,
                startSec = sat(9, 7) / 1000,
                returnSec = sat(17, 0) / 1000,
                marginMin = 30,
                startLat = 45.9237,
                startLon = 6.8694,
            )
        val watched =
            Watched(
                outing,
                "Pixel 7",
                AlarmKind.EXACT,
                sat(17, 30) / 1000,
                false,
                lastFix = PeerFix(45.93, 6.87, timeSec = sat(9, 8) / 1000),
            )
        rule.setContent {
            Themed(night = false) {
                Page("09:08") {
                    SharePage(watcher(sat(9, 8))) { WatchBlock(watched, onFinish = {}, onShow = {}, onDecline = {}) }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, "code-22-veilleur")
    }

    @Test
    fun watcherCardNight() = outingCard("22-carte", night = true, watcher = true)

    /** 22b: the notification that tells the watcher, phone locked, 09:08; a touch opens image 22. */
    @Test
    fun watcherNotification() =
        shot("22b-veilleur-notification", night = true, suffix = false) {
            LockScreen("09:08", "samedi 12 décembre") {
                NotificationCard(
                    time = "maintenant",
                    title = "Pixel 7 vous confie sa sortie",
                    text = "Retour prévu 17:00. Sans nouvelles à 17:30, ce téléphone sonnera.",
                    dark = true,
                    modifier = Modifier.newMark(),
                )
            }
        }

    @Test
    fun alarm() = alarm(night = false)

    @Test
    fun alarmNight() = alarm(night = true)

    /** 23: 17:30, no news: the watcher's phone rings, in full screen. */
    private fun alarm(night: Boolean) =
        shot("23-alarme-plein-ecran", night) {
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                    StatusStrip("17:30", light = night, color = Color.Transparent)
                    Box(Modifier.weight(1f).newMark(outset = (-4).dp, corner = 0.dp)) { AlarmScreen() }
                    GestureStrip(MaterialTheme.colorScheme.surface)
                }
                // At the top: the buttons of the alarm take the bottom of the screen.
                SchemaNote(SCHEMA_ALARM, Modifier.padding(top = 40.dp))
            }
        }

    /** 23, code: the real screen of the alarm (P41.8.4), the last position 0,74 km from the start. */
    @Test
    fun codeAlarm() =
        shot("code-23-alarme", night = false) {
            val outing =
                Outing(
                    id = 0x51L,
                    walker = 1L,
                    watcher = 2L,
                    walkerRev = 1,
                    createdSec = sat(9, 7) / 1000,
                    startSec = sat(9, 7) / 1000,
                    returnSec = sat(17, 0) / 1000,
                    marginMin = 30,
                    startLat = 45.9237,
                    startLon = 6.8694,
                )
            val fix = PeerFix(45.9237 + 740.0 / 111_195.0, 6.8694, timeSec = sat(16, 42) / 1000)
            val watched = Watched(outing, "Pixel 7", AlarmKind.EXACT, sat(17, 30) / 1000, false, fix)
            val texts = alarmTexts(LocalResources.current, watched, Formats())
            Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                StatusStrip("17:30", light = false, color = Color.Transparent)
                Box(Modifier.weight(1f)) { OutingAlarmScreen(sat(17, 30), texts, {}, {}, {}) }
                GestureStrip(MaterialTheme.colorScheme.surface)
            }
        }

    /** 25, code: the real « Que faire » (P41.8.4), 17:31, drawn without a map behind the way. */
    @Test
    fun codeWhatToDo() =
        shot("code-25-que-faire", night = false) {
            val outing =
                Outing(
                    id = 0x51L,
                    walker = 1L,
                    watcher = 2L,
                    walkerRev = 1,
                    createdSec = sat(9, 7) / 1000,
                    startSec = sat(9, 7) / 1000,
                    returnSec = sat(17, 0) / 1000,
                    marginMin = 30,
                    startLat = 45.9237,
                    startLon = 6.8694,
                    persons = 1,
                    wayText = "Par le Lac Vert ; voiture grise au parking des Granges",
                    way = fr.toolmap.core.p2p.OutingWay.Target(fr.toolmap.core.geo.LonLat(6.8813, 45.9381)),
                    rescueText =
                        RescueInfo("06 00 00 00 00", "Voiture grise au parking", "lampe frontale, couverture de survie")
                            .pack(),
                )
            val fix = PeerFix(45.92824, 6.87491, altM = 1108, accuracyM = 8, timeSec = sat(16, 42) / 1000, battery = 4)
            val w = Watched(outing, "Pixel 7", AlarmKind.EXACT, sat(17, 30) / 1000, false, fix)
            val texts = whatToDoTexts(LocalResources.current, w, sat(17, 31))
            Page("17:31") {
                Column(Modifier.fillMaxSize()) {
                    fr.toolmap.ui.ToolMapTopBar(
                        title = "Pixel 7 n'est pas de retour",
                        subtitle = texts.subtitle,
                        onBack = {},
                    )
                    WhatToDoScreen(w, texts, onCall = {}, onCopy = {})
                }
            }
        }

    /** 24: when Android does not let the alarm take the whole screen: the notification on the locked phone. */
    @Test
    fun alarmNotification() =
        shot("24-alarme-notification", night = true, suffix = false) {
            LockScreen("17:30", "samedi 12 décembre") {
                NotificationCard(
                    time = "maintenant",
                    title = "Pixel 7 n'est pas de retour",
                    text = "Retour prévu 17:00, marge de 30 min passée. Dernière position reçue à 16:42.",
                    actions = listOf("Je m'en occupe", "Sortie terminée"),
                    dark = true,
                    modifier = Modifier.newMark(),
                )
            }
        }

    /** 25: « Que faire », opened by « Je m'en occupe », 17:31. */
    @Test
    fun whatToDo() =
        shot("25-que-faire", night = false) {
            val last = Trace.mark("samedi-16h42")
            Page("17:31") {
                Column(Modifier.fillMaxSize()) {
                    fr.toolmap.ui.ToolMapTopBar(
                        title = "Pixel 7 n'est pas de retour",
                        subtitle = "Retour prévu 17:00 · alarme 17:30",
                        onBack = {},
                    )
                    WhatToDoScreen(
                        map = map("saturday"),
                        mark = Offset(last.x.toFloat(), last.y.toFloat()),
                        token =
                            MemberMarkerBitmap
                                .draw(LocalContext.current, look("fox_head", 0xFF1E88E5), "Pixel 7")
                                .asImageBitmap(),
                        name = "Pixel 7",
                        position = CoordinateFormat.decimalDegrees(last.lat, last.lon, 5),
                        dms = CoordinateFormat.degreesMinutesSeconds(last.lat, last.lon, 1),
                        modifier = Modifier.newMark(outset = (-4).dp, corner = 0.dp),
                    )
                }
            }
        }

    // ---- The pieces ------------------------------------------------------------------------------------------------

    private fun startSheet(
        name: String,
        minutes: Long,
        night: Boolean = false,
        turn: TurnaroundState? = null,
    ) {
        val out = folder()
        val file = if (night) "$name-nuit" else name
        rule.setContent {
            Themed(night) {
                MapScene(map("start"), CAMERA_START, gps(1041.0), recording = null, topInset = 24.dp)
                GoToStartSheet(
                    ui =
                        goTo(
                            tue(9, 7),
                            "depart",
                            8_260.0,
                            941.0,
                            minutes,
                        ).copy(previewing = true, askedAtMillis = null),
                    onChoose = { _, _, _ -> },
                    onGo = {},
                    onDismiss = {},
                    turn = turn,
                )
            }
        }
        rule.waitForIdle()
        save(rule.onAllNodes(isRoot()).onFirst().captureToImage(), out, "$file-carte")
        val sheet = rule.onNode(isDialog())
        save(sheet.captureToImage(), out, "$file-feuille")
        bounds(
            out,
            "$file-feuille",
            "chemins" to row("Par les chemins"),
            "chiffres" to row("8,26 km", merged = false, substring = true),
        )
    }

    /** The way back in the start sheet (image 1c), at the width of its column. */
    @Test
    fun startBand() =
        part("01c-bande", width = 379.dp) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
                Box(Modifier.padding(top = 10.dp)) {
                    SheetNote(
                        Turn.SOON,
                        "Aller et retour : au parking vers 17:00, après le dernier soleil (16:06). " +
                            "Demi-tour avant 13:00 pour rentrer au soleil.",
                        Modifier.newMark(),
                    )
                }
            }
        }

    private fun position(
        name: String,
        lift: Dp,
        saturday: Boolean = false,
    ) {
        val out = folder()
        rule.setContent {
            Themed(night = false) {
                val now = if (saturday) sat(9, 5) else tue(12, 5)
                Box(Modifier.fillMaxSize()) {
                    if (saturday) {
                        MapScene(map("start"), CAMERA_START, gps(1041.0), recording = null, positionOpen = true) {
                            TargetHud(goTo(now, "depart", 8_260.0, 941.0, 265), 0.0, onStop = {}, onProfile = {})
                        }
                    } else {
                        MapScene(map("noon"), CAMERA, gps(1511.0), recording(178, 5_200.0), positionOpen = true) {
                            TargetHud(goTo(now, "midi", 3_060.0, 421.0, 107), 0.0, onStop = {}, onProfile = {})
                        }
                    }
                    val state =
                        PositionMenuState(
                            realTime = true,
                            follow = FollowChoice.FREE,
                            recording = !saturday,
                            recordedMeters = if (saturday) 0.0 else 5_200.0,
                            recordedMillis = if (saturday) 0 else 178 * MIN,
                            sharing = saturday,
                            groupMembers = if (saturday) 3 else 0,
                            barometerAvailable = true,
                            barometer = true,
                            accuracyMeters = 4.0,
                            altitudeMeters = if (saturday) 1041.0 else 1511.0,
                            altitudeFromBarometer = true,
                            barometerCalibrated = true,
                        )
                    // As MapScreen: inside the safe area of the phone (nothing at the bottom: the system bars are
                    // hidden on the map), 12 dp above the bar (BAR high without its bleed), no scrim.
                    Box(Modifier.fillMaxSize().padding(12.dp)) {
                        PositionMenuPanel(
                            state = state,
                            onFollow = {},
                            onRealTime = {},
                            onRecorder = {},
                            onShare = {},
                            onHelp = {},
                            maxHeight = 914.dp - BAR - 96.dp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = BAR + 12.dp + lift),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, name)
        bounds(
            out,
            name,
            "enregistreur" to row("Enregistreur de trace"),
            "partage" to row("Partage de position"),
        )
    }

    private fun share(
        name: String,
        ui: ShareUi,
        time: String,
        night: Boolean,
    ) {
        val out = folder()
        rule.setContent { Themed(night) { Page(time) { SharePage(ui) } } }
        rule.waitForIdle()
        val file = if (night) "$name-nuit" else name
        save(rule.onRoot().captureToImage(), out, file)
        bounds(
            out,
            file,
            "alerte" to row("Envoyer une alerte au groupe"),
            "inviter" to row("Inviter", merged = false, clickable = true),
            "partager" to row("Partager ma position", merged = false),
        )
    }

    private fun outingCard(
        name: String,
        night: Boolean,
        watcher: Boolean,
    ) = part(if (night) "$name-nuit" else name, width = 387.dp, night = night) {
        Box(Modifier.background(MaterialTheme.colorScheme.background)) {
            if (watcher) {
                OutingCard(
                    icon = OperationIconsAlias.Visibility,
                    title = "Vous veillez sur Pixel 7",
                    lines =
                        listOf(
                            "Retour prévu 17:00 · alarme à 17:30" to false,
                            "Alarme réglée sur ce téléphone" to true,
                            "Dernière position reçue à 09:08" to false,
                        ),
                    // ⋮ « Je ne peux pas » (spec § 4.4).
                    menu = true,
                    modifier = Modifier.newMark(outset = (-2).dp),
                ) {
                    OutlinedButton(onClick = {}) { Text("Sortie terminée") }
                    TextButton(onClick = {}) { Text("Voir sur la carte") }
                }
            } else {
                OutingCard(
                    icon = OperationIconsAlias.Shield,
                    title = "Ma sortie · retour prévu 17:00",
                    lines =
                        listOf(
                            "Confiée à Galaxy A54, reçue à 09:08" to true,
                            "Son téléphone sonnera à 17:30 sans nouvelles" to false,
                        ),
                    menu = true,
                    modifier = Modifier.newMark(outset = (-2).dp),
                ) {
                    Button(onClick = {}) { Text("Terminer la sortie") }
                    OutlinedButton(onClick = {}) { Text("Changer l'heure") }
                }
            }
        }
    }

    @Composable
    private fun SharePage(
        ui: ShareUi,
        watchBlocks: @Composable () -> Unit = {},
    ) {
        MainPage(
            watchBlocks = watchBlocks,
            ui = ui,
            snackbar = SnackbarHostState(),
            onBack = {},
            onToggle = {},
            onSos = {},
            onCancelSos = {},
            onInvite = {},
            onScan = {},
            onPaste = {},
            onSettings = {},
            onHelp = {},
            onLeave = {},
            onProfile = {},
            onMessages = {},
            onOpenMember = {},
            onShowOnMap = { _, _ -> },
            onAlertBack = {},
        )
    }

    // ---- Question 17: « Enregistrer une zone » ----------------------------------------------------------------------

    /**
     * 7c: « Enregistrer une zone » today (P29.7, P20), the real panel over a zone of 10 x 10 km around the outing:
     * OpenTopoMap under the IGN slopes shown above 1500 m, so the panel has its row « Altitudes (pour IGN Pentes
     * (montagne)) ». The maps unfolded and scrolled down to it; the estimate is the app's.
     */
    @Test
    fun zoneToday() = zone("07c-zone-actuel", relief = null, night = false)

    @Test
    fun zoneTodayNight() = zone("07c-zone-actuel", relief = null, night = true)

    /**
     * 7d: question 17 A, the row « Altitudes (soleil, vue) » under it, checked as when « Heure de demi-tour » is on.
     */
    @Test
    fun zoneReliefChecked() = zone("07d-zone-altitudes-A", relief = true, night = false)

    @Test
    fun zoneReliefCheckedNight() = zone("07d-zone-altitudes-A", relief = true, night = true)

    /** 7e: question 17 B, the same row unchecked: the tool « Soleil et vue » has not been used. */
    @Test
    fun zoneReliefUnchecked() = zone("07e-zone-altitudes-B", relief = false, night = false)

    @Test
    fun zoneReliefUncheckedNight() = zone("07e-zone-altitudes-B", relief = false, night = true)

    private fun zone(
        name: String,
        relief: Boolean?,
        night: Boolean,
    ) {
        val out = folder()
        val fixture = MapsPanelFixture(builtin = true)
        try {
            // « 5,0 Go libres », as in the renders of the panel (OfflineRenderTest, P29.7).
            ShadowStatFs.registerStats(RuntimeEnvironment.getApplication().filesDir, 1_250_000, 1_220_000, 1_220_000)
            val vm = fixture.vm
            for (layer in vm.state.value.stack.topToBottom()) vm.removeLayer(layer.id)
            vm.addLayer("opentopomap")
            vm.addLayer("ign-pentes")
            val slopes = vm.state.value.stack.topToBottom().first { it.sourceId == "ign-pentes" }
            vm.setElevationRange(slopes.id, SLOPES_FROM, null, RangeLogic.AND)
            val density = RuntimeEnvironment.getApplication().resources.displayMetrics.density
            val frame = ZoneMap.frame(density)
            val camera = ZoneMap.camera
            // As MapScreen opens the mode, over what the screen shows; then the handles moved to the zone.
            val (north, west) = frame.ground(0.0, 0.0)
            val (south, east) = frame.ground(SCREEN_WIDTH.value.toDouble(), SCREEN_HEIGHT_DP)
            val tileZoom = ZoomMapping.forScreen(density.toDouble(), 1.0).toTileZoom(camera.zoom).toInt()
            fixture.maps.openSaveArea(ZoneShape.Rectangle(west, south, east, north), tileZoom, vm.state.value.stack)
            val zone = ZoneMap.zone
            fixture.maps.dragCorner(AreaCorner.NORTH_WEST, zone.north, zone.west)
            fixture.maps.dragCorner(AreaCorner.SOUTH_EAST, zone.south, zone.east)
            var shown by mutableStateOf<SaveAreaUi?>(null)
            var board: MarkBoard? = null
            rule.setContent {
                Themed(night) {
                    MarkLayer(Modifier.fillMaxSize()) {
                        val marks = LocalMarkBoard.current
                        SideEffect { board = marks }
                        val base = LocalResources.current
                        val labels = remember(base) { ReliefLabelResources(base) }
                        shown?.let { ZoneScene(map("zone"), camera, frame, it, fixture.maps, labels) }
                    }
                }
            }
            val end = System.currentTimeMillis() + ESTIMATE_TIMEOUT_MS
            while (fixture.maps.area.value?.estimating != false || fixture.maps.storageFigures.value == null) {
                check(System.currentTimeMillis() < end) { "Timed out waiting for the estimate of the zone" }
                rule.waitForIdle()
                Thread.sleep(POLL_MS)
            }
            val today = checkNotNull(fixture.maps.area.value)
            shown = if (relief == null) today else withRelief(today, relief)
            rule.waitForIdle()
            rule.onNodeWithText("Cartes").performClick()
            rule.waitForIdle()
            rule.onNode(hasText(if (relief == null) "Altitudes (pour" else "Altitudes ($RELIEF_FOR)", substring = true))
                .performScrollTo()
            rule.waitForIdle()
            val file = if (night) "$name-nuit" else name
            val panel = rule.onNodeWithTag(PANEL_TAG, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val found = mutableListOf(PANEL_TAG to panel, "altitudes" to row("Altitudes (pour", substring = true))
            if (relief != null) {
                val line = row("Altitudes ($RELIEF_FOR)")
                found += "soleil" to line
                val edge = 4 * density
                val outset = Rect(edge, edge, edge, edge)
                rule.runOnIdle { checkNotNull(board).marks["relief"] = MarkedArea(line, outset, true, 12 * density) }
                rule.waitForIdle()
            }
            save(rule.onRoot().captureToImage(), out, file)
            bounds(out, file, *found.toTypedArray())
        } finally {
            fixture.close()
        }
    }

    /** The row of question 17 under the rows of today, its figures in the estimate of the zone when it is checked. */
    private fun withRelief(
        today: SaveAreaUi,
        checked: Boolean,
    ): SaveAreaUi {
        val dem = today.rows.first { it.isElevation }.source
        val row =
            AreaRow(dem.copy(id = RELIEF_ID), checked, forMaps = listOf(RELIEF_FOR), minZoom = 9, maxZoom = 13)
        val ready = today.estimate as ZoneEstimate.Ready
        val estimate =
            if (checked) ZoneEstimate.Ready(ready.perSource + (RELIEF_ID to reliefFigures(today.selection))) else ready
        return today.copy(rows = today.rows + row, estimate = estimate)
    }

    /**
     * The elevation tiles the relief tools need around a zone, as the spec of p41-relief counts them (§ 9): zoom 13
     * over the zone and 3 km around it, 12 to 6 km, 11 to 12 km, 10 to 30 km, 9 to 60 km; each tile at 124 Kio, the
     * size behind its 110 tiles and 14 Mo for a zone of 10 x 10 km (the Terrarium tiles of mountains it measured: 124
     * to 149 Kio).
     */
    private fun reliefFigures(zone: AreaSelection): SourceEstimate {
        val middle = Math.toRadians((zone.north + zone.south) / 2)
        val perZoom =
            RELIEF_BANDS.associate { (z, km) ->
                val dLat = km * 1000 / 111_132.0
                val dLon = km * 1000 / (111_320.0 * cos(middle))
                val box = Bounds(zone.west - dLon, zone.south - dLat, zone.east + dLon, zone.north + dLat)
                z to TilePlanner.count(DownloadArea.Rectangle(box), z..z).getValue(z)
            }
        val tiles = perZoom.values.sum()
        return SourceEstimate(tiles, tiles * RELIEF_TILE_BYTES, perZoom)
    }

    /** One screen, put together by [content], saved as [name] (and « -nuit » by night, unless not [suffix]). */
    private fun shot(
        name: String,
        night: Boolean,
        suffix: Boolean = night,
        content: @Composable () -> Unit,
    ) {
        val out = folder()
        rule.setContent { Themed(night) { MarkLayer(Modifier.fillMaxSize(), content) } }
        rule.waitForIdle()
        save(rule.onRoot().captureToImage(), out, if (suffix) "$name-nuit" else name)
    }

    /** A piece to put into a render, [width] wide (0: as wide as it wants). */
    private fun part(
        name: String,
        width: Dp,
        night: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        val out = folder()
        // The part sits in a window of its own, with a transparent margin that gives room to the outline and the tag
        // of its marks; tools/sortie/assemble.py inserts the part, then lays its margin over what surrounds it. A
        // dialog window, since Robolectric captures it alone, with its transparency (the main window and a popup come
        // with what is under them).
        val side = minOf(ROOM, (SCREEN_WIDTH - width) / 2)
        rule.setContent {
            Themed(night) {
                Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
                    MarkLayer(Modifier.testTag(PART)) {
                        Box(Modifier.padding(horizontal = side, vertical = ROOM)) {
                            Box(Modifier.width(width)) { content() }
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        save(rule.onNodeWithTag(PART).captureToImage(), out, name)
        val margin = with(rule.density) { listOf(side.roundToPx(), ROOM.roundToPx()) }
        File(out, "$name.room.json").writeText(JSONArray(margin).toString())
    }

    /**
     * The settings with what the other functions of P41 gave them (bulletins of the slope, the barometer): the version
     * for the phone joins them all (P41, version d'essai).
     */
    private fun settingsViewModel(store: SettingsStore) =
        SettingsViewModel(store, BraClient(OkHttpClient()), FakePressureSource(available = true))

    private fun folder(): File {
        val folder = System.getProperty("toolmap.renders").orEmpty()
        assumeTrue("Renders are made with -Ptoolmap.renders=<folder>", folder.isNotEmpty())
        return File(folder, "r").apply { mkdirs() }
    }

    private fun map(scene: String) = picture(File(File(folder().parentFile, "maps"), "$scene.png"))

    private fun save(
        image: ImageBitmap,
        out: File,
        name: String,
    ) {
        val bitmap = image.asAndroidBitmap()
        FileOutputStream(File(out, "$name.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /**
     * The bounds of the node that holds [text], in pixels of its window; with [clickable], those of the nearest node
     * around it that reacts to a touch (a row of settings, a floating button).
     */
    private fun row(
        text: String,
        merged: Boolean = true,
        substring: Boolean = false,
        clickable: Boolean = false,
    ): Rect {
        val nodes =
            rule.onAllNodes(
                hasText(text, substring = substring),
                useUnmergedTree = !merged,
            ).fetchSemanticsNodes()
        check(nodes.isNotEmpty()) { "No node with « $text »" }
        var node: SemanticsNode? = nodes.first()
        if (clickable) {
            while (node != null && SemanticsActions.OnClick !in node.config) node = node.parent
            checkNotNull(node) { "No clickable node around « $text »" }
        }
        return node!!.boundsInRoot
    }

    private fun chipBounds(): Rect = row("2 h 58 · 5,20 km")

    private fun bounds(
        out: File,
        name: String,
        vararg rects: Pair<String, Rect>,
    ) {
        val json = JSONObject()
        for ((key, r) in rects) json.put(key, rect(r))
        File(out, "$name.json").writeText(json.toString(2))
    }

    private fun rect(r: Rect) = JSONArray(listOf(r.left, r.top, r.right, r.bottom))

    private companion object {
        const val MIN = 60_000L
        const val SCRIM = 0.32f
        const val PART = "part"
        const val PANEL_TAG = "panneau"
        const val SCREEN_HEIGHT_DP = 914.0

        /** IGN Pentes shown above this altitude (m): the map drawn in an elevation band of 7c to 7e. */
        const val SLOPES_FROM = 1500
        const val ESTIMATE_TIMEOUT_MS = 30_000L
        const val POLL_MS = 20L
        const val RELIEF_ID = "relief-soleil-vue"
        const val RELIEF_TILE_BYTES = 124L * 1024
        val RELIEF_BANDS = listOf(13 to 3.0, 12 to 6.0, 11 to 12.0, 10 to 30.0, 9 to 60.0)

        /** Height of the bar of the map without its bleed (barDp of MapScreen): 88.4 dp on the emulator, less 12 dp. */
        val BAR = 76.dp

        /** Height of a row of the panels (MenuRow). */
        val ROW = 56.dp

        /** Width of the screen of the emulator check. */
        val SCREEN_WIDTH = 411.dp

        /** The margin of a part, above and below it (and on its sides, as far as the screen goes). */
        val ROOM = 24.dp

        /** Width of the panels of the bar: the screen less 12 dp on each side. */
        val PANEL = 387.dp

        /** Width of the detail of the recording chip, as measured on its render (12-detail.png: 613 px). */
        val DETAIL = 306.5.dp

        val PARIS: ZoneId = ZoneId.of("Europe/Paris")

        val PEAK = NavTarget(45.97616, 6.90824, "Pointe de la Combe", "summit")

        val CAMERA get() = CameraState(Trace.centre.lat, Trace.centre.lon, 12.0, 0.0)

        val CAMERA_START get() = CAMERA

        fun tue(
            h: Int,
            m: Int,
        ): Long = ZonedDateTime.of(2026, 12, 8, h, m, 0, 0, PARIS).toInstant().toEpochMilli()

        fun sat(
            h: Int,
            m: Int,
        ): Long = ZonedDateTime.of(2026, 12, 12, h, m, 0, 0, PARIS).toInstant().toEpochMilli()

        fun gps(altitude: Double) =
            AltitudeStatus(
                altitude = Altitude(altitude, AltitudeSource.BAROMETER, 5.0),
                barometerAvailable = true,
                calibrated = true,
                accuracyMeters = 4.0,
            )

        fun recording(
            minutes: Long,
            meters: Double,
            ascent: Double = 520.0,
            descent: Double = 50.0,
        ) = RecordingUi(
            phase = RecorderState.RECORDING,
            trackId = 1L,
            live =
                LiveStats(
                    pointCount = 2_400,
                    segmentCount = 1,
                    distanceMeters = meters,
                    elapsedMillis = minutes * MIN,
                    movingMillis = minutes * MIN * 4 / 5,
                    ascentMeters = ascent,
                    descentMeters = descent,
                    currentSpeedMps = 0.8,
                ),
        )

        /** « Aller vers » Pointe de la Combe from the mark [at], [minutes] left; BRouter was asked 20 s ago. */
        fun goTo(
            now: Long,
            at: String,
            left: Double,
            ascent: Double,
            minutes: Long,
        ): GoToUi {
            val here = Trace.mark(at)
            return GoToUi(
                target = PEAK,
                routed = true,
                profile = RoutingProfiles.HIKING,
                intervalMillis = 2 * MIN,
                position = Fix(here.lat, here.lon, timeMillis = now, accuracyMeters = 4.0),
                progress =
                    GoToProgress(
                        offMeters = 3.0,
                        alongMeters = 0.0,
                        remainingMeters = left,
                        remainingAscentMeters = ascent,
                        remainingMillis = minutes * MIN,
                        headingDegrees = 24.0,
                        offRoute = false,
                        arrived = false,
                    ),
                askedAtMillis = now - 20_000L,
                nowMillis = now,
            )
        }

        fun look(
            icon: String,
            argb: Long,
        ) = MemberLook.pack(MemberLook.ICONS.indexOf(icon), argb.toInt())

        fun fix(
            now: Long,
            agoS: Long,
            lat: Double,
            lon: Double,
            alt: Int,
            battery: Int,
        ) = PeerFix(
            lat,
            lon,
            altM = alt,
            accuracyM = 6,
            speedMs = 0.0,
            timeSec = (now / 1000) - agoS,
            battery = battery,
        )

        /** The group seen from « Pixel 7 », who goes walking: « Galaxy A54 » stays in the valley. */
        fun hiker(at: Long): ShareUi {
            val now = System.currentTimeMillis()
            val start = Trace.mark("depart")
            val settings =
                ShareSettings(name = "Pixel 7", icon = MemberLook.ICONS.indexOf("fox_head"), color = 0xFF1E88E5.toInt())
            val self =
                MemberView(
                    1L,
                    "Pixel 7",
                    settings.look(),
                    MemberStatus.DIRECT,
                    true,
                    now,
                    fix(now, 5, start.lat, start.lon, 1041, 92),
                    emptyList(),
                )
            return ShareUi(
                settings = settings,
                inGroup = true,
                sharing = true,
                selfId = 1L,
                members = listOf(self, a54(now, self = false), s23(now)),
                messages = listOf(ShareMessage(2L, "Galaxy A54", "Bonne rando !", now - 3 * MIN, mine = false)),
                onServer = true,
                server = ServerState.ONLINE,
                myName = "Pixel 7",
            ).also { check(at > 0) }
        }

        /** The same group seen from « Galaxy A54 », the watcher. */
        fun watcher(at: Long): ShareUi {
            val now = System.currentTimeMillis()
            val start = Trace.mark("depart")
            val settings =
                ShareSettings(
                    name = "Galaxy A54",
                    icon = MemberLook.ICONS.indexOf("octopus"),
                    color = 0xFFEF6C00.toInt(),
                )
            val pixel =
                MemberView(
                    1L,
                    "Pixel 7",
                    look("fox_head", 0xFF1E88E5),
                    MemberStatus.DIRECT,
                    false,
                    now - 90_000L,
                    fix(now, 90, start.lat, start.lon, 1041, 92),
                    emptyList(),
                )
            return ShareUi(
                settings = settings,
                inGroup = true,
                sharing = true,
                selfId = 2L,
                members = listOf(a54(now, self = true), pixel, s23(now)),
                messages = listOf(ShareMessage(2L, "Galaxy A54", "Bonne rando !", now - 3 * MIN, mine = true)),
                onServer = true,
                server = ServerState.ONLINE,
                myName = "Galaxy A54",
            ).also { check(at > 0) }
        }

        fun a54(
            now: Long,
            self: Boolean,
        ) = MemberView(
            2L,
            "Galaxy A54",
            look("octopus", 0xFFEF6C00),
            MemberStatus.DIRECT,
            self,
            // A minute and a half: « Il y a 1 minute » at every run (seconds would change from one run to the next).
            if (self) now else now - 90_000L,
            fix(now, 90, 45.92100, 6.86500, 1035, 64),
            emptyList(),
        )

        fun s23(now: Long) =
            MemberView(
                3L,
                "Galaxy S23",
                look("robot_golem", 0xFF8E24AA),
                MemberStatus.DIRECT,
                false,
                now - 2 * MIN,
                fix(now, 120, 45.91800, 6.86200, 1030, 41),
                emptyList(),
            )
    }
}

/** A screen that is not the map: the status bar of Android over it, the bar of the gestures under it. */
@Composable
fun Page(
    time: String,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        StatusStrip(time, light = true, color = MaterialTheme.toolMap.shell)
        Box(Modifier.weight(1f)) { content() }
        GestureStrip(MaterialTheme.colorScheme.background)
    }
}

/** The locked phone: its wallpaper, the status bar without the time, the clock, the date and the notifications. */
@Composable
fun LockScreen(
    clock: String,
    date: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(Color(0xFF0E1A20))) {
        Column(Modifier.fillMaxSize()) {
            StatusStrip("", light = true, color = Color.Transparent)
            Shade(clock = clock, date = date, modifier = Modifier.weight(1f), content = content)
            GestureStrip(Color.Transparent)
        }
        // Above the gesture area, as the other sessions put it.
        SchemaNote(SCHEMA_LOCK, Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp))
    }
}

/** The status bar of Android: the time on the left, signal and battery on the right. */
@Composable
fun StatusStrip(
    time: String,
    light: Boolean,
    color: Color,
) {
    val ink = if (light) Color.White else Color(0xFF1B1C1F)
    Row(
        Modifier.fillMaxWidth().height(24.dp).background(color).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(time, color = ink, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Canvas(Modifier.size(width = 44.dp, height = 12.dp)) {
            val u = size.height
            // Signal: four bars.
            for (i in 0..3) {
                val h = u * (i + 1) / 4
                drawRect(ink, Offset(i * u * 0.32f, u - h), Size(u * 0.22f, h))
            }
            // Battery.
            val left = u * 1.9f
            drawRoundRect(
                ink,
                Offset(left, u * 0.15f),
                Size(u * 1.7f, u * 0.7f),
                CornerRadius(u * 0.12f),
                style =
                    Stroke(u * 0.1f),
            )
            drawRect(ink, Offset(left + u * 0.15f, u * 0.3f), Size(u * 1.1f, u * 0.4f))
            drawRect(ink, Offset(left + u * 1.72f, u * 0.38f), Size(u * 0.12f, u * 0.24f))
        }
    }
}

/** The bar of the gestures at the bottom of the screen, with its handle. */
@Composable
fun GestureStrip(color: Color) {
    // As on the emulator (aller-vers-feuille-depart.jpg, reglages-alertes-sombre.jpg): 108 x 3.8 dp, opaque.
    val handle = if (color.luminanceOf() > 0.5f) Color(0xFF636564) else Color(0xFFECEDEF)
    Box(Modifier.fillMaxWidth().height(24.dp).background(color), contentAlignment = Alignment.Center) {
        Box(Modifier.size(width = 108.dp, height = 3.8.dp).clip(RoundedCornerShape(1.9.dp)).background(handle))
    }
}

private fun Color.luminanceOf(): Float = if (alpha < 0.5f) 0f else 0.2126f * red + 0.7152f * green + 0.0722f * blue

/** The icons of the operations, under a name that does not clash with the other icon sets. */
private val OperationIconsAlias = fr.toolmap.operation.OperationIcons

/**
 * The map of « Enregistrer une zone » (tools/sortie/carte_zone.py) and its zone of 10 x 10 km (tools/sortie/zone.json).
 */
private object ZoneMap {
    private val json: JSONObject by lazy {
        val root = File(System.getProperty("fixtures.dir").orEmpty()).parentFile
        JSONObject(File(root, "tools/sortie/zone.json").readText())
    }

    val camera: CameraState
        get() =
            json.getJSONObject("centre").let {
                CameraState(it.getDouble("lat"), it.getDouble("lon"), json.getDouble("zoom"), 0.0)
            }

    val zone: AreaSelection
        get() =
            json.getJSONObject("zone").let {
                AreaSelection(it.getDouble("west"), it.getDouble("south"), it.getDouble("east"), it.getDouble("north"))
            }

    fun frame(density: Float): ZoneFrame =
        json.getJSONObject("park").let {
            ZoneFrame(
                it.getDouble("x"),
                it.getDouble("y"),
                it.getDouble("lat"),
                it.getDouble("lon"),
                json.getDouble("metersPerDp"),
                density,
            )
        }
}

/** The made-up places of `tools/sortie/carte.py`, read from `tools/sortie/trace.json`. */
private object Trace {
    /** A place of the scene: its coordinates, and where it is on the maps of the scenes (dp of the 411 dp screen). */
    data class Mark(
        val lat: Double,
        val lon: Double,
        val x: Double = 0.0,
        val y: Double = 0.0,
    )

    private val json: JSONObject by lazy {
        val root = File(System.getProperty("fixtures.dir").orEmpty()).parentFile
        JSONObject(File(root, "tools/sortie/trace.json").readText())
    }

    val centre: Mark get() = json.getJSONObject("centre").let { Mark(it.getDouble("lat"), it.getDouble("lon")) }

    /** The trail of the map, in dp, made a line of points of the same shape (for the small picture of a way). */
    fun trailPoints(): List<TrackPoint> {
        val t = json.getJSONArray("trail")
        val k = 1e-5 / Math.cos(Math.toRadians(45.9))
        return List(t.length()) { i ->
            val p = t.getJSONArray(i)
            TrackPoint(45.9 - p.getDouble(1) * 1e-5, 6.9 + p.getDouble(0) * k)
        }
    }

    fun mark(name: String): Mark =
        json.getJSONObject("marks").getJSONObject(name).let {
            Mark(it.getDouble("lat"), it.getDouble("lon"), it.optDouble("x", 0.0), it.optDouble("y", 0.0))
        }
}
