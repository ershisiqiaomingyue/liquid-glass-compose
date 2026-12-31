package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassOpticsSpec
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.PanelShape
import io.github.ershisiqiaomingyue.liquidglass.core.GlassRendering
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass
import kotlin.math.cos
import kotlin.math.sin

/**
 * Curated internal aurora glow palettes strictly clipped inside a [GlassCard],
 * delivering creamy pastel glass warmth without any external shapes sticking out.
 */
object GlassAuroraPresets {
    /** Sky blue, soft coral orange, blush pink, and warm butter yellow. */
    val Pastel: List<Color> = listOf(
        Color(0xFF3DA5FF),
        Color(0xFFFF7A45),
        Color(0xFFFF4F8B),
        Color(0xFFFFD60A),
    )

    val Ocean: List<Color> = listOf(
        Color(0xFF0A84FF),
        Color(0xFF30D5C8),
        Color(0xFF5E5CE6),
        Color(0xFF64D2FF),
    )

    val Violet: List<Color> = listOf(
        Color(0xFF9C4DF4),
        Color(0xFFFF4F8B),
        Color(0xFF5E5CE6),
        Color(0xFFFF9F0A),
    )
}

/**
 * Hold — a card made of Liquid Glass (`28.dp` continuous corners by default).
 * Optionally supply [ambientGlowColors] (e.g. [GlassAuroraPresets.Pastel]) to render
 * luminous, diffused aurora clouds strictly clipped inside the card's rounded bounds
 * with a creamy frost veil controlled by [frostAmount].
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    surface: GlassSurface = GlassSurface.Frosted,
    material: GlassMaterial = GlassMaterial.Clear,
    cornerRadius: Dp = GlassOpticsSpec.cardRadius,
    shape: Shape = RoundedCornerShape(cornerRadius),
    frostAmount: Float = 0.5f,
    tintColor: Color? = null,
    isFloating: Boolean = false,
    ambientGlowColors: List<Color> = emptyList(),
    animateGlow: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = GlassTheme.colors
    val isDark = colors.isDark
    val clampedFrost = frostAmount.coerceIn(0f, 1f)

    if (ambientGlowColors.isEmpty()) {
        Column(
            modifier = modifier
                .liquidGlass(
                    shape = if (GlassTheme.rendering == GlassRendering.Refraction) PanelShape(shape) else shape,
                    surface = surface,
                    material = material,
                    tintColor = tintColor,
                    frostAmount = clampedFrost,
                    isFloating = isFloating,
                )
                .padding(contentPadding),
            content = content,
        )
        return
    }

    val phase = if (animateGlow && GlassTheme.rendering != GlassRendering.Basic) {
        val infinite = rememberInfiniteTransition(label = "cardAurora")
        val animated by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * kotlin.math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "cardAuroraPhase",
        )
        animated
    } else {
        0f
    }

    val c0 = ambientGlowColors[0]
    val c1 = ambientGlowColors.getOrElse(1) { c0 }
    val c2 = ambientGlowColors.getOrElse(2) { c1 }
    val c3 = ambientGlowColors.getOrElse(3) { c0 }

    val baseBg = if (isDark) Color(0xFF1A1C21) else Color(0xFFFAFAFC)
    // Lower frostAmount -> richer pastel saturation; higher frostAmount -> creamier muted veil
    val glowAlpha = if (isDark) {
        (0.46f - 0.16f * clampedFrost).coerceIn(0.18f, 0.52f)
    } else {
        (0.50f - 0.22f * clampedFrost).coerceIn(0.20f, 0.58f)
    }
    val frostVeil = if (isDark) {
        Color(0xFF1A1C21).copy(alpha = (0.50f + 0.30f * clampedFrost).coerceIn(0.42f, 0.84f))
    } else {
        Color.White.copy(alpha = (0.42f + 0.36f * clampedFrost).coerceIn(0.32f, 0.82f))
    }

    Box(
        modifier = modifier
            .liquidGlass(
                shape = shape,
                surface = surface,
                material = material,
                tintColor = tintColor,
                frostAmount = clampedFrost,
                isFloating = isFloating,
            )
            .clip(shape)
            .drawBehind {
                drawRect(baseBg)
                val w = size.width
                val h = size.height
                val r = maxOf(w, h) * 0.78f
                val driftX = if (animateGlow) sin(phase) * w * 0.08f else 0f
                val driftY = if (animateGlow) cos(phase) * h * 0.06f else 0f

                // 4 feathered corner aurora clouds clipped seamlessly inside the card
                val anchors = listOf(
                    Offset(w * 0.16f + driftX, h * 0.22f + driftY) to c0,
                    Offset(w * 0.86f - driftX, h * 0.26f + driftY * 0.8f) to c1,
                    Offset(w * 0.18f - driftX * 0.7f, h * 0.80f - driftY) to c2,
                    Offset(w * 0.84f + driftX * 0.8f, h * 0.78f - driftY * 0.7f) to c3,
                )
                anchors.forEach { (center, col) ->
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                col.copy(alpha = glowAlpha),
                                col.copy(alpha = glowAlpha * 0.42f),
                                Color.Transparent,
                            ),
                            center = center,
                            radius = r,
                        ),
                        radius = r,
                        center = center,
                    )
                }

                // Creamy frost veil softening the aurora clouds into liquid frosted glass
                drawRect(frostVeil)

                // Subtle top pearl highlight inside the card edge
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.10f else 0.34f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = h * 0.45f,
                    ),
                )
            },
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}
