package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Wheel — drum-style date/time picker with a central Liquid Glass selection lens bar.
 */
@Composable
fun GlassDateReel(
    hours: Int,
    minutes: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Reminder Time",
) {
    val colors = GlassTheme.colors
    val hourList = remember { (0..23).map { it.toString().padStart(2, '0') } }
    val minList = remember { (0..59).map { it.toString().padStart(2, '0') } }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        surface = GlassSurface.Frosted,
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        BasicText(
            text = label,
            modifier = Modifier.padding(bottom = 10.dp),
            style = GlassTheme.typography.label.copy(color = colors.textMuted, fontSize = 12.sp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Central selection glass lens
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .liquidGlass(
                        shape = CircleShape,
                        surface = GlassSurface.Liquid,
                        material = GlassMaterial.Clear,
                    ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ReelColumn(
                    items = hourList,
                    selectedIndex = hours.coerceIn(0, 23),
                    onSelect = { onTimeChange(it, minutes) },
                    modifier = Modifier.weight(1f),
                )
                BasicText(
                    text = ":",
                    style = GlassTheme.typography.title.copy(color = colors.text, fontWeight = FontWeight.SemiBold),
                )
                ReelColumn(
                    items = minList,
                    selectedIndex = minutes.coerceIn(0, 59),
                    onSelect = { onTimeChange(hours, it) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ReelColumn(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = GlassTheme.colors
    // A reel placed in a lazy parent can leave and re-enter composition repeatedly.
    // Its initial position already represents the selection, so only animate changes.
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedIndex) {
        if (listState.firstVisibleItemIndex != selectedIndex || listState.firstVisibleItemScrollOffset != 0) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.height(144.dp),
        contentPadding = PaddingValues(vertical = 52.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        itemsIndexed(items, key = { _, value -> value }) { index, value ->
            val distance = abs(index - selectedIndex)
            val rowInteraction = remember(index) { MutableInteractionSource() }
            val rowHovered by rowInteraction.collectIsHoveredAsState()
            val rowBg by animateColorAsState(
                targetValue = if (rowHovered && distance != 0) {
                    if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.045f)
                } else {
                    Color.Transparent
                },
                label = "reelRowBg",
            )
            val alpha = when {
                distance == 0 -> 1f
                rowHovered -> 0.85f
                distance == 1 -> 0.55f
                else -> 0.25f
            }
            Box(
                modifier = Modifier
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(rowBg, CircleShape)
                    .hoverable(rowInteraction)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .clickable(
                        interactionSource = rowInteraction,
                        indication = null,
                    ) {
                        onSelect(index)
                        if (index == selectedIndex) scope.launch { listState.animateScrollToItem(index) }
                    }
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    text = value,
                    modifier = Modifier.alpha(alpha),
                    style = GlassTheme.typography.title.copy(
                        color = if (distance == 0) colors.text else colors.textMuted,
                        fontSize = if (distance == 0) 20.sp else 16.sp,
                        fontWeight = if (distance == 0) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                )
            }
        }
    }
}
