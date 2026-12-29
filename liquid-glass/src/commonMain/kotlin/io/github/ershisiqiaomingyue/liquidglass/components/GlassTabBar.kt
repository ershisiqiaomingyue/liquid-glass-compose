package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass
import kotlin.math.roundToInt

@Immutable
data class GlassTabBarItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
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
) {
    if (items.isEmpty()) return
    val colors = GlassTheme.colors
    val density = LocalDensity.current

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

    val target = if (isDragging) dragFraction else selectedIndex.toFloat()
    val animatedIndex by animateFloatAsState(
        targetValue = target.coerceIn(0f, (items.size - 1).toFloat()),
        animationSpec = GlassSprings.lensTravel(),
        label = "tabBarIndex",
    )
    val lensLift by animateFloatAsState(
        targetValue = if (isDragging) 1.09f else 1f,
        animationSpec = GlassSprings.wobbleX(),
        label = "tabBarLensLift",
    )
    val barScale by animateFloatAsState(
        targetValue = if (isDragging) 1.018f else 1f,
        animationSpec = GlassSprings.press(),
        label = "tabBarScale",
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingContent != null) {
            leadingContent()
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(height)
                .graphicsLayer {
                    scaleX = barScale
                    scaleY = barScale
                }
                .liquidGlass(
                    shape = CircleShape,
                    surface = surface,
                    material = GlassMaterial.Clear,
                    isFloating = true,
                    isPressed = isDragging,
                )
                .padding(5.dp),
        ) {
            val itemWidth = maxWidth / items.size
            val itemWidthPx = with(density) { itemWidth.toPx() }.coerceAtLeast(1f)
            val lensOffset by animateDpAsState(
                targetValue = itemWidth * animatedIndex,
                animationSpec = GlassSprings.lensTravel(),
                label = "tabBarOffset",
            )

            Box(
                modifier = Modifier
                    .offset(x = lensOffset)
                    .width(itemWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = lensLift
                        scaleY = lensLift
                    }
                    .then(
                        if (isDragging || surface == GlassSurface.Liquid) {
                            Modifier.liquidGlass(
                                shape = CircleShape,
                                surface = GlassSurface.Liquid,
                                material = GlassMaterial.Clear,
                                tintColor = if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.42f),
                                isPressed = isDragging,
                            )
                        } else {
                            Modifier
                                .clip(CircleShape)
                                .background(colors.tabHighlight, CircleShape)
                        },
                    ),
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(items.size, itemWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { start ->
                                isDragging = true
                                dragFraction = (start.x / itemWidthPx - 0.5f)
                                    .coerceIn(0f, (items.size - 1).toFloat())
                            },
                            onDragEnd = {
                                val targetIdx = dragFraction.roundToInt().coerceIn(0, items.size - 1)
                                isDragging = false
                                onSelectedIndexChange(targetIdx)
                            },
                            onDragCancel = { isDragging = false },
                            onHorizontalDrag = { _, dragAmount ->
                                dragFraction = (dragFraction + dragAmount / itemWidthPx)
                                    .coerceIn(-0.1f, items.size - 0.9f)
                            },
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { idx, item ->
                    val selected = idx == selectedIndex
                    val tabInteraction = remember(item.id) { MutableInteractionSource() }
                    val tabHovered by tabInteraction.collectIsHoveredAsState()
                    val hoverBg by animateColorAsState(
                        targetValue = if (!selected && tabHovered) {
                            if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.045f)
                        } else {
                            Color.Transparent
                        },
                        animationSpec = GlassSprings.press(),
                        label = "tabBarHoverBg",
                    )
                    val tint by animateColorAsState(
                        targetValue = when {
                            selected -> accentColor
                            tabHovered -> colors.text
                            else -> colors.textMuted
                        },
                        label = "tabBarTint",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(hoverBg, CircleShape)
                            .hoverable(tabInteraction)
                            .pointerHoverIcon(PointerIcon.Hand)
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = null,
                            ) { onSelectedIndexChange(idx) },
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box {
                            Image(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(21.dp),
                                colorFilter = ColorFilter.tint(tint),
                            )
                            if (item.badgeCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 7.dp, y = (-4).dp)
                                        .height(15.dp)
                                        .background(colors.danger, CircleShape)
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BasicText(
                                        text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                                        style = GlassTheme.typography.micro.copy(
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                }
                            }
                        }
                        BasicText(
                            text = item.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp),
                            style = GlassTheme.typography.micro.copy(
                                color = tint,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                        )
                    }
                }
            }
        }

        if (trailingContent != null) {
            trailingContent()
        }
    }
}
