package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SacredGlassCard
import com.example.ui.components.SanctuaryAtmosphericBackdrop
import com.example.ui.components.SanctuaryScreenHeader
import com.example.ui.components.sacredGlassStroke
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.EditorialSerifFontFamily
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.viewmodel.AiPanelState
import com.example.ui.viewmodel.MonthDayStat
import com.example.ui.viewmodel.TasbihViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate

@Composable
fun AnalyticsScreen(
    viewModel: TasbihViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalTasbihPalette.current
    val isNightMode = palette.isDark
    val headingColor = if (isNightMode) palette.accentLight else palette.textPrimary

    val dailyTotals by viewModel.dailyTotals.collectAsState()
    val typeStats by viewModel.typeStats.collectAsState()
    val todayTotal by viewModel.todayTotal.collectAsState()
    val dailyGoalTarget by viewModel.dailyGoalTarget.collectAsState()
    val lifetimeTotal by viewModel.lifetimeTotal.collectAsState()
    val streakInfo by viewModel.streakInfo.collectAsState()
    val currentCalMonth by viewModel.currentCalendarMonth.collectAsState()
    val weeklyInsightState by viewModel.weeklyInsightState.collectAsState()

    val monthDays = remember(dailyTotals, currentCalMonth) {
        viewModel.getMonthDays(dailyTotals, currentCalMonth)
    }

    var selectedDayStat by remember { mutableStateOf<MonthDayStat?>(null) }
    var showGoalDialog by remember { mutableStateOf(false) }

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

    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val monthTitle = monthFormat.format(currentCalMonth.time)

    Box(modifier = modifier.fillMaxSize()) {
        SanctuaryAtmosphericBackdrop(
            palette = palette,
            artAlpha = if (isNightMode) 0.25f else 0.17f
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Screen Header
            item {
                SanctuaryScreenHeader(
                    title = "Spiritual Rhythm",
                    subtitle = "Monthly consistency heatmap, devotion milestones & AI reflection",
                    palette = palette,
                    badgeText = "Insights"
                )
            }

            // Streak & Total Highlights Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Active Streak Card
                    SacredGlassCard(
                        palette = palette,
                        emphasized = true,
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("streak_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = Color(0xFFFF6D00),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Daily Streak",
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${streakInfo.currentStreak} Days",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Best: ${streakInfo.longestStreak} days",
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }

                    // Lifetime Total Card
                    SacredGlassCard(
                        palette = palette,
                        cornerRadius = 20.dp,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lifetime_total_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Timeline,
                                    contentDescription = "Total",
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Lifetime Dhikr",
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$lifetimeTotal",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                            Text(
                                text = "Today: $todayTotal",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 11.sp,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }

            // Daily Target Progress Ring Card
            item {
                val goalFraction = if (dailyGoalTarget > 0) {
                    (todayTotal.toFloat() / dailyGoalTarget.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val animatedSweep by animateFloatAsState(
                    targetValue = goalFraction * 360f,
                    animationSpec = tween(durationMillis = 600),
                    label = "analytics_goal_sweep"
                )
                val percentInt = (goalFraction * 100).toInt()
                val remaining = (dailyGoalTarget - todayTotal).coerceAtLeast(0)

                SacredGlassCard(
                    palette = palette,
                    cornerRadius = 22.dp,
                    onClick = { showGoalDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_goal_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(78.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val side = size.minDimension * 0.56f
                                val tl = androidx.compose.ui.geometry.Offset(
                                    center.x - side / 2f,
                                    center.y - side / 2f
                                )
                                val rectSize = androidx.compose.ui.geometry.Size(side, side)
                                drawRect(
                                    color = palette.accentLight.copy(alpha = 0.16f),
                                    topLeft = tl,
                                    size = rectSize,
                                    style = Stroke(width = 0.9.dp.toPx())
                                )
                                rotate(degrees = 45f, pivot = center) {
                                    drawRect(
                                        color = palette.accentLight.copy(alpha = 0.16f),
                                        topLeft = tl,
                                        size = rectSize,
                                        style = Stroke(width = 0.9.dp.toPx())
                                    )
                                }
                                drawArc(
                                    color = palette.cardBorder.copy(alpha = 0.40f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 7.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = palette.accent,
                                    startAngle = -90f,
                                    sweepAngle = animatedSweep,
                                    useCenter = false,
                                    style = Stroke(width = 7.5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "$percentInt%",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Daily Dhikr Target",
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = palette.primaryContainer
                                ) {
                                    Text(
                                        text = "Edit Goal",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headingColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$todayTotal / $dailyGoalTarget beads today",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (remaining == 0) {
                                    "Daily goal achieved! MashaAllah"
                                } else {
                                    "$remaining remaining to complete today's ring"
                                },
                                fontSize = 11.sp,
                                color = if (remaining == 0) palette.accent else palette.textSecondary
                            )
                        }
                    }
                }
            }

            // Gemini 4 Hydrogen Weekly Spiritual Rhythm Card
            item {
                SacredGlassCard(
                    palette = palette,
                    emphasized = weeklyInsightState is AiPanelState.Success,
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_ai_insight_card")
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
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Weekly AI Reflection",
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Weekly Spiritual Rhythm",
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                            }
                            if (weeklyInsightState is AiPanelState.Success) {
                                IconButton(
                                    onClick = { viewModel.generateWeeklyInsight() },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh insight",
                                        tint = palette.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        when (val state = weeklyInsightState) {
                            is AiPanelState.Idle -> {
                                Text(
                                    text = "Let Gemini 4 Hydrogen reflect on your last 7 days of dhikr and suggest a balanced daily bead goal.",
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = palette.textSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { viewModel.generateWeeklyInsight() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = palette.onPrimaryColor
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("generate_weekly_insight_btn")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Generate Weekly Reflection", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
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
                                    Text("Reading your weekly dhikr rhythm...", fontSize = 12.5.sp, color = palette.textSecondary)
                                }
                            }
                            is AiPanelState.Error -> {
                                Text(text = state.message, fontSize = 12.sp, color = palette.textSecondary)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { viewModel.generateWeeklyInsight() },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Retry", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            is AiPanelState.Success -> {
                                val insight = state.data
                                Text(
                                    text = insight.headline,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = insight.observation,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = palette.textPrimary
                                )
                                if (insight.encouragement.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = insight.encouragement,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = palette.accent
                                    )
                                }
                                if (insight.suggestedDailyGoal != dailyGoalTarget) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedButton(
                                        onClick = { viewModel.setDailyGoalTarget(insight.suggestedDailyGoal) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = sacredGlassStroke(palette, emphasized = true),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Apply Suggested Daily Goal (${insight.suggestedDailyGoal} beads)",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Consistency Heatmap Card
            item {
                SacredGlassCard(
                    palette = palette,
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("monthly_consistency_heatmap")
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
                            Column {
                                Text(
                                    text = "Monthly Consistency",
                                    fontFamily = EditorialSerifFontFamily,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headingColor
                                )
                                Text(
                                    text = monthTitle,
                                    fontSize = 12.5.sp,
                                    color = palette.textSecondary
                                )
                            }

                            Row {
                                IconButton(onClick = { viewModel.changeCalendarMonth(-1) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Previous Month",
                                        tint = palette.accent
                                    )
                                }
                                IconButton(onClick = { viewModel.changeCalendarMonth(1) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Next Month",
                                        tint = palette.accent
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            listOf("S", "M", "T", "W", "T", "F", "S").forEach { label ->
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textSecondary.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val firstDayCal = Calendar.getInstance().apply {
                            time = currentCalMonth.time
                            set(Calendar.DAY_OF_MONTH, 1)
                        }
                        val dayOfWeekOffset = firstDayCal.get(Calendar.DAY_OF_WEEK) - 1

                        val totalCells = dayOfWeekOffset + monthDays.size
                        val rows = (totalCells + 6) / 7

                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                for (c in 0 until 7) {
                                    val cellIndex = r * 7 + c
                                    val dayIndex = cellIndex - dayOfWeekOffset
                                    if (dayIndex in monthDays.indices) {
                                        val dayStat = monthDays[dayIndex]
                                        HeatmapDayCell(
                                            stat = dayStat,
                                            goalTarget = dailyGoalTarget,
                                            palette = palette,
                                            isSelected = selectedDayStat?.dateString == dayStat.dateString,
                                            onClick = { selectedDayStat = dayStat },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        if (selectedDayStat != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = palette.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Date: ${selectedDayStat?.dateString}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "${selectedDayStat?.count} Adhkar Recited",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headingColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("heatmap_legend_row"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Less", fontSize = 10.sp, color = palette.textSecondary)
                            Spacer(modifier = Modifier.width(6.dp))
                            (0..4).forEach { tier ->
                                val swatchColor = heatmapTierColor(tier = tier, palette = palette)
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(RoundedCornerShape(3.5.dp))
                                        .background(swatchColor)
                                        .then(
                                            if (tier == 0) {
                                                Modifier.border(
                                                    width = 0.75.dp,
                                                    color = palette.cardBorder.copy(alpha = 0.55f),
                                                    shape = RoundedCornerShape(3.5.dp)
                                                )
                                            } else Modifier
                                        )
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("More", fontSize = 10.sp, color = palette.textSecondary)
                        }
                    }
                }
            }

            // Dhikr Distribution Breakdown
            item {
                SacredGlassCard(
                    palette = palette,
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dhikr_distribution_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Most Recited Prayers",
                            fontFamily = EditorialSerifFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = headingColor
                        )
                        Text(
                            text = "Your top supplications ranked by total recitations",
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (typeStats.isEmpty()) {
                            Text(
                                text = "Recite on the prayer beads to see your prayers breakdown here.",
                                fontSize = 12.sp,
                                color = palette.textSecondary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            val maxCount = typeStats.maxOfOrNull { it.totalCount } ?: 1
                            typeStats.take(5).forEachIndexed { index, stat ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.surfaceVariant.copy(alpha = 0.65f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = when (index) {
                                                    0 -> palette.accent
                                                    1 -> palette.primaryContainer
                                                    else -> palette.surfaceVariant
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${index + 1}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = when (index) {
                                                            0 -> palette.onPrimaryColor
                                                            else -> headingColor
                                                        }
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(10.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stat.dhikrTitle,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Row(verticalAlignment = Alignment.Bottom) {
                                                Text(
                                                    text = "${stat.totalCount}",
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = headingColor
                                                )
                                                Text(
                                                    text = " times",
                                                    fontSize = 10.sp,
                                                    color = palette.textSecondary,
                                                    modifier = Modifier.padding(bottom = 1.dp, start = 2.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        LinearProgressIndicator(
                                            progress = { stat.totalCount.toFloat() / maxCount },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = if (index == 0) palette.accent else palette.accentLight.copy(alpha = 0.85f),
                                            trackColor = palette.background.copy(alpha = 0.45f),
                                            strokeCap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Spiritual Milestones & Perpetual Devotion Mastery
            item {
                SacredGlassCard(
                    palette = palette,
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milestones_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Milestones",
                                tint = palette.accent
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Spiritual Milestones & Ranks",
                                fontFamily = EditorialSerifFontFamily,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val devotionLevel = (lifetimeTotal / 2500) + 1
                        val currentLevelProgress = lifetimeTotal % 2500
                        val currentLevelTarget = 2500
                        val rankTitle = when {
                            devotionLevel >= 40 -> "Al-Muqarrab (Dhikr Luminary)"
                            devotionLevel >= 20 -> "Taj adh-Dhikr (Crown of Remembrance)"
                            devotionLevel >= 10 -> "Al-Dhakir al-Akbar (Venerable Devotee)"
                            devotionLevel >= 5 -> "Al-Mustaghfir (Steadfast Supplicant)"
                            else -> "Al-Musabbih (Devout Seeker)"
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.primaryContainer.copy(alpha = 0.85f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = palette.accent,
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.WorkspacePremium,
                                                contentDescription = null,
                                                tint = palette.onPrimaryColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Rank Tier $devotionLevel: $rankTitle",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = headingColor
                                        )
                                        Text(
                                            text = "Perpetual Devotion Horizon",
                                            fontSize = 11.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "To Level ${devotionLevel + 1}",
                                        fontSize = 11.sp,
                                        color = palette.textSecondary
                                    )
                                    Text(
                                        text = "$currentLevelProgress / $currentLevelTarget Adhkar",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = headingColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                LinearProgressIndicator(
                                    progress = { currentLevelProgress.toFloat() / currentLevelTarget },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = palette.accent,
                                    trackColor = palette.background.copy(alpha = 0.4f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Foundation & Devotion Milestones",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val milestones = listOf(
                            Milestone("Seed of Jannah", "Recite 100 total Adhkar", lifetimeTotal >= 100, "100"),
                            Milestone("Steadfast Heart", "Maintain a 3-day Dhikr streak", streakInfo.longestStreak >= 3, "3d"),
                            Milestone("Noor of Dawn", "Maintain a 7-day Dhikr streak", streakInfo.longestStreak >= 7, "7d"),
                            Milestone("Tasbih Devotee", "Recite 1,000 total Adhkar", lifetimeTotal >= 1000, "1K"),
                            Milestone("Fortnight of Light", "Maintain a 14-day Dhikr streak", streakInfo.longestStreak >= 14, "14d"),
                            Milestone("Constant Remembrance", "Recite 10,000 total Adhkar", lifetimeTotal >= 10000, "10K"),
                            Milestone("Zakireen & Zakirat", "Recite 25,000 total Adhkar (Quran 33:35)", lifetimeTotal >= 25000, "25K"),
                            Milestone("Istiqamah Master", "Maintain a 30-day continuous Dhikr streak", streakInfo.longestStreak >= 30, "30d"),
                            Milestone("Crown of Dhikr", "Recite 50,000 total Adhkar", lifetimeTotal >= 50000, "50K"),
                            Milestone("Al-Qalb as-Salim", "Recite 100,000 total Adhkar", lifetimeTotal >= 100000, "100K")
                        )

                        milestones.forEach { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (m.isAchieved) palette.accent else palette.surfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = null,
                                            tint = if (m.isAchieved) palette.onPrimaryColor else palette.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = m.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (m.isAchieved) headingColor else palette.textPrimary.copy(alpha = 0.72f)
                                    )
                                    Text(
                                        text = m.description,
                                        fontSize = 11.sp,
                                        color = palette.textSecondary
                                    )
                                }
                                if (m.isAchieved) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = palette.primaryContainer,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "Unlocked ✨",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNightMode) palette.accentLight else palette.accent,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = m.badgeTag,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textSecondary.copy(alpha = 0.55f)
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

private data class Milestone(
    val title: String,
    val description: String,
    val isAchieved: Boolean,
    val badgeTag: String = ""
)

internal fun heatmapTierForCount(count: Int, goalTarget: Int): Int {
    if (count <= 0) return 0
    val t4 = goalTarget.coerceAtLeast(4)
    val t3 = (t4 * 0.55f).toInt().coerceIn(3, t4 - 1)
    val t2 = (t4 * 0.22f).toInt().coerceIn(2, t3 - 1)
    return when {
        count >= t4 -> 4
        count >= t3 -> 3
        count >= t2 -> 2
        else -> 1
    }
}

internal fun heatmapTierColor(tier: Int, palette: AppThemeStyle): Color {
    return when (palette) {
        AppThemeStyle.MIDNIGHT_EMERALD -> when (tier) {
            0 -> Color(0xFF102A22)
            1 -> Color(0xFF1B5E4B)
            2 -> Color(0xFF2D936C)
            3 -> Color(0xFFC89B3C)
            else -> Color(0xFFF4CE5C)
        }
        AppThemeStyle.KAABA_KISWAH -> when (tier) {
            0 -> Color(0xFF1A1815)
            1 -> Color(0xFF47371B)
            2 -> Color(0xFF836426)
            3 -> Color(0xFFC59633)
            else -> Color(0xFFF6D265)
        }
        AppThemeStyle.ANDALUSIAN_NIGHT -> when (tier) {
            0 -> Color(0xFF131F3F)
            1 -> Color(0xFF254586)
            2 -> Color(0xFF3E76B8)
            3 -> Color(0xFFC89B4D)
            else -> Color(0xFFF6D06B)
        }
        AppThemeStyle.OTTOMAN_IZNIK -> when (tier) {
            0 -> Color(0xFF0F2F39)
            1 -> Color(0xFF1A6270)
            2 -> Color(0xFF329998)
            3 -> Color(0xFFD18B46)
            else -> Color(0xFFFFBB6E)
        }
        AppThemeStyle.RADIANT_IVORY -> when (tier) {
            0 -> Color(0xFFEDE5D5)
            1 -> Color(0xFFC3E4CD)
            2 -> Color(0xFF72BF95)
            3 -> Color(0xFF28845F)
            else -> Color(0xFF0E543D)
        }
        AppThemeStyle.MADINAH_MARBLE -> when (tier) {
            0 -> Color(0xFFECDFCF)
            1 -> Color(0xFFE0C2A6)
            2 -> Color(0xFFC7946C)
            3 -> Color(0xFFA0633E)
            else -> Color(0xFF6E3B20)
        }
    }
}

@Composable
private fun HeatmapDayCell(
    stat: MonthDayStat,
    goalTarget: Int,
    palette: AppThemeStyle,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tier = if (stat.isFuture) -1 else heatmapTierForCount(stat.count, goalTarget)
    val cellColor = if (stat.isFuture) Color.Transparent else heatmapTierColor(tier, palette)

    val textColor = when {
        stat.isFuture -> palette.textSecondary.copy(alpha = 0.28f)
        tier == 0 -> palette.textSecondary.copy(alpha = 0.78f)
        cellColor.luminance() > 0.42f -> Color(0xFF0D1E17)
        else -> Color(0xFFFDFBF6)
    }

    Box(
        modifier = modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(cellColor)
            .then(
                when {
                    isSelected -> Modifier.border(
                        width = 1.8.dp,
                        color = palette.textPrimary,
                        shape = RoundedCornerShape(8.dp)
                    )
                    stat.isToday -> Modifier.border(
                        width = 1.8.dp,
                        color = palette.accentLight,
                        shape = RoundedCornerShape(8.dp)
                    )
                    tier == 0 -> Modifier.border(
                        width = 0.6.dp,
                        color = palette.cardBorder.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    else -> Modifier
                }
            )
            .clickable(enabled = !stat.isFuture, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${stat.dayOfMonth}",
            fontSize = 11.sp,
            fontWeight = if (stat.count > 0 || stat.isToday) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}
