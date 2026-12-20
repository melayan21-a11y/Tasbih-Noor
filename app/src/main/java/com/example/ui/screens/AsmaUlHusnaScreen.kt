package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AllahName
import com.example.data.model.NameCategory
import com.example.ui.components.MihrabArchAura
import com.example.ui.components.NameOfTheDaySheet
import com.example.ui.components.SacredGlassCard
import com.example.ui.components.SanctuaryAtmosphericBackdrop
import com.example.ui.components.SanctuaryScreenHeader
import com.example.ui.components.sacredGlassStroke
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.theme.EditorialSerifFontFamily
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.viewmodel.TasbihViewModel

@Composable
fun AsmaUlHusnaScreen(
    viewModel: TasbihViewModel,
    onReciteOnBeads: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalTasbihPalette.current
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary

    val allNames = viewModel.allAllahNames
    val nameOfTheDay by viewModel.nameOfTheDay.collectAsState()
    val inspectedAllahName by viewModel.inspectedAllahName.collectAsState()
    val nameCompanionState by viewModel.nameCompanionState.collectAsState()
    val learnedNames by viewModel.learnedAllahNames.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<NameCategory?>(null) }
    var showDetailSheet by remember { mutableStateOf(false) }

    val filteredNames = remember(allNames, searchQuery, selectedCategory) {
        allNames.filter { item ->
            val matchesCat = selectedCategory == null || item.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                item.transliteration.contains(searchQuery, ignoreCase = true) ||
                item.meaning.contains(searchQuery, ignoreCase = true) ||
                item.shortLesson.contains(searchQuery, ignoreCase = true) ||
                item.number.toString() == searchQuery.trim() ||
                item.arabic.contains(searchQuery)
            matchesCat && matchesQuery
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SanctuaryAtmosphericBackdrop(palette = palette)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SanctuaryScreenHeader(
                    title = "Al-Asma ul-Husna",
                    subtitle = "99 Beautiful Names • Short lessons, Qur'anic roots & dhikr",
                    palette = palette,
                    badgeText = "${learnedNames.size}/99 Studied"
                )
            }

            // Asymmetric Mihrab Stage — Name of the Day + Built-In Short Lesson
            item {
                val isTodayStudied = nameOfTheDay.number in learnedNames
                SacredGlassCard(
                    palette = palette,
                    emphasized = true,
                    cornerRadius = 26.dp,
                    onClick = {
                        viewModel.inspectAllahName(nameOfTheDay)
                        showDetailSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("name_of_day_card")
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        MihrabArchAura(
                            palette = palette,
                            modifier = Modifier.matchParentSize(),
                            accentAlpha = if (palette.isDark) 0.28f else 0.24f
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.accent.copy(alpha = if (palette.isDark) 0.22f else 0.14f),
                                    border = sacredGlassStroke(palette, emphasized = true)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "NAME OF THE DAY • #${nameOfTheDay.number}/99",
                                            fontSize = 10.sp,
                                            letterSpacing = 0.6.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.surface.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .clickable { viewModel.toggleAllahNameStudied(nameOfTheDay.number) }
                                        .testTag("mark_studied_today_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isTodayStudied) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                            contentDescription = null,
                                            tint = if (isTodayStudied) palette.accent else palette.textSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isTodayStudied) "Studied" else "Mark Read",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isTodayStudied) headingColor else palette.textSecondary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = nameOfTheDay.arabic,
                                    fontFamily = ArabicCalligraphyFontFamily,
                                    fontSize = 44.sp,
                                    lineHeight = 58.sp,
                                    color = headingColor,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = nameOfTheDay.transliteration,
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = nameOfTheDay.meaning,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.accent,
                                    textAlign = TextAlign.Center
                                )
                                if (nameOfTheDay.quranReference.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = nameOfTheDay.quranReference,
                                        fontSize = 11.sp,
                                        color = palette.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Short Offline Lesson Box
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.surface.copy(alpha = if (palette.isDark) 0.78f else 0.88f),
                                border = sacredGlassStroke(palette),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hero_short_lesson")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.MenuBook,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "SHORT LESSON",
                                            fontSize = 10.sp,
                                            letterSpacing = 0.8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = nameOfTheDay.shortLesson,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.5.sp,
                                        color = palette.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Practice: ${nameOfTheDay.dailyPractice}",
                                        fontSize = 11.5.sp,
                                        lineHeight = 17.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.textSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Qur'anic / Prophetic Du'a Preview Box
                            val heroDua = nameOfTheDay.propheticOrQuranicDua
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = palette.primaryContainer.copy(alpha = if (palette.isDark) 0.55f else 0.72f),
                                border = sacredGlassStroke(palette),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hero_name_dua_preview")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "QUR'ANIC / PROPHETIC DU'A",
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.7.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent
                                        )
                                        Text(
                                            text = heroDua.source,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = headingColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = heroDua.arabic,
                                        fontFamily = ArabicCalligraphyFontFamily,
                                        fontSize = 18.sp,
                                        lineHeight = 28.sp,
                                        color = headingColor,
                                        textAlign = TextAlign.Right,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = heroDua.meaning,
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.5.sp,
                                        color = palette.textSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.inspectAllahName(nameOfTheDay)
                                        showDetailSheet = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = sacredGlassStroke(palette, emphasized = true),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("name_of_day_reflect_btn")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Deepen (AI)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        viewModel.reciteAllahNameOnBeads(nameOfTheDay)
                                        onReciteOnBeads()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = palette.onPrimaryColor
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("name_of_day_recite_btn")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Recite ${nameOfTheDay.suggestedCount}×", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    viewModel.reciteAllahNameDuaOnBeads(nameOfTheDay)
                                    onReciteOnBeads()
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = sacredGlassStroke(palette, emphasized = true),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("name_of_day_pray_dua_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Pray This Du'a on 3D Beads (${nameOfTheDay.propheticOrQuranicDua.suggestedCount}×)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search any Name, meaning, lesson, or #...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search 99 Names") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("names_search_field")
                )
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All 99") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onPrimaryColor
                            ),
                            modifier = Modifier.testTag("names_category_all")
                        )
                    }
                    items(NameCategory.entries) { category ->
                        val active = selectedCategory == category
                        FilterChip(
                            selected = active,
                            onClick = { selectedCategory = if (active) null else category },
                            label = { Text(category.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onPrimaryColor
                            ),
                            modifier = Modifier.testTag("names_category_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedCategory?.label ?: "All 99 Beautiful Names",
                        fontFamily = EditorialSerifFontFamily,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = headingColor
                    )
                    Text(
                        text = "${filteredNames.size} Names",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }

            // Architectural Numbered Medallion List
            items(filteredNames, key = { it.number }) { item ->
                val isToday = item.number == nameOfTheDay.number
                val isStudied = item.number in learnedNames
                AllahNameLessonCard(
                    name = item,
                    isToday = isToday,
                    isStudied = isStudied,
                    palette = palette,
                    onInspect = {
                        viewModel.inspectAllahName(item)
                        showDetailSheet = true
                    },
                    onRecite = {
                        viewModel.reciteAllahNameOnBeads(item)
                        onReciteOnBeads()
                    }
                )
            }
        }

        if (showDetailSheet) {
            NameOfTheDaySheet(
                name = inspectedAllahName,
                isTodayDailyName = inspectedAllahName.number == nameOfTheDay.number,
                companionState = nameCompanionState,
                palette = palette,
                onRequestAiReflection = {
                    viewModel.loadDailyNameCompanion(inspectedAllahName, forceRefresh = true)
                },
                onReciteOnBeads = { arabic, translit, meaning, count ->
                    viewModel.reciteAllahNameOnBeads(
                        name = inspectedAllahName,
                        customArabic = arabic,
                        customTranslit = translit,
                        customMeaning = meaning,
                        customCount = count
                    )
                    showDetailSheet = false
                    onReciteOnBeads()
                },
                onReciteDuaOnBeads = { arabic, translit, meaning, source, count ->
                    viewModel.reciteAllahNameDuaOnBeads(
                        name = inspectedAllahName,
                        customArabic = arabic,
                        customTranslit = translit,
                        customMeaning = meaning,
                        customSource = source,
                        customCount = count
                    )
                    showDetailSheet = false
                    onReciteOnBeads()
                },
                onOpenExplorer = { showDetailSheet = false },
                onResetToToday = { viewModel.inspectAllahName(nameOfTheDay) },
                onDismiss = { showDetailSheet = false },
                isStudied = inspectedAllahName.number in learnedNames,
                onToggleStudied = { viewModel.toggleAllahNameStudied(inspectedAllahName.number) },
                showExplorerButton = false
            )
        }
    }
}

@Composable
private fun AllahNameLessonCard(
    name: AllahName,
    isToday: Boolean,
    isStudied: Boolean,
    palette: AppThemeStyle,
    onInspect: () -> Unit,
    onRecite: () -> Unit
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary
    SacredGlassCard(
        palette = palette,
        emphasized = isToday,
        cornerRadius = 20.dp,
        onClick = onInspect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("allah_name_row_${name.number}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isToday) palette.accent else palette.primaryContainer,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f)),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${name.number}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isToday) palette.onPrimaryColor else headingColor
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name.transliteration,
                            fontFamily = EditorialSerifFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        if (isToday) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = palette.accent
                            ) {
                                Text(
                                    text = "TODAY",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onPrimaryColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        } else if (isStudied) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Studied",
                                tint = palette.accent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Text(
                        text = name.meaning,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }

                Text(
                    text = name.arabic,
                    fontFamily = ArabicCalligraphyFontFamily,
                    fontSize = 26.sp,
                    lineHeight = 34.sp,
                    color = headingColor,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                IconButton(
                    onClick = onRecite,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("recite_allah_name_btn_${name.number}")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Recite ${name.transliteration}",
                        tint = palette.accent
                    )
                }
            }

            if (name.shortLesson.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = name.shortLesson,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
