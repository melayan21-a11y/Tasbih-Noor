package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ai.DailyNameCompanion
import com.example.data.model.AllahName
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.theme.EditorialSerifFontFamily
import com.example.ui.viewmodel.AiPanelState

@Composable
fun NameOfTheDaySheet(
    name: AllahName,
    isTodayDailyName: Boolean,
    companionState: AiPanelState<DailyNameCompanion>,
    palette: AppThemeStyle,
    onRequestAiReflection: () -> Unit,
    onReciteOnBeads: (arabic: String?, translit: String?, meaning: String?, count: Int?) -> Unit,
    onReciteDuaOnBeads: (arabic: String, translit: String, meaning: String, source: String, count: Int) -> Unit = { _, _, _, _, _ -> },
    onOpenExplorer: () -> Unit,
    onResetToToday: () -> Unit,
    onDismiss: () -> Unit,
    isStudied: Boolean = false,
    onToggleStudied: (() -> Unit)? = null,
    showExplorerButton: Boolean = true,
    explorerButtonLabel: String = "Open 99 Names Sanctuary"
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary
    val companion = (companionState as? AiPanelState.Success)?.data?.takeIf { it.nameNumber == name.number }

    val scrollState = rememberScrollState()
    LaunchedEffect(name.number) {
        scrollState.scrollTo(0)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Backdrop dim & dismiss scrim as a sibling behind the sheet
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.BottomCenter
            ) {
                val maxSheetHeight = (maxHeight * 0.92f).coerceAtMost(720.dp)
                Surface(
                    shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                    color = palette.surface.copy(alpha = 0.98f),
                    border = sacredGlassStroke(palette, emphasized = true),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxSheetHeight)
                        .pointerInput(Unit) {
                            detectTapGestures { /* keep taps on empty sheet surface from dismissing */ }
                        }
                        .testTag("name_of_day_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(42.dp)
                            .height(4.dp)
                            .background(palette.cardBorder.copy(alpha = 0.7f), CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.primaryContainer,
                                border = sacredGlassStroke(palette)
                            ) {
                                Text(
                                    text = if (isTodayDailyName) "NAME OF THE DAY • #${name.number}/99" else "ASMA UL-HUSNA • #${name.number}/99",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            if (!isTodayDailyName) {
                                Spacer(modifier = Modifier.width(6.dp))
                                TextButton(
                                    onClick = onResetToToday,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Today's", fontSize = 11.sp, color = palette.accent, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (onToggleStudied != null) {
                                IconButton(
                                    onClick = onToggleStudied,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("sheet_toggle_studied_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isStudied) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                        contentDescription = if (isStudied) "Marked as studied" else "Mark lesson studied",
                                        tint = if (isStudied) palette.accent else palette.textSecondary
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("name_sheet_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = palette.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Calligraphy & Mihrab Arch Hero Box
                        SacredGlassCard(
                            palette = palette,
                            emphasized = true,
                            cornerRadius = 22.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                MihrabArchAura(
                                    palette = palette,
                                    modifier = Modifier.matchParentSize()
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = name.category.label.uppercase(),
                                        fontSize = 9.5.sp,
                                        letterSpacing = 1.2.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accent
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = name.arabic,
                                        fontFamily = ArabicCalligraphyFontFamily,
                                        fontSize = 44.sp,
                                        lineHeight = 58.sp,
                                        color = headingColor,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = name.transliteration,
                                        fontFamily = EditorialSerifFontFamily,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = name.meaning,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.accent,
                                        textAlign = TextAlign.Center
                                    )
                                    if (name.quranReference.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = name.quranReference,
                                            fontSize = 11.sp,
                                            color = palette.textSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Built-in Short Lesson & Root Anchor (always available offline)
                        if (name.shortLesson.isNotBlank() || name.rootHint.isNotBlank()) {
                            SacredGlassCard(
                                palette = palette,
                                cornerRadius = 18.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("name_short_lesson_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.MenuBook,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Short Lesson on ${name.transliteration}",
                                            fontFamily = EditorialSerifFontFamily,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                    }
                                    if (name.shortLesson.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = name.shortLesson,
                                            fontSize = 12.5.sp,
                                            lineHeight = 19.sp,
                                            color = palette.textPrimary
                                        )
                                    }
                                    if (name.rootHint.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = palette.surfaceVariant.copy(alpha = 0.65f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = name.rootHint,
                                                fontSize = 11.sp,
                                                lineHeight = 16.sp,
                                                color = palette.textSecondary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.primaryContainer.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "LIVING THIS NAME TODAY",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp,
                                                color = palette.accent
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = companion?.livingItToday?.ifBlank { name.dailyPractice } ?: name.dailyPractice,
                                                fontSize = 12.5.sp,
                                                lineHeight = 18.sp,
                                                color = palette.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Gemini 4 Hydrogen Deepening Card (placed right under Short Lesson for effortless access)
                        SacredGlassCard(
                            palette = palette,
                            cornerRadius = 18.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("name_ai_reflection_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Deepen Reflection (Gemini 4 Hydrogen)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                    }
                                    if (companion != null) {
                                        IconButton(
                                            onClick = onRequestAiReflection,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Refresh reflection",
                                                tint = palette.accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                when (companionState) {
                                    is AiPanelState.Idle -> {
                                        Text(
                                            text = "Unlock a personal heart reflection, classical linguistic nuance, and tailored du'a on ${name.transliteration}.",
                                            fontSize = 12.sp,
                                            color = palette.textSecondary,
                                            lineHeight = 17.sp
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = onRequestAiReflection,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("deepen_name_ai_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Deepen Lesson with Gemini 4 Hydrogen", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    is AiPanelState.Loading -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = palette.accent,
                                                strokeWidth = 2.5.dp,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "Reflecting on ${name.transliteration}...",
                                                fontSize = 12.5.sp,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                    is AiPanelState.Error -> {
                                        Text(
                                            text = companionState.message,
                                            fontSize = 12.sp,
                                            color = palette.textSecondary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = onRequestAiReflection,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Try Again", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    is AiPanelState.Success -> {
                                        val data = companionState.data
                                        if (data.nameNumber != name.number) {
                                            OutlinedButton(
                                                onClick = onRequestAiReflection,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("deepen_name_ai_btn")
                                            ) {
                                                Text("Deepen ${name.transliteration}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Text(
                                                text = data.heartReflection,
                                                fontSize = 12.5.sp,
                                                lineHeight = 18.sp,
                                                color = palette.textPrimary
                                            )
                                            if (data.rootInsight.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = palette.surfaceVariant.copy(alpha = 0.65f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "Linguistic Depth: ${data.rootInsight}",
                                                        fontSize = 11.5.sp,
                                                        lineHeight = 16.sp,
                                                        color = headingColor,
                                                        modifier = Modifier.padding(9.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Suggested Dhikr + Prophetic / Qur'anic Du'a Launchers
                        val activeDhikrArabic = companion?.recommendedDhikrArabic ?: name.dhikrArabic
                        val activeDhikrTranslit = companion?.recommendedDhikrTranslit ?: name.dhikrTranslit
                        val activeDhikrMeaning = companion?.recommendedDhikrMeaning ?: "O ${name.meaning}"
                        val activeCount = companion?.suggestedCount ?: name.suggestedCount
                        val nameDua = name.propheticOrQuranicDua

                        SacredGlassCard(
                            palette = palette,
                            cornerRadius = 18.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Recite with This Name",
                                        fontFamily = EditorialSerifFontFamily,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headingColor
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.primaryContainer
                                    ) {
                                        Text(
                                            text = "${activeCount}× Target",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = activeDhikrArabic,
                                    fontFamily = ArabicCalligraphyFontFamily,
                                    fontSize = 23.sp,
                                    lineHeight = 34.sp,
                                    color = headingColor,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = activeDhikrTranslit,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = activeDhikrMeaning,
                                    fontSize = 11.5.sp,
                                    color = palette.textSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        onReciteOnBeads(
                                            activeDhikrArabic,
                                            activeDhikrTranslit,
                                            activeDhikrMeaning,
                                            activeCount
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = palette.onPrimaryColor
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("recite_name_on_beads_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Recite $activeDhikrTranslit on 3D Beads",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = palette.cardBorder.copy(alpha = 0.45f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Qur'anic & Prophetic Du'a",
                                        fontFamily = EditorialSerifFontFamily,
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headingColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.primaryContainer
                                    ) {
                                        Text(
                                            text = "${nameDua.suggestedCount}× • ${nameDua.source}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("name_dua_card")
                                ) {
                                    Column(modifier = Modifier.padding(11.dp)) {
                                        Text(
                                            text = nameDua.arabic,
                                            fontFamily = ArabicCalligraphyFontFamily,
                                            fontSize = 21.sp,
                                            lineHeight = 33.sp,
                                            color = headingColor,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = nameDua.transliteration,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 18.sp,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = nameDua.meaning,
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.5.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                }

                                val duaNote = companion?.duaReflectionNote.orEmpty()
                                if (duaNote.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = palette.primaryContainer.copy(alpha = 0.5f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Heart Intention: $duaNote",
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.5.sp,
                                            color = headingColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        onReciteDuaOnBeads(
                                            nameDua.arabic,
                                            nameDua.transliteration,
                                            nameDua.meaning,
                                            nameDua.source,
                                            nameDua.suggestedCount
                                        )
                                    },
                                    border = sacredGlassStroke(palette, emphasized = true),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("recite_name_dua_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Pray This Du'a on 3D Beads (${nameDua.suggestedCount}×)",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (showExplorerButton) {
                            OutlinedButton(
                                onClick = onOpenExplorer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("browse_99_names_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.GridView,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(explorerButtonLabel, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
        }
    }
}

@Composable
fun AllahNamesExplorerDialog(
    names: List<AllahName>,
    todayNameNumber: Int,
    palette: AppThemeStyle,
    onInspectName: (AllahName) -> Unit,
    onReciteName: (AllahName) -> Unit,
    onDismiss: () -> Unit
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary
    var query by remember { mutableStateOf("") }
    val filtered = remember(names, query) {
        if (query.isBlank()) names else names.filter {
            it.transliteration.contains(query, ignoreCase = true) ||
                it.meaning.contains(query, ignoreCase = true) ||
                it.number.toString() == query.trim() ||
                it.arabic.contains(query)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.surface.copy(alpha = 0.98f),
            border = sacredGlassStroke(palette, emphasized = true),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 640.dp)
                .testTag("names_explorer_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Al-Asma ul-Husna (99 Names)",
                            fontFamily = EditorialSerifFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = headingColor
                        )
                        Text(
                            text = "Tap any Name to read its lesson or recite on beads",
                            fontSize = 11.5.sp,
                            color = palette.textSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search name, meaning, or #...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("names_explorer_search")
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.number }) { item ->
                        val isToday = item.number == todayNameNumber
                        SacredGlassCard(
                            palette = palette,
                            emphasized = isToday,
                            cornerRadius = 16.dp,
                            onClick = { onInspectName(item) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("allah_name_row_${item.number}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isToday) palette.accent else palette.primaryContainer,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${item.number}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) palette.onPrimaryColor else headingColor
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.transliteration,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary
                                        )
                                        if (isToday) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "TODAY",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.accent
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.meaning,
                                        fontSize = 11.5.sp,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = item.arabic,
                                    fontFamily = ArabicCalligraphyFontFamily,
                                    fontSize = 21.sp,
                                    color = headingColor,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = { onReciteName(item) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Recite ${item.transliteration}",
                                        tint = palette.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
