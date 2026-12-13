package com.example.localization

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection

data class AppLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val isRtl: Boolean = false,
    val isFullUiVerified: Boolean = false
)

/**
 * Registry of English + all 22 official languages listed in the Eighth Schedule
 * of the Constitution of India.
 */
object AppLanguages {

    val all: List<AppLanguage> = listOf(
        AppLanguage("en", "English", "English", isRtl = false, isFullUiVerified = true),
        AppLanguage("hi", "Hindi", "हिन्दी", isRtl = false, isFullUiVerified = true),
        AppLanguage("as", "Assamese", "অসমীয়া"),
        AppLanguage("bn", "Bengali", "বাংলা"),
        AppLanguage("brx", "Bodo", "बड़ो"),
        AppLanguage("doi", "Dogri", "डोगरी"),
        AppLanguage("gu", "Gujarati", "ગુજરાતી"),
        AppLanguage("kn", "Kannada", "ಕನ್ನಡ"),
        AppLanguage("ks", "Kashmiri", "कॉशुर / کٲشُر"),
        AppLanguage("kok", "Konkani", "कोंकणी"),
        AppLanguage("mai", "Maithili", "मैथिली"),
        AppLanguage("ml", "Malayalam", "മലയാളം"),
        AppLanguage("mni", "Manipuri (Meitei)", "ꯃꯩꯇꯩꯂꯣꯟ"),
        AppLanguage("mr", "Marathi", "मराठी"),
        AppLanguage("ne", "Nepali", "नेपाली"),
        AppLanguage("or", "Odia", "ଓଡ଼ିଆ"),
        AppLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ"),
        AppLanguage("sa", "Sanskrit", "संस्कृतम्"),
        AppLanguage("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ"),
        AppLanguage("sd", "Sindhi", "سنڌي / सिन्धी"),
        AppLanguage("ta", "Tamil", "தமிழ்"),
        AppLanguage("te", "Telugu", "తెలుగు"),
        AppLanguage("ur", "Urdu", "اردو", isRtl = true)
    )

    val supportedCodes: Set<String> = all.map { it.code }.toSet()

    fun findByCode(code: String): AppLanguage {
        return all.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: all.first()
    }

    fun layoutDirectionFor(code: String): LayoutDirection {
        return if (findByCode(code).isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    }

    fun filter(query: String): List<AppLanguage> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return all
        return all.filter {
            it.englishName.lowercase().contains(q) ||
                it.nativeName.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }
}

data class AppStrings(
    val navToday: String,
    val navKundli: String,
    val navExplore: String,
    val navAskAi: String,
    val navProfile: String,
    val languagePromptTitle: String,
    val languagePromptSubtitle: String,
    val continueLabel: String,
    val searchLanguageHint: String,
    val settingsTitle: String,
    val appLanguageHeading: String,
    val translationLimitationNote: String?
)

object AppStringsProvider {
    private val english = AppStrings(
        navToday = "Today",
        navKundli = "Kundli",
        navExplore = "Explore",
        navAskAi = "Ask AI",
        navProfile = "Profile",
        languagePromptTitle = "Which language would you prefer to use in AstroVeda?",
        languagePromptSubtitle = "Choose your preferred language. You can change it anytime from Settings.",
        continueLabel = "Continue",
        searchLanguageHint = "Search language (e.g. Hindi, Tamil, Urdu...)",
        settingsTitle = "Profile & Settings",
        appLanguageHeading = "App & Astrologer Language",
        translationLimitationNote = null
    )

    private val hindi = AppStrings(
        navToday = "आज",
        navKundli = "कुंडली",
        navExplore = "खोजें",
        navAskAi = "AI से पूछें",
        navProfile = "प्रोफ़ाइल",
        languagePromptTitle = "आप AstroVeda में किस भाषा का उपयोग करना पसंद करेंगे?",
        languagePromptSubtitle = "अपनी पसंदीदा भाषा चुनें। आप इसे कभी भी सेटिंग्स से बदल सकते हैं।",
        continueLabel = "आगे बढ़ें",
        searchLanguageHint = "भाषा खोजें (जैसे हिन्दी, तमिल, उर्दू...)",
        settingsTitle = "प्रोफ़ाइल एवं सेटिंग्स",
        appLanguageHeading = "ऐप एवं ज्योतिषी की भाषा",
        translationLimitationNote = null
    )

    fun forLanguage(code: String): AppStrings {
        val lang = AppLanguages.findByCode(code)
        return when (lang.code) {
            "hi" -> hindi
            "en" -> english
            else -> english.copy(
                translationLimitationNote =
                    "AI Astrologer Devi Priya responds in ${lang.englishName} (${lang.nativeName}). Full UI translation for ${lang.englishName} is expanding; remaining interface labels currently display in English."
            )
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStringsProvider.forLanguage("en") }
