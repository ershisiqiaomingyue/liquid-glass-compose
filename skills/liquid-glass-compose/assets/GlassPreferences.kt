package example.glass

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ershisiqiaomingyue.liquidglass.components.*
import io.github.ershisiqiaomingyue.liquidglass.core.*

/** Self-contained preview. In an app, bind these values to the existing settings state. */
@Composable
fun GlassPreferences(darkTheme: Boolean, modifier: Modifier = Modifier, reducedGlass: Boolean = false) {
    var family by remember { mutableStateOf("round") }
    var motion by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    val options = remember {
        listOf(
            GlassSelectOption("round", "Round", icon = GlassIcons.Sun),
            GlassSelectOption("duo", "Duo", icon = GlassIcons.Layers),
        )
    }
    val notify = rememberGlassNotifyState()
    val toast = rememberGlassToastState(maxVisible = 1)
    val style = if (family == "duo") GlassIconStyle.Duo else GlassIconStyle.Round

    LiquidGlassTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalReducedGlass provides reducedGlass) {
            GlassIconTheme(style = style, animateClicks = motion) {
                GlassBackdropHost(modifier = modifier) {
                    Column(
                        Modifier.align(Alignment.TopCenter).safeDrawingPadding().imePadding()
                            .widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        GlassCard(Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                GlassSelect(options, family, { family = it }, label = "图标样式")
                                GlassSwitch(motion, { motion = it }, label = "图标点击动效")
                                GlassInput(
                                    value = message,
                                    onValueChange = { message = it },
                                    placeholder = "输入预览文字",
                                    leadingIcon = GlassIcons.Bell,
                                    clearable = false,
                                    trailingContent = {
                                        GlassIconButton(
                                            icon = GlassIcons.Trash,
                                            contentDescription = "清空预览文字",
                                            enabled = message.isNotEmpty(),
                                            onClick = {
                                                toast.confirm("清空预览文字？", actionLabel = "清空", dangerous = true) {
                                                    message = ""
                                                    notify.show("已清空", kind = GlassToastKind.Success)
                                                }
                                            },
                                        )
                                    },
                                )
                                GlassButton(
                                    text = "预览通知",
                                    icon = GlassIcons.Play,
                                    material = GlassMaterial.Tinted,
                                    onClick = { notify.show(message.ifBlank { "通知预览" }) },
                                )
                            }
                        }
                    }
                    GlassNotifyHost(
                        notify, Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 8.dp),
                        dismissLabel = "关闭通知",
                    )
                    GlassToastHost(
                        toast, Modifier.align(Alignment.BottomCenter).safeDrawingPadding().imePadding()
                            .padding(bottom = 24.dp),
                        dismissLabel = "关闭提示",
                    )
                }
            }
        }
    }
}
