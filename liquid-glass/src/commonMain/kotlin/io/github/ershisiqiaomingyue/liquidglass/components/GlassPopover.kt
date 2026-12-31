package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalDensity
import io.github.ershisiqiaomingyue.liquidglass.core.GlassPopup
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

/**
 * Unfold — 1:1 frosted Liquid Glass popover matching the reference `Remind me` popover:
 *  - Soft `32.dp` continuous corners, `288.dp` width, luminous creamy frost (`frostAmount = 0.86f`)
 *  - Spring scale-up arrival (`0.86 -> 1.0`) with crisp header hierarchy
 *  - Recessed full-width pill action items via [GlassPopoverAction]
 */
@Composable
fun GlassPopover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    width: Dp = 288.dp,
    offset: IntOffset = with(LocalDensity.current) { IntOffset(0, 12.dp.roundToPx()) },
    alignment: Alignment = Alignment.BottomStart,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = GlassTheme.colors
    val gap = with(LocalDensity.current) { offset.y.toDp().coerceAtLeast(0.dp) }
    val horizontal = when (alignment) {
        Alignment.TopEnd, Alignment.CenterEnd, Alignment.BottomEnd -> 1f
        Alignment.TopCenter, Alignment.Center, Alignment.BottomCenter -> .5f
        else -> 0f
    }
    GlassPopup(
        expanded, onDismissRequest, width, modifier, gap = gap,
        xOffset = offset.x, align = horizontal, radius = 28.dp, maxHeight = 420.dp,
        preferAbove = alignment == Alignment.TopStart || alignment == Alignment.TopCenter || alignment == Alignment.TopEnd,
    ) {
        // Keep the rounded ends clear even when the body needs to scroll above the IME.
        Column(
            Modifier.fillMaxWidth().arrive(0)
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            if (title != null || description != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp, start = 2.dp, end = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (title != null) {
                        BasicText(
                            text = title,
                            style = GlassTheme.typography.cardTitle.copy(
                                color = colors.text,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                    if (description != null) {
                        BasicText(
                            text = description,
                            style = GlassTheme.typography.body.copy(
                                color = colors.textMuted,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            ),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        }
    }
}

/**
 * Full-width `44.dp` recessed pill action inside a [GlassPopover],
 * mirroring `In an hour`, `Tonight at 8`, `Tomorrow morning`.
 */
@Composable
fun GlassPopoverAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    destructive: Boolean = false,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val bg by animateColorAsState(
        targetValue = when {
            destructive && pressed -> colors.danger.copy(alpha = 0.22f)
            destructive && hovered -> colors.danger.copy(alpha = 0.14f)
            pressed -> if (colors.isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.13f)
            hovered -> if (colors.isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.105f)
            else -> if (colors.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.065f)
        },
        animationSpec = GlassSprings.press(),
        label = "popoverActionBg",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.97f
            hovered -> 1.015f
            else -> 1f
        },
        animationSpec = GlassSprings.wobbleX(),
        label = "popoverActionScale",
    )
    val fg = if (destructive) colors.danger else colors.text

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(bg, CircleShape)
            .hoverable(interactionSource)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when {
            leadingContent != null -> leadingContent()
            icon != null -> GlassIconImage(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
        BasicText(
            text = label,
            modifier = Modifier.weight(1f),
            style = GlassTheme.typography.label.copy(
                color = fg,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
        if (trailingContent != null) {
            trailingContent()
        }
    }
}
