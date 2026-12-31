package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import io.github.ershisiqiaomingyue.liquidglass.core.GlassPopup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.glassPressPhysics
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

@Immutable
data class GlassSelectOption(
    val value: String,
    val label: String,
    val group: String? = null,
    val icon: ImageVector? = null,
    val subtitle: String? = null,
    val enabled: Boolean = true,
)

/**
 * Stretch — capsule select dropdown with full [GlassSize] scaling,
 * [leadingIcon] / [leadingContent] / [trailingContent] slots on the trigger,
 * rich option icons/subtitles, and optional custom [optionContent] rendering.
 */
@Composable
fun GlassSelect(
    options: List<GlassSelectOption>,
    selectedValue: String?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Choose an option",
    size: GlassSize = GlassSize.Lg,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    optionContent: (@Composable (option: GlassSelectOption, selected: Boolean) -> Unit)? = null,
    enabled: Boolean = true,
    surface: GlassSurface = GlassTheme.surface,
    search: String? = null,
    empty: String = "No results",
    trailingIcon: ImageVector? = null,
) {
    val colors = GlassTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = GlassSprings.press(),
        label = "selectArrowRot",
    )

    var triggerWidth by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(enabled) { if (!enabled) expanded = false }
    LaunchedEffect(expanded, search) { if (expanded) query = "" }
    val selectedOption = options.firstOrNull { it.value == selectedValue }
    val startPad = if (leadingContent != null) 6.dp else (size.horizontalPadding * 0.82f).coerceAtLeast(14.dp)
    val endPad = (size.horizontalPadding * 0.78f).coerceAtLeast(12.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.48f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (label != null) {
            BasicText(
                text = label,
                modifier = Modifier.padding(start = 6.dp),
                style = GlassTheme.typography.label.copy(
                    color = colors.text,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }

        Box(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(size.height)
                    .onSizeChanged { triggerWidth = it.width }
                    .hoverable(interactionSource, enabled = enabled)
                    .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
                    .glassPressPhysics(
                        isPressed = isPressed,
                        isHovered = isHovered,
                        enabled = enabled,
                        hoverScaleX = 1.012f,
                        hoverScaleY = 1.012f,
                        pressScaleX = 1.02f,
                        pressScaleY = 1.02f,
                    )
                    .liquidGlass(
                        shape = CircleShape,
                        surface = surface,
                        material = GlassMaterial.Clear,
                        isPressed = isPressed || expanded,
                        isHovered = isHovered && enabled,
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                    ) { expanded = !expanded }
                    .padding(start = startPad, end = endPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GlassIconSlot(leadingIcon ?: selectedOption?.icon, size, leadingContent)

                BasicText(
                    text = selectedOption?.label ?: placeholder,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    style = GlassTheme.typography.body.copy(
                        color = colors.text,
                        fontSize = size.fontSize,
                        fontWeight = if (selectedOption != null) FontWeight.Medium else FontWeight.Normal,
                    ),
                )

                GlassIconSlot(trailingIcon, size, trailingContent)

                GlassIconImage(
                    imageVector = GlassTheme.icons.expand,
                    contentDescription = null,
                    modifier = Modifier
                        .size((size.iconSize * 0.9f).coerceAtLeast(13.dp))
                        .rotate(arrowRotation),
                )
            }
            GlassPopup(
                expanded = expanded && enabled && triggerWidth > 0,
                dismiss = { expanded = false },
                width = with(LocalDensity.current) { triggerWidth.toDp() },
                maxHeight = if (search != null) 348.dp else 300.dp,
            ) {
                val reveal = this
                val filtered = remember(options, query) { filterGlassOptions(options, query) }
                Column(Modifier.fillMaxWidth().padding(6.dp)) {
                    if (search != null) {
                        GlassSearch(
                            query, { query = it }, placeholder = search, size = GlassSize.Md,
                            modifier = with(reveal) { Modifier.arrive(0) }.padding(bottom = 4.dp),
                        )
                    }
                    if (filtered.isEmpty()) {
                        BasicText(
                            empty, modifier = with(reveal) { Modifier.arrive(0) }.padding(14.dp),
                            style = GlassTheme.typography.body.copy(color = colors.textMuted),
                        )
                    }
                    LazyColumn(Modifier.fillMaxWidth()) {
                        itemsIndexed(filtered) { index, option ->
                            val group = option.group
                            if (group != null && filtered.getOrNull(index - 1)?.group != group) {
                                BasicText(
                                    text = group, modifier = with(reveal) { Modifier.arrive(index) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    style = GlassTheme.typography.micro.copy(
                                        color = colors.textSubtle, fontWeight = FontWeight.SemiBold,
                                    ),
                                )
                            }
                            val isSelected = option.value == selectedValue
                            val optInteraction = remember(option.value) { MutableInteractionSource() }
                            val optHovered by optInteraction.collectIsHoveredAsState()
                            val optBg by animateColorAsState(
                                targetValue = when {
                                    isSelected -> colors.well
                                    optHovered && option.enabled -> if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF007AFF).copy(alpha = 0.08f)
                                    else -> Color.Transparent
                                },
                                animationSpec = GlassSprings.press(),
                                label = "selectOptBg",
                            )
                            Row(
                                modifier = with(reveal) { Modifier.arrive(index) }
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(optBg)
                                    .hoverable(optInteraction, enabled = option.enabled)
                                    .pointerHoverIcon(if (option.enabled) PointerIcon.Hand else PointerIcon.Default)
                                    .clickable(
                                        interactionSource = optInteraction,
                                        indication = null,
                                        enabled = expanded && enabled && option.enabled,
                                    ) {
                                        expanded = false
                                        onValueChange(option.value)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (optionContent != null) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        optionContent(option, isSelected)
                                    }
                                } else {
                                    if (option.icon != null) {
                                        GlassIconImage(
                                            imageVector = option.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(1.dp),
                                    ) {
                                        BasicText(
                                            text = option.label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                            style = GlassTheme.typography.body.copy(
                                                color = if (!option.enabled) colors.textSubtle else colors.text,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            ),
                                        )
                                        if (option.subtitle != null) {
                                            BasicText(
                                                text = option.subtitle,
                                                style = GlassTheme.typography.micro.copy(color = colors.textMuted),
                                            )
                                        }
                                    }
                                }
                                if (isSelected) {
                                    GlassIconImage(
                                        imageVector = GlassTheme.icons.check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun filterGlassOptions(options: List<GlassSelectOption>, query: String): List<GlassSelectOption> {
    val key = query.trim()
    if (key.isEmpty()) return options
    return options.filter { item ->
        item.label.contains(key, ignoreCase = true) || item.group?.contains(key, ignoreCase = true) == true ||
            item.subtitle?.contains(key, ignoreCase = true) == true || item.value.contains(key, ignoreCase = true)
    }
}
