package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.glassShimmer
import io.github.ershisiqiaomingyue.liquidglass.core.liquidGlass

enum class GlassBadgeSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val fontSize: TextUnit,
    val iconSize: Dp,
) {
    Sm(height = 20.dp, horizontalPadding = 8.dp, fontSize = 10.sp, iconSize = 11.dp),
    Md(height = 22.dp, horizontalPadding = 10.dp, fontSize = 11.sp, iconSize = 12.dp),
    Lg(height = 28.dp, horizontalPadding = 12.dp, fontSize = 12.sp, iconSize = 14.dp),
}

/**
 * Flow — compact shimmering glass badge supporting [GlassBadgeSize] and optional
 * [leadingIcon] / [leadingContent] / [trailingContent] slots.
 */
@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    size: GlassBadgeSize = GlassBadgeSize.Md,
    leadingIcon: ImageVector? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    surface: GlassSurface = GlassTheme.surface,
    material: GlassMaterial = GlassMaterial.Clear,
    tintColor: Color? = null,
    contentColor: Color? = null,
    shimmer: Boolean = true,
) {
    val colors = GlassTheme.colors
    val resolvedFg = contentColor ?: if (material == GlassMaterial.Tinted) Color.White else colors.text

    Box(
        modifier = modifier
            .height(size.height)
            .liquidGlass(
                shape = CircleShape,
                surface = surface,
                material = material,
                tintColor = tintColor,
            )
            .glassShimmer(shimmer, Color.White.copy(alpha = if (colors.isDark) .16f else .4f))
            .padding(horizontal = size.horizontalPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else if (leadingIcon != null) {
                GlassIconImage(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(size.iconSize),
                    onSolid = resolvedFg == Color.White,
                )
            }
            BasicText(
                text = text,
                maxLines = 1,
                style = GlassTheme.typography.micro.copy(
                    color = resolvedFg,
                    fontSize = size.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp,
                ),
            )
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}
