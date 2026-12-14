package fr.toolmap.tutorial

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import fr.toolmap.R
import fr.toolmap.core.problem.catchExpected
import fr.toolmap.core.tutorial.RecommendedMaps
import fr.toolmap.core.tutorial.TutorialFlow
import fr.toolmap.core.tutorial.TutorialStep
import fr.toolmap.core.tutorial.WelcomeCountry
import fr.toolmap.core.tutorial.WelcomeMap
import fr.toolmap.map.TutorialTexts
import fr.toolmap.ui.theme.Dialog
import fr.toolmap.ui.theme.toolMap
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt
import fr.toolmap.ui.theme.PillButton as Button

/** The veil of the welcome (§ 3.1, 40 %) and of the steps (§ 3.2, 60 %). */
internal const val WELCOME_VEIL = 0.4f
internal const val STEP_VEIL = 0.6f

/** The turquoise of ToolMap around the holes and on their numbers (§ 3.2), whatever the theme. */
private val RING = Color(0xFF5CC9C2)
private val BADGE_DIGIT = Color(0xFF163A4A)
private val RING_WIDTH = 3.dp
private val HOLE_MARGIN = 4.dp
private val HOLE_CORNER = 18.dp
private val BADGE = 22.dp

/** 13 sp at the normal text size. */
private val BADGE_DIGIT_SIZE = 13.dp

/** The badge stands on the top edge of a hole, its centre 28 dp from the hole's left side (`t1-a`, `t7`). */
private val BADGE_X = 28.dp

/**
 * The veil over the whole screen, bar included, pierced with one rounded hole per target, a turquoise ring around each
 * and its number in the order of the touches (answer 14 a). The screen under it gets no touch: a touch in a hole runs
 * [onHole], any other is swallowed (§ 3.2 « Gestes »). [holes] are in the window, like `tutorialTarget` records them.
 */
@Composable
internal fun TutorialVeil(
    holes: List<Rect>,
    alpha: Float,
    onHole: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    val margin = with(density) { HOLE_MARGIN.toPx() }
    val local = holes.map { it.translate(-origin).inflate(margin) }
    val zoneLabel = stringResource(R.string.tuto_a11y_zone)
    Box(
        modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.boundsInWindow().topLeft }
            .pointerInput(local, onHole) {
                detectTapGestures { at -> if (onHole != null && local.any { it.contains(at) }) onHole() }
            },
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            drawRect(Color.Black.copy(alpha = alpha))
            val corner = CornerRadius(HOLE_CORNER.toPx())
            val ring = RING_WIDTH.toPx()
            for (hole in local) {
                drawRoundRect(Color.Transparent, hole.topLeft, hole.size, corner, blendMode = BlendMode.Clear)
                drawRoundRect(
                    RING,
                    hole.topLeft - Offset(ring / 2, ring / 2),
                    Size(hole.width + ring, hole.height + ring),
                    CornerRadius(corner.x + ring / 2),
                    style = Stroke(ring),
                )
            }
        }
        local.forEachIndexed { index, hole ->
            val badge = with(density) { BADGE.toPx() }
            val x = hole.left + with(density) { BADGE_X.toPx() } - badge / 2
            Box(
                Modifier
                    .offset { IntOffset(x.roundToInt(), (hole.top - badge / 2).roundToInt()) }
                    .size(BADGE)
                    .background(RING, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${index + 1}",
                    color = BADGE_DIGIT,
                    // The badge keeps its 22 dp: its digit does not follow the text size of the phone (at 1.3 it
                    // overflowed, 2026-12-14); the bubble says the step in full.
                    fontSize = with(density) { BADGE_DIGIT_SIZE.toSp() },
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clearAndSetSemantics { },
                )
            }
            // TalkBack: each highlighted zone is read out, and a double tap goes on, like a touch in it.
            Box(
                Modifier
                    .offset { IntOffset(hole.left.roundToInt(), hole.top.roundToInt()) }
                    .size(with(density) { hole.width.toDp() }, with(density) { hole.height.toDp() })
                    .semantics {
                        contentDescription = "$zoneLabel ${index + 1}"
                        if (onHole != null) {
                            onClick {
                                onHole()
                                true
                            }
                        }
                    },
            )
        }
    }
}

/** The picture of a step: downloaded and shown, still coming, or none (the bubble then goes without it, `g-b`). */
internal sealed interface StepPicture {
    data class Ready(
        val file: File,
        val credit: String,
    ) : StepPicture

    data object Coming : StepPicture

    data object None : StepPicture
}

/**
 * The bubble of a step (§ 3.2, answer 14 a): its picture on top, the path, the title, the text on three lines so
 * that the buttons stay at the same place from one step to the next, then the buttons. A line of the guide has
 * « Guide » and « OK »; the end has « Terminer » only.
 */
@Composable
internal fun TutorialBubble(
    flow: TutorialFlow,
    picture: StepPicture,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = flow.step ?: return
    val texts = TutorialTexts.of(step)
    val path = stringResource(texts.path)
    val title = stringResource(texts.title)
    val text = stringResource(texts.text)
    val number = flow.number
    val head = if (number != null) stringResource(R.string.tuto_step_of, number, flow.count, path) else path
    val spokenPath = path.replace(" ▸ ", stringResource(R.string.tuto_a11y_then))
    // « C'est tout ! » already ends a sentence: no full stop after it.
    val spokenTitle = spokenSentence(title)
    val spoken =
        if (number != null) {
            stringResource(R.string.tuto_a11y_step, number, flow.count, spokenPath, spokenTitle, text)
        } else {
            stringResource(R.string.tuto_a11y_line, spokenPath, spokenTitle, text)
        }
    Surface(
        modifier = modifier.widthIn(max = BUBBLE_MAX_WIDTH).fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.toolMap.popup,
        shadowElevation = 6.dp,
    ) {
        Column {
            StepImage(picture)
            Column(
                Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp)
                    .clearAndSetSemantics { contentDescription = spoken },
            ) {
                Text(head, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.size(4.dp))
                Text(
                    title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.size(6.dp))
                // Three lines kept from step to step so that the buttons stay put (§ 3.2); the end and a line of the
                // guide have no next step: their bubble fits its text.
                val lines = if (number != null) STEP_TEXT_LINES else 1
                Text(text, fontSize = 14.sp, minLines = lines, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when {
                    flow.single -> {
                        TextButton(onClick = onGuide) { Text(stringResource(R.string.tuto_guide)) }
                        Spacer(Modifier.weight(1f))
                        Button(onClick = onNext) { Text(stringResource(R.string.tuto_ok)) }
                    }

                    step == TutorialStep.END -> {
                        Spacer(Modifier.weight(1f))
                        Button(onClick = onNext) { Text(stringResource(R.string.tuto_finish)) }
                    }

                    else -> {
                        TextButton(onClick = onSkip) { Text(stringResource(R.string.tuto_skip)) }
                        Spacer(Modifier.weight(1f))
                        Button(onClick = onNext) { Text(stringResource(R.string.tuto_next)) }
                    }
                }
            }
        }
    }
}

/** A title read by TalkBack as a sentence: a full stop after it, unless it already ends with one, « ! », « ? » or « … ». */
internal fun spokenSentence(title: String): String {
    val trimmed = title.trimEnd()
    return if (trimmed.lastOrNull() in SENTENCE_ENDS) trimmed else "$trimmed."
}

private val SENTENCE_ENDS = setOf('.', '!', '?', '…')

/** The lines the text of a numbered step keeps, whatever its length (§ 3.2). */
private const val STEP_TEXT_LINES = 3

/** The bubble is 12 dp from the edges, 420 dp at most (§ 3.2). */
internal val BUBBLE_MAX_WIDTH = 420.dp

/** The picture of the step, 2.25 times as wide as high, with its credit read by TalkBack (§ 3.2, § 3.4). */
@Composable
private fun StepImage(picture: StepPicture) {
    when (picture) {
        StepPicture.None -> {
            Unit
        }

        StepPicture.Coming -> {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(PICTURE_RATIO)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.BottomCenter,
            ) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }

        is StepPicture.Ready -> {
            val bitmap =
                remember(picture.file) {
                    catchExpected("tutorial.picture", IOException::class) {
                        BitmapFactory.decodeFile(picture.file.path) ?: throw IOException("not decoded")
                    }.getOrNull()
                }
            if (bitmap != null) {
                val spoken = stringResource(R.string.tuto_a11y_illustration, picture.credit)
                Image(
                    bitmap.asImageBitmap(),
                    contentDescription = spoken,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().aspectRatio(PICTURE_RATIO),
                )
            }
        }
    }
}

private const val PICTURE_RATIO = 2.25f

/**
 * The welcome (`t0`, answers 9 c and 13 a): the maps recommended for [country] (the one touched shows at once behind),
 * « Changer » for another country, « Passer le tuto » (keeps the map shown) and « Faire le tour ».
 */
@Composable
internal fun WelcomeCard(
    steps: Int,
    country: WelcomeCountry,
    chosen: WelcomeMap,
    onChoose: (WelcomeMap) -> Unit,
    onChangeCountry: () -> Unit,
    onSkip: () -> Unit,
    onTour: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val maps = RecommendedMaps.forCountry(country)
    Surface(
        modifier = modifier.widthIn(max = BUBBLE_MAX_WIDTH).fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.toolMap.popup,
        shadowElevation = 6.dp,
    ) {
        // Scrolls when it does not fit (landscape, large text): the buttons stay within reach.
        Column(Modifier.verticalScroll(rememberScrollState()).padding(top = 18.dp)) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Text(
                    stringResource(R.string.tuto_welcome_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    stringResource(
                        if (steps ==
                            SIX
                        ) {
                            R.string.tuto_welcome_text_six
                        } else {
                            R.string.tuto_welcome_text_five
                        },
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.size(12.dp))
                CountryLine(country, onChangeCountry)
            }
            Spacer(Modifier.size(6.dp))
            Column {
                maps.forEachIndexed { index, map ->
                    WelcomeMapRow(map, recommended = index == 0, selected = map == chosen) { onChoose(map) }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onSkip) { Text(stringResource(R.string.tuto_skip)) }
                Spacer(Modifier.weight(1f))
                Button(onClick = onTour) { Text(stringResource(R.string.tuto_tour)) }
            }
        }
    }
}

private const val SIX = 6

/** « Cartes conseillées pour la France · Changer ». */
@Composable
private fun CountryLine(
    country: WelcomeCountry,
    onChange: () -> Unit,
) {
    val variant = MaterialTheme.colorScheme.onSurfaceVariant
    val strong = MaterialTheme.colorScheme.onSurface
    val lead = stringResource(R.string.tuto_welcome_for)
    val name = stringResource(countryName(country))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = variant)) { append(lead) }
                append(' ')
                withStyle(SpanStyle(color = strong)) { append(name) }
                withStyle(SpanStyle(color = variant)) { append(" · ") }
            },
            style = MaterialTheme.typography.bodyLarge,
            // With a larger text the line wraps here: « Changer » keeps its width (seen at 1.3, 2026-12-14).
            modifier = Modifier.weight(1f, fill = false),
        )
        Text(
            stringResource(R.string.tuto_change),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable(role = Role.Button, onClick = onChange),
        )
    }
}

/** One map of the welcome: a radio, its name (and « Conseillée » for the first), what it shows. */
@Composable
private fun WelcomeMapRow(
    map: WelcomeMap,
    recommended: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val names = WelcomeMapTexts.of(map)
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(start = 8.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(horizontal = 8.dp))
        Spacer(Modifier.size(8.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(names.first),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (recommended) {
                    Spacer(Modifier.size(8.dp))
                    Text(
                        stringResource(R.string.tuto_recommended),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier =
                            Modifier
                                .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                stringResource(names.second),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** « Changer » (`code-pays`, answer « Tuto 20 » a): a dialog of the « Crête » style, one radio per country. */
@Composable
internal fun CountryDialog(
    current: WelcomeCountry,
    onChoose: (WelcomeCountry) -> Unit,
    onDismiss: () -> Unit,
) {
    // As in `code-pays`: 24 dp from the edges of the screen, 48 dp rows, « Annuler » right under the list.
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CountryList(current, onChoose, onDismiss)
    }
}

/** The content of [CountryDialog], drawn apart for the renders (a dialog's window is not in the captures). */
@Composable
internal fun CountryList(
    current: WelcomeCountry,
    onChoose: (WelcomeCountry) -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.toolMap.popup,
    ) {
        Column(Modifier.padding(top = 24.dp, bottom = 8.dp)) {
            Text(
                stringResource(R.string.tuto_welcome_for),
                modifier = Modifier.padding(horizontal = 24.dp).semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.size(16.dp))
            Column(Modifier.selectableGroup()) {
                for (country in WelcomeCountry.entries) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = country == current,
                                role = Role.RadioButton,
                                onClick = { onChoose(country) },
                            ).padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        RadioButton(selected = country == current, onClick = null)
                        Text(
                            stringResource(countryName(country)),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(end = 16.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        }
    }
}

internal fun countryName(country: WelcomeCountry): Int =
    when (country) {
        WelcomeCountry.FRANCE -> R.string.tuto_country_france
        WelcomeCountry.SWITZERLAND -> R.string.tuto_country_switzerland
        WelcomeCountry.GERMANY -> R.string.tuto_country_germany
        WelcomeCountry.USA -> R.string.tuto_country_usa
        WelcomeCountry.UK -> R.string.tuto_country_uk
        WelcomeCountry.OTHER -> R.string.tuto_country_other
    }

/** The name and the line of each map the welcome offers. */
internal object WelcomeMapTexts {
    fun of(map: WelcomeMap): Pair<Int, Int> =
        when (map.key) {
            "rando-ete" -> R.string.tuto_map_rando_ete to R.string.tuto_map_rando_ete_sub
            "rando-hiver" -> R.string.tuto_map_rando_hiver to R.string.tuto_map_rando_hiver_sub
            "ign-maps" -> R.string.tuto_map_ign_maps to R.string.tuto_map_ign_maps_sub
            "osm" -> R.string.tuto_map_osm to R.string.tuto_map_osm_sub
            "opentopomap" -> R.string.tuto_map_opentopomap to R.string.tuto_map_opentopomap_sub
            "swisstopo" -> R.string.tuto_map_swisstopo to R.string.tuto_map_swisstopo_sub
            "bkg-topplus" -> R.string.tuto_map_bkg to R.string.tuto_map_bkg_sub
            "usgs-topo" -> R.string.tuto_map_usgs to R.string.tuto_map_usgs_sub
            "os-outdoor" -> R.string.tuto_map_os_outdoor to R.string.tuto_map_os_outdoor_sub
            else -> R.string.tuto_map_cyclosm to R.string.tuto_map_cyclosm_sub
        }
}

/** Where the bubble goes: at the top while the targets are in the lower half (steps 1 to 6), at the bottom otherwise. */
internal fun bubbleOnTop(step: TutorialStep): Boolean = step != TutorialStep.END
