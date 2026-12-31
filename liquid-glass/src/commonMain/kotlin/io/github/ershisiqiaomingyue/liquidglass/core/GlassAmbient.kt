package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius

/**
 * A stationary studio light map for the reflection slot. Only the refracted image of
 * these sources appears on screen. Position is a fraction of the local host width.
 */
fun DrawScope.drawGlassLights(
    position: Float = 0f,
    strength: Float = 1f,
    key: Color = Color(0xFF379CFF),
    fill: Color = Color(0xFFB759FA),
    bounce: Color = Color(0xFFFFC022),
) {
    val d = size.minDimension
    if (d <= 0f) return
    val intensity = strength.coerceIn(0f, 1f)
    fun source(color: Color, alpha: Float, x: Float, y: Float, w: Float, h: Float, angle: Float) {
        val c = Offset((x + position) * size.width, size.height * y)
        val height = h * d
        rotate(angle, pivot = c) {
            drawRoundRect(
                color = color.copy(alpha = color.alpha * intensity * alpha),
                topLeft = c - Offset(w * d * .5f, height * .5f),
                size = Size(w * d, height), cornerRadius = CornerRadius(height * .5f),
            )
        }
    }
    source(bounce, .80f, -.04f, .37f, .67f, .20f, -27f)
    source(fill, .90f, .71f, .23f, .77f, .23f, -26f)
    source(key, .86f, .89f, .70f, .90f, .22f, -28f)
    source(fill, .63f, .12f, .92f, .64f, .10f, -24f)
}

/**
 * Optional, static light sources for a GlassBackdropHost that has no artwork behind it.
 * Cache brushes until the size or palette changes. No ticker, bitmap or full-screen blur.
 */
@Composable
fun Modifier.glassAmbient(
    key: Color = if (GlassTheme.colors.isDark) Color(0xFF799CFB) else Color(0xFF78AEFF),
    fill: Color = if (GlassTheme.colors.isDark) Color(0xFF8072C6) else Color(0xFFB39DED),
    strength: Float = 1f,
): Modifier {
    val dark = GlassTheme.colors.isDark
    return drawWithCache {
        val extent = size.minDimension.coerceAtLeast(1f)
        val gain = strength.coerceIn(0f, 1f) * if (dark) 1f else .68f
        fun light(color: Color, x: Float, y: Float, radius: Float, alpha: Float): Brush {
            val power = alpha * gain * color.alpha
            return Brush.radialGradient(
                0f to color.copy(alpha = power),
                .43f to color.copy(alpha = power * .54f),
                .75f to color.copy(alpha = power * .12f),
                1f to color.copy(alpha = 0f),
                center = Offset(size.width * x, size.height * y),
                radius = extent * radius,
            )
        }
        val left = light(key, .18f, .41f, .405f, .71f)
        val right = light(fill, .84f, .59f, .405f, .69f)
        onDrawBehind {
            drawRect(left)
            drawRect(right)
        }
    }
}
