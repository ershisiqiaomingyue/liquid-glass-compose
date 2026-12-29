package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

enum class GlassCheckboxVariant { Square, Circle }
enum class GlassCheckboxSize(val boxSize: Dp, val corner: Dp) {
    Sm(18.dp, 5.dp),
    Md(22.dp, 6.dp),
    Lg(28.dp, 8.dp),
}

/**
 * Tick — checkbox under a cap of clear glass, matching screenshot 4:
 *  - Square checked blue box (`Remember this device`)
 *  - Circular outline variant (`Circle`)
 */
@Composable
fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    labelContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    variant: GlassCheckboxVariant = GlassCheckboxVariant.Square,
    size: GlassCheckboxSize = GlassCheckboxSize.Md,
    accentColor: Color = GlassTheme.colors.accent,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val shape = if (variant == GlassCheckboxVariant.Circle) CircleShape else RoundedCornerShape(size.corner)
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            isPressed -> 1.14f
            isHovered -> 1.07f
            else -> 1f
        },
        animationSpec = GlassSprings.wobbleX(),
        label = "checkboxScale",
    )
    val fill by animateColorAsState(
        targetValue = when {
            checked && isHovered -> accentColor.copy(alpha = 0.88f)
            checked -> accentColor
            isHovered -> accentColor.copy(alpha = 0.10f)
            else -> Color.Transparent
        },
        animationSpec = GlassSprings.press(),
        label = "checkboxFill",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            checked -> accentColor
            isHovered -> accentColor.copy(alpha = 0.78f)
            else -> colors.textMuted.copy(alpha = 0.65f)
        },
        animationSpec = GlassSprings.press(),
        label = "checkboxBorder",
    )

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .hoverable(interactionSource, enabled = enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onClick = { onCheckedChange(!checked) },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(size.boxSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(shape)
                .background(fill, shape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (checked) 0.34f else 0.14f),
                            Color.Transparent,
                        ),
                    ),
                    shape = shape,
                )
                .border(width = 1.25.dp, color = borderColor, shape = shape),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = checked,
                enter = scaleIn(GlassSprings.press()) + fadeIn(GlassSprings.press()),
                exit = scaleOut(GlassSprings.press()) + fadeOut(GlassSprings.press()),
            ) {
                Image(
                    imageVector = GlassIcons.Check,
                    contentDescription = null,
                    modifier = Modifier.size(size.boxSize * 0.64f),
                    colorFilter = ColorFilter.tint(Color.White),
                )
            }
        }

        if (labelContent != null) {
            labelContent()
        } else if (label != null) {
            BasicText(
                text = label,
                style = GlassTheme.typography.body.copy(color = colors.text),
            )
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}
