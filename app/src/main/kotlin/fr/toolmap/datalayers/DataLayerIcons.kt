package fr.toolmap.datalayers

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Material icons (filled) of the data layers that `material-icons-core` lacks (P41.12). */
object DataLayerIcons {
    /** « legend_toggle »: the « Légende » pill (spec § 3.6). */
    val LegendToggle: ImageVector by lazy {
        icon(
            "LegendToggle",
            "M20,15H4v-2h16V15zM20,17H4v2h16V17zM15,11l5,-3.55L20,5l-5,3.55L10,5L4,8.66L4,11l5.92,-3.61L15,11z",
        )
    }

    /** « pets »: a quiet zone for wildlife (its sheet, its line « Zones affichées »; aperçus 08). */
    val Pets: ImageVector by lazy {
        icon(
            "Pets",
            "M4.5,9.5m-2.5,0a2.5,2.5 0,1 1,5 0a2.5,2.5 0,1 1,-5 0" +
                "M9,5.5m-2.5,0a2.5,2.5 0,1 1,5 0a2.5,2.5 0,1 1,-5 0" +
                "M15,5.5m-2.5,0a2.5,2.5 0,1 1,5 0a2.5,2.5 0,1 1,-5 0" +
                "M19.5,9.5m-2.5,0a2.5,2.5 0,1 1,5 0a2.5,2.5 0,1 1,-5 0" +
                "M17.34,14.86c-0.87,-1.02 -1.6,-1.89 -2.48,-2.91 -0.46,-0.54 -1.05,-1.08 -1.75,-1.32 " +
                "-0.11,-0.04 -0.22,-0.07 -0.33,-0.09 -0.25,-0.04 -0.52,-0.04 -0.78,-0.04s-0.53,0 -0.79,0.05" +
                "c-0.11,0.02 -0.22,0.05 -0.33,0.09 -0.7,0.24 -1.28,0.78 -1.75,1.32 -0.87,1.02 -1.6,1.89 -2.48,2.91 " +
                "-1.31,1.31 -2.92,2.76 -2.62,4.79 0.29,1.02 1.02,2.03 2.33,2.32 0.73,0.15 3.06,-0.44 5.54,-0.44" +
                "h0.18c2.48,0 4.81,0.58 5.54,0.44 1.31,-0.29 2.04,-1.31 2.33,-2.32 0.31,-2.04 -1.3,-3.49 -2.61,-4.8z",
        )
    }

    /** « database »: the line « Données » of « Enregistrer une zone » (aperçu 10-enregistrer-zone-A). */
    val Database: ImageVector by lazy {
        icon(
            "Database",
            "M12,2C7.58,2 4,3.34 4,5v2c0,1.66 3.58,3 8,3s8,-1.34 8,-3V5c0,-1.66 -3.58,-3 -8,-3z" +
                "M4,9.5v3c0,1.66 3.58,3 8,3s8,-1.34 8,-3v-3c-1.6,1.3 -4.6,2 -8,2s-6.4,-0.7 -8,-2z" +
                "M4,15v4c0,1.66 3.58,3 8,3s8,-1.34 8,-3v-4c-1.6,1.3 -4.6,2 -8,2s-6.4,-0.7 -8,-2z",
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
