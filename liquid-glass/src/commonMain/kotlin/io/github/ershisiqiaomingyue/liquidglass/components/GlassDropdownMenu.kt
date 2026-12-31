package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.window.PopupProperties
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalDensity
import io.github.ershisiqiaomingyue.liquidglass.core.GlassPopup
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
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
    offset: IntOffset = with(LocalDensity.current) { IntOffset(0, 12.dp.roundToPx()) },
) {
    PopupMenuItems(expanded, onDismissRequest, items, modifier, menuWidth, offset, grow = false)
}

/** An in-place menu. Unlike the detached dropdown this grows from the trigger bounds. */
/**
 * Custom menu body, e.g. a search field followed by a paged list. For a LazyColumn
 * set [scrollable] to false so that the list receives a finite height.
 */
@Composable
fun GlassDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    menuWidth: Dp = 220.dp,
    maxHeight: Dp = 380.dp,
    offset: IntOffset = with(LocalDensity.current) { IntOffset(0, 5.dp.roundToPx()) },
    alignment: Alignment = Alignment.BottomEnd,
    properties: PopupProperties = PopupProperties(focusable = true),
    scrollable: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val gap = with(LocalDensity.current) { offset.y.toDp().coerceAtLeast(0.dp) }
    GlassPopup(
        expanded, onDismissRequest, menuWidth, modifier,
        gap = gap, xOffset = offset.x, radius = 22.dp, maxHeight = maxHeight,
        align = alignment.popupAnchor(), preferAbove = alignment.opensUp(), properties = properties,
    ) {
        val scroll = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
        Column(Modifier.fillMaxWidth().arrive(0).then(scroll).padding(vertical = 6.dp), content = content)
    }
}

internal fun Alignment.popupAnchor(): Float = when (this) {
    Alignment.TopEnd, Alignment.CenterEnd, Alignment.BottomEnd -> 1f
    Alignment.TopCenter, Alignment.Center, Alignment.BottomCenter -> .5f
    else -> 0f
}

internal fun Alignment.opensUp() =
    this == Alignment.TopStart || this == Alignment.TopCenter || this == Alignment.TopEnd

@Composable
fun GlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<GlassMenuItem>,
    modifier: Modifier = Modifier,
    menuWidth: Dp = 220.dp,
) {
    PopupMenuItems(expanded, onDismissRequest, items, modifier, menuWidth, IntOffset.Zero, grow = true)
}

@Composable
private fun PopupMenuItems(
    expanded: Boolean, onDismissRequest: () -> Unit, items: List<GlassMenuItem>,
    modifier: Modifier, menuWidth: Dp, offset: IntOffset, grow: Boolean,
) {
    val colors = GlassTheme.colors
    val gap = with(LocalDensity.current) { offset.y.toDp().coerceAtLeast(0.dp) }
    GlassPopup(
        expanded, onDismissRequest, menuWidth, modifier,
        gap = gap, xOffset = offset.x, radius = 22.dp, maxHeight = 380.dp, grow = grow,
    ) {
        val reveal = this
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(6.dp)) {
            items.forEachIndexed { index, item ->
                val fg = when {
                    !item.enabled -> colors.textSubtle
                    item.destructive -> colors.danger
                    else -> colors.text
                }
                val itemInteraction = remember(item.id) { MutableInteractionSource() }
                val active = expanded && item.enabled
                Row(
                    modifier = with(reveal) { Modifier.arrive(index) }
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .glassMenuFeedback(itemInteraction, enabled = active,
                            selected = item.checked == true, destructive = item.destructive)
                        .semantics { item.checked?.let { selected = it } }
                        .clickable(
                            interactionSource = itemInteraction,
                            indication = null,
                            enabled = active, role = Role.Button,
                        ) {
                            item.onClick()
                            onDismissRequest()
                        }
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (item.icon != null) {
                            GlassIconImage(
                                imageVector = item.icon,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp).alpha(if (item.enabled) 1f else .42f),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            BasicText(
                                text = item.label,
                                style = GlassTheme.typography.body.copy(
                                    color = fg,
                                    fontSize = 14.sp,
                                    fontWeight = if (item.checked == true) FontWeight.SemiBold else FontWeight.Medium,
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
                            GlassIconImage(
                                imageVector = GlassTheme.icons.check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp).alpha(if (item.enabled) 1f else .42f),
                            )
                        }
                    }
                }
                if (item.dividerAfter) {
                    Box(
                        modifier = with(reveal) { Modifier.arrive(index) }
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
                    GlassIconImage(
                        imageVector = it,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                    )
                }
            },
            icon = GlassTheme.icons.expand,
            iconPosition = GlassIconPosition.End,
            size = size,
            surface = surface,
            onClick = { onExpandedChange(!expanded) },
        )
        GlassDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            items = items,
        )
    }
}
