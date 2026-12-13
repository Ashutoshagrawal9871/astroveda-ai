package com.example.astro

import com.example.model.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

object VedicEngine {

    val zodiacSigns = listOf(
        ZodiacSign(1, "Aries", "Mesha", "मेष", "Mars (Mangal)", "Fire", "♈"),
        ZodiacSign(2, "Taurus", "Vrishabha", "वृषभ", "Venus (Shukra)", "Earth", "♉"),
        ZodiacSign(3, "Gemini", "Mithuna", "मिथुन", "Mercury (Budha)", "Air", "♊"),
        ZodiacSign(4, "Cancer", "Karka", "कर्क", "Moon (Chandra)", "Water", "♋"),
        ZodiacSign(5, "Leo", "Simha", "सिंह", "Sun (Surya)", "Fire", "♌"),
        ZodiacSign(6, "Virgo", "Kanya", "कन्या", "Mercury (Budha)", "Earth", "♍"),
        ZodiacSign(7, "Libra", "Tula", "तुला", "Venus (Shukra)", "Air", "♎"),
        ZodiacSign(8, "Scorpio", "Vrishchika", "वृश्चिक", "Mars (Mangal)", "Water", "♏"),
        ZodiacSign(9, "Sagittarius", "Dhanu", "धनु", "Jupiter (Guru)", "Fire", "♐"),
        ZodiacSign(10, "Capricorn", "Makara", "मकर", "Saturn (Shani)", "Earth", "♑"),
        ZodiacSign(11, "Aquarius", "Kumbha", "कुंभ", "Saturn (Shani)", "Air", "♒"),
        ZodiacSign(12, "Pisces", "Meena", "मीन", "Jupiter (Guru)", "Water", "♓")
    )

    val nakshatras = listOf(
        NakshatraInfo(1, "Ashwini", "अश्विनी", "Ketu", "Ashwini Kumaras", "Deva", "Horse", "Aadi", "Chatushpada", "Kshatriya"),
        NakshatraInfo(2, "Bharani", "भरणी", "Venus", "Yama", "Manushya", "Elephant", "Madhya", "Chatushpada", "Kshatriya"),
        NakshatraInfo(3, "Krittika", "कृत्तिका", "Sun", "Agni", "Rakshasa", "Sheep", "Antya", "Chatushpada", "Brahmin"),
        NakshatraInfo(4, "Rohini", "रोहिणी", "Moon", "Brahma", "Manushya", "Serpent", "Antya", "Chatushpada", "Shudra"),
        NakshatraInfo(5, "Mrigashira", "मृगशिरा", "Mars", "Soma", "Deva", "Serpent", "Madhya", "Dwipada", "Servant"),
        NakshatraInfo(6, "Ardra", "आर्द्रा", "Rahu", "Rudra", "Manushya", "Dog", "Aadi", "Dwipada", "Brahmin"),
        NakshatraInfo(7, "Punarvasu", "पुनर्वसु", "Jupiter", "Aditi", "Deva", "Cat", "Aadi", "Dwipada", "Vaishya"),
        NakshatraInfo(8, "Pushya", "पुष्य", "Saturn", "Brihaspati", "Deva", "Goat", "Madhya", "Jalchar", "Kshatriya"),
        NakshatraInfo(9, "Ashlesha", "अश्लेषा", "Mercury", "Nagas", "Rakshasa", "Cat", "Antya", "Jalchar", "Brahmin"),
        NakshatraInfo(10, "Magha", "मघा", "Ketu", "Pitris", "Rakshasa", "Rat", "Antya", "Chatushpada", "Shudra"),
        NakshatraInfo(11, "Purva Phalguni", "पूर्वाफाल्गुनी", "Venus", "Bhaga", "Manushya", "Rat", "Madhya", "Dwipada", "Brahmin"),
        NakshatraInfo(12, "Uttara Phalguni", "उत्तराफाल्गुनी", "Sun", "Aryaman", "Manushya", "Cow", "Aadi", "Dwipada", "Kshatriya"),
        NakshatraInfo(13, "Hasta", "हस्त", "Moon", "Savitr", "Deva", "Buffalo", "Aadi", "Dwipada", "Vaishya"),
        NakshatraInfo(14, "Chitra", "चित्रा", "Mars", "Tvastar", "Rakshasa", "Tiger", "Madhya", "Dwipada", "Shudra"),
        NakshatraInfo(15, "Swati", "स्वाति", "Rahu", "Vayu", "Deva", "Buffalo", "Antya", "Dwipada", "Brahmin"),
        NakshatraInfo(16, "Vishakha", "विशाखा", "Jupiter", "Indra-Agni", "Rakshasa", "Tiger", "Antya", "Dwipada", "Brahmin"),
        NakshatraInfo(17, "Anuradha", "अनुराधा", "Saturn", "Mitra", "Deva", "Deer", "Madhya", "Keeta", "Shudra"),
        NakshatraInfo(18, "Jyeshtha", "ज्येष्ठा", "Mercury", "Indra", "Rakshasa", "Deer", "Aadi", "Keeta", "Brahmin"),
        NakshatraInfo(19, "Mula", "मूल", "Ketu", "Nirriti", "Rakshasa", "Dog", "Aadi", "Chatushpada", "Shudra"),
        NakshatraInfo(20, "Purva Ashadha", "पूर्वाषाढ़ा", "Venus", "Apas", "Manushya", "Monkey", "Madhya", "Dwipada", "Brahmin"),
        NakshatraInfo(21, "Uttara Ashadha", "उत्तराषाढ़ा", "Sun", "Vishvadevas", "Manushya", "Mongoose", "Antya", "Dwipada", "Kshatriya"),
        NakshatraInfo(22, "Shravana", "श्रवण", "Moon", "Vishnu", "Deva", "Monkey", "Antya", "Dwipada", "Vaishya"),
        NakshatraInfo(23, "Dhanishta", "धनिष्ठा", "Mars", "Vasus", "Rakshasa", "Lion", "Madhya", "Chatushpada", "Shudra"),
        NakshatraInfo(24, "Shatabhisha", "शतभिषा", "Rahu", "Varuna", "Rakshasa", "Horse", "Aadi", "Dwipada", "Brahmin"),
        NakshatraInfo(25, "Purva Bhadrapada", "पूर्वभाद्रपदा", "Jupiter", "Aja Ekapada", "Manushya", "Lion", "Aadi", "Dwipada", "Brahmin"),
        NakshatraInfo(26, "Uttara Bhadrapada", "उत्तरभाद्रपदा", "Saturn", "Ahirbudhnya", "Manushya", "Cow", "Madhya", "Jalchar", "Kshatriya"),
        NakshatraInfo(27, "Revati", "रेवती", "Mercury", "Pushan", "Deva", "Elephant", "Antya", "Jalchar", "Shudra")
    )

    private val houseSignifications = listOf(
        "Self, Physical Appearance, Personality, Vitality, Head & Brain (Tanu Bhava)",
        "Wealth, Family, Speech, Assets, Food habits, Face & Right Eye (Dhana Bhava)",
        "Siblings, Courage, Communication, Short journeys, Hands & Arms (Sahaja Bhava)",
        "Mother, Home, Land, Vehicles, Happiness, Chest & Heart (Sukha Bhava)",
        "Children, Intelligence, Creativity, Past life karma, Romance, Stomach (Putra Bhava)",
        "Enemies, Debts, Health/Diseases, Daily work, Service, Lower abdomen (Ari Bhava)",
        "Spouse, Marriage, Partnerships, Business relationships, Public image (Yuvati Bhava)",
        "Longevity, Secrets, Sudden gains/losses, Transformation, Occult (Randhra Bhava)",
        "Dharma, Fortune, Higher Wisdom, Father, Long pilgrimages (Dharma Bhava)",
        "Career, Profession, Status, Fame, Karma, Knees & Bones (Karma Bhava)",
        "Gains, Desires fulfillment, Social circle, Elder siblings (Labha Bhava)",
        "Expenditure, Foreign travel, Liberation (Moksha), Sleep, Feet (Vyaya Bhava)"
    )

    // Vimshottari order & years
    val dashaPlanetsOrder = listOf(
        "Ketu" to 7,
        "Venus" to 20,
        "Sun" to 6,
        "Moon" to 10,
        "Mars" to 7,
        "Rahu" to 18,
        "Jupiter" to 16,
        "Saturn" to 19,
        "Mercury" to 17
    )

    fun calculateKundli(
        name: String,
        birthDate: String, // YYYY-MM-DD
        birthTime: String, // HH:mm
        place: String,
        isTimeApproximate: Boolean,
        lat: Double = 28.6139,
        lng: Double = 77.2090,
        timeZoneId: String? = null,
        dstOverride: Boolean? = null,
        ayanamsaSystem: AyanamsaSystem = AyanamsaSystem.LAHIRI,
        referenceNowMillis: Long = System.currentTimeMillis()
    ): KundliChartData? {
        if (birthDate.isBlank()) return null

        val effectiveTime = if (birthTime.isBlank()) "12:00" else birthTime
        val isCustomCoords = abs(lat - 28.6139) > 1e-4 || abs(lng - 77.2090) > 1e-4
        val resolved = LocationTimezoneResolver.resolveDateTimeAndLocation(
            birthDate = birthDate,
            birthTime = effectiveTime,
            place = place.ifBlank { "New Delhi, India" },
            explicitTimeZoneId = timeZoneId,
            explicitLat = if (isCustomCoords) lat else null,
            explicitLng = if (isCustomCoords) lng else null,
            dstOverride = dstOverride,
            useStrictCityLookup = false
        )
        if (resolved !is DateTimeLocationResult.Success) return null

        val instant = resolved.instant
        val jdUT = AstroEphemeris.julianDayUT(
            year = instant.utcYear,
            month = instant.utcMonth,
            day = instant.utcDay,
            hour = instant.utcHour,
            minute = instant.utcMinute,
            second = instant.utcSecond
        )
        val decimalYear = instant.utcYear + (instant.utcMonth - 0.5) / 12.0
        val jdTT = AstroEphemeris.julianDayTT(jdUT, decimalYear)
        val t = (jdTT - 2451545.0) / 36525.0
        val nut = AstroEphemeris.nutationAndObliquity(t)
        val ayanamsa = AstroEphemeris.trueAyanamsaDeg(ayanamsaSystem, t, nut.deltaPsiDeg)

        val ephemerisBodies = AstroEphemeris.computeAllPlanets(jdUT, decimalYear, ayanamsaSystem)
        val sunBody = ephemerisBodies.first { it.id == "sun" }
        val moonBody = ephemerisBodies.first { it.id == "moon" }

        val rashiSignId = ((moonBody.siderealLongitudeDeg / 30.0).toInt() % 12) + 1
        val rashiSign = zodiacSigns.first { it.id == rashiSignId }

        val nakSpan = 360.0 / 27.0 // 13°20'
        val padaSpan = nakSpan / 4.0 // 3°20'
        val nakshatraIndex = ((moonBody.siderealLongitudeDeg / nakSpan).toInt()).coerceIn(0, 26)
        val nakshatraObj = nakshatras[nakshatraIndex]
        val nakshatraDegree = moonBody.siderealLongitudeDeg % nakSpan
        val pada = (nakshatraDegree / padaSpan).toInt().coerceIn(0, 3) + 1

        // Lagna (Ascendant) via apparent sidereal time & spherical trigonometry
        val rawAscTrop = AstroEphemeris.ascendantTropicalLongitude(
            jdUT = jdUT,
            t = t,
            deltaPsiDeg = nut.deltaPsiDeg,
            trueObliquityDeg = nut.trueObliquityDeg,
            latitudeDeg = resolved.latitude,
            longitudeDeg = resolved.longitude
        )
        val rawAscSid = AstroEphemeris.normDeg(rawAscTrop - ayanamsa)
        val lagnaSignId = if (isTimeApproximate) {
            rashiSignId // Chandra Lagna for display only when birth time is unknown/approx
        } else {
            ((rawAscSid / 30.0).toInt() % 12) + 1
        }
        val lagnaDegree = if (isTimeApproximate) (moonBody.siderealLongitudeDeg % 30.0) else (rawAscSid % 30.0)
        val lagnaSign = zodiacSigns.first { it.id == lagnaSignId }

        fun houseForSign(planetSignId: Int): Int {
            val h = (planetSignId - lagnaSignId + 12) % 12
            return if (h == 0) 12 else h
        }

        fun aspectedHousesFor(planetId: String, house: Int): List<Int> {
            val offsets = when (planetId) {
                "mars" -> listOf(4, 7, 8)
                "jupiter", "rahu", "ketu" -> listOf(5, 7, 9)
                "saturn" -> listOf(3, 7, 10)
                else -> listOf(7)
            }
            return offsets.map { offset -> ((house + offset - 2) % 12) + 1 }
        }

        fun isPlanetCombust(id: String, lon: Double, isRetro: Boolean): Boolean {
            if (id == "sun" || id == "rahu" || id == "ketu") return false
            val diff = abs(AstroEphemeris.normSignedDeg(lon - sunBody.siderealLongitudeDeg))
            val orb = when (id) {
                "moon" -> 12.0
                "mars" -> 17.0
                "mercury" -> if (isRetro) 12.0 else 14.0
                "jupiter" -> 11.0
                "venus" -> if (isRetro) 8.0 else 10.0
                "saturn" -> 15.0
                else -> 0.0
            }
            return diff <= orb
        }

        val planets = ephemerisBodies.map { body ->
            val signId = ((body.siderealLongitudeDeg / 30.0).toInt() % 12) + 1
            val sign = zodiacSigns.first { it.id == signId }
            val degInSign = body.siderealLongitudeDeg % 30.0
            val house = houseForSign(signId)
            val pNakIndex = ((body.siderealLongitudeDeg / nakSpan).toInt()).coerceIn(0, 26)
            val pNak = nakshatras[pNakIndex]
            val pPada = (((body.siderealLongitudeDeg % nakSpan) / padaSpan).toInt()).coerceIn(0, 3) + 1
            val meta = planetMetadata(body.id)
            PlanetPosition(
                id = body.id,
                englishName = meta.first,
                hindiName = meta.second,
                symbol = meta.third,
                signId = signId,
                signName = sign.sanskritName,
                house = house,
                degree = degInSign,
                isRetrograde = body.isRetrograde,
                dignity = planetDignity(meta.first, signId, degInSign),
                nakshatra = pNak.name,
                pada = pPada,
                siderealLongitude = body.siderealLongitudeDeg,
                speedDegPerDay = body.speedDegPerDay,
                aspectedHouses = aspectedHousesFor(body.id, house),
                isCombust = isPlanetCombust(body.id, body.siderealLongitudeDeg, body.isRetrograde)
            )
        }

        val houses = (1..12).map { houseNum ->
            val signId = ((lagnaSignId + houseNum - 2) % 12) + 1
            val sign = zodiacSigns.first { it.id == signId }
            val occupants = planets.filter { it.house == houseNum }.map { "${it.hindiName} (${it.symbol})" }
            HouseInfo(
                number = houseNum,
                signId = signId,
                signName = sign.sanskritName,
                lord = sign.lord,
                planets = occupants,
                significations = houseSignifications[houseNum - 1]
            )
        }

        // Exact Vimshottari Mahadasha & Antardasha timeline using fractional Nakshatra arc
        val nakLord = nakshatraObj.lord
        val startingIndex = dashaPlanetsOrder.indexOfFirst { it.first.equals(nakLord, ignoreCase = true) }.let {
            if (it >= 0) it else 0
        }
        val fractionRemaining = (1.0 - (nakshatraDegree / nakSpan)).coerceIn(0.0, 1.0)
        val msPerYear = 365.2425 * 24.0 * 3600.0 * 1000.0
        val dashaDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val yearCal = GregorianCalendar(TimeZone.getTimeZone("UTC"))

        val dashaList = mutableListOf<DashaPeriod>()
        var cursorMillis = instant.utcMillis
        val firstFullYears = dashaPlanetsOrder[startingIndex].second
        val firstRemainingYears = fractionRemaining * firstFullYears
        val birthTimeOffsetYears = firstFullYears - firstRemainingYears

        for (i in 0..8) {
            val idx = (startingIndex + i) % dashaPlanetsOrder.size
            val (planet, fullYears) = dashaPlanetsOrder[idx]
            val durationExactYears = if (i == 0) firstRemainingYears else fullYears.toDouble()
            val fullStartMillis = if (i == 0) (instant.utcMillis - (birthTimeOffsetYears * msPerYear).toLong()) else cursorMillis
            val periodEndMillis = cursorMillis + (durationExactYears * msPerYear).toLong()

            // Build all 9 Antardashas within this Mahadasha
            val mahaIdx = dashaPlanetsOrder.indexOfFirst { it.first == planet }
            val antardashas = mutableListOf<AntardashaPeriod>()
            var adCursor = fullStartMillis
            for (j in 0..8) {
                val adIdx = (mahaIdx + j) % dashaPlanetsOrder.size
                val (adPlanet, adBaseYears) = dashaPlanetsOrder[adIdx]
                val adDurationMs = ((fullYears.toDouble() * adBaseYears.toDouble() / 120.0) * msPerYear).toLong()
                val adEnd = adCursor + adDurationMs
                if (adEnd > instant.utcMillis) {
                    val clippedStart = maxOf(adCursor, instant.utcMillis)
                    antardashas.add(
                        AntardashaPeriod(
                            planet = adPlanet,
                            planetHindi = getHindiPlanet(adPlanet),
                            startDate = dashaDateFmt.format(Date(clippedStart)),
                            endDate = dashaDateFmt.format(Date(adEnd)),
                            startMillis = clippedStart,
                            endMillis = adEnd,
                            isCurrent = referenceNowMillis in clippedStart until adEnd
                        )
                    )
                }
                adCursor = adEnd
            }

            val isCurrentMaha = referenceNowMillis in cursorMillis until periodEndMillis
            val currentAd = antardashas.firstOrNull { it.isCurrent }?.planet
                ?: antardashas.firstOrNull()?.planet
                ?: planet

            yearCal.timeInMillis = cursorMillis
            val startY = yearCal.get(Calendar.YEAR)
            yearCal.timeInMillis = periodEndMillis
            val endY = yearCal.get(Calendar.YEAR)

            dashaList.add(
                DashaPeriod(
                    planet = planet,
                    planetHindi = getHindiPlanet(planet),
                    startYear = startY,
                    endYear = endY,
                    durationYears = durationExactYears.roundToInt().coerceAtLeast(1),
                    isCurrent = isCurrentMaha,
                    currentAntardasha = currentAd,
                    startDate = dashaDateFmt.format(Date(cursorMillis)),
                    endDate = dashaDateFmt.format(Date(periodEndMillis)),
                    startMillis = cursorMillis,
                    endMillis = periodEndMillis,
                    antardashas = antardashas
                )
            )
            cursorMillis = periodEndMillis
        }

        val currentDashaObj = dashaList.firstOrNull { it.isCurrent } ?: dashaList.first()
        val currentMahadasha = currentDashaObj.planet
        val currentAntardasha = currentDashaObj.currentAntardasha

        val marsHouse = planets.first { it.id == "mars" }.house
        val manglikStatus = if (isTimeApproximate) {
            "Manglik status requires chart verification (approximate/unknown birth time)"
        } else if (marsHouse in listOf(1, 2, 4, 7, 8, 12)) {
            "Manglik (Mars in ${marsHouse}th House from Lagna)"
        } else {
            "Non-Manglik (Mars in ${marsHouse}th House from Lagna)"
        }

        val utcStr = String.format(
            Locale.US,
            "%04d-%02d-%02d %02d:%02d UTC (TZ %s %s%s)",
            instant.utcYear, instant.utcMonth, instant.utcDay,
            instant.utcHour, instant.utcMinute,
            instant.timeZoneId,
            LocationTimezoneResolver.formatOffset(instant.offsetHours),
            if (instant.isDstActive) " DST" else ""
        )

        val notes = buildString {
            if (isTimeApproximate) {
                append("Approximate/Unknown Birth Time: Showing Chandra Lagna (Moon chart) & accurate Moon/Nakshatra/Dasha. Exact birth time is needed for Lagna & house positions.")
            } else {
                append("${ayanamsaSystem.displayName} (${String.format(Locale.US, "%.2f°", ayanamsa)}) • Whole Sign Parashari Houses")
            }
            instant.isHistoricalLmtNote?.let { append(" • $it") }
        }

        return KundliChartData(
            personName = name.ifBlank { "Seeker" },
            birthDate = birthDate,
            birthTime = birthTime.ifBlank { "12:00 (Approx)" },
            birthPlace = resolved.resolvedPlaceName,
            isTimeApproximate = isTimeApproximate,
            lagnaSignId = lagnaSignId,
            lagnaSignName = "${lagnaSign.sanskritName} (${lagnaSign.englishName})",
            rashiSignId = rashiSignId,
            rashiSignName = "${rashiSign.sanskritName} (${rashiSign.englishName})",
            nakshatra = nakshatraObj.name,
            nakshatraPada = pada,
            nakshatraLord = nakshatraObj.lord,
            planets = planets,
            houses = houses,
            dashas = dashaList,
            currentMahadasha = currentMahadasha,
            currentAntardasha = currentAntardasha,
            manglikStatus = manglikStatus,
            accuracyNote = notes,
            ayanamsaUsed = ayanamsaSystem.displayName,
            ayanamsaDegrees = ayanamsa,
            chartSystem = if (isTimeApproximate) "Chandra Lagna (Moon Reference)" else "Whole Sign (Parashari)",
            timeZoneId = instant.timeZoneId,
            utcInstantStr = utcStr,
            lagnaDegree = lagnaDegree
        )
    }

    private fun planetMetadata(id: String): Triple<String, String, String> = when (id) {
        "sun" -> Triple("Sun", "सूर्य", "☉")
        "moon" -> Triple("Moon", "चन्द्र", "☽")
        "mars" -> Triple("Mars", "मंगल", "♂")
        "mercury" -> Triple("Mercury", "बुध", "☿")
        "jupiter" -> Triple("Jupiter", "बृहस्पति (गुरु)", "♃")
        "venus" -> Triple("Venus", "शुक्र", "♀")
        "saturn" -> Triple("Saturn", "शनि", "♄")
        "rahu" -> Triple("Rahu", "राहु", "☊")
        "ketu" -> Triple("Ketu", "केतु", "☋")
        else -> Triple(id, id, "✦")
    }

    private fun planetDignity(planetName: String, signId: Int, degInSign: Double = 15.0): String {
        return when (planetName) {
            "Sun" -> when (signId) {
                1 -> "Exalted"
                7 -> "Debilitated"
                5 -> if (degInSign <= 20.0) "Moolatrikona" else "Own Sign"
                4, 8, 9, 12 -> "Friendly"
                2, 10, 11 -> "Enemy"
                else -> "Neutral"
            }
            "Moon" -> when (signId) {
                2 -> if (degInSign <= 3.0) "Exalted" else "Moolatrikona"
                8 -> "Debilitated"
                4 -> "Own Sign"
                3, 5, 6 -> "Friendly"
                else -> "Neutral"
            }
            "Mars" -> when (signId) {
                10 -> "Exalted"
                4 -> "Debilitated"
                1 -> if (degInSign <= 12.0) "Moolatrikona" else "Own Sign"
                8 -> "Own Sign"
                5, 9, 12 -> "Friendly"
                3, 6 -> "Enemy"
                else -> "Neutral"
            }
            "Mercury" -> when (signId) {
                6 -> when {
                    degInSign <= 15.0 -> "Exalted"
                    degInSign <= 20.0 -> "Moolatrikona"
                    else -> "Own Sign"
                }
                12 -> "Debilitated"
                3 -> "Own Sign"
                2, 5, 7 -> "Friendly"
                4 -> "Enemy"
                else -> "Neutral"
            }
            "Jupiter" -> when (signId) {
                4 -> "Exalted"
                10 -> "Debilitated"
                9 -> if (degInSign <= 10.0) "Moolatrikona" else "Own Sign"
                12 -> "Own Sign"
                1, 5, 8 -> "Friendly"
                2, 3, 6, 7 -> "Enemy"
                else -> "Neutral"
            }
            "Venus" -> when (signId) {
                12 -> "Exalted"
                6 -> "Debilitated"
                7 -> if (degInSign <= 15.0) "Moolatrikona" else "Own Sign"
                2 -> "Own Sign"
                3, 10, 11 -> "Friendly"
                4, 5 -> "Enemy"
                else -> "Neutral"
            }
            "Saturn" -> when (signId) {
                7 -> "Exalted"
                1 -> "Debilitated"
                11 -> if (degInSign <= 20.0) "Moolatrikona" else "Own Sign"
                10 -> "Own Sign"
                2, 3, 6 -> "Friendly"
                4, 5, 8 -> "Enemy"
                else -> "Neutral"
            }
            "Rahu" -> when (signId) {
                2, 3 -> "Exalted/Strong"
                8, 9 -> "Debilitated"
                11 -> "Own Sign"
                6, 7, 10 -> "Friendly"
                4, 5 -> "Enemy"
                else -> "Neutral"
            }
            "Ketu" -> when (signId) {
                8, 9 -> "Exalted/Strong"
                2, 3 -> "Debilitated"
                12 -> "Own Sign"
                1, 6, 10 -> "Friendly"
                4, 5 -> "Enemy"
                else -> "Neutral"
            }
            else -> "Neutral"
        }
    }

    fun getOrDefaultKundli(
        name: String,
        birthDate: String,
        birthTime: String,
        place: String,
        isTimeApproximate: Boolean,
        lat: Double = 28.6139,
        lng: Double = 77.2090
    ): KundliChartData {
        return calculateKundli(name, birthDate, birthTime, place, isTimeApproximate, lat, lng)
            ?: calculateKundli(
                name = name.ifBlank { "Astro Seeker" },
                birthDate = "1998-05-15",
                birthTime = "14:30",
                place = "New Delhi, India",
                isTimeApproximate = false
            )!!
    }

    private fun getHindiPlanet(english: String): String = when (english.lowercase()) {
        "sun" -> "सूर्य"
        "moon" -> "चन्द्र"
        "mars" -> "मंगल"
        "mercury" -> "बुध"
        "jupiter" -> "बृहस्पति (गुरु)"
        "venus" -> "शुक्र"
        "saturn" -> "शनि"
        "rahu" -> "राहु"
        "ketu" -> "केतु"
        else -> english
    }

    // Ashtakoota 36 Guna Matching Algorithm (delegated to validated KundliMilanEngine)
    fun calculateCompatibility(
        boyName: String,
        boyMoonSignId: Int,
        boyNakshatraIndex: Int,
        girlName: String,
        girlMoonSignId: Int,
        girlNakshatraIndex: Int
    ): CompatibilityResult {
        return KundliMilanEngine.calculateAshtakoota(
            boyName = boyName,
            boyMoonSignId = boyMoonSignId,
            boyNakshatraIndex = boyNakshatraIndex,
            girlName = girlName,
            girlMoonSignId = girlMoonSignId,
            girlNakshatraIndex = girlNakshatraIndex
        )
    }

    // Deterministic Astronomical Panchang for given date, location & timezone
    fun getTodayPanchang(
        lat: Double = 28.6139,
        lng: Double = 77.2090,
        timeZoneId: String = "Asia/Kolkata",
        epochMillis: Long = System.currentTimeMillis()
    ): PanchangData {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val localCal = GregorianCalendar(tz).apply { timeInMillis = epochMillis }
        val year = localCal.get(Calendar.YEAR)
        val month = localCal.get(Calendar.MONTH) + 1
        val day = localCal.get(Calendar.DAY_OF_MONTH)

        val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).apply { timeZone = tz }
        val dateStr = sdf.format(Date(epochMillis))
        val dayOfWeek = SimpleDateFormat("EEEE", Locale.ENGLISH).apply { timeZone = tz }.format(Date(epochMillis))
        val timeFmt = SimpleDateFormat("hh:mm a", Locale.US).apply { timeZone = tz }

        val dayNamesHindi = mapOf(
            "Sunday" to "रविवार (Ravivaar)",
            "Monday" to "सोमवार (Somvaar)",
            "Tuesday" to "मंगलवार (Mangalvaar)",
            "Wednesday" to "बुधवार (Budhvaar)",
            "Thursday" to "गुरुवार (Guruvaar)",
            "Friday" to "शुक्रवार (Shukravaar)",
            "Saturday" to "शनिवार (Shanivaar)"
        )

        // Start of local day in UTC
        val midnightLocal = GregorianCalendar(tz).apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
        }
        val utcMidnightCal = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = midnightLocal.timeInMillis
        }

        // Compute astronomical Sunrise & Sunset in UTC fractional hours for the local calendar date
        val srSs = AstroEphemeris.computeSunriseSunsetUtcHours(
            utcYear = year,
            utcMonth = month,
            utcDay = day,
            latitudeDeg = lat,
            longitudeDeg = lng
        ) ?: (0.5 to 12.5) // Polar fallback 06:00-18:00 UTC offset

        val utcDayStartCal = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
        }
        val sunriseMillis = utcDayStartCal.timeInMillis + (srSs.first * 3600_000.0).toLong()
        val sunsetMillis = utcDayStartCal.timeInMillis + (srSs.second * 3600_000.0).toLong()

        // Evaluate Udaya Panchang at Sunrise instant
        val srUtc = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply { timeInMillis = sunriseMillis }
        val jdUT = AstroEphemeris.julianDayUT(
            year = srUtc.get(Calendar.YEAR),
            month = srUtc.get(Calendar.MONTH) + 1,
            day = srUtc.get(Calendar.DAY_OF_MONTH),
            hour = srUtc.get(Calendar.HOUR_OF_DAY),
            minute = srUtc.get(Calendar.MINUTE),
            second = srUtc.get(Calendar.SECOND)
        )
        val decYear = year + (month - 0.5) / 12.0
        val bodies = AstroEphemeris.computeAllPlanets(jdUT, decYear, AyanamsaSystem.LAHIRI)
        val sunSid = bodies.first { it.id == "sun" }.siderealLongitudeDeg
        val moonSid = bodies.first { it.id == "moon" }.siderealLongitudeDeg

        val elongation = AstroEphemeris.normDeg(moonSid - sunSid)
        val tithiIdx = ((elongation / 12.0).toInt()).coerceIn(0, 29)
        val tithis = listOf(
            "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
            "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
            "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Purnima",
            "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami",
            "Shashthi", "Saptami", "Ashtami", "Navami", "Dashami",
            "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi", "Amavasya"
        )
        val paksha = if (tithiIdx < 15) "Shukla Paksha (Bright Fortnight)" else "Krishna Paksha (Dark Fortnight)"

        val nakIdx = ((moonSid / (360.0 / 27.0)).toInt()).coerceIn(0, 26)
        val nak = nakshatras[nakIdx]

        val yogaSum = AstroEphemeris.normDeg(sunSid + moonSid)
        val yogaIdx = ((yogaSum / (360.0 / 27.0)).toInt()).coerceIn(0, 26)
        val yogas = listOf(
            "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma",
            "Dhriti", "Shula", "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra",
            "Siddhi", "Vyatipata", "Variyan", "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha",
            "Shukla", "Brahma", "Indra", "Vaidhriti"
        )
        val yoga = yogas[yogaIdx]

        // 60 Karanas (each 6° of Moon-Sun elongation)
        val karanaSlot = ((elongation / 6.0).toInt()).coerceIn(0, 59)
        val movableKaranas = listOf("Bava", "Balava", "Kaulava", "Taitila", "Gara", "Vanija", "Vishti (Bhadra)")
        val karana = when (karanaSlot) {
            0 -> "Kimstughna"
            57 -> "Shakuni"
            58 -> "Chatushpada"
            59 -> "Naga"
            else -> movableKaranas[(karanaSlot - 1) % 7]
        }

        // 8-segment Daytime Calculations from exact Sunrise to Sunset
        val daySpanMs = (sunsetMillis - sunriseMillis).coerceAtLeast(3600_000L)
        val partMs = daySpanMs / 8L

        fun formatSlot(oneBasedSegment: Int): String {
            val s = sunriseMillis + (oneBasedSegment - 1) * partMs
            val e = s + partMs
            return "${timeFmt.format(Date(s))} - ${timeFmt.format(Date(e))}"
        }

        val rahuOctant = when (dayOfWeek) {
            "Sunday" -> 8; "Monday" -> 2; "Tuesday" -> 7; "Wednesday" -> 5
            "Thursday" -> 6; "Friday" -> 4; "Saturday" -> 3
            else -> 5
        }
        val yamagandaOctant = when (dayOfWeek) {
            "Sunday" -> 5; "Monday" -> 4; "Tuesday" -> 3; "Wednesday" -> 2
            "Thursday" -> 1; "Friday" -> 7; "Saturday" -> 6
            else -> 2
        }
        val gulikaOctant = when (dayOfWeek) {
            "Sunday" -> 7; "Monday" -> 6; "Tuesday" -> 5; "Wednesday" -> 4
            "Thursday" -> 3; "Friday" -> 2; "Saturday" -> 1
            else -> 4
        }

        // Abhijit Muhurat = middle 1/15th of the daytime (8th Muhurta centered at Solar Noon)
        val abhijitLenMs = daySpanMs / 15L
        val solarNoonMs = (sunriseMillis + sunsetMillis) / 2L
        val abhijitStartMs = solarNoonMs - (abhijitLenMs / 2L)
        val abhijitEndMs = solarNoonMs + (abhijitLenMs / 2L)

        // Moonrise approximation based on solar elongation lag (~24.84h lunar synodic day)
        val moonriseApproxMs = sunriseMillis + ((elongation / 360.0) * 24.84 * 3600_000.0).toLong()

        return PanchangData(
            dateStr = dateStr,
            dayOfWeek = dayOfWeek,
            hindiDay = dayNamesHindi[dayOfWeek] ?: dayOfWeek,
            tithi = tithis[tithiIdx],
            tithiPaksha = paksha,
            nakshatra = "${nak.name} (${nak.hindiName})",
            yoga = "$yoga Yoga",
            karana = "$karana Karana",
            sunrise = timeFmt.format(Date(sunriseMillis)),
            sunset = timeFmt.format(Date(sunsetMillis)),
            moonrise = "${timeFmt.format(Date(moonriseApproxMs))} (approx.)",
            rahuKaal = formatSlot(rahuOctant),
            abhijitMuhurat = "${timeFmt.format(Date(abhijitStartMs))} - ${timeFmt.format(Date(abhijitEndMs))}",
            gulikaKaal = formatSlot(gulikaOctant),
            yamaganda = formatSlot(yamagandaOctant)
        )
    }

    /**
     * Computes real current sidereal planetary transits (Gochar) relative to the user's natal Moon sign.
     */
    fun calculateCurrentTransits(
        natalMoonSignId: Int,
        epochMillis: Long = System.currentTimeMillis()
    ): List<TransitInfo> {
        val utcCal = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply { timeInMillis = epochMillis }
        val year = utcCal.get(Calendar.YEAR)
        val month = utcCal.get(Calendar.MONTH) + 1
        val day = utcCal.get(Calendar.DAY_OF_MONTH)
        val jdUT = AstroEphemeris.julianDayUT(
            year = year,
            month = month,
            day = day,
            hour = utcCal.get(Calendar.HOUR_OF_DAY),
            minute = utcCal.get(Calendar.MINUTE),
            second = utcCal.get(Calendar.SECOND)
        )
        val decYear = year + (month - 0.5) / 12.0
        val bodies = AstroEphemeris.computeAllPlanets(jdUT, decYear, AyanamsaSystem.LAHIRI)

        return bodies.filter { it.id in listOf("jupiter", "saturn", "rahu", "ketu", "sun", "mars") }.map { b ->
            val signId = ((b.siderealLongitudeDeg / 30.0).toInt() % 12) + 1
            val sign = zodiacSigns.first { it.id == signId }
            val deg = b.siderealLongitudeDeg % 30.0
            val houseFromMoon = ((signId - natalMoonSignId + 12) % 12) + 1
            val meta = planetMetadata(b.id)
            val impact = when (b.id) {
                "jupiter" -> if (houseFromMoon in listOf(2, 5, 7, 9, 11)) "Favorable expansion in House $houseFromMoon from Moon." else "Reflective wisdom & steady restructuring in House $houseFromMoon from Moon."
                "saturn" -> if (houseFromMoon in listOf(3, 6, 11)) "Disciplined long-term gains in House $houseFromMoon from Moon." else "Patience, endurance & karmic refinement in House $houseFromMoon from Moon."
                "rahu", "ketu" -> "Karmic focus & unconventional shifts along House $houseFromMoon from Moon."
                "mars" -> if (houseFromMoon in listOf(3, 6, 11)) "Dynamic courage & decisive action in House $houseFromMoon from Moon." else "Channel energy constructively in House $houseFromMoon from Moon."
                else -> "Solar vitality activating House $houseFromMoon from Moon."
            }
            TransitInfo(
                planetName = meta.first,
                hindiName = meta.second,
                signName = "${sign.sanskritName} (${sign.englishName})",
                degree = deg,
                isRetrograde = b.isRetrograde,
                houseFromMoon = houseFromMoon,
                impactSummary = impact
            )
        }
    }

    // Hindu Festivals
    val upcomingFestivals = listOf(
        FestivalItem("Diwali (Deepawali)", "दीपावली", "Kartik Amavasya", "Amavasya", "Festival of lights, celebration of Lord Rama's return to Ayodhya and Goddess Lakshmi worship."),
        FestivalItem("Maha Shivratri", "महाशिवरात्रि", "Phalguna Krishna Chaturdashi", "Chaturdashi", "The great night of Shiva celebrating the cosmic dance of creation and preservation."),
        FestivalItem("Holi", "होली", "Phalguna Purnima", "Purnima", "Festival of colors signifying victory of good over evil (Prahlada) and arrival of spring."),
        FestivalItem("Navratri & Dussehra", "नवरात्रि एवं दशहरा", "Ashwin Shukla Pratipada", "Navami-Dashami", "Nine sacred nights worshipping Goddess Durga followed by Vijayadashami."),
        FestivalItem("Krishna Janmashtami", "श्री कृष्ण जन्माष्टमी", "Bhadrapada Krishna Ashtami", "Ashtami", "Celebration of the birth of Lord Krishna in Rohini Nakshatra."),
        FestivalItem("Karwa Chauth", "करवा चौथ", "Kartik Krishna Chaturthi", "Chaturthi", "Traditional fasting for marital harmony, health, and longevity of the spouse."),
        FestivalItem("Ganesh Chaturthi", "गणेश चतुर्थी", "Bhadrapada Shukla Chaturthi", "Chaturthi", "Arrival of Lord Ganesha from Kailash Parvat with great devotion and Modaks.")
    )

    // Auspicious Muhurats
    val auspiciousMuhurats = listOf(
        MuhuratItem("Vivah Muhurat (Wedding)", "विवाह शुभ मुहूर्त", "Marriage", "Auspicious Date & Time", "07:15 PM - 02:30 AM", "Rohini / Uttara Phalguni", "Shukla Saptami", "Highly Auspicious"),
        MuhuratItem("Griha Pravesh (Housewarming)", "गृह प्रवेश मुहूर्त", "Griha Pravesh", "Auspicious Date & Time", "06:30 AM - 10:15 AM", "Pushya / Anuradha", "Shukla Dashami", "Highly Auspicious"),
        MuhuratItem("Vehicle Purchase (Vahan)", "वाहन क्रय मुहूर्त", "Vehicle", "Auspicious Date & Time", "02:00 PM - 05:45 PM", "Swati / Shravana", "Ekadashi", "Good"),
        MuhuratItem("Property & Land Registry", "भूमि एवं संपत्ति क्रय", "Property", "Auspicious Date & Time", "11:20 AM - 01:10 PM", "Hasta / Chitra", "Trayodashi", "Good"),
        MuhuratItem("New Business Opening", "व्यापार एवं प्रतिष्ठान शुभारंभ", "Business", "Auspicious Date & Time", "09:45 AM - 12:15 PM", "Ashwini / Pushya", "Panchami", "Highly Auspicious")
    )

    fun getHoroscopeGuidance(rashiSign: String, period: String): HoroscopeGuidance {
        return HoroscopeGuidance(
            period = period,
            sign = rashiSign,
            general = "Favorable planetary transits bring intellectual clarity and cosmic support. The alignment of Jupiter encourages spiritual discipline and auspicious undertakings.",
            career = "Strong momentum in professional ventures. Colleagues will seek your expertise. A favorable time for leadership negotiations.",
            love = "Warm and affectionate communication strengthens relationship bonds. Sincere dialogue resolves past misunderstandings.",
            health = "Maintain sattvic nutrition and mindful hydration. Gentle morning pranayama will balance bodily doshas.",
            luckyNumber = (rashiSign.hashCode().absoluteValue % 9) + 1,
            luckyColor = listOf("Golden Yellow", "Royal Blue", "Saffron Crimson", "Emerald Green")[(rashiSign.hashCode().absoluteValue % 4)],
            gemstoneRemedy = "Yellow Sapphire (Pukhraj) or Pearl (Moti) worn after purification.",
            mantra = "Om Namah Shivaya • ॐ नमः शिवाय (108 repetitions)"
        )
    }

    fun formatDailyHoroscopeReading(kundli: KundliChartData, language: String = "en"): String {
        val guidance = getHoroscopeGuidance(kundli.rashiSignName, "Today")
        val person = kundli.personName.ifBlank { "Seeker" }

        return if (language == "hi") {
            """
            🌟 $person के लिए आज का व्यक्तिगत वैदिक राशिफल (${kundli.rashiSignName})
            लग्न: ${kundli.lagnaSignName} • नक्षत्र: ${kundli.nakshatra} (चरण ${kundli.nakshatraPada}) • वर्तमान महादशा: ${kundli.currentMahadasha}

            🌌 आज का गोचर एवं ग्रह प्रभाव:
            ${guidance.general}

            💼 करियर एवं आर्थिक स्थिति:
            ${guidance.career}

            ❤️ प्रेम, संबंध एवं पारिवारिक सुख:
            ${guidance.love}

            🌿 स्वास्थ्य एवं जीवन ऊर्जा:
            ${guidance.health}

            ✨ आज के शुभ संकेत एवं अचूक वैदिक उपाय:
            • शुभ अंक: ${guidance.luckyNumber}
            • शुभ रंग: ${guidance.luckyColor}
            • अनुकूल रत्न परामर्श: ${guidance.gemstoneRemedy}
            • दैनिक कल्याणकारी मंत्र: ${guidance.mantra}
            """.trimIndent()
        } else {
            """
            🌟 Personalized Daily Vedic Horoscope for $person (${kundli.rashiSignName})
            Ascendant: ${kundli.lagnaSignName} • Nakshatra: ${kundli.nakshatra} (Pada ${kundli.nakshatraPada}) • Mahadasha: ${kundli.currentMahadasha}

            🌌 Cosmic Weather & Planetary Transits:
            ${guidance.general}

            💼 Career & Financial Trajectory:
            ${guidance.career}

            ❤️ Love, Relationships & Harmony:
            ${guidance.love}

            🌿 Health, Vitality & Wellness:
            ${guidance.health}

            ✨ Daily Auspicious Alignments & Vedic Remedies:
            • Lucky Number: ${guidance.luckyNumber}
            • Lucky Color: ${guidance.luckyColor}
            • Recommended Gemstone: ${guidance.gemstoneRemedy}
            • Auspicious Mantra: ${guidance.mantra}
            """.trimIndent()
        }
    }

    fun generateVedicGuidance(
        userMessage: String,
        kundli: KundliChartData?,
        language: String = "en"
    ): String {
        val msg = userMessage.lowercase()
        val isHi = language == "hi"
        val person = kundli?.personName?.ifBlank { if (isHi) "जातक" else "Seeker" } ?: (if (isHi) "जातक" else "Seeker")
        val lagna = kundli?.lagnaSignName ?: (if (isHi) "मेष लग्न" else "Mesha Lagna")
        val rashi = kundli?.rashiSignName ?: (if (isHi) "वृषभ राशि" else "Vrishabha Rashi")
        val nakshatra = kundli?.nakshatra ?: "Rohini"
        val dasha = kundli?.currentMahadasha ?: "Jupiter"
        val antardasha = kundli?.currentAntardasha ?: "Venus"
        val manglik = kundli?.manglikStatus ?: "Non-Manglik"

        val house7 = kundli?.houses?.firstOrNull { it.number == 7 }
        val house10 = kundli?.houses?.firstOrNull { it.number == 10 }
        val house2 = kundli?.houses?.firstOrNull { it.number == 2 }
        val house11 = kundli?.houses?.firstOrNull { it.number == 11 }
        val house6 = kundli?.houses?.firstOrNull { it.number == 6 }

        return when {
            msg.contains("marriage") || msg.contains("spouse") || msg.contains("soulmate") || msg.contains("vivah") || msg.contains("विवाह") || msg.contains("शादी") -> {
                if (isHi) {
                    """
                    नमस्ते $person! आपके जन्म चक्र के अनुसार 7वें भाव (कलत्र एवं विवाह भाव) का विश्लेषण:

                    💍 वैवाहिक एवं संबंध योग:
                    • 7वां भाव राशि: ${house7?.signName ?: "तुला"} (भाव स्वामी: ${house7?.lord ?: "शुक्र"})
                    • भाव में स्थित ग्रह: ${house7?.planets?.joinToString(", ")?.ifEmpty { "सौम्य शुभ दृष्टि" } ?: "शुभ दृष्टि"}
                    • मांगलिक स्थिति: $manglik
                    • वर्तमान महादशा: $dasha एवं अंतर्दशा: $antardasha

                    🔮 फलित विश्लेषण:
                    सप्तमेश की अनुकूल स्थिति एवं बृहस्पति की शुभ दृष्टि एक सुसंस्कृत, बौद्धिक और समर्पित जीवनसाथी का संकेत देती है। वर्तमान $dasha महादशा संबंध को परिपक्वता और स्थायित्व प्रदान कर रही है।

                    🕉️ सरल वैदिक उपाय:
                    1. शुक्रवार को मां महालक्ष्मी अथवा गौरी-शंकर का पूजन करें।
                    2. ॐ शुं शुक्राय नमः का 108 बार जप करें।
                    3. किसी कन्या अथवा मंदिर में सफेद मिष्ठान का दान करें।
                    """.trimIndent()
                } else {
                    """
                    Namaste $person! Here is your Vedic marital & relationship analysis for the 7th House (Yuvati Bhava):

                    💍 Marriage & Soulmate Alignment:
                    • 7th House Sign: ${house7?.signName ?: "Tula (Libra)"} (Lord: ${house7?.lord ?: "Venus (Shukra)"})
                    • Occupying / Aspecting Planets: ${house7?.planets?.joinToString(", ")?.ifEmpty { "Auspicious benefic aspect" } ?: "Benefic aspect"}
                    • Manglik Status: $manglik
                    • Current Planetary Period: $dasha Mahadasha • $antardasha Antardasha

                    🔮 Interpretive Insight:
                    The lord of your 7th house and Venus indicate an empathetic, intellectually compatible partner who values harmony. Your current $dasha period activates positive relationship growth.

                    🕉️ Auspicious Vedic Remedies:
                    1. Chant 'Om Shukraya Namaha' on Fridays (108 repetitions).
                    2. Offer white sweets or milk to a sacred shrine on Fridays.
                    3. Honor Gauri-Shankar blessings for mutual understanding and enduring peace.
                    """.trimIndent()
                }
            }

            msg.contains("career") || msg.contains("job") || msg.contains("work") || msg.contains("promotion") || msg.contains("business") || msg.contains("नौकरी") || msg.contains("व्यापार") || msg.contains("करियर") -> {
                if (isHi) {
                    """
                    नमस्ते $person! आपके जन्म चक्र के 10वें भाव (कर्म एवं प्रतिष्ठा भाव) का विश्लेषण:

                    💼 आजीविका एवं कर्म योग:
                    • 10वां भाव राशि: ${house10?.signName ?: "मकर"} (दशमेश: ${house10?.lord ?: "शनि"})
                    • कर्म भाव में स्थित ग्रह: ${house10?.planets?.joinToString(", ")?.ifEmpty { "कर्मेश का स्वतंत्र प्रभाव" } ?: "शुभ ग्रह स्थिति"}
                    • वर्तमान महादशा: $dasha ($antardasha अंतर्दशा)

                    🔮 फलित विश्लेषण:
                    दशम भाव आपके व्यावसायिक प्रभाव और सामाजिक प्रतिष्ठा का केंद्र है। $dasha की वर्तमान दशा आपके नेतृत्व कौशल और दीर्घकालिक परियोजनाओं में सफलता का योग बना रही है। किसी भी निर्णय में निष्ठा और धैर्य रखें।

                    🕉️ सरल वैदिक उपाय:
                    1. नित्य प्रातः उगते सूर्य को तांबे के लोटे से अर्घ्य दें (गायत्री मंत्र सहित)।
                    2. शनिवार को जरूरतमंदों को तिल अथवा भोजन का दान करें।
                    3. 'ॐ ह्रीं सूर्याय नमः' का नियमित जप करें।
                    """.trimIndent()
                } else {
                    """
                    Namaste $person! Here is your Vedic career & profession analysis for the 10th House (Karma Bhava):

                    💼 Career & Professional Trajectory:
                    • 10th House Sign: ${house10?.signName ?: "Makara (Capricorn)"} (Lord: ${house10?.lord ?: "Saturn (Shani)"})
                    • Active Planets in 10th House: ${house10?.planets?.joinToString(", ")?.ifEmpty { "Direct unhindered lord aspect" } ?: "Planetary presence"}
                    • Operating Period: $dasha Mahadasha with $antardasha Antardasha

                    🔮 Astrological Guidance:
                    The 10th lord and your current $dasha transit indicate significant professional expansion. You will earn respect through diligence and strategic execution. Negotiations and career advancements are strongly supported.

                    🕉️ Auspicious Vedic Remedies:
                    1. Offer water (Arghya) to the rising Sun daily in a copper vessel with the Gayatri Mantra.
                    2. Chant 'Om Suryaya Namaha' or Aditya Hridaya Stotram on Sundays.
                    3. Feed birds or donate grains to encourage sustained career progression.
                    """.trimIndent()
                }
            }

            msg.contains("wealth") || msg.contains("finance") || msg.contains("money") || msg.contains("gain") || msg.contains("धन") || msg.contains("पैसा") || msg.contains("संपत्ति") -> {
                if (isHi) {
                    """
                    नमस्ते $person! आपके जन्म चक्र के द्वितीय (धन) एवं एकादश (लाभ) भाव का विश्लेषण:

                    💰 धन एवं लाभ योग:
                    • धन भाव (2nd House): राशि ${house2?.signName ?: "वृषभ"}, स्वामी: ${house2?.lord ?: "शुक्र"}
                    • लाभ भाव (11th House): राशि ${house11?.signName ?: "कुंभ"}, स्वामी: ${house11?.lord ?: "शनि"}
                    • महादशा प्रभाव: $dasha महादशा काल

                    🔮 फलित विश्लेषण:
                    द्वितीयेश और एकादशेश का संबंध धन योग का सृजन करता है। आपकी कुंडली में संचित धन और नियमित आय के स्रोत मजबूत हैं। अनावश्यक जोखिम भरे सट्टेबाज़ी से बचें और व्यवस्थित निवेश करें।

                    🕉️ सरल वैदिक उपाय:
                    1. शुक्रवार को श्री सूक्तम अथवा कनकधारा स्तोत्र का पाठ करें।
                    2. घर के मुख्य द्वार पर दीपक प्रज्वलित करें और स्वच्छता का ध्यान रखें।
                    3. पक्षियों को हरी मूंग अथवा बाजरा खिलाएं।
                    """.trimIndent()
                } else {
                    """
                    Namaste $person! Here is the Vedic financial analysis of your 2nd House (Dhana Bhava) and 11th House (Labha Bhava):

                    💰 Wealth, Assets & Financial Growth:
                    • 2nd House (Accumulated Wealth): Sign ${house2?.signName ?: "Taurus"}, Lord: ${house2?.lord ?: "Venus"}
                    • 11th House (Income & Gains): Sign ${house11?.signName ?: "Aquarius"}, Lord: ${house11?.lord ?: "Saturn"}
                    • Current Operating Planetary Influence: $dasha Mahadasha

                    🔮 Astrological Insights:
                    The relationship between your 2nd and 11th houses establishes a protective Dhana Yoga. Prudent savings and structured financial planning will yield compound prosperity during this $dasha period.

                    🕉️ Auspicious Vedic Remedies:
                    1. Recite Sri Suktam or Kanakadhara Stotram on Fridays.
                    2. Maintain cleanliness at the north-east (Ishanya) corner of your living space.
                    3. Donate green lentils (Moong dal) or feed cows on Wednesdays.
                    """.trimIndent()
                }
            }

            msg.contains("dasha") || msg.contains("remedy") || msg.contains("remedies") || msg.contains("दशा") || msg.contains("उपाय") -> {
                if (isHi) {
                    """
                    नमस्ते $person! आपकी वर्तमान विंशोत्तरी दशा एवं वैदिक उपचार:

                    🧘 महादशा एवं अंतर्दशा का प्रभाव:
                    • वर्तमान महादशा: $dasha स्वामी
                    • वर्तमान अंतर्दशा: $antardasha
                    • लग्न: $lagna • चंद्र राशि: $rashi ($nakshatra नक्षत्र)

                    🔮 दशा फलित मार्गदर्शन:
                    $dasha महादशा आपके जीवन में नए आध्यात्मिक एवं व्यावहारिक अनुभवों का संचार कर रही है। जब अंतर्दशा में $antardasha का संयोग बनता है, तो संतुलन और मानसिक एकाग्रता सर्वाधिक फलदायी होती है।

                    🕉️ प्रभावी वैदिक शांति उपाय:
                    1. $dasha महादशा मंत्र: ॐ नमो भगवते वासुदेवाय (108 बार)।
                    2. नवग्रह शांति हेतु प्रत्येक पूर्णिमा अथवा एकादशी को सात्विक आहार ग्रहण करें।
                    3. माता-पिता एवं गुरुजनों का आशीर्वाद लें, इससे बृहस्पति एवं सूर्य की शुभता में वृद्धि होती है।
                    """.trimIndent()
                } else {
                    """
                    Namaste $person! Here is the detailed breakdown of your active Vimshottari Dasha and customized Vedic remedies:

                    🧘 Active Planetary Period:
                    • Current Mahadasha: $dasha
                    • Current Antardasha: $antardasha
                    • Ascendant (Lagna): $lagna • Moon Sign (Rashi): $rashi ($nakshatra Nakshatra)

                    🔮 Interpretive Transit Impact:
                    Your active $dasha Mahadasha marks a pivotal developmental epoch. The sub-influence of $antardasha brings dynamic mental clarity and opportunities to establish long-term foundations.

                    🕉️ Harmonizing Vedic Remedies:
                    1. Chant the planetary mantra for $dasha: 'Om Namo Bhagavate Vasudevaya' (108 repetitions).
                    2. Observe a mindful, sattvic routine on Thursdays and Mondays.
                    3. Honor your elders and spiritual mentors to fortify the benevolence of Jupiter and the Sun.
                    """.trimIndent()
                }
            }

            msg.contains("gemstone") || msg.contains("ratna") || msg.contains("stone") || msg.contains("रत्न") -> {
                if (isHi) {
                    """
                    नमस्ते $person! आपके लग्न एवं राशि के अनुसार रत्न परामर्श:

                    🧿 शुभ रत्न विश्लेषण:
                    • आपका लग्न: $lagna
                    • चंद्र राशि: $rashi ($nakshatra नक्षत्र)
                    • लग्न स्वामी ग्रह: ${kundli?.planets?.firstOrNull()?.dignity ?: "शुभ"}

                    🔮 शास्त्रीय वैदिक नियम:
                    वैदिक ज्योतिष के अनुसार केवल त्रिकोण भावों (1, 5, 9) के स्वामियों का रत्न धारण करना पूर्णतः निरापद और शुभप्रद होता है। 6, 8, 12 भावों के स्वामियों का रत्न कभी नहीं पहनना चाहिए।

                    💎 अनुशंसित रत्न:
                    • पीला पुखराज (Yellow Sapphire) अथवा मोती (Natural Pearl) आपके लिए अत्यंत शांतिदायक एवं भाग्यवर्धक सिद्ध होगा।
                    • इसे चांदी अथवा स्वर्ण धातु में, विधिपूर्वक गंगाजल व कच्चे दूध से शुद्ध करके, शुभ मुहूर्त में धारण करें।
                    """.trimIndent()
                } else {
                    """
                    Namaste $person! Here is your personalized Vedic Gemstone (Ratna) consultation:

                    🧿 Astrological Basis:
                    • Ascendant (Lagna): $lagna
                    • Moon Sign (Rashi): $rashi ($nakshatra Nakshatra)
                    • Functional Benefic: Lagnesha & Trikona Lords

                    🔮 Parashari Principle:
                    According to classical Vedic Jyotish, only gemstones governing the auspicious Trikona houses (1st, 5th, and 9th) should be worn. Never wear stones belonging to lords of the 6th, 8th, or 12th Dusthana houses.

                    💎 Auspicious Recommendation:
                    • Yellow Sapphire (Pukhraj) or Natural Pearl (Moti) is exceptionally beneficial for your chart, amplifying wisdom, intuition, and peace of mind.
                    • Wear in silver or gold on an auspicious weekday morning after traditional cleansing with milk and holy water.
                    """.trimIndent()
                }
            }

            msg.contains("health") || msg.contains("disease") || msg.contains("energy") || msg.contains("स्वास्थ्य") || msg.contains("रोग") -> {
                if (isHi) {
                    """
                    नमस्ते $person! आपके 6वें भाव (रोग एवं स्वास्थ्य) का वैदिक विश्लेषण:

                    🌿 स्वास्थ्य एवं जीवनी शक्ति:
                    • 6वां भाव राशि: ${house6?.signName ?: "कन्या"} (स्वामी: ${house6?.lord ?: "बुध"})
                    • लग्न शक्ति: $lagna
                    • वर्तमान महादशा: $dasha काल

                    🔮 आरोग्य मार्गदर्शन:
                    कुंडली में लग्न की स्थिति मजबूत है जो प्राकृतिक रोग प्रतिरोधक क्षमता (Immunity) दर्शाती है। बदलते मौसम में वात एवं पित्त संतुलन का ध्यान रखें। योग एवं प्राणायाम से स्वास्थ्य उत्तम रहेगा।

                    🕉️ सरल स्वास्थ्य उपाय:
                    1. भगवान महामृत्युंजय के मंत्र का स्मरण करें: ॐ त्र्यम्बकं यजामहे...
                    2. तांबे के बर्तन में रखा जल प्रातःकाल ग्रहण करें।
                    3. नित्य 15 मिनट अनुलोम-विलोम प्राणायाम करें।
                    """.trimIndent()
                } else {
                    """
                    Namaste $person! Here is the Vedic health & vitality analysis for your 6th House (Roga & Shatru Bhava):

                    🌿 Vitality & Wellness Overview:
                    • 6th House Sign: ${house6?.signName ?: "Kanya (Virgo)"} (Lord: ${house6?.lord ?: "Mercury"})
                    • Lagna Vitality: $lagna
                    • Current Period: $dasha Mahadasha

                    🔮 Health Insights:
                    Your Lagna and Sun placement reflect resilient vitality and natural immunity. Balancing bodily doshas through mindful hydration, seasonal diet, and regular morning movement will sustain high energy levels.

                    🕉️ Holistic Vedic Remedies:
                    1. Recite the Maha Mrityunjaya Mantra for protection and holistic wellness.
                    2. Drink water stored in a copper vessel in the morning.
                    3. Practice daily pranayama (breathwork) to nourish mind and body.
                    """.trimIndent()
                }
            }

            else -> {
                if (isHi) {
                    """
                    प्रणाम $person! मैं देवी प्रिया, आपकी वैदिक AI ज्योतिषी।

                    ✨ आपके जन्म चक्र के मुख्य बिंदु:
                    • लग्न: $lagna
                    • चंद्र राशि: $rashi ($nakshatra नक्षत्र, चरण ${kundli?.nakshatraPada ?: 1})
                    • सक्रिय महादशा: $dasha ($antardasha अंतर्दशा)
                    • मांगलिक स्थिति: $manglik

                    🔮 आपके प्रश्न ($userMessage) पर वैदिक मार्गदर्शन:
                    आपकी जन्म कुंडली में ग्रहों की अनुकूल स्थिति आपके कर्म और एकाग्रता को बल दे रही है। इस समय $dasha की ऊर्जा आपको अपने लक्ष्यों के प्रति गंभीर और जागरूक बना रही है। धैर्य और धर्मपरायणता से किए गए कार्य दीर्घकालिक फल देंगे।

                    🕉️ आज का सरल मंत्र:
                    ॐ नमः शिवाय (108 बार जप) — यह मन को शांति और जीवन को दिशा प्रदान करता है।
                    """.trimIndent()
                } else {
                    """
                    Pranam $person! I am Devi Priya, your Vedic AI Astrologer.

                    ✨ Key Highlights of Your Chart:
                    • Ascendant (Lagna): $lagna
                    • Moon Sign (Rashi): $rashi ($nakshatra Nakshatra, Pada ${kundli?.nakshatraPada ?: 1})
                    • Current Dasha: $dasha Mahadasha ($antardasha Antardasha)
                    • Manglik Alignment: $manglik

                    🔮 Astrological Guidance for your query:
                    In your Vedic birth chart, the alignment of planetary energies supports mindful effort and righteous karma (Dharma). Under the influence of $dasha, perseverance and clarity will unlock favorable opportunities across your endeavors.

                    🕉️ Auspicious Affirmation & Mantra:
                    Recite 'Om Namah Shivaya' (108 times) for inner tranquility, discernment, and planetary grace.
                    """.trimIndent()
                }
            }
        }
    }
}
