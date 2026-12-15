package fr.toolmap.datalayers

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import fr.toolmap.share.alertColors
import fr.toolmap.ui.theme.Button
import fr.toolmap.ui.theme.ToolMapTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Aperçus, not code of the app: what « Calculer ici » could say when the data it needs cannot be had (file of the
 * antennas or ARCEP tiles not published or not reachable; essai du 2026-12-14, point 1, not covered by the spec).
 * Today nothing changes on screen; A, B and C are the variants drawn for the next page of choices. Written on request
 * (-Ptoolmap.renders=<folder>).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], application = Application::class, qualifiers = "fr-rFR-w400dp-h1600dp-xxhdpi")
class NoticeFailureVariantsTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun light() = render(dark = false, scale = 1f, name = "echec-variantes-clair")

    @Test
    @Config(qualifiers = "fr-rFR-w400dp-h1900dp-night-xxhdpi")
    fun dark() = render(dark = true, scale = 1.3f, name = "echec-variantes-sombre-130")

    private fun render(
        dark: Boolean,
        scale: Float,
        name: String,
    ) {
        rule.setContent {
            ToolMapTheme(darkTheme = dark) {
                val density = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(density.density, scale)) {
                    Column(
                        Modifier.background(MaterialTheme.colorScheme.surface).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Tag("Aujourd'hui : rien ne change, le bouton reste actif")
                        Card(enabled = true, action = "Calculer ici")
                        Tag("A · une ligne dans l'encart, « Réessayer »")
                        Card(
                            enabled = true,
                            action = "Réessayer",
                            failure = "Le fichier des antennes n'a pas pu être téléchargé. Réessayez plus tard.",
                        )
                        Tag("B · un message en bas de l'écran, l'encart inchangé")
                        Card(enabled = true, action = "Calculer ici")
                        Snackbar { Text("Fichier des antennes introuvable : réseau pas calculé. Réessayez plus tard.") }
                        Tag("C · l'encart dit pourquoi, sans bouton")
                        Card(
                            enabled = false,
                            action = null,
                            text =
                                "Le fichier des antennes n'est pas encore disponible : " +
                                    "le calcul n'est pas possible pour l'instant.",
                        )
                    }
                }
            }
        }
        val folder = System.getProperty("toolmap.renders").orEmpty()
        if (folder.isEmpty()) return
        rule.waitForIdle()
        val bitmap = rule.onRoot().captureToImage().asAndroidBitmap()
        FileOutputStream(File(File(folder).apply { mkdirs() }, "$name.png")).use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Composable
    private fun Tag(text: String) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    /** The card of ComputeHereNotice, with what a variant adds. */
    @Composable
    private fun Card(
        enabled: Boolean,
        action: String?,
        failure: String? = null,
        text: String = "Altitudes de l'écran et de 30 km autour : ≈ 5,3 Mo, effacées après le calcul.",
    ) {
        val colors = alertColors(now = false)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = colors.container, contentColor = colors.content),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(DataLayerIcons.Antenna, contentDescription = null, modifier = Modifier.size(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Réseau pas encore calculé ici", style = MaterialTheme.typography.titleMedium)
                    Text(text, style = MaterialTheme.typography.bodyMedium)
                    if (failure != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp),
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(failure, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (action != null) {
                        Box(Modifier.padding(top = 6.dp)) {
                            Button(
                                onClick = {},
                                enabled = enabled,
                                modifier = Modifier.heightIn(min = 36.dp),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                colors =
                                    ButtonDefaults.buttonColors(
                                        containerColor = colors.button,
                                        contentColor = colors.onButton,
                                    ),
                            ) { Text(action, style = MaterialTheme.typography.titleSmall) }
                        }
                    }
                }
            }
        }
    }
}
