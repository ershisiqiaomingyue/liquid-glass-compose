package io.github.ershisiqiaomingyue.liquidglass.core

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer

/** A single sweep. Static controls retain neither a frame loop nor a text mask. */
@Composable
internal fun Modifier.glassShimmer(
    enabled: Boolean,
    highlight: Color,
    textOnly: Boolean = false,
): Modifier {
    if (!enabled || GlassTheme.rendering == GlassRendering.Basic) return this
    val phase = remember { Animatable(0f) }
    val finished = remember { derivedStateOf { phase.value >= 1f } }
    LaunchedEffect(phase) { phase.animateTo(1f, tween(900, easing = LinearEasing)) }
    if (finished.value) return this

    val base = if (textOnly) graphicsLayer {
        compositingStrategy = CompositingStrategy.Offscreen
    } else this
    return base.drawWithCache {
        val width = (size.width * .64f).coerceAtLeast(1f)
        val band = Size(width, size.height)
        val clear = highlight.copy(alpha = 0f)
        val brush = Brush.horizontalGradient(listOf(clear, highlight, clear), endX = width)
        val blend = if (textOnly) BlendMode.SrcAtop else BlendMode.SrcOver
        onDrawWithContent {
            drawContent()
            val left = phase.value * (size.width + width) - width
            clipRect {
                translate(left) { drawRect(brush, size = band, blendMode = blend) }
            }
        }
    }
}
