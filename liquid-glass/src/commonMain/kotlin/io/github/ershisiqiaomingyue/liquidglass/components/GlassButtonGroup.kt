package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.glassPressPhysics
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

private val LocalButtonGroupSize = compositionLocalOf { GlassSize.Md }
private val LocalButtonGroupContentColor = compositionLocalOf<Color?> { null }

/**
 * Share — related actions housed inside ONE shared body of Liquid Glass.
 */
@Composable
fun GlassButtonGroup(
    modifier: Modifier = Modifier,
    size: GlassSize = GlassSize.Md,
    surface: GlassSurface = GlassTheme.surface,
    material: GlassMaterial = GlassMaterial.Clear,
    tintColor: Color? = null,
    contentColor: Color? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val resolvedTint = when {
        tintColor != null -> tintColor
        material == GlassMaterial.Tinted -> colors.accentVibrant
        else -> null
    }
    val resolvedFg = contentColor ?: if (material == GlassMaterial.Tinted) Color.White else colors.text

    CompositionLocalProvider(
        LocalButtonGroupSize provides size,
        LocalButtonGroupContentColor provides resolvedFg,
    ) {
        Row(
            modifier = modifier
                .height(size.height)
                .hoverable(interactionSource)
                .glassPressPhysics(
                    isPressed = isPressed,
                    isHovered = isHovered,
                    hoverScaleX = 1.018f,
                    hoverScaleY = 1.016f,
                    pressScaleX = 1.028f,
                    pressScaleY = 1.025f,
                )
                .liquidGlass(
                    shape = CircleShape,
                    surface = surface,
                    material = material,
                    tintColor = resolvedTint,
                    isPressed = isPressed,
                    isHovered = isHovered,
                )
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            content = content,
        )
    }
}

@Composable
fun GlassButtonGroupItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    text: String? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    badgeCount: Int = 0,
    enabled: Boolean = true,
) {
    val size = LocalButtonGroupSize.current
    val fg = LocalButtonGroupContentColor.current ?: GlassTheme.colors.text
    val iconPulse = rememberGlassIconPulse(if (leadingContent == null) icon else null)
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val itemBg by animateColorAsState(
        targetValue = when {
            !enabled -> Color.Transparent
            isPressed -> if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.10f)
            isHovered -> if (colors.isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF007AFF).copy(alpha = 0.08f)
            else -> Color.Transparent
        },
        animationSpec = GlassSprings.press(),
        label = "groupItemBg",
    )

    val itemHeight = size.height - 6.dp
    val iconOnly = text == null && icon != null && leadingContent == null && trailingContent == null

    Box(
        modifier = modifier
            .height(itemHeight)
            .let { if (iconOnly) it.width(itemHeight + 4.dp) else it.padding(horizontal = 12.dp) }
            .clip(CircleShape)
            .background(itemBg, CircleShape)
            .alpha(if (enabled) 1f else 0.38f)
            .hoverable(interactionSource, enabled = enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    iconPulse?.play()
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (icon != null) {
                Box {
                    GlassIconImage(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                        animationKey = iconPulse?.key,
                        onSolid = fg == Color.White,
                    )
                    if (badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-4).dp)
                                .height(13.dp)
                                .background(colors.danger, CircleShape)
                                .padding(horizontal = 3.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                style = GlassTheme.typography.micro.copy(
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }
            if (text != null) {
                BasicText(
                    text = text,
                    style = GlassTheme.typography.label.copy(color = fg, fontSize = size.fontSize),
                )
            }
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

@Composable
fun GlassButtonGroupSeparator(modifier: Modifier = Modifier) {
    val size = LocalButtonGroupSize.current
    Box(
        modifier = modifier
            .padding(horizontal = 1.dp)
            .width(0.75.dp)
            .height(size.height * 0.42f)
            .background(GlassTheme.colors.hairline),
    )
}
