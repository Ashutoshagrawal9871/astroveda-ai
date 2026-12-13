package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astro.*
import com.example.model.CompatibilityResult
import com.example.model.GunaScore
import com.example.model.KundliChartData
import com.example.ui.components.BirthTime12HourPicker
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Kundli Milan (Ashtakoota 36-Guna & Manglik Dosha) Screen.
 * - Requires non-blank Groom and Bride names (inline errors + focus movement)
 * - Supports Exact Birth Details (12-hour time picker, city/timezone/DST, unknown time option)
 *   and Direct Rashi/Nakshatra mode (with explicit accuracy warning)
 * - Clears stale results immediately whenever any input or mode changes
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KundliMatchingScreen(
    onBack: (() -> Unit)? = null,
    onConsultAstrologer: ((CompatibilityResult) -> Unit)? = null,
    onSaveReport: ((title: String, category: String, content: String) -> Unit)? = null,
    isEmbedded: Boolean = false
) {
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()

    // Mode: 0 = Exact Birth Details, 1 = Direct Rashi & Nakshatra
    var inputMode by remember { mutableIntStateOf(0) }

    // Groom / Person 1 State (names start blank — mandatory)
    var boyName by remember { mutableStateOf("") }
    var boyGender by remember { mutableStateOf("Male") }
    var boyBirthDate by remember { mutableStateOf("") }
    var boyBirthTime by remember { mutableStateOf("12:00") }
    var boyTimeUnknown by remember { mutableStateOf(false) }
    var boyBirthPlace by remember { mutableStateOf("") }
    var boyMoonSignId by remember { mutableIntStateOf(1) }
    var boyNakshatraIndex by remember { mutableIntStateOf(0) }

    // Bride / Person 2 State (names start blank — mandatory)
    var girlName by remember { mutableStateOf("") }
    var girlGender by remember { mutableStateOf("Female") }
    var girlBirthDate by remember { mutableStateOf("") }
    var girlBirthTime by remember { mutableStateOf("12:00") }
    var girlTimeUnknown by remember { mutableStateOf(false) }
    var girlBirthPlace by remember { mutableStateOf("") }
    var girlMoonSignId by remember { mutableIntStateOf(2) }
    var girlNakshatraIndex by remember { mutableIntStateOf(3) }

    // Validation & Loading State
    var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isCalculating by remember { mutableStateOf(false) }
    var loadingMessage by remember { mutableStateOf("Calculating planetary positions…") }
    var detailedReport by remember { mutableStateOf<DetailedKundliMilanReport?>(null) }
    var expandedGunaSection by remember { mutableStateOf(true) }
    var expandedManglikSection by remember { mutableStateOf(true) }
    var expandedChartSection by remember { mutableStateOf(false) }
    var expandedExplanationSection by remember { mutableStateOf(false) }
    var expandedGunaIndex by remember { mutableIntStateOf(-1) }
    var reportSaved by remember { mutableStateOf(false) }

    val boyNameFocus = remember { FocusRequester() }
    val girlNameFocus = remember { FocusRequester() }

    fun invalidateResultAndClearError(vararg keys: String) {
        detailedReport = null
        reportSaved = false
        if (keys.isNotEmpty() && fieldErrors.isNotEmpty()) {
            fieldErrors = fieldErrors - keys.toSet()
        }
    }

    fun resetAll() {
        boyName = ""
        boyBirthDate = ""
        boyBirthTime = "12:00"
        boyTimeUnknown = false
        boyBirthPlace = ""
        girlName = ""
        girlBirthDate = ""
        girlBirthTime = "12:00"
        girlTimeUnknown = false
        girlBirthPlace = ""
        fieldErrors = emptyMap()
        detailedReport = null
        reportSaved = false
    }

    fun runKundliMatch(forceApproximateTime: Boolean = false) {
        if (forceApproximateTime) {
            boyTimeUnknown = true
            girlTimeUnknown = true
        }
        focusManager.clearFocus()
        detailedReport = null
        reportSaved = false

        val cleanBoy = boyName.trim()
        val cleanGirl = girlName.trim()
        val quickErrors = mutableMapOf<String, String>()
        if (cleanBoy.isBlank()) quickErrors["boyName"] = "Please enter the groom’s name."
        if (cleanGirl.isBlank()) quickErrors["girlName"] = "Please enter the bride’s name."

        if (quickErrors.isNotEmpty()) {
            fieldErrors = quickErrors
            if (quickErrors.containsKey("boyName")) {
                runCatching { boyNameFocus.requestFocus() }
            } else if (quickErrors.containsKey("girlName")) {
                runCatching { girlNameFocus.requestFocus() }
            }
            return
        }

        coroutineScope.launch {
            isCalculating = true
            loadingMessage = if (inputMode == 0) "Calculating planetary positions…" else "Preparing Guna Milan…"
            delay(150)

            val (report, errors) = KundliMilanEngine.generateMilanReport(
                boyName = cleanBoy,
                boyBirthDate = boyBirthDate,
                boyBirthTime = boyBirthTime,
                boyBirthPlace = boyBirthPlace,
                boyTimeUnknown = boyTimeUnknown,
                boyMoonSignId = boyMoonSignId,
                boyNakshatraIdx = boyNakshatraIndex,
                girlName = cleanGirl,
                girlBirthDate = girlBirthDate,
                girlBirthTime = girlBirthTime,
                girlBirthPlace = girlBirthPlace,
                girlTimeUnknown = girlTimeUnknown,
                girlMoonSignId = girlMoonSignId,
                girlNakshatraIdx = girlNakshatraIndex,
                isDirectMode = (inputMode == 1)
            )

            loadingMessage = "Preparing Guna Milan…"
            if (errors.isNotEmpty()) {
                fieldErrors = errors
                if (errors.containsKey("boyName")) runCatching { boyNameFocus.requestFocus() }
                else if (errors.containsKey("girlName")) runCatching { girlNameFocus.requestFocus() }
                detailedReport = null
            } else {
                fieldErrors = emptyMap()
                detailedReport = report
            }
            isCalculating = false
        }
    }

    val bodyContent: @Composable (Modifier) -> Unit = { containerMod ->
        val innerBlocks: @Composable () -> Unit = {
            // Section 1: Mode Segmented Control
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1. Calculation Mode",
                    color = MysticGold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = inputMode == 0,
                        onClick = {
                            inputMode = 0
                            invalidateResultAndClearError()
                            fieldErrors = emptyMap()
                        },
                        label = { Text("Exact Birth Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MysticGold,
                            selectedLabelColor = DeepCosmic,
                            labelColor = TextSilver
                        ),
                        modifier = Modifier.weight(1f).testTag("mode_birth_details_chip")
                    )
                    FilterChip(
                        selected = inputMode == 1,
                        onClick = {
                            inputMode = 1
                            invalidateResultAndClearError()
                            fieldErrors = emptyMap()
                        },
                        label = { Text("Direct Rashi/Nakshatra", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MysticGold,
                            selectedLabelColor = DeepCosmic,
                            labelColor = TextSilver
                        ),
                        modifier = Modifier.weight(1f).testTag("mode_rashi_nakshatra_chip")
                    )
                }

                if (inputMode == 1) {
                    Surface(
                        color = SaffronOrange.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SaffronOrange.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("direct_mode_warning")
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Manual entry mode: Rashi & Nakshatra values entered manually may be less accurate than exact birth-chart calculations, and Manglik status cannot be verified.",
                                color = TextGold,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            // Section 2: Partner Details
            Text(
                text = "2. Partner Details",
                color = MysticGold,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            PartnerInputCard(
                title = "Groom / Partner 1",
                name = boyName,
                onNameChange = {
                    boyName = it
                    invalidateResultAndClearError("boyName")
                },
                nameError = fieldErrors["boyName"],
                nameFocusRequester = boyNameFocus,
                gender = boyGender,
                onGenderChange = { boyGender = it; invalidateResultAndClearError() },
                inputMode = inputMode,
                birthDate = boyBirthDate,
                onBirthDateChange = {
                    boyBirthDate = it
                    invalidateResultAndClearError("boy_date")
                },
                dateError = fieldErrors["boy_date"],
                birthTime = boyBirthTime,
                onBirthTimeChange = {
                    boyBirthTime = it
                    invalidateResultAndClearError("boy_time")
                },
                timeError = fieldErrors["boy_time"],
                isTimeUnknown = boyTimeUnknown,
                onTimeUnknownChange = {
                    boyTimeUnknown = it
                    invalidateResultAndClearError("boy_time")
                },
                birthPlace = boyBirthPlace,
                onBirthPlaceChange = {
                    boyBirthPlace = it
                    invalidateResultAndClearError("boy_location")
                },
                locationError = fieldErrors["boy_location"],
                selectedRashiId = boyMoonSignId,
                onRashiSelected = { boyMoonSignId = it; invalidateResultAndClearError() },
                selectedNakshatraIdx = boyNakshatraIndex,
                onNakshatraSelected = { boyNakshatraIndex = it; invalidateResultAndClearError() },
                accentColor = NebulaTeal,
                testTagPrefix = "boy"
            )

            PartnerInputCard(
                title = "Bride / Partner 2",
                name = girlName,
                onNameChange = {
                    girlName = it
                    invalidateResultAndClearError("girlName")
                },
                nameError = fieldErrors["girlName"],
                nameFocusRequester = girlNameFocus,
                gender = girlGender,
                onGenderChange = { girlGender = it; invalidateResultAndClearError() },
                inputMode = inputMode,
                birthDate = girlBirthDate,
                onBirthDateChange = {
                    girlBirthDate = it
                    invalidateResultAndClearError("girl_date")
                },
                dateError = fieldErrors["girl_date"],
                birthTime = girlBirthTime,
                onBirthTimeChange = {
                    girlBirthTime = it
                    invalidateResultAndClearError("girl_time")
                },
                timeError = fieldErrors["girl_time"],
                isTimeUnknown = girlTimeUnknown,
                onTimeUnknownChange = {
                    girlTimeUnknown = it
                    invalidateResultAndClearError("girl_time")
                },
                birthPlace = girlBirthPlace,
                onBirthPlaceChange = {
                    girlBirthPlace = it
                    invalidateResultAndClearError("girl_location")
                },
                locationError = fieldErrors["girl_location"],
                selectedRashiId = girlMoonSignId,
                onRashiSelected = { girlMoonSignId = it; invalidateResultAndClearError() },
                selectedNakshatraIdx = girlNakshatraIndex,
                onNakshatraSelected = { girlNakshatraIndex = it; invalidateResultAndClearError() },
                accentColor = SacredSaffron,
                testTagPrefix = "girl"
            )

            // Calculate & Reset Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { runKundliMatch() },
                    enabled = !isCalculating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MysticGold,
                        contentColor = DeepCosmic,
                        disabledContainerColor = MysticGold.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("calculate_kundli_match_button")
                ) {
                    if (isCalculating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = DeepCosmic, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(loadingMessage, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    } else {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Calculate Milan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { resetAll() },
                    enabled = !isCalculating,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BorderGold.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSilver),
                    modifier = Modifier.height(50.dp).testTag("reset_kundli_match_button")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Start Again", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset", fontSize = 13.sp)
                }
            }

            // Section 3: Results (only shown when valid calculation succeeds)
            detailedReport?.let { report ->
                val res = report.compatibility

                Text(
                    text = "3. Compatibility Results",
                    color = MysticGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                if (report.limitationNotes.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkCosmicSurfaceVariant),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SaffronOrange.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().testTag("milan_limitations_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            report.limitationNotes.forEach { note ->
                                Text("• $note", color = SaffronOrange, fontSize = 11.sp, lineHeight = 15.sp)
                            }
                            if (!report.isDirectMode && (boyTimeUnknown || girlTimeUnknown)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TextButton(
                                        onClick = {
                                            boyTimeUnknown = false
                                            girlTimeUnknown = false
                                            detailedReport = null
                                        },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Check Manglik with a verified birth time", color = MysticGold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                CompatibilityOverviewCard(result = res)

                // Expandable: Manglik / Dosha Analysis
                ExpandableResultSection(
                    title = "Manglik & Dosha Analysis",
                    subtitle = "${res.boyName}: ${report.groomManglik.category.label} · ${res.girlName}: ${report.brideManglik.category.label}",
                    expanded = expandedManglikSection,
                    onToggle = { expandedManglikSection = !expandedManglikSection },
                    testTag = "manglik_analysis_card"
                ) {
                    ManglikDetailSection(report = report)
                }

                // Expandable: 8 Guna Breakdown
                ExpandableResultSection(
                    title = "Ashtakoota 8 Guna Breakdown",
                    subtitle = "${res.totalScore.toInt()} / 36 Points (${res.percentage}%)",
                    expanded = expandedGunaSection,
                    onToggle = { expandedGunaSection = !expandedGunaSection },
                    testTag = "guna_breakdown_section"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        res.gunaScores.forEachIndexed { index, guna ->
                            val isExp = expandedGunaIndex == index
                            GunaDetailCard(
                                guna = guna,
                                isExpanded = isExp,
                                onToggle = { expandedGunaIndex = if (isExp) -1 else index }
                            )
                        }
                    }
                }

                // Expandable: Birth-Chart Details
                if (report.groomChart != null && report.brideChart != null) {
                    ExpandableResultSection(
                        title = "Birth-Chart Details",
                        subtitle = "${report.groomChart.ayanamsaUsed} · ${report.groomChart.chartSystem}",
                        expanded = expandedChartSection,
                        onToggle = { expandedChartSection = !expandedChartSection },
                        testTag = "birth_chart_details_section"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ChartSummaryRow(label = res.boyName, chart = report.groomChart)
                            HorizontalDivider(color = BorderSubtle)
                            ChartSummaryRow(label = res.girlName, chart = report.brideChart)
                        }
                    }
                }

                // Expandable: Astrological Explanation & Actions
                ExpandableResultSection(
                    title = "Astrological Explanation & Guidance",
                    subtitle = "Interpretive guidance, Save & Consult Devi Priya",
                    expanded = expandedExplanationSection,
                    onToggle = { expandedExplanationSection = !expandedExplanationSection },
                    testTag = "compatibility_remedy_card"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(res.advice, color = TextGold, fontSize = 12.sp, lineHeight = 18.sp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onSaveReport != null) {
                                OutlinedButton(
                                    onClick = {
                                        val summary = buildString {
                                            appendLine("Kundli Milan: ${res.boyName} & ${res.girlName}")
                                            appendLine("Score: ${res.totalScore} / 36 (${res.percentage}%)")
                                            appendLine("Verdict: ${res.verdict}")
                                            appendLine("${res.boyName} Manglik: ${report.groomManglik.category.label}")
                                            appendLine("${res.girlName} Manglik: ${report.brideManglik.category.label}")
                                            appendLine(res.manglikVerdict)
                                        }
                                        onSaveReport(
                                            "Kundli Milan: ${res.boyName} & ${res.girlName}",
                                            "Kundli Milan",
                                            summary
                                        )
                                        reportSaved = true
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MysticGold),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MysticGold),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (reportSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (reportSaved) "Saved" else "Save Report", fontSize = 12.sp)
                                }
                            }

                            if (onConsultAstrologer != null) {
                                Button(
                                    onClick = { onConsultAstrologer(res) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SacredSaffron, contentColor = DeepCosmic),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1.2f).testTag("ask_astrologer_match_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Ask Devi Priya", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isEmbedded) {
            Column(
                modifier = containerMod.fillMaxWidth().testTag("kundli_matching_screen"),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Kundli Milan",
                    color = MysticGold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                innerBlocks()
            }
        } else {
            LazyColumn(
                modifier = containerMod.fillMaxSize().testTag("kundli_matching_screen").padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        innerBlocks()
                    }
                }
            }
        }
    }

    if (isEmbedded) {
        bodyContent(Modifier)
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Kundli Milan", color = MysticGold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Ashtakoota 36 Guna & Manglik Analysis", color = TextSilver, fontSize = 11.sp)
                        }
                    },
                    navigationIcon = {
                        if (onBack != null) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MysticGold)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkCosmicSurface)
                )
            },
            containerColor = DeepCosmic
        ) { innerPadding ->
            bodyContent(Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun PartnerInputCard(
    title: String,
    name: String,
    onNameChange: (String) -> Unit,
    nameError: String?,
    nameFocusRequester: FocusRequester,
    gender: String,
    onGenderChange: (String) -> Unit,
    inputMode: Int,
    birthDate: String,
    onBirthDateChange: (String) -> Unit,
    dateError: String?,
    birthTime: String,
    onBirthTimeChange: (String) -> Unit,
    timeError: String?,
    isTimeUnknown: Boolean,
    onTimeUnknownChange: (Boolean) -> Unit,
    birthPlace: String,
    onBirthPlaceChange: (String) -> Unit,
    locationError: String?,
    selectedRashiId: Int,
    onRashiSelected: (Int) -> Unit,
    selectedNakshatraIdx: Int,
    onNakshatraSelected: (Int) -> Unit,
    accentColor: Color,
    testTagPrefix: String
) {
    val resolvedCity = remember(birthPlace) { LocationTimezoneResolver.findCity(birthPlace) }
    val initials = remember(name) {
        name.trim().split(" ").filter { it.isNotBlank() }.take(2).joinToString("") {
            it.first().uppercaseChar().toString()
        }.ifBlank { "?" }
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("${testTagPrefix}_input_card"),
        colors = CardDefaults.cardColors(containerColor = DarkCosmicCard),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(accentColor.copy(alpha = 0.18f), CircleShape)
                        .border(1.dp, accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(initials, color = accentColor, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(title, color = MysticGold, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            // Full Name (Required)
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Full Name *") },
                placeholder = { Text("Enter full name", color = TextMuted) },
                isError = !nameError.isNullOrBlank(),
                supportingText = nameError?.let { err ->
                    { Text(err, color = CrimsonAstro, fontSize = 11.sp, modifier = Modifier.testTag("${testTagPrefix}_name_error")) }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(nameFocusRequester)
                    .testTag("${testTagPrefix}_name_input")
                    .semantics { contentDescription = "$title Full Name Required" },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextGold,
                    unfocusedTextColor = TextSilver,
                    focusedBorderColor = MysticGold,
                    unfocusedBorderColor = BorderSubtle,
                    errorBorderColor = CrimsonAstro
                )
            )

            // Gender
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Male", "Female", "Other").forEach { option ->
                    FilterChip(
                        selected = gender == option,
                        onClick = { onGenderChange(option) },
                        label = { Text(option, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.25f),
                            selectedLabelColor = MysticGold,
                            labelColor = TextSilver
                        )
                    )
                }
            }

            if (inputMode == 0) {
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = onBirthDateChange,
                    label = { Text("Birth Date (YYYY-MM-DD) *") },
                    placeholder = { Text("e.g. 1996-08-24", color = TextMuted) },
                    isError = !dateError.isNullOrBlank(),
                    supportingText = dateError?.let { { Text(it, color = CrimsonAstro, fontSize = 11.sp) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("${testTagPrefix}_birthdate_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextGold,
                        unfocusedTextColor = TextSilver,
                        focusedBorderColor = MysticGold,
                        unfocusedBorderColor = BorderSubtle,
                        errorBorderColor = CrimsonAstro
                    )
                )

                if (!isTimeUnknown) {
                    BirthTime12HourPicker(
                        time24 = birthTime,
                        onTime24Change = onBirthTimeChange,
                        label = "Birth Time (12-Hour) *",
                        testTagPrefix = "${testTagPrefix}_birthtime"
                    )
                    timeError?.let {
                        Text(it, color = CrimsonAstro, fontSize = 11.sp)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTimeUnknownChange(!isTimeUnknown) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isTimeUnknown,
                        onCheckedChange = onTimeUnknownChange,
                        colors = CheckboxDefaults.colors(checkedColor = MysticGold)
                    )
                    Text("Birth time unknown or approximate", color = TextGold, fontSize = 12.sp)
                }

                OutlinedTextField(
                    value = birthPlace,
                    onValueChange = onBirthPlaceChange,
                    label = { Text("Birth City & Country *") },
                    placeholder = { Text("e.g. New Delhi, India", color = TextMuted) },
                    isError = !locationError.isNullOrBlank(),
                    supportingText = locationError?.let { { Text(it, color = CrimsonAstro, fontSize = 11.sp) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("${testTagPrefix}_birthplace_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextGold,
                        unfocusedTextColor = TextSilver,
                        focusedBorderColor = MysticGold,
                        unfocusedBorderColor = BorderSubtle,
                        errorBorderColor = CrimsonAstro
                    )
                )

                if (resolvedCity != null) {
                    Text(
                        text = "Resolved: ${resolvedCity.displayName} • TZ ${resolvedCity.timeZoneId}",
                        color = NebulaTeal,
                        fontSize = 10.sp
                    )
                }
            } else {
                var rashiExpanded by remember { mutableStateOf(false) }
                var nakshatraExpanded by remember { mutableStateOf(false) }
                val selectedRashi = VedicEngine.zodiacSigns.firstOrNull { it.id == selectedRashiId }
                val selectedNak = VedicEngine.nakshatras.getOrNull(selectedNakshatraIdx)

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { rashiExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextGold)
                    ) {
                        Text(
                            text = "Moon Sign (Rashi): ${selectedRashi?.englishName ?: "Aries"} (${selectedRashi?.hindiName ?: "मेष"})",
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = rashiExpanded,
                        onDismissRequest = { rashiExpanded = false },
                        modifier = Modifier.background(DarkCosmicSurface)
                    ) {
                        VedicEngine.zodiacSigns.forEach { sign ->
                            DropdownMenuItem(
                                text = { Text("${sign.englishName} (${sign.hindiName}) ${sign.symbol}", color = TextGold) },
                                onClick = {
                                    onRashiSelected(sign.id)
                                    rashiExpanded = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { nakshatraExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextGold)
                    ) {
                        Text(
                            text = "Nakshatra: ${selectedNak?.name ?: "Ashwini"} (${selectedNak?.hindiName ?: "अश्विनी"})",
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = nakshatraExpanded,
                        onDismissRequest = { nakshatraExpanded = false },
                        modifier = Modifier.background(DarkCosmicSurface).heightIn(max = 320.dp)
                    ) {
                        VedicEngine.nakshatras.forEachIndexed { idx, nak ->
                            DropdownMenuItem(
                                text = { Text("${nak.id}. ${nak.name} (${nak.hindiName}) · ${nak.gana}", color = TextGold) },
                                onClick = {
                                    onNakshatraSelected(idx)
                                    nakshatraExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompatibilityOverviewCard(result: CompatibilityResult) {
    val scoreColor = when {
        result.totalScore >= 24.0 -> NebulaTeal
        result.totalScore >= 18.0 -> MysticGold
        else -> CrimsonAstro
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("compatibility_overview_card"),
        colors = CardDefaults.cardColors(containerColor = DarkCosmicCard),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, scoreColor)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${result.boyName} & ${result.girlName}",
                        color = MysticGold,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${result.boyRashi} (${result.boyNakshatra}) · ${result.girlRashi} (${result.girlNakshatra})",
                        color = TextSilver,
                        fontSize = 11.sp
                    )
                }

                Surface(
                    color = scoreColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, scoreColor)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${result.totalScore.toInt()} / ${result.maxScore.toInt()}",
                            color = scoreColor,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${result.percentage}%",
                            color = scoreColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { (result.totalScore / result.maxScore).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = scoreColor,
                trackColor = DarkCosmicSurface
            )

            Text(
                text = result.verdict,
                color = scoreColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun ManglikDetailSection(report: DetailedKundliMilanReport) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ManglikPartnerRow(name = report.compatibility.boyName, assessment = report.groomManglik)
        HorizontalDivider(color = BorderSubtle)
        ManglikPartnerRow(name = report.compatibility.girlName, assessment = report.brideManglik)
        HorizontalDivider(color = BorderSubtle)
        Text(
            text = report.compatibility.manglikVerdict,
            color = TextGold,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Text(
            text = report.disclaimer,
            color = TextMuted,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun ManglikPartnerRow(name: String, assessment: ManglikAssessment) {
    val badgeColor = when (assessment.category) {
        ManglikCategory.MANGLIK -> CrimsonAstro
        ManglikCategory.NON_MANGLIK -> NebulaTeal
        ManglikCategory.PARTIAL_OR_CANCELLED -> SaffronOrange
        ManglikCategory.REQUIRES_VERIFICATION -> MysticGold
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(name, color = MysticGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Surface(color = badgeColor.copy(alpha = 0.18f), shape = RoundedCornerShape(6.dp)) {
                Text(
                    text = assessment.category.label,
                    color = badgeColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        Text(assessment.explanation, color = TextSilver, fontSize = 11.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun ChartSummaryRow(label: String, chart: KundliChartData) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MysticGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "Lagna: ${chart.lagnaSignName} · Moon: ${chart.rashiSignName} · ${chart.nakshatra} (Pada ${chart.nakshatraPada})",
            color = TextSilver,
            fontSize = 11.sp
        )
        Text(
            text = "UTC: ${chart.utcInstantStr}",
            color = TextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun ExpandableResultSection(
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag(testTag),
        colors = CardDefaults.cardColors(containerColor = DarkCosmicCard),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = MysticGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(subtitle, color = TextMuted, fontSize = 11.sp)
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = TextSilver
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun GunaDetailCard(
    guna: GunaScore,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    val isPerfect = guna.pointsObtained == guna.maxPoints
    val isZero = guna.pointsObtained == 0.0
    val statusColor = if (isPerfect) NebulaTeal else if (isZero) CrimsonAstro else SaffronOrange

    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() },
        color = DarkCosmicSurface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${guna.name} (${guna.hindiName})", color = MysticGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("• ${guna.status}", color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(guna.description, color = TextMuted, fontSize = 11.sp)
                }
                Text(
                    text = "${guna.pointsObtained} / ${guna.maxPoints.toInt()}",
                    color = statusColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            AnimatedVisibility(visible = isExpanded) {
                Text(
                    text = getGunaSignificationText(guna.name),
                    color = TextSilver,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

private fun getGunaSignificationText(gunaName: String): String = when (gunaName) {
    "Varna" -> "Evaluates spiritual temperament and ego alignment based on Moon Rashi."
    "Vashya" -> "Assesses mutual influence and magnetic affinity between Moon signs."
    "Tara" -> "Evaluates health, fortune, and destiny across the 9-Tara Nakshatra cycle."
    "Yoni" -> "Measures instinctual compatibility using the 14×14 classical Yoni matrix."
    "Graha Maitri" -> "Analyzes natural planetary friendship between Moon sign lords."
    "Gana" -> "Evaluates behavioral temperament (Deva, Manushya, Rakshasa)."
    "Bhakoot" -> "Evaluates family harmony and financial prosperity, including lordship cancellations."
    "Nadi" -> "Evaluates physiological vitality and Nadi Dosha / classical exceptions."
    else -> "Traditional Ashtakoota compatibility factor."
}
