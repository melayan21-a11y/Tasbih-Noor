package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeStyle
import com.example.ui.theme.EditorialSerifFontFamily

fun sacredGlassStroke(palette: AppThemeStyle, emphasized: Boolean = false): BorderStroke {
    val topAlpha = if (emphasized) 0.80f else if (palette.isDark) 0.42f else 0.56f
    val bottomAlpha = if (emphasized) 0.30f else 0.14f
    return BorderStroke(
        width = if (emphasized) 1.25.dp else 0.9.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                palette.accentLight.copy(alpha = topAlpha),
                palette.cardBorder.copy(alpha = bottomAlpha)
            )
        )
    )
}

fun sacredGlassContainer(palette: AppThemeStyle, emphasized: Boolean = false, focused: Boolean = false): Color {
    return when {
        focused -> palette.surface.copy(alpha = 0.54f)
        emphasized -> palette.primaryContainer.copy(alpha = if (palette.isDark) 0.84f else 0.78f)
        else -> palette.surface.copy(alpha = if (palette.isDark) 0.82f else 0.90f)
    }
}

@Composable
fun SacredGlassCard(
    palette: AppThemeStyle,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(
        containerColor = sacredGlassContainer(palette, emphasized = emphasized)
    )
    val border = sacredGlassStroke(palette, emphasized = emphasized)
    val shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = content
        )
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            border = border,
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            content = content
        )
    }
}

/**
 * Shared atmospheric sanctuary backdrop with artwork, depth scrim, and delicate star-polygon halo.
 */
@Composable
fun SanctuaryAtmosphericBackdrop(
    palette: AppThemeStyle,
    modifier: Modifier = Modifier,
    artAlpha: Float = if (palette.isDark) 0.28f else 0.20f,
    showMandalaGlow: Boolean = true
) {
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
            alpha = artAlpha
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            palette.background.copy(alpha = if (palette.isDark) 0.62f else 0.54f),
                            palette.background.copy(alpha = if (palette.isDark) 0.26f else 0.24f),
                            palette.background.copy(alpha = if (palette.isDark) 0.78f else 0.72f)
                        )
                    )
                )
        )
        if (showMandalaGlow) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val haloCenter = Offset(size.width * 0.5f, size.height * 0.22f)
                val haloRadius = size.width * 0.65f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accent.copy(alpha = if (palette.isDark) 0.11f else 0.08f),
                            Color.Transparent
                        ),
                        center = haloCenter,
                        radius = haloRadius
                    ),
                    radius = haloRadius,
                    center = haloCenter
                )
            }
        }
    }
}

/**
 * Draws an architectural pointed Islamic Mihrab arch & subtle 8-point Rub el Hizb ornament behind focal content.
 */
@Composable
fun MihrabArchAura(
    palette: AppThemeStyle,
    modifier: Modifier = Modifier,
    accentAlpha: Float = if (palette.isDark) 0.26f else 0.22f
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val inset = 10.dp.toPx()

        // Pointed Mihrab Arch Path
        val archPath = Path().apply {
            moveTo(inset, h - inset)
            lineTo(inset, h * 0.44f)
            quadraticTo(inset, h * 0.14f, w * 0.5f, inset)
            quadraticTo(w - inset, h * 0.14f, w - inset, h * 0.44f)
            lineTo(w - inset, h - inset)
        }
        drawPath(
            path = archPath,
            color = palette.accentLight.copy(alpha = accentAlpha),
            style = Stroke(width = 1.25.dp.toPx())
        )

        // Inner hairline arch
        val innerInset = inset + 7.dp.toPx()
        val innerPath = Path().apply {
            moveTo(innerInset, h - innerInset)
            lineTo(innerInset, h * 0.45f)
            quadraticTo(innerInset, h * 0.18f, w * 0.5f, innerInset + 4.dp.toPx())
            quadraticTo(w - innerInset, h * 0.18f, w - innerInset, h * 0.45f)
            lineTo(w - innerInset, h - innerInset)
        }
        drawPath(
            path = innerPath,
            color = palette.accent.copy(alpha = accentAlpha * 0.6f),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Subtle 8-point Rub el Hizb star behind upper center
        val starRadius = (w.coerceAtMost(h) * 0.22f)
        val starCenter = Offset(w * 0.5f, h * 0.34f)
        val side = starRadius * 1.414f
        val topLeft = Offset(starCenter.x - side / 2f, starCenter.y - side / 2f)
        val rectSize = androidx.compose.ui.geometry.Size(side, side)

        drawRect(
            color = palette.accentLight.copy(alpha = accentAlpha * 0.45f),
            topLeft = topLeft,
            size = rectSize,
            style = Stroke(width = 1.dp.toPx())
        )
        rotate(degrees = 45f, pivot = starCenter) {
            drawRect(
                color = palette.accentLight.copy(alpha = accentAlpha * 0.45f),
                topLeft = topLeft,
                size = rectSize,
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

/**
 * Editorial sanctuary header using Cormorant Garamond serif display typography + gold geometric hairline divider.
 */
@Composable
fun SanctuaryScreenHeader(
    title: String,
    subtitle: String,
    palette: AppThemeStyle,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val headingColor = if (palette.isDark) palette.accentLight else palette.textPrimary
    Column(modifier = modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontFamily = EditorialSerifFontFamily,
                fontSize = 29.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = headingColor,
                modifier = Modifier.weight(1f)
            )
            if (badgeText != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.primaryContainer.copy(alpha = 0.82f),
                    border = sacredGlassStroke(palette, emphasized = true)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp,
                            color = headingColor
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 12.5.sp,
            color = palette.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        // Delicate gold ornamental divider with central diamond node
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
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
            val d = 3.2.dp.toPx()
            val diamond = Path().apply {
                moveTo(midX, midY - d)
                lineTo(midX + d, midY)
                lineTo(midX, midY + d)
                lineTo(midX - d, midY)
                close()
            }
            drawPath(diamond, color = palette.accentLight.copy(alpha = 0.85f))
        }
    }
}
