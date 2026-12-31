// Uniform-colour specialization of the optical profile in GlassShaders.kt.
// Copyright (c) 2026 Bilal Abdullah Gürşen. See META-INF/LICENSE-liquid-glass-web.txt.
package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.unit.dp

/** Same colour transform as faceGlass on a spatially constant input. */
internal fun uniformGlassColor(page: Color, dark: Boolean, tint: Color, tinted: Boolean): Color {
    val face = glassFace(GlassSurface.Hybrid, 48f, dark)
    val luma = .2126f * page.red + .7152f * page.green + .0722f * page.blue
    val base = face.lift + luma * (face.gain - face.curve * luma)
    val chroma = maxOf(page.red, page.green, page.blue) - minOf(page.red, page.green, page.blue)
    val saturation = face.saturation * (1f - .38f * smoothRange(.12f, .72f, chroma))
    val dye = if (tinted) 1f else .75f + .5f * base
    fun channel(value: Float, ink: Float): Float {
        val seen = (base + (value - luma) * saturation).coerceIn(0f, 1f)
        return seen + ((ink * dye).coerceIn(0f, 1f) - seen) * tint.alpha
    }
    return Color(channel(page.red, tint.red), channel(page.green, tint.green), channel(page.blue, tint.blue))
}

/** Keep the optical edge and press feedback. No per-control blur or backdrop recording. */
@Composable
internal fun Modifier.uniformGlass(
    shape: Shape, material: GlassMaterial, tintColor: Color?, floating: Boolean,
    pressed: Boolean, hovered: Boolean, rim: Float,
): Modifier {
    val colors = GlassTheme.colors
    val page = LocalGlassPage.current ?: colors.pageBg
    val tinted = material == GlassMaterial.Tinted
    val fill = remember(page, colors.isDark, tintColor, material) {
        uniformGlassColor(page, colors.isDark, glassTint(tintColor, material), tinted)
    }
    val highlight = animateFloatAsState(
        if (pressed) .14f else if (hovered) .07f else 0f, tween(if (pressed) 65 else 135),
        label = "glassTouch",
    )
    val shade = if (floating) Modifier.shadow(6.dp, shape, clip = false,
        ambientColor = colors.shadowColor, spotColor = colors.shadowColor) else Modifier
    return this.then(shade).glassFrame(shape, colors.isDark, tinted, rim).drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        onDrawBehind {
            drawOutline(outline, fill)
            val light = highlight.value
            if (light > 0f) drawOutline(outline, Color.White, alpha = light)
        }
    }
}
