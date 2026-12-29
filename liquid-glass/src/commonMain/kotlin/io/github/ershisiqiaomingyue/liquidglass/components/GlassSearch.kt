package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

@Immutable
data class GlassSearchLayerItem(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val layer: String = "All",
)

/**
 * Find — glass search field with [GlassSize] scaling, optional [leadingContent] / [trailingContent]
 * composable slots (e.g. filter, voice search, scan buttons), budding layer droplets when empty,
 * and an unfolding results card when typing.
 */
@Composable
fun GlassSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    size: GlassSize = GlassSize.Lg,
    clearable: Boolean = true,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    layers: List<String> = emptyList(),
    selectedLayer: String? = null,
    onLayerSelect: ((String) -> Unit)? = null,
    results: List<GlassSearchLayerItem> = emptyList(),
    onResultClick: ((GlassSearchLayerItem) -> Unit)? = null,
    surface: GlassSurface = GlassTheme.surface,
) {
    val colors = GlassTheme.colors
    var focused by remember { mutableStateOf(false) }
    val fieldInteraction = remember { MutableInteractionSource() }
    val fieldHovered by fieldInteraction.collectIsHoveredAsState()

    val startPad = if (leadingContent != null) 6.dp else (size.horizontalPadding * 0.78f).coerceAtLeast(12.dp)
    val endPad = if (trailingContent != null) 6.dp else (size.horizontalPadding * 0.78f).coerceAtLeast(12.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(size.height)
                    .hoverable(fieldInteraction)
                    .liquidGlass(
                        shape = CircleShape,
                        surface = surface,
                        material = GlassMaterial.Clear,
                        isPressed = focused,
                        isHovered = fieldHovered,
                    )
                    .padding(start = startPad, end = endPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (leadingContent != null) {
                    Box(contentAlignment = Alignment.Center) {
                        leadingContent()
                    }
                } else {
                    Image(
                        imageVector = GlassIcons.Search,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                        colorFilter = ColorFilter.tint(colors.textMuted),
                    )
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isEmpty()) {
                        BasicText(
                            text = placeholder,
                            maxLines = 1,
                            style = GlassTheme.typography.body.copy(
                                color = colors.textMuted,
                                fontSize = size.fontSize,
                            ),
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = GlassTheme.typography.body.copy(
                            color = colors.text,
                            fontSize = size.fontSize,
                        ),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                    )
                }

                AnimatedVisibility(
                    visible = clearable && query.isNotEmpty(),
                    enter = fadeIn() + scaleIn(initialScale = 0.7f),
                    exit = fadeOut() + scaleOut(targetScale = 0.7f),
                ) {
                    val clearInteraction = remember { MutableInteractionSource() }
                    val clearHovered by clearInteraction.collectIsHoveredAsState()
                    val clearBg by animateColorAsState(
                        targetValue = if (clearHovered) {
                            if (colors.isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.12f)
                        } else {
                            colors.well
                        },
                        animationSpec = GlassSprings.press(),
                        label = "searchClearBg",
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(clearBg, CircleShape)
                            .hoverable(clearInteraction)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(
                                interactionSource = clearInteraction,
                                indication = null,
                            ) { onQueryChange("") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            imageVector = GlassIcons.Close,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(12.dp),
                            colorFilter = ColorFilter.tint(if (clearHovered) colors.text else colors.textMuted),
                        )
                    }
                }

                if (trailingContent != null) {
                    Box(contentAlignment = Alignment.Center) {
                        trailingContent()
                    }
                }
            }
        }

        // Empty-state budding layer droplets
        AnimatedVisibility(
            visible = query.isEmpty() && layers.isNotEmpty(),
            enter = fadeIn(GlassSprings.droplet()) + expandVertically(GlassSprings.droplet()),
            exit = fadeOut(GlassSprings.droplet()) + shrinkVertically(GlassSprings.droplet()),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                layers.forEach { layer ->
                    val active = layer == selectedLayer
                    val chipInteraction = remember(layer) { MutableInteractionSource() }
                    val chipHovered by chipInteraction.collectIsHoveredAsState()
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .hoverable(chipInteraction)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .liquidGlass(
                                shape = CircleShape,
                                surface = surface,
                                material = if (active) GlassMaterial.Tinted else GlassMaterial.Clear,
                                tintColor = if (active) colors.accentVibrant else null,
                                isHovered = chipHovered,
                            )
                            .clickable(
                                interactionSource = chipInteraction,
                                indication = null,
                            ) { onLayerSelect?.invoke(layer) }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = layer,
                            style = GlassTheme.typography.caption.copy(
                                color = if (active) Color.White else colors.text,
                                fontWeight = FontWeight.Medium,
                            ),
                        )
                    }
                }
            }
        }

        // Unfolding results glass card
        AnimatedVisibility(
            visible = query.isNotEmpty() && results.isNotEmpty(),
            enter = fadeIn(GlassSprings.popup()) + expandVertically(GlassSprings.popup()),
            exit = fadeOut(GlassSprings.popup()) + shrinkVertically(GlassSprings.popup()),
        ) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                surface = GlassSurface.Frosted,
                cornerRadius = 24.dp,
                isFloating = true,
                contentPadding = PaddingValues(vertical = 6.dp, horizontal = 6.dp),
            ) {
                results.forEach { item ->
                    val rowInteraction = remember(item.id) { MutableInteractionSource() }
                    val rowHovered by rowInteraction.collectIsHoveredAsState()
                    val rowBg by animateColorAsState(
                        targetValue = if (rowHovered) {
                            if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFF007AFF).copy(alpha = 0.08f)
                        } else {
                            Color.Transparent
                        },
                        animationSpec = GlassSprings.press(),
                        label = "searchRowBg",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(rowBg, RoundedCornerShape(16.dp))
                            .hoverable(rowInteraction)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(
                                interactionSource = rowInteraction,
                                indication = null,
                            ) { onResultClick?.invoke(item) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            BasicText(
                                text = item.title,
                                style = GlassTheme.typography.label.copy(color = colors.text),
                            )
                            if (item.subtitle != null) {
                                BasicText(
                                    text = item.subtitle,
                                    style = GlassTheme.typography.caption.copy(color = colors.textMuted),
                                )
                            }
                        }
                        BasicText(
                            text = item.layer,
                            style = GlassTheme.typography.micro.copy(color = colors.textSubtle),
                        )
                    }
                }
            }
        }
    }
}
