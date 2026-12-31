package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassColors
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

enum class GlassTagTone { Neutral, Accent, Success, Warning, Danger }

@Immutable
internal data class TagPaint(val fill: Color, val ink: Color, val dot: Color)

internal fun GlassColors.tagPaint(tone: GlassTagTone): TagPaint {
    val mark = when (tone) {
        GlassTagTone.Neutral -> textMuted
        GlassTagTone.Accent -> accentVibrant
        GlassTagTone.Success -> if (isDark) Color(0xFF5ADCB1) else Color(0xFF149B73)
        GlassTagTone.Warning -> accentOrange
        GlassTagTone.Danger -> danger
    }
    val fill = if (tone == GlassTagTone.Neutral) well else mark.copy(alpha = if (isDark) .16f else .11f)
    val paper = fill.compositeOver(panelBg)
    // A user-supplied accent can be nearly white. Keep the hue while darkening or
    // lightening just the text. The marker retains its own colour.
    val base = paper.luminance() + .05f
    val ink = (0..10).firstNotNullOfOrNull { step ->
        val trial = lerp(mark, text, step / 10f)
        val light = trial.luminance() + .05f
        trial.takeIf { maxOf(light, base) / minOf(light, base) >= 4.5f }
    } ?: text
    return TagPaint(fill, ink, mark)
}

/**
 * Inline, non-interactive status label. The translucent face has no animated
 * shimmer, specular outline or independent backdrop layer, even in long lists.
 * A leading slot takes precedence over [leadingIcon] and [showDot].
 */
@Composable
fun GlassTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: GlassTagTone = GlassTagTone.Neutral,
    size: GlassBadgeSize = GlassBadgeSize.Md,
    showDot: Boolean = false,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    maxLines: Int = 1,
) {
    val colors = GlassTheme.colors
    val paint = remember(colors, tone) { colors.tagPaint(tone) }
    val fill = if (containerColor == Color.Unspecified) paint.fill else containerColor
    val ink = if (contentColor == Color.Unspecified) paint.ink else contentColor
    Row(
        modifier.heightIn(min = size.height).background(fill, CircleShape)
            .padding(horizontal = size.horizontalPadding, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        when {
            leadingContent != null -> leadingContent()
            leadingIcon != null -> GlassIconImage(leadingIcon, null, Modifier.size(size.iconSize))
            showDot -> Box(Modifier.size(size.iconSize * .5f).background(paint.dot, CircleShape))
        }
        BasicText(
            text = text,
            modifier = Modifier.weight(1f, fill = false),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            style = GlassTheme.typography.micro.copy(
                color = ink,
                fontSize = size.fontSize,
                lineHeight = size.fontSize * 1.4f,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
            ),
        )
        trailingContent?.invoke()
    }
}
