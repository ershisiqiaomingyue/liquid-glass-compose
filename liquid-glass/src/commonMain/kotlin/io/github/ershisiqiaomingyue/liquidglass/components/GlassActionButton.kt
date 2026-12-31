package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.glassPressPhysics
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

enum class GlassActionState { Idle, Pending, Success }

/**
 * Merge — async action button whose trailing arrow floats apart as a glass droplet;
 * supports optional [leadingContent] inside the main pill and custom [dropletContent].
 */
@Composable
fun GlassActionButton(
    text: String,
    state: GlassActionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pendingText: String = "Working…",
    successText: String = "Done",
    icon: ImageVector = GlassTheme.icons.action,
    leadingContent: (@Composable () -> Unit)? = null,
    dropletContent: (@Composable () -> Unit)? = null,
    material: GlassMaterial = GlassMaterial.Tinted,
    surface: GlassSurface = GlassTheme.surface,
    size: GlassSize = GlassSize.Md,
    tintColor: Color? = null,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val iconPulse = rememberGlassIconPulse(icon)
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val isMerged = state != GlassActionState.Idle || isPressed
    val dropletGap by animateDpAsState(
        targetValue = when {
            isMerged -> 0.dp
            isHovered -> 10.dp
            else -> 8.dp
        },
        animationSpec = GlassSprings.droplet(),
        label = "actionDropletGap",
    )
    val dropletAlpha by animateFloatAsState(
        targetValue = if (state == GlassActionState.Idle) 1f else 0f,
        animationSpec = GlassSprings.droplet(),
        label = "actionDropletAlpha",
    )
    val dropletOffset by animateDpAsState(
        targetValue = if (isMerged) (-10).dp else 0.dp,
        animationSpec = GlassSprings.droplet(),
        label = "actionDropletOffset",
    )

    val resolvedTint = when {
        state == GlassActionState.Success -> colors.success
        tintColor != null -> tintColor
        material == GlassMaterial.Tinted -> colors.accentVibrant
        else -> null
    }
    val fg = if (material == GlassMaterial.Tinted || state == GlassActionState.Success) Color.White else colors.text

    val currentLabel = when (state) {
        GlassActionState.Idle -> text
        GlassActionState.Pending -> pendingText
        GlassActionState.Success -> successText
    }

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .hoverable(interactionSource, enabled = enabled && state == GlassActionState.Idle)
            .pointerHoverIcon(if (enabled && state == GlassActionState.Idle) PointerIcon.Hand else PointerIcon.Default)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled && state == GlassActionState.Idle,
                role = Role.Button,
                onClick = {
                    iconPulse?.play()
                    onClick()
                },
            ),
        horizontalArrangement = Arrangement.spacedBy(dropletGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .height(size.height)
                .glassPressPhysics(
                    isPressed = isPressed,
                    isHovered = isHovered,
                    enabled = enabled && state == GlassActionState.Idle,
                )
                .liquidGlass(
                    shape = CircleShape,
                    surface = surface,
                    material = material,
                    tintColor = resolvedTint,
                    isPressed = isPressed,
                    isHovered = isHovered && state == GlassActionState.Idle,
                )
                .padding(horizontal = size.horizontalPadding),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = Pair(state, currentLabel),
                transitionSpec = { fadeIn(GlassSprings.press()) togetherWith fadeOut(GlassSprings.press()) },
                label = "actionLabel",
            ) { (st, lbl) ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (st == GlassActionState.Success) {
                        GlassIconImage(
                            imageVector = GlassTheme.icons.check,
                            contentDescription = null,
                            modifier = Modifier.size(size.iconSize),
                            onSolid = fg == Color.White,
                        )
                    } else if (leadingContent != null) {
                        leadingContent()
                    }
                    BasicText(
                        text = lbl,
                        style = GlassTheme.typography.label.copy(
                            color = fg,
                            fontSize = size.fontSize,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                }
            }
        }

        if (dropletAlpha > 0.02f) {
            Box(
                modifier = Modifier
                    .offset(x = dropletOffset)
                    .graphicsLayer {
                        alpha = dropletAlpha
                        scaleX = if (isMerged) 0.72f else 1f
                        scaleY = if (isMerged) 0.72f else 1f
                    }
                    .size(size.height)
                    .liquidGlass(
                        shape = CircleShape,
                        surface = surface,
                        material = material,
                        tintColor = resolvedTint,
                        isPressed = isPressed,
                        isHovered = isHovered && state == GlassActionState.Idle,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (dropletContent != null) {
                    dropletContent()
                } else {
                    GlassIconImage(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                        animationKey = iconPulse?.key,
                        onSolid = fg == Color.White,
                    )
                }
            }
        }
    }
}
