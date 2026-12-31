package io.github.ershisiqiaomingyue.liquidglass.sample

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import io.github.ershisiqiaomingyue.liquidglass.components.*
import io.github.ershisiqiaomingyue.liquidglass.core.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val scenes = listOf("纯色", "柔光", "色块", "反光", "内光").mapIndexed { i, name ->
    GlassSelectOption(i.toString(), name)
}

/** Single scrolling showcase. Changing light mode keeps values, selection and scroll position. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassReferenceScreen(
    dark: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    var family by rememberSaveable { mutableStateOf(GlassIconStyle.Duo) }
    GlassIconTheme(style = family) {
        ReferenceContent(dark, onToggleTheme, modifier, listState) { family = it }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReferenceContent(
    dark: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier,
    listState: LazyListState,
    onFamilyChange: (GlassIconStyle) -> Unit,
) {
    var showIcons by rememberSaveable { mutableStateOf(false) }
    var scene by rememberSaveable { mutableIntStateOf(4) }
    var motif by rememberSaveable { mutableIntStateOf(1) }
    val notify = rememberGlassNotifyState()
    val showingNotice by remember(notify) { derivedStateOf { notify.messages.isNotEmpty() } }
    val toast = rememberGlassToastState(maxVisible = 1)
    val showingToast by remember(toast) { derivedStateOf { toast.messages.isNotEmpty() } }
    val scope = rememberCoroutineScope()
    LiquidGlassTheme(darkTheme = dark) {
        val palette = GlassTheme.colors
        val page = if (dark) palette.pageBg else Color(0xffececee)
        GlassBackdropHost(modifier = modifier, backgroundColor = page) {
            // Record the existing content only while an overlay needs it. Keep the messages
            // outside their source, and blur only their own bounds. Basic never captures.
            val behind = if ((showingNotice || showingToast) && GlassTheme.rendering != GlassRendering.Basic) {
                rememberLayerBackdrop {
                    drawRect(page)
                    drawContent()
                }
            } else null
            val source = if (behind == null) Modifier else Modifier.layerBackdrop(behind)
            Column(
                modifier = Modifier.align(Alignment.TopCenter).then(source).safeDrawingPadding().imePadding()
                    .widthIn(max = 494.dp).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (showingNotice) Spacer(Modifier.height(GlassSize.Md.height + 24.dp))
                else Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText("Glass Lab", Modifier.weight(1f),
                        style = GlassTheme.typography.title.copy(color = palette.text,
                            fontSize = 22.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.6).sp))
                    GlassIconButton(
                        if (showIcons) GlassIcons.Close else GlassIcons.Grid,
                        onClick = {
                            showIcons = !showIcons
                            listState.requestScrollToItem(0)
                        },
                        contentDescription = if (showIcons) "收起图标库" else "图标库",
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassIconButton(
                        if (dark) GlassIcons.Sun else GlassIcons.Moon, onToggleTheme,
                        contentDescription = if (dark) "浅色模式" else "深色模式",
                    )
                }
                LazyColumn(
                    state = listState,
                    cacheWindow = remember { LazyLayoutCacheWindow(aheadFraction = .45f, behindFraction = .75f) },
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(top = 10.dp, bottom = 36.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    if (showIcons) item("icon-gallery", contentType = "icon-gallery") {
                        val visible by remember(listState) {
                            derivedStateOf { listState.firstVisibleItemIndex == 0 }
                        }
                        IconGallery(visible, onFamilyChange)
                    }
                    item("study", contentType = "study") {
                        val visible by remember(listState, showIcons) {
                            derivedStateOf { listState.firstVisibleItemIndex <= if (showIcons) 1 else 0 }
                        }
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            StudyScene(minOf(maxWidth * .68f, 260.dp), page, scene, motif, visible) {
                                scene = (scene + scenes.size - 1) % scenes.size
                            }
                        }
                    }
                    item("tabs", contentType = "tabs") { StudyTabs(motif) { motif = it } }
                    item("feedback", contentType = "feedback") {
                        Group { Feedback(notify, toast) { scope.launch { previewDownload(notify) } } }
                    }
                    item("play", contentType = "play") { ClearButtonScene(page) }
                    item("controls", contentType = "controls") { Group { Controls(notify, toast, scene) { scene = it } } }
                    item("fields", contentType = "fields") { Group { Fields(notify) } }
                    item("speed", contentType = "speed") { SelectScene(page) }
                    item("overlays", contentType = "overlays") { Group { Overlays(notify, toast) } }
                    item("actions", contentType = "actions") { Group { Actions(notify) } }
                    item("navigation", contentType = "navigation") { Group { NavigationControls() } }
                    item("picker", contentType = "picker") { Group { TimePicker() } }
                }
            }
            CompositionLocalProvider(LocalGlassBackdrop provides behind) {
                GlassNotifyHost(notify, Modifier.align(Alignment.TopCenter).safeDrawingPadding().padding(top = 8.dp),
                    dismissLabel = "关闭通知")
                GlassToastHost(toast, Modifier.align(Alignment.BottomCenter).safeDrawingPadding().imePadding().padding(bottom = 24.dp),
                    dismissLabel = "关闭提示")
            }
        }
    }
}

@Composable
private fun Group(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp), content = content)
}

@Composable
private fun Feedback(notify: GlassNotifyState, toast: GlassToastState, onDownload: () -> Unit) {
    val padding = PaddingValues(horizontal = 12.dp)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlassButton(
            onClick = { notify.show("Board updated", "Spring launch", icon = GlassIcons.Bell) },
            text = "Notify", icon = GlassIcons.Bell, contentPadding = padding,
        )
        GlassButton({ archivePreview(notify, toast) }, text = "Toast", icon = GlassIcons.Undo, contentPadding = padding)
        GlassButton(onDownload, text = "Progress", icon = GlassIcons.Download,
            material = GlassMaterial.Tinted, contentPadding = padding)
    }
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (example in feedbackExamples) {
            Column(
                Modifier.width(48.dp).clickable(role = Role.Button) {
                    example.preview(notify, top = true)
                    example.preview(toast, top = false)
                }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                GlassMessageIcon(example.kind, size = GlassSize.Lg)
                BasicText(example.label, style = GlassTheme.typography.caption.copy(
                    fontSize = 12.sp, color = GlassTheme.colors.text))
            }
        }
    }
}

private data class FeedbackExample(
    val kind: GlassToastKind,
    val label: String,
    val title: String,
    val detail: String,
    val action: String? = null,
    val result: String? = null,
) {
    // The two hosts deliberately preview the same state. No files or preferences are changed.
    fun preview(host: GlassMessageState, top: Boolean) {
        val description = if (top) detail else null
        if (action == null) {
            host.show(title, description, kind, durationMs = 4_500)
        } else {
            host.confirm(title, action, description, dangerous = kind == GlassToastKind.Danger) {
                host.show(requireNotNull(result), kind = GlassToastKind.Success)
            }
        }
    }
}

private val feedbackExamples = listOf(
    FeedbackExample(GlassToastKind.Info, "信息", "有新版本可用", "可在设置中查看更新内容"),
    FeedbackExample(GlassToastKind.Success, "成功", "已保存", "下次打开时将保留这些设置"),
    FeedbackExample(GlassToastKind.Warning, "警告", "存储空间不足", "请在下载前清理空间"),
    FeedbackExample(GlassToastKind.Error, "错误", "下载失败", "请检查网络后重试"),
    FeedbackExample(GlassToastKind.Danger, "危险", "删除草稿？", "删除后无法恢复", "删除", "草稿已删除"),
    FeedbackExample(GlassToastKind.Confirm, "确认", "应用更改？", "将替换当前设置", "确认", "更改已应用"),
)

private fun archivePreview(notify: GlassNotifyState, toast: GlassToastState, deleted: Boolean = false) {
    toast.show(
        if (deleted) "Board deleted" else "Board archived", durationMs = 60_000,
        icon = if (deleted) GlassIcons.Trash else GlassIcons.Archive, actionLabel = "Undo",
        onActionClick = { notify.show("Board restored", kind = GlassToastKind.Success) },
    )
}

// Only the sample simulates work. The component accepts real byte counts or other work units.
private suspend fun previewDownload(notify: GlassNotifyState) {
    val id = notify.startProgress("Downloading", total = 100)
    for (step in 1L..100L) {
        if (!notify.updateProgress(id, step, title = if (step < 100) "Downloading" else "Verifying")) return
        delay(if (step == 1L) 400 else 55)
    }
    delay(500)
    notify.completeProgress(id, "Downloaded")
}

@Composable
private fun Controls(notify: GlassNotifyState, toast: GlassToastState, scene: Int, changeBackground: (Int) -> Unit) {
    var checked by rememberSaveable { mutableStateOf(true) }
    var muted by rememberSaveable { mutableStateOf(false) }
    var terms by rememberSaveable { mutableStateOf(true) }
    var value by rememberSaveable { mutableFloatStateOf(.64f) }
    val palette = GlassTheme.colors
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlassButton(onClick = { notify.show("Saved", kind = GlassToastKind.Success) },
            text = "Save", material = GlassMaterial.Tinted, size = GlassSize.Lg)
        GlassButton(onClick = { archivePreview(notify, toast) }, text = "Archive", icon = GlassIcons.Archive, size = GlassSize.Lg)
        GlassIconButton(GlassIcons.Plus, { notify.show("Added", icon = GlassIcons.Plus) },
            size = GlassSize.Lg, contentDescription = "Add")
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlassTag("使用中", tone = GlassTagTone.Success, showDot = true)
        GlassTag("本地")
        GlassTag("已同步", tone = GlassTagTone.Accent)
        GlassTag("待处理", tone = GlassTagTone.Warning)
        GlassTag("失败", tone = GlassTagTone.Danger)
    }
    GlassSelect(scenes, scene.toString(), { changeBackground(it.toInt()) }, leadingIcon = GlassIcons.Sparkles)
    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        BasicText("Notifications", style = GlassTheme.typography.body.copy(color = palette.text))
        GlassSwitch(checked, { checked = it })
    }
    GlassSlider(value, { value = it }, label = "Volume", valueLabel = (value * 100f).roundToInt().toString() + "%")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        GlassCheckbox(terms, { terms = it }, label = "Favorites")
        GlassCheckbox(muted, { muted = it }, label = "Muted", variant = GlassCheckboxVariant.Circle)
    }
}

@Composable
private fun Fields(notify: GlassNotifyState) {
    var query by rememberSaveable { mutableStateOf("") }
    var filters by rememberSaveable { mutableStateOf(false) }
    var filter by rememberSaveable { mutableStateOf("All") }
    var email by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("london") }
    val options = remember { listOf(
        GlassSelectOption("london", "London", "Europe"),
        GlassSelectOption("paris", "Paris", "Europe"),
        GlassSelectOption("istanbul", "Istanbul", "Europe"),
        GlassSelectOption("tokyo", "Tokyo", "Asia"),
        GlassSelectOption("singapore", "Singapore", "Asia"),
        GlassSelectOption("seoul", "Seoul", "Asia"),
        GlassSelectOption("nyc", "New York", "America"),
        GlassSelectOption("sf", "San Francisco", "America"),
    ) }
    GlassSearch(
        query, { query = it }, placeholder = if (filters) "Search · $filter" else "Search",
        trailingContent = {
            GlassIconButton(GlassIcons.Sliders, { filters = !filters }, size = GlassSize.Sm,
                contentDescription = "Search filters",
                material = if (filters) GlassMaterial.Tinted else GlassMaterial.Clear)
        },
        layers = if (filters) listOf("All", "Boards", "People") else emptyList(),
        selectedLayer = filter, onLayerSelect = { filter = it },
    )
    Spacer(Modifier.height(4.dp))
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        GlassInput(email, { email = it }, label = "Email", placeholder = "you@example.com",
            leadingIcon = GlassIcons.Mail, clearable = false,
            trailingIcon = if ('@' in email) GlassIcons.Check else null)
        GlassButton(
            onClick = { notify.show(if ('@' in email) "Preview saved" else "Enter an email address") },
            text = "Subscribe", size = GlassSize.Lg, material = GlassMaterial.Tinted,
        )
    }
    GlassSelect(options, city, { city = it }, label = "City", search = "Search cities")
}

@Composable
private fun Overlays(notify: GlassNotifyState, toast: GlassToastState) {
    var menu by remember { mutableIntStateOf(-1) }
    var title by rememberSaveable { mutableStateOf("Spring launch") }
    var name by remember { mutableStateOf(title) }
    val items = listOf(
        GlassMenuItem("rename", "Rename", icon = GlassIcons.Flag, onClick = { name = title; menu = 3 }),
        GlassMenuItem("copy", "Duplicate", icon = GlassIcons.Copy, onClick = { notify.show("Duplicated") }),
        GlassMenuItem("archive", "Archive", icon = GlassIcons.Archive, dividerAfter = true, onClick = { archivePreview(notify, toast) }),
        GlassMenuItem("delete", "Delete", icon = GlassIcons.Trash, destructive = true,
            onClick = { archivePreview(notify, toast, deleted = true) }),
    )
    GlassOptionsMenu("Dropdown Menu", items, menu == 0, { open -> if (open) menu = 0 else if (menu == 0) menu = -1 })
    Box {
        GlassButton({ menu = 1 }, text = "Menu", icon = GlassIcons.MoreHorizontal)
        GlassMenu(menu == 1, { if (menu == 1) menu = -1 }, items)
    }
    Box {
        GlassButton({ menu = 2 }, text = "Popover", icon = GlassIcons.Chat)
        GlassPopover(menu == 2, { menu = -1 }, title = title, description = "Everyone on the team can see this board.",
            alignment = Alignment.BottomCenter) {
            GlassPopoverAction("Rename", onClick = { name = title; menu = 3 })
            GlassPopoverAction("Cancel", onClick = { menu = -1 })
        }
    }
    GlassButton({ name = title; menu = 3 }, text = "Rename Board", material = GlassMaterial.Tinted)
    GlassDialog(visible = menu == 3, onDismissRequest = { menu = -1 }, title = "Rename Board",
        description = "Everyone on the team will see the new name.",
        actions = {
            GlassDialogButton("Cancel", { menu = -1 }, Modifier.weight(1f))
            GlassDialogButton("Save", {
                title = name.trim()
                menu = -1
                notify.show("Board renamed", title, kind = GlassToastKind.Success)
            }, Modifier.weight(1f), primary = true, enabled = name.isNotBlank())
        },
    ) { GlassDialogTextField(name, { name = it }, selectAllOnOpen = true) }
}

@Composable
private fun Actions(notify: GlassNotifyState) {
    var action by remember { mutableStateOf(GlassActionState.Idle) }
    var slide by remember { mutableStateOf(GlassSlideState.Idle) }
    LaunchedEffect(action) {
        when (action) {
            GlassActionState.Pending -> { delay(600); action = GlassActionState.Success }
            GlassActionState.Success -> { delay(1200); action = GlassActionState.Idle }
            else -> Unit
        }
    }
    LaunchedEffect(slide) {
        when (slide) {
            GlassSlideState.Pending -> { delay(500); slide = GlassSlideState.Success }
            GlassSlideState.Success -> { delay(1100); slide = GlassSlideState.Idle }
            else -> Unit
        }
    }
    GlassButtonGroup {
        GlassButtonGroupItem({ notify.show("Inbox") }, icon = GlassIcons.Inbox, text = "Inbox", badgeCount = 3)
        GlassButtonGroupSeparator()
        GlassButtonGroupItem({ notify.show("Archive") }, icon = GlassIcons.Archive, text = "Archive")
    }
    GlassActionButton("Send", action, { action = GlassActionState.Pending },
        pendingText = "Sending…", successText = "Sent")
    GlassSlideToConfirm("Slide to confirm", { slide = GlassSlideState.Pending }, state = slide)
}

@Composable
private fun NavigationControls() {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    GlassTabBar(listOf(
        GlassTabBarItem("chat", "Chat", GlassIcons.Chat, 2),
        GlassTabBarItem("inbox", "Inbox", GlassIcons.Inbox),
        GlassTabBarItem("media", "Media", GlassIcons.Media),
        GlassTabBarItem("explore", "Explore", GlassIcons.Compass),
    ), tab, { tab = it })
    GlassAccordion(
        items = listOf(
            GlassAccordionItem("focus", "Focus", "Mute alerts while a timer is running.", GlassIcons.Moon),
            GlassAccordionItem("time", "Reminders", "Remind me every weekday.", GlassIcons.Clock),
        ),
        expandedId = expanded, onExpandedChange = { expanded = it },
    )
}

@Composable
private fun TimePicker() {
    var hour by rememberSaveable { mutableIntStateOf(9) }
    var minute by rememberSaveable { mutableIntStateOf(41) }
    GlassDateReel(hour, minute, { h, m -> hour = h; minute = m })
    GlassBadge("Live", leadingIcon = GlassIcons.Sparkles, shimmer = false)
}
