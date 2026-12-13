package fr.toolmap.received

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Material Symbols of the received positions (P41.10) missing from `material-icons-core`, drawn from their paths. */
object ReceivedIcons {
    val FormatQuote: ImageVector by lazy { icon("FormatQuote", "M6 17h3l2-4V7H5v6h3zm8 0h3l2-4V7h-6v6h3z") }

    private fun icon(
        name: String,
        pathData: String,
    ): ImageVector =
        ImageVector
            .Builder(
                name = name,
                defaultWidth = SIZE.dp,
                defaultHeight = SIZE.dp,
                viewportWidth = SIZE,
                viewportHeight = SIZE,
            ).addPath(pathData = addPathNodes(pathData), fill = SolidColor(Color.Black))
            .build()

    private const val SIZE = 24f
}
