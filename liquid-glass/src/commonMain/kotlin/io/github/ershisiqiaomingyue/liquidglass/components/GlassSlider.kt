package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

/**
 * Slide — range slider matching screenshot 3 (`Brightness 40` + Moon/Sun icons).
 * Resting thumb is a crisp frosted pill; holding or dragging opens it into a wide
 * transparent refracting Liquid Glass lens.
 */
@Composable
fun GlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    size: GlassSize = GlassSize.Md,
    label: String? = null,
    valueLabel: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    accentColor: Color = GlassTheme.colors.accent,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val density = LocalDensity.current
    var isHolding by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-5f))
        .coerceIn(0f, 1f)

    val restW = when (size) { GlassSize.Sm -> 24.dp; GlassSize.Md -> 30.dp; GlassSize.Lg -> 34.dp; GlassSize.Xl -> 40.dp }
    val restH = when (size) { GlassSize.Sm -> 16.dp; GlassSize.Md -> 20.dp; GlassSize.Lg -> 22.dp; GlassSize.Xl -> 26.dp }
    val baseTrackH = when (size) { GlassSize.Sm -> 5.dp; GlassSize.Md -> 7.dp; GlassSize.Lg -> 8.dp; GlassSize.Xl -> 10.dp }

    // Rest pill -> expanded refracting lens (from `physics.ts`: pressedLens)
    val thumbWidth by animateDpAsState(
        targetValue = when {
            isHolding -> restW + 14.dp
            isHovered && enabled -> restW + 4.dp
            else -> restW
        },
        animationSpec = GlassSprings.press(),
        label = "sliderThumbW",
    )
    val thumbHeight by animateDpAsState(
        targetValue = when {
            isHolding -> restH + 8.dp
            isHovered && enabled -> restH + 2.dp
            else -> restH
        },
        animationSpec = GlassSprings.press(),
        label = "sliderThumbH",
    )
    val trackHeight by animateDpAsState(
        targetValue = if (isHolding) baseTrackH + 2.dp else baseTrackH,
        animationSpec = GlassSprings.press(),
        label = "sliderTrackH",
    )
    val thumbAlpha by animateFloatAsState(
        targetValue = if (isHolding) 0.25f else 0.96f,
        animationSpec = GlassSprings.press(),
        label = "sliderThumbTintAlpha",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (label != null || valueLabel != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicText(
                    text = label.orEmpty(),
                    style = GlassTheme.typography.label.copy(
                        color = colors.text,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                if (valueLabel != null) {
                    BasicText(
                        text = valueLabel,
                        style = GlassTheme.typography.caption.copy(
                            color = colors.textMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (leadingIcon != null) {
                Image(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                    colorFilter = ColorFilter.tint(colors.textMuted),
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .hoverable(interactionSource, enabled = enabled)
                    .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
                    .pointerInput(enabled, valueRange) {
                        if (!enabled) return@pointerInput
                        detectTapGestures { offset ->
                            val newFrac = (offset.x / this.size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            onValueChange(valueRange.start + newFrac * (valueRange.endInclusive - valueRange.start))
                        }
                    }
                    .pointerInput(enabled, valueRange) {
                        if (!enabled) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragStart = { start ->
                                isHolding = true
                                val newFrac = (start.x / this.size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                onValueChange(valueRange.start + newFrac * (valueRange.endInclusive - valueRange.start))
                            },
                            onDragEnd = { isHolding = false },
                            onDragCancel = { isHolding = false },
                            onHorizontalDrag = { change, _ ->
                                val newFrac = (change.position.x / this.size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                onValueChange(valueRange.start + newFrac * (valueRange.endInclusive - valueRange.start))
                            },
                        )
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                val trackW = maxWidth
                val thumbCenterX = (trackW - restW) * fraction + restW / 2

                // Base track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight)
                        .clip(CircleShape)
                        .background(colors.track, CircleShape),
                )

                // Active fill
                Box(
                    modifier = Modifier
                        .width(thumbCenterX.coerceAtLeast(trackHeight))
                        .height(trackHeight)
                        .clip(CircleShape)
                        .background(accentColor, CircleShape),
                )

                // Resting pill / Expanded Liquid Lens thumb
                val offsetX = (thumbCenterX - thumbWidth / 2).coerceIn(0.dp, (trackW - thumbWidth).coerceAtLeast(0.dp))
                Box(
                    modifier = Modifier
                        .offset(x = offsetX)
                        .width(thumbWidth)
                        .height(thumbHeight)
                        .liquidGlass(
                            shape = CircleShape,
                            surface = if (isHolding) GlassSurface.Liquid else GlassSurface.Hybrid,
                            material = GlassMaterial.Clear,
                            tintColor = Color.White.copy(alpha = thumbAlpha),
                            isPressed = isHolding,
                            isHovered = isHovered && enabled,
                            isFloating = true,
                        ),
                )
            }

            if (trailingContent != null) {
                trailingContent()
            } else if (trailingIcon != null) {
                Image(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                    colorFilter = ColorFilter.tint(colors.textMuted),
                )
            }
        }
    }
}
