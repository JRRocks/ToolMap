package fr.toolmap.maps

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId

/**
 * The date of the phone the seasons of the layers are read on (P41.2.4, spec § 7); `null` (previews, tests): every
 * layer in season.
 */
val LocalToday = compositionLocalOf<LocalDate?> { null }

/** The date of the phone, read again at each return to the foreground and at midnight (spec § 7). */
@Composable
fun rememberToday(): LocalDate {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose {}
    }
    LaunchedEffect(today) {
        val midnight = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        delay(midnight - System.currentTimeMillis() + AFTER_MIDNIGHT_MS)
        today = LocalDate.now()
    }
    return today
}

/** A second past midnight: the new day is sure to be there. */
private const val AFTER_MIDNIGHT_MS = 1_000L
