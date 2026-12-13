package fr.toolmap.core.network

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** The technologies of the mobile network, as the ANFR names their systems (spec § 4.2). */
enum class Technology(
    /** EIRP of the departure, antenna gain included (dBm): to calibrate (§ 9, P41.12.9). */
    val eirpDbm: Double,
    /** Level of the « bon » class for this technology (dBm). */
    val goodDbm: Double,
) {
    GSM(55.0, -85.0),
    UMTS(45.0, -90.0),
    LTE(32.0, -100.0),
    NR(32.0, -100.0),
    ;

    /** 4G and 5G carry « Internet »; every technology carries « Appels et SMS ». */
    val carriesData: Boolean get() = this == LTE || this == NR
}

/** One system of a support, ready for the budget: its technology, its band, its azimuths (none: omnidirectional). */
data class RadioSystem(
    val technology: Technology,
    val mhz: Int,
    val azimuths: List<Int>,
) {
    /** Beyond it the antenna is ignored (spec § 4.2: the uplink of the phone, the timing advance of 2G). */
    val rangeMeters: Double get() = RadioModel.rangeMeters(mhz)
}

/** The class shown for a level, from the gap to « bon » of its technology (spec § 4.2). */
enum class CoverageClass { NONE, WEAK, FAIR, GOOD }

/**
 * The radio budget of the « Calculé » mode (P41.12.4, spec § 4.2; prototype `tools/p41-couches/reseau2.py`): level =
 * EIRP + antenna gain − path loss − diffraction − body loss. Kotlin reference of the formulas; the scan of the relief
 * reads them through tables computed here (spec § 4.3, point 4), so that the native engine gives the same result.
 */
object RadioModel {
    const val PHONE_HEIGHT_M = 1.5
    const val BODY_LOSS_DB = 4.0

    /** Default height of a support when the ANFR gives none (spec § 4.2). */
    const val DEFAULT_SUPPORT_HEIGHT_M = 25.0

    /** Earth's radius times k = 4/3 (spec § 4.3). */
    const val EFFECTIVE_EARTH_RADIUS_M = 6_371_000.0 * 4.0 / 3.0

    private val BAND = Regex("""(\d{3,4})\s*$""")

    /**
     * The system named [label] by the ANFR (« LTE 800 », « 5G NR 3500 », « GSM 900 », « UMTS 2100 »), or `null` for
     * one the network layer does not draw.
     */
    fun system(
        label: String,
        azimuths: List<Int>,
    ): RadioSystem? {
        val upper = label.uppercase()
        val technology =
            when {
                "NR" in upper.split(' ') || upper.startsWith("5G") -> Technology.NR
                "LTE" in upper -> Technology.LTE
                "UMTS" in upper -> Technology.UMTS
                "GSM" in upper -> Technology.GSM
                else -> return null
            }
        val mhz = BAND.find(upper)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it in 400..6000 } ?: return null
        return RadioSystem(technology, mhz, azimuths)
    }

    fun rangeMeters(mhz: Int): Double =
        when {
            mhz <= 1000 -> 30_000.0
            mhz <= 1900 -> 20_000.0
            mhz <= 2300 -> 15_000.0
            mhz <= 3000 -> 10_000.0
            else -> 5_000.0
        }

    /** Free-space loss over the slant distance [meters] (dB). */
    fun freeSpaceDb(
        meters: Double,
        mhz: Int,
    ): Double = 32.44 + 20 * log10(meters / 1000.0) + 20 * log10(mhz.toDouble())

    /**
     * Median loss over open ground (dB): Okumura-Hata, COST-231 Hata above 1 500 MHz, with the open-area correction;
     * [antennaM] is the height of the antenna above the phone's ground, kept to 30–300 m, distances under 1 km taken at
     * 1 km (spec § 4.2).
     */
    fun hataOpenDb(
        meters: Double,
        mhz: Int,
        antennaM: Double,
        phoneM: Double = PHONE_HEIGHT_M,
    ): Double {
        val lf = log10(mhz.toDouble())
        val lh = log10(antennaM.coerceIn(30.0, 300.0))
        val ld = log10(max(meters / 1000.0, 1.0))
        val mobile = (1.1 * lf - 0.7) * phoneM - (1.56 * lf - 0.8)
        val base = if (mhz <= 1500) 69.55 + 26.16 * lf else 46.3 + 33.9 * lf
        val urban = base - 13.82 * lh - mobile + (44.9 - 6.55 * lh) * ld
        return urban - 4.78 * lf * lf + 18.33 * lf - 40.94
    }

    /** The path loss of the budget: the larger of free space and Hata over open ground (dB). */
    fun pathLossDb(
        distanceM: Double,
        slantM: Double,
        mhz: Int,
        antennaM: Double,
    ): Double = max(freeSpaceDb(slantM, mhz), hataOpenDb(distanceM, mhz, antennaM))

    /** Knife-edge diffraction J(v) of ITU-R P.526 (dB): 0 below v = −0.78. */
    fun knifeEdgeDb(v: Double): Double =
        if (v <=
            -0.78
        ) {
            0.0
        } else {
            6.9 + 20 * log10(sqrt((v - 0.1) * (v - 0.1) + 1) + v - 0.1)
        }

    /**
     * The knife-edge parameter v of an obstacle at [obstacleM] from the antenna that hides by [depthM] a phone at
     * [distanceM], for a wavelength of [mhz].
     */
    fun knifeEdgeV(
        depthM: Double,
        obstacleM: Double,
        distanceM: Double,
        mhz: Int,
    ): Double {
        val d1 = max(obstacleM, 1.0)
        val d2 = max(distanceM - obstacleM, 1.0)
        val lambda = 299.792458 / mhz
        return depthM * sqrt(2 * distanceM / (d1 * d2)) / sqrt(lambda)
    }

    /**
     * Gain of a sector antenna (3GPP TR 36.814: 65° at −3 dB in azimuth, 10° in elevation, 3° of down-tilt, floor at
     * −25 dB) towards [bearingDeg] and [elevationDeg]; the best sector of [azimuths], omnidirectional when there is
     * none (dB, ≤ 0).
     */
    fun patternDb(
        bearingDeg: Double,
        elevationDeg: Double,
        azimuths: List<Int>,
    ): Double {
        val horizontal =
            if (azimuths.isEmpty()) {
                0.0
            } else {
                azimuths.maxOf { az ->
                    val off = abs(((bearingDeg - az + 180.0) % 360.0 + 360.0) % 360.0 - 180.0)
                    -min(12 * (off / H_BEAM) * (off / H_BEAM), FLOOR)
                }
            }
        val e = (elevationDeg + TILT) / V_BEAM
        val vertical = -min(12 * e * e, FLOOR)
        return -min(-(horizontal + vertical), FLOOR)
    }

    /** The level received by the phone (dBm), the obstacle already turned into a diffraction loss. */
    fun levelDbm(
        system: RadioSystem,
        patternDb: Double,
        pathLossDb: Double,
        diffractionDb: Double,
    ): Double = system.technology.eirpDbm + patternDb - pathLossDb - diffractionDb - BODY_LOSS_DB

    /** The class of [levelDbm] for [technology]: « bon » and 10 and 20 dB under it (spec § 4.2). */
    fun coverageClass(
        levelDbm: Double,
        technology: Technology,
    ): CoverageClass {
        val gap = levelDbm - technology.goodDbm
        return when {
            gap >= 0 -> CoverageClass.GOOD
            gap >= -10 -> CoverageClass.FAIR
            gap >= -20 -> CoverageClass.WEAK
            else -> CoverageClass.NONE
        }
    }

    private const val H_BEAM = 65.0
    private const val V_BEAM = 10.0
    private const val TILT = 3.0
    private const val FLOOR = 25.0
}
