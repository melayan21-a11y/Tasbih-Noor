package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ai.GeneratedPlaylistDraft
import com.example.data.ai.ScannedDhikrDraft
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.viewmodel.AiPanelState
import com.example.ui.viewmodel.AiReflectionState

@Composable
fun TafakkurReflectionDialog(
    title: String,
    arabic: String,
    reflectionState: AiReflectionState,
    palette: AppThemeStyle,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary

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
                .padding(horizontal = 18.dp, vertical = 28.dp)
                .heightIn(max = 580.dp)
                .testTag("tafakkur_reflection_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Meaning & Tafakkur",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = headingColor
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        if (arabic.isNotBlank()) {
                            Text(
                                text = arabic,
                                fontFamily = ArabicCalligraphyFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 32.sp,
                                color = headingColor,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(
                            text = title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (reflectionState) {
                        is AiReflectionState.Idle,
                        is AiReflectionState.Loading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = palette.accent, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Composing live mindfulness reflection...",
                                    fontSize = 12.5.sp,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        is AiReflectionState.Streaming -> {
                            Text(
                                text = reflectionState.text,
                                fontSize = 13.5.sp,
                                lineHeight = 21.sp,
                                color = palette.textPrimary
                            )
                        }
                        is AiReflectionState.Success -> {
                            Text(
                                text = reflectionState.text,
                                fontSize = 13.5.sp,
                                lineHeight = 21.sp,
                                color = palette.textPrimary
                            )
                        }
                        is AiReflectionState.Error -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = reflectionState.message,
                                    fontSize = 12.5.sp,
                                    color = palette.textSecondary
                                )
                                OutlinedButton(onClick = onRetry, shape = RoundedCornerShape(12.dp)) {
                                    Text("Retry Reflection")
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onPrimaryColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiPlaylistBuilderDialog(
    state: AiPanelState<GeneratedPlaylistDraft>,
    palette: AppThemeStyle,
    onGenerate: (String) -> Unit,
    onLaunch: (GeneratedPlaylistDraft, saveToLibrary: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary
    var intentionInput by remember { mutableStateOf("") }
    val presets = listOf(
        "Anxiety & Seeking Calm",
        "Gratitude After Hardship",
        "Morning Focus & Rizq",
        "Deep Forgiveness & Repentance"
    )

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
                .heightIn(max = 620.dp)
                .testTag("ai_playlist_builder_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Dhikr for This Moment",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                            Text(
                                text = "Gemini 4 Hydrogen crafts a guided bead chain",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("ai_playlist_close_btn")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (intentionInput == preset) palette.accent else palette.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.clickable {
                                intentionInput = preset
                                onGenerate(preset)
                            }
                        ) {
                            Text(
                                text = preset,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (intentionInput == preset) palette.onPrimaryColor else palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = intentionInput,
                    onValueChange = { intentionInput = it },
                    label = { Text("What is your heart carrying right now?") },
                    placeholder = { Text("e.g. Peace before an exam, patience with family...") },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_playlist_intention_input")
                )

                Button(
                    onClick = { onGenerate(intentionInput) },
                    enabled = intentionInput.isNotBlank() && state !is AiPanelState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onPrimaryColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_playlist_generate_btn")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Compose Guided Dhikr Chain", fontWeight = FontWeight.Bold)
                }

                when (state) {
                    is AiPanelState.Idle -> Unit
                    is AiPanelState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = palette.accent, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Curating authentic adhkar steps...", fontSize = 12.5.sp, color = palette.textSecondary)
                        }
                    }
                    is AiPanelState.Error -> {
                        Text(text = state.message, fontSize = 12.sp, color = palette.textSecondary)
                    }
                    is AiPanelState.Success -> {
                        val draft = state.data
                        SacredGlassCard(palette = palette, emphasized = true, cornerRadius = 18.dp) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = draft.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                                if (draft.intentionNote.isNotBlank()) {
                                    Text(
                                        text = draft.intentionNote,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = palette.textPrimary
                                    )
                                }
                                draft.steps.forEachIndexed { idx, step ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = palette.surface.copy(alpha = 0.78f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Step ${idx + 1}",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.accent
                                                )
                                                Text(
                                                    text = "${step.targetCount}× Beads",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = headingColor
                                                )
                                            }
                                            Text(
                                                text = step.arabicText,
                                                fontFamily = ArabicCalligraphyFontFamily,
                                                fontSize = 18.sp,
                                                lineHeight = 28.sp,
                                                color = headingColor,
                                                textAlign = TextAlign.Right,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = step.transliteration,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = step.englishTranslation,
                                                fontSize = 11.sp,
                                                color = palette.textSecondary
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onLaunch(draft, false) },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Recite Now", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onLaunch(draft, true) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = palette.onPrimaryColor
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Save & Recite", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoScanDhikrDialog(
    state: AiPanelState<ScannedDhikrDraft>,
    palette: AppThemeStyle,
    onPickAnotherPhoto: () -> Unit,
    onSave: (ScannedDhikrDraft, startReciting: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary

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
                .heightIn(max = 600.dp)
                .testTag("photo_scan_dhikr_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Photo-to-Dhikr Card",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = headingColor
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                when (state) {
                    is AiPanelState.Idle -> {
                        Text(
                            text = "Select a photo of a prayer book, masjid plaque, or dua card to turn it into a playable Tasbih prayer card.",
                            fontSize = 12.5.sp,
                            color = palette.textSecondary
                        )
                        Button(
                            onClick = onPickAnotherPhoto,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.onPrimaryColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Choose Photo", fontWeight = FontWeight.Bold)
                        }
                    }
                    is AiPanelState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 22.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(color = palette.accent, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Reading Arabic & extracting dhikr...", fontSize = 12.5.sp, color = palette.textSecondary)
                        }
                    }
                    is AiPanelState.Error -> {
                        Text(text = state.message, fontSize = 12.5.sp, color = palette.textSecondary)
                        OutlinedButton(onClick = onPickAnotherPhoto, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("Choose Another Photo")
                        }
                    }
                    is AiPanelState.Success -> {
                        val draft = state.data
                        var arabic by remember(draft) { mutableStateOf(draft.arabicText) }
                        var translit by remember(draft) { mutableStateOf(draft.transliteration) }
                        var meaning by remember(draft) { mutableStateOf(draft.englishTranslation) }
                        var targetText by remember(draft) { mutableStateOf(draft.suggestedTarget.toString()) }

                        if (draft.sourceNote.isNotBlank()) {
                            Text(
                                text = draft.sourceNote,
                                fontSize = 11.5.sp,
                                color = palette.accent
                            )
                        }

                        OutlinedTextField(
                            value = arabic,
                            onValueChange = { arabic = it },
                            label = { Text("Arabic Text") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = translit,
                            onValueChange = { translit = it },
                            label = { Text("Transliteration *") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = meaning,
                            onValueChange = { meaning = it },
                            label = { Text("English Meaning") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { targetText = it.filter(Char::isDigit).take(4) },
                            label = { Text("Suggested Count") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val edited = draft.copy(
                                        arabicText = arabic,
                                        transliteration = translit.ifBlank { draft.transliteration },
                                        englishTranslation = meaning,
                                        suggestedTarget = targetText.toIntOrNull() ?: draft.suggestedTarget
                                    )
                                    onSave(edited, false)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save Only", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val edited = draft.copy(
                                        arabicText = arabic,
                                        transliteration = translit.ifBlank { draft.transliteration },
                                        englishTranslation = meaning,
                                        suggestedTarget = targetText.toIntOrNull() ?: draft.suggestedTarget
                                    )
                                    onSave(edited, true)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.onPrimaryColor
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Save & Recite", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        TextButton(
                            onClick = onPickAnotherPhoto,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text("Pick a Different Photo", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
