package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AthkarItem
import com.example.data.model.AthkarRepository
import com.example.data.model.AthkarType
import com.example.ui.components.TafakkurReflectionDialog
import com.example.ui.components.sacredGlassStroke
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.viewmodel.TasbihViewModel

@Composable
fun AthkarReaderScreen(
    viewModel: TasbihViewModel,
    initialType: AthkarType = AthkarType.MORNING,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember { mutableStateOf(initialType) }
    val items = AthkarRepository.forType(selectedType)

    var currentIndex by remember(selectedType) { mutableIntStateOf(0) }
    var currentItemCount by remember(currentIndex, selectedType) { mutableIntStateOf(0) }
    var showVirtue by remember { mutableStateOf(false) }
    var isCompletedSession by remember { mutableStateOf(false) }
    var swipeAccumulator by remember { mutableFloatStateOf(0f) }

    val palette = LocalTasbihPalette.current
    val isNightMode = palette.isDark
    val headingColor = if (isNightMode) palette.accentLight else palette.textPrimary
    val soundType by viewModel.soundType.collectAsState()
    val hapticIntensity by viewModel.hapticIntensity.collectAsState()
    val milestoneChimeEnabled by viewModel.milestoneChimeEnabled.collectAsState()
    val noorRippleEnabled by viewModel.noorRippleEnabled.collectAsState()
    val reflectionState by viewModel.reflectionState.collectAsState()
    var showReflectDialog by remember { mutableStateOf(false) }

    val tapRipples = remember { mutableStateListOf<Animatable<Float, *>>() }
    val rippleScope = rememberCoroutineScope()

    BackHandler {
        if (isCompletedSession) {
            isCompletedSession = false
        } else {
            onBack()
        }
    }

    val currentItem = items.getOrElse(currentIndex) { items.first() }
    val target = currentItem.targetCount
    val isItemDone = currentItemCount >= target

    if (showReflectDialog) {
        TafakkurReflectionDialog(
            title = currentItem.transliteration,
            arabic = currentItem.arabicText,
            reflectionState = reflectionState,
            palette = palette,
            onRetry = {
                viewModel.reflectOnDhikr(
                    title = currentItem.transliteration,
                    arabic = currentItem.arabicText,
                    translation = currentItem.englishTranslation,
                    reference = currentItem.reference
                )
            },
            onDismiss = {
                viewModel.clearReflection()
                showReflectDialog = false
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Image(
            painter = painterResource(id = palette.backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = if (isNightMode) 0.24f else 0.17f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("athkar_reader_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = headingColor
                    )
                }

                // Morning / Evening / Sleep Selector Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface.copy(alpha = 0.92f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.cardBorder)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        AthkarType.entries.forEach { type ->
                            val isSelected = selectedType == type
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) palette.accent else Color.Transparent,
                                modifier = Modifier
                                    .clickable {
                                        selectedType = type
                                        currentIndex = 0
                                        currentItemCount = 0
                                        isCompletedSession = false
                                    }
                                    .testTag("athkar_tab_${type.name.lowercase()}")
                            ) {
                                Text(
                                    text = type.shortLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    color = if (isSelected) palette.onPrimaryColor else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("${selectedType.titleEnglish}  ")
                        withStyle(
                            SpanStyle(
                                fontFamily = ArabicCalligraphyFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal
                            )
                        ) {
                            append(selectedType.titleArabic)
                        }
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = headingColor
                )
                Text(
                    text = "${currentIndex + 1} of ${items.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { (currentIndex + (if (isItemDone) 1f else currentItemCount.toFloat() / target)) / items.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = palette.accent,
                trackColor = palette.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (isCompletedSession) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.96f)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, palette.accent)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.accent,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = palette.onPrimaryColor,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Alhamdulillah!",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "You have completed your ${selectedType.titleEnglish}.",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (selectedType == AthkarType.SLEEP) {
                                    "May Allah grant you peaceful rest, angelic protection through the night, and awaken you in faith and strength."
                                } else {
                                    "May Allah place you under His divine protection, illuminate your heart with tranquility, and accept every word of your remembrance."
                                },
                                fontSize = 13.sp,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = onBack,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Return to Tasbih",
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onPrimaryColor
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pointerInput(currentIndex, selectedType) {
                            detectHorizontalDragGestures(
                                onDragStart = { swipeAccumulator = 0f },
                                onDragEnd = {
                                    if (swipeAccumulator < -40f) {
                                        if (currentIndex < items.size - 1) {
                                            currentIndex += 1
                                            currentItemCount = 0
                                        } else {
                                            isCompletedSession = true
                                            if (milestoneChimeEnabled) {
                                                viewModel.audioHapticManager.playMilestoneChime()
                                            }
                                        }
                                    } else if (swipeAccumulator > 40f) {
                                        if (currentIndex > 0) {
                                            currentIndex -= 1
                                            currentItemCount = 0
                                        }
                                    }
                                    swipeAccumulator = 0f
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    if (kotlin.math.abs(dragAmount) > 2f) {
                                        change.consume()
                                        swipeAccumulator += dragAmount
                                    }
                                }
                            )
                        },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.surface.copy(alpha = 0.94f)),
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, palette.cardBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = currentItem.arabicText,
                                fontFamily = ArabicCalligraphyFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Normal,
                                color = headingColor,
                                textAlign = TextAlign.Right,
                                lineHeight = 42.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = currentItem.transliteration,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isNightMode) palette.accentLight else palette.accent,
                                lineHeight = 19.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = currentItem.englishTranslation,
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.surfaceVariant.copy(alpha = 0.72f))
                                        .clickable { showVirtue = !showVirtue }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Virtue",
                                            tint = palette.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Hadith Virtue",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                    }
                                    Text(
                                        text = if (showVirtue) "▲" else "▼",
                                        fontSize = 10.sp,
                                        color = palette.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = palette.primaryContainer.copy(alpha = 0.85f),
                                    border = sacredGlassStroke(palette),
                                    modifier = Modifier
                                        .clickable {
                                            showReflectDialog = true
                                            viewModel.reflectOnDhikr(
                                                title = currentItem.transliteration,
                                                arabic = currentItem.arabicText,
                                                translation = currentItem.englishTranslation,
                                                reference = currentItem.reference
                                            )
                                        }
                                        .testTag("athkar_reflect_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "Meaning and Tafakkur",
                                            tint = palette.accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Tafakkur",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                    }
                                }
                            }

                            if (showVirtue) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.background.copy(alpha = 0.65f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = currentItem.virtue,
                                        fontSize = 11.sp,
                                        color = palette.textSecondary,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentItem.reference,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.accent
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isItemDone) palette.primaryContainer else palette.surfaceVariant.copy(alpha = 0.85f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isItemDone) palette.accent else palette.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (!isItemDone) {
                                        viewModel.audioHapticManager.playBeadSound(soundType)
                                        viewModel.audioHapticManager.triggerBeadHaptic(hapticIntensity)

                                        val newC = currentItemCount + 1
                                        currentItemCount = newC
                                        if (noorRippleEnabled) {
                                            while (tapRipples.size >= 3) {
                                                tapRipples.removeAt(0)
                                            }
                                            val wave = Animatable(0f)
                                            tapRipples.add(wave)
                                            rippleScope.launch {
                                                wave.animateTo(
                                                    targetValue = 1f,
                                                    animationSpec = tween(
                                                        durationMillis = 760,
                                                        easing = CubicBezierEasing(0.16f, 0.76f, 0.24f, 1.0f)
                                                    )
                                                )
                                                tapRipples.remove(wave)
                                            }
                                        }
                                        viewModel.onBeadPulled()

                                        if (newC >= target) {
                                            viewModel.audioHapticManager.triggerTargetReachedHaptic()
                                        }
                                    }
                                }
                                .testTag("athkar_tap_counter")
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (tapRipples.isNotEmpty()) {
                                    Canvas(modifier = Modifier.matchParentSize()) {
                                        val origin = Offset(size.width * 0.84f, size.height * 0.5f)
                                        val maxR = size.width * 0.92f
                                        tapRipples.forEach { anim ->
                                            val p = anim.value
                                            val fade = (1f - p) * (1f - p)
                                            val r = 24f + maxR * p
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        palette.accentLight.copy(alpha = 0.24f * fade),
                                                        Color.Transparent
                                                    ),
                                                    center = origin,
                                                    radius = r
                                                ),
                                                radius = r,
                                                center = origin
                                            )
                                            drawCircle(
                                                color = palette.accent.copy(alpha = 0.34f * fade),
                                                radius = r * 0.88f,
                                                center = origin,
                                                style = Stroke(width = 2.0f * (1f - 0.5f * p))
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp, horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (isItemDone) "Complete ✨" else "Tap to Recite",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isItemDone) palette.accent else palette.textPrimary
                                        )
                                        Text(
                                            text = if (isItemDone) "Target reached for this supplication" else "Prescribed: $target time${if (target > 1) "s" else ""}",
                                            fontSize = 11.sp,
                                            color = palette.textSecondary
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "$currentItemCount",
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                        Text(
                                            text = " / $target",
                                            fontSize = 14.sp,
                                            color = palette.textSecondary,
                                            modifier = Modifier.padding(start = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Text(
                    text = "Swipe ◂ ▸ or tap buttons to navigate",
                    fontSize = 11.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentIndex > 0) {
                                currentIndex -= 1
                                currentItemCount = 0
                            }
                        },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("athkar_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prev", fontSize = 12.sp)
                    }

                    IconButton(
                        onClick = { currentItemCount = 0 },
                        modifier = Modifier.testTag("athkar_reset_item_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset this item",
                            tint = palette.textSecondary
                        )
                    }

                    Button(
                        onClick = {
                            if (currentIndex < items.size - 1) {
                                currentIndex += 1
                                currentItemCount = 0
                            } else {
                                isCompletedSession = true
                                if (milestoneChimeEnabled) {
                                    viewModel.audioHapticManager.playMilestoneChime()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("athkar_next_button")
                    ) {
                        Text(
                            text = if (currentIndex < items.size - 1) "Next" else "Finish ✨",
                            fontWeight = FontWeight.Bold,
                            color = palette.onPrimaryColor,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Next",
                            tint = palette.onPrimaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
