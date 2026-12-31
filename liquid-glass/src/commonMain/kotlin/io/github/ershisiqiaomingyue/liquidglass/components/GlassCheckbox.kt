package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.core.ControlKind
import io.github.ershisiqiaomingyue.liquidglass.core.GlassControl
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme

enum class GlassCheckboxVariant { Square, Circle }
enum class GlassCheckboxSize(val boxSize: Dp, val corner: Dp) {
    Sm(18.dp, 5.dp),
    Md(22.dp, 6.dp),
    Lg(28.dp, 8.dp),
}

/** A square or circular glass cap over an animated check mark. */
@Composable
fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    labelContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    variant: GlassCheckboxVariant = GlassCheckboxVariant.Square,
    size: GlassCheckboxSize = GlassCheckboxSize.Md,
    accentColor: Color = GlassTheme.colors.accent,
    enabled: Boolean = true,
) {
    val colors = GlassTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .hoverable(interactionSource, enabled = enabled)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GlassControl(
            modifier = Modifier.size(size.boxSize),
            kind = if (variant == GlassCheckboxVariant.Circle) ControlKind.Circle else ControlKind.Square,
            trackHeight = size.boxSize,
            target = if (checked) 1f else 0f,
            pressed = isPressed,
            dragging = false,
            accent = accentColor,
            hovered = enabled && hovered,
        )
        if (labelContent != null) {
            labelContent()
        } else if (label != null) {
            BasicText(
                text = label,
                style = GlassTheme.typography.body.copy(color = colors.text),
            )
        }
        if (trailingContent != null) {
            trailingContent()
        }
    }
}
