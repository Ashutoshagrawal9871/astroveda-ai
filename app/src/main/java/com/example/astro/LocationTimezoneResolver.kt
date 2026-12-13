package com.example.astro

import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.TimeZone

/**
 * Curated geographical location with IANA timezone ID for astronomical calculations.
 */
data class CityLocation(
    val city: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
) {
    val displayName: String
        get() = listOf(city, region, country).filter { it.isNotBlank() }.joinToString(", ")
}

/**
 * Validated UTC instant and timezone metadata converted from local birth/event inputs.
 */
data class ResolvedBirthInstant(
    val utcYear: Int,
    val utcMonth: Int, // 1..12
    val utcDay: Int,   // 1..31
    val utcHour: Int,
    val utcMinute: Int,
    val utcSecond: Int,
    val utcMillis: Long,
    val timeZoneId: String,
    val offsetHours: Double,
    val isDstActive: Boolean,
    val isHistoricalLmtNote: String? = null
)

sealed interface DateTimeLocationResult {
    data class Success(
        val instant: ResolvedBirthInstant,
        val latitude: Double,
        val longitude: Double,
        val resolvedPlaceName: String
    ) : DateTimeLocationResult

    data class Error(
        val field: String, // "date", "time", "location", "timezone"
        val message: String
    ) : DateTimeLocationResult
}

/**
 * Deterministic resolver for geographical coordinates, historical IANA timezones,
 * Daylight Saving Time (DST), and UTC instant conversion.
 */
object LocationTimezoneResolver {

    const val MIN_SUPPORTED_YEAR = 1800
    const val MAX_SUPPORTED_YEAR = 2150

    val knownCities: List<CityLocation> = listOf(
        // Major Indian Cities
        CityLocation("New Delhi", "Delhi", "India", 28.6139, 77.2090, "Asia/Kolkata"),
        CityLocation("Delhi", "Delhi", "India", 28.7041, 77.1025, "Asia/Kolkata"),
        CityLocation("Mumbai", "Maharashtra", "India", 19.0760, 72.8777, "Asia/Kolkata"),
        CityLocation("Bengaluru", "Karnataka", "India", 12.9716, 77.5946, "Asia/Kolkata"),
        CityLocation("Bangalore", "Karnataka", "India", 12.9716, 77.5946, "Asia/Kolkata"),
        CityLocation("Chennai", "Tamil Nadu", "India", 13.0827, 80.2707, "Asia/Kolkata"),
        CityLocation("Kolkata", "West Bengal", "India", 22.5726, 88.3639, "Asia/Kolkata"),
        CityLocation("Hyderabad", "Telangana", "India", 17.3850, 78.4867, "Asia/Kolkata"),
        CityLocation("Pune", "Maharashtra", "India", 18.5204, 73.8567, "Asia/Kolkata"),
        CityLocation("Ahmedabad", "Gujarat", "India", 23.0225, 72.5714, "Asia/Kolkata"),
        CityLocation("Jaipur", "Rajasthan", "India", 26.9124, 75.7873, "Asia/Kolkata"),
        CityLocation("Lucknow", "Uttar Pradesh", "India", 26.8467, 80.9462, "Asia/Kolkata"),
        CityLocation("Varanasi", "Uttar Pradesh", "India", 25.3176, 82.9739, "Asia/Kolkata"),
        CityLocation("Prayagraj", "Uttar Pradesh", "India", 25.4358, 81.8464, "Asia/Kolkata"),
        CityLocation("Allahabad", "Uttar Pradesh", "India", 25.4358, 81.8464, "Asia/Kolkata"),
        CityLocation("Patna", "Bihar", "India", 25.5941, 85.1376, "Asia/Kolkata"),
        CityLocation("Bhopal", "Madhya Pradesh", "India", 23.2599, 77.4126, "Asia/Kolkata"),
        CityLocation("Indore", "Madhya Pradesh", "India", 22.7196, 75.8577, "Asia/Kolkata"),
        CityLocation("Ujjain", "Madhya Pradesh", "India", 23.1765, 75.7885, "Asia/Kolkata"),
        CityLocation("Chandigarh", "Chandigarh", "India", 30.7333, 76.7794, "Asia/Kolkata"),
        CityLocation("Surat", "Gujarat", "India", 21.1702, 72.8311, "Asia/Kolkata"),
        CityLocation("Porbandar", "Gujarat", "India", 21.6417, 69.6293, "Asia/Kolkata"),
        CityLocation("Nagpur", "Maharashtra", "India", 21.1458, 79.0882, "Asia/Kolkata"),
        CityLocation("Kanpur", "Uttar Pradesh", "India", 26.4499, 80.3319, "Asia/Kolkata"),
        CityLocation("Agra", "Uttar Pradesh", "India", 27.1767, 78.0081, "Asia/Kolkata"),
        CityLocation("Amritsar", "Punjab", "India", 31.6340, 74.8723, "Asia/Kolkata"),
        CityLocation("Haridwar", "Uttarakhand", "India", 29.9457, 78.1642, "Asia/Kolkata"),
        CityLocation("Rishikesh", "Uttarakhand", "India", 30.0869, 78.2676, "Asia/Kolkata"),
        CityLocation("Dehradun", "Uttarakhand", "India", 30.3165, 78.0322, "Asia/Kolkata"),
        CityLocation("Bhubaneswar", "Odisha", "India", 20.2961, 85.8245, "Asia/Kolkata"),
        CityLocation("Guwahati", "Assam", "India", 26.1445, 91.7362, "Asia/Kolkata"),
        CityLocation("Kochi", "Kerala", "India", 9.9312, 76.2673, "Asia/Kolkata"),
        CityLocation("Thiruvananthapuram", "Kerala", "India", 8.5241, 76.9366, "Asia/Kolkata"),
        CityLocation("Coimbatore", "Tamil Nadu", "India", 11.0168, 76.9558, "Asia/Kolkata"),
        CityLocation("Madurai", "Tamil Nadu", "India", 9.9252, 78.1198, "Asia/Kolkata"),
        CityLocation("Visakhapatnam", "Andhra Pradesh", "India", 17.6868, 83.2185, "Asia/Kolkata"),
        CityLocation("Ranchi", "Jharkhand", "India", 23.3441, 85.3096, "Asia/Kolkata"),
        CityLocation("Raipur", "Chhattisgarh", "India", 21.2514, 81.6296, "Asia/Kolkata"),
        CityLocation("Srinagar", "Jammu & Kashmir", "India", 34.0837, 74.7973, "Asia/Kolkata"),
        CityLocation("Jammu", "Jammu & Kashmir", "India", 32.7266, 74.8570, "Asia/Kolkata"),
        CityLocation("Shimla", "Himachal Pradesh", "India", 31.1048, 77.1734, "Asia/Kolkata"),
        CityLocation("Noida", "Uttar Pradesh", "India", 28.5355, 77.3910, "Asia/Kolkata"),
        CityLocation("Gurugram", "Haryana", "India", 28.4595, 77.0266, "Asia/Kolkata"),
        CityLocation("Gurgaon", "Haryana", "India", 28.4595, 77.0266, "Asia/Kolkata"),
        CityLocation("Vadodara", "Gujarat", "India", 22.3072, 73.1812, "Asia/Kolkata"),
        CityLocation("Rajkot", "Gujarat", "India", 22.3039, 70.8022, "Asia/Kolkata"),
        CityLocation("Jodhpur", "Rajasthan", "India", 26.2389, 73.0243, "Asia/Kolkata"),
        CityLocation("Udaipur", "Rajasthan", "India", 24.5854, 73.7125, "Asia/Kolkata"),
        CityLocation("Mysuru", "Karnataka", "India", 12.2958, 76.6394, "Asia/Kolkata"),
        CityLocation("Nashik", "Maharashtra", "India", 19.9975, 73.7898, "Asia/Kolkata"),
        CityLocation("Ayodhya", "Uttar Pradesh", "India", 26.7922, 82.1998, "Asia/Kolkata"),
        CityLocation("Mathura", "Uttar Pradesh", "India", 27.4924, 77.6737, "Asia/Kolkata"),

        // South Asia & International Diaspora Cities
        CityLocation("Kathmandu", "", "Nepal", 27.7172, 85.3240, "Asia/Kathmandu"),
        CityLocation("Dhaka", "", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        CityLocation("Colombo", "", "Sri Lanka", 6.9271, 79.8612, "Asia/Colombo"),
        CityLocation("Karachi", "Sindh", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("Lahore", "Punjab", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        CityLocation("London", "", "United Kingdom", 51.5074, -0.1278, "Europe/London"),
        CityLocation("Greenwich", "", "United Kingdom", 51.4826, 0.0, "Europe/London"),
        CityLocation("New York", "NY", "USA", 40.7128, -74.0060, "America/New_York"),
        CityLocation("Chicago", "IL", "USA", 41.8781, -87.6298, "America/Chicago"),
        CityLocation("San Francisco", "CA", "USA", 37.7749, -122.4194, "America/Los_Angeles"),
        CityLocation("Los Angeles", "CA", "USA", 34.0522, -118.2437, "America/Los_Angeles"),
        CityLocation("Houston", "TX", "USA", 29.7604, -95.3698, "America/Chicago"),
        CityLocation("Toronto", "ON", "Canada", 43.6532, -79.3832, "America/Toronto"),
        CityLocation("Vancouver", "BC", "Canada", 49.2827, -123.1207, "America/Vancouver"),
        CityLocation("Dubai", "", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("Singapore", "", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        CityLocation("Sydney", "NSW", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        CityLocation("Melbourne", "VIC", "Australia", -37.8136, 144.9631, "Australia/Melbourne"),
        CityLocation("Tokyo", "", "Japan", 35.6762, 139.6503, "Asia/Tokyo"),
        CityLocation("Berlin", "", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        CityLocation("Paris", "", "France", 48.8566, 2.3522, "Europe/Paris")
    )

    private val availableZoneIds: Set<String> by lazy { TimeZone.getAvailableIDs().toSet() }

    /**
     * Resolves a city/place string against known cities.
     * Supports partial inputs such as "Jaipur", "Jaipur, Rajasthan", or "London, UK".
     */
    fun findCity(placeQuery: String): CityLocation? {
        val cleaned = placeQuery.trim().lowercase()
        if (cleaned.isBlank()) return null

        val primaryToken = cleaned.split(",").firstOrNull()?.trim().orEmpty()
        return knownCities.firstOrNull { c ->
            c.city.equals(cleaned, ignoreCase = true) ||
                c.displayName.equals(cleaned, ignoreCase = true) ||
                (primaryToken.isNotBlank() && c.city.equals(primaryToken, ignoreCase = true))
        } ?: knownCities.firstOrNull { c ->
            cleaned.contains(c.city.lowercase())
        }
    }

    fun isValidTimeZoneId(zoneId: String): Boolean {
        val trimmed = zoneId.trim()
        if (trimmed.isBlank()) return false
        return trimmed in availableZoneIds || trimmed.equals("UTC", ignoreCase = true) || trimmed.equals("GMT", ignoreCase = true)
    }

    /**
     * Validates date (`YYYY-MM-DD`), time (`HH:mm`), location, and timezone, converting them
     * accurately to a UTC instant while handling DST and historical timezone rules.
     */
    fun resolveDateTimeAndLocation(
        birthDate: String,
        birthTime: String,
        place: String,
        explicitTimeZoneId: String? = null,
        explicitLat: Double? = null,
        explicitLng: Double? = null,
        dstOverride: Boolean? = null,
        useStrictCityLookup: Boolean = false
    ): DateTimeLocationResult {
        val dateTrim = birthDate.trim()
        val dateMatch = Regex("^(\\d{4})-(\\d{2})-(\\d{2})$").matchEntire(dateTrim)
            ?: return DateTimeLocationResult.Error("date", "Please enter a valid date in YYYY-MM-DD format.")

        val year = dateMatch.groupValues[1].toInt()
        val month = dateMatch.groupValues[2].toInt()
        val day = dateMatch.groupValues[3].toInt()

        if (year !in MIN_SUPPORTED_YEAR..MAX_SUPPORTED_YEAR) {
            return DateTimeLocationResult.Error(
                "date",
                "Astronomical calculations support dates between $MIN_SUPPORTED_YEAR and $MAX_SUPPORTED_YEAR."
            )
        }
        if (month !in 1..12 || day !in 1..31) {
            return DateTimeLocationResult.Error("date", "Please enter a valid calendar date.")
        }

        val timeTrim = birthTime.trim()
        val timeMatch = Regex("^(\\d{1,2}):(\\d{2})(?::(\\d{2}))?$").matchEntire(timeTrim)
            ?: return DateTimeLocationResult.Error("time", "Please enter a valid time (e.g., 14:30).")

        val hour = timeMatch.groupValues[1].toInt()
        val minute = timeMatch.groupValues[2].toInt()
        val second = timeMatch.groupValues[3].toIntOrNull() ?: 0
        if (hour !in 0..23 || minute !in 0..59 || second !in 0..59) {
            return DateTimeLocationResult.Error("time", "Birth time hours must be 00-23 and minutes 00-59.")
        }

        // Resolve location & timezone
        val matchedCity = findCity(place)
        if (useStrictCityLookup && matchedCity == null && (explicitLat == null || explicitLng == null)) {
            return DateTimeLocationResult.Error(
                "location",
                "Unknown birth city \"$place\". Please select a supported city or provide coordinates."
            )
        }

        val resolvedLat = explicitLat ?: matchedCity?.latitude ?: 28.6139
        val resolvedLng = explicitLng ?: matchedCity?.longitude ?: 77.2090
        val resolvedPlace = place.trim().ifBlank { matchedCity?.displayName ?: "" }
        if (resolvedPlace.isBlank() && useStrictCityLookup) {
            return DateTimeLocationResult.Error("location", "Please enter a birth city and country.")
        }

        val tzId = explicitTimeZoneId?.trim()?.takeIf { it.isNotBlank() }
            ?: matchedCity?.timeZoneId
            ?: inferTimezoneFromPlaceOrCoords(place, resolvedLng)

        if (!isValidTimeZoneId(tzId)) {
            return DateTimeLocationResult.Error("timezone", "Invalid timezone \"$tzId\".")
        }

        val tz = TimeZone.getTimeZone(tzId)
        val localCal = GregorianCalendar(tz).apply {
            isLenient = false
            clear()
            set(year, month - 1, day, hour, minute, second)
        }

        val utcMillis = try {
            localCal.timeInMillis
        } catch (_: IllegalArgumentException) {
            return DateTimeLocationResult.Error("date", "Calendar date $birthDate does not exist.")
        }

        // Determine historical / DST offset
        var lmtNote: String? = null
        val adjustedUtcMillis: Long
        val effectiveOffsetHours: Double
        val isDst: Boolean

        if (tzId == "Asia/Kolkata" && year < 1906) {
            // Historical Note: IST (+05:30) was standardized on 1 Jan 1906; earlier dates used Local Mean Time (LMT).
            val lmtOffsetMillis = ((resolvedLng / 15.0) * 3600_000.0).toLong()
            val tzOffsetMillis = tz.getOffset(utcMillis).toLong()
            adjustedUtcMillis = utcMillis + (tzOffsetMillis - lmtOffsetMillis)
            effectiveOffsetHours = lmtOffsetMillis / 3600_000.0
            isDst = false
            lmtNote = "Pre-1906 Indian Local Mean Time (LMT ${formatOffset(effectiveOffsetHours)}) applied for longitude ${String.format("%.2f", resolvedLng)}°."
        } else if (dstOverride != null) {
            val stdOffsetMs = tz.rawOffset.toLong()
            val dstSavingsMs = if (dstOverride) tz.dstSavings.toLong() else 0L
            val targetOffsetMs = stdOffsetMs + dstSavingsMs
            val tzOffsetMs = tz.getOffset(utcMillis).toLong()
            adjustedUtcMillis = utcMillis + (tzOffsetMs - targetOffsetMs)
            effectiveOffsetHours = targetOffsetMs / 3600_000.0
            isDst = dstOverride
        } else {
            adjustedUtcMillis = utcMillis
            effectiveOffsetHours = tz.getOffset(adjustedUtcMillis) / 3600_000.0
            isDst = tz.inDaylightTime(Date(adjustedUtcMillis))
        }

        val utcCal = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = adjustedUtcMillis
        }

        return DateTimeLocationResult.Success(
            instant = ResolvedBirthInstant(
                utcYear = utcCal.get(Calendar.YEAR),
                utcMonth = utcCal.get(Calendar.MONTH) + 1,
                utcDay = utcCal.get(Calendar.DAY_OF_MONTH),
                utcHour = utcCal.get(Calendar.HOUR_OF_DAY),
                utcMinute = utcCal.get(Calendar.MINUTE),
                utcSecond = utcCal.get(Calendar.SECOND),
                utcMillis = adjustedUtcMillis,
                timeZoneId = tzId,
                offsetHours = effectiveOffsetHours,
                isDstActive = isDst,
                isHistoricalLmtNote = lmtNote
            ),
            latitude = resolvedLat,
            longitude = resolvedLng,
            resolvedPlaceName = resolvedPlace.ifBlank { matchedCity?.displayName ?: "New Delhi, India" }
        )
    }

    private fun inferTimezoneFromPlaceOrCoords(place: String, lng: Double): String {
        val lower = place.lowercase()
        return when {
            lower.contains("india") -> "Asia/Kolkata"
            lower.contains("nepal") -> "Asia/Kathmandu"
            lower.contains("bangladesh") -> "Asia/Dhaka"
            lower.contains("sri lanka") -> "Asia/Colombo"
            lower.contains("pakistan") -> "Asia/Karachi"
            lower.contains("uk") || lower.contains("united kingdom") || lower.contains("england") -> "Europe/London"
            lower.contains("dubai") || lower.contains("uae") -> "Asia/Dubai"
            lower.contains("singapore") -> "Asia/Singapore"
            lower.contains("sydney") || lower.contains("melbourne") || lower.contains("australia") -> "Australia/Sydney"
            lower.contains("usa") || lower.contains("united states") -> "America/New_York"
            else -> {
                // Default solar timezone from longitude if no city matched
                if (lng in 68.0..97.5) "Asia/Kolkata" else "UTC"
            }
        }
    }

    fun formatOffset(hours: Double): String {
        val sign = if (hours >= 0) "+" else "-"
        val absMinutes = kotlin.math.round(kotlin.math.abs(hours) * 60).toInt()
        val h = absMinutes / 60
        val m = absMinutes % 60
        return String.format("%s%02d:%02d", sign, h, m)
    }
}
