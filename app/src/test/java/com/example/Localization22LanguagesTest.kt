package com.example

import androidx.compose.ui.unit.LayoutDirection
import com.example.localization.AppLanguages
import com.example.localization.AppStringsProvider
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for Stage 3:
 * - All 22 Eighth Schedule Indian languages + English registered
 * - RTL layout direction for Urdu
 * - Search filtering in English and native scripts
 * - Transparent translation limitation notes for non-English/Hindi languages
 */
class Localization22LanguagesTest {

    @Test
    fun testAll22OfficialIndianLanguagesRegistered() {
        // English + 22 Eighth Schedule languages = 23 total
        assertEquals(23, AppLanguages.all.size)
        val requiredCodes = listOf(
            "en", "as", "bn", "brx", "doi", "gu", "hi", "kn", "ks", "kok",
            "mai", "ml", "mni", "mr", "ne", "or", "pa", "sa", "sat", "sd",
            "ta", "te", "ur"
        )
        requiredCodes.forEach { code ->
            assertTrue("Missing language code $code", AppLanguages.supportedCodes.contains(code))
        }
    }

    @Test
    fun testUrduRtlLayoutDirectionAndSearchFiltering() {
        assertEquals(LayoutDirection.Rtl, AppLanguages.layoutDirectionFor("ur"))
        assertEquals(LayoutDirection.Ltr, AppLanguages.layoutDirectionFor("hi"))
        assertEquals(LayoutDirection.Ltr, AppLanguages.layoutDirectionFor("en"))

        val tamilResults = AppLanguages.filter("தமிழ்")
        assertEquals(1, tamilResults.size)
        assertEquals("ta", tamilResults.first().code)

        val hindiResults = AppLanguages.filter("hindi")
        assertTrue(hindiResults.any { it.code == "hi" })
    }

    @Test
    fun testStringsAndTransparentLimitationNote() {
        val en = AppStringsProvider.forLanguage("en")
        assertNull(en.translationLimitationNote)
        assertEquals("Today", en.navToday)

        val hi = AppStringsProvider.forLanguage("hi")
        assertNull(hi.translationLimitationNote)
        assertEquals("आज", hi.navToday)

        val mr = AppStringsProvider.forLanguage("mr")
        assertNotNull(mr.translationLimitationNote)
        assertTrue(mr.translationLimitationNote!!.contains("Marathi"))
    }
}
