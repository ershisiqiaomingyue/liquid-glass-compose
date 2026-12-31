package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassLensTrack
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

@Immutable
data class GlassTabBarItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
    /** A menu trigger remains an actionable button even when its indicator is selected. */
    val isAction: Boolean = false,
)

/**
 * Navigate — floating capsule tab bar with customizable [height] and optional
 * [leadingContent] / [trailingContent] flanking slots (e.g. a floating compose or search button).
 */
@Composable
fun GlassTabBar(
    items: List<GlassTabBarItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    surface: GlassSurface = GlassTheme.surface,
    accentColor: Color = GlassTheme.colors.accentVibrant,
    onReselect: ((Int) -> Unit)? = null,
) {
    if (items.isEmpty()) return
    val colors = GlassTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingContent?.invoke()
        GlassLensTrack(
            items.size, selectedIndex, onSelectedIndexChange, Modifier.weight(1f),
            height, 5.dp, surface, floating = true, onReselect = onReselect,
            isAction = { items[it].isAction },
        ) { index, selected, iconPulse ->
            val item = items[index]
            val tint by animateColorAsState(
                if (selected) accentColor else colors.textMuted, label = "tabBarTint",
            )
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    GlassIconImage(item.icon, null, Modifier.size(21.dp), animationKey = iconPulse)
                    if (item.badgeCount > 0) {
                        GlassTabBadge(item.badgeCount, Modifier.align(Alignment.TopEnd).offset(x = 7.dp, y = (-4).dp))
                    }
                }
                BasicText(
                    text = item.label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                    style = GlassTheme.typography.micro.copy(
                        color = tint, fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                )
            }
        }
        trailingContent?.invoke()
    }
}
