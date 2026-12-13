package fr.toolmap.maps

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The few icons the maps panels need that `material-icons-core` does not ship (eye, drop, layers, bookmark...).
 * Drawn on the usual 24 x 24 grid from Material path data; tinted by the `Icon` that shows them.
 */
object MapsIcons {
    val Visibility: ImageVector by lazy {
        icon(
            "Visibility",
            "M12,4.5C7,4.5 2.73,7.61 1,12c1.73,4.39 6,7.5 11,7.5s9.27,-3.11 11,-7.5c-1.73,-4.39 -6,-7.5 -11,-7.5z" +
                "M12,17c-2.76,0 -5,-2.24 -5,-5s2.24,-5 5,-5 5,2.24 5,5 -2.24,5 -5,5z" +
                "M12,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3 3,-1.34 3,-3 -1.34,-3 -3,-3z",
        )
    }

    val VisibilityOff: ImageVector by lazy {
        icon(
            "VisibilityOff",
            "M12,7c2.76,0 5,2.24 5,5 0,0.65 -0.13,1.26 -0.36,1.83l2.92,2.92c1.51,-1.26 2.7,-2.89 3.43,-4.75" +
                " -1.73,-4.39 -6,-7.5 -11,-7.5 -1.4,0 -2.74,0.25 -3.98,0.7l2.16,2.16C10.74,7.13 11.35,7 12,7z" +
                "M2,4.27l2.28,2.28 0.46,0.46C3.08,8.3 1.78,10.02 1,12c1.73,4.39 6,7.5 11,7.5 " +
                "1.55,0 3.03,-0.3 4.38,-0.84" +
                "l0.42,0.42L19.73,22 21,20.73 3.27,3 2,4.27z" +
                "M7.53,9.8l1.55,1.55c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.66 1.34,3 3,3 0.22,0 0.44,-0.03 0.65,-0.08" +
                "l1.55,1.55c-0.67,0.33 -1.41,0.53 -2.2,0.53 -2.76,0 -5,-2.24 -5,-5 0,-0.79 0.2,-1.53 0.53,-2.2z" +
                "M11.84,9.02l3.15,3.15 0.02,-0.16c0,-1.66 -1.34,-3 -3,-3l-0.17,0.01z",
        )
    }

    /** A drop: the opacity of a map. */
    val Opacity: ImageVector by lazy {
        icon(
            "Opacity",
            "M17.66,8L12,2.35 6.34,8C4.78,9.56 4,11.64 4,13.64s0.78,4.11 2.34,5.67 3.61,2.35 5.66,2.35 " +
                "4.1,-0.79 5.66,-2.35" +
                "S20,15.64 20,13.64 19.22,9.56 17.66,8z" +
                "M6,14c0.01,-2 0.62,-3.27 1.76,-4.4L12,5.27l4.24,4.38C17.38,10.77 17.99,12 18,14H6z",
        )
    }

    val Layers: ImageVector by lazy {
        icon(
            "Layers",
            "M11.99,18.54l-7.37,-5.73L3,14.07l9,7 9,-7 -1.63,-1.27 -7.38,5.74z" +
                "M12,16l7.36,-5.73L21,9l-9,-7 -9,7 1.63,1.27L12,16z",
        )
    }

    val Map: ImageVector by lazy {
        icon(
            "Map",
            "M20.5,3l-0.16,0.03L15,5.1 9,3 3.36,4.9c-0.21,0.07 -0.36,0.25 -0.36,0.48V20.5c0,0.28 0.22,0.5 0.5,0.5" +
                "l0.16,-0.03L9,18.9l6,2.1 5.64,-1.9c0.21,-0.07 0.36,-0.25 0.36,-0.48V3.5" +
                "c0,-0.28 -0.22,-0.5 -0.5,-0.5z" +
                "M15,19l-6,-2.11V5l6,2.11V19z",
        )
    }

    val Bookmark: ImageVector by lazy {
        icon("Bookmark", "M17,3L7,3c-1.1,0 -1.99,0.9 -1.99,2L5,21l7,-3 7,3L19,5c0,-1.1 -0.9,-2 -2,-2z")
    }

    /** Corner brackets: the "select an area" tool. */
    val CropFree: ImageVector by lazy {
        icon(
            "CropFree",
            "M3,5v4h2L5,5h4L9,3L5,3c-1.1,0 -2,0.9 -2,2z" +
                "M5,15L3,15v4c0,1.1 0.9,2 2,2h4v-2L5,19v-4z" +
                "M19,19h-4v2h4c1.1,0 2,-0.9 2,-2v-4h-2v4z" +
                "M19,3h-4v2h4v4h2L21,5c0,-1.1 -0.9,-2 -2,-2z",
        )
    }

    val Help: ImageVector by lazy {
        icon(
            "Help",
            "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2z" +
                "M13,19h-2v-2h2v2z" +
                "M15.07,11.25l-0.9,0.92C13.45,12.9 13,13.5 13,15h-2v-0.5c0,-1.1 0.45,-2.1 1.17,-2.83l1.24,-1.26" +
                "c0.37,-0.36 0.59,-0.86 0.59,-1.41 0,-1.1 -0.9,-2 -2,-2s-2,0.9 -2,2L8,9" +
                "c0,-2.21 1.79,-4 4,-4s4,1.79 4,4" +
                "c0,0.88 -0.36,1.68 -0.93,2.25z",
        )
    }

    /** « Télécharger une zone… » of the map menu (F4). */
    val Download: ImageVector by lazy { icon("Download", "M5,20h14v-2H5v2zM19,9h-4V3H9v6H5l7,7 7,-7z") }

    /** Six dots: the handle a layer is dragged by (P29.3). */
    val DragIndicator: ImageVector by lazy {
        icon(
            "DragIndicator",
            "M11 18c0 1.1-.9 2-2 2s-2-.9-2-2 .9-2 2-2 2 .9 2 2zm-2-8c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z " +
                "M9 4c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm6 4c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2z " +
                "M15 10c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
        )
    }

    val ArrowUpward: ImageVector by lazy {
        icon("ArrowUpward", "m4 12 1.41 1.41L11 7.83V20h2V7.83l5.58 5.59L20 12l-8-8-8 8z")
    }

    val ArrowDownward: ImageVector by lazy {
        icon("ArrowDownward", "m20 12-1.41-1.41L13 16.17V4h-2v12.17l-5.58-5.59L4 12l8 8 8-8z")
    }

    /** A crossed-out cloud: « Hors ligne… » at the foot of « Cartes et calques » (P34). */
    val CloudOff: ImageVector by lazy {
        icon(
            "CloudOff",
            "M19.35 10.04C18.67 6.59 15.64 4 12 4c-1.48 0-2.85.43-4.01 1.17l1.46 1.46C10.21 6.23 11.08 6 12 6" +
                "c3.04 0 5.5 2.46 5.5 5.5v.5H19c1.66 0 3 1.34 3 3 0 1.13-.64 2.11-1.56 2.62l1.45 1.45" +
                "C23.16 18.16 24 16.68 24 15c0-2.64-2.05-4.78-4.65-4.96zM3 5.27l2.75 2.74C2.56 8.15 0 10.77 0 14" +
                "c0 3.31 2.69 6 6 6h11.73l2 2L21 20.73 4.27 4 3 5.27zM7.73 10l8 8H6c-2.21 0-4-1.79-4-4s1.79-4 4-4h1.73z",
        )
    }

    /** Two discs that overlap: « Fusion » on the « Couleurs » page of a layer (P34). */
    val Blend: ImageVector by lazy {
        icon(
            "Blend",
            "M15 7.5c-1.43 0-2.75.43-3.86 1.16A6.98 6.98 0 0 0 7.5 7.5a7 7 0 0 0 0 14c1.34 0 2.6-.38 3.66-1.04" +
                "A6.98 6.98 0 0 0 15 21.5a7 7 0 0 0 0-14z",
        )
    }

    /** A palette without its holes: « Teinter » on the « Couleurs » page of a layer (P34). */
    val Tint: ImageVector by lazy {
        icon(
            "Tint",
            "M12 3c-4.97 0-9 4.03-9 9s4.03 9 9 9c.83 0 1.5-.67 1.5-1.5 0-.39-.15-.74-.39-1.01-.23-.26-.38-.61-.38-.99" +
                " 0-.83.67-1.5 1.5-1.5H16c2.76 0 5-2.24 5-5 0-4.42-4.03-8-9-8z",
        )
    }

    /** An « i » in a ring: « Détails » in the « Plus » menu of a layer (P34). */
    val InfoOutline: ImageVector by lazy {
        icon(
            "InfoOutline",
            "M11 7h2v2h-2zm0 4h2v6h-2zm1-9C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2z" +
                "m0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z",
        )
    }

    /** Two arrows in a circle: « Forcer la mise à jour » in the « Plus » menu of a layer (P34). */
    val Sync: ImageVector by lazy {
        icon(
            "Sync",
            "M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12" +
                "c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74C4.46 8.97 4 10.43 4 12" +
                "c0 4.42 3.58 8 8 8v3l4-4-4-4v3z",
        )
    }

    /** A bin: « Ne plus afficher » in the « Plus » menu of a layer (P34). */
    val Delete: ImageVector by lazy {
        icon("Delete", "M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z")
    }

    /** Sliders: « Conditions » of a layer. */
    val Tune: ImageVector by lazy {
        icon(
            "Tune",
            "M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10z" +
                "m-6-4h2V7h4V5h-4V3h-2v6z",
        )
    }

    /** A bookmark with a « + »: « Enregistrer l'affichage » as a favourite. */
    val BookmarkAdd: ImageVector by lazy {
        icon(
            "BookmarkAdd",
            "M21 7h-2v2h-2V7h-2V5h2V3h2v2h2v2zm-2 14-7-3-7 3V5c0-1.1.9-2 2-2h7" +
                "a5.002 5.002 0 0 0 5 7.9V21z",
        )
    }

    /** A circular arrow: « Réinitialiser » a condition, « Rétablir » the provided favourites. */
    val RestartAlt: ImageVector by lazy {
        icon(
            "RestartAlt",
            "M12 5V2L8 6l4 4V7c3.31 0 6 2.69 6 6 0 2.97-2.17 5.43-5 5.91v2.02" +
                "c3.95-.49 7-3.85 7-7.93 0-4.42-3.58-8-8-8z" +
                "m-6 8c0-1.65.67-3.15 1.76-4.24L6.34 7.34A8.014 8.014 0 0 0 4 13c0 4.08 3.05 7.44 7 7.93v-2.02" +
                "c-2.83-.48-5-2.94-5-5.91z",
        )
    }

    /** Material « save »: « Mettre à jour » the favourite the stack came from (P25.9). */
    val Save: ImageVector by lazy {
        icon(
            "Save",
            "M17 3H5a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14c1.1 0 2-.9 2-2V7l-4-4z" +
                "m-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z",
        )
    }

    /** Material « error »: a refused certificate in the test of the wizard (P29.6). */
    val Error: ImageVector by lazy {
        icon(
            "Error",
            "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2zM13,17h-2v-2h2v2zM13,13h-2V7h2v6z",
        )
    }

    /** Material « satellite_alt »: an aerial image without a tile to show (P29.6). */
    val SatelliteAlt: ImageVector by lazy {
        icon(
            "SatelliteAlt",
            "M15.44,0.59l-3.18,3.18c-0.78,0.78 -0.78,2.05 0,2.83l1.24,1.24 -0.71,0.71 -1.24,-1.24c-0.78,-0.78 -2.05," +
                "-0.78 -2.83,0L7.3,8.72c-0.78,0.78 -0.78,2.05 0,2.83l1.24,1.24 -0.71,0.71 -1.24,-1.24c-0.78,-0.78 " +
                "-2.05,-0.78 -2.83,0L0.59,15.44c-0.78,0.78 -0.78,2.05 0,2.83l3.54,3.54c0.78,0.78 2.05,0.78 2.83,0" +
                "l3.18,-3.18c0.78,-0.78 0.78,-2.05 0,-2.83l-1.24,-1.24 0.71,-0.71 1.24,1.24" +
                "c0.78,0.78 2.05,0.78 2.83,0" +
                "l1.41,-1.41c0.78,-0.78 0.78,-2.05 0,-2.83L13.84,9.6l0.71,-0.71 1.24,1.24c0.78,0.78 2.05,0.78 2.83,0" +
                "l3.18,-3.18c0.78,-0.78 0.78,-2.05 0,-2.83L18.26,0.59c-0.78,-0.79 -2.04,-0.79 -2.82,0z" +
                "M6.6,19.32l-1.06,1.06L2,16.85l1.06,-1.06 3.54,3.53zM8.72,17.2l-1.06,1.06 -3.54,-3.54 1.06,-1.06 " +
                "3.54,3.54zM18.26,7.66l-1.06,1.06 -3.54,-3.54 1.06,-1.06 3.54,3.54zM20.38,5.54L19.32,6.6l-3.54,-3.54 " +
                "1.06,-1.06 3.54,3.54zM14,21v2c4.97,0 9,-4.03 9,-9h-2c0,3.87 -3.13,7 -7,7z" +
                "M14,17v2c2.76,0 5,-2.24 5,-5h-2c0,1.66 -1.34,3 -3,3z",
        )
    }

    /** Material « phone_android »: the room left on the phone, beside the weight of a zone (P29.7). */
    val PhoneAndroid: ImageVector by lazy {
        icon(
            "PhoneAndroid",
            "M16,1L8,1C6.34,1 5,2.34 5,4v16c0,1.66 1.34,3 3,3h8c1.66,0 3,-1.34 3,-3L19,4c0,-1.66 -1.34,-3 -3,-3z" +
                "M14,21h-4v-1h4v1zM17.25,18L6.75,18L6.75,4h10.5v14z",
        )
    }

    /** « Exporter en .aqx… » of the map menu (F4). */
    val IosShare: ImageVector by lazy {
        icon(
            "IosShare",
            "M16,5l-1.42,1.42 -1.59,-1.59V16h-1.98V4.83L9.42,6.42 8,5l4,-4 4,4z" +
                "M20,10v11c0,1.1 -0.9,2 -2,2H6c-1.11,0 -2,-0.9 -2,-2V10c0,-1.11 0.89,-2 2,-2h3v2H6v11h12V10h-3V8h3" +
                "c1.1,0 2,0.89 2,2z",
        )
    }

    /** Material « article »: the full bulletin, a text kept on the phone (P41.1.7.5.1, aperçu `06-bulletin`). */
    val Article: ImageVector by lazy {
        icon(
            "Article",
            "M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2z" +
                "m-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z",
        )
    }

    /** Material « open_in_new »: a page that opens in the browser (« Sur meteofrance.com », P41.1.7.5.2). */
    val OpenInNew: ImageVector by lazy {
        icon(
            "OpenInNew",
            "M19 19H5V5h7V3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2v-7h-2v7z" +
                "M14 3v2h3.59l-9.83 9.83 1.41 1.41L19 6.41V10h2V3h-7z",
        )
    }

    /** Material « description »: the `.toolmap` file of « Partager des favoris » (P25.2). */
    val Description: ImageVector by lazy {
        icon(
            "Description",
            "M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6z" +
                "m2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z",
        )
    }

    /** Material « workspaces »: the favorites, in the backup (P33.2). */
    val Workspaces: ImageVector by lazy {
        icon(
            "Workspaces",
            "M6 13c-2.2 0-4 1.8-4 4s1.8 4 4 4 4-1.8 4-4-1.8-4-4-4z" +
                "m6-10C9.8 3 8 4.8 8 7s1.8 4 4 4 4-1.8 4-4-1.8-4-4-4z" +
                "m6 10c-2.2 0-4 1.8-4 4s1.8 4 4 4 4-1.8 4-4-1.8-4-4-4z",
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
            )
            .addPath(pathData = addPathNodes(pathData), fill = SolidColor(Color.Black))
            .build()

    private const val SIZE = 24
    private const val GRID = 24f
}
