package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass
import kotlin.math.roundToInt

/**
 * Type — frosted Liquid Glass text field matching screenshot 7 (`Email / you@example.com`).
 * When text is entered, a clear droplet pinches off the trailing end; clearing melts it back.
 * Setting [errorText] shakes the field horizontally and reveals the error message underneath.
 */
@Composable
fun GlassInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    errorText: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    surface: GlassSurface = GlassTheme.surface,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val colors = GlassTheme.colors
    var focused by remember { mutableStateOf(false) }
    val fieldInteraction = remember { MutableInteractionSource() }
    val fieldHovered by fieldInteraction.collectIsHoveredAsState()
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(errorText) {
        if (!errorText.isNullOrBlank()) {
            val pattern = listOf(-12f, 12f, -8f, 8f, -4f, 4f, 0f)
            pattern.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 48))
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .hoverable(fieldInteraction, enabled = enabled)
                    .liquidGlass(
                        shape = CircleShape,
                        surface = surface,
                        material = GlassMaterial.Clear,
                        isPressed = focused,
                        isHovered = fieldHovered && enabled,
                        borderAlphaMultiplier = if (!errorText.isNullOrBlank()) 1.6f else if (focused) 1.35f else 1f,
                    )
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (leadingIcon != null) {
                    Image(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        colorFilter = ColorFilter.tint(if (focused) colors.accent else colors.textMuted),
                    )
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        BasicText(
                            text = placeholder,
                            style = GlassTheme.typography.body.copy(
                                color = colors.textMuted,
                                fontSize = 15.sp,
                            ),
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        singleLine = singleLine,
                        visualTransformation = visualTransformation,
                        textStyle = GlassTheme.typography.body.copy(
                            color = colors.text,
                            fontSize = 15.sp,
                        ),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { focused = it.isFocused },
                    )
                }
            }

            // Pinch-off clear droplet button
            AnimatedVisibility(
                visible = value.isNotEmpty() && enabled,
                enter = slideInHorizontally(GlassSprings.droplet()) { -it / 2 } +
                    scaleIn(GlassSprings.droplet(), initialScale = 0.55f) +
                    fadeIn(GlassSprings.droplet()),
                exit = slideOutHorizontally(GlassSprings.droplet()) { -it / 2 } +
                    scaleOut(GlassSprings.droplet(), targetScale = 0.55f) +
                    fadeOut(GlassSprings.droplet()),
            ) {
                val clearInteraction = remember { MutableInteractionSource() }
                val clearHovered by clearInteraction.collectIsHoveredAsState()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .hoverable(clearInteraction)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .liquidGlass(
                            shape = CircleShape,
                            surface = surface,
                            material = GlassMaterial.Clear,
                            isHovered = clearHovered,
                        )
                        .clickable(
                            interactionSource = clearInteraction,
                            indication = null,
                            role = Role.Button,
                        ) { onValueChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        imageVector = GlassIcons.Close,
                        contentDescription = "Clear",
                        modifier = Modifier.size(16.dp),
                        colorFilter = ColorFilter.tint(if (clearHovered) colors.text else colors.textMuted),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !errorText.isNullOrBlank(),
            enter = fadeIn(GlassSprings.press()),
            exit = fadeOut(GlassSprings.press()),
        ) {
            BasicText(
                text = errorText.orEmpty(),
                modifier = Modifier.padding(start = 12.dp),
                style = GlassTheme.typography.caption.copy(color = colors.danger),
            )
        }
    }
}
