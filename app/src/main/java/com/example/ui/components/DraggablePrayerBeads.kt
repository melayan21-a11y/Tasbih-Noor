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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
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
import kotlin.math.PI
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
        highlight = Color(0xFFFFF4D6),
        mid = Color(0xFFE0B866),
        shadow = Color(0xFF8C6324),
        recessColor = Color(0xFF210D03),
        recessAlpha = 0.55f
    )
    BeadMaterial.TIGER_EYE -> InlayFinish(
        highlight = Color(0xFFFFFAEB),
        mid = Color(0xFFF0D493),
        shadow = Color(0xFFA67833),
        recessColor = Color(0xFF1D0A02),
        recessAlpha = 0.58f
    )
    BeadMaterial.ROYAL_JADE -> InlayFinish(
        highlight = Color(0xFFFFF2C4),
        mid = Color(0xFFE0B85A),
        shadow = Color(0xFF8C661A),
        recessColor = Color(0xFF021E14),
        recessAlpha = 0.56f
    )
    BeadMaterial.PEARL -> InlayFinish(
        highlight = Color(0xFF6B778A),
        mid = Color(0xFF3E4959),
        shadow = Color(0xFF1E2530),
        recessColor = Color(0xFFFFFFFF),
        recessAlpha = 0.72f
    )
    BeadMaterial.LAPIS_LAZULI -> InlayFinish(
        highlight = Color(0xFFFFF0B0),
        mid = Color(0xFFE3B74E),
        shadow = Color(0xFF8D6412),
        recessColor = Color(0xFF030B29),
        recessAlpha = 0.60f
    )
    BeadMaterial.BLACK_ONYX -> InlayFinish(
        highlight = Color(0xFFFFF6D6),
        mid = Color(0xFFDDC06E),
        shadow = Color(0xFF826624),
        recessColor = Color(0xFF000000),
        recessAlpha = 0.65f
    )
    BeadMaterial.AMBER_HONEY -> InlayFinish(
        highlight = Color(0xFFFFFDF2),
        mid = Color(0xFFF7E2A6),
        shadow = Color(0xFFBA8438),
        recessColor = Color(0xFF2D0D01),
        recessAlpha = 0.58f
    )
    BeadMaterial.CARNELIAN_AQIQ -> InlayFinish(
        highlight = Color(0xFFFFF2E6),
        mid = Color(0xFFEDBC92),
        shadow = Color(0xFF9E5F39),
        recessColor = Color(0xFF2A0204),
        recessAlpha = 0.58f
    )
    BeadMaterial.TURQUOISE_FIROZA -> InlayFinish(
        highlight = Color(0xFFFFFFFF),
        mid = Color(0xFFD2EEF5),
        shadow = Color(0xFF6D9BA6),
        recessColor = Color(0xFF02232B),
        recessAlpha = 0.62f
    )
    BeadMaterial.MADINAH_ROSE -> InlayFinish(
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

private data class ProjectedBead3D(
    val beadIndex: Int,
    val theta: Float,
    val screenX: Float,
    val screenY: Float,
    val zDepth: Float,
    val perspectiveScale: Float,
    val isMarker: Boolean,
    val isHighlighted: Boolean
)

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
                    durationMillis = if (isLap) 1200 else 860,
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
                beadPopAnim.snapTo(1.09f)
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
                triggerTasselSwing(10f)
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
                        // Support both horizontal orbital slide and natural downward pull
                        val deltaPrimary = -dragAmount.x + (dragAmount.y * 0.55f)
                        val dragTilt = (tasselAngleAnim.value * 0.72f + (deltaPrimary * 0.25f)).coerceIn(-22f, 22f)
                        coroutineScope.launch {
                            tasselAngleAnim.snapTo(dragTilt)
                        }

                        if (singleBeadLock && hasPassedBeadInCurrentGesture) {
                            val resistanceDamping = 0.12f
                            coroutineScope.launch {
                                beadOffsetAnim.snapTo(beadOffsetAnim.value + (deltaPrimary * resistanceDamping / threshold))
                            }
                            return@detectDragGestures
                        }

                        accumulatedDrag += deltaPrimary
                        coroutineScope.launch {
                            beadOffsetAnim.snapTo(beadOffsetAnim.value + (deltaPrimary / threshold))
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

            // 3D Stage geometry: physically spaced beads along a gentle 3D perspective ring
            val heroRadius = minOf(width * 0.086f, height * 0.22f)
                .coerceIn(22.dp.toPx(), 29.dp.toPx())
            val centerX = width * 0.50f
            val focalCenterY = (height * 0.42f).coerceAtLeast(heroRadius * 1.48f)

            val angularStep = 0.16f
            val baseStepPx = heroRadius * 2.38f
            val worldRingRadius = baseStepPx / angularStep
            val camDist = worldRingRadius * 1.15f
            val maxArcTheta = 0.85f
            val orbitRadiusX = width * 0.49f
            val floorPlaneY = focalCenterY + heroRadius * 1.50f

            fun projectAngle(theta: Float): Triple<Float, Float, Float> {
                val sinT = sin(theta.toDouble()).toFloat()
                val cosT = cos(theta.toDouble()).toFloat()
                val worldX = worldRingRadius * sinT
                val worldZ = worldRingRadius * (1f - cosT)
                val perspective = (camDist / (camDist + worldZ * 1.35f)).coerceIn(0.56f, 1.0f)
                val screenX = centerX + worldX * (0.48f + 0.52f * perspective)
                val screenY = focalCenterY - (worldZ * 0.48f) * perspective
                return Triple(screenX, screenY, perspective)
            }

            // 1. Futuristic Spatial Orbital Pedestal & Reflective Floor Stage
            drawSpatialOrbitalStage(
                centerX = centerX,
                focalCenterY = focalCenterY,
                floorPlaneY = floorPlaneY,
                heroRadius = heroRadius,
                orbitRadiusX = orbitRadiusX,
                currentCount = currentCount,
                targetCount = targetCount,
                isNightMode = isNightMode,
                themeAccent = themeAccent,
                themeAccentLight = themeAccentLight,
                activeRipples = activeRipples,
                width = width
            )

            // 2. Curved 3D Braided Silk / Luminous Fiber Cord
            val cordPath = Path()
            val cordSamples = 48
            for (s in 0..cordSamples) {
                val frac = s / cordSamples.toFloat()
                val t = -maxArcTheta + frac * (2f * maxArcTheta)
                val (px, py, _) = projectAngle(t)
                if (s == 0) cordPath.moveTo(px, py) else cordPath.lineTo(px, py)
            }
            val cordShadowW = (heroRadius * 0.13f).coerceAtLeast(5.5f)
            val cordBodyW = (heroRadius * 0.092f).coerceAtLeast(4.0f)
            val cordWeaveW = (heroRadius * 0.044f).coerceAtLeast(2.0f)
            val dashStep = (heroRadius * 0.14f).coerceAtLeast(6f)

            drawPath(
                path = cordPath,
                color = Color.Black.copy(alpha = if (isNightMode) 0.55f else 0.18f),
                style = Stroke(width = cordShadowW, cap = StrokeCap.Round)
            )
            drawPath(
                path = cordPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        cordColor.copy(alpha = 0.35f),
                        cordColor,
                        themeAccentLight.copy(alpha = 0.9f),
                        cordColor,
                        cordColor.copy(alpha = 0.35f)
                    )
                ),
                style = Stroke(width = cordBodyW, cap = StrokeCap.Round)
            )
            drawPath(
                path = cordPath,
                color = themeAccentLight.copy(alpha = 0.72f),
                style = Stroke(
                    width = cordWeaveW,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashStep, dashStep), phase = 0f)
                )
            )

            // 3. Soft Volumetric Aura behind focal bead & active ripples
            drawNoorBackdropGlow(
                activeRipples = activeRipples,
                width = width,
                centerX = centerX,
                centerCordY = focalCenterY,
                floorPlaneY = floorPlaneY,
                beadRadius = heroRadius,
                isNightMode = isNightMode,
                themeAccent = themeAccent,
                themeAccentLight = themeAccentLight
            )

            // 4. Swinging 3D Karkousha Tassel & Spatial Reticle
            drawCenterMarkerAndTassel(
                centerX = centerX,
                centerY = focalCenterY,
                beadRadius = heroRadius,
                canvasHeight = height,
                tasselAngleDeg = tasselAngleAnim.value,
                material = material,
                isNightMode = isNightMode,
                markerColorTheme = themeAccent,
                markerLightTheme = themeAccentLight
            )

            // 5. Project & Z-sort 3D Beads along the Orbital Arc (Painter's Algorithm back-to-front)
            val currentOffsetFraction = beadOffsetAnim.value
            val baseBeadIndex = currentOffsetFraction.toInt()
            val halfSpanCount = 6

            val projectedBeads = buildList {
                for (i in -halfSpanCount..halfSpanCount) {
                    val beadIndex = baseBeadIndex + i
                    val deltaUnit = beadIndex - currentOffsetFraction
                    val theta = deltaUnit * angularStep
                    if (abs(theta) > maxArcTheta) continue

                    val (sx, sy, perspective) = projectAngle(theta)
                    if (sx < -heroRadius * 1.5f || sx > width + heroRadius * 1.5f) continue
                    val zDepth = ((perspective - 0.56f) / 0.44f).coerceIn(0f, 1f)
                    val isMarker = (abs(beadIndex) % 11 == 0) && (beadIndex != 0)
                    val isHighlighted = abs(deltaUnit) < 0.45f

                    add(
                        ProjectedBead3D(
                            beadIndex = beadIndex,
                            theta = theta,
                            screenX = sx,
                            screenY = sy,
                            zDepth = zDepth,
                            perspectiveScale = perspective,
                            isMarker = isMarker,
                            isHighlighted = isHighlighted
                        )
                    )
                }
            }.sortedBy { it.zDepth }

            // Cast grounded floor shadows beneath each bead on the tilted spatial pedestal
            projectedBeads.forEach { item ->
                val scaledRadius = heroRadius * item.perspectiveScale * (if (item.isMarker) 1.06f else 1f)
                val groundY = item.screenY + scaledRadius * 1.42f
                val shadowW = scaledRadius * 1.55f
                val shadowH = scaledRadius * 0.42f
                val shadowAlpha = (if (isNightMode) 0.48f else 0.20f) * (0.45f + 0.55f * item.zDepth)
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Black.copy(alpha = shadowAlpha), Color.Transparent),
                        center = Offset(item.screenX, groundY),
                        radius = shadowW * 0.72f
                    ),
                    topLeft = Offset(item.screenX - shadowW * 0.5f, groundY - shadowH * 0.5f),
                    size = Size(shadowW, shadowH)
                )
            }

            // Render depth-sorted 3D spheres with perspective foreshortened craft
            projectedBeads.forEach { item ->
                val markerBoost = if (item.isMarker) 1.07f else 1.0f
                val popBoost = if (item.isHighlighted) beadPopAnim.value else 1.0f
                val effectiveRadius = heroRadius * item.perspectiveScale * markerBoost * popBoost

                drawArtisanBead(
                    center = Offset(item.screenX, item.screenY),
                    radius = effectiveRadius,
                    material = material,
                    design = design,
                    isMarker = item.isMarker,
                    isHighlighted = item.isHighlighted,
                    isNightMode = isNightMode,
                    highlightAccent = themeAccent,
                    highlightAccentLight = themeAccentLight,
                    viewAngleRad = item.theta * 0.72f,
                    depthFactor = item.zDepth
                )
            }

            // 6. Luminous 3D Foreground Noor Ripple Shockwaves
            drawNoorForegroundCrests(
                activeRipples = activeRipples,
                width = width,
                centerX = centerX,
                centerCordY = focalCenterY,
                floorPlaneY = floorPlaneY,
                beadRadius = heroRadius,
                isNightMode = isNightMode,
                themeAccent = themeAccent,
                themeAccentLight = themeAccentLight
            )
        }
    }
}

private fun DrawScope.drawSpatialOrbitalStage(
    centerX: Float,
    focalCenterY: Float,
    floorPlaneY: Float,
    heroRadius: Float,
    orbitRadiusX: Float,
    currentCount: Int,
    targetCount: Int,
    isNightMode: Boolean,
    themeAccent: Color,
    themeAccentLight: Color,
    activeRipples: List<NoorRippleWave>,
    width: Float
) {
    // 1. Atmospheric 3D orbital stage glow pad on the floor plane
    val stageRx = orbitRadiusX * 0.92f
    val stageRy = (heroRadius * 1.48f).coerceAtLeast(36f)
    val stageTopLeft = Offset(centerX - stageRx, floorPlaneY - stageRy * 0.68f)
    val stageSize = Size(stageRx * 2f, stageRy * 1.36f)

    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                themeAccent.copy(alpha = if (isNightMode) 0.16f else 0.10f),
                themeAccentLight.copy(alpha = if (isNightMode) 0.06f else 0.04f),
                Color.Transparent
            ),
            center = Offset(centerX, floorPlaneY),
            radius = stageRx
        ),
        topLeft = stageTopLeft,
        size = stageSize
    )

    // Thin perspective orbital ring track around the stage
    drawOval(
        brush = Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                themeAccent.copy(alpha = if (isNightMode) 0.34f else 0.22f),
                themeAccentLight.copy(alpha = if (isNightMode) 0.56f else 0.32f),
                themeAccent.copy(alpha = if (isNightMode) 0.34f else 0.22f),
                Color.Transparent
            )
        ),
        topLeft = stageTopLeft,
        size = stageSize,
        style = Stroke(width = 1.4.dp.toPx())
    )

    // 2. Futuristic Circular Telemetry Chamber around the Active Hero Bead
    val reticleRadius = heroRadius * 1.24f
    val ringColor = if (isNightMode) themeAccentLight else themeAccent

    // Subtle outer orbital calibration ring with micro ticks
    drawCircle(
        color = ringColor.copy(alpha = if (isNightMode) 0.20f else 0.14f),
        radius = reticleRadius,
        center = Offset(centerX, focalCenterY),
        style = Stroke(width = 1.2.dp.toPx())
    )

    val tickCount = 24
    for (t in 0 until tickCount) {
        val ang = (t * (360f / tickCount)) * (PI / 180.0)
        val isMajorTick = t % 6 == 0
        val innerR = reticleRadius * (if (isMajorTick) 0.94f else 0.97f)
        val outerR = reticleRadius * (if (isMajorTick) 1.07f else 1.03f)
        drawLine(
            color = ringColor.copy(alpha = if (isMajorTick) 0.55f else 0.22f),
            start = Offset(
                centerX + (cos(ang) * innerR).toFloat(),
                focalCenterY + (sin(ang) * innerR).toFloat()
            ),
            end = Offset(
                centerX + (cos(ang) * outerR).toFloat(),
                focalCenterY + (sin(ang) * outerR).toFloat()
            ),
            strokeWidth = if (isMajorTick) 1.8f else 1.0f,
            cap = StrokeCap.Round
        )
    }

    // Live radial lap progress arc right around the 3D focal bead chamber
    if (targetCount > 0) {
        val progress = (currentCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)
        if (progress > 0f) {
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(themeAccent, themeAccentLight, themeAccent),
                    center = Offset(centerX, focalCenterY)
                ),
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = Offset(centerX - reticleRadius, focalCenterY - reticleRadius),
                size = Size(reticleRadius * 2f, reticleRadius * 2f),
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }

    // Extra subtle stage floor light flare on active ripple
    activeRipples.forEach { wave ->
        val p = wave.progress.value
        if (p in 0.001f..0.996f) {
            val fade = (1f - p) * (1f - p)
            val pulseRx = heroRadius * (1.2f + p * 3.8f)
            val pulseRy = pulseRx * 0.30f
            val originX = centerX + (width * wave.originXFraction - centerX) * 0.2f
            drawOval(
                color = themeAccentLight.copy(alpha = (0.36f * fade).coerceIn(0f, 1f)),
                topLeft = Offset(originX - pulseRx, floorPlaneY - pulseRy * 0.5f),
                size = Size(pulseRx * 2f, pulseRy),
                style = Stroke(width = (2.8f * (1f - 0.5f * p)).coerceAtLeast(1f))
            )
        }
    }
}

private fun DrawScope.drawNoorBackdropGlow(
    activeRipples: List<NoorRippleWave>,
    width: Float,
    centerX: Float,
    centerCordY: Float,
    floorPlaneY: Float,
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
                x = centerX + (tapX - centerX) * 0.22f,
                y = centerCordY
            )
            val maxR = beadRadius * (if (wave.isLapMilestone) 4.6f else 3.6f)
            val haloR = beadRadius * 0.95f + (maxR - beadRadius * 0.95f) * p
            val nightBoost = if (isNightMode) 1.32f else 1.05f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        themeAccentLight.copy(alpha = (0.40f * fade * nightBoost).coerceIn(0f, 1f)),
                        themeAccent.copy(alpha = (0.20f * fade * nightBoost).coerceIn(0f, 1f)),
                        Color.Transparent
                    ),
                    center = rippleCenter,
                    radius = haloR
                ),
                radius = haloR,
                center = rippleCenter
            )

            // Volumetric floor reflection flare
            val floorGlowRx = haloR * 1.25f
            val floorGlowRy = haloR * 0.38f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        themeAccentLight.copy(alpha = (0.28f * fade * nightBoost).coerceIn(0f, 1f)),
                        Color.Transparent
                    ),
                    center = Offset(rippleCenter.x, floorPlaneY),
                    radius = floorGlowRx
                ),
                topLeft = Offset(rippleCenter.x - floorGlowRx, floorPlaneY - floorGlowRy),
                size = Size(floorGlowRx * 2f, floorGlowRy * 2f)
            )
        }
    }
}

private fun DrawScope.drawNoorForegroundCrests(
    activeRipples: List<NoorRippleWave>,
    width: Float,
    centerX: Float,
    centerCordY: Float,
    floorPlaneY: Float,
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
                x = centerX + (tapX - centerX) * 0.22f,
                y = centerCordY
            )
            val maxR = beadRadius * (if (wave.isLapMilestone) 4.4f else 3.55f)
            val startR = beadRadius * 1.02f
            val ringRadius = startR + (maxR - startR) * p
            val nightBoost = if (isNightMode) 1.22f else 1.0f

            // Spherical 3D shockwave ring around focal bead
            drawCircle(
                color = themeAccent.copy(alpha = (0.24f * fade * nightBoost).coerceIn(0f, 1f)),
                radius = ringRadius,
                center = rippleCenter,
                style = Stroke(width = (beadRadius * 0.10f).coerceAtLeast(4.5f) * (1f - 0.45f * p))
            )

            drawCircle(
                color = themeAccentLight.copy(alpha = (0.76f * fade * nightBoost).coerceIn(0f, 1f)),
                radius = ringRadius,
                center = rippleCenter,
                style = Stroke(width = (beadRadius * 0.04f).coerceAtLeast(2.0f) * (1f - 0.45f * p))
            )

            // Secondary 3D horizontal orbital ripple crest
            if (p > 0.14f) {
                val p2 = ((p - 0.14f) / 0.86f).coerceIn(0f, 1f)
                val fade2 = (1f - p2) * (1f - p2 * 0.3f)
                val echoRx = beadRadius * (1.15f + p2 * 2.95f)
                val echoRy = echoRx * 0.34f
                drawOval(
                    color = themeAccentLight.copy(alpha = (0.50f * fade2 * nightBoost).coerceIn(0f, 1f)),
                    topLeft = Offset(rippleCenter.x - echoRx, floorPlaneY - echoRy * 0.5f),
                    size = Size(echoRx * 2f, echoRy),
                    style = Stroke(width = (beadRadius * 0.032f).coerceAtLeast(1.5f) * (1f - 0.35f * p2))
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
    highlightAccentLight: Color = GoldLight,
    viewAngleRad: Float = 0f,
    depthFactor: Float = 1f
) {
    val finish = material.inlayFinish()
    val cosAngle = cos(viewAngleRad.toDouble()).toFloat().coerceIn(0.32f, 1f)
    val sinAngle = sin(viewAngleRad.toDouble()).toFloat()

    // 1. Dual Contact & Depth Drop Shadow
    drawCircle(
        color = Color.Black.copy(alpha = (if (isNightMode) 0.56f else 0.16f) * (0.45f + 0.55f * depthFactor)),
        radius = radius * 1.12f,
        center = Offset(center.x + radius * 0.05f, center.y + radius * 0.12f)
    )

    // 2. Soft Focal Clasp Halo BEHIND the center bead
    if (isHighlighted) {
        val auraLight = lerp(material.lightColor, highlightAccentLight, 0.48f)
        val auraMid = lerp(material.baseColor, highlightAccent, 0.52f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    auraLight.copy(alpha = 0.62f),
                    auraMid.copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.85f
            ),
            radius = radius * 1.85f,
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

    // 4. Studio-Lit 3D Sphere Shading with dynamic light-vector shift
    val beadClip = Path().apply {
        addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }

    val keyLightOffsetX = (-0.34f - sinAngle * 0.12f) * radius
    val keyLightOffsetY = -0.35f * radius

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                material.lightColor,
                material.baseColor,
                material.darkColor,
                Color.Black.copy(alpha = 0.60f)
            ),
            center = Offset(center.x + keyLightOffsetX, center.y + keyLightOffsetY),
            radius = radius * 1.42f
        ),
        radius = radius,
        center = center
    )

    clipPath(beadClip) {
        // 5. Internal Mineral Texture & Subsurface Depth
        drawMaterialTexture(center = center, radius = radius, material = material, finish = finish)

        // 6. 3D Perspective-Foreshortened Islamic Craft & Directional Inlay
        val shiftX = -sinAngle * radius * 0.22f
        translate(left = shiftX, top = 0f) {
            scale(scaleX = cosAngle, scaleY = 1f, pivot = center) {
                drawBeadInlayCraft(center = center, radius = radius, finish = finish, design = design)
            }
        }

        // 7. Bottom-Right Studio Bounce Light & Volumetric Fresnel Rim Glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(material.lightColor.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(center.x + radius * 0.44f, center.y + radius * 0.44f),
                radius = radius * 0.56f
            ),
            radius = radius * 0.56f,
            center = Offset(center.x + radius * 0.44f, center.y + radius * 0.44f)
        )

        // Futuristic bottom stage bounce tint on foreground beads
        if (depthFactor > 0.65f) {
            val bounceAlpha = ((depthFactor - 0.65f) / 0.35f) * (if (isNightMode) 0.26f else 0.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(highlightAccentLight.copy(alpha = bounceAlpha), Color.Transparent),
                    center = Offset(center.x, center.y + radius * 0.78f),
                    radius = radius * 0.70f
                ),
                radius = radius * 0.70f,
                center = Offset(center.x, center.y + radius * 0.78f)
            )
        }

        // Crisp spherical Fresnel rim catchlight
        drawCircle(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isNightMode) 0.38f else 0.48f),
                    material.lightColor.copy(alpha = 0.18f),
                    highlightAccentLight.copy(alpha = if (isHighlighted) 0.45f else 0.15f)
                ),
                start = Offset(center.x - radius, center.y - radius),
                end = Offset(center.x + radius, center.y + radius)
            ),
            radius = radius * 0.96f,
            center = center,
            style = Stroke(width = (radius * 0.036f).coerceAtLeast(1.4f))
        )

        // Subtle atmospheric depth shading on distant side beads so foreground pops
        if (depthFactor < 0.85f) {
            val dimAlpha = ((0.85f - depthFactor) * 0.32f).coerceIn(0f, 0.28f)
            drawCircle(
                color = (if (isNightMode) Color(0xFF040A0D) else Color(0xFFD8D0C4)).copy(alpha = dimAlpha),
                radius = radius,
                center = center
            )
        }
    }

    // 8. Clean Recessed Cord-Hole Passages along the Horizontal Axis
    val holeX = radius * 0.89f
    val holeRx = (radius * 0.075f * (0.65f + 0.35f * cosAngle)).coerceAtLeast(1.2f)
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

    // 10. Crisp Studio Softbox Specular Reflection
    val specAlpha = if (material in listOf(
            BeadMaterial.PEARL,
            BeadMaterial.ROYAL_JADE,
            BeadMaterial.BLACK_ONYX,
            BeadMaterial.CARNELIAN_AQIQ,
            BeadMaterial.TURQUOISE_FIROZA,
            BeadMaterial.MADINAH_ROSE
        ) || isMarker
    ) 0.76f else 0.60f

    val specCenter = Offset(center.x + keyLightOffsetX * 1.15f, center.y + keyLightOffsetY * 1.15f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = specAlpha), Color.Transparent),
            center = specCenter,
            radius = radius * 0.27f
        ),
        radius = radius * 0.27f,
        center = specCenter
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = radius * 0.068f,
        center = Offset(specCenter.x + radius * 0.05f, specCenter.y - radius * 0.04f)
    )

    // 11. Luminous Spatial Clasp Rim Highlight when bead rests at focal center
    if (isHighlighted) {
        drawCircle(
            color = lerp(finish.highlight, highlightAccentLight, 0.50f).copy(alpha = 0.62f),
            radius = radius * 1.022f,
            center = center,
            style = Stroke(width = (radius * 0.030f).coerceAtLeast(1.5f))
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
            val halfW = radius * 0.145f
            val bow = radius * 0.16f
            val collarPath = Path().apply {
                moveTo(center.x - halfW, center.y - radius)
                quadraticTo(center.x - halfW + bow, center.y, center.x - halfW, center.y + radius)
                lineTo(center.x + halfW, center.y + radius)
                quadraticTo(center.x + halfW + bow, center.y, center.x + halfW, center.y - radius)
                close()
            }
            drawPath(
                path = collarPath,
                brush = Brush.verticalGradient(
                    colors = listOf(finish.shadow, finish.highlight, finish.mid, finish.shadow),
                    startY = center.y - radius,
                    endY = center.y + radius
                )
            )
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

            listOf(-radius * 0.42f, 0f, radius * 0.42f).forEach { dx ->
                drawCircle(color = finish.highlight, radius = (radius * 0.042f).coerceAtLeast(1.3f), center = Offset(center.x + dx, center.y + bow * 0.45f))
            }
        }

        BeadDesign.CRESCENT_INLAY -> {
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
            listOf(-radius * 0.66f, radius * 0.66f).forEach { dx ->
                drawCircle(color = finish.highlight, radius = (radius * 0.040f).coerceAtLeast(1.2f), center = Offset(center.x + dx, center.y))
            }
            drawCircle(color = recess, radius = radius * 0.16f, center = Offset(center.x + shadowShift * 0.4f, center.y + shadowShift * 0.4f))
            drawCircle(brush = metalBrush, radius = radius * 0.145f, center = center)
        }

        BeadDesign.KUFI_GEOMETRIC -> {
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

    val topY = centerY - beadRadius * 1.62f
    val bottomY = centerY + beadRadius * 1.46f
    val arrowW = (beadRadius * 0.14f).coerceAtLeast(6f)
    val arrowH = (beadRadius * 0.19f).coerceAtLeast(8f)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor, Color.Transparent),
            center = Offset(centerX, centerY),
            radius = beadRadius * 2.05f
        ),
        radius = beadRadius * 2.05f,
        center = Offset(centerX, centerY)
    )

    // Sleek precision diamond alignment reticle markers top & bottom
    val topArrow = Path().apply {
        moveTo(centerX, topY + arrowH)
        lineTo(centerX - arrowW, topY)
        lineTo(centerX + arrowW, topY)
        close()
    }
    drawPath(path = topArrow, color = markerColor)

    val bottomArrow = Path().apply {
        moveTo(centerX, bottomY - arrowH)
        lineTo(centerX - arrowW * 0.85f, bottomY)
        lineTo(centerX + arrowW * 0.85f, bottomY)
        close()
    }
    drawPath(path = bottomArrow, color = markerColor)

    val availableBelow = (canvasHeight - bottomY - 8f).coerceAtLeast(36f)
    val tasselTotalLen = availableBelow.coerceIn(beadRadius * 1.10f, beadRadius * 1.95f)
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
            radius = (beadRadius * 0.095f).coerceAtLeast(4.5f),
            center = pivot,
            style = Stroke(width = (beadRadius * 0.044f).coerceAtLeast(2.2f))
        )

        val capTopY = pivot.y + beadRadius * 0.08f
        val capHeight = (tasselTotalLen * 0.25f).coerceIn(beadRadius * 0.22f, beadRadius * 0.40f)
        val capBottomY = capTopY + capHeight
        val capTopHalfW = beadRadius * 0.105f
        val capBottomHalfW = beadRadius * 0.22f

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
            strokeWidth = (beadRadius * 0.044f).coerceAtLeast(2.2f),
            cap = StrokeCap.Round
        )

        val fringeTopY = capBottomY + beadRadius * 0.04f
        val fringeBottomY = pivot.y + tasselTotalLen
        val strandCount = 9
        for (s in 0 until strandCount) {
            val fraction = (s / (strandCount - 1).toFloat()) - 0.5f
            val startX = centerX + fraction * (capBottomHalfW * 1.65f)
            val endX = centerX + fraction * (capBottomHalfW * 3.0f)
            val curveCtrlX = centerX + fraction * (capBottomHalfW * 2.05f)
            val strandEndY = fringeBottomY - abs(fraction) * (beadRadius * 0.10f)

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
                    width = (beadRadius * (if (isAccentStrand) 0.040f else 0.052f)).coerceAtLeast(1.8f),
                    cap = StrokeCap.Round
                )
            )
        }
    }
}
