package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass
import kotlin.math.roundToInt

/**
 * Travel — segmented control whose selection travels as a physical Liquid Glass lens.
 * Directly matches screenshot 2 (`Day | Week | Month | Year`).
 * Supports tap selection and smooth horizontal drag scrubbing.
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
    if (options.isEmpty()) return
    val colors = GlassTheme.colors
    val density = LocalDensity.current

    val trackHeight = when (size) {
        GlassSize.Sm -> 36.dp
        GlassSize.Md -> 40.dp
        GlassSize.Lg -> 48.dp
        GlassSize.Xl -> 56.dp
    }
    val innerPad = 4.dp

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

    val targetIndex = if (isDragging) dragFraction else selectedIndex.toFloat()
    val animatedIndex by animateFloatAsState(
        targetValue = targetIndex.coerceIn(0f, (options.size - 1).toFloat()),
        animationSpec = GlassSprings.lensTravel(),
        label = "glassTabLensIndex",
    )
    val lensScaleY by animateFloatAsState(
        targetValue = if (isDragging) 1.08f else 1f,
        animationSpec = GlassSprings.wobbleY(),
        label = "glassTabLensScaleY",
    )
    val lensScaleX by animateFloatAsState(
        targetValue = if (isDragging) 1.05f else 1f,
        animationSpec = GlassSprings.wobbleX(),
        label = "glassTabLensScaleX",
    )

    val isLiquidLens = isDragging || surface == GlassSurface.Liquid
    val pillColor = if (surface == GlassSurface.Liquid) {
        if (colors.isDark) Color(0xFF3A3C42) else Color.White
    } else {
        colors.tabHighlight
    }

    BoxWithConstraints(
        modifier = modifier
            .height(trackHeight)
            .liquidGlass(
                shape = CircleShape,
                surface = surface,
                material = GlassMaterial.Clear,
                isPressed = isDragging,
            )
            .padding(innerPad),
    ) {
        val segmentWidth = maxWidth / options.size
        val segmentWidthPx = with(density) { segmentWidth.toPx() }.coerceAtLeast(1f)
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * animatedIndex,
            animationSpec = GlassSprings.lensTravel(),
            label = "glassTabOffset",
        )

        // Travelling lens pill
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = lensScaleX
                    scaleY = lensScaleY
                }
                .then(
                    if (isLiquidLens) {
                        Modifier.liquidGlass(
                            shape = CircleShape,
                            surface = GlassSurface.Liquid,
                            material = GlassMaterial.Clear,
                            tintColor = if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.35f),
                            isPressed = isDragging,
                        )
                    } else {
                        Modifier
                            .clip(CircleShape)
                            .background(pillColor, CircleShape)
                    },
                ),
        )

        // Labels + drag scrubbing overlay
        Row(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(options.size, segmentWidthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            dragFraction = (startOffset.x / segmentWidthPx - 0.5f)
                                .coerceIn(0f, (options.size - 1).toFloat())
                        },
                        onDragEnd = {
                            val snapped = dragFraction.roundToInt().coerceIn(0, options.size - 1)
                            isDragging = false
                            onSelectedIndexChange(snapped)
                        },
                        onDragCancel = {
                            isDragging = false
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            dragFraction = (dragFraction + dragAmount / segmentWidthPx)
                                .coerceIn(-0.12f, options.size - 0.88f)
                        },
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                val segInteraction = remember(index) { MutableInteractionSource() }
                val segHovered by segInteraction.collectIsHoveredAsState()
                val hoverBg by animateColorAsState(
                    targetValue = if (!isSelected && segHovered) {
                        if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.045f)
                    } else {
                        Color.Transparent
                    },
                    animationSpec = GlassSprings.press(),
                    label = "tabSegHoverBg",
                )
                val textColor by animateColorAsState(
                    targetValue = when {
                        isSelected -> colors.text
                        segHovered -> colors.text.copy(alpha = 0.86f)
                        else -> colors.textMuted
                    },
                    animationSpec = GlassSprings.press(),
                    label = "tabSegTextColor",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(hoverBg, CircleShape)
                        .hoverable(segInteraction)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(
                            interactionSource = segInteraction,
                            indication = null,
                        ) {
                            onSelectedIndexChange(index)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    BasicText(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = GlassTheme.typography.label.copy(
                            color = textColor,
                            fontSize = size.fontSize,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                    )
                }
            }
        }
    }
}
