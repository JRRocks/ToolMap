package fr.toolmap.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * Where the floating parts of the map go so that none covers another, at any width (V2): the arithmetic, in pixels,
 * of [MapTopChrome] and [MapBottomChrome].
 */
object ChromePlacement {
    /** A rectangle of the screen, in pixels. */
    data class Area(
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
    )

    /**
     * The panels of the top (recording, target, following...) stand beside the info boxes when they fit in the width
     * left of the screen, else below them.
     */
    fun panelsBesideBoxes(
        width: Int,
        boxesWidth: Int,
        panelsWidth: Int,
        gap: Int,
    ): Boolean = boxesWidth == 0 || panelsWidth <= width - boxesWidth - gap

    /**
     * The chip of the top right corner (the recording, P29.1) stays on the line of the boxes when both fit there, else
     * it goes under them, still on the right.
     */
    fun cornerBesideBoxes(
        width: Int,
        boxesWidth: Int,
        cornerWidth: Int,
        gap: Int,
    ): Boolean = cornerWidth == 0 || boxesWidth == 0 || boxesWidth + gap + cornerWidth <= width

    /** The left of the panels: centred on the screen when they can be, else just right of the boxes. */
    fun panelsX(
        width: Int,
        boxesWidth: Int,
        panelsWidth: Int,
        gap: Int,
        beside: Boolean,
    ): Int {
        val centred = ((width - panelsWidth) / 2).coerceAtLeast(0)
        return if (beside && boxesWidth > 0) max(centred, boxesWidth + gap) else centred
    }

    /** The top of the panels: level with the boxes beside them, else below them (and below the corner chip). */
    fun panelsY(
        boxesHeight: Int,
        gap: Int,
        beside: Boolean,
    ): Int = if (beside || boxesHeight == 0) 0 else boxesHeight + gap

    /** The buttons of the right (zoom, base swap) go above the bar when both do not fit on one line. */
    fun endAboveBar(
        width: Int,
        barWidth: Int,
        endWidth: Int,
        gap: Int,
    ): Boolean = endWidth > 0 && barWidth + gap + endWidth > width

    /** The credits of the maps wrap before the buttons of the right, which stand at their height. */
    fun attributionMaxWidth(
        width: Int,
        endWidth: Int,
        gap: Int,
    ): Int = if (endWidth == 0) width else (width - endWidth - gap).coerceAtLeast(0)

    /**
     * Whether the buttons of the right (zoom, base swap, compass), whose column starts at [endLeft], can rise beside the
     * pills of the top, which end at [pillsRight] (0 without pills): the pills leave them the width.
     */
    fun endBesidePills(
        pillsRight: Int,
        endLeft: Int,
        gap: Int,
    ): Boolean = pillsRight <= 0 || pillsRight + gap <= endLeft

    /** Where the buttons of the right may rise beside the pills of the top ([endRoom]). */
    data class EndRoom(
        /** The right of the pills they must clear to stand beside them, 0 without pills. */
        val pillsRight: Int,
        /** How high they may rise beside the pills. */
        val roomTop: Int,
    )

    /**
     * Where the buttons of the right may rise with a panel of the map open (question 10 of the test version, answer
     * A): beside the boxes, which end at [boxesRight], and the panels of the top, at [panelsRight], when these leave
     * them the width. What stands in the top right corner (the recording chip, the « Légende » pill), down to
     * [cornerBottom], stays above them: they stand under it, [gap] lower (question 12, answer a by default,
     * 2026-12-16: « + et − restent à côté des boîtes, sous la pastille »). With nothing in the corner, they rise to the
     * top of the chrome ([chromeTop]).
     */
    fun endRoom(
        boxesRight: Int,
        panelsRight: Int,
        cornerBottom: Int,
        chromeTop: Int,
        gap: Int,
    ): EndRoom = EndRoom(max(boxesRight, panelsRight), if (cornerBottom > 0) cornerBottom + gap else chromeTop)

    /**
     * How high a panel of the map (« Légende », « Conditions d'affichage » and « Zone du calque », « Réseau affiché »,
     * « Zones affichées ») may rise above the bar (question 10 of the test version, answer A, 2026-12-15). It never
     * rises over the pills of the top ([pillsBottom]) and a line of credits under them ([creditsHeight], [creditsGap]
     * above the panel). The buttons of the right, lifted with the panel ([endHeight] high, [gap] above it), stay beside
     * the pills when these leave them the width ([beside]), up to [roomTop]; else they stand under the pills, and the
     * panel stops lower for them. Nothing covers anything, and the panel keeps the most height it can, between [least]
     * and [most]. Pixels, from the top of the screen; the panel ends at [panelBottom].
     */
    fun mapPanelMaxHeight(
        panelBottom: Int,
        roomTop: Int,
        pillsBottom: Int,
        beside: Boolean,
        endHeight: Int,
        creditsHeight: Int,
        creditsGap: Int,
        gap: Int,
        least: Int,
        most: Int,
    ): Int {
        val room = panelBottom - pillsBottom
        val underCredits = room - gap - creditsHeight - creditsGap
        val forButtons =
            when {
                endHeight <= 0 -> underCredits
                beside -> panelBottom - roomTop - endHeight - gap
                else -> room - gap - endHeight - gap
            }
        return max(least, minOf(underCredits, forButtons, most))
    }

    /**
     * Whether the buttons of the right, [endHeight] high, still have their room above a panel of the map whose top is
     * at [panelTop] (question 10, answer A): beside the pills up to [roomTop], else under the pills. On the smallest
     * screens the panel keeps its least height and they make way while it is open; the pinch still zooms.
     */
    fun endFitsAbovePanel(
        panelTop: Int,
        roomTop: Int,
        pillsBottom: Int,
        beside: Boolean,
        endHeight: Int,
        gap: Int,
    ): Boolean = endHeight <= 0 || panelTop - gap - endHeight >= if (beside) roomTop else pillsBottom + gap

    /**
     * The part of the screen ([width] × [height]) that the info boxes, ending at [boxesRight] × [boxesBottom], leave
     * free: below them or right of them, whichever is larger. A zone being selected starts there, so that its handles
     * are not under the boxes.
     */
    fun freeOfBoxes(
        width: Int,
        height: Int,
        boxesRight: Int,
        boxesBottom: Int,
    ): Area {
        if (boxesRight <= 0 || boxesBottom <= 0) return Area(0, 0, width, height)
        val below = width.toLong() * (height - boxesBottom).coerceAtLeast(0)
        val right = (width - boxesRight).coerceAtLeast(0).toLong() * height
        return if (below >= right) Area(0, boxesBottom, width, height) else Area(boxesRight, 0, width, height)
    }
}

/**
 * Lets a part reach past the margins around it, to the edges of the screen: it is measured [start] + [end] wider and
 * [bottom] taller and drawn so, while its parent places it at the size it has without them. The bottom bar of P29.0
 * goes so through the padding of the chrome, to the sides of the screen and under the system bar.
 */
fun Modifier.bleed(
    start: Dp,
    end: Dp,
    bottom: Dp,
): Modifier =
    layout { measurable, constraints ->
        val s = start.roundToPx()
        val b = bottom.roundToPx()
        val width = constraints.maxWidth + s + end.roundToPx()
        val maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight + b else Constraints.Infinity
        val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width, maxHeight = maxHeight))
        layout(constraints.maxWidth, (placeable.height - b).coerceAtLeast(0)) { placeable.placeRelative(-s, 0) }
    }

/**
 * The place and the frame of a panel of the map that opens neither from the bar nor for a tool (« Conditions
 * d'affichage » and « Zone du calque », « Réseau affiché », « Zones affichées », « Légende »): above the bar and what
 * stands on it ([bottom], the room they take), never under the bar, which stays at the bottom of the screen without
 * moving (rule of the user, 2026-12-14: « Remet tout onglet au dessus des menus »). Like the panels of the bar
 * ([BarPanel]): 12 dp from the edges of the screen, the corners of [shape] and their shadow all around, at most
 * [maxHeight] high (the panels scroll inside). The panel's own bottom corners, square for the bottom edge where it used
 * to stand, are rounded off by the clip of the shadow.
 */
internal fun Modifier.aboveBarPanel(
    bottom: Dp,
    maxHeight: Dp,
    shape: Shape,
): Modifier =
    safeDrawingPadding()
        .padding(PANEL_MARGIN)
        .padding(bottom = bottom)
        .heightIn(max = maxHeight)
        .shadow(PANEL_ELEVATION, shape)

/**
 * Measured and kept, but neither placed, drawn nor touched unless [placed]: a panel covered by another (a panel of the
 * bar opened meanwhile) keeps what it shows, and comes back as it was when that one closes.
 */
internal fun Modifier.placedIf(placed: Boolean): Modifier =
    if (placed) {
        this
    } else {
        layout { measurable, constraints ->
            measurable.measure(constraints)
            layout(0, 0) {}
        }
    }

/** The margin of the panels of the map, from the edges of the screen (that of the panels of the bar). */
private val PANEL_MARGIN = 12.dp

/** The shadow of the panels of the map, that of the panels of the bar. */
private val PANEL_ELEVATION = 8.dp

/** The gap between two floating parts of the map. */
private val CHROME_GAP = 8.dp

/** The gap between the credits and the bar under them. */
private val ATTRIBUTION_GAP = 6.dp

/**
 * The top of the map: the info boxes in the left corner, the [corner] chip (recording) in the right one, and the
 * panels (target, following...) beside the boxes or below them, never over them (V2).
 */
@Composable
fun MapTopChrome(
    boxes: @Composable () -> Unit,
    panels: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    corner: @Composable () -> Unit = {},
    gap: Dp = CHROME_GAP,
) {
    Layout(
        contents = listOf({ Box { boxes() } }, { Box { panels() } }, { Box { corner() } }),
        modifier = modifier,
    ) { slots, constraints ->
        val panelsSlot = slots[1].first()
        val width = constraints.maxWidth
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val g = gap.roundToPx()
        val b = slots[0].first().measure(loose)
        val c = slots[2].first().measure(loose)
        val cornerBeside = ChromePlacement.cornerBesideBoxes(width, b.width, c.width, g)
        val cornerY = if (cornerBeside || b.height == 0) 0 else b.height + g
        // The panels share the line of the boxes with what the corner leaves of it, else they go under both.
        val line = if (c.width > 0) width - c.width - g else width
        val wanted = panelsSlot.maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(width)
        val beside =
            if (c.width == 0) {
                ChromePlacement.panelsBesideBoxes(width, b.width, wanted, g)
            } else {
                cornerBeside && wanted <= line - if (b.width > 0) b.width + g else 0
            }
        val room =
            if (beside && b.width > 0) {
                line - b.width - g
            } else if (beside) {
                line
            } else {
                width
            }
        val p = panelsSlot.measure(loose.copy(maxWidth = room.coerceAtLeast(0)))
        val x = ChromePlacement.panelsX(if (beside) line else width, b.width, p.width, g, beside)
        val above = max(b.height, if (c.height > 0) cornerY + c.height else 0)
        val y = ChromePlacement.panelsY(above, g, beside)
        layout(width, max(above, y + p.height).coerceAtMost(constraints.maxHeight)) {
            b.place(0, 0)
            c.place(width - c.width, cornerY)
            p.place(x, y)
        }
    }
}

/**
 * The parts of the top of the map as the map screen lays them out in [MapTopChrome]: [boxes] in the left corner (the
 * info boxes, or the figures of a route); in the right one the [recording] chip, then the « Légende » pill
 * ([legendPill]) under it, both on the right (« Pente 35 » : « mettre legend en haut à droite pour libérer de l'espace
 * au centre de l'écran », question V1 of the test version, answer a by default, 2026-12-16); the [panels] (target,
 * following...) beside them or below them. When the corner does not fit beside the boxes, it goes under them, still on
 * the right, the rule of the recording chip (question 13, answer a by default). [boxesModifier] and [cornerModifier]
 * go to the column of the boxes and to that of the corner, for their bounds.
 */
@Composable
internal fun MapTopParts(
    boxes: @Composable () -> Unit,
    panels: @Composable () -> Unit,
    recording: @Composable () -> Unit,
    legendPill: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    boxesModifier: Modifier = Modifier,
    cornerModifier: Modifier = Modifier,
) {
    MapTopChrome(
        boxes = { Box(boxesModifier) { boxes() } },
        panels = panels,
        corner = {
            Column(
                cornerModifier,
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(TOP_PARTS_GAP),
            ) {
                recording()
                legendPill?.invoke()
            }
        },
        modifier = modifier,
    )
}

/** The gap between two chips of the top right corner (the recording, the « Légende » pill), that of the boxes. */
private val TOP_PARTS_GAP = 6.dp


/**
 * [onSizeChanged] for the height of a panel that [MapBottomChrome] reads in its `lift`: the change reaches the credits
 * and the buttons of the right in the same layout pass. A state written while measuring is seen by the layouts that
 * read it only once the change is applied, at the next image; applied here, the chrome is placed again in this pass.
 * Without it, a panel open that grows (« Réseau mobile » when the network at the centre arrives, after a change of
 * theme) covered the credits for that image, held 2,6 to 6 s while the new map was set up (essai de la 0.4.1214,
 * D2 bis).
 */
fun Modifier.onHeightForChrome(onHeight: (Int) -> Unit): Modifier =
    onSizeChanged {
        onHeight(it.height)
        Snapshot.sendApplyNotifications()
    }

/**
 * The bottom of the map: the bar in the left corner with the credits above it, the buttons of the right (zoom, base
 * swap) beside the bar or above it when the screen is too narrow; the credits wrap before those buttons (V2). It fills
 * the height it is given.
 */
@Composable
fun MapBottomChrome(
    attribution: @Composable () -> Unit,
    bar: @Composable () -> Unit,
    end: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = CHROME_GAP,
    /**
     * The room taken above the bar by the panel of a tool (P29.10) and by a panel of the map: the attribution and the
     * end column go above it. Read where they are placed, not when the chrome is composed: the heights of the panels it
     * reads, measured in the same pass, lift them in the image where the panels open or change, not one image later (a
     * screen made anew, then held by the map being set up: the credits stayed half under the bottom of « Réseau
     * affiché », essai du 2026-12-15).
     */
    lift: () -> Dp = { 0.dp },
    /**
     * The bottom of the boxes of the top left (« Légende » pill included), in px from the top of this chrome: the
     * credits are not laid over them when a tall panel lifts them that high (essai du 2026-12-14).
     */
    ceiling: Int = 0,
) {
    Layout(
        contents = listOf({ Box { attribution() } }, { Box { bar() } }, { Box { end() } }),
        modifier = modifier,
    ) { slots, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val g = gap.roundToPx()
        val e = slots[2].first().measure(loose)
        val b = slots[1].first().measure(loose)
        val stacked = ChromePlacement.endAboveBar(width, b.width, e.width, g)
        val a =
            slots[0].first().measure(
                loose.copy(maxWidth = ChromePlacement.attributionMaxWidth(width, e.width, g)),
            )
        val barTop = height - b.height
        val aboveBar = if (b.height > 0 && a.height > 0) ATTRIBUTION_GAP.roundToPx() else 0
        layout(width, height) {
            val l = lift().roundToPx()
            b.place(0, barTop)
            // Beside the bar (a wide screen), the end column is not under the tool panel: it stays down.
            e.place(width - e.width, if (stacked) barTop - g - e.height - l else height - e.height)
            val attributionTop = barTop - aboveBar - a.height - l
            if (attributionTop >= ceiling) a.place(0, attributionTop)
        }
    }
}
