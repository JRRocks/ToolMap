package fr.toolmap.smsshare

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Material Symbols of « Partager ma position » (P41.9.3) missing from `material-icons-core`, from their paths. */
object SmsShareIcons {
    val Sms: ImageVector by lazy {
        icon(
            "Sms",
            "M20 2H4c-1.1 0-1.99.9-1.99 2L2 22l4-4h14c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2z" +
                "M9 11H7V9h2v2zm4 0h-2V9h2v2zm4 0h-2V9h2v2z",
        )
    }

    val Contacts: ImageVector by lazy {
        icon(
            "Contacts",
            "M20 0H4v2h16V0zM4 24h16v-2H4v2zM20 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16" +
                "c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm-8 " +
                "2.75c1.24 0 2.25 1.01 2.25 2.25s-1.01 2.25-2.25 2.25S9.75 10.24 9.75 9 10.76 6.75 12 6.75z" +
                "M17 17H7v-1.5c0-1.67 " +
                "3.33-2.5 5-2.5s5 .83 5 2.5V17z",
        )
    }

    /** « Ouvrir les infos » (P41.9.5, `img/n12-8b.png`). */
    val OpenInNew: ImageVector by lazy {
        icon(
            "OpenInNew",
            "M19 19H5V5h7V3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2v-7h-2v7z" +
                "M14 3v2h3.59l-9.83 9.83 1.41 1.41L19 6.41V10h2V3h-7z",
        )
    }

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
