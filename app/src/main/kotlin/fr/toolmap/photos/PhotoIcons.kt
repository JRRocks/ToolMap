package fr.toolmap.photos

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** The Material icons of the photos of the waypoints (P41.14) that `material-icons-core` does not ship. */
object PhotoIcons {
    /** « Ajouter », « Photo », « Ajouter une photo ». */
    val AddAPhoto: ImageVector by lazy {
        icon(
            "AddAPhoto",
            "M3 4V1h2v3h3v2H5v3H3V6H0V4h3zm3 6V7h3V4h7l1.83 2H21c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H5c-1.1 " +
                "0-2-.9-2-2V10h3zm7 9c2.76 0 5-2.24 5-5s-2.24-5-5-5-5 2.24-5 5 2.24 5 5 5zm-3.2-5c0 1.77 1.43 " +
                "3.2 3.2 3.2s3.2-1.43 3.2-3.2-1.43-3.2-3.2-3.2-3.2 1.43-3.2 3.2z",
        )
    }

    /** « Prendre une photo ». */
    val PhotoCamera: ImageVector by lazy { icon("PhotoCamera", PHOTO_CAMERA_PATH) }

    /** The path of [PhotoCamera] (24 × 24), also drawn on the map (pastille of the place of the shot). */
    const val PHOTO_CAMERA_PATH =
        "M9 2L7.17 4H4c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2h-3.17L15 2H9z" +
            "m3 15c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8.2c-1.77 0-3.2 1.43-3.2 3.2s1.43 " +
            "3.2 3.2 3.2 3.2-1.43 3.2-3.2-1.43-3.2-3.2-3.2z"

    /** « Suit la boussole du téléphone » (Material « Explore »). */
    val Explore: ImageVector by lazy {
        icon(
            "Explore",
            "M12 10.9c-.61 0-1.1.49-1.1 1.1s.49 1.1 1.1 1.1c.61 0 1.1-.49 1.1-1.1s-.49-1.1-1.1-1.1zM12 2C6.48 2 " +
                "2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm2.19 12.19L6 18l3.81-8.19L18 6l-3.81 8.19z",
        )
    }

    /** « Réglée à la main » (Material « Touch app »). */
    val TouchApp: ImageVector by lazy {
        icon(
            "TouchApp",
            "M9 11.24V7.5C9 6.12 10.12 5 11.5 5S14 6.12 14 7.5v3.74c1.21-.81 2-2.18 2-3.74C16 5.01 13.99 3 11.5 3S7 " +
                "5.01 7 7.5c0 1.56.79 2.93 2 3.74zm9.84 4.63l-4.54-2.26c-.17-.07-.35-.11-.54-.11H13v-6" +
                "c0-.83-.67-1.5-1.5-1.5S10 6.67 10 7.5v10.74l-3.43-.72c-.08-.01-.15-.03-.24-.03-.31 0-.59.13-.79.33" +
                "l-.79.8 4.94 4.94c.27.27" +
                ".65.44 1.06.44h6.79c.75 0 1.33-.55 1.44-1.28l.75-5.27c.01-.07.02-.14.02-.2 0-.62-.38-1.16-.91-1.38z",
        )
    }

    /** « Boussole à calibrer » (Material « Compass calibration »). */
    val CompassCalibration: ImageVector by lazy {
        icon(
            "CompassCalibration",
            "M12 13a4 4 0 1 0 0 8a4 4 0 1 0 0-8zM12 3C8.1 3 4.56 4.59 2 7.15l5 5c1.28-1.28 3.05-2.08 " +
                "5-2.08s3.72.79 5 2.08l5-5C19.44 4.59 15.9 3 12 3z",
        )
    }

    /** « Choisir dans la galerie », « Dans la galerie ». */
    val PhotoLibrary: ImageVector by lazy {
        icon(
            "PhotoLibrary",
            "M22 16V4c0-1.1-.9-2-2-2H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2zm-11-4l2.03 " +
                "2.71L16 11l4 5H8l3-4zM2 6v14c0 1.1.9 2 2 2h14v-2H4V6H2z",
        )
    }

    /** « Effacée », « Absente ». */
    val BrokenImage: ImageVector by lazy {
        icon(
            "BrokenImage",
            "M21 5v6.59l-3-3.01-4 4.01-4-4-4 4-3-3.01V5c0-1.1.9-2 2-2h14c1.1 0 2 .9 2 2zm-3 6.42l3 3.01V19c0 " +
                "1.1-.9 2-2 2H5c-1.1 0-2-.9-2-2v-6.58l3 2.99 4-4 4 4 4-3.99z",
        )
    }

    /** « Dans la galerie » on a photo ToolMap does not read. */
    val Image: ImageVector by lazy {
        icon(
            "Image",
            "M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 " +
                "3.01L14.5 12l4.5 6H5l3.5-4.5z",
        )
    }

    /** A link of a GPX in the sheet. */
    val Link: ImageVector by lazy {
        icon(
            "Link",
            "M3.9 12c0-1.71 1.39-3.1 3.1-3.1h4V7H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h4v-1.9H7c-1.71 0-3.1-1.39-3.1-3.1z" +
                "M8 13h8v-2H8v2zm9-6h-4v1.9h4c1.71 0 3.1 1.39 3.1 3.1s-1.39 3.1-3.1 3.1h-4V17h4c2.76 0 5-2.24 " +
                "5-5s-2.24-5-5-5z",
        )
    }

    val OpenInNew: ImageVector by lazy {
        icon(
            "OpenInNew",
            "M19 19H5V5h7V3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2v-7h-2v7zM14 3v2h3.59l-9.83 " +
                "9.83 1.41 1.41L19 6.41V10h2V3h-7z",
        )
    }

    /** The date of the photo in the viewer. */
    val Schedule: ImageVector by lazy {
        icon(
            "Schedule",
            "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 " +
                "0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z",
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
                viewportWidth = GRID,
                viewportHeight = GRID,
            ).addPath(pathData = addPathNodes(pathData), fill = SolidColor(Color.Black))
            .build()

    private const val SIZE = 24
    private const val GRID = 24f
}
