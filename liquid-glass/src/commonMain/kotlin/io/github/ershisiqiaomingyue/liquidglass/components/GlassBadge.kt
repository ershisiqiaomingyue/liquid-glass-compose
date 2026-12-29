package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

enum class GlassBadgeSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val fontSize: TextUnit,
    val iconSize: Dp,
) {
    Sm(height = 20.dp, horizontalPadding = 8.dp, fontSize = 10.sp, iconSize = 11.dp),
    Md(height = 22.dp, horizontalPadding = 10.dp, fontSize = 11.sp, iconSize = 12.dp),
    Lg(height = 28.dp, horizontalPadding = 12.dp, fontSize = 12.sp, iconSize = 14.dp),
}

/**
 * Flow — compact shimmering glass badge supporting [GlassBadgeSize] and optional
 * [leadingIcon] / [leadingContent] / [trailingContent] slots.
 */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    size: GlassBadgeSize = GlassBadgeSize.Md,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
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
            .height(size.height)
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
                        val w = this.size.width
                        val brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.40f),
                                Color.Transparent,
                            ),
                            start = Offset(w * (phase - 0.35f), 0f),
                            end = Offset(w * (phase + 0.35f), this.size.height),
                        )
                        drawRect(brush)
                    }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = size.horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (leadingIcon != null) {
                Image(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                    colorFilter = ColorFilter.tint(resolvedFg),
                )
            }
            BasicText(
                text = text,
                maxLines = 1,
                style = GlassTheme.typography.micro.copy(
                    color = resolvedFg,
                    fontSize = size.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp,
                ),
            )
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}
