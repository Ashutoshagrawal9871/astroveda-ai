package com.example.astro

import com.example.model.CompatibilityResult
import com.example.model.GunaScore
import com.example.model.KundliChartData
import kotlin.math.roundToInt

enum class ManglikCategory(val label: String) {
    MANGLIK("Manglik"),
    NON_MANGLIK("Non-Manglik"),
    PARTIAL_OR_CANCELLED("Partial / Tradition-Dependent Manglik"),
    REQUIRES_VERIFICATION("Manglik status requires chart verification")
}

data class ManglikAssessment(
    val category: ManglikCategory,
    val marsHouseFromLagna: Int?,
    val marsHouseFromMoon: Int?,
    val marsHouseFromVenus: Int?,
    val marsSignName: String?,
    val lagnaManglik: Boolean?,
    val moonManglik: Boolean?,
    val venusManglik: Boolean?,
    val cancellations: List<String>,
    val explanation: String
)

data class DetailedKundliMilanReport(
    val compatibility: CompatibilityResult,
    val isDirectMode: Boolean,
    val isPartialResult: Boolean,
    val groomChart: KundliChartData?,
    val brideChart: KundliChartData?,
    val groomManglik: ManglikAssessment,
    val brideManglik: ManglikAssessment,
    val limitationNotes: List<String>,
    val disclaimer: String
)

/**
 * Validated Ashtakoota (36-Guna) and Parashari Manglik Dosha engine.
 * - Never marks Manglik from Moon sign alone or from person names.
 * - Evaluates Mars in 1st, 2nd, 4th, 7th, 8th, 12th from Lagna, Moon, and Venus charts.
 * - Documents explicit classical exceptions & cancellations.
 */
object KundliMilanEngine {

    const val MANGLIK_DISCLAIMER =
        "Manglik and Dosha results are traditional astrological guidance and should not be used as a substitute for individual astrological consultation or medical, legal, or relationship advice."

    private val manglikHouses = setOf(1, 2, 4, 7, 8, 12)

    private fun relativeHouse(baseSignId: Int, planetSignId: Int): Int {
        val diff = (planetSignId - baseSignId + 12) % 12
        return diff + 1
    }

    fun assessManglik(chart: KundliChartData?, isDirectMode: Boolean): ManglikAssessment {
        if (isDirectMode || chart == null) {
            return ManglikAssessment(
                category = ManglikCategory.REQUIRES_VERIFICATION,
                marsHouseFromLagna = null,
                marsHouseFromMoon = null,
                marsHouseFromVenus = null,
                marsSignName = null,
                lagnaManglik = null,
                moonManglik = null,
                venusManglik = null,
                cancellations = emptyList(),
                explanation = "Manglik status requires a complete birth chart with Mars house placement. Direct Rashi/Nakshatra mode cannot determine Manglik Dosha."
            )
        }

        val mars = chart.planets.first { it.id == "mars" }
        val moon = chart.planets.first { it.id == "moon" }
        val venus = chart.planets.first { it.id == "venus" }
        val jupiter = chart.planets.first { it.id == "jupiter" }

        val moonHouseMars = relativeHouse(moon.signId, mars.signId)
        val venusHouseMars = relativeHouse(venus.signId, mars.signId)
        val moonManglik = moonHouseMars in manglikHouses
        val venusManglik = venusHouseMars in manglikHouses

        if (chart.isTimeApproximate) {
            return ManglikAssessment(
                category = ManglikCategory.REQUIRES_VERIFICATION,
                marsHouseFromLagna = null,
                marsHouseFromMoon = moonHouseMars,
                marsHouseFromVenus = venusHouseMars,
                marsSignName = mars.signName,
                lagnaManglik = null,
                moonManglik = moonManglik,
                venusManglik = venusManglik,
                cancellations = emptyList(),
                explanation = "Birth time is unknown/approximate, so Lagna-based Mars house cannot be verified accurately. From Moon chart, Mars is in House $moonHouseMars (${mars.signName}); from Venus chart, House $venusHouseMars."
            )
        }

        val lagnaHouseMars = mars.house
        val lagnaManglik = lagnaHouseMars in manglikHouses

        // Documented classical Parihara / Cancellation rules
        val cancellations = mutableListOf<String>()
        if (mars.signId in listOf(1, 8)) {
            cancellations += "Mars is in its own sign (${mars.signName}), traditionally mitigating Kuja Dosha."
        }
        if (mars.signId == 10) {
            cancellations += "Mars is exalted in Makara (Capricorn), traditionally neutralizing Dosha intensity."
        }
        if (jupiter.house == lagnaHouseMars || lagnaHouseMars in jupiter.aspectedHouses) {
            cancellations += "Benefic Jupiter aspects or conjoins Mars in House $lagnaHouseMars, providing classical protection."
        }
        if (lagnaHouseMars == 2 && mars.signId in listOf(3, 6)) {
            cancellations += "Mars in 2nd house in Gemini/Virgo is a documented classical exception."
        }
        if (lagnaHouseMars == 4 && mars.signId in listOf(1, 8)) {
            cancellations += "Mars in 4th house in Aries/Scorpio is a documented classical exception."
        }
        if (lagnaHouseMars == 7 && mars.signId in listOf(4, 10)) {
            cancellations += "Mars in 7th house in Cancer/Capricorn is a documented classical exception."
        }
        if (lagnaHouseMars == 8 && mars.signId in listOf(9, 12)) {
            cancellations += "Mars in 8th house in Sagittarius/Pisces is a documented classical exception."
        }
        if (lagnaHouseMars == 12 && mars.signId in listOf(2, 7)) {
            cancellations += "Mars in 12th house in Taurus/Libra is a documented classical exception."
        }

        val category = when {
            lagnaManglik && cancellations.isEmpty() -> ManglikCategory.MANGLIK
            lagnaManglik && cancellations.isNotEmpty() -> ManglikCategory.PARTIAL_OR_CANCELLED
            !lagnaManglik && (moonManglik || venusManglik) -> ManglikCategory.PARTIAL_OR_CANCELLED
            else -> ManglikCategory.NON_MANGLIK
        }

        val explanation = buildString {
            append("Mars in ${mars.signName}: ")
            append("Lagna House $lagnaHouseMars (${if (lagnaManglik) "Manglik placement" else "Non-Manglik"}), ")
            append("Moon House $moonHouseMars (${if (moonManglik) "active" else "clear"}), ")
            append("Venus House $venusHouseMars (${if (venusManglik) "active" else "clear"}). ")
            if (cancellations.isNotEmpty()) {
                append(cancellations.joinToString(" "))
            }
        }

        return ManglikAssessment(
            category = category,
            marsHouseFromLagna = lagnaHouseMars,
            marsHouseFromMoon = moonHouseMars,
            marsHouseFromVenus = venusHouseMars,
            marsSignName = mars.signName,
            lagnaManglik = lagnaManglik,
            moonManglik = moonManglik,
            venusManglik = venusManglik,
            cancellations = cancellations,
            explanation = explanation.trim()
        )
    }

    // Classical Rashi Lord mapping (1=Aries..12=Pisces)
    private fun rashiLord(signId: Int): String = when (signId) {
        1, 8 -> "Mars"
        2, 7 -> "Venus"
        3, 6 -> "Mercury"
        4 -> "Moon"
        5 -> "Sun"
        9, 12 -> "Jupiter"
        10, 11 -> "Saturn"
        else -> "Sun"
    }

    // Natural planetary friendships (Naisargika Maitri): 1 = Friend, 0 = Neutral, -1 = Enemy
    private fun naturalRelation(planetA: String, planetB: String): Int {
        if (planetA == planetB) return 1
        val friends = mapOf(
            "Sun" to setOf("Moon", "Mars", "Jupiter"),
            "Moon" to setOf("Sun", "Mercury"),
            "Mars" to setOf("Sun", "Moon", "Jupiter"),
            "Mercury" to setOf("Sun", "Venus"),
            "Jupiter" to setOf("Sun", "Moon", "Mars"),
            "Venus" to setOf("Mercury", "Saturn"),
            "Saturn" to setOf("Mercury", "Venus")
        )
        val enemies = mapOf(
            "Sun" to setOf("Venus", "Saturn"),
            "Moon" to emptySet(),
            "Mars" to setOf("Mercury"),
            "Mercury" to setOf("Moon"),
            "Jupiter" to setOf("Mercury", "Venus"),
            "Venus" to setOf("Sun", "Moon"),
            "Saturn" to setOf("Sun", "Moon", "Mars")
        )
        return when {
            friends[planetA]?.contains(planetB) == true -> 1
            enemies[planetA]?.contains(planetB) == true -> -1
            else -> 0
        }
    }

    // Rashi-based Varna: Brahmin(4) = 4,8,12 | Kshatriya(3) = 1,5,9 | Vaishya(2) = 2,6,10 | Shudra(1) = 3,7,11
    private fun rashiVarnaRank(signId: Int): Int = when (signId) {
        4, 8, 12 -> 4
        1, 5, 9 -> 3
        2, 6, 10 -> 2
        else -> 1
    }

    // Rashi-based Vashya Group: Chatushpada, Manava, Jalachara, Vanachara, Keeta
    private fun rashiVashyaGroup(signId: Int): String = when (signId) {
        1, 2, 9, 10 -> "Chatushpada"
        3, 6, 7, 11 -> "Manava"
        4, 12 -> "Jalachara"
        5 -> "Vanachara"
        8 -> "Keeta"
        else -> "Manava"
    }

    private fun vashyaScore(boySignId: Int, girlSignId: Int): Double {
        val b = rashiVashyaGroup(boySignId)
        val g = rashiVashyaGroup(girlSignId)
        if (b == g) return 2.0
        val key = setOf(b, g)
        return when {
            key == setOf("Manava", "Chatushpada") -> 1.0
            key == setOf("Manava", "Jalachara") -> 0.5
            key == setOf("Chatushpada", "Jalachara") -> 1.0
            key == setOf("Jalachara", "Keeta") -> 1.0
            key == setOf("Chatushpada", "Vanachara") -> 0.5
            else -> 0.0
        }
    }

    private fun yoniScore(yoniA: String, yoniB: String): Double {
        if (yoniA.equals(yoniB, ignoreCase = true)) return 4.0
        val a = yoniA.lowercase()
        val b = yoniB.lowercase()
        val pair = setOf(a, b)
        // Sworn enemies (Vaira Yoni) = 0
        val swornEnemies = setOf(
            setOf("horse", "buffalo"),
            setOf("elephant", "lion"),
            setOf("sheep", "monkey"),
            setOf("goat", "monkey"),
            setOf("serpent", "mongoose"),
            setOf("dog", "deer"),
            setOf("cat", "rat"),
            setOf("cow", "tiger")
        )
        if (pair in swornEnemies) return 0.0

        // Friendly Yoni pairs = 3
        val friendlyPairs = setOf(
            setOf("horse", "deer"),
            setOf("elephant", "cow"),
            setOf("sheep", "cow"),
            setOf("goat", "cow"),
            setOf("dog", "monkey"),
            setOf("cat", "deer"),
            setOf("rat", "elephant"),
            setOf("lion", "tiger"),
            setOf("buffalo", "cow")
        )
        if (pair in friendlyPairs) return 3.0

        // Unfriendly (but non-fatal) = 1
        val unfriendlyPairs = setOf(
            setOf("serpent", "cat"),
            setOf("serpent", "rat"),
            setOf("tiger", "deer"),
            setOf("lion", "deer"),
            setOf("dog", "cat"),
            setOf("mongoose", "rat")
        )
        if (pair in unfriendlyPairs) return 1.0

        return 2.0
    }

    /**
     * Full Ashtakoota 36-Guna Match calculation.
     */
    fun calculateAshtakoota(
        boyName: String,
        boyMoonSignId: Int,
        boyNakshatraIndex: Int,
        girlName: String,
        girlMoonSignId: Int,
        girlNakshatraIndex: Int,
        groomManglik: ManglikAssessment? = null,
        brideManglik: ManglikAssessment? = null
    ): CompatibilityResult {
        val boyNak = VedicEngine.nakshatras[boyNakshatraIndex.coerceIn(0, 26)]
        val girlNak = VedicEngine.nakshatras[girlNakshatraIndex.coerceIn(0, 26)]

        // 1. Varna (1 pt)
        val boyVarna = rashiVarnaRank(boyMoonSignId)
        val girlVarna = rashiVarnaRank(girlMoonSignId)
        val varnaPts = if (boyVarna >= girlVarna) 1.0 else 0.0

        // 2. Vashya (2 pts)
        val vashyaPts = vashyaScore(boyMoonSignId, girlMoonSignId)

        // 3. Tara / Dina (3 pts) - 9-Tara cycle (Vipat=3, Pratyak=5, Naidhana=7 are inauspicious)
        val countGirlToBoy = ((boyNak.id - girlNak.id + 27) % 27) + 1
        val countBoyToGirl = ((girlNak.id - boyNak.id + 27) % 27) + 1
        val tara1 = ((countGirlToBoy - 1) % 9) + 1
        val tara2 = ((countBoyToGirl - 1) % 9) + 1
        val badTaras = setOf(3, 5, 7)
        val ok1 = tara1 !in badTaras
        val ok2 = tara2 !in badTaras
        val taraPts = when {
            ok1 && ok2 -> 3.0
            ok1 || ok2 -> 1.5
            else -> 0.0
        }

        // 4. Yoni (4 pts)
        val yoniPts = yoniScore(boyNak.yoni, girlNak.yoni)

        // 5. Graha Maitri (5 pts)
        val lordBoy = rashiLord(boyMoonSignId)
        val lordGirl = rashiLord(girlMoonSignId)
        val relBG = naturalRelation(lordBoy, lordGirl)
        val relGB = naturalRelation(lordGirl, lordBoy)
        val maitriPts = when {
            lordBoy == lordGirl -> 5.0
            relBG == 1 && relGB == 1 -> 5.0
            (relBG == 1 && relGB == 0) || (relBG == 0 && relGB == 1) -> 4.0
            relBG == 0 && relGB == 0 -> 3.0
            (relBG == 1 && relGB == -1) || (relBG == -1 && relGB == 1) -> 1.0
            (relBG == 0 && relGB == -1) || (relBG == -1 && relGB == 0) -> 0.5
            else -> 0.0
        }

        // 6. Gana (6 pts)
        val ganaPts = when {
            boyNak.gana == girlNak.gana -> 6.0
            boyNak.gana == "Deva" && girlNak.gana == "Manushya" -> 6.0
            boyNak.gana == "Manushya" && girlNak.gana == "Deva" -> 5.0
            (boyNak.gana == "Rakshasa" && girlNak.gana == "Deva") -> 1.0
            else -> 0.0
        }

        // 7. Bhakoot (7 pts) - 1-1, 1-7, 3-11, 4-10 auspicious; 2-12, 5-9, 6-8 Dosha unless cancelled by same/friendly lords
        val rashiDiff = (girlMoonSignId - boyMoonSignId + 12) % 12
        val rawBhakootGood = rashiDiff in listOf(0, 2, 3, 6, 9, 10)
        val bhakootCancelled = !rawBhakootGood && (lordBoy == lordGirl || (relBG == 1 && relGB == 1))
        val bhakootPts = if (rawBhakootGood || bhakootCancelled) 7.0 else 0.0
        val bhakootStatus = when {
            rawBhakootGood -> "Auspicious"
            bhakootCancelled -> "Cancelled (Friendly Rashi Lords)"
            else -> "Bhakoot Dosha"
        }

        // 8. Nadi (8 pts)
        val sameNadi = boyNak.nadi.equals(girlNak.nadi, ignoreCase = true)
        val nadiException = sameNadi && (
            (boyMoonSignId == girlMoonSignId && boyNak.id != girlNak.id) ||
                (boyMoonSignId != girlMoonSignId && boyNak.id == girlNak.id)
            )
        val nadiPts = if (!sameNadi || nadiException) 8.0 else 0.0
        val nadiStatus = when {
            !sameNadi -> "No Nadi Dosha"
            nadiException -> "Nadi Dosha Cancelled"
            else -> "Nadi Dosha Present"
        }

        val totalPoints = varnaPts + vashyaPts + taraPts + yoniPts + maitriPts + ganaPts + bhakootPts + nadiPts
        val pct = ((totalPoints / 36.0) * 100).roundToInt()

        val gunas = listOf(
            GunaScore("Varna", "वर्ण", varnaPts, 1.0, "Work temperament & spiritual alignment", if (varnaPts == 1.0) "Compatible" else "Low"),
            GunaScore("Vashya", "वश्य", vashyaPts, 2.0, "Mutual influence & affinity (${rashiVashyaGroup(boyMoonSignId)} & ${rashiVashyaGroup(girlMoonSignId)})", if (vashyaPts >= 1.5) "Good" else if (vashyaPts > 0.0) "Moderate" else "Low"),
            GunaScore("Tara", "तारा", taraPts, 3.0, "Health, fortune & destiny cycle", if (taraPts == 3.0) "Auspicious" else if (taraPts > 0.0) "Moderate" else "Tara Dosha"),
            GunaScore("Yoni", "योनि", yoniPts, 4.0, "Instinctual & physical harmony (${boyNak.yoni} & ${girlNak.yoni})", if (yoniPts >= 3.0) "Harmonious" else if (yoniPts > 0.0) "Neutral" else "Clash"),
            GunaScore("Graha Maitri", "ग्रह मैत्री", maitriPts, 5.0, "Mental wavelength ($lordBoy & $lordGirl)", if (maitriPts >= 4.0) "Excellent" else if (maitriPts >= 3.0) "Good" else "Moderate"),
            GunaScore("Gana", "गण", ganaPts, 6.0, "Behavioral temperament (${boyNak.gana} & ${girlNak.gana})", if (ganaPts >= 5.0) "Auspicious" else "Gana Clash"),
            GunaScore("Bhakoot", "भकूट", bhakootPts, 7.0, "Family harmony & financial stability", bhakootStatus),
            GunaScore("Nadi", "नाड़ी", nadiPts, 8.0, "Physiological vitality (${boyNak.nadi} & ${girlNak.nadi})", nadiStatus)
        )

        val boyIsManglik = groomManglik?.category == ManglikCategory.MANGLIK
        val girlIsManglik = brideManglik?.category == ManglikCategory.MANGLIK
        val manglikVerdict = when {
            groomManglik == null || brideManglik == null ->
                "Manglik status requires chart verification from exact birth details."
            groomManglik.category == ManglikCategory.REQUIRES_VERIFICATION ||
                brideManglik.category == ManglikCategory.REQUIRES_VERIFICATION ->
                "Manglik status requires chart verification because exact birth time or full birth chart is unavailable."
            boyIsManglik && girlIsManglik ->
                "Both $boyName and $girlName show Manglik placement; under classical tradition, mutual Manglik charts balance/cancel each other."
            boyIsManglik && !girlIsManglik ->
                "$boyName has Manglik placement while $girlName does not. Individual chart-level consultation is recommended."
            !boyIsManglik && girlIsManglik ->
                "$girlName has Manglik placement while $boyName does not. Individual chart-level consultation is recommended."
            groomManglik.category == ManglikCategory.PARTIAL_OR_CANCELLED ||
                brideManglik.category == ManglikCategory.PARTIAL_OR_CANCELLED ->
                "Partial or cancelled Manglik indication detected in one or both charts; full Lagna/Moon/Venus chart review is advised."
            else ->
                "Neither $boyName nor $girlName shows Lagna Manglik Dosha."
        }

        val verdict = when {
            totalPoints >= 28.0 -> "Utkrisht Match ($pct%) — Strong Ashtakoota alignment; traditional horoscope review still adds clarity."
            totalPoints >= 21.0 -> "Madhyam Match ($pct%) — Balanced Ashtakoota compatibility across key Kootas."
            totalPoints >= 18.0 -> "Samanya Match — generally acceptable, but horoscope-level consultation is recommended."
            else -> "Low Ashtakoota Score ($pct%) — Key Koota differences observed; full chart-level consultation is recommended."
        }

        val advice = buildString {
            append("Ashtakoota evaluates Moon Nakshatra harmony ($boyName & $girlName). ")
            if (nadiPts == 0.0) {
                append("Nadi Dosha (same Nadi: ${boyNak.nadi}) is present and should be reviewed at the full-chart level. ")
            }
            if (bhakootPts == 0.0) {
                append("Bhakoot Dosha is observed between ${VedicEngine.zodiacSigns.first { it.id == boyMoonSignId }.sanskritName} and ${VedicEngine.zodiacSigns.first { it.id == girlMoonSignId }.sanskritName}. ")
            }
            append(MANGLIK_DISCLAIMER)
        }

        return CompatibilityResult(
            boyName = boyName,
            girlName = girlName,
            boyRashi = VedicEngine.zodiacSigns.first { it.id == boyMoonSignId }.hindiName,
            girlRashi = VedicEngine.zodiacSigns.first { it.id == girlMoonSignId }.hindiName,
            boyNakshatra = boyNak.name,
            girlNakshatra = girlNak.name,
            totalScore = totalPoints,
            percentage = pct,
            gunaScores = gunas,
            boyManglik = boyIsManglik,
            girlManglik = girlIsManglik,
            manglikVerdict = manglikVerdict,
            verdict = verdict,
            advice = advice
        )
    }

    fun generateMilanReport(
        boyName: String,
        boyBirthDate: String,
        boyBirthTime: String,
        boyBirthPlace: String,
        boyTimeUnknown: Boolean,
        boyMoonSignId: Int,
        boyNakshatraIdx: Int,
        girlName: String,
        girlBirthDate: String,
        girlBirthTime: String,
        girlBirthPlace: String,
        girlTimeUnknown: Boolean,
        girlMoonSignId: Int,
        girlNakshatraIdx: Int,
        isDirectMode: Boolean
    ): Pair<DetailedKundliMilanReport?, Map<String, String>> {
        val errors = mutableMapOf<String, String>()
        val cleanBoyName = boyName.trim()
        val cleanGirlName = girlName.trim()

        if (cleanBoyName.isBlank()) {
            errors["boyName"] = "Please enter the groom’s name."
        }
        if (cleanGirlName.isBlank()) {
            errors["girlName"] = "Please enter the bride’s name."
        }

        var groomChart: KundliChartData? = null
        var brideChart: KundliChartData? = null

        if (!isDirectMode) {
            val boyRes = LocationTimezoneResolver.resolveDateTimeAndLocation(
                birthDate = boyBirthDate,
                birthTime = if (boyTimeUnknown) "12:00" else boyBirthTime,
                place = boyBirthPlace,
                useStrictCityLookup = true
            )
            if (boyRes is DateTimeLocationResult.Error) {
                errors["boy_${boyRes.field}"] = boyRes.message
            }
            val girlRes = LocationTimezoneResolver.resolveDateTimeAndLocation(
                birthDate = girlBirthDate,
                birthTime = if (girlTimeUnknown) "12:00" else girlBirthTime,
                place = girlBirthPlace,
                useStrictCityLookup = true
            )
            if (girlRes is DateTimeLocationResult.Error) {
                errors["girl_${girlRes.field}"] = girlRes.message
            }

            if (errors.isNotEmpty()) return null to errors

            groomChart = VedicEngine.calculateKundli(
                name = cleanBoyName,
                birthDate = boyBirthDate.trim(),
                birthTime = if (boyTimeUnknown) "12:00" else boyBirthTime.trim(),
                place = boyBirthPlace.trim(),
                isTimeApproximate = boyTimeUnknown
            )
            brideChart = VedicEngine.calculateKundli(
                name = cleanGirlName,
                birthDate = girlBirthDate.trim(),
                birthTime = if (girlTimeUnknown) "12:00" else girlBirthTime.trim(),
                place = girlBirthPlace.trim(),
                isTimeApproximate = girlTimeUnknown
            )

            if (groomChart == null) errors["boy_date"] = "Unable to compute groom birth chart."
            if (brideChart == null) errors["girl_date"] = "Unable to compute bride birth chart."
        }

        if (errors.isNotEmpty()) return null to errors

        val bRashi = if (isDirectMode) boyMoonSignId else groomChart!!.rashiSignId
        val gRashi = if (isDirectMode) girlMoonSignId else brideChart!!.rashiSignId
        val bNakIdx = if (isDirectMode) boyNakshatraIdx else VedicEngine.nakshatras.indexOfFirst {
            it.name.equals(groomChart!!.nakshatra, ignoreCase = true)
        }.coerceAtLeast(0)
        val gNakIdx = if (isDirectMode) girlNakshatraIdx else VedicEngine.nakshatras.indexOfFirst {
            it.name.equals(brideChart!!.nakshatra, ignoreCase = true)
        }.coerceAtLeast(0)

        val groomManglik = assessManglik(groomChart, isDirectMode)
        val brideManglik = assessManglik(brideChart, isDirectMode)

        val compat = calculateAshtakoota(
            boyName = cleanBoyName,
            boyMoonSignId = bRashi,
            boyNakshatraIndex = bNakIdx,
            girlName = cleanGirlName,
            girlMoonSignId = gRashi,
            girlNakshatraIndex = gNakIdx,
            groomManglik = groomManglik,
            brideManglik = brideManglik
        )

        val limitations = mutableListOf<String>()
        if (isDirectMode) {
            limitations += "Direct Rashi/Nakshatra mode: Manual entries may be less accurate than exact birth-chart calculations, and Manglik status cannot be verified without birth charts."
        }
        if (!isDirectMode && (boyTimeUnknown || girlTimeUnknown)) {
            limitations += "Partial analysis: One or both birth times are unknown/approximate. Moon sign & Nakshatra are used, but Lagna-based Manglik status requires a verified birth time."
        }

        return DetailedKundliMilanReport(
            compatibility = compat,
            isDirectMode = isDirectMode,
            isPartialResult = isDirectMode || boyTimeUnknown || girlTimeUnknown,
            groomChart = groomChart,
            brideChart = brideChart,
            groomManglik = groomManglik,
            brideManglik = brideManglik,
            limitationNotes = limitations,
            disclaimer = MANGLIK_DISCLAIMER
        ) to emptyMap()
    }
}
