package fr.toolmap.navigate

import android.app.Application
import fr.toolmap.core.sortie.LimitFallback
import fr.toolmap.core.sortie.LimitSource
import fr.toolmap.core.sortie.ReturnLimitResult
import fr.toolmap.core.sortie.ReturnMode
import fr.toolmap.core.sortie.TurnaroundPhase
import fr.toolmap.core.sortie.TurnaroundResult
import fr.toolmap.core.sortie.TurnaroundState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The words of the turnaround time (docs/specs/sortie.md § 2.5, § 2.6), on the example of § 2.4. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class TurnaroundTextsTest {
    private val zone = ZoneId.of("Europe/Paris")
    private val texts = TurnaroundTexts(RuntimeEnvironment.getApplication().resources, zone)

    private fun tue(
        h: Int,
        m: Int,
    ) = ZonedDateTime.of(2026, 12, 8, h, m, 0, 0, zone).toInstant().toEpochMilli()

    private val lastSun =
        ReturnLimitResult(tue(16, 6), tue(16, 6), LimitSource.LAST_SUN, LimitSource.LAST_SUN, night = tue(17, 22))

    private fun state(
        phase: TurnaroundPhase,
        homeIfNow: Long,
        homeViaTarget: Long = tue(18, 11),
        limit: ReturnLimitResult = lastSun,
        silenced: Boolean = false,
    ) = TurnaroundState(
        phase = phase,
        result =
            TurnaroundResult.TurnBefore(
                targetArrival = tue(14, 12),
                turnBy = tue(13, 0),
                turnByExact = tue(13, 1),
                metersAhead = 1_300.0,
                elevation = 1_696.0,
                home = tue(16, 5),
                homeViaTarget = homeViaTarget,
            ),
        limit = limit,
        mode = ReturnMode.ROUND_TRIP,
        homeIfNow = homeIfNow,
        notify = null,
        silenced = silenced,
        hasElevation = true,
    )

    @Test
    fun `the band follows the states`() {
        val large = texts.band(state(TurnaroundPhase.LARGE, tue(14, 28)))
        assertEquals("Demi-tour avant 13:00 · dernier soleil 16:06", large)
        assertEquals(TurnTone.SOON, texts.tone(state(TurnaroundPhase.SOON, tue(15, 20))))
        assertEquals("Demi-tour maintenant · dernier soleil 16:06", texts.band(state(TurnaroundPhase.NOW, tue(16, 5))))
        // « Continuer »: the band stays, red, and says the arrival by the summit, at night.
        assertEquals(
            "Par le sommet : au départ vers 18:11, de nuit (17:22)",
            texts.band(state(TurnaroundPhase.NOW, tue(16, 5), silenced = true)),
        )
        assertEquals(
            "Il est 13:00 : faites demi-tour" to "En revenant maintenant, au départ vers 16:05.",
            texts.nowBanner(state(TurnaroundPhase.NOW, tue(16, 5)), tue(13, 0)),
        )
    }

    @Test
    fun `too late never reads at or before the limit it comes after`() {
        // 20 s past the last sun (16:06): the clock would say 16:06, « after 16:06 »; it says 16:07.
        val justLate = state(TurnaroundPhase.TOO_LATE, tue(16, 6) + 20_000L)
        assertEquals(
            "Même en faisant demi-tour maintenant, au départ vers 16:07, après le dernier soleil (16:06).",
            texts.notification(justLate, TurnaroundPhase.TOO_LATE, tue(13, 0))?.second,
        )
        assertEquals("16:07", texts.lateTime(lastSun, tue(16, 6) + 59_000L))
        // Later arrivals, and arrivals before the limit (a margin's deadline), keep their own time.
        assertEquals("16:09", texts.lateTime(lastSun, tue(16, 9) + 30_000L))
        assertEquals("16:05", texts.lateTime(lastSun, tue(16, 5)))
        // The chart of the sheet says the same time as its head; an arrival in time keeps its own.
        assertEquals("16:07", texts.chartTime(lastSun, tue(16, 6) + 20_000L))
        assertEquals("16:06", texts.chartTime(lastSun, tue(16, 6)))
        // After the night, the night is the reference.
        assertEquals("17:23", texts.lateTime(lastSun, tue(17, 22) + 5_000L))
    }

    @Test
    fun `a waypoint near the start names it`() {
        val named = state(TurnaroundPhase.NOW, tue(16, 5), silenced = true).copy(startName = "Parking des Granges")
        assertEquals("Par le sommet : à « Parking des Granges » vers 18:11, de nuit (17:22)", texts.band(named))
        assertEquals(
            "Il est 13:00 : faites demi-tour" to "En revenant maintenant, à « Parking des Granges » vers 16:05.",
            texts.nowBanner(named, tue(13, 0)),
        )
        assertEquals(
            "À « Parking des Granges » vers 16:05 · dernier soleil 16:06",
            texts.named("Au départ vers 16:05 · dernier soleil 16:06", "Parking des Granges"),
        )
        assertEquals("Au départ vers 16:05", texts.named("Au départ vers 16:05", null))
    }

    @Test
    fun `the start sheet says the round trip, and the sunset when the relief is missing`() {
        val (tone, line) = texts.sheetLine(state(TurnaroundPhase.LARGE, tue(9, 7), homeViaTarget = tue(17, 0)))
        assertEquals(TurnTone.SOON, tone)
        assertEquals(
            "Aller et retour : au départ vers 17:00, après le dernier soleil (16:06). " +
                "Demi-tour avant 13:00 pour rentrer au soleil.",
            line,
        )
        val sunset =
            ReturnLimitResult(
                deadline = tue(16, 48),
                time = tue(16, 48),
                source = LimitSource.SUNSET,
                requested = LimitSource.LAST_SUN,
                fallback = LimitFallback.NO_RELIEF,
                night = tue(17, 22),
            )
        val start = state(TurnaroundPhase.LARGE, tue(9, 7), homeViaTarget = tue(17, 0), limit = sunset)
        val (_, noRelief) = texts.sheetLine(start)
        assertEquals(
            "Aller et retour : au départ vers 17:00, après le coucher du soleil (16:48). " +
                "Demi-tour avant 13:00 pour rentrer avant le coucher du soleil. " +
                "Sans les altitudes autour du départ, le dernier soleil derrière les crêtes n'est pas connu : " +
                "l'heure suit le coucher du soleil (16:48), qui vient plus tard. " +
                "Pour le connaître hors ligne, enregistrez la zone avec ses altitudes.",
            noRelief,
        )
        val band = texts.band(state(TurnaroundPhase.LARGE, tue(12, 5), limit = sunset))
        assertEquals("Demi-tour avant 13:00 · coucher 16:48", band)
    }

    @Test
    fun `the notifications and the line of the screen off`() {
        assertEquals(
            "Demi-tour à 13:00" to
                "Pour rentrer au départ au soleil (jusqu'à 16:06). Par le sommet (14:12), au départ vers 18:11.",
            texts.notification(state(TurnaroundPhase.SOON, tue(15, 20)), TurnaroundPhase.SOON, tue(12, 30)),
        )
        assertEquals(
            "Vers Pointe de la Combe · 3,06 km · arrivée 14:12 · demi-tour 13:00",
            texts.background(
                "Vers Pointe de la Combe · 3,06 km · arrivée 14:12",
                state(TurnaroundPhase.LARGE, tue(14, 28)),
            ),
        )
        assertEquals("Vers X · 1 km", texts.background("Vers X · 1 km", null))
    }

    @Test
    fun `the sheet says where the time comes from`() {
        assertEquals(
            "Demi-tour avant 13:00 pour rentrer au départ au soleil (jusqu'à 16:06), par le même chemin et à votre allure.",
            texts.header(state(TurnaroundPhase.LARGE, tue(14, 28))),
        )
        assertEquals("Le dernier soleil, derrière les crêtes · 16:06", texts.limitRow(lastSun))
        val noRelief = lastSun.copy(source = LimitSource.SUNSET, fallback = LimitFallback.NO_RELIEF, time = tue(16, 48))
        assertEquals("Le dernier soleil, derrière les crêtes · pas connu ici", texts.limitRow(noRelief))
        assertEquals(true, texts.noReliefNote(noRelief)?.startsWith("Sans les altitudes autour du départ"))
        assertEquals(null, texts.noReliefNote(lastSun))
        // Image 7b names the start: « autour du parking ».
        assertEquals(
            true,
            texts.noReliefNote(
                noRelief,
                "Parking des Granges",
            )?.startsWith("Sans les altitudes autour de « Parking des Granges »,"),
        )
    }

    @Test
    fun `a band too long for one line breaks before its dot, which goes`() {
        assertEquals(
            "À « Parking des Granges » vers 16:12\ncoucher 16:47",
            bandLines("À « Parking des Granges » vers 16:12 · coucher 16:47"),
        )
        assertEquals("Au départ vers 16:12", bandLines("Au départ vers 16:12"))
    }

    @Test
    fun `on the way back the head of the sheet says the arrival at the start, not the objective behind`() {
        val back = state(TurnaroundPhase.RETURNING, tue(16, 8))
        assertEquals(texts.band(back), texts.header(back))
        assertTrue(!texts.header(back).contains("13:00"))
    }
}
