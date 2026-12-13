package com.example.astro

import kotlin.math.*

enum class AyanamsaSystem(val displayName: String, val j2000Degrees: Double) {
    LAHIRI("Lahiri (Chitrapaksha)", 23.857092),
    RAMAN("B.V. Raman", 22.4169),
    KP("Krishnamurti (KP)", 23.7970)
}

data class NutationAndObliquity(
    val deltaPsiDeg: Double,
    val deltaEpsDeg: Double,
    val meanObliquityDeg: Double,
    val trueObliquityDeg: Double
)

data class EphemerisBodyPosition(
    val id: String,
    val tropicalLongitudeDeg: Double,
    val siderealLongitudeDeg: Double,
    val latitudeDeg: Double,
    val distanceAu: Double,
    val speedDegPerDay: Double,
    val isRetrograde: Boolean
)

/**
 * Pure-Kotlin astronomical calculation engine based on Jean Meeus ("Astronomical Algorithms", 2nd ed.)
 * and NASA/JPL Standish Keplerian elements (1800–2050 epoch).
 *
 * Includes:
 * - Julian Day (UT & TT) with Espenak/Meeus Delta-T
 * - IAU 1980 Nutation & Laskar Obliquity
 * - Chitrapaksha (Lahiri), Raman, and KP Ayanamsa with IAU precession
 * - High-precision Solar apparent longitude (Meeus Ch. 25)
 * - Truncated ELP-2000/82 Lunar apparent longitude (Meeus Ch. 47, 60-term periodic table)
 * - Heliocentric -> Geocentric planetary positions with light-time correction & velocity retrograde detection
 * - Exact spherical-trigonometry Ascendant (Lagna) via Apparent Sidereal Time
 * - Astronomical Sunrise & Sunset (NOAA / Meeus zenith 90.833°)
 */
object AstroEphemeris {

    private const val J2000 = 2451545.0
    private const val DEG_TO_RAD = PI / 180.0
    private const val RAD_TO_DEG = 180.0 / PI

    fun normDeg(deg: Double): Double {
        val m = deg % 360.0
        return if (m < 0.0) m + 360.0 else m
    }

    fun normSignedDeg(deg: Double): Double {
        var d = normDeg(deg)
        if (d > 180.0) d -= 360.0
        return d
    }

    /**
     * Converts UTC calendar components to Julian Day (UT). Valid for Gregorian dates.
     */
    fun julianDayUT(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        minute: Int,
        second: Int = 0
    ): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        val dayFrac = (hour + minute / 60.0 + second / 3600.0) / 24.0
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + dayFrac + b - 1524.5
    }

    fun deltaTSeconds(decimalYear: Double): Double {
        return when {
            decimalYear < 1860.0 -> {
                val t = decimalYear - 1820.0
                12.0 - 0.002 * t * t
            }
            decimalYear < 1900.0 -> {
                val t = decimalYear - 1860.0
                7.62 + 0.5737 * t - 0.251754 * t * t + 0.01680668 * t.pow(3) - 0.0004473624 * t.pow(4) + t.pow(5) / 233174.0
            }
            decimalYear < 1920.0 -> {
                val t = decimalYear - 1900.0
                -2.79 + 1.494119 * t - 0.0598939 * t * t + 0.0061966 * t.pow(3) - 0.000197 * t.pow(4)
            }
            decimalYear < 1941.0 -> {
                val t = decimalYear - 1920.0
                21.20 + 0.84493 * t - 0.076100 * t * t + 0.0020936 * t.pow(3)
            }
            decimalYear < 1961.0 -> {
                val t = decimalYear - 1950.0
                29.07 + 0.407 * t - t * t / 233.0 + t.pow(3) / 2547.0
            }
            decimalYear < 1986.0 -> {
                val t = decimalYear - 1975.0
                45.45 + 1.067 * t - t * t / 260.0 - t.pow(3) / 718.0
            }
            decimalYear < 2005.0 -> {
                val t = decimalYear - 2000.0
                63.86 + 0.3345 * t - 0.060374 * t * t + 0.0017275 * t.pow(3) + 0.000651814 * t.pow(4) + 0.00002373599 * t.pow(5)
            }
            decimalYear < 2050.0 -> {
                val t = decimalYear - 2000.0
                62.92 + 0.32217 * t + 0.005589 * t * t
            }
            else -> {
                val t = (decimalYear - 1820.0) / 100.0
                -20.0 + 32.0 * t * t - 0.5628 * (2150.0 - decimalYear)
            }
        }
    }

    fun julianDayTT(jdUT: Double, decimalYear: Double): Double {
        return jdUT + deltaTSeconds(decimalYear) / 86400.0
    }

    /**
     * Computes IAU 1980 Nutation and Laskar Mean/True Obliquity of the Ecliptic (Meeus Ch. 22).
     */
    fun nutationAndObliquity(t: Double): NutationAndObliquity {
        val d = normDeg(297.85036 + 445267.111480 * t - 0.0019142 * t * t + t * t * t / 189474.0)
        val m = normDeg(357.52772 + 35999.050340 * t - 0.0001603 * t * t - t * t * t / 300000.0)
        val mp = normDeg(134.96298 + 477198.867398 * t + 0.0086972 * t * t + t * t * t / 56250.0)
        val f = normDeg(93.27191 + 483202.017538 * t - 0.0036825 * t * t + t * t * t / 327270.0)
        val omega = normDeg(125.04452 - 1934.136261 * t + 0.0020708 * t * t + t * t * t / 450000.0)

        // Major periodic nutation terms (units: 0.0001 arcseconds)
        val terms = arrayOf(
            doubleArrayOf(0.0, 0.0, 0.0, 0.0, 1.0, -171996.0, -174.2, 92025.0, 8.9),
            doubleArrayOf(-2.0, 0.0, 0.0, 2.0, 2.0, -13187.0, -1.6, 5736.0, -3.1),
            doubleArrayOf(0.0, 0.0, 0.0, 2.0, 2.0, -2274.0, -0.2, 977.0, -0.5),
            doubleArrayOf(0.0, 0.0, 0.0, 0.0, 2.0, 2062.0, 0.2, -895.0, 0.5),
            doubleArrayOf(0.0, 1.0, 0.0, 0.0, 0.0, 1426.0, -3.4, 54.0, -0.1),
            doubleArrayOf(0.0, 0.0, 1.0, 0.0, 0.0, 712.0, 0.1, -7.0, 0.0),
            doubleArrayOf(-2.0, 1.0, 0.0, 2.0, 2.0, -517.0, 1.2, 224.0, -0.6),
            doubleArrayOf(0.0, 0.0, 0.0, 2.0, 1.0, -386.0, -0.4, 200.0, 0.0),
            doubleArrayOf(0.0, 0.0, 1.0, 2.0, 2.0, -301.0, 0.0, 129.0, -0.1),
            doubleArrayOf(-2.0, -1.0, 0.0, 2.0, 2.0, 217.0, -0.5, -95.0, 0.3),
            doubleArrayOf(-2.0, 0.0, 1.0, 0.0, 0.0, -158.0, 0.0, 0.0, 0.0),
            doubleArrayOf(-2.0, 0.0, 0.0, 2.0, 1.0, 129.0, 0.1, -70.0, 0.0),
            doubleArrayOf(0.0, 0.0, -1.0, 2.0, 2.0, 123.0, 0.0, -53.0, 0.0),
            doubleArrayOf(2.0, 0.0, 0.0, 0.0, 0.0, 63.0, 0.0, 0.0, 0.0),
            doubleArrayOf(0.0, 0.0, 1.0, 0.0, 1.0, 63.0, 0.1, -33.0, 0.0),
            doubleArrayOf(2.0, 0.0, -1.0, 2.0, 2.0, -59.0, 0.0, 26.0, 0.0),
            doubleArrayOf(0.0, 0.0, -1.0, 0.0, 1.0, -58.0, -0.1, 32.0, 0.0),
            doubleArrayOf(0.0, 0.0, 1.0, 2.0, 1.0, -51.0, 0.0, 27.0, 0.0)
        )

        var sumPsi = 0.0
        var sumEps = 0.0
        for (row in terms) {
            val argDeg = row[0] * d + row[1] * m + row[2] * mp + row[3] * f + row[4] * omega
            val argRad = argDeg * DEG_TO_RAD
            sumPsi += (row[5] + row[6] * t) * sin(argRad)
            sumEps += (row[7] + row[8] * t) * cos(argRad)
        }

        val deltaPsiDeg = (sumPsi * 0.0001) / 3600.0
        val deltaEpsDeg = (sumEps * 0.0001) / 3600.0

        val u = t / 100.0
        val meanObliqArcsec = 84381.448 -
            4680.93 * u -
            1.55 * u.pow(2) +
            1999.25 * u.pow(3) -
            51.38 * u.pow(4) -
            249.67 * u.pow(5) -
            39.05 * u.pow(6) +
            7.12 * u.pow(7) +
            27.87 * u.pow(8) +
            5.79 * u.pow(9) +
            2.45 * u.pow(10)
        val meanObliqDeg = meanObliqArcsec / 3600.0
        return NutationAndObliquity(
            deltaPsiDeg = deltaPsiDeg,
            deltaEpsDeg = deltaEpsDeg,
            meanObliquityDeg = meanObliqDeg,
            trueObliquityDeg = meanObliqDeg + deltaEpsDeg
        )
    }

    /**
     * Computes True Ayanamsa (mean ayanamsa via IAU general precession + nutation in longitude)
     * so subtracting it from apparent tropical longitude produces sidereal Nirayana longitude.
     */
    fun trueAyanamsaDeg(system: AyanamsaSystem, t: Double, deltaPsiDeg: Double): Double {
        val precessionArcsec = 5028.796195 * t + 1.1054348 * t * t - 0.00007964 * t * t * t
        val meanAyanamsa = system.j2000Degrees + precessionArcsec / 3600.0
        return meanAyanamsa + deltaPsiDeg
    }

    /**
     * Solar apparent tropical longitude and Sun-Earth distance (Meeus Ch. 25).
     */
    fun sunApparentLongitudeAndRadius(t: Double): Pair<Double, Double> {
        val l0 = normDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
        val m = normDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
        val mRad = m * DEG_TO_RAD
        val e = 0.016708634 - 0.000042037 * t - 0.0000001267 * t * t

        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(mRad) +
            (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
            0.000289 * sin(3.0 * mRad)

        val trueLong = l0 + c
        val nu = m + c
        val r = (1.000001018 * (1.0 - e * e)) / (1.0 + e * cos(nu * DEG_TO_RAD))

        val omega = 125.04 - 1934.136 * t
        val apparentLong = normDeg(trueLong - 0.00569 - 0.00478 * sin(omega * DEG_TO_RAD))
        return apparentLong to r
    }

    // Meeus Ch. 47, Table 47.A: Periodic terms for Lunar longitude (Sigma l)
    // Columns: D, M, M', F, SigmaL coefficient (0.000001 deg)
    private val moonLonTerms = arrayOf(
        intArrayOf(0, 0, 1, 0, 6288774),
        intArrayOf(2, 0, -1, 0, 1274027),
        intArrayOf(2, 0, 0, 0, 658314),
        intArrayOf(0, 0, 2, 0, 213618),
        intArrayOf(0, 1, 0, 0, -185116),
        intArrayOf(0, 0, 0, 2, -114332),
        intArrayOf(2, 0, -2, 0, 58793),
        intArrayOf(2, -1, -1, 0, 57066),
        intArrayOf(2, 0, 1, 0, 53322),
        intArrayOf(2, -1, 0, 0, 45758),
        intArrayOf(0, 1, -1, 0, -40923),
        intArrayOf(1, 0, 0, 0, -34720),
        intArrayOf(0, 1, 1, 0, -30383),
        intArrayOf(2, 0, 0, -2, 15327),
        intArrayOf(0, 0, 1, 2, -12528),
        intArrayOf(0, 0, 1, -2, 10980),
        intArrayOf(4, 0, -1, 0, 10675),
        intArrayOf(0, 0, 3, 0, 10034),
        intArrayOf(4, 0, -2, 0, 8548),
        intArrayOf(2, 1, -1, 0, -7888),
        intArrayOf(2, 1, 0, 0, -6766),
        intArrayOf(1, 0, -1, 0, -5163),
        intArrayOf(1, 1, 0, 0, 4987),
        intArrayOf(2, -1, 1, 0, 4036),
        intArrayOf(2, 0, 2, 0, 3994),
        intArrayOf(4, 0, 0, 0, 3861),
        intArrayOf(2, 0, -3, 0, 3665),
        intArrayOf(0, 1, -2, 0, -2689),
        intArrayOf(2, 0, -1, 2, -2602),
        intArrayOf(2, -1, -2, 0, 2390),
        intArrayOf(1, 0, 1, 0, -2348),
        intArrayOf(2, -2, 0, 0, 2236),
        intArrayOf(0, 1, 2, 0, -2120),
        intArrayOf(0, 2, 0, 0, -2069),
        intArrayOf(2, -2, -1, 0, 2048),
        intArrayOf(2, 0, 1, -2, -1773),
        intArrayOf(2, 0, 0, 2, -1595),
        intArrayOf(4, -1, -1, 0, 1215),
        intArrayOf(0, 0, 2, 2, -1110),
        intArrayOf(3, 0, -1, 0, -892),
        intArrayOf(2, 1, 1, 0, -810),
        intArrayOf(4, -1, -2, 0, 759),
        intArrayOf(0, 2, -1, 0, -713),
        intArrayOf(2, 2, -1, 0, -700),
        intArrayOf(2, 1, -2, 0, 691),
        intArrayOf(2, -1, 0, -2, 596),
        intArrayOf(4, 0, 1, 0, 549),
        intArrayOf(0, 0, 4, 0, 537),
        intArrayOf(4, -1, 0, 0, 520),
        intArrayOf(1, 0, -2, 0, -487),
        intArrayOf(2, 1, 0, -2, -399),
        intArrayOf(0, 0, 2, -2, -381),
        intArrayOf(1, 1, 1, 0, 351),
        intArrayOf(3, 0, -2, 0, -340),
        intArrayOf(4, 0, -3, 0, 330),
        intArrayOf(2, -1, 2, 0, 327),
        intArrayOf(0, 2, 1, 0, -323),
        intArrayOf(1, 1, -1, 0, 299),
        intArrayOf(2, 0, 3, 0, 294)
    )

    // Meeus Ch. 47, Table 47.B: Major terms for Lunar latitude (Sigma b)
    private val moonLatTerms = arrayOf(
        intArrayOf(0, 0, 0, 1, 5128122),
        intArrayOf(0, 0, 1, 1, 280602),
        intArrayOf(0, 0, 1, -1, 277693),
        intArrayOf(2, 0, 0, -1, 173237),
        intArrayOf(2, 0, -1, 1, 55413),
        intArrayOf(2, 0, -1, -1, 46271),
        intArrayOf(2, 0, 0, 1, 32573),
        intArrayOf(0, 0, 2, 1, 17198),
        intArrayOf(2, 0, 1, -1, 9266),
        intArrayOf(0, 0, 2, -1, 8822),
        intArrayOf(2, -1, 0, -1, 8216),
        intArrayOf(2, 0, -2, -1, 4324),
        intArrayOf(2, 0, 1, 1, 4200),
        intArrayOf(2, 1, 0, -1, -3359)
    )

    /**
     * Lunar apparent tropical (longitude, latitude) in degrees (Meeus Ch. 47).
     */
    fun moonApparentPosition(t: Double, deltaPsiDeg: Double): Pair<Double, Double> {
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t

        val lp = normDeg(218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0)
        val d = normDeg(297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0)
        val m = normDeg(357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0)
        val mp = normDeg(134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0)
        val f = normDeg(93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0)

        val a1 = normDeg(119.75 + 131.849 * t)
        val a2 = normDeg(53.09 + 479264.290 * t)
        val a3 = normDeg(313.45 + 481266.484 * t)

        val e = 1.0 - 0.002516 * t - 0.0000074 * t2
        val e2 = e * e

        var sumL = 0.0
        for (term in moonLonTerms) {
            val mFactor = abs(term[1])
            val mult = when (mFactor) {
                1 -> e
                2 -> e2
                else -> 1.0
            }
            val arg = (term[0] * d + term[1] * m + term[2] * mp + term[3] * f) * DEG_TO_RAD
            sumL += term[4] * mult * sin(arg)
        }
        sumL += 3958.0 * sin(a1 * DEG_TO_RAD) +
            1962.0 * sin((lp - f) * DEG_TO_RAD) +
            318.0 * sin(a2 * DEG_TO_RAD)

        var sumB = 0.0
        for (term in moonLatTerms) {
            val mFactor = abs(term[1])
            val mult = when (mFactor) {
                1 -> e
                2 -> e2
                else -> 1.0
            }
            val arg = (term[0] * d + term[1] * m + term[2] * mp + term[3] * f) * DEG_TO_RAD
            sumB += term[4] * mult * sin(arg)
        }
        sumB += -2235.0 * sin(lp * DEG_TO_RAD) +
            382.0 * sin(a3 * DEG_TO_RAD) +
            175.0 * sin((a1 - f) * DEG_TO_RAD) +
            175.0 * sin((a1 + f) * DEG_TO_RAD) +
            127.0 * sin((lp - mp) * DEG_TO_RAD) -
            115.0 * sin((lp + mp) * DEG_TO_RAD)

        val meanLon = normDeg(lp + sumL / 1_000_000.0)
        val appLon = normDeg(meanLon + deltaPsiDeg)
        val lat = sumB / 1_000_000.0
        return appLon to lat
    }

    /**
     * Mean Ascending Lunar Node (Rahu) apparent tropical longitude.
     */
    fun rahuTropicalLongitude(t: Double, deltaPsiDeg: Double): Double {
        val meanOmega = normDeg(
            125.04455501 - 1934.1361849 * t + 0.0020762 * t * t +
                (t * t * t) / 467410.0 - (t * t * t * t) / 60616000.0
        )
        return normDeg(meanOmega + deltaPsiDeg)
    }

    // NASA/JPL Standish Keplerian Elements (1800–2050 AD, equinox J2000.0)
    private data class OrbitalElements(
        val a0: Double, val da: Double,
        val e0: Double, val de: Double,
        val i0: Double, val di: Double,
        val l0: Double, val dl: Double,
        val wBar0: Double, val dwBar: Double,
        val omega0: Double, val dOmega: Double
    )

    private val standishElements = mapOf(
        "earth" to OrbitalElements(1.00000261, 0.00000562, 0.01671123, -0.00004392, -0.00001531, -0.01294668, 100.46457166, 35999.37244981, 102.93768193, 0.32327364, 0.0, 0.0),
        "mercury" to OrbitalElements(0.38709927, 0.00000037, 0.20563593, 0.00001906, 7.00497902, -0.00594749, 252.25032350, 149472.67411175, 77.45779628, 0.16047689, 48.33076593, -0.12534081),
        "venus" to OrbitalElements(0.72333566, 0.00000390, 0.00677672, -0.00004107, 3.39467605, -0.00078890, 181.97909950, 58517.81538729, 131.60246718, 0.00268329, 76.67984255, -0.27769418),
        "mars" to OrbitalElements(1.52371034, 0.00001847, 0.09339410, 0.00007882, 1.84969142, -0.00813131, -4.55343205, 19140.30268499, -23.94362959, 0.44441088, 49.55953891, -0.29257343),
        "jupiter" to OrbitalElements(5.20288700, -0.00011607, 0.04838624, -0.00013253, 1.30439695, -0.00183714, 34.39644051, 3034.74612775, 14.72847983, 0.21252668, 100.47390909, 0.20469106),
        "saturn" to OrbitalElements(9.53667594, -0.00125060, 0.05386179, -0.00050991, 2.48599187, 0.00193609, 49.95424423, 1222.49362201, 92.59887831, -0.41897216, 113.66242448, -0.28867794)
    )

    private fun heliocentricEclipticJ2000(planetId: String, t: Double): DoubleArray {
        val el = standishElements[planetId] ?: error("Unsupported planet $planetId")
        val a = el.a0 + el.da * t
        val e = el.e0 + el.de * t
        val i = (el.i0 + el.di * t) * DEG_TO_RAD
        val l = el.l0 + el.dl * t
        val wBar = el.wBar0 + el.dwBar * t
        val omega = (el.omega0 + el.dOmega * t) * DEG_TO_RAD
        val w = (wBar - (el.omega0 + el.dOmega * t)) * DEG_TO_RAD

        val mDeg = normSignedDeg(l - wBar)
        val mRad = mDeg * DEG_TO_RAD

        // Solve Kepler's Equation E - e*sin(E) = M via Newton-Raphson
        var eccAnom = mRad + e * sin(mRad)
        for (iter in 0 until 8) {
            val deltaM = mRad - (eccAnom - e * sin(eccAnom))
            val deltaE = deltaM / (1.0 - e * cos(eccAnom))
            eccAnom += deltaE
            if (abs(deltaE) < 1e-10) break
        }

        val xOrb = a * (cos(eccAnom) - e)
        val yOrb = a * sqrt(1.0 - e * e) * sin(eccAnom)

        val cosW = cos(w)
        val sinW = sin(w)
        val cosO = cos(omega)
        val sinO = sin(omega)
        val cosI = cos(i)
        val sinI = sin(i)

        val xEcl = (cosW * cosO - sinW * sinO * cosI) * xOrb + (-sinW * cosO - cosW * sinO * cosI) * yOrb
        val yEcl = (cosW * sinO + sinW * cosO * cosI) * xOrb + (-sinW * sinO + cosW * cosO * cosI) * yOrb
        val zEcl = (sinW * sinI) * xOrb + (cosW * sinI) * yOrb
        return doubleArrayOf(xEcl, yEcl, zEcl)
    }

    /**
     * Computes apparent tropical longitude (deg), latitude (deg), and distance (AU)
     * for Mercury, Venus, Mars, Jupiter, and Saturn with light-time correction & IAU precession.
     */
    fun planetApparentTropical(
        planetId: String,
        jdTT: Double,
        deltaPsiDeg: Double
    ): Triple<Double, Double, Double> {
        val tEarth = (jdTT - J2000) / 36525.0
        val earth = heliocentricEclipticJ2000("earth", tEarth)

        var tauDays = 0.0
        var dx = 0.0
        var dy = 0.0
        var dz = 0.0
        var dist = 1.0

        // Light-time iteration (2 passes converge to sub-arcsecond light time)
        for (pass in 0 until 2) {
            val tPlanet = ((jdTT - tauDays) - J2000) / 36525.0
            val p = heliocentricEclipticJ2000(planetId, tPlanet)
            dx = p[0] - earth[0]
            dy = p[1] - earth[1]
            dz = p[2] - earth[2]
            dist = sqrt(dx * dx + dy * dy + dz * dz)
            tauDays = 0.0057755183 * dist
        }

        val lonJ2000 = normDeg(atan2(dy, dx) * RAD_TO_DEG)
        val latJ2000 = atan2(dz, sqrt(dx * dx + dy * dy)) * RAD_TO_DEG

        // Precess ecliptic longitude from J2000.0 to Mean Equinox of Date + nutation - aberration
        val precessionDeg = (5028.796195 * tEarth + 1.1054348 * tEarth * tEarth - 0.00007964 * tEarth.pow(3)) / 3600.0
        val aberrationDeg = -0.00569
        val apparentTropLon = normDeg(lonJ2000 + precessionDeg + deltaPsiDeg + aberrationDeg)
        return Triple(apparentTropLon, latJ2000, dist)
    }

    /**
     * Computes Ascendant (Lagna) tropical longitude via Apparent Greenwich Sidereal Time & spherical trigonometry.
     */
    fun ascendantTropicalLongitude(
        jdUT: Double,
        t: Double,
        deltaPsiDeg: Double,
        trueObliquityDeg: Double,
        latitudeDeg: Double,
        longitudeDeg: Double
    ): Double {
        val d = jdUT - J2000
        val gmst = normDeg(
            280.46061837 +
                360.98564736629 * d +
                0.000387933 * t * t -
                (t * t * t) / 38710000.0
        )
        val gast = normDeg(gmst + deltaPsiDeg * cos(trueObliquityDeg * DEG_TO_RAD))
        val lstDeg = normDeg(gast + longitudeDeg)

        val ramc = lstDeg * DEG_TO_RAD
        val eps = trueObliquityDeg * DEG_TO_RAD
        val latRad = latitudeDeg.coerceIn(-66.0, 66.0) * DEG_TO_RAD

        val y = cos(ramc)
        val x = -(sin(eps) * tan(latRad) + cos(eps) * sin(ramc))
        return normDeg(atan2(y, x) * RAD_TO_DEG)
    }

    /**
     * Computes all 9 Vedic Navagraha bodies (Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu, Ketu)
     * plus true velocity-based retrograde detection.
     */
    fun computeAllPlanets(
        jdUT: Double,
        decimalYear: Double,
        ayanamsaSystem: AyanamsaSystem = AyanamsaSystem.LAHIRI
    ): List<EphemerisBodyPosition> {
        val jdTT = julianDayTT(jdUT, decimalYear)
        val t = (jdTT - J2000) / 36525.0
        val nut = nutationAndObliquity(t)
        val ayanamsa = trueAyanamsaDeg(ayanamsaSystem, t, nut.deltaPsiDeg)

        val (sunTrop, sunDist) = sunApparentLongitudeAndRadius(t)
        val (moonTrop, moonLat) = moonApparentPosition(t, nut.deltaPsiDeg)
        val rahuTrop = rahuTropicalLongitude(t, nut.deltaPsiDeg)
        val ketuTrop = normDeg(rahuTrop + 180.0)

        // Speed check step (0.1 day for planets, 0.05 day for Moon)
        val dtSpeed = 0.1
        val tNext = ((jdTT + dtSpeed) - J2000) / 36525.0
        val nutNext = nutationAndObliquity(tNext)
        val (sunTropNext, _) = sunApparentLongitudeAndRadius(tNext)
        val (moonTropNext, _) = moonApparentPosition(tNext, nutNext.deltaPsiDeg)

        val results = mutableListOf<EphemerisBodyPosition>()

        results += EphemerisBodyPosition(
            id = "sun",
            tropicalLongitudeDeg = sunTrop,
            siderealLongitudeDeg = normDeg(sunTrop - ayanamsa),
            latitudeDeg = 0.0,
            distanceAu = sunDist,
            speedDegPerDay = normSignedDeg(sunTropNext - sunTrop) / dtSpeed,
            isRetrograde = false
        )

        results += EphemerisBodyPosition(
            id = "moon",
            tropicalLongitudeDeg = moonTrop,
            siderealLongitudeDeg = normDeg(moonTrop - ayanamsa),
            latitudeDeg = moonLat,
            distanceAu = 0.00257,
            speedDegPerDay = normSignedDeg(moonTropNext - moonTrop) / dtSpeed,
            isRetrograde = false
        )

        val outerPlanets = listOf("mars", "mercury", "jupiter", "venus", "saturn")
        for (pId in outerPlanets) {
            val (lon, lat, dist) = planetApparentTropical(pId, jdTT, nut.deltaPsiDeg)
            val (lonNext, _, _) = planetApparentTropical(pId, jdTT + dtSpeed, nutNext.deltaPsiDeg)
            val speed = normSignedDeg(lonNext - lon) / dtSpeed
            results += EphemerisBodyPosition(
                id = pId,
                tropicalLongitudeDeg = lon,
                siderealLongitudeDeg = normDeg(lon - ayanamsa),
                latitudeDeg = lat,
                distanceAu = dist,
                speedDegPerDay = speed,
                isRetrograde = speed < 0.0
            )
        }

        // Traditional order: Sun, Moon, Mars, Mercury, Jupiter, Venus, Saturn, Rahu, Ketu
        results += EphemerisBodyPosition(
            id = "rahu",
            tropicalLongitudeDeg = rahuTrop,
            siderealLongitudeDeg = normDeg(rahuTrop - ayanamsa),
            latitudeDeg = 0.0,
            distanceAu = 0.00257,
            speedDegPerDay = -0.05295,
            isRetrograde = true
        )
        results += EphemerisBodyPosition(
            id = "ketu",
            tropicalLongitudeDeg = ketuTrop,
            siderealLongitudeDeg = normDeg(ketuTrop - ayanamsa),
            latitudeDeg = 0.0,
            distanceAu = 0.00257,
            speedDegPerDay = -0.05295,
            isRetrograde = true
        )

        val order = listOf("sun", "moon", "mars", "mercury", "jupiter", "venus", "saturn", "rahu", "ketu")
        return results.sortedBy { order.indexOf(it.id) }
    }

    /**
     * Computes Sunrise and Sunset UTC fractional hours (0.0..24.0+) for the given UTC calendar date
     * and observer coordinates using NOAA solar equations (zenith = 90.833°).
     */
    fun computeSunriseSunsetUtcHours(
        utcYear: Int,
        utcMonth: Int,
        utcDay: Int,
        latitudeDeg: Double,
        longitudeDeg: Double
    ): Pair<Double, Double>? {
        fun calcEventUtcHours(isSunrise: Boolean): Double? {
            // Initial estimate at local solar noon
            val approxUtHours = 12.0 - longitudeDeg / 15.0
            var jd = julianDayUT(utcYear, utcMonth, utcDay, 0, 0, 0) + approxUtHours / 24.0

            var resultHours: Double? = null
            for (pass in 0 until 2) {
                val t = (jd - J2000) / 36525.0
                val m = normDeg(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
                val l0 = normDeg(280.46646 + 36000.76983 * t + 0.0003032 * t * t)
                val e = 0.016708634 - 0.000042037 * t - 0.0000001267 * t * t
                val eps0 = 23.0 + (26.0 + ((21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60.0)) / 60.0
                val omega = 125.04 - 1934.136 * t
                val eps = eps0 + 0.00256 * cos(omega * DEG_TO_RAD)

                val c = sin(m * DEG_TO_RAD) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
                    sin(2.0 * m * DEG_TO_RAD) * (0.019993 - 0.000101 * t) +
                    sin(3.0 * m * DEG_TO_RAD) * 0.000289
                val sunAppLong = normDeg(l0 + c - 0.00569 - 0.00478 * sin(omega * DEG_TO_RAD))

                val decl = asin(sin(eps * DEG_TO_RAD) * sin(sunAppLong * DEG_TO_RAD))
                val y = tan((eps / 2.0) * DEG_TO_RAD).pow(2)
                val l0Rad = l0 * DEG_TO_RAD
                val eqTimeMin = 4.0 * RAD_TO_DEG * (
                    y * sin(2.0 * l0Rad) -
                        2.0 * e * sin(m * DEG_TO_RAD) +
                        4.0 * e * y * sin(m * DEG_TO_RAD) * cos(2.0 * l0Rad) -
                        0.5 * y * y * sin(4.0 * l0Rad) -
                        1.25 * e * e * sin(2.0 * m * DEG_TO_RAD)
                    )

                val latRad = latitudeDeg.coerceIn(-66.0, 66.0) * DEG_TO_RAD
                val cosHa = (cos(90.833 * DEG_TO_RAD) / (cos(latRad) * cos(decl))) - (tan(latRad) * tan(decl))
                if (cosHa < -1.0 || cosHa > 1.0) return null

                val haDeg = acos(cosHa) * RAD_TO_DEG
                val signedHa = if (isSunrise) haDeg else -haDeg
                val utcMinutes = 720.0 - 4.0 * (longitudeDeg + signedHa) - eqTimeMin
                resultHours = utcMinutes / 60.0
                jd = julianDayUT(utcYear, utcMonth, utcDay, 0, 0, 0) + resultHours / 24.0
            }
            return resultHours
        }

        val sr = calcEventUtcHours(isSunrise = true) ?: return null
        val ss = calcEventUtcHours(isSunrise = false) ?: return null
        return sr to ss
    }
}
