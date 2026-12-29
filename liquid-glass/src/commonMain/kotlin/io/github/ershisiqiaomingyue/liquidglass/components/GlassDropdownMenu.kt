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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

@Immutable
data class GlassMenuItem(
    val id: String,
    val label: String,
    val subtitle: String? = null,
    val icon: ImageVector? = null,
    val shortcut: String? = null,
    val checked: Boolean? = null,
    val trailingContent: (@Composable () -> Unit)? = null,
    val destructive: Boolean = false,
    val dividerAfter: Boolean = false,
    val enabled: Boolean = true,
    val onClick: () -> Unit = {},
)

/**
 * Open / Grow — Liquid Glass dropdown menu matching screenshot 5 (`Options v`) and 6 (`...`).
 */
@Composable
fun GlassDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<GlassMenuItem>,
    modifier: Modifier = Modifier,
    menuWidth: Dp = 220.dp,
    offset: IntOffset = IntOffset(0, 12),
) {
    val colors = GlassTheme.colors
    if (!expanded) return

    Popup(
        alignment = Alignment.TopStart,
        offset = offset,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        val alpha by animateFloatAsState(1f, GlassSprings.popup(), label = "menuAlpha")
        GlassCard(
            modifier = modifier
                .width(menuWidth)
                .alpha(alpha),
            surface = GlassSurface.Frosted,
            cornerRadius = 22.dp,
            isFloating = true,
            contentPadding = PaddingValues(6.dp),
        ) {
            items.forEach { item ->
                val fg = when {
                    !item.enabled -> colors.textSubtle
                    item.destructive -> colors.danger
                    else -> colors.text
                }
                val itemInteraction = remember(item.id) { MutableInteractionSource() }
                val itemHovered by itemInteraction.collectIsHoveredAsState()
                val rowBg by animateColorAsState(
                    targetValue = when {
                        !item.enabled || !itemHovered -> Color.Transparent
                        item.destructive -> colors.danger.copy(alpha = 0.12f)
                        colors.isDark -> Color.White.copy(alpha = 0.10f)
                        else -> Color(0xFF007AFF).copy(alpha = 0.08f)
                    },
                    animationSpec = GlassSprings.press(),
                    label = "menuItemBg",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(rowBg, RoundedCornerShape(15.dp))
                        .hoverable(itemInteraction, enabled = item.enabled)
                        .pointerHoverIcon(if (item.enabled) PointerIcon.Hand else PointerIcon.Default)
                        .clickable(
                            interactionSource = itemInteraction,
                            indication = null,
                            enabled = item.enabled,
                        ) {
                            item.onClick()
                            onDismissRequest()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (item.icon != null) {
                            Image(
                                imageVector = item.icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                colorFilter = ColorFilter.tint(fg),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            BasicText(
                                text = item.label,
                                style = GlassTheme.typography.body.copy(
                                    color = fg,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                            if (item.subtitle != null) {
                                BasicText(
                                    text = item.subtitle,
                                    style = GlassTheme.typography.micro.copy(color = colors.textMuted),
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (item.shortcut != null) {
                            BasicText(
                                text = item.shortcut,
                                style = GlassTheme.typography.micro.copy(color = colors.textSubtle),
                            )
                        }
                        if (item.trailingContent != null) {
                            item.trailingContent()
                        }
                        if (item.checked == true) {
                            Image(
                                imageVector = GlassIcons.Check,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                colorFilter = ColorFilter.tint(colors.accent),
                            )
                        }
                    }
                }
                if (item.dividerAfter) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .fillMaxWidth()
                            .height(0.75.dp)
                            .background(colors.hairline),
                    )
                }
            }
        }
    }
}

/**
 * Convenience trigger + dropdown pair matching screenshot 5 (`Options v`).
 */
@Composable
fun GlassOptionsMenu(
    label: String,
    items: List<GlassMenuItem>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    size: GlassSize = GlassSize.Md,
    surface: GlassSurface = GlassTheme.surface,
) {
    Box(modifier = modifier) {
        GlassButton(
            text = label,
            leadingContent = leadingContent ?: leadingIcon?.let {
                {
                    Image(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                        colorFilter = ColorFilter.tint(GlassTheme.colors.text),
                    )
                }
            },
            icon = GlassIcons.ChevronDown,
            iconPosition = GlassIconPosition.End,
            size = size,
            surface = surface,
            onClick = { onExpandedChange(!expanded) },
        )
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(GlassSprings.popup()) + scaleIn(
                GlassSprings.popup(),
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(0.2f, 0f),
            ),
            exit = fadeOut(GlassSprings.popup()) + scaleOut(
                GlassSprings.popup(),
                targetScale = 0.90f,
                transformOrigin = TransformOrigin(0.2f, 0f),
            ),
        ) {
            GlassDropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                items = items,
                offset = IntOffset(0, 128),
            )
        }
    }
}
