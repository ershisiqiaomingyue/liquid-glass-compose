package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

@Immutable
data class GlassAccordionItem(
    val id: String,
    val title: String,
    val content: String = "",
    val leadingIcon: ImageVector? = null,
    val subtitle: String? = null,
    val badgeText: String? = null,
    val bodyContent: (@Composable () -> Unit)? = null,
)

/**
 * Part — stack of glass pills that each open elastically into a card while parting siblings.
 */
@Composable
fun GlassAccordion(
    items: List<GlassAccordionItem>,
    expandedId: String?,
    onExpandedChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    size: GlassSize = GlassSize.Md,
    surface: GlassSurface = GlassTheme.surface,
) {
    val colors = GlassTheme.colors
    val hPad = when (size) {
        GlassSize.Sm -> 14.dp
        GlassSize.Md -> 18.dp
        GlassSize.Lg -> 20.dp
        GlassSize.Xl -> 24.dp
    }
    val vPad = when (size) {
        GlassSize.Sm -> 10.dp
        GlassSize.Md -> 14.dp
        GlassSize.Lg -> 16.dp
        GlassSize.Xl -> 20.dp
    }
    val titleSize = when (size) {
        GlassSize.Sm -> 13.sp
        GlassSize.Md -> 14.sp
        GlassSize.Lg -> 15.sp
        GlassSize.Xl -> 17.sp
    }
    val bodySize = when (size) {
        GlassSize.Sm -> 12.sp
        GlassSize.Md -> 13.sp
        GlassSize.Lg -> 14.sp
        GlassSize.Xl -> 15.sp
    }
    val iconSize = when (size) {
        GlassSize.Sm -> 15.dp
        GlassSize.Md -> 17.dp
        GlassSize.Lg -> 19.dp
        GlassSize.Xl -> 21.dp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.forEach { item ->
            val expanded = item.id == expandedId
            val accInteraction = remember(item.id) { MutableInteractionSource() }
            val accHovered by accInteraction.collectIsHoveredAsState()
            val corner by animateDpAsState(
                targetValue = if (expanded) 24.dp else 20.dp,
                animationSpec = GlassSprings.popup(),
                label = "accordionCorner",
            )
            val rot by animateFloatAsState(
                targetValue = if (expanded) 180f else 0f,
                animationSpec = GlassSprings.press(),
                label = "accordionChevron",
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .hoverable(accInteraction)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .liquidGlass(
                        shape = RoundedCornerShape(corner),
                        surface = if (expanded) GlassSurface.Frosted else surface,
                        material = GlassMaterial.Clear,
                        isHovered = accHovered,
                    )
                    .clickable(
                        interactionSource = accInteraction,
                        indication = null,
                    ) { onExpandedChange(if (expanded) null else item.id) }
                    .padding(horizontal = hPad, vertical = vPad),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (item.leadingIcon != null) {
                        Image(
                            imageVector = item.leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(iconSize),
                            colorFilter = ColorFilter.tint(if (expanded) colors.accent else colors.textMuted),
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        BasicText(
                            text = item.title,
                            style = GlassTheme.typography.label.copy(
                                color = colors.text,
                                fontSize = titleSize,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                        if (item.subtitle != null) {
                            BasicText(
                                text = item.subtitle,
                                style = GlassTheme.typography.caption.copy(
                                    color = colors.textMuted,
                                    fontSize = 11.sp,
                                ),
                            )
                        }
                    }
                    if (item.badgeText != null) {
                        GlassBadge(
                            text = item.badgeText,
                            size = GlassBadgeSize.Sm,
                        )
                    }
                    Image(
                        imageVector = GlassIcons.ChevronDown,
                        contentDescription = null,
                        modifier = Modifier
                            .size(16.dp)
                            .rotate(rot),
                        colorFilter = ColorFilter.tint(colors.textMuted),
                    )
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = expandVertically(GlassSprings.popup()) + fadeIn(GlassSprings.popup()),
                    exit = shrinkVertically(GlassSprings.popup()) + fadeOut(GlassSprings.popup()),
                ) {
                    if (item.bodyContent != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                        ) {
                            item.bodyContent.invoke()
                        }
                    } else if (item.content.isNotEmpty()) {
                        BasicText(
                            text = item.content,
                            modifier = Modifier.padding(top = 10.dp),
                            style = GlassTheme.typography.body.copy(
                                color = colors.textMuted,
                                fontSize = bodySize,
                            ),
                        )
                    }
                }
            }
        }
    }
}
