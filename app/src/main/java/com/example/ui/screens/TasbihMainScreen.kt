package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AthkarType
import com.example.ui.components.BeadCraftPreview
import com.example.ui.components.BeadDesign
import com.example.ui.components.BeadMaterial
import com.example.ui.components.BeadTension
import com.example.ui.components.DraggablePrayerBeads
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.viewmodel.TasbihViewModel
import com.example.util.HapticIntensity
import com.example.util.SoundEffectType
import kotlin.math.abs

private enum class SpiritualDayPhase(
    val label: String,
    val icon: ImageVector,
    val athkarType: AthkarType,
    val athkarLabel: String,
    val dayOverlayTop: Color
) {
    DAWN_MORNING(
        label = "Morning Noor",
        icon = Icons.Default.WbTwilight,
        athkarType = AthkarType.MORNING,
        athkarLabel = "Morning Adhkar",
        dayOverlayTop = Color(0xFFFFF8E8)
    ),
    MIDDAY_DUHA(
        label = "Midday Light",
        icon = Icons.Default.WbSunny,
        athkarType = AthkarType.MORNING,
        athkarLabel = "Morning Adhkar",
        dayOverlayTop = Color(0xFFFAF7F0)
    ),
    AFTERNOON_EVENING(
        label = "Evening Noor",
        icon = Icons.Default.NightsStay,
        athkarType = AthkarType.EVENING,
        athkarLabel = "Evening Adhkar",
        dayOverlayTop = Color(0xFFFBF3E6)
    ),
    NIGHT_TRANQUILITY(
        label = "Night Calm",
        icon = Icons.Default.Bedtime,
        athkarType = AthkarType.SLEEP,
        athkarLabel = "Sleep Adhkar",
        dayOverlayTop = Color(0xFFF6F4EE)
    );

    companion object {
        fun fromHour(hour: Int): SpiritualDayPhase = when (hour) {
            in 4..11 -> DAWN_MORNING
            in 12..14 -> MIDDAY_DUHA
            in 15..19 -> AFTERNOON_EVENING
            else -> NIGHT_TRANQUILITY
        }
    }
}

private fun glassStroke(palette: AppThemeStyle, emphasized: Boolean = false): BorderStroke {
    val topAlpha = if (emphasized) 0.72f else if (palette.isDark) 0.44f else 0.58f
    val bottomAlpha = if (emphasized) 0.28f else 0.14f
    return BorderStroke(
        width = if (emphasized) 1.25.dp else 1.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.accentLight.copy(alpha = topAlpha),
                palette.cardBorder.copy(alpha = bottomAlpha)
            )
        )
    )
}

@Composable
fun TasbihMainScreen(
    viewModel: TasbihViewModel,
    onNavigateToLibrary: () -> Unit,
    onOpenAthkarReader: (AthkarType) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedDhikr by viewModel.selectedDhikr.collectAsState()
    val allDhikrs by viewModel.allDhikrs.collectAsState()
    val currentDhikr = selectedDhikr ?: allDhikrs.firstOrNull()

    val currentCount by viewModel.currentCount.collectAsState()
    val lapsCompleted by viewModel.lapsCompleted.collectAsState()
    val targetCount by viewModel.targetCount.collectAsState()
    val todayTotal by viewModel.todayTotal.collectAsState()

    val isSalahSetMode by viewModel.isSalahSetMode.collectAsState()
    val salahSetStage by viewModel.salahSetStage.collectAsState()
    val activePlaylist by viewModel.activePlaylist.collectAsState()
    val playlistSteps by viewModel.activePlaylistSteps.collectAsState()
    val playlistStepIdx by viewModel.activePlaylistStepIndex.collectAsState()

    val isInGuidedPlaylist = activePlaylist != null && playlistSteps.isNotEmpty()
    val currentPlaylistStep = if (isInGuidedPlaylist) {
        playlistSteps.getOrNull(playlistStepIdx.coerceIn(0, playlistSteps.lastIndex))
    } else null
    val playlistTotalCount = remember(playlistSteps) { playlistSteps.sumOf { it.targetCount } }
    val playlistCompletedBeforeCurrent = remember(playlistSteps, playlistStepIdx) {
        playlistSteps.take(playlistStepIdx).sumOf { it.targetCount }
    }
    val setCumulativeCount = playlistCompletedBeforeCurrent + currentCount

    val dailyGoalTarget by viewModel.dailyGoalTarget.collectAsState()
    val isFocusMode by viewModel.isFocusMode.collectAsState()
    val noorRippleEnabled by viewModel.noorRippleEnabled.collectAsState()
    val beadPullSequence by viewModel.beadPullSequence.collectAsState()
    val milestoneBanner by viewModel.milestoneBanner.collectAsState()

    var showGoalDialog by remember { mutableStateOf(false) }

    val dailyGoalProgressRaw = if (dailyGoalTarget > 0) {
        (todayTotal.toFloat() / dailyGoalTarget.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val dailyGoalSweep by animateFloatAsState(
        targetValue = dailyGoalProgressRaw * 360f,
        animationSpec = tween(durationMillis = 500),
        label = "daily_goal_sweep"
    )
    val lapTarget = currentPlaylistStep?.targetCount ?: targetCount
    val lapFraction = if (lapTarget > 0) (currentCount.toFloat() / lapTarget.toFloat()).coerceIn(0f, 1f) else 0f
    val lapRingSweep by animateFloatAsState(
        targetValue = lapFraction * 360f,
        animationSpec = tween(durationMillis = 320),
        label = "lap_ring_sweep"
    )

    val focusVeilAlpha by animateFloatAsState(
        targetValue = if (isFocusMode) 0.62f else 0f,
        animationSpec = tween(durationMillis = 320),
        label = "focus_veil_alpha"
    )

    val palette = LocalTasbihPalette.current
    val isNightMode by viewModel.isNightMode.collectAsState()
    val beadMaterial by viewModel.beadMaterial.collectAsState()
    val beadDesign by viewModel.beadDesign.collectAsState()
    val beadTension by viewModel.beadTension.collectAsState()
    val singleBeadLock by viewModel.singleBeadLock.collectAsState()
    val soundType by viewModel.soundType.collectAsState()
    val hapticIntensity by viewModel.hapticIntensity.collectAsState()
    var showBeadStudioSheet by remember { mutableStateOf(false) }

    val currentHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val dayPhase = remember(currentHour) { SpiritualDayPhase.fromHour(currentHour) }

    if (showGoalDialog) {
        DailyGoalTargetDialog(
            currentGoal = dailyGoalTarget,
            onDismiss = { showGoalDialog = false },
            onConfirm = { newGoal ->
                viewModel.setDailyGoalTarget(newGoal)
                showGoalDialog = false
            }
        )
    }

    if (showBeadStudioSheet) {
        BeadStudioBottomSheet(
            palette = palette,
            isNightMode = isNightMode,
            selectedMaterial = beadMaterial,
            selectedDesign = beadDesign,
            selectedTension = beadTension,
            singleBeadLock = singleBeadLock,
            selectedSound = soundType,
            selectedHaptic = hapticIntensity,
            noorRippleEnabled = noorRippleEnabled,
            onSelectMaterial = { viewModel.setBeadMaterial(it) },
            onSelectDesign = { viewModel.setBeadDesign(it) },
            onSelectTension = { viewModel.setBeadTension(it) },
            onToggleSingleBeadLock = { viewModel.setSingleBeadLock(it) },
            onSelectSound = { viewModel.setSoundType(it) },
            onSelectHaptic = { viewModel.setHapticIntensity(it) },
            onToggleNoorRipple = { viewModel.setNoorRippleEnabled(it) },
            onDismiss = { showBeadStudioSheet = false }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        val isCompactHeight = maxHeight < 500.dp

        // Sanctuary Theme Artwork Background
        Image(
            painter = painterResource(id = palette.backgroundRes),
            contentDescription = "${palette.title} sanctuary background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = palette.backgroundArtAlpha
        )
        // Atmospheric spatial vignette + subtle radial center stage illumination
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (palette.isDark) {
                            listOf(
                                palette.background.copy(alpha = 0.72f),
                                palette.background.copy(alpha = 0.28f),
                                palette.background.copy(alpha = 0.74f)
                            )
                        } else {
                            listOf(
                                palette.background.copy(alpha = 0.74f),
                                dayPhase.dayOverlayTop.copy(alpha = 0.34f),
                                palette.surfaceVariant.copy(alpha = 0.72f)
                            )
                        }
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val auraCenter = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.62f)
            val auraRadius = size.width * 0.72f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = if (isNightMode) 0.14f else 0.08f),
                        palette.secondaryAccent.copy(alpha = if (isNightMode) 0.06f else 0.03f),
                        Color.Transparent
                    ),
                    center = auraCenter,
                    radius = auraRadius
                ),
                radius = auraRadius,
                center = auraCenter
            )
        }

        // Dim Night Focus Mode serene translucent veil
        if (focusVeilAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF03060A).copy(alpha = focusVeilAlpha))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = if (isCompactHeight) 2.dp else 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Sleek Glass Top Spatial HUD Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Daily Goal Telemetry Pill
                val goalDone = todayTotal >= dailyGoalTarget && dailyGoalTarget > 0
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface.copy(alpha = if (isFocusMode) 0.56f else 0.68f),
                    border = glassStroke(palette, emphasized = goalDone),
                    modifier = Modifier
                        .clickable { showGoalDialog = true }
                        .testTag("today_count_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(22.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = palette.cardBorder.copy(alpha = 0.48f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = palette.accent,
                                    startAngle = -90f,
                                    sweepAngle = dailyGoalSweep,
                                    useCenter = false,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            if (goalDone) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Daily Goal Reached",
                                    tint = palette.accent,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$todayTotal",
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isNightMode) palette.accentLight else palette.textPrimary
                        )
                        Text(
                            text = "/$dailyGoalTarget",
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            fontSize = 11.sp,
                            color = palette.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Dim Night Focus Glass Pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isFocusMode) palette.accent else palette.surface.copy(alpha = 0.68f),
                        border = glassStroke(palette, emphasized = isFocusMode),
                        modifier = Modifier
                            .clickable { viewModel.setFocusMode(!isFocusMode) }
                            .testTag("focus_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isFocusMode) Icons.Default.Visibility else Icons.Default.NightsStay,
                                contentDescription = if (isFocusMode) "Exit Night Focus" else "Dim Night Focus",
                                tint = if (isFocusMode) palette.onPrimaryColor else palette.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isFocusMode) "Exit Focus" else "Focus",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isFocusMode) palette.onPrimaryColor else palette.textPrimary
                            )
                        }
                    }

                    // Quick Sanctuary Day/Night Switcher
                    AnimatedVisibility(visible = !isFocusMode) {
                        FilledTonalButton(
                            onClick = { viewModel.setNightMode(!isNightMode) },
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(
                                horizontal = if (isCompactHeight) 10.dp else 12.dp,
                                vertical = if (isCompactHeight) 3.dp else 6.dp
                            ),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (isNightMode) palette.accent else palette.surface.copy(alpha = 0.78f),
                                contentColor = if (isNightMode) palette.onPrimaryColor else palette.textPrimary
                            ),
                            border = glassStroke(palette, emphasized = isNightMode),
                            modifier = Modifier
                                .then(if (isCompactHeight) Modifier.heightIn(max = 34.dp) else Modifier)
                                .testTag("night_mode_toggle")
                        ) {
                            Icon(
                                imageVector = if (isNightMode) Icons.Default.Bedtime else Icons.Default.LightMode,
                                contentDescription = "Toggle Night Mode",
                                modifier = Modifier.size(14.dp),
                                tint = if (isNightMode) palette.onPrimaryColor else palette.accent
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = palette.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isNightMode) palette.onPrimaryColor else palette.textPrimary
                            )
                        }
                    }
                }
            }

            // 2. Compact Spatial Quick Actions (Adhkar & After-Salah Set)
            AnimatedVisibility(
                visible = !isFocusMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = if (isCompactHeight) 1.dp else 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Time-Aware Daily Adhkar Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surface.copy(alpha = 0.64f),
                        border = glassStroke(palette),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenAthkarReader(dayPhase.athkarType) }
                            .testTag("daily_athkar_shortcut")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = if (isCompactHeight) 4.dp else 7.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Icon(
                                    imageVector = dayPhase.icon,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = dayPhase.athkarLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isNightMode) palette.accentLight else palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // After-Salah Guided Set Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSalahSetMode) {
                            palette.accent
                        } else {
                            palette.surface.copy(alpha = 0.64f)
                        },
                        border = glassStroke(palette, emphasized = isSalahSetMode),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                if (isSalahSetMode) {
                                    viewModel.exitSalahSetMode()
                                } else {
                                    viewModel.startSalahSetMode()
                                }
                            }
                            .testTag("start_salah_set_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = if (isCompactHeight) 4.dp else 7.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = if (isSalahSetMode) palette.onPrimaryColor else palette.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSalahSetMode) "Set ${salahSetStage.stepIndex}/4" else "After-Salah",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSalahSetMode) {
                                        palette.onPrimaryColor
                                    } else {
                                        if (isNightMode) palette.accentLight else palette.textPrimary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (isInGuidedPlaylist) "Exit" else "33×3",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSalahSetMode) palette.onPrimaryColor else palette.accent,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }

            // 3. Spatial Glassmorphic Dhikr Header Card
            var dhikrSwipeAccumulator by remember { mutableFloatStateOf(0f) }
            Card(
                onClick = {
                    if (!isInGuidedPlaylist) {
                        onNavigateToLibrary()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
                    .pointerInput(isInGuidedPlaylist) {
                        detectHorizontalDragGestures(
                            onDragStart = { dhikrSwipeAccumulator = 0f },
                            onDragEnd = {
                                if (dhikrSwipeAccumulator < -40f) {
                                    viewModel.selectNextDhikr()
                                } else if (dhikrSwipeAccumulator > 40f) {
                                    viewModel.selectPreviousDhikr()
                                }
                                dhikrSwipeAccumulator = 0f
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                if (abs(dragAmount) > 2f) {
                                    change.consume()
                                    dhikrSwipeAccumulator += dragAmount
                                }
                            }
                        )
                    }
                    .testTag("current_dhikr_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = palette.surface.copy(alpha = if (isFocusMode) 0.56f else 0.68f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = glassStroke(palette, emphasized = isFocusMode)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = if (isCompactHeight) 6.dp else 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isCompactHeight || isInGuidedPlaylist) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.primaryContainer.copy(alpha = if (isNightMode) 0.68f else 0.72f)
                            ) {
                                Text(
                                    text = if (isInGuidedPlaylist) {
                                        "${activePlaylist?.name ?: "Playlist"} • ${playlistStepIdx + 1}/${playlistSteps.size}"
                                    } else {
                                        (currentDhikr?.category ?: "Daily").uppercase()
                                    },
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNightMode) palette.accentLight else palette.textPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }

                            if (isInGuidedPlaylist) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isNightMode) Color(0xFF421C1C) else Color(0xFFFDE8E8),
                                    modifier = Modifier
                                        .clickable { viewModel.exitPlaylistMode() }
                                        .testTag("exit_playlist_chip")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Exit Playlist",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNightMode) Color(0xFFFFB4B4) else Color(0xFFC62828)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = null,
                                            tint = if (isNightMode) Color(0xFFFFB4B4) else Color(0xFFC62828),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            } else if (!isFocusMode) {
                                Text(
                                    text = "SWIPE OR TAP",
                                    fontSize = 9.5.sp,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textSecondary.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isInGuidedPlaylist) {
                            IconButton(
                                onClick = { viewModel.selectPreviousDhikr() },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("dhikr_prev_arrow")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Previous Dhikr",
                                    tint = palette.accent.copy(alpha = 0.9f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val activeArabic = currentPlaylistStep?.arabicText ?: (currentDhikr?.arabicText ?: "سُبْحَانَ اللَّهِ")
                            val activeTranslit = currentPlaylistStep?.transliteration ?: (currentDhikr?.transliteration ?: "SubhanAllah")
                            val activeTranslation = currentPlaylistStep?.englishTranslation ?: (currentDhikr?.englishTranslation ?: "Glory be to Allah")
                            val isCompactArabic = activeArabic.length > 48 || isCompactHeight

                            Text(
                                text = activeArabic,
                                fontFamily = ArabicCalligraphyFontFamily,
                                fontSize = if (isCompactHeight) 17.sp else if (isCompactArabic) 21.sp else 28.sp,
                                fontWeight = FontWeight.Normal,
                                color = if (isNightMode || isFocusMode) palette.accentLight else palette.textPrimary,
                                textAlign = TextAlign.Center,
                                lineHeight = if (isCompactHeight) 22.sp else if (isCompactArabic) 33.sp else 42.sp
                            )

                            Spacer(modifier = Modifier.height(if (isCompactHeight) 1.dp else 3.dp))

                            Text(
                                text = activeTranslit,
                                fontSize = if (isCompactHeight) 12.sp else if (activeTranslit.length > 48) 12.5.sp else 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isNightMode || isFocusMode) Color.White.copy(alpha = 0.92f) else palette.accent,
                                textAlign = TextAlign.Center,
                                maxLines = if (isCompactHeight) 1 else 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (!isCompactHeight) {
                                Text(
                                    text = activeTranslation,
                                    fontSize = 11.5.sp,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (!isInGuidedPlaylist) {
                            IconButton(
                                onClick = { viewModel.selectNextDhikr() },
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("dhikr_next_arrow")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Next Dhikr",
                                    tint = palette.accent.copy(alpha = 0.9f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Target Selector / Guided Playlist Stepper + Sleek Telemetry Counter Capsule
            if (isInGuidedPlaylist) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .testTag("playlist_stepper_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    playlistSteps.forEachIndexed { idx, step ->
                        val isCurrent = idx == playlistStepIdx
                        val isPast = idx < playlistStepIdx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isCurrent -> palette.accent
                                isPast -> palette.primaryContainer
                                else -> palette.surface.copy(alpha = 0.65f)
                            },
                            border = glassStroke(palette, emphasized = isCurrent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isPast) "Done ${idx + 1}" else if (isCurrent) "${idx + 1} (${step.targetCount})" else "${idx + 1}",
                                fontSize = 11.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                color = when {
                                    isCurrent -> palette.onPrimaryColor
                                    isPast -> if (isNightMode) palette.accentLight else palette.textPrimary
                                    else -> palette.textSecondary.copy(alpha = 0.72f)
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp)
                            )
                        }
                    }
                }
            } else {
                AnimatedVisibility(
                    visible = !isFocusMode,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = if (isCompactHeight) 1.dp else 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(33, 99, 100, 0).forEach { target ->
                            val isSelected = targetCount == target
                            val label = if (target == 0) "Free ∞" else "$target"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    palette.accent
                                } else {
                                    palette.surface.copy(alpha = 0.60f)
                                },
                                border = glassStroke(palette, emphasized = isSelected),
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clickable { viewModel.setTargetCount(target) }
                                    .testTag("target_chip_$target")
                            ) {
                                Text(
                                    text = label,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.onPrimaryColor else palette.textPrimary.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(
                                        horizontal = 11.dp,
                                        vertical = if (isCompactHeight) 2.dp else 4.dp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Futuristic Telemetry Counter Capsule with Live Radial Progress
            Surface(
                onClick = { viewModel.onBeadPulled() },
                shape = RoundedCornerShape(26.dp),
                color = palette.surface.copy(alpha = if (isFocusMode) 0.58f else 0.70f),
                border = glassStroke(palette, emphasized = true),
                modifier = Modifier
                    .padding(vertical = if (isCompactHeight) 1.dp else 2.dp)
                    .testTag("center_counter_button")
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (isCompactHeight) 14.dp else 18.dp,
                        vertical = if (isCompactHeight) 3.dp else 6.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (lapTarget > 0) {
                        Box(
                            modifier = Modifier.size(if (isCompactHeight) 26.dp else 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = palette.cardBorder.copy(alpha = 0.42f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = palette.accent,
                                    startAngle = -90f,
                                    sweepAngle = lapRingSweep,
                                    useCenter = false,
                                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${(lapFraction * 100).toInt()}%",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNightMode) palette.accentLight else palette.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                    }

                    Text(
                        text = "$currentCount",
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        fontSize = if (isCompactHeight) 24.sp else 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isNightMode || isFocusMode) palette.accentLight else palette.textPrimary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isInGuidedPlaylist) {
                                "/ ${currentPlaylistStep?.targetCount ?: targetCount}"
                            } else if (targetCount > 0) {
                                "/ $targetCount"
                            } else {
                                "OPEN"
                            },
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                        if (isInGuidedPlaylist) {
                            Text(
                                text = "Set: $setCumulativeCount/$playlistTotalCount",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        } else if (lapsCompleted > 0) {
                            Text(
                                text = "Laps: $lapsCompleted",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                        }
                    }
                }
            }

            // Non-blocking Milestone Celebration Banner
            AnimatedVisibility(
                visible = milestoneBanner != null,
                enter = fadeIn(tween(220)) + expandVertically(),
                exit = fadeOut(tween(260)) + shrinkVertically()
            ) {
                milestoneBanner?.let { banner ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (banner.isMajor) palette.accent else palette.primaryContainer.copy(alpha = 0.92f),
                        border = glassStroke(palette, emphasized = true),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .testTag("milestone_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (banner.isMajor) palette.onPrimaryColor else palette.accentLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = banner.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (banner.isMajor) palette.onPrimaryColor else palette.textPrimary
                                )
                                Text(
                                    text = banner.subtitle,
                                    fontSize = 10.sp,
                                    color = if (banner.isMajor) palette.onPrimaryColor.copy(alpha = 0.88f) else palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 5. Hero 3D Orbital Prayer Beads Stage
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                DraggablePrayerBeads(
                    currentCount = currentCount,
                    targetCount = lapTarget,
                    material = beadMaterial,
                    design = beadDesign,
                    tension = beadTension,
                    singleBeadLock = singleBeadLock,
                    isNightMode = isNightMode,
                    noorRippleEnabled = noorRippleEnabled,
                    cordColor = palette.cordColor,
                    themeAccent = palette.accent,
                    themeAccentLight = palette.accentLight,
                    beadPullSeq = beadPullSequence,
                    onBeadPulled = { viewModel.onBeadPulled() },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("draggable_prayer_beads")
                )
            }

            // 6. Sleek Tactile Lock & Tension Strip
            AnimatedVisibility(
                visible = !isFocusMode && !isCompactHeight,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (singleBeadLock) {
                            palette.accent.copy(alpha = if (isNightMode) 0.24f else 0.16f)
                        } else {
                            palette.surface.copy(alpha = 0.62f)
                        },
                        border = glassStroke(palette, emphasized = singleBeadLock),
                        modifier = Modifier
                            .clickable { viewModel.setSingleBeadLock(!singleBeadLock) }
                            .testTag("single_bead_lock_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = if (singleBeadLock) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = null,
                                tint = if (singleBeadLock) {
                                    if (isNightMode) palette.accentLight else palette.accent
                                } else palette.textSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (singleBeadLock) "1-Bead Lock" else "Free Glide",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (singleBeadLock) {
                                    if (isNightMode) palette.accentLight else palette.accent
                                } else palette.textSecondary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(
                            BeadTension.LIGHT to "Light",
                            BeadTension.STANDARD to "Standard",
                            BeadTension.FIRM to "Firm"
                        ).forEach { (t, label) ->
                            val isSelected = beadTension == t
                            Surface(
                                shape = RoundedCornerShape(11.dp),
                                color = if (isSelected) palette.accent else palette.surface.copy(alpha = 0.62f),
                                border = glassStroke(palette, emphasized = isSelected),
                                modifier = Modifier
                                    .clickable { viewModel.setBeadTension(t) }
                                    .testTag("tension_${label.lowercase()}")
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.onPrimaryColor else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // 7. Sleek Floating Glass Control Dock
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surface.copy(alpha = if (isFocusMode) 0.56f else 0.72f),
                border = glassStroke(palette),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = if (isCompactHeight) 2.dp else 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.undoLastBead() },
                        modifier = Modifier
                            .then(if (isCompactHeight) Modifier.size(36.dp) else Modifier)
                            .testTag("undo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Undo,
                            contentDescription = "Undo last bead",
                            tint = if (isNightMode) palette.accentLight else palette.textPrimary
                        )
                    }

                    Surface(
                        onClick = { showBeadStudioSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        color = palette.primaryContainer.copy(alpha = if (isNightMode) 0.82f else 0.88f),
                        border = glassStroke(palette, emphasized = true),
                        modifier = Modifier.testTag("bead_studio_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = if (isCompactHeight) 5.dp else 7.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BeadCraftPreview(
                                material = beadMaterial,
                                design = beadDesign,
                                isNightMode = isNightMode,
                                modifier = Modifier.size(if (isCompactHeight) 18.dp else 22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = beadMaterial.shortLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isNightMode) palette.accentLight else palette.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Open Bead Studio",
                                tint = palette.accent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.resetCounter() },
                        modifier = Modifier
                            .then(if (isCompactHeight) Modifier.size(36.dp) else Modifier)
                            .testTag("reset_counter_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset counter",
                            tint = if (isNightMode) palette.accentLight else palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyGoalTargetDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var goalInput by remember { mutableStateOf(currentGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daily Dhikr Target", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Set a steady daily goal to illuminate your progress ring across Tasbih and Analytics.",
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(100, 300, 500, 1000).forEach { preset ->
                        val selected = goalInput == preset.toString()
                        OutlinedButton(
                            onClick = { goalInput = preset.toString() },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("goal_preset_$preset"),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$preset",
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it.filter { ch -> ch.isDigit() }.take(5) },
                    label = { Text("Custom Daily Goal (10 – 10,000)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_daily_goal_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = (goalInput.toIntOrNull() ?: currentGoal).coerceIn(10, 10000)
                    onConfirm(parsed)
                },
                modifier = Modifier.testTag("save_daily_goal_btn")
            ) {
                Text("Save Target")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun BeadStudioBottomSheet(
    palette: AppThemeStyle,
    isNightMode: Boolean,
    selectedMaterial: BeadMaterial,
    selectedDesign: BeadDesign,
    selectedTension: BeadTension,
    singleBeadLock: Boolean,
    selectedSound: SoundEffectType,
    selectedHaptic: HapticIntensity,
    noorRippleEnabled: Boolean,
    onSelectMaterial: (BeadMaterial) -> Unit,
    onSelectDesign: (BeadDesign) -> Unit,
    onSelectTension: (BeadTension) -> Unit,
    onToggleSingleBeadLock: (Boolean) -> Unit,
    onSelectSound: (SoundEffectType) -> Unit,
    onSelectHaptic: (HapticIntensity) -> Unit,
    onToggleNoorRipple: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            val maxSheetHeight = (maxHeight * 0.88f).coerceAtMost(560.dp)
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = palette.surface.copy(alpha = 0.97f),
                border = glassStroke(palette, emphasized = true),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxSheetHeight)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("bead_studio_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(38.dp)
                            .height(4.dp)
                            .background(palette.cardBorder.copy(alpha = 0.7f), CircleShape)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            BeadCraftPreview(
                                material = selectedMaterial,
                                design = selectedDesign,
                                isNightMode = isNightMode,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "3D Bead Studio",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNightMode) palette.accentLight else palette.textPrimary
                                )
                                Text(
                                    text = "${selectedMaterial.displayName} • ${selectedDesign.title}",
                                    fontSize = 11.5.sp,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("bead_studio_done_btn")
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold, color = palette.accent)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

            // 1. Bead Material Row
            Text(
                text = "Stone & Wood Material",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textSecondary
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(BeadMaterial.entries) { mat ->
                    val isSelected = mat == selectedMaterial
                    Surface(
                        onClick = { onSelectMaterial(mat) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) palette.primaryContainer else palette.surfaceVariant.copy(alpha = 0.55f),
                        border = glassStroke(palette, emphasized = isSelected),
                        modifier = Modifier.testTag("studio_material_${mat.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .width(78.dp)
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BeadCraftPreview(
                                material = mat,
                                design = selectedDesign,
                                isNightMode = isNightMode,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = mat.shortLabel,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected && isNightMode) palette.accentLight else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. Bead Engraving Craft Row
            Text(
                text = "Islamic Bead Craft",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textSecondary
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(BeadDesign.entries) { craft ->
                    val isSelected = craft == selectedDesign
                    Surface(
                        onClick = { onSelectDesign(craft) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) palette.primaryContainer else palette.surfaceVariant.copy(alpha = 0.55f),
                        border = glassStroke(palette, emphasized = isSelected),
                        modifier = Modifier.testTag("studio_design_${craft.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .width(92.dp)
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            BeadCraftPreview(
                                material = selectedMaterial,
                                design = craft,
                                isNightMode = isNightMode,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = craft.title.substringBefore(" "),
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected && isNightMode) palette.accentLight else palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Acoustic Feedback & Noor Ripple
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bead Sound",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(
                        SoundEffectType.WOOD_CLICK to "Wood",
                        SoundEffectType.CRYSTAL_CLICK to "Crystal",
                        SoundEffectType.PEARL_TAP to "Pearl",
                        SoundEffectType.SOFT_CHIME to "Chime",
                        SoundEffectType.MUTE to "Mute"
                    ).forEach { (sfx, label) ->
                        val active = selectedSound == sfx
                        Surface(
                            onClick = { onSelectSound(sfx) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) palette.accent else palette.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.testTag("studio_sound_${sfx.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.onPrimaryColor else palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Haptics",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(
                        HapticIntensity.OFF to "Off",
                        HapticIntensity.MILD to "Mild",
                        HapticIntensity.MEDIUM to "Medium",
                        HapticIntensity.STRONG to "Strong"
                    ).forEach { (haptic, label) ->
                        val active = selectedHaptic == haptic
                        Surface(
                            onClick = { onSelectHaptic(haptic) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) palette.accent else palette.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.onPrimaryColor else palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Cord Tension & 1-Bead Lock
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cord Tension",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(
                        BeadTension.LIGHT to "Light",
                        BeadTension.STANDARD to "Standard",
                        BeadTension.FIRM to "Firm"
                    ).forEach { (tension, label) ->
                        val active = selectedTension == tension
                        Surface(
                            onClick = { onSelectTension(tension) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) palette.accent else palette.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) palette.onPrimaryColor else palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Single-Bead Lock",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Prevent accidental multi-bead skips on fast swipes",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
                Switch(
                    checked = singleBeadLock,
                    onCheckedChange = onToggleSingleBeadLock
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Noor Ripple Effect",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Luminous 3D halo pulse on every bead pull",
                        fontSize = 11.sp,
                        color = palette.textSecondary
                    )
                }
                    Switch(
                        checked = noorRippleEnabled,
                        onCheckedChange = onToggleNoorRipple
                    )
                }
                    }
                }
            }
        }
    }
}
