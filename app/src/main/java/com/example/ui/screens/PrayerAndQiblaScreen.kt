package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prayer.CityLocation
import com.example.data.prayer.CityLocations
import com.example.data.prayer.PrayerTimesResult
import com.example.ui.components.SacredGlassCard
import com.example.ui.components.SanctuaryAtmosphericBackdrop
import com.example.ui.components.sacredGlassContainer
import com.example.ui.components.sacredGlassStroke
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.ArabicCalligraphyFontFamily
import com.example.ui.theme.EditorialSerifFontFamily
import com.example.ui.theme.LocalTasbihPalette
import com.example.ui.viewmodel.TasbihViewModel
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Dedicated Qibla Compass Screen.
 * Provides high-precision Great-Circle Kaaba calculation, real-time sensor compass,
 * dynamic Kaaba alignment indicator, distance to Makkah in km, and city selector.
 */
@Composable
fun QiblaScreen(
    viewModel: TasbihViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalTasbihPalette.current
    val isNightMode = palette.isDark
    val headingColor = if (isNightMode) palette.accentLight else palette.textPrimary

    val selectedCity by viewModel.selectedCity.collectAsState()
    val prayerResult by viewModel.prayerTimesResult.collectAsState()
    val azimuthDegrees by viewModel.azimuthDegrees.collectAsState()
    val isSensorAvailable by viewModel.compassSensorManager.isSensorAvailable.collectAsState()

    var showCityPicker by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        viewModel.compassSensorManager.startListening()
        onDispose {
            viewModel.compassSensorManager.stopListening()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SanctuaryAtmosphericBackdrop(
            palette = palette,
            artAlpha = if (isNightMode) 0.27f else 0.19f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Header: Editorial Title & City Selector Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Qibla Compass",
                        fontFamily = EditorialSerifFontFamily,
                        fontSize = 28.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp,
                        color = headingColor
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontFamily = ArabicCalligraphyFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Normal
                                )
                            ) {
                                append("اتجاه القبلة الشريفة")
                            }
                            append("  •  Kaaba Bearing")
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.accent
                    )
                }

                // City Selector Pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = sacredGlassContainer(palette, emphasized = true),
                    border = sacredGlassStroke(palette, emphasized = true),
                    modifier = Modifier
                        .clickable { showCityPicker = true }
                        .testTag("city_selector_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Select City",
                            tint = palette.accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = selectedCity.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = headingColor
                        )
                    }
                }
            }

            // Gold diamond hairline divider
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .padding(bottom = 2.dp)
            ) {
                val midY = size.height / 2f
                val midX = size.width / 2f
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.accent.copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 1.dp.toPx()
                )
                val d = 3.dp.toPx()
                val diamond = Path().apply {
                    moveTo(midX, midY - d)
                    lineTo(midX + d, midY)
                    lineTo(midX, midY + d)
                    lineTo(midX - d, midY)
                    close()
                }
                drawPath(diamond, color = palette.accentLight.copy(alpha = 0.85f))
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Standalone Qibla Compass Content
            QiblaCompassView(
                result = prayerResult,
                selectedCity = selectedCity,
                azimuthDegrees = azimuthDegrees,
                isSensorAvailable = isSensorAvailable,
                palette = palette
            )
        }

        if (showCityPicker) {
            CityPickerDialog(
                currentCity = selectedCity,
                palette = palette,
                onDismiss = { showCityPicker = false },
                onSelectCity = {
                    viewModel.setCity(it)
                    showCityPicker = false
                }
            )
        }
    }
}

@Composable
fun PrayerAndQiblaScreen(
    viewModel: TasbihViewModel,
    onNavigateToSalahSet: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    QiblaScreen(viewModel = viewModel, modifier = modifier)
}

@Composable
private fun QiblaCompassView(
    result: PrayerTimesResult,
    selectedCity: CityLocation,
    azimuthDegrees: Float,
    isSensorAvailable: Boolean,
    palette: AppThemeStyle
) {
    val isNightMode = palette.isDark
    val headingColor = if (isNightMode) palette.accentLight else palette.textPrimary
    val haptic = LocalHapticFeedback.current
    val qiblaBearing = result.qiblaBearing

    // Relative angle between device heading and Kaaba
    val relativeAngle = ((qiblaBearing - azimuthDegrees + 540.0) % 360.0) - 180.0
    val isAligned = abs(relativeAngle) <= 4.0

    // Provide haptic feedback once when alignment is achieved
    var hasVibratedForCurrentAlignment by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !hasVibratedForCurrentAlignment) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            hasVibratedForCurrentAlignment = true
        } else if (!isAligned) {
            hasVibratedForCurrentAlignment = false
        }
    }

    val animatedRotation by animateFloatAsState(
        targetValue = -azimuthDegrees,
        animationSpec = tween(durationMillis = 200),
        label = "compass_rotation"
    )

    val alignmentColor by animateColorAsState(
        targetValue = if (isAligned) palette.accent else palette.secondaryAccent,
        animationSpec = tween(durationMillis = 300),
        label = "alignment_glow"
    )

    val cardinalDirection = when (((azimuthDegrees + 22.5) % 360 / 45).toInt()) {
        0 -> "N"
        1 -> "NE"
        2 -> "E"
        3 -> "SE"
        4 -> "S"
        5 -> "SW"
        6 -> "W"
        7 -> "NW"
        else -> "N"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 92.dp)
    ) {
        item {
            SacredGlassCard(
                palette = palette,
                emphasized = isAligned,
                cornerRadius = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("qibla_status_banner")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isAligned) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Aligned",
                                tint = palette.accent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (isAligned) {
                                "Facing the Kaaba (Qibla) ✓"
                            } else if (relativeAngle > 0) {
                                "Turn ${(relativeAngle.roundToInt())}° Right ➔"
                            } else {
                                "Turn ${(-relativeAngle.roundToInt())}° Left ⬅"
                            },
                            fontFamily = EditorialSerifFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isAligned) headingColor else palette.textPrimary
                        )
                    }

                    Text(
                        text = if (isAligned) {
                            "Alhamdulillah — Aligned precisely with the Holy Sanctuary"
                        } else {
                            "Rotate gently until the golden Kaaba needle points upward"
                        },
                        fontSize = 11.5.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Icon(
                imageVector = Icons.Default.Navigation,
                contentDescription = "Device Facing Direction",
                tint = if (isAligned) palette.accent else palette.accentLight.copy(alpha = 0.85f),
                modifier = Modifier
                    .size(24.dp)
                    .padding(bottom = 2.dp)
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(292.dp)
                    .testTag("qibla_compass_dial")
            ) {
                // Atmospheric celestial aura + 8-point Rub el Hizb Astrolabe ring
                Canvas(modifier = Modifier.size(292.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                alignmentColor.copy(alpha = if (isAligned) 0.42f else 0.16f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.width / 2f
                        )
                    )
                    // Geometric 8-point Rub el Hizb star ring behind dial
                    val starSide = size.width * 0.68f
                    val starTopLeft = Offset(center.x - starSide / 2f, center.y - starSide / 2f)
                    val starRectSize = Size(starSide, starSide)
                    drawRect(
                        color = palette.accentLight.copy(alpha = if (isAligned) 0.34f else 0.14f),
                        topLeft = starTopLeft,
                        size = starRectSize,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    rotate(degrees = 45f, pivot = center) {
                        drawRect(
                            color = palette.accentLight.copy(alpha = if (isAligned) 0.34f else 0.14f),
                            topLeft = starTopLeft,
                            size = starRectSize,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    drawCircle(
                        color = if (isAligned) palette.accent else palette.cardBorder.copy(alpha = 0.8f),
                        radius = size.width / 2f - 8f,
                        style = Stroke(width = if (isAligned) 3.5f else 2f)
                    )
                    drawCircle(
                        color = palette.accentLight.copy(alpha = 0.3f),
                        radius = size.width / 2f - 18f,
                        style = Stroke(width = 1f)
                    )
                }

                Canvas(
                    modifier = Modifier
                        .size(266.dp)
                        .rotate(animatedRotation)
                        .testTag("qibla_compass_canvas")
                ) {
                    val radius = size.width / 2f
                    val center = Offset(radius, radius)

                    for (i in 0 until 360 step 15) {
                        val angleRad = Math.toRadians((i - 90).toDouble())
                        val isCardinal = i % 90 == 0
                        val isSemiCardinal = i % 45 == 0 && !isCardinal
                        val len = when {
                            isCardinal -> 24f
                            isSemiCardinal -> 16f
                            else -> 10f
                        }
                        val start = Offset(
                            (center.x + (radius - len - 10) * cos(angleRad)).toFloat(),
                            (center.y + (radius - len - 10) * sin(angleRad)).toFloat()
                        )
                        val end = Offset(
                            (center.x + (radius - 10) * cos(angleRad)).toFloat(),
                            (center.y + (radius - 10) * sin(angleRad)).toFloat()
                        )
                        drawLine(
                            color = when {
                                i == 0 -> Color(0xFFE53935)
                                isCardinal -> palette.accent
                                else -> palette.textSecondary.copy(alpha = 0.55f)
                            },
                            start = start,
                            end = end,
                            strokeWidth = if (isCardinal) 4.5f else if (isSemiCardinal) 3f else 1.5f
                        )
                    }

                    val qiblaRad = Math.toRadians((qiblaBearing - 90.0))
                    val qiblaTip = Offset(
                        (center.x + (radius - 36) * cos(qiblaRad)).toFloat(),
                        (center.y + (radius - 36) * sin(qiblaRad)).toFloat()
                    )

                    drawLine(
                        color = palette.accent,
                        start = center,
                        end = qiblaTip,
                        strokeWidth = 4.5f
                    )

                    drawCircle(
                        color = palette.accentLight,
                        radius = 12f,
                        center = qiblaTip
                    )
                    drawCircle(
                        color = palette.cordColor,
                        radius = 12f,
                        center = qiblaTip,
                        style = Stroke(width = 2.5f)
                    )
                }

                // Bespoke Geometric Kaaba Sanctuary Medallion
                Surface(
                    shape = CircleShape,
                    color = if (isAligned) palette.accent.copy(alpha = 0.25f) else palette.surface.copy(alpha = 0.92f),
                    border = BorderStroke(2.dp, if (isAligned) palette.accent else palette.accentLight.copy(alpha = 0.8f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(38.dp)) {
                            val cubeSize = size.minDimension * 0.84f
                            val left = (size.width - cubeSize) / 2f
                            val top = (size.height - cubeSize) / 2f
                            // Obsidian Kiswah sanctuary cube
                            drawRoundRect(
                                color = Color(0xFF15161A),
                                topLeft = Offset(left, top),
                                size = Size(cubeSize, cubeSize),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                            // Gold Kiswah Hizam calligraphy belt across upper third
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFC59B38), Color(0xFFF6DF85), Color(0xFFC59B38))
                                ),
                                topLeft = Offset(left, top + cubeSize * 0.24f),
                                size = Size(cubeSize, cubeSize * 0.14f)
                            )
                            // Golden Al-Multazam sanctuary door
                            drawRoundRect(
                                color = Color(0xFFE6BE53),
                                topLeft = Offset(left + cubeSize * 0.56f, top + cubeSize * 0.52f),
                                size = Size(cubeSize * 0.20f, cubeSize * 0.34f),
                                cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                            )
                            // Hairline gold border around Kaaba silhouette
                            drawRoundRect(
                                color = Color(0xFFD4AF37).copy(alpha = 0.7f),
                                topLeft = Offset(left, top),
                                size = Size(cubeSize, cubeSize),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SacredGlassCard(
                        palette = palette,
                        cornerRadius = 18.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(13.dp)) {
                            Text(
                                text = "Qibla Bearing",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${result.qiblaBearing}°",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                            Text(
                                text = "from True North",
                                fontSize = 10.sp,
                                color = palette.textSecondary.copy(alpha = 0.78f)
                            )
                        }
                    }

                    SacredGlassCard(
                        palette = palette,
                        cornerRadius = 18.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(13.dp)) {
                            Text(
                                text = "Current Heading",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${azimuthDegrees.roundToInt()}° $cardinalDirection",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                            Text(
                                text = if (isAligned) "Aligned with Qibla" else "Deviation: ${abs(relativeAngle.roundToInt())}°",
                                fontSize = 10.sp,
                                color = if (isAligned) palette.accent else palette.textSecondary.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SacredGlassCard(
                        palette = palette,
                        cornerRadius = 18.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(13.dp)) {
                            Text(
                                text = "Distance to Makkah",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${result.distanceToMakkahKm.roundToInt()} km",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                            Text(
                                text = "from ${selectedCity.name}",
                                fontSize = 10.sp,
                                color = palette.textSecondary.copy(alpha = 0.78f)
                            )
                        }
                    }

                    SacredGlassCard(
                        palette = palette,
                        cornerRadius = 18.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(13.dp)) {
                            Text(
                                text = "Holy Sanctuary",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.textSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "21.42° N, 39.83° E",
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = headingColor
                            )
                            Text(
                                text = "Makkah al-Mukarramah",
                                fontSize = 10.sp,
                                color = palette.textSecondary.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SacredGlassCard(
                palette = palette,
                cornerRadius = 18.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.CompassCalibration,
                        contentDescription = "Calibration",
                        tint = palette.accent,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Sensor Calibration & Guidance",
                            fontFamily = EditorialSerifFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = headingColor
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Hold your device flat like a physical compass in your palm. If the heading drifts, move the phone smoothly in a figure-8 motion away from metallic surfaces, laptops, or magnetic cases.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = palette.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isSensorAvailable) "✓ Compass sensor active (3-Axis Vector)" else "⚠️ Compass sensor unavailable on device",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSensorAvailable) headingColor else Color(0xFFE53935)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CityPickerDialog(
    currentCity: CityLocation,
    palette: AppThemeStyle,
    onDismiss: () -> Unit,
    onSelectCity: (CityLocation) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredCities = CityLocations.predefinedCities.filter {
        searchQuery.isBlank() ||
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.country.contains(searchQuery, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Select City for Qibla Bearing",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search city or country...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.height(280.dp)) {
                    items(filteredCities) { city ->
                        val isSelected = city.name.equals(currentCity.name, ignoreCase = true)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCity(city) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = city.name,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(text = city.country, fontSize = 11.sp, color = palette.textSecondary)
                            }
                            if (isSelected) {
                                Text(text = "✓", color = palette.accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
