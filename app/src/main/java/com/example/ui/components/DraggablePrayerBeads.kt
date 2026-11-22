package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class BeadTension(
    val title: String,
    val description: String,
    val dragDistancePx: Float
) {
    FIRM(
        title = "Firm Tension",
        description = "High resistance, prevents accidental skips",
        dragDistancePx = 175f
    ),
    STANDARD(
        title = "Standard Tension",
        description = "Authentic misbaha cord tension",
        dragDistancePx = 130f
    ),
    LIGHT(
        title = "Light Touch",
        description = "Gentle glide for rapid recitations",
        dragDistancePx = 85f
    )
}

enum class BeadMaterial(
    val displayName: String,
    val shortLabel: String,
    val baseColor: Color,
    val lightColor: Color,
    val darkColor: Color,
    val accentColor: Color,
    val isTextured: Boolean = false
) {
    OLIVE_WOOD(
        displayName = "Madinah Olive Wood",
        shortLabel = "Olive Wood",
        baseColor = Color(0xFF8D5428),
        lightColor = Color(0xFFD2985E),
        darkColor = Color(0xFF3A1C08),
        accentColor = GoldLight,
        isTextured = true
    ),
    TIGER_EYE(
        displayName = "Tiger's Eye Agate",
        shortLabel = "Tiger's Eye",
        baseColor = Color(0xFF985415),
        lightColor = Color(0xFFF5BA42),
        darkColor = Color(0xFF2B1103),
        accentColor = GoldLight,
        isTextured = true
    ),
    ROYAL_JADE(
        displayName = "Royal Emerald Jade",
        shortLabel = "Royal Jade",
        baseColor = Color(0xFF127B58),
        lightColor = Color(0xFF52DFA2),
        darkColor = Color(0xFF053323),
        accentColor = GoldLight
    ),
    PEARL(
        displayName = "Pearl of Noor",
        shortLabel = "Pearl",
        baseColor = Color(0xFFF0EBE4),
        lightColor = Color(0xFFFFFFFF),
        darkColor = Color(0xFFB3ABA4),
        accentColor = Color(0xFF5D6B7D)
    ),
    LAPIS_LAZULI(
        displayName = "Celestial Lapis",
        shortLabel = "Lapis",
        baseColor = Color(0xFF184299),
        lightColor = Color(0xFF508DF2),
        darkColor = Color(0xFF081842),
        accentColor = GoldLight,
        isTextured = true
    ),
    BLACK_ONYX(
        displayName = "Makkah Black Onyx",
        shortLabel = "Black Onyx",
        baseColor = Color(0xFF1C212B),
        lightColor = Color(0xFF7484A0),
        darkColor = Color(0xFF050609),
        accentColor = GoldLight
    ),
    AMBER_HONEY(
        displayName = "Baltic Honey Amber",
        shortLabel = "Honey Amber",
        baseColor = Color(0xFFB8550D),
        lightColor = Color(0xFFFFC247),
        darkColor = Color(0xFF4A1802),
        accentColor = Color(0xFFFFECAA),
        isTextured = true
    ),
    CARNELIAN_AQIQ(
        displayName = "Yemeni Aqiq Ruby",
        shortLabel = "Yemeni Aqiq",
        baseColor = Color(0xFF961B20),
        lightColor = Color(0xFFEA634B),
        darkColor = Color(0xFF3D0608),
        accentColor = GoldLight,
        isTextured = true
    ),
    TURQUOISE_FIROZA(
        displayName = "Nishapur Turquoise",
        shortLabel = "Turquoise",
        baseColor = Color(0xFF0D8A96),
        lightColor = Color(0xFF68DCE8),
        darkColor = Color(0xFF063F4A),
        accentColor = Color(0xFFE6F7FA),
        isTextured = true
    ),
    MADINAH_ROSE(
        displayName = "Madinah Rose Quartz",
        shortLabel = "Rose Quartz",
        baseColor = Color(0xFFC96D89),
        lightColor = Color(0xFFFFD1DF),
        darkColor = Color(0xFF66253E),
        accentColor = Color(0xFFFFE5EE)
    )
}

enum class BeadDesign(
    val title: String,
    val subtitle: String
) {
    CLASSIC_SMOOTH(
        title = "Classic Smooth",
        subtitle = "Mirror-polished natural gemstone & satin cord holes"
    ),
    MAMLUK_GOLD_BAND(
        title = "Mamluk Meridian Collar",
        subtitle = "Sculpted 3D metallic waist belt with raised beading"
    ),
    RUB_AL_HIZB(
        title = "Rub al-Hizb Medallion",
        subtitle = "Crisp flush-inlaid 8-pointed Alhambra star seal"
    ),
    ANDALUSIAN_LATTICE(
        title = "Andalusian Arabesque",
        subtitle = "Horizontal diamond chevron band around the equator"
    ),
    CRESCENT_INLAY(
        title = "Royal Hilal & Star",
        subtitle = "Flush-inlaid crescent moon & 8-point star"
    ),
    DAMASCENE_FILIGREE(
        title = "Damascene Lotus Rosette",
        subtitle = "8-petal carved rosette with side filigree accents"
    ),
    KUFI_GEOMETRIC(
        title = "Square Kufic Seal",
        subtitle = "Gem-faceted octagonal Kufic medallion cut"
    )
}

private data class InlayFinish(
    val highlight: Color,
    val mid: Color,
    val shadow: Color,
    val recessColor: Color,
    val recessAlpha: Float
)

private fun BeadMaterial.inlayFinish(): InlayFinish = when (this) {
    BeadMaterial.OLIVE_WOOD -> InlayFinish(
        // Warm 22k gold & cream-bronze sits naturally in olive wood
        highlight = Color(0xFFFFF4D6),
        mid = Color(0xFFE0B866),
        shadow = Color(0xFF8C6324),
        recessColor = Color(0xFF210D03),
        recessAlpha = 0.55f
    )
    BeadMaterial.TIGER_EYE -> InlayFinish(
        // Pale champagne ivory contrasts crisply against warm amber-brown chatoyancy
        highlight = Color(0xFFFFFAEB),
        mid = Color(0xFFF0D493),
        shadow = Color(0xFFA67833),
        recessColor = Color(0xFF1D0A02),
        recessAlpha = 0.58f
    )
    BeadMaterial.ROYAL_JADE -> InlayFinish(
        // Classic imperial champagne gold over deep nephrite jade
        highlight = Color(0xFFFFF2C4),
        mid = Color(0xFFE0B85A),
        shadow = Color(0xFF8C661A),
        recessColor = Color(0xFF021E14),
        recessAlpha = 0.56f
    )
    BeadMaterial.PEARL -> InlayFinish(
        // Oxidized gunmetal-rhodium & silver edge gives razor-sharp elegance on white pearl
        highlight = Color(0xFF6B778A),
        mid = Color(0xFF3E4959),
        shadow = Color(0xFF1E2530),
        recessColor = Color(0xFFFFFFFF),
        recessAlpha = 0.72f
    )
    BeadMaterial.LAPIS_LAZULI -> InlayFinish(
        // Warm 22k gold matching lapis pyrite flecks
        highlight = Color(0xFFFFF0B0),
        mid = Color(0xFFE3B74E),
        shadow = Color(0xFF8D6412),
        recessColor = Color(0xFF030B29),
        recessAlpha = 0.60f
    )
    BeadMaterial.BLACK_ONYX -> InlayFinish(
        // Pale watchmaker champagne-gold gleaming cleanly against jet onyx
        highlight = Color(0xFFFFF6D6),
        mid = Color(0xFFDDC06E),
        shadow = Color(0xFF826624),
        recessColor = Color(0xFF000000),
        recessAlpha = 0.65f
    )
    BeadMaterial.AMBER_HONEY -> InlayFinish(
        // Frosted warm ivory-gold floating softly in cognac amber
        highlight = Color(0xFFFFFDF2),
        mid = Color(0xFFF7E2A6),
        shadow = Color(0xFFBA8438),
        recessColor = Color(0xFF2D0D01),
        recessAlpha = 0.58f
    )
    BeadMaterial.CARNELIAN_AQIQ -> InlayFinish(
        // Warm rose-champagne pearl gold tailored to deep crimson agate
        highlight = Color(0xFFFFF2E6),
        mid = Color(0xFFEDBC92),
        shadow = Color(0xFF9E5F39),
        recessColor = Color(0xFF2A0204),
        recessAlpha = 0.58f
    )
    BeadMaterial.TURQUOISE_FIROZA -> InlayFinish(
        // Persian brushed sterling silver framed cleanly against deep teal
        highlight = Color(0xFFFFFFFF),
        mid = Color(0xFFD2EEF5),
        shadow = Color(0xFF6D9BA6),
        recessColor = Color(0xFF02232B),
        recessAlpha = 0.62f
    )
    BeadMaterial.MADINAH_ROSE -> InlayFinish(
        // Deep rose-garnet inlay with blush pearl catchlight harmonizes with rose quartz
        highlight = Color(0xFFAD3B5E),
        mid = Color(0xFF7D1C3B),
        shadow = Color(0xFF47081E),
        recessColor = Color(0xFFFFEDF2),
        recessAlpha = 0.65f
    )
}

@Composable
fun BeadCraftPreview(
    material: BeadMaterial,
    design: BeadDesign,
    isNightMode: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = (size.minDimension * 0.43f).coerceAtLeast(8f)
        drawArtisanBead(
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            radius = radius,
            material = material,
            design = design,
            isMarker = false,
            isHighlighted = false,
            isNightMode = isNightMode
        )
    }
}

private class NoorRippleWave(
    val id: Int,
    val originXFraction: Float,
    val isLapMilestone: Boolean
) {
    val progress = Animatable(0f)
}

@Composable
fun DraggablePrayerBeads(
    currentCount: Int,
    targetCount: Int,
    material: BeadMaterial,
    design: BeadDesign = BeadDesign.CLASSIC_SMOOTH,
    tension: BeadTension,
    singleBeadLock: Boolean,
    isNightMode: Boolean,
    noorRippleEnabled: Boolean = true,
    cordColor: Color = GoldDark,
    themeAccent: Color = GoldPrimary,
    themeAccentLight: Color = GoldLight,
    beadPullSeq: Int = 0,
    onBeadPulled: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val beadOffsetAnim = remember { Animatable(0f) }
    val tasselAngleAnim = remember { Animatable(0f) }
    val activeRipples = remember { mutableStateListOf<NoorRippleWave>() }
    val beadPopAnim = remember { Animatable(1f) }
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }
    var hasPassedBeadInCurrentGesture by remember { mutableStateOf(false) }
    var lastGestureTriggeredSeq by remember { mutableIntStateOf(0) }
    var lastHandledRippleSeq by remember { mutableIntStateOf(0) }
    var pendingOriginXFraction by remember { mutableFloatStateOf(0.5f) }
    var canvasWidthPx by remember { mutableFloatStateOf(0f) }

    val threshold = tension.dragDistancePx

    fun triggerTasselSwing(impulseDeg: Float) {
        coroutineScope.launch {
            val clamped = impulseDeg.coerceIn(-22f, 22f)
            tasselAngleAnim.snapTo(clamped)
            tasselAngleAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.34f,
                    stiffness = 110f
                )
            )
        }
    }

    fun spawnNoorRipple(seq: Int, isLap: Boolean) {
        if (!noorRippleEnabled) return
        while (activeRipples.size >= 4) {
            activeRipples.removeAt(0)
        }
        val wave = NoorRippleWave(
            id = seq,
            originXFraction = pendingOriginXFraction,
            isLapMilestone = isLap
        )
        pendingOriginXFraction = 0.5f
        activeRipples.add(wave)
        coroutineScope.launch {
            wave.progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (isLap) 1150 else 820,
                    easing = CubicBezierEasing(0.18f, 0.72f, 0.25f, 1.0f)
                )
            )
            activeRipples.remove(wave)
        }
    }

    LaunchedEffect(beadPullSeq) {
        if (beadPullSeq > 0 && beadPullSeq != lastHandledRippleSeq) {
            lastHandledRippleSeq = beadPullSeq
            val isLapMilestone = targetCount > 0 && currentCount == 0
            spawnNoorRipple(beadPullSeq, isLapMilestone)

            coroutineScope.launch {
                beadPopAnim.snapTo(1.07f)
                beadPopAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            if (beadPullSeq != lastGestureTriggeredSeq) {
                coroutineScope.launch {
                    beadOffsetAnim.animateTo(
                        targetValue = kotlin.math.round(beadOffsetAnim.value) + 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                triggerTasselSwing(9f)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .onSizeChanged { canvasWidthPx = it.width.toFloat() }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        lastGestureTriggeredSeq = beadPullSeq + 1
                        pendingOriginXFraction = if (canvasWidthPx > 0f) {
                            (tapOffset.x / canvasWidthPx).coerceIn(0.22f, 0.78f)
                        } else 0.5f
                        coroutineScope.launch {
                            beadOffsetAnim.animateTo(
                                targetValue = beadOffsetAnim.value + 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        triggerTasselSwing(11f)
                        onBeadPulled()
                    }
                )
            }
            .pointerInput(tension, singleBeadLock) {
                detectDragGestures(
                    onDragStart = {
                        accumulatedDrag = 0f
                        hasPassedBeadInCurrentGesture = false
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val deltaX = -dragAmount.x + (dragAmount.y * 0.20f)
                        val dragTilt = (tasselAngleAnim.value * 0.72f + (deltaX * 0.28f)).coerceIn(-22f, 22f)
                        coroutineScope.launch {
                            tasselAngleAnim.snapTo(dragTilt)
                        }

                        if (singleBeadLock && hasPassedBeadInCurrentGesture) {
                            val resistanceDamping = 0.12f
                            coroutineScope.launch {
                                beadOffsetAnim.snapTo(beadOffsetAnim.value + (deltaX * resistanceDamping / threshold))
                            }
                            return@detectDragGestures
                        }

                        accumulatedDrag += deltaX
                        coroutineScope.launch {
                            beadOffsetAnim.snapTo(beadOffsetAnim.value + (deltaX / threshold))
                        }

                        if (abs(accumulatedDrag) >= threshold) {
                            lastGestureTriggeredSeq = beadPullSeq + 1
                            pendingOriginXFraction = 0.5f
                            onBeadPulled()
                            accumulatedDrag = 0f
                            if (singleBeadLock) {
                                hasPassedBeadInCurrentGesture = true
                            }
                        }
                    },
                    onDragEnd = {
                        val target = kotlin.math.round(beadOffsetAnim.value)
                        coroutineScope.launch {
                            beadOffsetAnim.animateTo(
                                targetValue = target,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        }
                        coroutineScope.launch {
                            tasselAngleAnim.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.32f,
                                    stiffness = 105f
                                )
                            )
                        }
                        accumulatedDrag = 0f
                        hasPassedBeadInCurrentGesture = false
                    },
                    onDragCancel = {
                        val target = kotlin.math.round(beadOffsetAnim.value)
                        coroutineScope.launch {
                            beadOffsetAnim.animateTo(target)
                        }
                        coroutineScope.launch {
                            tasselAngleAnim.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = 0.35f,
                                    stiffness = 120f
                                )
                            )
                        }
                        accumulatedDrag = 0f
                        hasPassedBeadInCurrentGesture = false
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Balanced misbaha bead proportions (~6.5–7 graceful beads across a phone screen)
            val beadRadius = minOf(width * 0.088f, height * 0.21f)
                .coerceIn(21.dp.toPx(), 28.dp.toPx())
            val beadSpacing = beadRadius * 2.28f
            val centerY = (height * 0.38f).coerceAtLeast(beadRadius * 1.45f)
            val centerX = width * 0.50f
            val stringSag = beadRadius * 0.26f
            val centerCordY = centerY + stringSag * 0.85f

            // 1. Braided silk rosary string with natural catenary sag
            val cordShadowW = (beadRadius * 0.14f).coerceAtLeast(6f)
            val cordBodyW = (beadRadius * 0.10f).coerceAtLeast(4.5f)
            val cordWeaveW = (beadRadius * 0.048f).coerceAtLeast(2.2f)
            val dashStep = (beadRadius * 0.15f).coerceAtLeast(6f)
            val stringPath = Path().apply {
                moveTo(0f, centerY - stringSag * 0.35f)
                cubicTo(
                    width * 0.25f, centerY + stringSag,
                    width * 0.75f, centerY + stringSag,
                    width, centerY - stringSag * 0.35f
                )
            }

            drawPath(
                path = stringPath,
                color = Color.Black.copy(alpha = if (isNightMode) 0.65f else 0.22f),
                style = Stroke(width = cordShadowW, cap = StrokeCap.Round)
            )
            drawPath(
                path = stringPath,
                color = cordColor,
                style = Stroke(width = cordBodyW, cap = StrokeCap.Round)
            )
            drawPath(
                path = stringPath,
                color = themeAccentLight.copy(alpha = 0.85f),
                style = Stroke(
                    width = cordWeaveW,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashStep, dashStep), phase = 0f)
                )
            )

            // 2. Backdrop soft Noor Aura Halo behind center clasp & beads
            drawNoorBackdropGlow(
                activeRipples = activeRipples,
                width = width,
                centerX = centerX,
                centerCordY = centerCordY,
                beadRadius = beadRadius,
                isNightMode = isNightMode,
                themeAccent = themeAccent,
                themeAccentLight = themeAccentLight
            )

            // 3. Center Counter Divider & Swinging Karkousha Tassel below the clasp
            drawCenterMarkerAndTassel(
                centerX = centerX,
                centerY = centerCordY,
                beadRadius = beadRadius,
                canvasHeight = height,
                tasselAngleDeg = tasselAngleAnim.value,
                material = material,
                isNightMode = isNightMode,
                markerColorTheme = themeAccent,
                markerLightTheme = themeAccentLight
            )

            // 4. Render Balanced 3D Artisan Beads sliding across the cord
            val currentOffsetFraction = beadOffsetAnim.value
            val baseBeadIndex = currentOffsetFraction.toInt()
            val fractionalShift = (currentOffsetFraction - baseBeadIndex) * beadSpacing
            val beadsHalfCount = (width / beadSpacing).toInt() + 2

            for (i in -beadsHalfCount..beadsHalfCount) {
                val beadIndex = baseBeadIndex + i
                val beadX = centerX + (i * beadSpacing) - fractionalShift

                if (beadX < -beadRadius * 2 || beadX > width + beadRadius * 2) continue

                val normalizedX = (beadX - centerX) / (width * 0.5f)
                val curveY = centerY + stringSag * (1f - (normalizedX * normalizedX * 0.6f).coerceIn(0f, 1f))

                val isMarker = (abs(beadIndex) % 11 == 0) && (beadIndex != 0)
                val distanceFromCenter = abs(beadX - centerX)
                val isHighlighted = distanceFromCenter < (beadSpacing * 0.45f)
                val baseSize = if (isMarker) beadRadius * 1.07f else beadRadius
                val poppedSize = if (isHighlighted) baseSize * beadPopAnim.value else baseSize

                drawArtisanBead(
                    center = Offset(beadX, curveY),
                    radius = poppedSize,
                    material = material,
                    design = design,
                    isMarker = isMarker,
                    isHighlighted = isHighlighted,
                    isNightMode = isNightMode,
                    highlightAccent = themeAccent,
                    highlightAccentLight = themeAccentLight
                )
            }

            // 5. Luminous Foreground Noor Ripple Crests
            drawNoorForegroundCrests(
                activeRipples = activeRipples,
                width = width,
                centerX = centerX,
                centerCordY = centerCordY,
                beadRadius = beadRadius,
                isNightMode = isNightMode,
                themeAccent = themeAccent,
                themeAccentLight = themeAccentLight
            )
        }
    }
}

private fun DrawScope.drawNoorBackdropGlow(
    activeRipples: List<NoorRippleWave>,
    width: Float,
    centerX: Float,
    centerCordY: Float,
    beadRadius: Float,
    isNightMode: Boolean,
    themeAccent: Color,
    themeAccentLight: Color
) {
    activeRipples.forEach { wave ->
        val p = wave.progress.value
        if (p in 0.001f..0.996f) {
            val fade = (1f - p) * (1f - p * 0.35f)
            val tapX = width * wave.originXFraction
            val rippleCenter = Offset(
                x = centerX + (tapX - centerX) * 0.25f,
                y = centerCordY
            )
            val maxR = beadRadius * (if (wave.isLapMilestone) 4.4f else 3.5f)
            val haloR = beadRadius * 0.95f + (maxR - beadRadius * 0.95f) * p
            val nightBoost = if (isNightMode) 1.25f else 1.05f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        themeAccentLight.copy(alpha = (0.36f * fade * nightBoost).coerceIn(0f, 1f)),
                        themeAccent.copy(alpha = (0.18f * fade * nightBoost).coerceIn(0f, 1f)),
                        Color.Transparent
                    ),
                    center = rippleCenter,
                    radius = haloR
                ),
                radius = haloR,
                center = rippleCenter
            )

            val bandHalfH = (beadRadius * 0.30f).coerceAtLeast(10f)
            val shimmerSpan = width * (0.20f + p * 0.36f)
            clipRect(
                left = 0f,
                top = centerCordY - bandHalfH,
                right = width,
                bottom = centerCordY + bandHalfH
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeAccentLight.copy(alpha = (0.32f * fade * nightBoost).coerceIn(0f, 1f)),
                            Color.Transparent
                        ),
                        center = rippleCenter,
                        radius = shimmerSpan
                    ),
                    radius = shimmerSpan,
                    center = rippleCenter
                )
            }
        }
    }
}

private fun DrawScope.drawNoorForegroundCrests(
    activeRipples: List<NoorRippleWave>,
    width: Float,
    centerX: Float,
    centerCordY: Float,
    beadRadius: Float,
    isNightMode: Boolean,
    themeAccent: Color,
    themeAccentLight: Color
) {
    activeRipples.forEach { wave ->
        val p = wave.progress.value
        if (p in 0.001f..0.996f) {
            val fade = (1f - p) * (1f - p * 0.28f)
            val tapX = width * wave.originXFraction
            val rippleCenter = Offset(
                x = centerX + (tapX - centerX) * 0.25f,
                y = centerCordY
            )
            val maxR = beadRadius * (if (wave.isLapMilestone) 4.25f else 3.45f)
            val startR = beadRadius * 1.02f
            val ringRadius = startR + (maxR - startR) * p
            val nightBoost = if (isNightMode) 1.18f else 1.0f

            drawCircle(
                color = themeAccent.copy(alpha = (0.24f * fade * nightBoost).coerceIn(0f, 1f)),
                radius = ringRadius,
                center = rippleCenter,
                style = Stroke(width = (beadRadius * 0.11f).coerceAtLeast(5.5f) * (1f - 0.45f * p))
            )

            drawCircle(
                color = themeAccentLight.copy(alpha = (0.72f * fade * nightBoost).coerceIn(0f, 1f)),
                radius = ringRadius,
                center = rippleCenter,
                style = Stroke(width = (beadRadius * 0.042f).coerceAtLeast(2.2f) * (1f - 0.45f * p))
            )

            if (p > 0.16f) {
                val p2 = ((p - 0.16f) / 0.84f).coerceIn(0f, 1f)
                val fade2 = (1f - p2) * (1f - p2 * 0.3f)
                val echoMaxR = maxR * 0.78f
                val echoR = beadRadius * 0.98f + (echoMaxR - beadRadius * 0.98f) * p2
                drawCircle(
                    color = themeAccentLight.copy(alpha = (0.44f * fade2 * nightBoost).coerceIn(0f, 1f)),
                    radius = echoR,
                    center = rippleCenter,
                    style = Stroke(width = (beadRadius * 0.032f).coerceAtLeast(1.6f) * (1f - 0.35f * p2))
                )
            }
        }
    }
}

private fun DrawScope.drawArtisanBead(
    center: Offset,
    radius: Float,
    material: BeadMaterial,
    design: BeadDesign = BeadDesign.CLASSIC_SMOOTH,
    isMarker: Boolean,
    isHighlighted: Boolean,
    isNightMode: Boolean,
    highlightAccent: Color = GoldPrimary,
    highlightAccentLight: Color = GoldLight
) {
    val finish = material.inlayFinish()

    // 1. Soft Ambient & Contact Drop Shadow for physical separation from backdrop
    drawCircle(
        color = Color.Black.copy(alpha = if (isNightMode) 0.56f else 0.16f),
        radius = radius * 1.13f,
        center = Offset(center.x + radius * 0.05f, center.y + radius * 0.12f)
    )
    drawCircle(
        color = Color.Black.copy(alpha = if (isNightMode) 0.65f else 0.24f),
        radius = radius * 1.02f,
        center = Offset(center.x + radius * 0.025f, center.y + radius * 0.06f)
    )

    // 2. Soft Focal Clasp Halo BEHIND the bead (never obscures the stone or engraving)
    if (isHighlighted) {
        val auraLight = lerp(material.lightColor, highlightAccentLight, 0.45f)
        val auraMid = lerp(material.baseColor, highlightAccent, 0.50f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    auraLight.copy(alpha = 0.58f),
                    auraMid.copy(alpha = 0.26f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.88f
            ),
            radius = radius * 1.88f,
            center = center
        )
    }

    // 3. Delicate Curved Metallic End-Caps on every 11th Marker Imamah Bead
    if (isMarker) {
        val capX = radius * 0.94f
        val capBrush = Brush.verticalGradient(
            colors = listOf(finish.highlight, finish.mid, finish.shadow),
            startY = center.y - radius * 0.28f,
            endY = center.y + radius * 0.28f
        )
        listOf(-1f, 1f).forEach { dir ->
            val capPath = Path().apply {
                moveTo(center.x + dir * (capX + radius * 0.20f), center.y - radius * 0.14f)
                lineTo(center.x + dir * (capX - radius * 0.06f), center.y - radius * 0.27f)
                quadraticTo(
                    center.x + dir * (capX - radius * 0.01f),
                    center.y,
                    center.x + dir * (capX - radius * 0.06f),
                    center.y + radius * 0.27f
                )
                lineTo(center.x + dir * (capX + radius * 0.20f), center.y + radius * 0.14f)
                close()
            }
            drawPath(path = capPath, brush = capBrush)
        }
    }

    // 4. Studio-Lit 3D Sphere Gradient (Key -> Gemstone Body -> Deep Rim -> Bounce Light)
    val beadClip = Path().apply {
        addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                material.lightColor,
                material.baseColor,
                material.darkColor,
                Color.Black.copy(alpha = 0.56f)
            ),
            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.34f),
            radius = radius * 1.38f
        ),
        radius = radius,
        center = center
    )

    clipPath(beadClip) {
        // 5. Internal Mineral Texture & Subsurface Depth
        drawMaterialTexture(center = center, radius = radius, material = material, finish = finish)

        // 6. Sculptural Islamic Craft & Directional Inlay
        drawBeadInlayCraft(center = center, radius = radius, finish = finish, design = design)

        // 7. Soft Bottom-Right Studio Bounce Reflection & Subsurface Rim
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(material.lightColor.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(center.x + radius * 0.45f, center.y + radius * 0.45f),
                radius = radius * 0.55f
            ),
            radius = radius * 0.55f,
            center = Offset(center.x + radius * 0.45f, center.y + radius * 0.45f)
        )
        drawCircle(
            color = material.lightColor.copy(alpha = if (isNightMode) 0.30f else 0.38f),
            radius = radius * 0.95f,
            center = Offset(center.x + radius * 0.03f, center.y + radius * 0.03f),
            style = Stroke(width = (radius * 0.032f).coerceAtLeast(1.4f))
        )
    }

    // 8. Clean Recessed Cord-Hole Passages along the Horizontal Axis
    val holeX = radius * 0.89f
    val holeRx = radius * 0.075f
    val holeRy = radius * 0.135f
    listOf(-holeX, holeX).forEach { dx ->
        drawOval(
            color = Color.Black.copy(alpha = 0.62f),
            topLeft = Offset(center.x + dx - holeRx, center.y - holeRy),
            size = Size(holeRx * 2f, holeRy * 2f)
        )
        drawOval(
            color = finish.mid.copy(alpha = 0.65f),
            topLeft = Offset(center.x + dx - holeRx, center.y - holeRy),
            size = Size(holeRx * 2f, holeRy * 2f),
            style = Stroke(width = (radius * 0.018f).coerceAtLeast(0.8f))
        )
    }

    // 9. Fine Marker Crown Ring on Every 11th Bead
    if (isMarker) {
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(finish.highlight, finish.mid, finish.shadow),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            ),
            radius = radius * 0.88f,
            center = center,
            style = Stroke(width = (radius * 0.034f).coerceAtLeast(1.6f))
        )
    }

    // 10. Crisp Upper-Left Specular Jewel Reflection (never dims center craft)
    val specAlpha = if (material in listOf(
            BeadMaterial.PEARL,
            BeadMaterial.ROYAL_JADE,
            BeadMaterial.BLACK_ONYX,
            BeadMaterial.CARNELIAN_AQIQ,
            BeadMaterial.TURQUOISE_FIROZA,
            BeadMaterial.MADINAH_ROSE
        ) || isMarker
    ) 0.72f else 0.56f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = specAlpha), Color.Transparent),
            center = Offset(center.x - radius * 0.44f, center.y - radius * 0.44f),
            radius = radius * 0.25f
        ),
        radius = radius * 0.25f,
        center = Offset(center.x - radius * 0.44f, center.y - radius * 0.44f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.90f),
        radius = radius * 0.068f,
        center = Offset(center.x - radius * 0.37f, center.y - radius * 0.48f)
    )

    // 11. Subtle Outer Clasp Rim Highlight when bead rests at center
    if (isHighlighted) {
        drawCircle(
            color = lerp(finish.highlight, highlightAccentLight, 0.45f).copy(alpha = 0.52f),
            radius = radius * 1.015f,
            center = center,
            style = Stroke(width = (radius * 0.028f).coerceAtLeast(1.4f))
        )
    }
}

private fun DrawScope.drawMaterialTexture(
    center: Offset,
    radius: Float,
    material: BeadMaterial,
    finish: InlayFinish
) {
    when (material) {
        BeadMaterial.OLIVE_WOOD -> {
            // Smooth flowing diagonal wood-grain ribbons following spherical curvature
            for (g in -1..1) {
                val yShift = g * radius * 0.38f
                val grain = Path().apply {
                    moveTo(center.x - radius * 1.05f, center.y + yShift - radius * 0.16f)
                    cubicTo(
                        center.x - radius * 0.35f, center.y + yShift + radius * 0.18f,
                        center.x + radius * 0.35f, center.y + yShift - radius * 0.22f,
                        center.x + radius * 1.05f, center.y + yShift + radius * 0.10f
                    )
                }
                drawPath(
                    path = grain,
                    color = Color(0xFF3E1C06).copy(alpha = 0.24f),
                    style = Stroke(width = (radius * 0.065f).coerceAtLeast(1.8f), cap = StrokeCap.Round)
                )
            }
        }

        BeadMaterial.TIGER_EYE -> {
            // Warm glowing diagonal chatoyant silk sheen across the stone
            val silk = Path().apply {
                moveTo(center.x - radius * 1.1f, center.y - radius * 0.36f)
                quadraticTo(center.x, center.y - radius * 0.18f, center.x + radius * 1.1f, center.y - radius * 0.06f)
                lineTo(center.x + radius * 1.1f, center.y + radius * 0.26f)
                quadraticTo(center.x, center.y + radius * 0.14f, center.x - radius * 1.1f, center.y - radius * 0.04f)
                close()
            }
            drawPath(
                path = silk,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE5A435).copy(alpha = 0.42f),
                        Color(0xFFFFEE9C).copy(alpha = 0.56f),
                        Color(0xFF9C5414).copy(alpha = 0.34f)
                    ),
                    start = Offset(center.x - radius, center.y - radius * 0.3f),
                    end = Offset(center.x + radius, center.y + radius * 0.3f)
                )
            )
        }

        BeadMaterial.ROYAL_JADE -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF72F2B7).copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(center.x + radius * 0.22f, center.y + radius * 0.24f),
                    radius = radius * 0.72f
                ),
                radius = radius * 0.72f,
                center = Offset(center.x + radius * 0.22f, center.y + radius * 0.24f)
            )
        }

        BeadMaterial.PEARL -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFDCEB).copy(alpha = 0.36f),
                        Color(0xFFD6F5FF).copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(center.x + radius * 0.20f, center.y + radius * 0.22f),
                    radius = radius * 0.75f
                ),
                radius = radius * 0.75f,
                center = Offset(center.x + radius * 0.20f, center.y + radius * 0.22f)
            )
        }

        BeadMaterial.LAPIS_LAZULI -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF4B8BFF).copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(center.x + radius * 0.24f, center.y + radius * 0.24f),
                    radius = radius * 0.70f
                ),
                radius = radius * 0.70f,
                center = Offset(center.x + radius * 0.24f, center.y + radius * 0.24f)
            )
            listOf(
                Triple(0.38f, -0.32f, 0.036f),
                Triple(-0.34f, 0.36f, 0.032f),
                Triple(0.42f, 0.22f, 0.028f),
                Triple(-0.44f, -0.18f, 0.026f)
            ).forEach { (ox, oy, sr) ->
                drawCircle(
                    color = finish.highlight.copy(alpha = 0.65f),
                    radius = (radius * sr).coerceAtLeast(1.0f),
                    center = Offset(center.x + radius * ox, center.y + radius * oy)
                )
            }
        }

        BeadMaterial.BLACK_ONYX -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF93A8C4).copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(center.x + radius * 0.26f, center.y + radius * 0.26f),
                    radius = radius * 0.64f
                ),
                radius = radius * 0.64f,
                center = Offset(center.x + radius * 0.26f, center.y + radius * 0.26f)
            )
        }

        BeadMaterial.AMBER_HONEY -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD85E).copy(alpha = 0.48f), Color.Transparent),
                    center = Offset(center.x + radius * 0.20f, center.y + radius * 0.22f),
                    radius = radius * 0.76f
                ),
                radius = radius * 0.76f,
                center = Offset(center.x + radius * 0.20f, center.y + radius * 0.22f)
            )
        }

        BeadMaterial.CARNELIAN_AQIQ -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF885E).copy(alpha = 0.38f), Color.Transparent),
                    center = Offset(center.x + radius * 0.22f, center.y + radius * 0.24f),
                    radius = radius * 0.74f
                ),
                radius = radius * 0.74f,
                center = Offset(center.x + radius * 0.22f, center.y + radius * 0.24f)
            )
        }

        BeadMaterial.TURQUOISE_FIROZA -> {
            val matrix = Path().apply {
                moveTo(center.x - radius * 0.85f, center.y + radius * 0.35f)
                quadraticTo(center.x - radius * 0.25f, center.y + radius * 0.50f, center.x + radius * 0.40f, center.y + radius * 0.66f)
                moveTo(center.x + radius * 0.28f, center.y - radius * 0.68f)
                quadraticTo(center.x + radius * 0.52f, center.y - radius * 0.35f, center.x + radius * 0.82f, center.y - radius * 0.22f)
            }
            drawPath(
                path = matrix,
                color = Color(0xFF362815).copy(alpha = 0.28f),
                style = Stroke(width = (radius * 0.025f).coerceAtLeast(0.8f), cap = StrokeCap.Round)
            )
        }

        BeadMaterial.MADINAH_ROSE -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE8F0).copy(alpha = 0.40f), Color.Transparent),
                    center = Offset(center.x + radius * 0.22f, center.y + radius * 0.22f),
                    radius = radius * 0.76f
                ),
                radius = radius * 0.76f,
                center = Offset(center.x + radius * 0.22f, center.y + radius * 0.22f)
            )
        }
    }
}

private fun DrawScope.drawBeadInlayCraft(
    center: Offset,
    radius: Float,
    finish: InlayFinish,
    design: BeadDesign
) {
    if (design == BeadDesign.CLASSIC_SMOOTH) return

    val recess = finish.recessColor.copy(alpha = finish.recessAlpha)
    val shadowShift = (radius * 0.022f).coerceAtLeast(0.9f)
    val metalBrush = Brush.linearGradient(
        colors = listOf(finish.highlight, finish.mid, finish.shadow),
        start = Offset(center.x - radius * 0.55f, center.y - radius * 0.55f),
        end = Offset(center.x + radius * 0.55f, center.y + radius * 0.55f)
    )

    // Helper for clean directional bevel engraving (recessed shadow shifted +dx/+dy, metallic face cleanly aligned)
    fun drawBevelStroke(path: Path, width: Float, join: StrokeJoin = StrokeJoin.Round) {
        drawPath(
            path = path,
            color = recess,
            style = Stroke(width = width * 1.32f, cap = StrokeCap.Round, join = join)
        )
        drawPath(
            path = path,
            brush = metalBrush,
            style = Stroke(width = width, cap = StrokeCap.Round, join = join)
        )
    }

    when (design) {
        BeadDesign.CLASSIC_SMOOTH -> Unit

        BeadDesign.MAMLUK_GOLD_BAND -> {
            // Sculpted 3D metallic waist belt curving naturally along spherical longitude
            val halfW = radius * 0.145f
            val bow = radius * 0.16f
            val collarPath = Path().apply {
                moveTo(center.x - halfW, center.y - radius)
                quadraticTo(center.x - halfW + bow, center.y, center.x - halfW, center.y + radius)
                lineTo(center.x + halfW, center.y + radius)
                quadraticTo(center.x + halfW + bow, center.y, center.x + halfW, center.y - radius)
                close()
            }
            // Spherical light shading vertically along the belt
            drawPath(
                path = collarPath,
                brush = Brush.verticalGradient(
                    colors = listOf(finish.shadow, finish.highlight, finish.mid, finish.shadow),
                    startY = center.y - radius,
                    endY = center.y + radius
                )
            )
            // Crisp flanking filigree wire rims
            val leftRim = Path().apply {
                moveTo(center.x - halfW, center.y - radius)
                quadraticTo(center.x - halfW + bow, center.y, center.x - halfW, center.y + radius)
            }
            val rightRim = Path().apply {
                moveTo(center.x + halfW, center.y - radius)
                quadraticTo(center.x + halfW + bow, center.y, center.x + halfW, center.y + radius)
            }
            val rimW = (radius * 0.028f).coerceAtLeast(1.0f)
            drawPath(path = leftRim, color = recess, style = Stroke(width = rimW))
            drawPath(path = rightRim, color = recess, style = Stroke(width = rimW))

            // 5 delicately domed granulation pearls down the center meridian
            for (step in -2..2) {
                val t = step / 2.65f
                val py = center.y + t * radius * 0.78f
                val px = center.x + bow * 0.50f * (1f - t * t)
                val dotR = (radius * 0.048f).coerceAtLeast(1.4f)
                drawCircle(color = recess, radius = dotR * 1.15f, center = Offset(px + shadowShift * 0.5f, py + shadowShift * 0.5f))
                drawCircle(color = finish.highlight, radius = dotR, center = Offset(px, py))
            }
        }

        BeadDesign.RUB_AL_HIZB -> {
            // Crisp interlocking Alhambra 8-pointed Rub al-Hizb wire inlay flush with the bead surface
            val sqHalf = radius * 0.39f
            val strokeW = (radius * 0.056f).coerceAtLeast(1.7f)

            val starPath = Path().apply {
                addRect(Rect(center.x - sqHalf, center.y - sqHalf, center.x + sqHalf, center.y + sqHalf))
            }
            rotate(degrees = 0f, pivot = center) {
                drawPath(path = starPath, color = recess, style = Stroke(width = strokeW * 1.38f, join = StrokeJoin.Round))
                drawPath(path = starPath, brush = metalBrush, style = Stroke(width = strokeW, join = StrokeJoin.Round))
            }
            rotate(degrees = 45f, pivot = center) {
                drawPath(path = starPath, color = recess, style = Stroke(width = strokeW * 1.38f, join = StrokeJoin.Round))
                drawPath(path = starPath, brush = metalBrush, style = Stroke(width = strokeW, join = StrokeJoin.Round))
            }
            drawCircle(color = recess, radius = radius * 0.085f, center = Offset(center.x + shadowShift * 0.5f, center.y + shadowShift * 0.5f))
            drawCircle(color = finish.highlight, radius = radius * 0.070f, center = center)
        }

        BeadDesign.ANDALUSIAN_LATTICE -> {
            // Clean horizontal woven chevron & diamond belt wrapping smoothly along the cord equator
            val bandH = radius * 0.28f
            val strokeW = (radius * 0.046f).coerceAtLeast(1.4f)
            val bow = radius * 0.09f

            val topEdge = Path().apply {
                moveTo(center.x - radius, center.y - bandH)
                quadraticTo(center.x, center.y - bandH + bow, center.x + radius, center.y - bandH)
            }
            val bottomEdge = Path().apply {
                moveTo(center.x - radius, center.y + bandH)
                quadraticTo(center.x, center.y + bandH + bow, center.x + radius, center.y + bandH)
            }
            drawBevelStroke(topEdge, strokeW * 0.85f)
            drawBevelStroke(bottomEdge, strokeW * 0.85f)

            // Crisp continuous horizontal zig-zag chevron forming 3 balanced diamonds across the face
            val chevron = Path().apply {
                val seg = radius * 0.42f
                moveTo(center.x - seg * 2.5f, center.y)
                lineTo(center.x - seg * 1.5f, center.y - bandH * 0.78f + bow * 0.4f)
                lineTo(center.x - seg * 0.5f, center.y + bandH * 0.78f + bow * 0.7f)
                lineTo(center.x + seg * 0.5f, center.y - bandH * 0.78f + bow * 0.7f)
                lineTo(center.x + seg * 1.5f, center.y + bandH * 0.78f + bow * 0.4f)
                lineTo(center.x + seg * 2.5f, center.y)
            }
            val chevronMirror = Path().apply {
                val seg = radius * 0.42f
                moveTo(center.x - seg * 2.5f, center.y)
                lineTo(center.x - seg * 1.5f, center.y + bandH * 0.78f + bow * 0.4f)
                lineTo(center.x - seg * 0.5f, center.y - bandH * 0.78f + bow * 0.7f)
                lineTo(center.x + seg * 0.5f, center.y + bandH * 0.78f + bow * 0.7f)
                lineTo(center.x + seg * 1.5f, center.y - bandH * 0.78f + bow * 0.4f)
                lineTo(center.x + seg * 2.5f, center.y)
            }
            drawBevelStroke(chevron, strokeW)
            drawBevelStroke(chevronMirror, strokeW)

            // Small central jewel beads inside each woven diamond
            listOf(-radius * 0.42f, 0f, radius * 0.42f).forEach { dx ->
                drawCircle(color = finish.highlight, radius = (radius * 0.042f).coerceAtLeast(1.3f), center = Offset(center.x + dx, center.y + bow * 0.45f))
            }
        }

        BeadDesign.CRESCENT_INLAY -> {
            // Flush-inlaid Ottoman Crescent & 8-point Star with clean directional drop shadow
            val outerR = radius * 0.36f
            val moonCenter = Offset(center.x - radius * 0.07f, center.y + radius * 0.02f)
            val outerMoon = Path().apply {
                addOval(Rect(moonCenter.x - outerR, moonCenter.y - outerR, moonCenter.x + outerR, moonCenter.y + outerR))
            }
            val cutR = outerR * 0.77f
            val cutCenter = Offset(moonCenter.x + outerR * 0.36f, moonCenter.y - outerR * 0.15f)
            val innerCut = Path().apply {
                addOval(Rect(cutCenter.x - cutR, cutCenter.y - cutR, cutCenter.x + cutR, cutCenter.y + cutR))
            }
            val crescentPath = Path.combine(PathOperation.Difference, outerMoon, innerCut)

            drawPath(
                path = crescentPath,
                color = recess,
                style = Stroke(width = (radius * 0.048f).coerceAtLeast(1.4f))
            )
            drawPath(path = crescentPath, brush = metalBrush)

            val starCenter = Offset(center.x + radius * 0.22f, center.y - radius * 0.09f)
            val starOuterR = (radius * 0.165f).coerceAtLeast(3.2f)
            val starInnerR = starOuterR * 0.42f
            val starPath = Path().apply {
                for (p in 0 until 16) {
                    val r = if (p % 2 == 0) starOuterR else starInnerR
                    val ang = Math.toRadians((p * 22.5) - 90.0)
                    val px = starCenter.x + (cos(ang) * r).toFloat()
                    val py = starCenter.y + (sin(ang) * r).toFloat()
                    if (p == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(path = starPath, color = recess, style = Stroke(width = (radius * 0.036f).coerceAtLeast(1.1f)))
            drawPath(path = starPath, brush = metalBrush)
        }

        BeadDesign.DAMASCENE_FILIGREE -> {
            // 8-petal carved rosette mandala with gentle axial leaf accents toward the cord holes
            val petalCount = 8
            val strokeW = (radius * 0.046f).coerceAtLeast(1.4f)
            val petalLen = radius * 0.56f
            val petalSpread = radius * 0.155f

            for (i in 0 until petalCount) {
                val deg = i * (360f / petalCount)
                rotate(degrees = deg, pivot = center) {
                    val petal = Path().apply {
                        moveTo(center.x, center.y - radius * 0.14f)
                        cubicTo(
                            center.x + petalSpread, center.y - petalLen * 0.62f,
                            center.x + petalSpread * 0.52f, center.y - petalLen,
                            center.x, center.y - petalLen
                        )
                        cubicTo(
                            center.x - petalSpread * 0.52f, center.y - petalLen,
                            center.x - petalSpread, center.y - petalLen * 0.62f,
                            center.x, center.y - radius * 0.14f
                        )
                        close()
                    }
                    drawPath(path = petal, color = recess, style = Stroke(width = strokeW * 1.35f))
                    drawPath(path = petal, color = finish.mid.copy(alpha = 0.25f))
                    drawPath(path = petal, brush = metalBrush, style = Stroke(width = strokeW))
                }
            }
            // Subtle flanking axis filigree dots pointing cleanly toward string holes
            listOf(-radius * 0.66f, radius * 0.66f).forEach { dx ->
                drawCircle(color = finish.highlight, radius = (radius * 0.040f).coerceAtLeast(1.2f), center = Offset(center.x + dx, center.y))
            }
            drawCircle(color = recess, radius = radius * 0.16f, center = Offset(center.x + shadowShift * 0.4f, center.y + shadowShift * 0.4f))
            drawCircle(brush = metalBrush, radius = radius * 0.145f, center = center)
        }

        BeadDesign.KUFI_GEOMETRIC -> {
            // Faceted geometric octagonal Kufic seal with soft facet plane shading & crisp inlaid wires
            val strokeW = (radius * 0.052f).coerceAtLeast(1.6f)
            fun makeOctagon(r: Float, rotDeg: Float): Path = Path().apply {
                for (v in 0 until 8) {
                    val ang = Math.toRadians(v * 45.0 + rotDeg)
                    val px = center.x + (cos(ang) * r).toFloat()
                    val py = center.y + (sin(ang) * r).toFloat()
                    if (v == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            val outerOct = makeOctagon(radius * 0.56f, 22.5f)
            val innerOct = makeOctagon(radius * 0.30f, 0f)

            // Subtle sunlit-vs-shaded jewel facet tint inside the outer medallion
            drawPath(
                path = outerOct,
                brush = Brush.linearGradient(
                    colors = listOf(finish.highlight.copy(alpha = 0.14f), finish.shadow.copy(alpha = 0.18f)),
                    start = Offset(center.x - radius * 0.4f, center.y - radius * 0.4f),
                    end = Offset(center.x + radius * 0.4f, center.y + radius * 0.4f)
                )
            )
            drawBevelStroke(outerOct, strokeW)
            drawBevelStroke(innerOct, strokeW * 0.90f)
            drawCircle(color = finish.highlight, radius = radius * 0.068f, center = center)
        }
    }
}

private fun DrawScope.drawCenterMarkerAndTassel(
    centerX: Float,
    centerY: Float,
    beadRadius: Float,
    canvasHeight: Float,
    tasselAngleDeg: Float,
    material: BeadMaterial,
    isNightMode: Boolean,
    markerColorTheme: Color = GoldPrimary,
    markerLightTheme: Color = GoldLight
) {
    val finish = material.inlayFinish()
    val markerColor = if (isNightMode) markerLightTheme else markerColorTheme
    val glowColor = if (isNightMode) markerColorTheme.copy(alpha = 0.35f) else markerLightTheme.copy(alpha = 0.45f)

    val topY = centerY - beadRadius * 1.48f
    val bottomY = centerY + beadRadius * 1.28f
    val arrowW = (beadRadius * 0.16f).coerceAtLeast(7f)
    val arrowH = (beadRadius * 0.22f).coerceAtLeast(10f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor, Color.Transparent),
            center = Offset(centerX, centerY),
            radius = beadRadius * 1.85f
        ),
        radius = beadRadius * 1.85f,
        center = Offset(centerX, centerY)
    )

    val topArrow = Path().apply {
        moveTo(centerX, topY + arrowH)
        lineTo(centerX - arrowW, topY)
        lineTo(centerX + arrowW, topY)
        close()
    }
    drawPath(path = topArrow, color = markerColor)

    val bottomArrow = Path().apply {
        moveTo(centerX, bottomY - arrowH)
        lineTo(centerX - arrowW * 0.9f, bottomY)
        lineTo(centerX + arrowW * 0.9f, bottomY)
        close()
    }
    drawPath(path = bottomArrow, color = markerColor)

    drawLine(
        color = markerColor.copy(alpha = 0.38f),
        start = Offset(centerX, topY + arrowH * 1.3f),
        end = Offset(centerX, bottomY - arrowH * 1.2f),
        strokeWidth = (beadRadius * 0.036f).coerceAtLeast(1.8f),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(beadRadius * 0.14f, beadRadius * 0.14f), 0f)
    )

    val availableBelow = (canvasHeight - bottomY - 10f).coerceAtLeast(42f)
    val tasselTotalLen = availableBelow.coerceIn(beadRadius * 1.35f, beadRadius * 2.35f)
    val pivot = Offset(centerX, bottomY + beadRadius * 0.06f)

    val silkBase = when (material) {
        BeadMaterial.ROYAL_JADE -> if (isNightMode) EmeraldPrimary else EmeraldDeep
        BeadMaterial.LAPIS_LAZULI -> Color(0xFF1F4E8C)
        BeadMaterial.TIGER_EYE -> Color(0xFF8C4618)
        BeadMaterial.PEARL -> if (isNightMode) Color(0xFF5D6B7D) else Color(0xFF3E4B5C)
        BeadMaterial.OLIVE_WOOD -> if (isNightMode) Color(0xFF6B3E1E) else Color(0xFF4F2B12)
        BeadMaterial.BLACK_ONYX -> if (isNightMode) GoldDark else Color(0xFF262A34)
        BeadMaterial.AMBER_HONEY -> Color(0xFF9E4B0E)
        BeadMaterial.CARNELIAN_AQIQ -> Color(0xFF7D1418)
        BeadMaterial.TURQUOISE_FIROZA -> Color(0xFF0A6673)
        BeadMaterial.MADINAH_ROSE -> Color(0xFF8D3B56)
    }
    val silkHighlight = when (material) {
        BeadMaterial.ROYAL_JADE -> Color(0xFF4BE3A6)
        BeadMaterial.LAPIS_LAZULI -> Color(0xFF5D9CFF)
        BeadMaterial.TIGER_EYE -> Color(0xFFE59D44)
        BeadMaterial.PEARL -> Color(0xFFC2CEDB)
        BeadMaterial.OLIVE_WOOD -> Color(0xFFD9B282)
        BeadMaterial.BLACK_ONYX -> GoldLight
        BeadMaterial.AMBER_HONEY -> Color(0xFFF6B042)
        BeadMaterial.CARNELIAN_AQIQ -> Color(0xFFE05D44)
        BeadMaterial.TURQUOISE_FIROZA -> Color(0xFF5DE3F2)
        BeadMaterial.MADINAH_ROSE -> Color(0xFFF3B3C8)
    }

    rotate(degrees = tasselAngleDeg, pivot = pivot) {
        drawCircle(
            color = finish.mid,
            radius = (beadRadius * 0.105f).coerceAtLeast(5.0f),
            center = pivot,
            style = Stroke(width = (beadRadius * 0.048f).coerceAtLeast(2.4f))
        )

        val capTopY = pivot.y + beadRadius * 0.09f
        val capHeight = (tasselTotalLen * 0.25f).coerceIn(beadRadius * 0.24f, beadRadius * 0.44f)
        val capBottomY = capTopY + capHeight
        val capTopHalfW = beadRadius * 0.115f
        val capBottomHalfW = beadRadius * 0.24f

        val knotCapPath = Path().apply {
            moveTo(centerX - capTopHalfW, capTopY)
            lineTo(centerX + capTopHalfW, capTopY)
            lineTo(centerX + capBottomHalfW, capBottomY)
            lineTo(centerX - capBottomHalfW, capBottomY)
            close()
        }
        drawPath(
            path = knotCapPath,
            brush = Brush.horizontalGradient(
                colors = listOf(finish.shadow, finish.highlight, finish.mid, finish.shadow),
                startX = centerX - capBottomHalfW,
                endX = centerX + capBottomHalfW
            )
        )

        drawLine(
            color = finish.highlight,
            start = Offset(centerX - capBottomHalfW - 1f, capBottomY),
            end = Offset(centerX + capBottomHalfW + 1f, capBottomY),
            strokeWidth = (beadRadius * 0.048f).coerceAtLeast(2.4f),
            cap = StrokeCap.Round
        )

        val fringeTopY = capBottomY + beadRadius * 0.04f
        val fringeBottomY = pivot.y + tasselTotalLen
        val strandCount = 9
        for (s in 0 until strandCount) {
            val fraction = (s / (strandCount - 1).toFloat()) - 0.5f
            val startX = centerX + fraction * (capBottomHalfW * 1.65f)
            val endX = centerX + fraction * (capBottomHalfW * 3.1f)
            val curveCtrlX = centerX + fraction * (capBottomHalfW * 2.1f)
            val strandEndY = fringeBottomY - abs(fraction) * (beadRadius * 0.12f)

            val strandPath = Path().apply {
                moveTo(startX, fringeTopY)
                quadraticTo(
                    curveCtrlX,
                    (fringeTopY + strandEndY) * 0.55f,
                    endX,
                    strandEndY
                )
            }
            val isAccentStrand = s % 2 == 1
            drawPath(
                path = strandPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isAccentStrand) silkHighlight else silkBase,
                        silkBase.copy(alpha = 0.88f),
                        (if (isAccentStrand) finish.highlight else silkHighlight).copy(alpha = 0.78f)
                    ),
                    startY = fringeTopY,
                    endY = strandEndY
                ),
                style = Stroke(
                    width = (beadRadius * (if (isAccentStrand) 0.044f else 0.056f)).coerceAtLeast(2.0f),
                    cap = StrokeCap.Round
                )
            )
        }
    }
}
