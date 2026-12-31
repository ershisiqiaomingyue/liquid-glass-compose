package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.glassPressPhysics
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

enum class GlassIconPosition { Start, End }

/**
 * Press — a capsule button made of Liquid Glass with [GlassSize] scaling,
 * optional [leadingContent] / [trailingContent] slots, or full custom [content].
 */
@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    icon: ImageVector? = null,
    iconPosition: GlassIconPosition = GlassIconPosition.Start,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    material: GlassMaterial = GlassMaterial.Clear,
    surface: GlassSurface = GlassTheme.surface,
    size: GlassSize = GlassSize.Md,
    tintColor: Color? = null,
    contentColor: Color? = null,
    enabled: Boolean = true,
    pull: Boolean = true,
    iconOnly: Boolean = text == null && icon != null && leadingContent == null && trailingContent == null,
    contentPadding: PaddingValues? = null,
    content: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val iconPulse = rememberGlassIconPulse(icon)
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val resolvedTint = when {
        tintColor != null -> tintColor
        material == GlassMaterial.Tinted -> colors.accentVibrant
        else -> null
    }
    val resolvedContent = when {
        contentColor != null -> contentColor
        material == GlassMaterial.Tinted -> Color.White
        else -> colors.text
    }

    val shape = CircleShape
    val effectiveMod = if (iconOnly && content == null) {
        modifier.size(size.height)
    } else {
        modifier.height(size.height)
    }
    val pad = contentPadding ?: if (iconOnly && content == null) {
        PaddingValues(0.dp)
    } else {
        PaddingValues(horizontal = size.horizontalPadding)
    }

    Box(
        modifier = effectiveMod
            .alpha(if (enabled) 1f else 0.45f)
            .hoverable(interactionSource, enabled = enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .glassPressPhysics(
                isPressed = isPressed,
                isHovered = isHovered,
                enabled = enabled,
                pullEnabled = pull,
                pressScaleX = 1.05f,
                pressScaleY = 1.035f,
            )
            .liquidGlass(
                shape = shape,
                surface = surface,
                material = material,
                tintColor = resolvedTint,
                isPressed = isPressed && enabled,
                isHovered = isHovered && enabled,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    iconPulse?.play()
                    onClick()
                },
            )
            .padding(pad),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(size.contentGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (content != null) {
                content()
            } else {
                if (leadingContent != null) {
                    leadingContent()
                } else if (icon != null && (iconOnly || iconPosition == GlassIconPosition.Start)) {
                    GlassIconImage(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                        animationKey = iconPulse?.key,
                        onSolid = resolvedContent == Color.White,
                    )
                }
                if (!iconOnly && text != null) {
                    AnimatedContent(
                        targetState = text,
                        transitionSpec = {
                            (fadeIn(GlassSprings.press()) + scaleIn(initialScale = 0.92f)) togetherWith
                                (fadeOut(GlassSprings.press()) + scaleOut(targetScale = 0.92f))
                        },
                        label = "glassButtonLabel",
                    ) { label ->
                        BasicText(
                            text = label,
                            style = GlassTheme.typography.label.copy(
                                color = resolvedContent,
                                fontSize = size.fontSize,
                                fontWeight = if (material == GlassMaterial.Tinted || size == GlassSize.Xl)
                                    FontWeight.SemiBold else FontWeight.Medium,
                            ),
                        )
                    }
                }
                if (trailingContent != null) {
                    trailingContent()
                } else if (icon != null && !iconOnly && iconPosition == GlassIconPosition.End) {
                    GlassIconImage(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                        animationKey = iconPulse?.key,
                        onSolid = resolvedContent == Color.White,
                    )
                }
            }
        }
    }
}

/**
 * Convenience icon-only circular GlassButton.
 */
@Composable
fun GlassIconButton(
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    material: GlassMaterial = GlassMaterial.Clear,
    surface: GlassSurface = GlassTheme.surface,
    size: GlassSize = GlassSize.Md,
    tintColor: Color? = null,
    contentColor: Color? = null,
    enabled: Boolean = true,
    contentDescription: String? = null,
    framed: Boolean = true,
    iconContent: (@Composable () -> Unit)? = null,
) {
    require(icon != null || iconContent != null) { "Provide an icon or iconContent" }
    val labeled = modifier.semantics { contentDescription?.let { this.contentDescription = it } }
    if (!framed) {
        val source = remember { MutableInteractionSource() }
        val pulse = rememberGlassIconPulse(if (iconContent == null) icon else null)
        Box(
            labeled.size(size.height).alpha(if (enabled) 1f else .45f)
                .clip(CircleShape)
                .glassMenuFeedback(source, enabled)
                .clickable(source, indication = null, enabled = enabled, role = Role.Button) {
                    pulse?.play()
                    onClick()
                },
            contentAlignment = Alignment.Center,
        ) {
            if (iconContent != null) iconContent()
            else GlassIconImage(requireNotNull(icon), null, Modifier.size(size.iconSize), animationKey = pulse?.key)
        }
        return
    }
    GlassButton(
        onClick = onClick,
        modifier = labeled.width(size.height),
        icon = if (iconContent == null) icon else null,
        leadingContent = iconContent,
        material = material,
        surface = surface,
        size = size,
        tintColor = tintColor,
        contentColor = contentColor,
        enabled = enabled,
        iconOnly = true,
    )
}
