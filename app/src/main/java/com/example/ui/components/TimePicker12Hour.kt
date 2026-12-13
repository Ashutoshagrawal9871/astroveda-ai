package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import java.util.Locale

/**
 * Utilities for 12-hour <-> 24-hour birth time conversions,
 * handling 12:00 AM (00:00) and 12:00 PM (12:00) cleanly.
 */
object Time12HourUtils {

    data class Time12(
        val hour12: Int, // 1..12
        val minute: Int, // 0..59
        val isPm: Boolean
    ) {
        fun formatted(): String = String.format(
            Locale.US,
            "%02d:%02d %s",
            hour12,
            minute,
            if (isPm) "PM" else "AM"
        )

        fun to24HourString(): String = to24HourTime(hour12, minute, isPm)
    }

    fun to24HourTime(hour12: Int, minute: Int, isPm: Boolean): String {
        val clampedHour12 = hour12.coerceIn(1, 12)
        val clampedMinute = minute.coerceIn(0, 59)
        val hour24 = when {
            !isPm && clampedHour12 == 12 -> 0
            isPm && clampedHour12 == 12 -> 12
            isPm -> clampedHour12 + 12
            else -> clampedHour12
        }
        return String.format(Locale.US, "%02d:%02d", hour24, clampedMinute)
    }

    fun parse24HourTo12Hour(time24: String): Time12? {
        val match = Regex("^(\\d{1,2}):(\\d{2})$").matchEntire(time24.trim()) ?: return null
        val h24 = match.groupValues[1].toIntOrNull() ?: return null
        val m = match.groupValues[2].toIntOrNull() ?: return null
        if (h24 !in 0..23 || m !in 0..59) return null
        val isPm = h24 >= 12
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return Time12(hour12 = h12, minute = m, isPm = isPm)
    }
}

/**
 * Accessible 12-hour birth time selector with Hour (1-12), Minute (00-59), and AM/PM toggle.
 * Emits validated 24-hour "HH:mm" strings for astronomical calculations.
 */
@Composable
fun BirthTime12HourPicker(
    time24: String,
    onTime24Change: (String) -> Unit,
    label: String = "Birth Time (12-Hour)",
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagPrefix: String = "birth_time"
) {
    val parsed = remember(time24) {
        Time12HourUtils.parse24HourTo12Hour(time24) ?: Time12HourUtils.Time12(12, 0, false)
    }
    var hour12 by remember(time24) { mutableIntStateOf(parsed.hour12) }
    var minute by remember(time24) { mutableIntStateOf(parsed.minute) }
    var isPm by remember(time24) { mutableStateOf(parsed.isPm) }

    var hourMenuOpen by remember { mutableStateOf(false) }
    var minuteMenuOpen by remember { mutableStateOf(false) }

    fun emitUpdate(newH: Int, newM: Int, newPm: Boolean) {
        hour12 = newH
        minute = newM
        isPm = newPm
        onTime24Change(Time12HourUtils.to24HourTime(newH, newM, newPm))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = MysticGold,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = TextSilver,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = Time12HourUtils.Time12(hour12, minute, isPm).formatted(),
                color = MysticGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Hour 1..12 Dropdown
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { if (enabled) hourMenuOpen = true },
                    enabled = enabled,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderGold.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${testTagPrefix}_hour_button")
                        .semantics { contentDescription = "Hour ${String.format(Locale.US, "%02d", hour12)}" }
                ) {
                    Text(String.format(Locale.US, "%02d hr", hour12), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = hourMenuOpen,
                    onDismissRequest = { hourMenuOpen = false },
                    modifier = Modifier.background(DarkCosmicSurface).heightIn(max = 260.dp)
                ) {
                    (1..12).forEach { h ->
                        DropdownMenuItem(
                            text = { Text(String.format(Locale.US, "%02d", h), color = if (h == hour12) MysticGold else TextGold) },
                            onClick = {
                                hourMenuOpen = false
                                emitUpdate(h, minute, isPm)
                            }
                        )
                    }
                }
            }

            // Minute 00..59 Dropdown
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { if (enabled) minuteMenuOpen = true },
                    enabled = enabled,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderGold.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextGold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${testTagPrefix}_minute_button")
                        .semantics { contentDescription = "Minute ${String.format(Locale.US, "%02d", minute)}" }
                ) {
                    Text(String.format(Locale.US, "%02d min", minute), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = minuteMenuOpen,
                    onDismissRequest = { minuteMenuOpen = false },
                    modifier = Modifier.background(DarkCosmicSurface).heightIn(max = 260.dp)
                ) {
                    (0..59).forEach { m ->
                        DropdownMenuItem(
                            text = { Text(String.format(Locale.US, "%02d", m), color = if (m == minute) MysticGold else TextGold) },
                            onClick = {
                                minuteMenuOpen = false
                                emitUpdate(hour12, m, isPm)
                            }
                        )
                    }
                }
            }

            // AM / PM Segmented Toggle
            Row(
                modifier = Modifier.weight(1.1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = !isPm,
                    onClick = { if (enabled) emitUpdate(hour12, minute, false) },
                    enabled = enabled,
                    label = { Text("AM", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MysticGold,
                        selectedLabelColor = DeepCosmic,
                        labelColor = TextSilver
                    ),
                    modifier = Modifier.weight(1f).testTag("${testTagPrefix}_am_chip")
                )
                FilterChip(
                    selected = isPm,
                    onClick = { if (enabled) emitUpdate(hour12, minute, true) },
                    enabled = enabled,
                    label = { Text("PM", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MysticGold,
                        selectedLabelColor = DeepCosmic,
                        labelColor = TextSilver
                    ),
                    modifier = Modifier.weight(1f).testTag("${testTagPrefix}_pm_chip")
                )
            }
        }
    }
}
