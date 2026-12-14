package fr.toolmap.weather

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import fr.toolmap.R
import fr.toolmap.core.weather.Tendency
import fr.toolmap.core.weather.TendencyWord
import fr.toolmap.core.weather.WeatherReading
import fr.toolmap.core.weather.WeatherState
import fr.toolmap.ui.LocalFormats

/*
 * The texts of the weather barometer (P41.3.5, `docs/specs/barometer-weather.md` § 6.2, § 9.6), in the unit of
 * Réglages ▸ Unités: the words and the threshold stay in hectopascals whatever the unit shown.
 */

/** « 3 hPa en 3 h », or « 2,3 mmHg en 3 h (3 hPa) » out of hPa: the threshold is set in hPa. */
@Composable
fun thresholdText(hectopascals: Double): String {
    val fmt = LocalFormats.current
    val inHpa = fmt.thresholdHpa(hectopascals)
    return if (inHpa == null) {
        stringResource(R.string.pressure_in_3h, fmt.threshold(hectopascals))
    } else {
        stringResource(R.string.pressure_in_3h_hpa, fmt.threshold(hectopascals), inHpa)
    }
}

/**
 * The second line of the « Pression » row of the panel: « Baisse rapide : −4,4 hPa en 3 h », « Stable sur 3 h »…;
 * « Tendance après 3 h de mesures » before; « Pas encore de mesure » with no measure.
 */
@Composable
fun panelTendencyText(reading: WeatherReading?): String {
    val tendency = reading?.tendency
    return when {
        reading == null -> {
            stringResource(R.string.pressure_none)
        }

        tendency == null -> {
            stringResource(R.string.pressure_tendency_later)
        }

        tendency.word == TendencyWord.STABLE -> {
            stringResource(R.string.pressure_stable)
        }

        else -> {
            stringResource(panelWord(tendency.word), LocalFormats.current.pressureChange(tendency.changeHpa))
        }
    }
}

@StringRes
private fun panelWord(word: TendencyWord): Int =
    when (word) {
        TendencyWord.STABLE -> R.string.pressure_stable
        TendencyWord.FALLING -> R.string.pressure_falling
        TendencyWord.RISING -> R.string.pressure_rising
        TendencyWord.FALLING_FAST -> R.string.pressure_falling_fast
        TendencyWord.RISING_FAST -> R.string.pressure_rising_fast
    }

/** The pill of the screen: « −4,4 hPa en 3 h · baisse rapide ». */
@Composable
fun pillText(tendency: Tendency): String =
    stringResource(
        R.string.barometer_tendency,
        LocalFormats.current.pressureChange(tendency.changeHpa),
        stringResource(screenWord(tendency.word)),
    )

@StringRes
private fun screenWord(word: TendencyWord): Int =
    when (word) {
        TendencyWord.STABLE -> R.string.barometer_word_stable
        TendencyWord.FALLING -> R.string.barometer_word_falling
        TendencyWord.RISING -> R.string.barometer_word_rising
        TendencyWord.FALLING_FAST -> R.string.barometer_word_falling_fast
        TendencyWord.RISING_FAST -> R.string.barometer_word_rising_fast
    }

/** « 06:30 · au repos », « 06:30 · en marche », « 06:30 · en mouvement, sans position ». */
@Composable
fun lastMeasureText(
    time: String,
    state: WeatherState,
): String =
    when (state) {
        WeatherState.REST -> stringResource(R.string.barometer_last_rest, time)
        WeatherState.WALK -> stringResource(R.string.barometer_last_walk, time)
        WeatherState.BLIND -> stringResource(R.string.barometer_last_blind, time)
        WeatherState.NO_MEASURE -> time
    }
