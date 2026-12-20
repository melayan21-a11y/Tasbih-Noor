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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AthkarType
import com.example.ui.components.BeadCraftPreview
import com.example.ui.components.BeadDesign
import com.example.ui.components.BeadMaterial
import com.example.ui.components.BeadTension
import com.example.ui.components.DraggablePrayerBeads
import com.example.ui.components.NameOfTheDaySheet
import com.example.ui.components.sacredGlassStroke
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.theme.EditorialSerifFontFamily
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.viewmodel.TasbihViewModel
import com.example.util.HapticIntensity
import com.example.util.SoundEffectType
import kotlin.math.abs

private enum class SpiritualDayPhase(
    val icon: ImageVector,
    val athkarType: AthkarType,
    val athkarShortLabel: String,
    val dayOverlayTop: Color
) {
    DAWN_MORNING(Icons.Default.WbTwilight, AthkarType.MORNING, "Morning", Color(0xFFFFF8E8)),
    MIDDAY_DUHA(Icons.Default.WbSunny, AthkarType.MORNING, "Morning", Color(0xFFFAF7F0)),
    AFTERNOON_EVENING(Icons.Default.NightsStay, AthkarType.EVENING, "Evening", Color(0xFFFBF3E6)),
    NIGHT_TRANQUILITY(Icons.Default.Bedtime, AthkarType.SLEEP, "Sleep", Color(0xFFF6F4EE));

    companion object {
        fun fromHour(hour: Int): SpiritualDayPhase = when (hour) {
            in 4..11 -> DAWN_MORNING
            in 12..14 -> MIDDAY_DUHA
            in 15..19 -> AFTERNOON_EVENING
            else -> NIGHT_TRANQUILITY
        }
    }
}

private fun glassStroke(palette: AppThemeStyle, emphasized: Boolean = false): BorderStroke =
    sacredGlassStroke(palette, emphasized)

@Composable
fun TasbihMainScreen(
    viewModel: TasbihViewModel,
    onNavigateToLibrary: () -> Unit,
    onNavigateToNames: () -> Unit = {},
    onOpenAthkarReader: (AthkarType) -> Unit = {},
    openDailyNameOnLaunch: Boolean = false,
    onDailyNameLaunchHandled: () -> Unit = {},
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
        targetValue = if (isFocusMode) 0.64f else 0f,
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

    val nameOfTheDay by viewModel.nameOfTheDay.collectAsState()
    val inspectedAllahName by viewModel.inspectedAllahName.collectAsState()
    val nameCompanionState by viewModel.nameCompanionState.collectAsState()
    val learnedNames by viewModel.learnedAllahNames.collectAsState()
    var showNameOfDaySheet by remember { mutableStateOf(false) }

    LaunchedEffect(openDailyNameOnLaunch) {
        if (openDailyNameOnLaunch) {
            viewModel.inspectAllahName(nameOfTheDay)
            showNameOfDaySheet = true
            onDailyNameLaunchHandled()
        }
    }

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

    if (showNameOfDaySheet) {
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
                showNameOfDaySheet = false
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
                showNameOfDaySheet = false
            },
            onOpenExplorer = {
                showNameOfDaySheet = false
                onNavigateToNames()
            },
            onResetToToday = {
                viewModel.inspectAllahName(nameOfTheDay)
            },
            onDismiss = { showNameOfDaySheet = false },
            isStudied = inspectedAllahName.number in learnedNames,
            onToggleStudied = { viewModel.toggleAllahNameStudied(inspectedAllahName.number) },
            showExplorerButton = true,
            explorerButtonLabel = "Open 99 Names Sanctuary"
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

        // Sanctuary Theme Artwork + Atmospheric Vignette + Radiant Mihrab Spotlight behind Beads
        Image(
            painter = painterResource(id = palette.backgroundRes),
            contentDescription = "${palette.title} sanctuary background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = palette.backgroundArtAlpha
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (palette.isDark) {
                            listOf(
                                palette.background.copy(alpha = 0.78f),
                                palette.background.copy(alpha = 0.24f),
                                palette.background.copy(alpha = 0.76f)
                            )
                        } else {
                            listOf(
                                palette.background.copy(alpha = 0.76f),
                                dayPhase.dayOverlayTop.copy(alpha = 0.30f),
                                palette.surfaceVariant.copy(alpha = 0.74f)
                            )
                        }
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val auraCenter = Offset(size.width * 0.5f, size.height * 0.62f)
            val auraRadius = size.width * 0.78f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = if (isNightMode) 0.16f else 0.09f),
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
            // 1. Single Airy Celestial Top HUD (Daily Ring, Name Jewel, Adhkar Orb, Focus & Day/Night)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = if (isCompactHeight) 2.dp else 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val goalDone = todayTotal >= dailyGoalTarget && dailyGoalTarget > 0
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surface.copy(alpha = if (isFocusMode) 0.54f else 0.72f),
                        border = glassStroke(palette, emphasized = goalDone),
                        modifier = Modifier
                            .clickable { showGoalDialog = true }
                            .testTag("today_count_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 7.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = palette.cardBorder.copy(alpha = 0.45f),
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = palette.accent,
                                        startAngle = -90f,
                                        sweepAngle = dailyGoalSweep,
                                        useCenter = false,
                                        style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                if (goalDone) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Daily Goal Reached",
                                        tint = palette.accent,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$todayTotal",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNightMode) palette.accentLight else palette.textPrimary
                            )
                            Text(
                                text = "/$dailyGoalTarget",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 10.sp,
                                color = palette.textSecondary
                            )
                        }
                    }

                    // Compact Jewel Pill for Name of the Day (tapping opens Name lesson sheet)
                    AnimatedVisibility(visible = !isFocusMode) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.primaryContainer.copy(alpha = if (isNightMode) 0.72f else 0.80f),
                            border = glassStroke(palette, emphasized = true),
                            modifier = Modifier
                                .clickable {
                                    viewModel.inspectAllahName(nameOfTheDay)
                                    showNameOfDaySheet = true
                                }
                                .testTag("daily_name_shortcut")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Name of the Day",
                                    tint = palette.accent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = nameOfTheDay.transliteration,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNightMode) palette.accentLight else palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Focus Mode Toggle
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isFocusMode) palette.accent else palette.surface.copy(alpha = 0.72f),
                        border = glassStroke(palette, emphasized = isFocusMode),
                        modifier = Modifier
                            .clickable { viewModel.setFocusMode(!isFocusMode) }
                            .testTag("focus_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isFocusMode) Icons.Default.Visibility else Icons.Default.NightsStay,
                                contentDescription = if (isFocusMode) "Exit Focus" else "Focus Mode",
                                tint = if (isFocusMode) palette.onPrimaryColor else palette.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isFocusMode) "Exit" else "Focus",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isFocusMode) palette.onPrimaryColor else palette.textPrimary
                            )
                        }
                    }

                    // Theme / Day-Night Quick Toggle
                    AnimatedVisibility(visible = !isFocusMode) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isNightMode) palette.accent else palette.surface.copy(alpha = 0.80f),
                            border = glassStroke(palette, emphasized = isNightMode),
                            modifier = Modifier
                                .clickable { viewModel.setNightMode(!isNightMode) }
                                .testTag("night_mode_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isNightMode) Icons.Default.Bedtime else Icons.Default.LightMode,
                                    contentDescription = "Toggle Night Mode",
                                    tint = if (isNightMode) palette.onPrimaryColor else palette.accent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Frameless Illuminated Calligraphy Sanctuary Stage (No heavy card box!)
            var dhikrSwipeAccumulator by remember { mutableFloatStateOf(0f) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (!isInGuidedPlaylist) {
                            onNavigateToLibrary()
                        }
                    }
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
                    .testTag("current_dhikr_card")
            ) {
                // Delicate Arch Halo + Gold Hairline Frame behind Calligraphy
                Canvas(modifier = Modifier.matchParentSize()) {
                    val center = Offset(size.width * 0.5f, size.height * 0.52f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.accent.copy(alpha = if (isNightMode) 0.14f else 0.09f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.width * 0.48f
                        ),
                        center = center,
                        radius = size.width * 0.48f
                    )
                    // Subtle top & bottom ornamental hairlines
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, palette.accent.copy(alpha = 0.35f), Color.Transparent)
                        ),
                        start = Offset(size.width * 0.12f, 0f),
                        end = Offset(size.width * 0.88f, 0f),
                        strokeWidth = 0.8.dp.toPx()
                    )
                    drawLine(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, palette.accent.copy(alpha = 0.35f), Color.Transparent)
                        ),
                        start = Offset(size.width * 0.18f, size.height),
                        end = Offset(size.width * 0.82f, size.height),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = if (isCompactHeight) 3.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isCompactHeight || isInGuidedPlaylist) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isInGuidedPlaylist) {
                                    "${activePlaylist?.name ?: "Playlist"} • ${playlistStepIdx + 1}/${playlistSteps.size}"
                                } else {
                                    (currentDhikr?.category ?: "Daily").uppercase()
                                },
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent
                            )
                            if (isInGuidedPlaylist) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isNightMode) Color(0xFF421C1C) else Color(0xFFFDE8E8),
                                    modifier = Modifier
                                        .clickable { viewModel.exitPlaylistMode() }
                                        .testTag("exit_playlist_chip")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Exit",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNightMode) Color(0xFFFFB4B4) else Color(0xFFC62828)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Exit playlist",
                                            tint = if (isNightMode) Color(0xFFFFB4B4) else Color(0xFFC62828),
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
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
                                    tint = palette.accent.copy(alpha = 0.85f),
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
                            val isLongArabic = activeArabic.length > 48
                            val isVeryLongArabic = activeArabic.length > 78

                            Text(
                                text = activeArabic,
                                fontFamily = ArabicCalligraphyFontFamily,
                                fontSize = when {
                                    isCompactHeight -> 20.sp
                                    isVeryLongArabic -> 20.sp
                                    isLongArabic -> 24.sp
                                    else -> 34.sp
                                },
                                color = if (isNightMode || isFocusMode) palette.accentLight else palette.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = if (isCompactHeight) 2 else 3,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = when {
                                    isCompactHeight -> 26.sp
                                    isVeryLongArabic -> 29.sp
                                    isLongArabic -> 34.sp
                                    else -> 46.sp
                                }
                            )
                            Text(
                                text = activeTranslit,
                                fontFamily = EditorialSerifFontFamily,
                                fontSize = if (isCompactHeight) 14.sp else if (activeTranslit.length > 48) 15.sp else 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNightMode || isFocusMode) Color.White.copy(alpha = 0.94f) else palette.accent,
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
                                    tint = palette.accent.copy(alpha = 0.85f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Playlist Stepper OR Slim Target Chips + Astrolabe Counter Medallion
            if (isInGuidedPlaylist) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .testTag("playlist_stepper_row"),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    playlistSteps.forEachIndexed { idx, step ->
                        val isCurrent = idx == playlistStepIdx
                        val isPast = idx < playlistStepIdx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isCurrent -> palette.accent
                                isPast -> palette.primaryContainer
                                else -> palette.surface.copy(alpha = 0.65f)
                            },
                            border = glassStroke(palette, emphasized = isCurrent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isPast) "✓ ${idx + 1}" else if (isCurrent) "${idx + 1} (${step.targetCount})" else "${idx + 1}",
                                fontSize = 10.5.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                color = when {
                                    isCurrent -> palette.onPrimaryColor
                                    isPast -> if (isNightMode) palette.accentLight else palette.textPrimary
                                    else -> palette.textSecondary.copy(alpha = 0.72f)
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 3.dp, horizontal = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 2.dp else 6.dp))

            // Astrolabe Radial Counter + Flanking Target Selector / Context
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Target Strip (33, 99) or Set Counter
                if (!isInGuidedPlaylist && !isFocusMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(33, 99).forEach { target ->
                            val isSelected = targetCount == target
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) palette.accent else palette.surface.copy(alpha = 0.56f),
                                border = glassStroke(palette, emphasized = isSelected),
                                modifier = Modifier
                                    .clickable { viewModel.setTargetCount(target) }
                                    .testTag("target_chip_$target")
                            ) {
                                Text(
                                    text = "$target",
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.onPrimaryColor else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(64.dp))
                }

                // Sculpted Circular Astrolabe Counter Hub
                Surface(
                    onClick = { viewModel.onBeadPulled() },
                    shape = CircleShape,
                    color = palette.surface.copy(alpha = if (isFocusMode) 0.62f else 0.80f),
                    border = glassStroke(palette, emphasized = true),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(if (isCompactHeight) 62.dp else 88.dp)
                        .testTag("center_counter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                            if (lapTarget > 0) {
                                drawArc(
                                    color = palette.cardBorder.copy(alpha = 0.36f),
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
                            // 4 cardinal diamond ticks
                            val r = size.minDimension / 2f
                            val d = 2.dp.toPx()
                            listOf(
                                Offset(r, 0f),
                                Offset(size.width, r),
                                Offset(r, size.height),
                                Offset(0f, r)
                            ).forEach { pt ->
                                val tick = Path().apply {
                                    moveTo(pt.x, pt.y - d)
                                    lineTo(pt.x + d, pt.y)
                                    lineTo(pt.x, pt.y + d)
                                    lineTo(pt.x - d, pt.y)
                                    close()
                                }
                                drawPath(tick, palette.accentLight.copy(alpha = 0.7f))
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$currentCount",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = if (isCompactHeight) 20.sp else 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNightMode || isFocusMode) palette.accentLight else palette.textPrimary
                            )
                            Text(
                                text = when {
                                    isInGuidedPlaylist -> "$setCumulativeCount/$playlistTotalCount"
                                    lapsCompleted > 0 -> "Lap ${lapsCompleted + 1}"
                                    targetCount > 0 -> "/$targetCount"
                                    else -> "OPEN"
                                },
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = if (isCompactHeight) 8.5.sp else 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.accent
                            )
                        }
                    }
                }

                // Right Target Strip (100, ∞)
                if (!isInGuidedPlaylist && !isFocusMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(100, 0).forEach { target ->
                            val isSelected = targetCount == target
                            val label = if (target == 0) "∞" else "$target"
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) palette.accent else palette.surface.copy(alpha = 0.56f),
                                border = glassStroke(palette, emphasized = isSelected),
                                modifier = Modifier
                                    .clickable { viewModel.setTargetCount(target) }
                                    .testTag("target_chip_$target")
                            ) {
                                Text(
                                    text = label,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) palette.onPrimaryColor else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(64.dp))
                }
            }

            // Milestone Celebration Banner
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
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (banner.isMajor) palette.onPrimaryColor else palette.accentLight,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = banner.title,
                                    fontSize = 11.5.sp,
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

            // 4. Expanded 3D Orbital Prayer Beads Stage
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

            // 5. Unified Single Artisan Dock (Undo, Quick Lock, 3D Bead Studio, Salah Chain / Adhkar, Reset)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.surface.copy(alpha = if (isFocusMode) 0.56f else 0.74f),
                border = glassStroke(palette),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = if (isCompactHeight) 2.dp else 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { viewModel.undoLastBead() },
                            modifier = Modifier
                                .size(if (isCompactHeight) 34.dp else 40.dp)
                                .testTag("undo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Undo,
                                contentDescription = "Undo last bead",
                                tint = if (isNightMode) palette.accentLight else palette.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        if (!isFocusMode) {
                            IconButton(
                                onClick = { viewModel.setSingleBeadLock(!singleBeadLock) },
                                modifier = Modifier
                                    .size(if (isCompactHeight) 32.dp else 38.dp)
                                    .testTag("single_bead_lock_chip")
                            ) {
                                Icon(
                                    imageVector = if (singleBeadLock) Icons.Default.Lock else Icons.Default.LockOpen,
                                    contentDescription = if (singleBeadLock) "1-Bead Lock Active" else "Free Glide",
                                    tint = if (singleBeadLock) palette.accent else palette.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    // Center 3D Bead Studio Jewel Button
                    Surface(
                        onClick = { showBeadStudioSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        color = palette.primaryContainer.copy(alpha = if (isNightMode) 0.84f else 0.90f),
                        border = glassStroke(palette, emphasized = true),
                        modifier = Modifier.testTag("bead_studio_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = if (isCompactHeight) 4.dp else 6.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BeadCraftPreview(
                                material = beadMaterial,
                                design = beadDesign,
                                isNightMode = isNightMode,
                                modifier = Modifier.size(if (isCompactHeight) 18.dp else 21.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = beadMaterial.shortLabel,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isNightMode) palette.accentLight else palette.textPrimary
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Open Bead Studio",
                                tint = palette.accent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!isFocusMode) {
                            IconButton(
                                onClick = {
                                    if (isSalahSetMode) {
                                        viewModel.exitSalahSetMode()
                                    } else {
                                        viewModel.startSalahSetMode()
                                    }
                                },
                                modifier = Modifier
                                    .size(if (isCompactHeight) 32.dp else 38.dp)
                                    .testTag("start_salah_set_pill")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = if (isSalahSetMode) "Salah Set ${salahSetStage.stepIndex}/4" else "Start After-Salah Set",
                                    tint = if (isSalahSetMode) palette.accent else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            IconButton(
                                onClick = { onOpenAthkarReader(dayPhase.athkarType) },
                                modifier = Modifier
                                    .size(if (isCompactHeight) 32.dp else 38.dp)
                                    .testTag("daily_athkar_shortcut")
                            ) {
                                Icon(
                                    imageVector = dayPhase.icon,
                                    contentDescription = "${dayPhase.athkarShortLabel} Adhkar",
                                    tint = palette.accent,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.resetCounter() },
                            modifier = Modifier
                                .size(if (isCompactHeight) 34.dp else 40.dp)
                                .testTag("reset_counter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset counter",
                                tint = if (isNightMode) palette.accentLight else palette.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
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
                    text = "Set a steady daily goal to illuminate your progress ring across Tasbih and Rhythm.",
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
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                val maxSheetHeight = (maxHeight * 0.88f).coerceAtMost(600.dp)
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = palette.surface.copy(alpha = 0.97f),
                    border = glassStroke(palette, emphasized = true),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxSheetHeight)
                        .pointerInput(Unit) { detectTapGestures { } }
                        .testTag("bead_studio_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 19.sp,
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
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Stone & Wood Material",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        Text(
                            text = "Islamic Bead Craft",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Bead Sound", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textSecondary)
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
                            Text("Haptics", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textSecondary)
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Cord Tension", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.textSecondary)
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
                                Text("Single-Bead Lock", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                Text("Prevent accidental multi-bead skips on fast swipes", fontSize = 11.sp, color = palette.textSecondary)
                            }
                            Switch(checked = singleBeadLock, onCheckedChange = onToggleSingleBeadLock)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Noor Ripple Effect", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                Text("Luminous 3D halo pulse on every bead pull", fontSize = 11.sp, color = palette.textSecondary)
                            }
                            Switch(checked = noorRippleEnabled, onCheckedChange = onToggleNoorRipple)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
        }
    }
}
