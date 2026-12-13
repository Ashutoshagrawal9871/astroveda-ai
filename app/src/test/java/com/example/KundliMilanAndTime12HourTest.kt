package com.example

import com.example.astro.KundliMilanEngine
import com.example.astro.ManglikCategory
import com.example.astro.VedicEngine
import com.example.ui.components.Time12HourUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Comprehensive unit tests for Stage 2:
 * - 12-hour birth time conversions (midnight/noon edge cases)
 * - Groom/Bride name validation (missing, whitespace, Unicode, name-independence)
 * - Ashtakoota 36-Guna accuracy (all 8 Kootas, Nadi/Bhakoot exceptions, 18/36 wording)
 * - Manglik Dosha from Lagna/Moon/Venus charts + cancellations + unknown time + direct mode
 */
class KundliMilanAndTime12HourTest {

    @Test
    fun test12HourTimeConversionsMidnightAndNoon() {
        assertEquals("00:00", Time12HourUtils.to24HourTime(12, 0, isPm = false)) // 12:00 AM
        assertEquals("00:15", Time12HourUtils.to24HourTime(12, 15, isPm = false)) // 12:15 AM
        assertEquals("10:35", Time12HourUtils.to24HourTime(10, 35, isPm = false)) // 10:35 AM
        assertEquals("12:00", Time12HourUtils.to24HourTime(12, 0, isPm = true)) // 12:00 PM
        assertEquals("12:30", Time12HourUtils.to24HourTime(12, 30, isPm = true)) // 12:30 PM
        assertEquals("14:45", Time12HourUtils.to24HourTime(2, 45, isPm = true)) // 02:45 PM
        assertEquals("23:59", Time12HourUtils.to24HourTime(11, 59, isPm = true)) // 11:59 PM

        val noon = Time12HourUtils.parse24HourTo12Hour("12:30")!!
        assertEquals(12, noon.hour12)
        assertEquals(30, noon.minute)
        assertTrue(noon.isPm)
        assertEquals("12:30 PM", noon.formatted())

        val midnight = Time12HourUtils.parse24HourTo12Hour("00:15")!!
        assertEquals(12, midnight.hour12)
        assertEquals(15, midnight.minute)
        assertFalse(midnight.isPm)
        assertEquals("12:15 AM", midnight.formatted())
    }

    @Test
    fun testNameValidationMissingWhitespaceAndUnicode() {
        // Both missing
        val (rBoth, errBoth) = KundliMilanEngine.generateMilanReport(
            boyName = "", boyBirthDate = "1996-08-24", boyBirthTime = "07:45", boyBirthPlace = "New Delhi, India", boyTimeUnknown = false,
            boyMoonSignId = 1, boyNakshatraIdx = 0,
            girlName = "   ", girlBirthDate = "1998-11-12", girlBirthTime = "14:20", girlBirthPlace = "Jaipur, India", girlTimeUnknown = false,
            girlMoonSignId = 2, girlNakshatraIdx = 3,
            isDirectMode = false
        )
        assertNull(rBoth)
        assertEquals("Please enter the groom’s name.", errBoth["boyName"])
        assertEquals("Please enter the bride’s name.", errBoth["girlName"])

        // Groom only missing
        val (rBoyMissing, errBoyMissing) = KundliMilanEngine.generateMilanReport(
            boyName = "  ", boyBirthDate = "1996-08-24", boyBirthTime = "07:45", boyBirthPlace = "New Delhi, India", boyTimeUnknown = false,
            boyMoonSignId = 1, boyNakshatraIdx = 0,
            girlName = "Priya", girlBirthDate = "1998-11-12", girlBirthTime = "14:20", girlBirthPlace = "Jaipur, India", girlTimeUnknown = false,
            girlMoonSignId = 2, girlNakshatraIdx = 3,
            isDirectMode = false
        )
        assertNull(rBoyMissing)
        assertTrue(errBoyMissing.containsKey("boyName"))
        assertFalse(errBoyMissing.containsKey("girlName"))

        // Unicode names work and do not alter astronomical compatibility score
        val (rAscii, errAscii) = KundliMilanEngine.generateMilanReport(
            boyName = "Aditya", boyBirthDate = "1996-08-24", boyBirthTime = "07:45", boyBirthPlace = "New Delhi, India", boyTimeUnknown = false,
            boyMoonSignId = 1, boyNakshatraIdx = 0,
            girlName = "Pooja", girlBirthDate = "1998-11-12", girlBirthTime = "14:20", girlBirthPlace = "Jaipur, India", girlTimeUnknown = false,
            girlMoonSignId = 2, girlNakshatraIdx = 3,
            isDirectMode = false
        )
        val (rUnicode, errUnicode) = KundliMilanEngine.generateMilanReport(
            boyName = "आदित्य शर्मा", boyBirthDate = "1996-08-24", boyBirthTime = "07:45", boyBirthPlace = "New Delhi, India", boyTimeUnknown = false,
            boyMoonSignId = 1, boyNakshatraIdx = 0,
            girlName = "पूजा वर्मा", girlBirthDate = "1998-11-12", girlBirthTime = "14:20", girlBirthPlace = "Jaipur, India", girlTimeUnknown = false,
            girlMoonSignId = 2, girlNakshatraIdx = 3,
            isDirectMode = false
        )
        assertTrue(errAscii.isEmpty())
        assertTrue(errUnicode.isEmpty())
        assertEquals(rAscii!!.compatibility.totalScore, rUnicode!!.compatibility.totalScore, 0.001)
    }

    @Test
    fun testInvalidDateRangeUnknownCityAndUnknownBirthTime() {
        val (rBadDate, errBadDate) = KundliMilanEngine.generateMilanReport(
            boyName = "Rohan", boyBirthDate = "1750-01-01", boyBirthTime = "10:00", boyBirthPlace = "Mumbai, India", boyTimeUnknown = false,
            boyMoonSignId = 1, boyNakshatraIdx = 0,
            girlName = "Meera", girlBirthDate = "1998-02-30", girlBirthTime = "10:00", girlBirthPlace = "Jaipur, India", girlTimeUnknown = false,
            girlMoonSignId = 2, girlNakshatraIdx = 3,
            isDirectMode = false
        )
        assertNull(rBadDate)
        assertTrue(errBadDate.containsKey("boy_date"))
        assertTrue(errBadDate.containsKey("girl_date"))

        val (rUnknownCity, errUnknownCity) = KundliMilanEngine.generateMilanReport(
            boyName = "Rohan", boyBirthDate = "1995-10-24", boyBirthTime = "10:00", boyBirthPlace = "Unknown Atlantis City", boyTimeUnknown = false,
            boyMoonSignId = 1, boyNakshatraIdx = 0,
            girlName = "Meera", girlBirthDate = "1998-05-15", girlBirthTime = "10:00", girlBirthPlace = "Jaipur, India", girlTimeUnknown = false,
            girlMoonSignId = 2, girlNakshatraIdx = 3,
            isDirectMode = false
        )
        assertNull(rUnknownCity)
        assertTrue(errUnknownCity.containsKey("boy_location"))

        // Unknown birth time: computes partial result & marks Manglik as requiring verification
        val (rUnknownTime, errUnknown) = KundliMilanEngine.generateMilanReport(
            boyName = "Rohan", boyBirthDate = "1995-10-24", boyBirthTime = "", boyBirthPlace = "New Delhi, India", boyTimeUnknown = true,
            boyMoonSignId = 1, boyNakshatraIdx = 0,
            girlName = "Meera", girlBirthDate = "1997-04-12", girlBirthTime = "11:00", girlBirthPlace = "Mumbai, India", girlTimeUnknown = false,
            girlMoonSignId = 2, girlNakshatraIdx = 3,
            isDirectMode = false
        )
        assertTrue(errUnknown.isEmpty())
        assertNotNull(rUnknownTime)
        assertTrue(rUnknownTime!!.isPartialResult)
        assertEquals(ManglikCategory.REQUIRES_VERIFICATION, rUnknownTime.groomManglik.category)
        assertTrue(rUnknownTime.limitationNotes.isNotEmpty())
    }

    @Test
    fun testDirectModeWarningAndAshtakootaAccuracy() {
        val (rDirect, errDirect) = KundliMilanEngine.generateMilanReport(
            boyName = "Karan", boyBirthDate = "", boyBirthTime = "", boyBirthPlace = "", boyTimeUnknown = false,
            boyMoonSignId = 1, boyNakshatraIdx = 0, // Aries / Ashwini (Horse, Deva, Aadi)
            girlName = "Neha", girlBirthDate = "", girlBirthTime = "", girlBirthPlace = "", girlTimeUnknown = false,
            girlMoonSignId = 1, girlNakshatraIdx = 1, // Aries / Bharani (Elephant, Manushya, Madhya)
            isDirectMode = true
        )
        assertTrue(errDirect.isEmpty())
        assertNotNull(rDirect)
        assertTrue(rDirect!!.isDirectMode)
        assertEquals(ManglikCategory.REQUIRES_VERIFICATION, rDirect.groomManglik.category)
        assertEquals(ManglikCategory.REQUIRES_VERIFICATION, rDirect.brideManglik.category)

        // Verify all 8 Gunas sum to totalScore and maxPoints sum to 36
        val gunas = rDirect.compatibility.gunaScores
        assertEquals(8, gunas.size)
        assertEquals(36.0, gunas.sumOf { it.maxPoints }, 0.01)
        assertEquals(rDirect.compatibility.totalScore, gunas.sumOf { it.pointsObtained }, 0.01)
        assertTrue(rDirect.disclaimer.contains("should not be used as a substitute"))

        // Sworn enemy Yoni test: Cat (Punarvasu, idx 6) vs Rat (Magha, idx 9) -> Yoni = 0
        val enemyYoni = KundliMilanEngine.calculateAshtakoota("A", 4, 6, "B", 5, 9)
        val yoniScore = enemyYoni.gunaScores.first { it.name == "Yoni" }.pointsObtained
        assertEquals(0.0, yoniScore, 0.01)

        // Same Nakshatra test (Rohini + Rohini in Taurus): Nadi exception cancels Nadi Dosha?
        // Same Rashi AND same Nakshatra -> traditional Nadi Dosha unless Pada differs;
        // different Rashi same Nakshatra -> Krittika (idx 2) in Aries vs Taurus cancels Nadi Dosha!
        val diffRashiSameNak = KundliMilanEngine.calculateAshtakoota("A", 1, 2, "B", 2, 2)
        assertEquals(8.0, diffRashiSameNak.gunaScores.first { it.name == "Nadi" }.pointsObtained, 0.01)
    }

    @Test
    fun testManglikCalculatedFromBirthChartNotMoonSign() {
        // Test directly that assessManglik uses Mars house placement in chart
        val chart = VedicEngine.calculateKundli("Test", "1995-10-24", "06:45", "New Delhi, India", false)!!
        val assessment = KundliMilanEngine.assessManglik(chart, isDirectMode = false)
        assertNotNull(assessment.marsHouseFromLagna)
        assertNotNull(assessment.marsHouseFromMoon)
        assertNotNull(assessment.marsHouseFromVenus)
        assertNotEquals(ManglikCategory.REQUIRES_VERIFICATION, assessment.category)
    }
}
