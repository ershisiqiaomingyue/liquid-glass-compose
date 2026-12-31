package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass
import kotlin.math.roundToInt

/**
 * Type — frosted Liquid Glass text field with full [GlassSize] scaling and arbitrary
 * [leadingContent] / [trailingContent] composable slots (e.g. attach, voice, send buttons).
 * When text is entered and [clearable] is true, a clear droplet pinches off the trailing end.
 * Setting [errorText] shakes the field horizontally and reveals the error message underneath.
 */
@Composable
fun GlassInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    size: GlassSize = GlassSize.Lg,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    clearable: Boolean = true,
    errorText: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    enabled: Boolean = true,
    surface: GlassSurface = GlassTheme.surface,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    focusRequester: FocusRequester? = null,
    trailingIcon: ImageVector? = null,
) {
    val colors = GlassTheme.colors
    var focused by remember { mutableStateOf(false) }
    val fieldInteraction = remember { MutableInteractionSource() }
    val fieldHovered by fieldInteraction.collectIsHoveredAsState()
    val shakeOffset = remember { Animatable(0f) }
    val resolvedFocusRequester = focusRequester ?: remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusBorderColor by animateColorAsState(
        targetValue = when {
            !errorText.isNullOrBlank() -> colors.danger.copy(alpha = 0.78f)
            focused -> colors.accent.copy(alpha = 0.72f)
            else -> Color.Transparent
        },
        animationSpec = GlassSprings.press(),
        label = "glassInputFocusBorder",
    )

    val startPad = if (leadingContent != null) 6.dp else (size.horizontalPadding * 0.78f).coerceAtLeast(12.dp)
    val endPad = if (trailingContent != null) 6.dp else (size.horizontalPadding * 0.78f).coerceAtLeast(12.dp)

    LaunchedEffect(focused) {
        if (focused) keyboardController?.show()
    }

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
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = singleLine,
                maxLines = maxLines,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                visualTransformation = visualTransformation,
                textStyle = GlassTheme.typography.body.copy(
                    color = colors.text,
                    fontSize = size.fontSize,
                ),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(resolvedFocusRequester)
                    .onFocusChanged { focused = it.isFocused },
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(size.height)
                            .hoverable(fieldInteraction, enabled = enabled)
                            .liquidGlass(
                                shape = CircleShape,
                                surface = surface,
                                material = GlassMaterial.Clear,
                                isPressed = false,
                                isHovered = fieldHovered && enabled,
                                borderAlphaMultiplier = if (!errorText.isNullOrBlank()) 1.4f else 1f,
                            )
                            .border(
                                width = if (focused || !errorText.isNullOrBlank()) 1.35.dp else 0.dp,
                                color = focusBorderColor,
                                shape = CircleShape,
                            )
                            .padding(start = startPad, end = endPad),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GlassIconSlot(leadingIcon, size, leadingContent)

                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                BasicText(
                                    text = placeholder,
                                    maxLines = 1,
                                    style = GlassTheme.typography.body.copy(
                                        color = colors.textMuted,
                                        fontSize = size.fontSize,
                                    ),
                                )
                            }
                            innerTextField()
                        }

                        GlassIconSlot(trailingIcon, size, trailingContent)
                    }
                },
            )

            // Pinch-off clear droplet button
            AnimatedVisibility(
                visible = clearable && value.isNotEmpty() && enabled,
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
                        .size(size.height)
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
                    GlassIconImage(
                        imageVector = GlassTheme.icons.clear,
                        contentDescription = "Clear",
                        modifier = Modifier.size((size.iconSize * 0.9f).coerceAtLeast(13.dp)),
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
