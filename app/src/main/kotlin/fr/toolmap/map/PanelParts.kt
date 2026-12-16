package fr.toolmap.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.toolmap.R
import fr.toolmap.draw.RouteIcons
import fr.toolmap.ui.ShrinkToFit
import fr.toolmap.ui.theme.DropdownMenu
import fr.toolmap.ui.theme.Switch
import fr.toolmap.ui.theme.TextButton
import fr.toolmap.ui.theme.toolMap

/*
 * The parts the panels of the bar are built from (P14.10), in the « Crête » style since P29.0 (docs/previews/
 * design-00-style.html, variant E): a petrol band that carries the title and stays while the panel scrolls, a block
 * that says how things are, tiles for the frequent commands, and rows whose second line gives the current value. The
 * main menu, the tracks, positioning and maps panels and the centre point's menu all use them, so that they look alike.
 */

/**
 * The frame of a panel of the bar: white, 18 dp corners, raised, at most [maxHeight]. The [header] stays at the top and
 * the [footer] at the bottom, next to the bar (the main menu's tiles, P29.2); the [content] scrolls between them when
 * the panel is taller.
 */
@Composable
internal fun BarPanel(
    maxHeight: Dp,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    /** How much of the panel's own background and shadow shows, 0 to 1 (a panel that fades away, P26.6). */
    containerAlpha: Float = 1f,
    /** False for a panel reduced to its band ([PanelFold]): neither content nor footer. */
    showContent: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                // A tap on the panel itself must not reach the scrim behind it, which closes the panel.
                .pointerInput(Unit) { detectTapGestures { } },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.toolMap.panel.copy(alpha = containerAlpha),
        shadowElevation = 8.dp * containerAlpha,
    ) {
        Column {
            header?.invoke()
            FoldableContent(folded = !showContent) {
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(vertical = 8.dp),
                    content = content,
                )
                footer?.invoke()
            }
        }
    }
}

/**
 * The petrol band at the top of a panel or a screen: [leading] (the logo, a back arrow), the [title] in white with a
 * [subtitle], the « ? » or other [actions] at the end.
 */
@Composable
internal fun PanelBand(
    title: String,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    /** Two lines for a subtitle that says two things (« Rando Multi-Zoom · 5 cartes », « 1 dessinée au zoom 14 »). */
    subtitleLines: Int = 1,
    /** Two lines for a title made of a name (the sheet of a map or a layer, choice Couches 33 a). */
    titleLines: Int = 1,
    /**
     * The chevron that reduces the panel to this band ([PanelFold]): placed after [actions] (« ? ») and before
     * [close] (✕), the band's title, subtitle and lines become the fold's while reduced, and a touch on the band opens it
     * again.
     */
    fold: PanelFold? = null,
    /** ✕, at the end of the band, after the chevron of [fold] (question 9 of the test version: « ? ⌄ ✕ »). */
    close: (@Composable RowScope.() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val tm = MaterialTheme.toolMap
    val folded = fold?.folded == true
    val shownTitle = if (folded) fold.title ?: title else title
    val shownSubtitle = if (folded) fold.subtitle ?: subtitle else subtitle
    val lines = if (folded) fold.subtitleLines ?: subtitleLines else subtitleLines
    val reopen = stringResource(R.string.panel_unfold)
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (folded) Modifier.clickable(onClickLabel = reopen) { fold.onFold(false) } else Modifier)
            .background(tm.shell)
            .heightIn(min = BAND_HEIGHT)
            .padding(start = if (leading == null) 16.dp else 4.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f).padding(start = if (leading == null) 0.dp else 8.dp, end = 8.dp)) {
            val titleStyle = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp)
            Text(
                shownTitle,
                style = titleStyle,
                color = tm.onShell,
                maxLines = titleLines,
                overflow = TextOverflow.Ellipsis,
                // Beside « ? ⌄ ✕ », a title of one line too long for it gets smaller just enough to hold whole, never
                // larger than the size chosen in Android (question 15 of the test version, answer a by default,
                // 2026-12-16, like the numbers of « Traces et waypoints », answer 8 b); « … » below the smallest.
                autoSize =
                    if (fold != null && titleLines == 1) {
                        ShrinkToFit(TITLE_SMALLEST, titleStyle.fontSize, TITLE_STEP)
                    } else {
                        null
                    },
            )
            if (shownSubtitle != null) {
                Text(
                    shownSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tm.onShellVariant,
                    maxLines = lines,
                    // A subtitle that does not hold says so (« … ») rather than losing its end unseen.
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        CompositionLocalProvider(LocalContentColor provides tm.onShell) {
            actions()
            // ‖ of the Sun tab while the time runs, before the chevron (relief, aperçus 45 to 47, variant A).
            if (folded) fold.extra?.invoke()
            if (fold != null) FoldButton(fold)
            close?.invoke(this)
        }
    }
}

/** The title band of a panel of the bar, with the « ? » at the end, as in AlpineQuest. */
@Composable
internal fun PanelHeader(
    title: String,
    onHelp: () -> Unit,
    /** The chevron that reduces the panel to this band, after the « ? » ([PanelFold]). */
    fold: PanelFold? = null,
) {
    PanelBand(title = title, fold = fold) {
        IconButton(onClick = onHelp) {
            Icon(MenuIcons.Help, contentDescription = stringResource(R.string.menu_help))
        }
    }
}

/** A small grey title inside a panel, over the group of rows or tiles it names. */
@Composable
internal fun PanelCaption(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
    )
}

/**
 * The block of a panel that says what is shown or going on now: a [title], a grey line under it, something at the
 * start (an icon, thumbnails) and at the end (a switch, a chevron). The [overline] says what the block is about; since
 * P29.0 it opens the grey line (« Carte affichée · IGN Cartes ») instead of standing in capitals over the title. With
 * [onClick] the whole block is a button.
 */
@Composable
internal fun StateCard(
    title: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = PANEL_INSET, vertical = 4.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.toolMap.tile)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 64.dp)
            .padding(start = 10.dp, end = if (trailing == null) 12.dp else 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val line = listOfNotNull(overline, subtitle).joinToString(" · ")
            if (line.isNotEmpty()) {
                Text(
                    line,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailing?.invoke()
    }
}

/** The icon of a [StateCard]: a disc of the primary colour, lighter when what it stands for is off. */
@Composable
internal fun StateIcon(
    icon: ImageVector,
    on: Boolean = true,
) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
    }
}

/** A row of [ActionTile]s, which share its width. */
@Composable
internal fun ActionTiles(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier.fillMaxWidth().padding(horizontal = PANEL_INSET, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/**
 * A frequent command as a tile: its petrol icon over a short name. A [highlighted] tile is the main action at the
 * crosshair of a tool (« Ajouter ici », « Insérer ici », P29.10); a tile with [selected] is a toggle (« Main levée »),
 * highlighted while on.
 */
@Composable
internal fun RowScope.ActionTile(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    minHeight: Dp = TILE_HEIGHT,
    highlighted: Boolean = false,
    selected: Boolean? = null,
    /** Share of the row: 2 for the one main action of a short row (« Poser ici »). */
    weight: Float = 1f,
    /** A main action that takes something away (« Retirer la zone », P19.8): in the error colours. */
    danger: Boolean = false,
    /** The colour of [icon] when it differs from the text's (the red sign of « Éviter cette zone »). */
    iconTint: Color? = null,
    /** Where the tile stands for the tutorial (`tutorialTarget`, P41.17.3); its height in a row of equal tiles. */
    modifier: Modifier = Modifier,
    /** In a row of tiles made as high as each other: icon and name from the top, the icons of the row on one line. */
    alignTop: Boolean = false,
    /** Lines the name may take: more where a large font would otherwise cut a word (« Enregistrer comme waypoint »). */
    maxLines: Int = 2,
    onClick: () -> Unit,
) {
    val lit = highlighted || selected == true
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        color =
            when {
                danger -> MaterialTheme.colorScheme.errorContainer
                lit -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.toolMap.tile
            },
        contentColor =
            when {
                danger -> MaterialTheme.colorScheme.error
                lit -> MaterialTheme.colorScheme.onSecondaryContainer
                else -> MaterialTheme.toolMap.onTile
            },
        modifier =
            modifier
                .weight(weight)
                .heightIn(min = minHeight)
                .alpha(if (enabled) 1f else DISABLED_ALPHA)
                .then(if (selected != null) Modifier.semantics { this.selected = selected } else Modifier),
    ) {
        Column(
            Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = if (alignTop) Arrangement.Top else Arrangement.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint ?: LocalContentColor.current)
            Spacer(Modifier.height(5.dp))
            TileLabel(label, maxLines)
        }
    }
}

/** What [TileLabel] keeps of the room it computes, for the rounding of the layout. */
private const val FIT_MARGIN = 0.95f

/**
 * The name of a tile, two lines at most, never cut inside a word: with a larger text (the user's phone, 1.3,
 * 2026-12-14) « Verrouiller » became « Verrouille / r »; the text then gets just small enough for its longest word.
 * Asked for its height before it is laid out (tiles made as high as each other by `IntrinsicSize.Min`, the sheet
 * « Position reçue »), it answers by measuring its text as it will draw it ([TileLabelPolicy]): the
 * [BoxWithConstraints] it is drawn in cannot answer, and the sheet failed to open.
 */
@Composable
private fun TileLabel(
    label: String,
    maxLines: Int,
) {
    val style = MaterialTheme.typography.labelMedium
    val measurer = rememberTextMeasurer()
    val width =
        remember(label, style) {
            label.split(' ').maxOf { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width }
        }
    Layout(
        content = {
            BoxWithConstraints(contentAlignment = Alignment.Center) {
                val fitted = fittedLabelStyle(style, constraints.maxWidth, width)
                Text(label, style = fitted, textAlign = TextAlign.Center, maxLines = maxLines)
            }
        },
        measurePolicy =
            remember(label, style, measurer, width, maxLines) {
                TileLabelPolicy(label, style, measurer, width, maxLines)
            },
    )
}

/** The style of a tile's name in [room] px, its longest word [wordWidth] px wide in [style]. */
private fun fittedLabelStyle(
    style: TextStyle,
    room: Int,
    wordWidth: Int,
): TextStyle {
    // A small margin: at exactly its width, the word still broke at the rounding of the layout.
    val scale = if (room in 1 until wordWidth) room.toFloat() / wordWidth * FIT_MARGIN else 1f
    return style.copy(fontSize = style.fontSize * scale)
}

/**
 * Lays a [TileLabel] out as its [BoxWithConstraints] lays itself out, and answers the questions of size asked before
 * the layout by measuring [label] with [measurer], in the style it will have at that width: the same height as the
 * text then drawn.
 */
private class TileLabelPolicy(
    private val label: String,
    private val style: TextStyle,
    private val measurer: TextMeasurer,
    private val wordWidth: Int,
    private val maxLines: Int,
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): MeasureResult {
        val box = measurables.first().measure(constraints)
        return layout(box.width, box.height) { box.place(0, 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
    ): Int = textHeight(width)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
    ): Int = textHeight(width)

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int = wordWidth

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int = measurer.measure(label, style, softWrap = false, maxLines = 1).size.width

    private fun textHeight(room: Int): Int =
        measurer
            .measure(
                label,
                fittedLabelStyle(style, room, wordWidth).copy(textAlign = TextAlign.Center),
                maxLines = maxLines,
                constraints = if (room == Constraints.Infinity) Constraints() else Constraints(maxWidth = room),
            ).size.height
}

/**
 * One line of a panel: an icon or a tick box, the name, a [subtitle] in grey that gives the current value, and what
 * goes at the end ([PanelSwitch], [PanelChevron]). With [switchOn] the row is a switch: it ends with one, and TalkBack
 * reads it as a switch, on or off (P29.2).
 */
@Composable
internal fun MenuRow(
    label: String,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    checked: Boolean? = null,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    indented: Boolean = false,
    /** The colour of [icon] when it shows a state (the recorder in red while it records); the text's otherwise. */
    iconTint: Color? = null,
    switchOn: Boolean? = null,
    minHeight: Dp = ROW_HEIGHT,
    /** What TalkBack says a tap does, and the state it reads, for a row that unfolds in place. */
    clickLabel: String? = null,
    stateText: String? = null,
    /** A dot before the [subtitle] (the red dot of a running recording, P29.5). */
    subtitleDot: Color? = null,
    /** The [subtitle] on one line, cut by « … » (the conditions of a layer, P41.1). */
    subtitleOneLine: Boolean = false,
    /** More room after the switch: 16 dp from the edge in all, as the switch of a layer's sheet (P41.1.8.3). */
    switchEnd: Dp = 0.dp,
    /** The colour of the [subtitle] when it warns (a fast drop of the pressure, P41.3.5); grey otherwise. */
    subtitleColor: Color? = null,
    /** A line under the [subtitle] in the error colour (data too old, spec § 6 of the data layers). */
    warning: String? = null,
    /** Where the row stands for the tutorial (`tutorialTarget`, P41.17.3). */
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val color =
        if (enabled) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = DISABLED_ALPHA)
        }
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .then(
                if (switchOn != null) {
                    Modifier.toggleable(
                        value = switchOn,
                        enabled = enabled,
                        role = Role.Switch,
                        onValueChange = { onClick() },
                    )
                } else {
                    Modifier.clickable(enabled = enabled, onClickLabel = clickLabel, onClick = onClick)
                },
            ).then(if (stateText != null) Modifier.semantics { stateDescription = stateText } else Modifier)
            .padding(
                start = if (indented) 40.dp else 16.dp,
                end = if (trailing == null && switchOn == null) 16.dp else 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(40.dp), contentAlignment = Alignment.CenterStart) {
            if (checked != null) {
                Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
            } else if (icon != null) {
                Icon(icon, contentDescription = null, tint = if (enabled && iconTint != null) iconTint else color)
            }
        }
        Column(Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge, color = color)
            if (subtitle != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (subtitleDot != null) {
                        Box(
                            Modifier
                                .padding(end = 6.dp)
                                .size(8.dp)
                                .border(1.5.dp, Color.White, CircleShape)
                                .padding(1.dp)
                                .background(subtitleDot, CircleShape),
                        )
                    }
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            when {
                                !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = DISABLED_ALPHA)
                                subtitleColor != null -> subtitleColor
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        maxLines = if (subtitleOneLine) 1 else Int.MAX_VALUE,
                        overflow = if (subtitleOneLine) TextOverflow.Ellipsis else TextOverflow.Clip,
                    )
                }
            }
            if (warning != null) {
                Text(warning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
        if (switchOn != null) {
            PanelSwitch(checked = switchOn)
            if (switchEnd > 0.dp) Spacer(Modifier.width(switchEnd))
        } else {
            trailing?.invoke()
        }
    }
}

/** The end of a row with a switch, which only shows the state (the row toggles it). */
@Composable
internal fun PanelSwitch(checked: Boolean) {
    Switch(checked = checked, onCheckedChange = null, modifier = Modifier.padding(start = 8.dp))
}

/** The end of a row that opens a screen or another panel. */
@Composable
internal fun PanelChevron() {
    Icon(
        Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

/**
 * The panel of a tool on the map (P29.10, « Équerre »): drawing, route, measure and print become panels of the bar,
 * which float above it as Cartes, Traces and Position do: the petrol band with the name of the tool and its figures in
 * [subtitle], ✕ to leave it ([onClose], read as [closeDescription]; none while the print frame is placed), then the
 * tiles and the commands of the tool, with a single filled button.
 */
@Composable
internal fun ToolPanel(
    title: String,
    maxHeight: Dp,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClose: (() -> Unit)? = null,
    closeDescription: String = stringResource(R.string.action_close),
    /** What stays at the foot while the content scrolls (the actions of the print confirmation). */
    footer: (@Composable () -> Unit)? = null,
    /** Before the title: the back arrow of a page opened from the panel (the settings of the print, P17.8). */
    leading: (@Composable () -> Unit)? = null,
    /** Before the close button: « Pour le groupe » of a track drawn for the group (P27). */
    tag: (@Composable () -> Unit)? = null,
    /** Two lines for a long subtitle (the reach of the relief of the sheet of a point, P41.4.5). */
    subtitleLines: Int = 1,
    /** A chevron that reduces the panel to its band without closing it ([PanelFold]); none when null. */
    fold: PanelFold? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    BarPanel(
        maxHeight = maxHeight,
        modifier = modifier,
        footer = footer,
        showContent = fold?.folded != true,
        header = {
            PanelBand(
                title = title,
                subtitle = subtitle,
                leading = leading,
                subtitleLines = subtitleLines,
                fold = fold,
                close =
                    onClose?.let { close ->
                        {
                            IconButton(onClick = close) {
                                Icon(Icons.Filled.Close, contentDescription = closeDescription)
                            }
                        }
                    },
            ) {
                tag?.invoke()
            }
        },
        content = content,
    )
}

/**
 * A panel of the bar reduced to its band to leave the map free (P41, aperçu 42, variant A, chosen on 2026-12-14 for
 * all the panels that let the map show): the chevron of the band, or a touch on the band once reduced, reduces or opens
 * it again; nothing changes on the map. Given to [PanelBand] (its « ? » and back arrow stay) or to [ToolPanel], with
 * `BarPanel(showContent = !folded)` around it; what it hides goes through [FoldableContent], which opens it again as it
 * was. [title] and [subtitle] replace those of the band while it is reduced, to say the state that matters (« Soleil ·
 * 10:30 »); null keeps the panel's own.
 */
data class PanelFold(
    val folded: Boolean,
    val onFold: (Boolean) -> Unit,
    val title: String? = null,
    val subtitle: String? = null,
    /** The lines of the subtitle while reduced; null keeps the band's. */
    val subtitleLines: Int? = null,
    /** A button shown before the chevron while reduced (‖ of the playback of the Sun tab, P41.4.5). */
    val extra: (@Composable () -> Unit)? = null,
)

/**
 * What [PanelFold] hides of a panel: shown while [folded] is false, and shown again as it was left, on the same tab, at
 * the same scroll, with the same parts unfolded (question 9 of the test version, answer A; essai 19 of the 0.4.1212
 * found « Imprimer à l'échelle » back at its top and « Données » of « Enregistrer une zone » folded again). Hidden, the
 * [content] leaves the composition: what it keeps with `rememberSaveable` (its scroll by `rememberScrollState`, a part
 * unfolded, a search typed) is held here meanwhile, instead of starting again. No layout of its own: the [content] is
 * laid out by the panel's column, its `weight` included.
 */
@Composable
internal fun FoldableContent(
    folded: Boolean,
    content: @Composable () -> Unit,
) {
    val hidden = rememberSaveableStateHolder()
    if (!folded) hidden.SaveableStateProvider(FOLDABLE_CONTENT, content)
}

/** The key of the content of a panel in its [rememberSaveableStateHolder]: one content per panel. */
private const val FOLDABLE_CONTENT = "foldable-content"

/** ⌄ to reduce, ⌃ to open again, on a light disc of the band (aperçu 42 A of the relief; question 9, 12 bands). */
@Composable
private fun FoldButton(fold: PanelFold) {
    IconButton(onClick = { fold.onFold(!fold.folded) }) {
        Box(
            Modifier.size(
                FOLD_DISC,
            ).background(MaterialTheme.toolMap.onShell.copy(alpha = FOLD_DISC_ALPHA), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (fold.folded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = stringResource(if (fold.folded) R.string.panel_unfold else R.string.panel_fold),
            )
        }
    }
}

private val FOLD_DISC = 36.dp
private const val FOLD_DISC_ALPHA = 0.14f

/**
 * The foot of a tool panel: undo and redo as icons, read « Annuler la dernière action » and « Rétablir » (the word
 * « Annuler » of a button is kept for giving up), a menu named by a text ([menu]: « Outils », « Garder… »), and the
 * main action at the end ([main]).
 */
@Composable
internal fun ToolFooter(
    onUndo: () -> Unit,
    canUndo: Boolean,
    onRedo: () -> Unit,
    canRedo: Boolean,
    menu: @Composable () -> Unit = {},
    main: @Composable () -> Unit = {},
) {
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = PANEL_INSET, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onUndo, enabled = canUndo) {
            Icon(RouteIcons.Undo, contentDescription = stringResource(R.string.draw_undo_a11y))
        }
        IconButton(onClick = onRedo, enabled = canRedo) {
            Icon(RouteIcons.Redo, contentDescription = stringResource(R.string.draw_redo))
        }
        menu()
        Spacer(Modifier.weight(1f))
        main()
    }
}

/** A menu of a tool panel named by a text and its arrow (« Outils ▾ »), opening [items], each given a way to close. */
@Composable
internal fun TextMenu(
    label: String,
    enabled: Boolean = true,
    items: @Composable ColumnScope.(close: () -> Unit) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { open = true }, enabled = enabled, contentPadding = TEXT_MENU_PADDING) {
            Text(label)
            Icon(RouteIcons.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) { items { open = false } }
    }
}

/** The side margin of the blocks and tiles inside a panel. */
internal val PANEL_INSET = 12.dp

private val TEXT_MENU_PADDING = PaddingValues(start = 12.dp, end = 6.dp)
private val ROW_HEIGHT = 56.dp
private val TILE_HEIGHT = 70.dp
private val BAND_HEIGHT = 56.dp

/** The smallest size a title of a band goes down to, and the step it goes down by (those of answer 8 b). */
private val TITLE_SMALLEST = 6.sp
private val TITLE_STEP = 0.25.sp
private const val DISABLED_ALPHA = 0.38f
