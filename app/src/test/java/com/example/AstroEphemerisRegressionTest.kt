package com.example

import com.example.astro.AstroEphemeris
import com.example.astro.AyanamsaSystem
import com.example.astro.DateTimeLocationResult
import com.example.astro.LocationTimezoneResolver
import com.example.astro.VedicEngine
import org.junit.Assert.*
import org.junit.Test
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.abs

/**
 * Independent astronomical regression tests validating AstroEphemeris, LocationTimezoneResolver,
 * and VedicEngine against known historical/reference Vedic charts and astronomical events.
 */
class AstroEphemerisRegressionTest {

    @Test
    fun testJ2000EpochLahiriAyanamsaAndSolarLunarPositions() {
        // J2000.0: 2000-01-01 12:00 UTC at Greenwich (51.4826 N, 0.0 E)
        val jdUT = AstroEphemeris.julianDayUT(2000, 1, 1, 12, 0, 0)
        assertEquals(2451545.0, jdUT, 1e-6)

        val t = (AstroEphemeris.julianDayTT(jdUT, 2000.0) - 2451545.0) / 36525.0
        val nut = AstroEphemeris.nutationAndObliquity(t)
        val ayanamsa = AstroEphemeris.trueAyanamsaDeg(AyanamsaSystem.LAHIRI, t, nut.deltaPsiDeg)
        // Official Lahiri Ayanamsa at J2000.0 ~ 23.853°..23.86°
        assertEquals(23.857, ayanamsa, 0.02)

        val chart = VedicEngine.calculateKundli(
            name = "J2000 Reference",
            birthDate = "2000-01-01",
            birthTime = "12:00",
            place = "Greenwich, United Kingdom",
            isTimeApproximate = false,
            lat = 51.4826,
            lng = 0.0,
            timeZoneId = "UTC"
        )!!

        val sun = chart.planets.first { it.id == "sun" }
        val moon = chart.planets.first { it.id == "moon" }

        // Sun tropical ~280.4° -> sidereal ~256.5° (Sagittarius / Dhanu signId 9, ~16.5°)
        assertEquals(9, sun.signId)
        assertEquals(256.5, sun.siderealLongitude, 0.5)

        // Moon on 2000-01-01 12:00 UTC: Libra (signId 7, ~18°-20° sidereal, Swati Nakshatra)
        assertEquals(7, moon.signId)
        assertEquals("Swati", chart.nakshatra)
        assertFalse(sun.isRetrograde)
        assertFalse(moon.isRetrograde)
    }

    @Test
    fun testSolarEclipseReferenceChart1995October24NewDelhi() {
        // Total solar eclipse occurred on 1995-10-24 (morning in India).
        // At 06:45 IST in New Delhi, Sun and Moon MUST be in Tula (Libra, signId 7)
        // very close together, and sunrise Lagna MUST also be Tula (Libra).
        val chart = VedicEngine.calculateKundli(
            name = "Eclipse Reference",
            birthDate = "1995-10-24",
            birthTime = "06:45",
            place = "New Delhi, India",
            isTimeApproximate = false
        )!!

        val sun = chart.planets.first { it.id == "sun" }
        val moon = chart.planets.first { it.id == "moon" }
        val rahu = chart.planets.first { it.id == "rahu" }

        assertEquals("Sun must be in Tula (Libra)", 7, sun.signId)
        assertEquals("Moon must be in Tula (Libra)", 7, moon.signId)
        assertEquals("Morning sunrise Lagna in late Oct must be Tula (Libra)", 7, chart.lagnaSignId)

        // Moon is approaching total solar eclipse conjunction with Sun & Rahu
        val sunMoonSep = abs(AstroEphemeris.normSignedDeg(moon.siderealLongitude - sun.siderealLongitude))
        assertTrue("Sun-Moon separation must be < 3° near eclipse, was $sunMoonSep", sunMoonSep < 3.0)
        assertTrue("Moon must be combust near eclipse", moon.isCombust)

        // Rahu must also be in Libra (signId 7) near the eclipse node
        assertEquals("Rahu must be in Libra on 1995-10-24 eclipse", 7, rahu.signId)
    }

    @Test
    fun testHistoricalChartJawaharlalNehru1889PrayagrajPre1906Lmt() {
        // Historical reference: 1889-11-14 ~23:25 LMT, Prayagraj (Allahabad 25.4358 N, 81.8464 E)
        // Standard Vedic reference: Cancer (Karka, 4) Lagna, Cancer (Karka, 4) Moon Sign, Ashlesha Nakshatra.
        val chart = VedicEngine.calculateKundli(
            name = "Reference 1889",
            birthDate = "1889-11-14",
            birthTime = "23:25",
            place = "Prayagraj, India",
            isTimeApproximate = false
        )!!

        assertEquals("Karka Lagna expected", 4, chart.lagnaSignId)
        assertEquals("Karka Moon Rashi expected", 4, chart.rashiSignId)
        assertEquals("Ashlesha", chart.nakshatra)
        assertTrue("Historical LMT note must be present for pre-1906 India", chart.accuracyNote.contains("Local Mean Time"))
    }

    @Test
    fun testDstConversionSummerVsWinterNewYork() {
        val summer = LocationTimezoneResolver.resolveDateTimeAndLocation(
            birthDate = "1990-07-15",
            birthTime = "10:00",
            place = "New York, NY, USA",
            useStrictCityLookup = true
        ) as DateTimeLocationResult.Success

        assertTrue("July 15 in New York must be DST (EDT)", summer.instant.isDstActive)
        assertEquals(-4.0, summer.instant.offsetHours, 0.01)
        assertEquals(14, summer.instant.utcHour)

        val winter = LocationTimezoneResolver.resolveDateTimeAndLocation(
            birthDate = "1990-01-15",
            birthTime = "10:00",
            place = "New York, NY, USA",
            useStrictCityLookup = true
        ) as DateTimeLocationResult.Success

        assertFalse("January 15 in New York must not be DST (EST)", winter.instant.isDstActive)
        assertEquals(-5.0, winter.instant.offsetHours, 0.01)
        assertEquals(15, winter.instant.utcHour)
    }

    @Test
    fun testInvalidDateTimeCityAndRangeValidation() {
        assertTrue(
            LocationTimezoneResolver.resolveDateTimeAndLocation("1995-02-30", "10:00", "New Delhi, India")
                is DateTimeLocationResult.Error
        )
        assertTrue(
            LocationTimezoneResolver.resolveDateTimeAndLocation("1995-05-10", "25:15", "New Delhi, India")
                is DateTimeLocationResult.Error
        )
        assertTrue(
            LocationTimezoneResolver.resolveDateTimeAndLocation("1750-05-10", "10:00", "New Delhi, India")
                is DateTimeLocationResult.Error
        )
        assertTrue(
            LocationTimezoneResolver.resolveDateTimeAndLocation(
                "1995-05-10", "10:00", "Atlantis Unknown City",
                useStrictCityLookup = true
            ) is DateTimeLocationResult.Error
        )
        assertTrue(
            LocationTimezoneResolver.resolveDateTimeAndLocation(
                "1995-05-10", "10:00", "New Delhi, India",
                explicitTimeZoneId = "Invalid/Zone_XYZ"
            ) is DateTimeLocationResult.Error
        )
    }

    @Test
    fun testSeasonalSunriseAndDynamicPanchang() {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val summerSolsticeMs = GregorianCalendar(tz).apply { set(2026, 5, 21, 9, 0, 0) }.timeInMillis
        val winterSolsticeMs = GregorianCalendar(tz).apply { set(2026, 11, 21, 9, 0, 0) }.timeInMillis

        val summerPanchang = VedicEngine.getTodayPanchang(28.6139, 77.2090, "Asia/Kolkata", summerSolsticeMs)
        val winterPanchang = VedicEngine.getTodayPanchang(28.6139, 77.2090, "Asia/Kolkata", winterSolsticeMs)

        assertNotEquals("Sunrise must change between summer and winter", summerPanchang.sunrise, winterPanchang.sunrise)
        assertNotEquals("Sunset must change between summer and winter", summerPanchang.sunset, winterPanchang.sunset)
        assertTrue("Summer Delhi sunrise should be around 05:xx AM, was ${summerPanchang.sunrise}", summerPanchang.sunrise.startsWith("05:") && summerPanchang.sunrise.endsWith("AM"))
        assertTrue("Winter Delhi sunrise should be around 07:xx AM, was ${winterPanchang.sunrise}", winterPanchang.sunrise.startsWith("07:") && winterPanchang.sunrise.endsWith("AM"))
        assertTrue("Summer Delhi sunset should be around 07:xx PM, was ${summerPanchang.sunset}", summerPanchang.sunset.startsWith("07:") && summerPanchang.sunset.endsWith("PM"))
        assertTrue("Winter Delhi sunset should be around 05:xx PM, was ${winterPanchang.sunset}", winterPanchang.sunset.startsWith("05:") && winterPanchang.sunset.endsWith("PM"))
    }

    @Test
    fun testTrueRetrogradeDetectionMercuryAndNonRetrogradeLuminaries() {
        // Mercury was retrograde around April 1-25, 2024; check 2024-04-15 vs direct 2024-05-15
        val retroChart = VedicEngine.calculateKundli(
            name = "Retro Check",
            birthDate = "2024-04-15",
            birthTime = "12:00",
            place = "New Delhi, India",
            isTimeApproximate = false
        )!!
        val directChart = VedicEngine.calculateKundli(
            name = "Direct Check",
            birthDate = "2024-05-15",
            birthTime = "12:00",
            place = "New Delhi, India",
            isTimeApproximate = false
        )!!

        val mercuryRetro = retroChart.planets.first { it.id == "mercury" }
        val mercuryDirect = directChart.planets.first { it.id == "mercury" }
        assertTrue("Mercury must be retrograde on 2024-04-15", mercuryRetro.isRetrograde)
        assertFalse("Mercury must be direct on 2024-05-15", mercuryDirect.isRetrograde)

        assertFalse(retroChart.planets.first { it.id == "sun" }.isRetrograde)
        assertFalse(retroChart.planets.first { it.id == "moon" }.isRetrograde)
        assertTrue(retroChart.planets.first { it.id == "rahu" }.isRetrograde)
        assertTrue(retroChart.planets.first { it.id == "ketu" }.isRetrograde)
    }

    @Test
    fun testUnknownBirthTimeMarksManglikUncertain() {
        val approxChart = VedicEngine.calculateKundli(
            name = "Unknown Time",
            birthDate = "1998-05-15",
            birthTime = "",
            place = "Mumbai, India",
            isTimeApproximate = true
        )!!

        assertTrue(approxChart.isTimeApproximate)
        assertTrue(
            "Approximate birth time must require chart verification for Manglik",
            approxChart.manglikStatus.contains("verification", ignoreCase = true)
        )
        assertTrue(approxChart.rashiSignName.isNotBlank())
        assertTrue(approxChart.nakshatra.isNotBlank())
        assertEquals(9, approxChart.dashas.size)
        assertTrue(approxChart.dashas.all { it.startDate.isNotBlank() && it.antardashas.isNotEmpty() })
    }
}
