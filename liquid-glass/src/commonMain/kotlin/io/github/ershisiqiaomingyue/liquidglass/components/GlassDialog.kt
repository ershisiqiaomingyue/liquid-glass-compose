package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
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
    maxHeight: Dp = 480.dp,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    titleTrailing: (@Composable () -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    content: @Composable (ColumnScope.() -> Unit)? = null,
) {
    if (!visible) return
    val colors = GlassTheme.colors
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val scale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.92f,
        animationSpec = tween(160, easing = LinearOutSlowInEasing),
        label = "dialogScale",
    )
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(92),
        label = "dialogAlpha",
    )

    val scrimAlpha = if (colors.isDark) 0.50f else 0.24f
    val dialogTint = if (colors.isDark) {
        Color(0xFF303033).copy(alpha = 0.92f)
    } else {
        Color(0xFFF3F4F7).copy(alpha = 0.90f)
    }

    val dialogMaxHeight = maxHeight
    val dialogMaxWidth = maxWidth

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = scrimAlpha * alpha))) {
            if (properties.dismissOnClickOutside) {
                Box(Modifier.matchParentSize().clearAndSetSemantics {}
                    .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onDismissRequest))
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                val effectiveMaxHeight = minOf(this.maxHeight * .96f, dialogMaxHeight)
                GlassCard(
                    modifier = modifier
                        // IMPORTANT: widthIn BEFORE fillMaxWidth so the dialog stays compact on desktop!
                        .widthIn(max = dialogMaxWidth)
                        .fillMaxWidth()
                        .heightIn(max = effectiveMaxHeight)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        // Hit-test the card without turning the whole form into an accessible button.
                        .pointerInput(Unit) { detectTapGestures(onTap = {}) },
                    surface = GlassSurface.Frosted,
                    frostAmount = 0.84f,
                    tintColor = dialogTint,
                    cornerRadius = 32.dp,
                    isFloating = true,
                    contentPadding = PaddingValues(top = if (titleTrailing == null) 20.dp else 5.dp, bottom = 20.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = if (titleTrailing == null) 20.dp else 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BasicText(
                            text = title,
                            modifier = Modifier.weight(1f).semantics { heading() },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = GlassTheme.typography.title.copy(
                                color = colors.text,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.3).sp,
                            ),
                        )
                        titleTrailing?.invoke()
                    }
                    if (description != null) {
                        BasicText(
                            text = description,
                            modifier = Modifier.padding(horizontal = 20.dp).padding(top = 6.dp),
                            style = GlassTheme.typography.body.copy(
                                color = colors.textMuted,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                            ),
                        )
                    }
                    if (content != null) {
                        val contentScrollState = rememberScrollState()
                        val hasScroll = contentScrollState.maxValue > 0
                        val trackColor = if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
                        val thumbColor = if (colors.isDark) Color.White.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.24f)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .padding(horizontal = 20.dp)
                                .padding(top = if (titleTrailing == null || description != null) 14.dp else 3.dp)
                                .drawWithContent {
                                    drawContent()
                                    val maxScroll = contentScrollState.maxValue.toFloat()
                                    if (maxScroll > 0f && size.height > 0f) {
                                        val barWidth = 4.dp.toPx()
                                        val marginV = 2.dp.toPx()
                                        val trackH = (size.height - marginV * 2f).coerceAtLeast(1f)
                                        val totalH = size.height + maxScroll
                                        val thumbH = (trackH * (size.height / totalH)).coerceIn(minOf(28.dp.toPx(), trackH), trackH)
                                        val fraction = (contentScrollState.value.toFloat() / maxScroll).coerceIn(0f, 1f)
                                        val barX = size.width - barWidth
                                        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
                                        drawRoundRect(
                                            color = trackColor,
                                            topLeft = Offset(barX, marginV),
                                            size = Size(barWidth, trackH),
                                            cornerRadius = radius,
                                        )
                                        drawRoundRect(
                                            color = thumbColor,
                                            topLeft = Offset(barX, marginV + (trackH - thumbH) * fraction),
                                            size = Size(barWidth, thumbH),
                                            cornerRadius = radius,
                                        )
                                    }
                                },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(contentScrollState)
                                    .padding(end = if (hasScroll) 10.dp else 0.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                content = content,
                            )
                        }
                    }
                    if (actions != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp).padding(top = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            content = actions,
                        )
                    }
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
    selectAllOnOpen: Boolean = false,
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
            focused -> if (colors.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.085f)
            hovered -> if (colors.isDark) Color.White.copy(alpha = 0.11f) else Color.Black.copy(alpha = 0.08f)
            else -> if (colors.isDark) Color.White.copy(alpha = 0.09f) else Color.Black.copy(alpha = 0.068f)
        },
        animationSpec = GlassSprings.press(),
        label = "dialogInputWell",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            focused && !selectAllOnOpen -> colors.accent.copy(alpha = 0.55f)
            else -> Color.Transparent
        },
        animationSpec = GlassSprings.press(),
        label = "dialogInputBorder",
    )
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(focused) {
        if (focused) keyboardController?.show()
    }

    var editor by remember(selectAllOnOpen) {
        mutableStateOf(TextFieldValue(value, if (selectAllOnOpen) TextRange(0, value.length) else TextRange.Zero))
    }
    LaunchedEffect(selectAllOnOpen) {
        if (selectAllOnOpen) focusRequester.requestFocus()
    }
    BasicTextField(
        value = editor.copy(text = value),
        onValueChange = { updated ->
            editor = updated
            if (value != updated.text) onValueChange(updated.text)
        },
        singleLine = singleLine,
        textStyle = GlassTheme.typography.body.copy(
            color = colors.text,
            fontSize = fontSize,
        ),
        cursorBrush = SolidColor(colors.accent),
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused },
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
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
                    leadingIcon != null -> GlassIconImage(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(iconSize),
                    )
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        BasicText(
                            text = placeholder,
                            maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                            overflow = TextOverflow.Ellipsis,
                            style = GlassTheme.typography.body.copy(
                                color = colors.textMuted,
                                fontSize = fontSize,
                            ),
                        )
                    }
                    innerTextField()
                }
                if (trailingContent != null) {
                    trailingContent()
                }
            }
        },
    )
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
) = GlassDialogButton(onClick, modifier, primary, destructive, enabled) { ink ->
    BasicText(
        text = text,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = GlassTheme.typography.label.copy(
            color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
        ),
    )
}

/** Slot form for translated, annotated or icon-bearing dialog actions. */
@Composable
fun GlassDialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
    content: @Composable RowScope.(Color) -> Unit,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val baseBg = when {
        destructive -> colors.danger
        primary -> if (colors.isDark && colors.accentVibrant == Color(0xFF0A84FF)) Color(0xFF0091FF) else colors.accentVibrant
        colors.isDark -> Color.White.copy(alpha = 0.105f)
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) { content(fg) }
    }
}
