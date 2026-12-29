package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

/**
 * Flow — compact 22.dp glass badge made for one short word ("New", "Beta", "AI").
 * Subtle specular sheen glides through the capsule.
 */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    surface: GlassSurface = GlassTheme.surface,
    material: GlassMaterial = GlassMaterial.Clear,
    tintColor: Color? = null,
    contentColor: Color? = null,
    shimmer: Boolean = true,
) {
    val colors = GlassTheme.colors
    val resolvedFg = contentColor ?: if (material == GlassMaterial.Tinted) Color.White else colors.text
    val transition = rememberInfiniteTransition(label = "badgeShimmer")
    val phase by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "badgeShimmerPhase",
    )

    Box(
        modifier = modifier
            .height(22.dp)
            .liquidGlass(
                shape = CircleShape,
                surface = surface,
                material = material,
                tintColor = tintColor,
            )
            .then(
                if (shimmer) {
                    Modifier.drawWithContent {
                        drawContent()
                        val w = size.width
                        val brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.40f),
                                Color.Transparent,
                            ),
                            start = Offset(w * (phase - 0.35f), 0f),
                            end = Offset(w * (phase + 0.35f), size.height),
                        )
                        drawRect(brush)
                    }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            maxLines = 1,
            style = GlassTheme.typography.micro.copy(
                color = resolvedFg,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.1.sp,
            ),
        )
    }
}
