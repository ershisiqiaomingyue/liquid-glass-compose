package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

/**
 * Refined balanced switch proportions with a crisp circular resting thumb.
 */
enum class GlassSwitchSize(val width: Dp, val height: Dp, val inset: Dp) {
    Sm(width = 44.dp, height = 24.dp, inset = 2.dp),
    Md(width = 52.dp, height = 28.dp, inset = 2.dp),
    Lg(width = 64.dp, height = 34.dp, inset = 3.dp),
}

/**
 * Flip — redesigned Liquid Glass toggle with a crisp circular resting knob.
 *  - Hover: gently brightens track and swells the pearl thumb slightly.
 *  - Press / drag: gently elongates (+4dp) into a clear liquid glass droplet.
 *  - Supports both tap toggling and horizontal drag scrubbing.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    description: String? = null,
    labelContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    size: GlassSwitchSize = GlassSwitchSize.Md,
    accentColor: Color = GlassTheme.colors.accent,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val density = LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }

    val activeInteract = isPressed || isDragging
    val restKnob = size.height - size.inset * 2
    val maxTravel = size.width - size.inset * 2 - restKnob
    val maxTravelPx = with(density) { maxTravel.toPx() }.coerceAtLeast(1f)

    val knobW by animateDpAsState(
        targetValue = when {
            activeInteract -> restKnob + 4.dp
            isHovered && enabled -> restKnob + 1.5.dp
            else -> restKnob
        },
        animationSpec = GlassSprings.wobbleX(),
        label = "switchKnobW",
    )
    val knobH by animateDpAsState(
        targetValue = when {
            activeInteract -> restKnob + 1.dp
            isHovered && enabled -> restKnob + 1.dp
            else -> restKnob
        },
        animationSpec = GlassSprings.wobbleY(),
        label = "switchKnobH",
    )

    val targetFraction = if (isDragging) dragFraction else if (checked) 1f else 0f
    val animFraction by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0f, 1f),
        animationSpec = GlassSprings.lensTravel(),
        label = "switchFraction",
    )
    // Center the swollen knob cleanly relative to resting position so it stays inside the track
    val extraW = (knobW - restKnob)
    val knobOffsetX = (size.inset + maxTravel * animFraction - extraW * animFraction)
        .coerceIn(size.inset - 1.dp, size.width - size.inset - knobW + 1.dp)

    val trackOffColor = when {
        isHovered && enabled -> if (colors.isDark) Color(0xFF42434B) else Color(0xFFC4C6CE)
        else -> if (colors.isDark) Color(0xFF34353B) else Color(0xFFD2D3D9)
    }
    val trackOnTop = when {
        isHovered && enabled -> Color(
            red = (accentColor.red + 0.06f).coerceAtMost(1f),
            green = (accentColor.green + 0.06f).coerceAtMost(1f),
            blue = (accentColor.blue + 0.04f).coerceAtMost(1f),
            alpha = 1f,
        )
        else -> accentColor
    }
    val trackOnBottom = Color(
        red = (accentColor.red * 0.90f).coerceIn(0f, 1f),
        green = (accentColor.green * 0.92f).coerceIn(0f, 1f),
        blue = (accentColor.blue * 0.98f).coerceIn(0f, 1f),
        alpha = 1f,
    )

    val animatedOffBg by animateColorAsState(
        targetValue = trackOffColor,
        animationSpec = GlassSprings.press(),
        label = "switchTrackOff",
    )
    val onOverlayAlpha by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0f, 1f),
        animationSpec = GlassSprings.press(),
        label = "switchOnAlpha",
    )

    val trackBorderColor = when {
        checked -> Color.White.copy(alpha = 0.22f)
        colors.isDark -> Color.White.copy(alpha = 0.10f)
        else -> Color.Black.copy(alpha = 0.06f)
    }

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .hoverable(interactionSource, enabled = enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(size.width)
                .height(size.height)
                .pointerInput(enabled, checked, maxTravelPx) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragFraction = if (checked) 1f else 0f
                        },
                        onDragEnd = {
                            val next = dragFraction >= 0.5f
                            isDragging = false
                            if (next != checked) onCheckedChange(next)
                        },
                        onDragCancel = {
                            isDragging = false
                            dragFraction = if (checked) 1f else 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragFraction = (dragFraction + dragAmount / maxTravelPx).coerceIn(0f, 1f)
                        },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            // Track base (off state)
            Box(
                modifier = Modifier
                    .width(size.width)
                    .height(size.height)
                    .clip(CircleShape)
                    .background(animatedOffBg, CircleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                trackOnTop.copy(alpha = onOverlayAlpha),
                                trackOnBottom.copy(alpha = onOverlayAlpha),
                            ),
                        ),
                        shape = CircleShape,
                    )
                    .border(width = 0.6.dp, color = trackBorderColor, shape = CircleShape),
            )

            // Crisp circular resting thumb -> translucent liquid droplet while pressed/dragging
            Box(
                modifier = Modifier
                    .offset(x = knobOffsetX)
                    .width(knobW)
                    .height(knobH)
                    .then(
                        if (activeInteract) {
                            Modifier.liquidGlass(
                                shape = CircleShape,
                                surface = GlassSurface.Liquid,
                                material = GlassMaterial.Clear,
                                tintColor = Color.White.copy(alpha = 0.55f),
                                isPressed = true,
                                isHovered = isHovered,
                                isFloating = true,
                            )
                        } else {
                            Modifier
                                .shadow(
                                    elevation = if (isHovered && enabled) 5.dp else 3.dp,
                                    shape = CircleShape,
                                    ambientColor = Color.Black.copy(alpha = 0.18f),
                                    spotColor = Color.Black.copy(alpha = 0.16f),
                                )
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White,
                                            Color(0xFFF6F7FA),
                                        ),
                                    ),
                                    shape = CircleShape,
                                )
                                .border(
                                    width = 0.5.dp,
                                    color = if (isHovered) Color.White else Color.Black.copy(alpha = 0.05f),
                                    shape = CircleShape,
                                )
                        },
                    ),
            )
        }

        if (labelContent != null) {
            Box(modifier = Modifier.weight(1f, fill = false)) {
                labelContent()
            }
        } else if (label != null || description != null) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (label != null) {
                    BasicText(
                        text = label,
                        style = GlassTheme.typography.label.copy(
                            color = colors.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
                if (description != null) {
                    BasicText(
                        text = description,
                        style = GlassTheme.typography.caption.copy(
                            color = colors.textMuted,
                            fontSize = 12.sp,
                        ),
                    )
                }
            }
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}
