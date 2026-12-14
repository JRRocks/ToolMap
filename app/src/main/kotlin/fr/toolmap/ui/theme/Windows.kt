package fr.toolmap.ui.theme

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.material3.ModalBottomSheet as M3ModalBottomSheet
import androidx.compose.ui.window.Dialog as UiDialog
import androidx.compose.ui.window.Popup as UiPopup

/*
 * The windows of Compose that open on top of the activity (sheets, bare dialogs, popups) are called through these
 * wrappers only, like the dialogs and the menus of Controls.kt: each puts the red filter on its own window (P41.16,
 * `docs/specs/red-night-mode.md` § 3.3). Material's signatures, so that a screen switches by its imports only;
 * `WindowWrappersTest` refuses a call of Material's or of Compose's outside of `ui/theme`.
 */

/**
 * Material's sheet, which takes the red filter of the red night. [shape], [tonalElevation], [scrimColor] and
 * [contentWindowInsets] keep Material's defaults: the sheet of a received position sets them (P41 test version).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    containerColor: Color = BottomSheetDefaults.ContainerColor,
    tonalElevation: Dp = 0.dp,
    scrimColor: Color = BottomSheetDefaults.ScrimColor,
    dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
    contentWindowInsets: @Composable () -> WindowInsets = { BottomSheetDefaults.windowInsets },
    content: @Composable ColumnScope.() -> Unit,
) = M3ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    sheetState = sheetState,
    shape = shape,
    containerColor = containerColor,
    tonalElevation = tonalElevation,
    scrimColor = scrimColor,
    dragHandle = dragHandle,
    contentWindowInsets = contentWindowInsets,
) {
    RedNightWindow()
    content()
}

/** Compose's bare dialog, which takes the red filter of the red night. */
@Composable
fun Dialog(
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(),
    content: @Composable () -> Unit,
) = UiDialog(onDismissRequest = onDismissRequest, properties = properties) {
    RedNightWindow()
    content()
}

/** Compose's popup, which takes the red filter of the red night. */
@Composable
fun Popup(
    popupPositionProvider: PopupPositionProvider,
    onDismissRequest: (() -> Unit)? = null,
    properties: PopupProperties = PopupProperties(),
    content: @Composable () -> Unit,
) = UiPopup(
    popupPositionProvider = popupPositionProvider,
    onDismissRequest = onDismissRequest,
    properties = properties,
) {
    RedNightWindow()
    content()
}
