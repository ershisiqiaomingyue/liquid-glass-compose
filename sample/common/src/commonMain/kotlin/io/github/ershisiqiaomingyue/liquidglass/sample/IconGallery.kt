package io.github.ershisiqiaomingyue.liquidglass.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.ershisiqiaomingyue.liquidglass.components.*
import io.github.ershisiqiaomingyue.liquidglass.core.*

private val iconGroups by lazy {
    galleryCategories.mapIndexed { i, name -> GlassSelectOption(i.toString(), name) }
}

/** At most one small group is composed, including when the chooser is open. */
@Composable
internal fun IconGallery(visible: Boolean, onChange: (GlassIconStyle) -> Unit) {
    var category by rememberSaveable { mutableIntStateOf(0) }
    var selected by remember(category) { mutableIntStateOf(-1) }
    var replay by remember(category) { mutableIntStateOf(0) }
    var spinning by remember { mutableStateOf(false) }
    val start = galleryBounds[category]
    val end = galleryBounds[category + 1]
    val style = GlassTheme.iconStyle
    val palette = GlassTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GlassTabs(
            options = listOf("A 柔线", "C 双色"),
            selectedIndex = style.ordinal,
            onSelectedIndexChange = { onChange(GlassIconStyle.entries[it]) },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassSelect(iconGroups, category.toString(), {
                category = it.toInt()
                spinning = false
            }, modifier = Modifier.weight(1f), size = GlassSize.Md, leadingIcon = GlassIcons.Layers)
            GlassButton(
                onClick = { spinning = !spinning },
                text = if (spinning) "停止" else "加载",
                leadingContent = { GlassLoader(running = visible && spinning) },
            )
        }
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (first in start until end step 4) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in first until first + 4) {
                            if (i >= end) {
                                Spacer(Modifier.weight(1f))
                                continue
                            }
                            val icon = galleryIcon(i)
                            val active = selected == i
                            val background = if (active) palette.accent.copy(alpha = .16f) else androidx.compose.ui.graphics.Color.Transparent
                            Box(
                                Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(16.dp))
                                    .background(background)
                                    .clickable(role = Role.Button) {
                                        selected = i
                                        replay++
                                        if (icon.name == "Loader") spinning = !spinning
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (icon.name == "Loader") {
                                    GlassLoader(Modifier.size(24.dp), running = visible && spinning, contentDescription = icon.name)
                                } else {
                                    GlassIcon(icon, icon.name, Modifier.size(24.dp), animationKey = if (active) replay else null)
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            val text = GlassTheme.typography.label.copy(color = palette.textMuted, fontSize = 13.sp)
            BasicText(if (selected >= 0) galleryIcon(selected).name else "点按图标查看动效", Modifier.weight(1f), style = text)
            BasicText("${start + 1}–$end / ${galleryBounds.last()}", style = text)
        }
    }
}
