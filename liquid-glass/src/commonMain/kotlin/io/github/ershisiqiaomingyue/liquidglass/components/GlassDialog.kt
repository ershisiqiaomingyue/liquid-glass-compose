package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

/**
 * Rise — 1:1 frosted Liquid Glass modal dialog matching the reference `Rename Board` dialog:
 *  - Compact max width (`380.dp`) with generous `34.dp` continuous corners
 *  - Creamy high-frost surface (`frostAmount = 0.84f`) so underlying text never bleeds harshly
 *  - Equal-width 50/50 pill action row via [GlassDialogButton]
 *  - Optional recessed pill input via [GlassDialogTextField]
 */
@Composable
fun GlassDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    maxWidth: Dp = 380.dp,
    actions: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    if (!visible) return
    val colors = GlassTheme.colors
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val scale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.88f,
        animationSpec = GlassSprings.popup(),
        label = "dialogScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = GlassSprings.press(),
        label = "dialogAlpha",
    )

    val scrimAlpha = if (colors.isDark) 0.50f else 0.24f
    val dialogTint = if (colors.isDark) {
        Color(0xFF222429).copy(alpha = 0.92f)
    } else {
        Color(0xFFF3F4F7).copy(alpha = 0.90f)
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = scrimAlpha * alpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            GlassCard(
                modifier = modifier
                    // IMPORTANT: widthIn BEFORE fillMaxWidth so the dialog stays compact on desktop!
                    .widthIn(max = maxWidth)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                surface = GlassSurface.Frosted,
                frostAmount = 0.84f,
                tintColor = dialogTint,
                cornerRadius = 34.dp,
                isFloating = true,
                contentPadding = PaddingValues(24.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    BasicText(
                        text = title,
                        style = GlassTheme.typography.title.copy(
                            color = colors.text,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.3).sp,
                        ),
                    )
                    if (description != null) {
                        BasicText(
                            text = description,
                            style = GlassTheme.typography.body.copy(
                                color = colors.textMuted,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            ),
                        )
                    }
                }
                if (content != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        content = content,
                    )
                }
                if (actions != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                }
            }
        }
    }
}

/**
 * Recessed pill text field designed to sit cleanly inside a [GlassDialog]
 * without double borders or excessive drop shadows.
 */
@Composable
fun GlassDialogTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    size: GlassSize = GlassSize.Lg,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val colors = GlassTheme.colors
    var focused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    val fieldHeight = when (size) {
        GlassSize.Sm -> 36.dp
        GlassSize.Md -> 42.dp
        GlassSize.Lg -> 48.dp
        GlassSize.Xl -> 56.dp
    }
    val horizontalPad = when (size) {
        GlassSize.Sm -> 12.dp
        GlassSize.Md -> 14.dp
        GlassSize.Lg -> 18.dp
        GlassSize.Xl -> 22.dp
    }
    val fontSize = when (size) {
        GlassSize.Sm -> 13.sp
        GlassSize.Md -> 14.sp
        GlassSize.Lg -> 15.sp
        GlassSize.Xl -> 17.sp
    }
    val iconSize = when (size) {
        GlassSize.Sm -> 15.dp
        GlassSize.Md -> 16.dp
        GlassSize.Lg -> 18.dp
        GlassSize.Xl -> 20.dp
    }

    val wellColor by animateColorAsState(
        targetValue = when {
            focused -> if (colors.isDark) Color.White.copy(alpha = 0.13f) else Color.Black.copy(alpha = 0.085f)
            hovered -> if (colors.isDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.08f)
            else -> if (colors.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.068f)
        },
        animationSpec = GlassSprings.press(),
        label = "dialogInputWell",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            focused -> colors.accent.copy(alpha = 0.55f)
            else -> Color.Transparent
        },
        animationSpec = GlassSprings.press(),
        label = "dialogInputBorder",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(fieldHeight)
            .clip(CircleShape)
            .background(wellColor, CircleShape)
            .border(width = 1.25.dp, color = borderColor, shape = CircleShape)
            .hoverable(interactionSource)
            .padding(
                start = if (leadingContent != null) 8.dp else horizontalPad,
                end = if (trailingContent != null) 8.dp else horizontalPad,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when {
            leadingContent != null -> leadingContent()
            leadingIcon != null -> Image(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(iconSize),
                colorFilter = ColorFilter.tint(colors.textMuted),
            )
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                BasicText(
                    text = placeholder,
                    style = GlassTheme.typography.body.copy(
                        color = colors.textMuted,
                        fontSize = fontSize,
                    ),
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = GlassTheme.typography.body.copy(
                    color = colors.text,
                    fontSize = fontSize,
                ),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focused = it.isFocused },
            )
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}

/**
 * Equal-height `48.dp` capsule action button for [GlassDialog]'s bottom row:
 *  - `primary = true`: vibrant iOS blue pill with white label (`Save`)
 *  - `destructive = true`: vibrant red pill with white label (`Delete`)
 *  - default: recessed soft neutral pill (`Cancel`)
 */
@Composable
fun GlassDialogButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val baseBg = when {
        destructive -> colors.danger
        primary -> colors.accentVibrant
        colors.isDark -> Color.White.copy(alpha = 0.12f)
        else -> Color.Black.copy(alpha = 0.085f)
    }
    val overlayColor = when {
        !enabled -> Color.Transparent
        pressed -> if (primary || destructive) Color.Black.copy(alpha = 0.14f) else if (colors.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.07f)
        hovered -> if (primary || destructive) Color.White.copy(alpha = 0.14f) else if (colors.isDark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.045f)
        else -> Color.Transparent
    }
    val fg = when {
        primary || destructive -> Color.White
        else -> colors.text
    }
    val scale by animateFloatAsState(
        targetValue = when {
            !enabled -> 1f
            pressed -> 0.96f
            hovered -> 1.02f
            else -> 1f
        },
        animationSpec = GlassSprings.wobbleX(),
        label = "dialogBtnScale",
    )

    Box(
        modifier = modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(CircleShape)
            .background(baseBg, CircleShape)
            .background(overlayColor, CircleShape)
            .then(
                if (primary || destructive) {
                    Modifier.background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                        ),
                        shape = CircleShape,
                    )
                } else {
                    Modifier
                },
            )
            .hoverable(interactionSource, enabled = enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = text,
            style = GlassTheme.typography.label.copy(
                color = fg,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}
