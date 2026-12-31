package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassLensTrack
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import kotlin.jvm.JvmName

@Immutable
data class GlassTabItem(
    val id: String,
    val label: String,
    val icon: ImageVector? = null,
    val badgeCount: Int = 0,
)

/**
 * Travel — segmented control with string labels (`Day | Week | Month | Year`).
 */
@Composable
fun GlassTabs(
    options: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    size: GlassSize = GlassSize.Md,
    surface: GlassSurface = GlassTheme.surface,
) {
    val items = remember(options) {
        options.mapIndexed { idx, label -> GlassTabItem(id = "${idx}_$label", label = label) }
    }
    GlassTabs(
        items = items,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = onSelectedIndexChange,
        modifier = modifier,
        size = size,
        surface = surface,
    )
}

/**
 * Travel — rich segmented control supporting icons and badge counts per tab.
 */
@JvmName("GlassTabsWithItems")
@Composable
fun GlassTabs(
    items: List<GlassTabItem>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    size: GlassSize = GlassSize.Md,
    surface: GlassSurface = GlassTheme.surface,
) {
    if (items.isEmpty()) return
    val colors = GlassTheme.colors

    val height = when (size) {
        GlassSize.Sm -> 36.dp
        GlassSize.Md -> 40.dp
        GlassSize.Lg -> 48.dp
        GlassSize.Xl -> 56.dp
    }
    val style = GlassTheme.typography.label.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = when (size) {
            GlassSize.Sm -> 12.sp
            GlassSize.Md -> 13.sp
            GlassSize.Lg -> 14.sp
            GlassSize.Xl -> 16.sp
        },
    )
    // Inline segments hug their text. Tab bars use equal hit targets, independent of labels.
    val measurer = rememberTextMeasurer(cacheSize = items.size.coerceAtMost(32))
    val density = LocalDensity.current
    val weights = remember(items, measurer, style, size, density) {
        val side = when (size) {
            GlassSize.Sm -> 12.dp
            GlassSize.Md -> 14.dp
            GlassSize.Lg -> 16.dp
            GlassSize.Xl -> 18.dp
        }
        with(density) {
            items.map { item ->
                val textWidth = measurer.measure(item.label, style, maxLines = 1, softWrap = false).size.width
                val icon = if (item.icon != null) size.iconSize + 5.dp else 0.dp
                val badge = if (item.badgeCount > 0) 24.dp else 0.dp
                textWidth + (side * 2 + icon + badge + 4.dp).toPx()
            }
        }
    }
    val liquid = surface == GlassSurface.Liquid
    val highlight = if (liquid) {
        if (colors.isDark) Color(0xFF404040) else Color.White
    } else colors.tabHighlight
    GlassLensTrack(
        items.size, selectedIndex, onSelectedIndexChange, modifier, height, 4.dp,
        surface, highlight = highlight, weights = weights,
    ) { index, selected, iconPulse ->
        val item = items[index]
        val textColor = when {
            liquid && !selected -> colors.textMuted
            colors.isDark -> Color.White
            else -> colors.text
        }
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (item.icon != null) {
                GlassIconImage(
                    imageVector = item.icon, contentDescription = null,
                    modifier = Modifier.size((size.iconSize * .9f).coerceAtLeast(13.dp)),
                    animationKey = iconPulse,
                )
            }
            BasicText(
                text = item.label, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
                style = style.copy(color = textColor),
            )
            if (item.badgeCount > 0) GlassTabBadge(item.badgeCount)
        }
    }
}

@Composable
internal fun GlassTabBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.height(15.dp).background(GlassTheme.colors.danger, CircleShape).padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = if (count > 99) "99+" else count.toString(),
            style = GlassTheme.typography.micro.copy(
                color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
            ),
        )
    }
}
