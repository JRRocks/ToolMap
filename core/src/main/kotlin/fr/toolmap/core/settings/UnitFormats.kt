package fr.toolmap.core.settings

import fr.toolmap.core.geo.Utm
import fr.toolmap.core.track.TrackFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan

/**
 * Bearings as the user reads them (AlpineQuest's « Bearing unit »): degrees, NATO mils (6 400 per turn) or gradians
 * (400 per turn). Pure functions.
 */
object BearingFormat {
    fun perTurn(unit: BearingUnit): Int =
        when (unit) {
            BearingUnit.DEGREES -> 360
            BearingUnit.MILS -> 6400
            BearingUnit.GRADIANS -> 400
        }

    /** The bearing in `[0, 360)` degrees, whatever the input. */
    fun normalize(degrees: Double): Double = ((degrees % 360.0) + 360.0) % 360.0

    /** The bearing in the unit, in `[0, perTurn)` after rounding: `359.7°` is `0°`, not `360°`. */
    fun value(
        degrees: Double,
        unit: BearingUnit,
    ): Int {
        val turn = perTurn(unit)
        return Math.round(normalize(degrees) * turn / 360.0).toInt() % turn
    }

    /** `128°`, `2 844 mil`, `142 gon`. */
    fun format(
        degrees: Double,
        unit: BearingUnit,
        locale: Locale = Locale.getDefault(),
    ): String {
        val v = value(degrees, unit)
        return when (unit) {
            BearingUnit.DEGREES -> String.format(locale, "%d°", v)
            BearingUnit.MILS -> String.format(locale, "%d mil", v)
            BearingUnit.GRADIANS -> String.format(locale, "%d gon", v)
        }
    }
}

/** Slopes (AlpineQuest's « Slope unit »): a percentage, as `+12 %`, or an angle, as `+6.8°`. */
object SlopeFormat {
    fun format(
        percent: Double,
        unit: SlopeUnit,
        locale: Locale = Locale.getDefault(),
    ): String =
        when (unit) {
            SlopeUnit.PERCENT -> TrackFormat.grade(percent, locale)
            SlopeUnit.DEGREES -> String.format(locale, "%+.1f°", Math.toDegrees(atan(percent / 100.0)))
        }
}

/** Pressures (AlpineQuest's « Pressure unit »). The value is kept in hectopascals, as the barometer gives it. */
object PressureFormat {
    const val MMHG_PER_HPA = 0.750062
    const val INHG_PER_HPA = 0.0295300

    /** The typographic minus of the changes (« −4,4 hPa »), not the hyphen. */
    const val MINUS = '\u2212'

    fun value(
        hectopascals: Double,
        unit: PressureUnit,
    ): Double =
        when (unit) {
            PressureUnit.HPA -> hectopascals
            PressureUnit.MMHG -> hectopascals * MMHG_PER_HPA
            PressureUnit.INHG -> hectopascals * INHG_PER_HPA
        }

    /** `953.54 hPa`, `715.12 mmHg`, `28.15 inHg`. */
    fun format(
        hectopascals: Double,
        unit: PressureUnit,
        locale: Locale = Locale.getDefault(),
    ): String =
        when (unit) {
            PressureUnit.HPA -> String.format(locale, "%.2f hPa", value(hectopascals, unit))
            PressureUnit.MMHG -> String.format(locale, "%.2f mmHg", value(hectopascals, unit))
            PressureUnit.INHG -> String.format(locale, "%.2f inHg", value(hectopascals, unit))
        }

    fun symbol(unit: PressureUnit): String =
        when (unit) {
            PressureUnit.HPA -> "hPa"
            PressureUnit.MMHG -> "mmHg"
            PressureUnit.INHG -> "inHg"
        }

    /**
     * The sea-level pressure of the weather barometer (P41.3, `docs/specs/barometer-weather.md` § 6.2), rounded: its
     * absolute value is only right within 1 or 2 hPa. `1010 hPa`, `758 mmHg`, `29,84 inHg`.
     */
    fun seaLevel(
        hectopascals: Double,
        unit: PressureUnit,
        locale: Locale = Locale.getDefault(),
    ): String = seaLevelNumber(hectopascals, unit, locale) + " " + symbol(unit)

    /** The figure of [seaLevel] alone, for the big number of the « Baromètre » screen: `1010`, `758`, `29,84`. */
    fun seaLevelNumber(
        hectopascals: Double,
        unit: PressureUnit,
        locale: Locale = Locale.getDefault(),
    ): String = number(value(hectopascals, unit), if (unit == PressureUnit.INHG) 2 else 0, locale)

    /**
     * A change of pressure, signed with the typographic minus: `−4,4 hPa`, `+1,2 hPa`, `−3,3 mmHg`, `−0,13 inHg`
     * (one decimal, two in inches); no sign when it rounds to nothing (`0,0 hPa`).
     */
    fun change(
        hectopascals: Double,
        unit: PressureUnit,
        locale: Locale = Locale.getDefault(),
    ): String {
        val magnitude = number(abs(value(hectopascals, unit)), if (unit == PressureUnit.INHG) 2 else 1, locale)
        val sign =
            when {
                magnitude.none { it in '1'..'9' } -> ""
                hectopascals < 0.0 -> MINUS.toString()
                else -> "+"
            }
        return sign + magnitude + " " + symbol(unit)
    }

    /**
     * The drop that fires the alert, in the unit: `3 hPa`, `3,5 hPa` (whole or half hectopascals, as the slider sets
     * it), `2,3 mmHg`, `0,09 inHg`. Out of hPa, the screens add the hectopascals in brackets (« 2,3 mmHg en 3 h
     * (3 hPa) »), since the threshold is set in hPa.
     */
    fun threshold(
        hectopascals: Double,
        unit: PressureUnit,
        locale: Locale = Locale.getDefault(),
    ): String {
        val decimals =
            when (unit) {
                PressureUnit.HPA -> if (abs(hectopascals - Math.round(hectopascals)) < HALF_STEP_SLACK) 0 else 1
                PressureUnit.MMHG -> 1
                PressureUnit.INHG -> 2
            }
        return number(value(hectopascals, unit), decimals, locale) + " " + symbol(unit)
    }

    /** A value read on the curve, under the finger: `1011,4 hPa`, `758,6 mmHg`, `29,87 inHg`. */
    fun curve(
        hectopascals: Double,
        unit: PressureUnit,
        locale: Locale = Locale.getDefault(),
    ): String = number(value(hectopascals, unit), if (unit == PressureUnit.INHG) 2 else 1, locale) + " " + symbol(unit)

    /** A label of the pressure axis of the curve, given in the unit and without it: `1016`, `762`, `29,85`. */
    fun axis(
        valueInUnit: Double,
        unit: PressureUnit,
        locale: Locale = Locale.getDefault(),
    ): String = number(valueInUnit, if (unit == PressureUnit.INHG) 2 else 0, locale)

    /** No thousands separator (« 1010 hPa »), as the altitudes; the decimal separator of [locale]. */
    private fun number(
        value: Double,
        decimals: Int,
        locale: Locale,
    ): String = String.format(locale, "%.${decimals}f", value)

    /** A threshold this close to a whole hectopascal is written without decimals. */
    private const val HALF_STEP_SLACK = 1e-6
}

/**
 * The north the bearings are measured from (AlpineQuest's « Reference north »). The offset is the angle from true
 * north to the reference north, positive clockwise: a magnetic bearing is the true one minus the declination
 * (east positive), a grid bearing is the true one minus the convergence of the grid.
 */
object NorthReferenceMath {
    fun offsetDegrees(
        north: NorthReference,
        declinationDegrees: Double,
        convergenceDegrees: Double,
    ): Double =
        when (north) {
            NorthReference.TRUE -> 0.0
            NorthReference.MAGNETIC -> declinationDegrees
            NorthReference.GRID -> convergenceDegrees
        }

    /** A true bearing read from the reference north. */
    fun relative(
        trueDegrees: Double,
        offsetDegrees: Double,
    ): Double = BearingFormat.normalize(trueDegrees - offsetDegrees)

    /**
     * Convergence of the UTM grid at a position: the angle between true north and grid north, east positive, in the
     * zone of the position (Norway and Svalbard exceptions included).
     */
    fun utmConvergenceDegrees(
        lat: Double,
        lon: Double,
    ): Double = Utm.convergenceDegrees(lat, lon)
}
