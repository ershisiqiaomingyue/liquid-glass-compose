package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIconDefaults
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIconStyle
import io.github.ershisiqiaomingyue.liquidglass.core.GlassLighting
import io.github.ershisiqiaomingyue.liquidglass.core.GlassRendering
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.LocalGlassBackdrop
import io.github.ershisiqiaomingyue.liquidglass.core.LocalGlassLighting
import io.github.ershisiqiaomingyue.liquidglass.core.glassFrame

/** Compact action capsule. [content] replaces the label, not the action or close target. */
@Composable
fun GlassToast(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    kind: GlassToastKind = GlassToastKind.Info,
    size: GlassSize = GlassSize.Md,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = "Dismiss",
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    MessageCard(
        modifier, title, description, kind, size, compact = true, progress = null,
        leadingIcon, trailingIcon, onDismiss, dismissLabel, leadingContent, trailingContent, action, content,
    )
}

/** Top notification. A task keeps the same card and changes its spinner to a check in place. */
@Composable
fun GlassNotify(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    kind: GlassToastKind = GlassToastKind.Info,
    size: GlassSize = GlassSize.Md,
    progress: GlassProgress? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = "Dismiss",
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    MessageCard(
        modifier, title, description, kind, size, compact = false, progress,
        leadingIcon, trailingIcon, onDismiss, dismissLabel, leadingContent, trailingContent, action, content,
    )
}

@Composable
private fun MessageCard(
    modifier: Modifier,
    title: String,
    description: String?,
    kind: GlassToastKind,
    size: GlassSize,
    compact: Boolean,
    progress: GlassProgress?,
    leadingIcon: ImageVector?,
    trailingIcon: ImageVector?,
    onDismiss: (() -> Unit)?,
    dismissLabel: String,
    leadingContent: (@Composable () -> Unit)?,
    trailingContent: (@Composable () -> Unit)?,
    action: (@Composable () -> Unit)?,
    content: (@Composable () -> Unit)?,
) {
    val colors = GlassTheme.colors
    // Tasks stay on the neutral surface when verification changes the spinner to a check.
    val tone = messageTone(if (progress == null) kind else GlassToastKind.Info, colors.isDark)
    val pad = (size.horizontalPadding * .8f).coerceIn(12.dp, 20.dp)
    val start = if (progress == null && leadingContent == null && leadingIcon == null) 10.dp else pad
    val fixedWidth = description != null
    val constrained = when {
        fixedWidth -> Modifier.width(276.dp)
        progress != null -> Modifier.widthIn(max = 320.dp)
        else -> Modifier
    }
    val progressInfo = if (progress == null) Modifier else {
        progress.fraction?.let { Modifier.progressSemantics(it) } ?: Modifier.progressSemantics()
    }
    MessageSurface(
        modifier = modifier.then(constrained), tone = tone, multiline = description != null,
        padding = PaddingValues(start = start, end = if (onDismiss == null) pad else 4.dp),
    ) {
        // Resize content inside the material so the rounded rim follows every frame.
        val resize = if (progress != null && !fixedWidth) {
            Modifier.animateContentSize(tween(210), alignment = Alignment.Center)
        } else Modifier
        Row(
            modifier = resize.heightIn(min = size.height).padding(vertical = if (description != null) 4.dp else 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(size.contentGap),
        ) {
            when {
                leadingContent != null || leadingIcon != null ->
                    GlassIconSlot(leadingIcon, size, leadingContent)
                progress == null -> GlassMessageIcon(kind, size = size)
            }
            Column(
                modifier = Modifier.weight(1f, fill = fixedWidth).padding(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = progressInfo,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (progress != null) {
                        if (leadingContent == null && leadingIcon == null) GlassTaskIndicator(progress.completed, size)
                        val percent = progress.percent
                        val detail = percent?.let { "${it}%" } ?: progress.detail
                        if (detail != null && (!progress.completed || progress.showCompletedPercent)) {
                            // Reserve three tabular digits and the percent sign even at 1%.
                            val min = with(LocalDensity.current) { size.fontSize.toDp() * 2.65f }
                            BasicText(
                                detail, Modifier.widthIn(min = min, max = min * 2),
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = GlassTheme.typography.label.copy(
                                    color = colors.accent, fontSize = size.fontSize,
                                    fontFeatureSettings = "tnum", fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                    Box(Modifier.weight(1f, fill = false)) {
                        if (content != null) content() else BasicText(
                            title,
                            style = GlassTheme.typography.label.copy(
                                color = tone.text, fontSize = size.fontSize, fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = if (compact || progress != null) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (description != null && content == null) {
                    BasicText(
                        description, maxLines = 3, overflow = TextOverflow.Ellipsis,
                        style = GlassTheme.typography.caption.copy(color = tone.text.copy(alpha = .79f)),
                    )
                }
            }
            GlassIconSlot(trailingIcon, size, trailingContent)
            action?.invoke()
            if (onDismiss != null) {
                val timer = if (compact) LocalToastTimer.current else null
                if (timer != null && timer.durationMs >= 10_000L) {
                    SecondsRemaining(timer)
                }
                MessageClose(dismissLabel, onDismiss, timer, tone.text)
            }
        }
    }
}

@Composable
private fun MessageSurface(
    modifier: Modifier,
    tone: MessageTone,
    multiline: Boolean,
    padding: PaddingValues,
    content: @Composable () -> Unit,
) {
    val shape = if (multiline) RoundedCornerShape(21.dp) else CircleShape
    val sampled = LocalGlassBackdrop.current != null && GlassTheme.rendering != GlassRendering.Basic
    val etched = sampled && GlassTheme.rendering == GlassRendering.Refraction
    // The shader and the light fallback use one optical rim each. Never layer the two.
    val surface = if (etched) modifier else modifier.glassFrame(shape, GlassTheme.colors.isDark, strength = .86f)
    val light = LocalGlassLighting.current
    CompositionLocalProvider(LocalGlassLighting provides
        if (light == GlassLighting.Reference) GlassLighting.EdgeLight else light) {
        GlassCard(
            modifier = surface,
            surface = GlassSurface.Frosted,
            shape = shape,
            frostAmount = .37f,
            tintColor = tone.background.copy(alpha = if (sampled) .42f else .80f),
            isFloating = true,
            contentPadding = padding,
        ) { content() }
    }
}

internal fun GlassIconDefaults.messageIcon(kind: GlassToastKind): ImageVector = when (kind) {
    GlassToastKind.Info -> info
    GlassToastKind.Success -> check
    GlassToastKind.Warning -> warning
    GlassToastKind.Error -> error
    GlassToastKind.Danger -> danger
    GlassToastKind.Confirm -> confirm
}

internal data class MessageTone(val background: Color, val text: Color, val badge: Color)

// Fixed semantic colors, shared by both hosts. App accents only affect ordinary actions.
internal fun messageTone(kind: GlassToastKind, dark: Boolean): MessageTone = if (dark) when (kind) {
    GlassToastKind.Info -> MessageTone(Color(0xff233147), Color(0xffedf4ff), Color(0xff606060))
    GlassToastKind.Success -> MessageTone(Color(0xff173731), Color(0xffc2f3dc), Color(0xff148466))
    GlassToastKind.Warning -> MessageTone(Color(0xff3d311f), Color(0xffffe3ac), Color(0xffac6408))
    GlassToastKind.Error -> MessageTone(Color(0xff422632), Color(0xffffdbe1), Color(0xffcc3e58))
    GlassToastKind.Danger -> MessageTone(Color(0xff43251f), Color(0xffffdcd1), Color(0xffc34226))
    GlassToastKind.Confirm -> MessageTone(Color(0xff1f334e), Color(0xffd7e9ff), Color(0xff306bc9))
} else when (kind) {
    GlassToastKind.Info -> MessageTone(Color.White, Color(0xff1e293b), Color(0xff555555))
    GlassToastKind.Success -> MessageTone(Color(0xffe7f8f0), Color(0xff126449), Color(0xff0a8061))
    GlassToastKind.Warning -> MessageTone(Color(0xfffff5dd), Color(0xff7a4708), Color(0xffa35e08))
    GlassToastKind.Error -> MessageTone(Color(0xffffeff1), Color(0xffa72540), Color(0xffc53050))
    GlassToastKind.Danger -> MessageTone(Color(0xffffede7), Color(0xff9f2b15), Color(0xffbd361c))
    GlassToastKind.Confirm -> MessageTone(Color(0xffebf3ff), Color(0xff1d4f90), Color(0xff235fb6))
}

/** Shared mark for both hosts and for previews. Provide [icon] to replace just the drawing. */
@Composable
fun GlassMessageIcon(
    kind: GlassToastKind,
    modifier: Modifier = Modifier,
    size: GlassSize = GlassSize.Md,
    icon: ImageVector = GlassTheme.icons.messageIcon(kind),
    contentDescription: String? = null,
) {
    val tone = messageTone(kind, GlassTheme.colors.isDark)
    val diameter = size.iconSize + 8.dp
    Box(
        modifier.size(diameter)
            .background(tone.badge, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        // A single solid silhouette and one unframed mark, even in the two-tone family.
        GlassIconImage(icon, contentDescription, Modifier.size(diameter * .69f),
            style = GlassIconStyle.Round, onSolid = true)
    }
}

@Composable
private fun SecondsRemaining(timer: GlassMessageTimer) {
    val digits = (1L + (timer.durationMs - 1L) / 1000).toString().length
    val min = with(LocalDensity.current) { 12.sp.toDp() * (.7f * digits + .62f) }
    BasicText(
        "${timer.seconds}s", Modifier.widthIn(min = min), maxLines = 1,
        style = GlassTheme.typography.caption.copy(
            color = GlassTheme.colors.textMuted, fontSize = 12.sp, fontFeatureSettings = "tnum",
        ),
    )
}

@Composable
private fun MessageClose(label: String, onClick: () -> Unit, timer: GlassMessageTimer?, ink: Color) {
    val colors = GlassTheme.colors
    val closeInteraction = remember { MutableInteractionSource() }
    val closeHovered by closeInteraction.collectIsHoveredAsState()
    val closePressed by closeInteraction.collectIsPressedAsState()
    val closeBg by animateColorAsState(
        targetValue = when {
            closePressed -> if (colors.isDark) Color.White.copy(alpha = 0.26f) else Color.Black.copy(alpha = 0.18f)
            closeHovered -> if (colors.isDark) Color.White.copy(alpha = 0.19f) else Color.Black.copy(alpha = 0.12f)
            colors.isDark -> Color.White.copy(alpha = 0.12f)
            else -> Color.Black.copy(alpha = 0.075f)
        },
        animationSpec = GlassSprings.press(),
        label = "toastCloseBg",
    )
    val closeScale by animateFloatAsState(
        targetValue = when {
            closePressed -> 0.90f
            closeHovered -> 1.08f
            else -> 1f
        },
        animationSpec = GlassSprings.wobbleX(),
        label = "toastCloseScale",
    )
    Box(
        modifier = Modifier
            .size(48.dp)
            .hoverable(closeInteraction)
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = closeInteraction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(32.dp)
                .graphicsLayer { scaleX = closeScale; scaleY = closeScale }
                .background(closeBg, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (timer != null) {
                // A single arc follows the edge of the button. Only this layer observes the clock.
                Canvas(Modifier.size(32.dp).graphicsLayer().padding(1.dp)) {
                    val stroke = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(ink.copy(alpha = .74f), -90f, 360f * timer.fraction, useCenter = false, style = stroke)
                }
            }
            GlassIconImage(GlassTheme.icons.close, label, Modifier.size(16.dp))
        }
    }
}

@Composable
private fun GlassTaskIndicator(completed: Boolean, size: GlassSize) {
    val diameter = (size.iconSize + 2.dp).coerceAtLeast(18.dp)
    Crossfade(completed, animationSpec = tween(180), label = "progressResult") { finished ->
        if (finished) {
            GlassIcon(GlassTheme.icons.check, modifier = Modifier.size(diameter))
        } else {
            GlassLoader(Modifier.size(diameter), size = size)
        }
    }
}
