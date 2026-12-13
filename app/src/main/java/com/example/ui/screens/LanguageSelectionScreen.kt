package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppLanguage
import com.example.localization.AppLanguages
import com.example.localization.AppStringsProvider
import com.example.ui.theme.*

/**
 * Post-signup / onboarding language selection screen supporting English and all
 * 22 official Indian languages (Eighth Schedule of the Constitution of India).
 */
@Composable
fun LanguageSelectionScreen(
    initialLanguageCode: String = "en",
    onContinue: (String) -> Unit
) {
    var selectedCode by remember { mutableStateOf(initialLanguageCode) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredLanguages = remember(searchQuery) { AppLanguages.filter(searchQuery) }
    val strings = remember(selectedCode) { AppStringsProvider.forLanguage(selectedCode) }

    Scaffold(
        containerColor = DeepCosmic,
        bottomBar = {
            Surface(
                color = DarkCosmicSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    strings.translationLimitationNote?.let { note ->
                        Text(
                            text = note,
                            color = SaffronOrange,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Button(
                        onClick = { onContinue(selectedCode) },
                        colors = ButtonDefaults.buttonColors(containerColor = MysticGold, contentColor = DeepCosmic),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("language_continue_button")
                    ) {
                        Text(
                            text = strings.continueLabel,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .testTag("language_selection_screen")
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(SacredSaffron.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = MysticGold, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = strings.languagePromptTitle,
                        color = MysticGold,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 23.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.languagePromptSubtitle,
                color = TextSilver,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchLanguageHint, color = TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MysticGold) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MysticGold,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextGold,
                    unfocusedTextColor = TextSilver,
                    focusedContainerColor = DarkCosmicSurface,
                    unfocusedContainerColor = DarkCosmicSurface
                ),
                modifier = Modifier.fillMaxWidth().testTag("language_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredLanguages, key = { it.code }) { lang ->
                    LanguageOptionCard(
                        language = lang,
                        selected = lang.code == selectedCode,
                        onClick = { selectedCode = lang.code }
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageOptionCard(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("language_option_${language.code}"),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) DarkCosmicSurfaceVariant else DarkCosmicCard
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) MysticGold else BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = language.nativeName,
                        color = if (selected) MysticGold else TextGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (language.isRtl) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = NebulaTeal.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                            Text("RTL", color = NebulaTeal, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                }
                Text(
                    text = language.englishName,
                    color = TextSilver,
                    fontSize = 12.sp
                )
            }

            if (selected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MysticGold,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
