package io.github.ershisiqiaomingyue.liquidglass.sample

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import io.github.ershisiqiaomingyue.liquidglass.components.GlassAccordion
import io.github.ershisiqiaomingyue.liquidglass.components.GlassAccordionItem
import io.github.ershisiqiaomingyue.liquidglass.components.GlassActionButton
import io.github.ershisiqiaomingyue.liquidglass.components.GlassActionState
import io.github.ershisiqiaomingyue.liquidglass.components.GlassAuroraPresets
import io.github.ershisiqiaomingyue.liquidglass.components.GlassBadge
import io.github.ershisiqiaomingyue.liquidglass.components.GlassButton
import io.github.ershisiqiaomingyue.liquidglass.components.GlassButtonGroup
import io.github.ershisiqiaomingyue.liquidglass.components.GlassButtonGroupItem
import io.github.ershisiqiaomingyue.liquidglass.components.GlassButtonGroupSeparator
import io.github.ershisiqiaomingyue.liquidglass.components.GlassCard
import io.github.ershisiqiaomingyue.liquidglass.components.GlassCheckbox
import io.github.ershisiqiaomingyue.liquidglass.components.GlassCheckboxVariant
import io.github.ershisiqiaomingyue.liquidglass.components.GlassDateReel
import io.github.ershisiqiaomingyue.liquidglass.components.GlassDialog
import io.github.ershisiqiaomingyue.liquidglass.components.GlassDialogButton
import io.github.ershisiqiaomingyue.liquidglass.components.GlassDialogTextField
import io.github.ershisiqiaomingyue.liquidglass.components.GlassDropdownMenu
import io.github.ershisiqiaomingyue.liquidglass.components.GlassIconButton
import io.github.ershisiqiaomingyue.liquidglass.components.GlassIconPosition
import io.github.ershisiqiaomingyue.liquidglass.components.GlassInput
import io.github.ershisiqiaomingyue.liquidglass.components.GlassMenuItem
import io.github.ershisiqiaomingyue.liquidglass.components.GlassOptionsMenu
import io.github.ershisiqiaomingyue.liquidglass.components.GlassPopover
import io.github.ershisiqiaomingyue.liquidglass.components.GlassPopoverAction
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSearch
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSearchLayerItem
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSelect
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSelectOption
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSlideState
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSlideToConfirm
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSlider
import io.github.ershisiqiaomingyue.liquidglass.components.GlassSwitch
import io.github.ershisiqiaomingyue.liquidglass.components.GlassTabBar
import io.github.ershisiqiaomingyue.liquidglass.components.GlassTabBarItem
import io.github.ershisiqiaomingyue.liquidglass.components.GlassTabs
import io.github.ershisiqiaomingyue.liquidglass.components.GlassToastHost
import io.github.ershisiqiaomingyue.liquidglass.components.GlassToastKind
import io.github.ershisiqiaomingyue.liquidglass.components.rememberGlassToastState
import io.github.ershisiqiaomingyue.liquidglass.core.GlassBackdropHost
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassMaterial
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSize
import io.github.ershisiqiaomingyue.liquidglass.core.GlassSurface
import io.github.ershisiqiaomingyue.liquidglass.core.GlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.LiquidGlassTheme
import io.github.ershisiqiaomingyue.liquidglass.core.glassGridBackground
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/** The public gallery opens the same single page as the Android preview. */
@Composable
fun LiquidGlassGalleryScreen(
    modifier: Modifier = Modifier,
) {
    var dark by rememberSaveable { mutableStateOf(true) }
    GlassReferenceScreen(dark, { dark = !dark }, modifier)
}

/**
 * Ark Component Debug Page — 1:1 interactive showcase reproducing all 7 Liquid Glass UI
 * reference screenshots plus the full kit verb set, a live optics Debug Inspector, and
 * floating 5-tab GlassTabBar.
 */
@Composable
fun LiquidGlassDebugScreen(
    modifier: Modifier = Modifier,
) {
    var darkTheme by remember { mutableStateOf(false) }
    var surfaceMode by remember { mutableStateOf(GlassSurface.Hybrid) }
    var showInspector by remember { mutableStateOf(true) }
    var frostAmount by remember { mutableFloatStateOf(0.45f) }
    var showGrid by remember { mutableStateOf(true) }
    var showVividBackdrop by remember { mutableStateOf(true) }

    LiquidGlassTheme(darkTheme = darkTheme, defaultSurface = surfaceMode) {
        val colors = GlassTheme.colors
        val toastState = rememberGlassToastState()
        var activeTab by remember { mutableIntStateOf(0) }
        var showDialog by remember { mutableStateOf(false) }

        val tabItems = remember {
            listOf(
                GlassTabBarItem("chat", "Chat", GlassIcons.Chat, badgeCount = 3),
                GlassTabBarItem("inbox", "Inbox", GlassIcons.Inbox, badgeCount = 1),
                GlassTabBarItem("ai", "AI", GlassIcons.Sparkles),
                GlassTabBarItem("media", "Media", GlassIcons.Media),
                GlassTabBarItem("plaza", "Explore", GlassIcons.Compass),
            )
        }

        // Interactive component states hoisted cleanly so layout switches preserve state
        var selectedRange by remember { mutableIntStateOf(1) }
        var slideState by remember { mutableStateOf(GlassSlideState.Idle) }
        LaunchedEffect(slideState) {
            if (slideState == GlassSlideState.Pending) {
                delay(900)
                slideState = GlassSlideState.Success
                toastState.show("Alarm stopped", "Slide-to-confirm completed", GlassToastKind.Success)
                delay(1600)
                slideState = GlassSlideState.Idle
            }
        }
        var brightness by remember { mutableFloatStateOf(0.40f) }
        var notificationsEnabled by remember { mutableStateOf(true) }
        var rememberDevice by remember { mutableStateOf(true) }
        var circleCheck by remember { mutableStateOf(false) }
        var deliverySpeed by remember { mutableStateOf<String?>(null) }
        var optionsExpanded by remember { mutableStateOf(false) }
        var moreExpanded by remember { mutableStateOf(false) }
        var searchQuery by remember { mutableStateOf("") }
        var searchLayer by remember { mutableStateOf("All") }
        var email by remember { mutableStateOf("") }
        var chatDraft by remember { mutableStateOf("") }
        var emailError by remember { mutableStateOf<String?>(null) }
        var actionState by remember { mutableStateOf(GlassActionState.Idle) }
        LaunchedEffect(actionState) {
            if (actionState == GlassActionState.Pending) {
                delay(950)
                actionState = GlassActionState.Success
                delay(1600)
                actionState = GlassActionState.Idle
            }
        }
        var showPopover by remember { mutableStateOf(false) }
        var boardName by remember { mutableStateOf("Spring launch") }
        var expandedAccordion by remember { mutableStateOf<String?>("a1") }
        var reelHour by remember { mutableIntStateOf(9) }
        var reelMinute by remember { mutableIntStateOf(30) }

        GlassBackdropHost(
            modifier = modifier.fillMaxSize(),
            backgroundColor = colors.pageBg,
            background = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (showGrid) Modifier.glassGridBackground(cellSize = 28.dp) else Modifier),
                ) {
                    if (showVividBackdrop) {
                        AmbientBlob(
                            color = Color(0xFF4CA9FF).copy(alpha = if (darkTheme) 0.28f else 0.22f),
                            modifier = Modifier
                                .size(340.dp)
                                .offset(x = (-80).dp, y = 20.dp),
                        )
                        AmbientBlob(
                            color = Color(0xFFFF7A3D).copy(alpha = if (darkTheme) 0.24f else 0.18f),
                            modifier = Modifier
                                .size(320.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 90.dp, y = 220.dp),
                        )
                        AmbientBlob(
                            color = Color(0xFFB35CFF).copy(alpha = if (darkTheme) 0.24f else 0.18f),
                            modifier = Modifier
                                .size(360.dp)
                                .align(Alignment.BottomStart)
                                .offset(x = (-70).dp, y = (-40).dp),
                        )
                        AmbientBlob(
                            color = Color(0xFF34D399).copy(alpha = if (darkTheme) 0.18f else 0.15f),
                            modifier = Modifier
                                .size(300.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = 70.dp, y = (-120).dp),
                        )
                    }
                }
            },
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
            ) {
                val isWide = maxWidth >= 820.dp
                val scrollState = rememberScrollState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = if (isWide) 28.dp else 16.dp)
                        .padding(top = 14.dp, bottom = 108.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 1040.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        DebugHeader(
                            darkTheme = darkTheme,
                            onToggleDark = { darkTheme = !darkTheme },
                            surfaceMode = surfaceMode,
                            onSurfaceChange = { surfaceMode = it },
                            showInspector = showInspector,
                            onToggleInspector = { showInspector = !showInspector },
                        )

                        // Live Optics Debug Inspector
                        AnimatedVisibility(
                            visible = showInspector,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            DebugInspectorCard(
                                frostAmount = frostAmount,
                                onFrostChange = { frostAmount = it },
                                showGrid = showGrid,
                                onShowGridChange = { showGrid = it },
                                showVividBackdrop = showVividBackdrop,
                                onShowVividBackdropChange = { showVividBackdrop = it },
                                surfaceMode = surfaceMode,
                                activeTabName = tabItems[activeTab].label,
                            )
                        }

                        // Reusable Section Lambdas for responsive 1-col / 2-col layout
                        val sectionAlarm: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Slide to Confirm · Drag",
                                subtitle = "Screenshot 3 · 16:49 alarm + tinted Snooze + draggable glass thumb",
                                modifier = mod,
                            ) {
                                BasicText(
                                    text = "16:49",
                                    style = GlassTheme.typography.display.copy(
                                        color = colors.text,
                                        fontSize = 46.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                )
                                GlassButton(
                                    text = "Snooze",
                                    material = GlassMaterial.Tinted,
                                    tintColor = colors.accentOrange,
                                    size = GlassSize.Lg,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { toastState.show("Snoozed", "Alarm delayed 9 minutes", GlassToastKind.Warning) },
                                )
                                GlassSlideToConfirm(
                                    text = "Slide to stop",
                                    state = slideState,
                                    pendingText = "Stopping…",
                                    successText = "Stopped",
                                    onConfirm = { slideState = GlassSlideState.Pending },
                                )
                            }
                        }

                        val sectionWeather: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Card · Hold",
                                subtitle = "Pure colourless frosted glass — drag over the content below (double-tap to reset)",
                                modifier = mod,
                            ) {
                                WeatherRefractionShowcase(
                                    darkTheme = darkTheme,
                                    frostAmount = frostAmount,
                                )
                            }
                        }

                        val sectionButtons: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Button · Press",
                                subtitle = "Screenshots 1 & 6 · Clear/Tinted pills, circular ... and Badge",
                                modifier = mod,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    GlassButton(
                                        text = "Play",
                                        icon = GlassIcons.Play,
                                        size = GlassSize.Lg,
                                        onClick = { toastState.show("Play", "Clear glass button pressed", GlassToastKind.Info) },
                                    )
                                    GlassButton(
                                        text = "Remind me",
                                        icon = GlassIcons.AlarmClock,
                                        size = GlassSize.Lg,
                                        onClick = { toastState.show("Reminder", "Set for 09:00 tomorrow", GlassToastKind.Success) },
                                    )
                                    GlassIconButton(
                                        icon = GlassIcons.MoreHorizontal,
                                        size = GlassSize.Lg,
                                        onClick = { toastState.show("More", "Icon-only circular glass button") },
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    GlassBadge(text = "New")
                                    GlassBadge(text = "Beta", material = GlassMaterial.Tinted, tintColor = colors.accentVibrant)
                                    GlassBadge(text = "AI", material = GlassMaterial.Tinted, tintColor = Color(0xFF7C3AED))
                                }
                            }
                        }

                        val sectionTabs: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Tabs · Travel",
                                subtitle = "Screenshot 2 · Tap or drag the refracting lens across segments",
                                modifier = mod,
                            ) {
                                GlassTabs(
                                    options = listOf("Day", "Week", "Month", "Year"),
                                    selectedIndex = selectedRange,
                                    onSelectedIndexChange = { selectedRange = it },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                BasicText(
                                    text = "Selected: ${listOf("Day", "Week", "Month", "Year")[selectedRange]}",
                                    style = GlassTheme.typography.caption.copy(color = colors.textMuted),
                                )
                            }
                        }

                        val sectionSlider: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Slider · Slide",
                                subtitle = "Screenshot 3 · Hold the pill thumb to open into a clear lens",
                                modifier = mod,
                            ) {
                                Spacer(Modifier.height(12.dp))
                                GlassSlider(
                                    value = brightness,
                                    onValueChange = { brightness = it },
                                    label = "Brightness",
                                    valueLabel = (brightness * 100).roundToInt().toString(),
                                    leadingIcon = GlassIcons.Moon,
                                    trailingIcon = GlassIcons.Sun,
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                        }

                        val sectionSwitch: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Switch · Flip",
                                subtitle = "Screenshot 3 · Knob swells into a clear glass lens on press",
                                modifier = mod,
                            ) {
                                Spacer(Modifier.height(8.dp))
                                GlassSwitch(
                                    checked = notificationsEnabled,
                                    onCheckedChange = { notificationsEnabled = it },
                                    label = "Notifications",
                                    description = "Banners and sounds",
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                        }

                        val sectionCheckSelect: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Checkbox & Select · Tick / Stretch",
                                subtitle = "Screenshot 4 · Square & Circle caps + expanding frosted dropdown",
                                modifier = mod,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    GlassCheckbox(
                                        checked = rememberDevice,
                                        onCheckedChange = { rememberDevice = it },
                                        label = "Remember this device",
                                    )
                                    GlassCheckbox(
                                        checked = circleCheck,
                                        onCheckedChange = { circleCheck = it },
                                        label = "Circle",
                                        variant = GlassCheckboxVariant.Circle,
                                    )
                                }
                                GlassSelect(
                                    label = "Delivery",
                                    placeholder = "Choose a speed",
                                    selectedValue = deliverySpeed,
                                    onValueChange = { deliverySpeed = it },
                                    size = GlassSize.Md,
                                    leadingIcon = GlassIcons.Clock,
                                    options = listOf(
                                        GlassSelectOption("std", "Standard · 3–5 days", group = "Regular", icon = GlassIcons.Archive, subtitle = "Free economy shipping"),
                                        GlassSelectOption("exp", "Express · Tomorrow", group = "Fast", icon = GlassIcons.Clock, subtitle = "Priority air courier"),
                                        GlassSelectOption("inst", "Instant · Same hour", group = "Fast", icon = GlassIcons.Sparkles, subtitle = "Local rider dispatch"),
                                    ),
                                )
                            }
                        }

                        val sectionGroupMenu: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Button Group & Menu · Share / Open",
                                subtitle = "Screenshot 5 · Shared body separated by 8dp gaps + Options menu",
                                modifier = mod,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    GlassIconButton(
                                        icon = GlassIcons.ArrowLeft,
                                        onClick = { toastState.show("Back") },
                                    )
                                    GlassButtonGroup {
                                        GlassButtonGroupItem(icon = GlassIcons.Archive, onClick = { toastState.show("Archived") })
                                        GlassButtonGroupSeparator()
                                        GlassButtonGroupItem(icon = GlassIcons.Flag, onClick = { toastState.show("Flagged") })
                                    }
                                    GlassIconButton(
                                        icon = GlassIcons.Clock,
                                        onClick = { toastState.show("Snooze") },
                                    )
                                    Box {
                                        GlassIconButton(
                                            icon = GlassIcons.MoreHorizontal,
                                            onClick = { moreExpanded = !moreExpanded },
                                        )
                                        GlassDropdownMenu(
                                            expanded = moreExpanded,
                                            onDismissRequest = { moreExpanded = false },
                                            items = listOf(
                                                GlassMenuItem("pin", "Pin chat", icon = GlassIcons.Flag, checked = true),
                                                GlassMenuItem("copy", "Copy link", icon = GlassIcons.Mail, dividerAfter = true),
                                                GlassMenuItem("del", "Delete", icon = GlassIcons.Trash, destructive = true),
                                            ),
                                        )
                                    }
                                }
                                GlassOptionsMenu(
                                    label = "Options",
                                    expanded = optionsExpanded,
                                    onExpandedChange = { optionsExpanded = it },
                                    items = listOf(
                                        GlassMenuItem("opt1", "Hybrid glass", checked = surfaceMode == GlassSurface.Hybrid) {
                                            surfaceMode = GlassSurface.Hybrid
                                        },
                                        GlassMenuItem("opt2", "Liquid clear", checked = surfaceMode == GlassSurface.Liquid) {
                                            surfaceMode = GlassSurface.Liquid
                                        },
                                        GlassMenuItem("opt3", "Frosted soft", checked = surfaceMode == GlassSurface.Frosted) {
                                            surfaceMode = GlassSurface.Frosted
                                        },
                                    ),
                                )
                            }
                        }

                        val sectionSearch: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Search · Find",
                                subtitle = "v0.2.0 · Sized field with trailing action slot + budding layer droplets",
                                modifier = mod,
                            ) {
                                GlassSearch(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    size = GlassSize.Md,
                                    trailingContent = {
                                        GlassIconButton(
                                            icon = GlassIcons.Sparkles,
                                            size = GlassSize.Sm,
                                            onClick = {
                                                toastState.show(
                                                    title = "AI Search",
                                                    description = "Semantic mode ready",
                                                    kind = GlassToastKind.Info,
                                                    icon = GlassIcons.Sparkles,
                                                    actionLabel = "Undo",
                                                    onActionClick = { searchQuery = "" },
                                                )
                                            },
                                        )
                                    },
                                    layers = listOf("All", "Chat", "Notes", "Media"),
                                    selectedLayer = searchLayer,
                                    onLayerSelect = { searchLayer = it },
                                    results = if (searchQuery.isNotBlank()) {
                                        listOf(
                                            GlassSearchLayerItem("1", "Design System Spec", "README.md", "Notes"),
                                            GlassSearchLayerItem("2", "Push Protocol Card", "POST /api/v1/push/send", "Chat"),
                                            GlassSearchLayerItem("3", "Watch Party Sync", "LiveKit DataChannel", "Media"),
                                        ).filter {
                                            it.title.contains(searchQuery, ignoreCase = true) ||
                                                it.subtitle.orEmpty().contains(searchQuery, ignoreCase = true)
                                        }
                                    } else {
                                        emptyList()
                                    },
                                    onResultClick = { toastState.show(it.title, it.subtitle) },
                                )
                            }
                        }

                        val sectionInput: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Input · Type & Slots",
                                subtitle = "v0.2.0 · Pinch-off clear, sizes (Sm/Md/Lg) & leading/trailing button slots",
                                modifier = mod,
                            ) {
                                GlassInput(
                                    value = email,
                                    onValueChange = {
                                        email = it
                                        if (emailError != null) emailError = null
                                    },
                                    label = "Email",
                                    placeholder = "you@example.com",
                                    size = GlassSize.Md,
                                    leadingIcon = GlassIcons.Mail,
                                    errorText = emailError,
                                )
                                GlassInput(
                                    value = chatDraft,
                                    onValueChange = { chatDraft = it },
                                    placeholder = "Ask AI or type a message…",
                                    size = GlassSize.Lg,
                                    clearable = false,
                                    leadingContent = {
                                        GlassIconButton(
                                            icon = GlassIcons.Plus,
                                            size = GlassSize.Sm,
                                            onClick = { toastState.show("Attach", "Leading slot button clicked") },
                                        )
                                    },
                                    trailingContent = {
                                        GlassButton(
                                            text = "Send",
                                            size = GlassSize.Sm,
                                            material = GlassMaterial.Tinted,
                                            tintColor = colors.accentVibrant,
                                            onClick = {
                                                val sent = chatDraft.ifBlank { "Hello Ark" }
                                                chatDraft = ""
                                                toastState.show(
                                                    title = "Sent",
                                                    description = sent,
                                                    kind = GlassToastKind.Success,
                                                    actionLabel = "Undo",
                                                    onActionClick = { chatDraft = sent },
                                                )
                                            },
                                        )
                                    },
                                )
                                GlassButton(
                                    text = "Subscribe",
                                    material = GlassMaterial.Tinted,
                                    tintColor = colors.accentVibrant,
                                    size = GlassSize.Md,
                                    onClick = {
                                        if (!email.contains("@")) {
                                            emailError = "Please enter a valid email address"
                                        } else {
                                            toastState.show("Subscribed", email, GlassToastKind.Success)
                                        }
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                )
                            }
                        }

                        val sectionMoreVerbs: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Action / Popover / Dialog / Accordion",
                                subtitle = "Merge droplet arrow, floating popover, modal dialog & parting pills",
                                modifier = mod,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    GlassActionButton(
                                        text = "Send Push",
                                        state = actionState,
                                        onClick = { actionState = GlassActionState.Pending },
                                    )
                                    Box {
                                        GlassButton(text = "Popover", onClick = { showPopover = !showPopover })
                                        GlassPopover(
                                            expanded = showPopover,
                                            onDismissRequest = { showPopover = false },
                                            title = "Remind me",
                                            description = "We will send one notification, then leave you alone.",
                                            offset = androidx.compose.ui.unit.IntOffset(-40, -16),
                                        ) {
                                            GlassPopoverAction(
                                                label = "In an hour",
                                                icon = GlassIcons.AlarmClock,
                                                onClick = {
                                                    showPopover = false
                                                    toastState.show("Reminder set", "In an hour", GlassToastKind.Success)
                                                },
                                            )
                                            GlassPopoverAction(
                                                label = "Tonight at 8",
                                                icon = GlassIcons.Moon,
                                                onClick = {
                                                    showPopover = false
                                                    toastState.show("Reminder set", "Tonight at 20:00", GlassToastKind.Success)
                                                },
                                            )
                                            GlassPopoverAction(
                                                label = "Tomorrow morning",
                                                icon = GlassIcons.Sun,
                                                onClick = {
                                                    showPopover = false
                                                    toastState.show("Reminder set", "Tomorrow at 09:00", GlassToastKind.Success)
                                                },
                                            )
                                        }
                                    }
                                    GlassButton(text = "Dialog", onClick = { showDialog = true })
                                }
                                GlassAccordion(
                                    items = listOf(
                                        GlassAccordionItem(
                                            id = "a1",
                                            title = "GPU Backdrop Refraction",
                                            subtitle = "backdrop 2.0.2",
                                            leadingIcon = GlassIcons.Sparkles,
                                            badgeText = "Live",
                                            content = "Powered by io.github.kyant0:backdrop 2.0.2 with AGSL/SkSL lens distortion.",
                                        ),
                                        GlassAccordionItem(
                                            id = "a2",
                                            title = "Custom Slot Body",
                                            leadingIcon = GlassIcons.Compass,
                                            badgeText = "v0.2",
                                            bodyContent = {
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    BasicText(
                                                        text = "Any Composable can live inside accordion items.",
                                                        modifier = Modifier.weight(1f),
                                                        style = GlassTheme.typography.caption.copy(color = colors.textMuted),
                                                    )
                                                    GlassButton(
                                                        text = "Test",
                                                        size = GlassSize.Sm,
                                                        onClick = { toastState.show("Accordion", "Custom slot action clicked") },
                                                    )
                                                }
                                            },
                                        ),
                                    ),
                                    expandedId = expandedAccordion,
                                    onExpandedChange = { expandedAccordion = it },
                                )
                            }
                        }

                        val sectionDateReel: @Composable (Modifier) -> Unit = { mod ->
                            SectionPanel(
                                title = "Date Reel · Wheel",
                                subtitle = "Drum time picker with central liquid lens bar",
                                modifier = mod,
                            ) {
                                GlassDateReel(
                                    hours = reelHour,
                                    minutes = reelMinute,
                                    onTimeChange = { h, m ->
                                        reelHour = h
                                        reelMinute = m
                                    },
                                    label = "Reminder · ${reelHour.toString().padStart(2, '0')}:${reelMinute.toString().padStart(2, '0')}",
                                )
                            }
                        }

                        // Responsive Grid: 2xN on Desktop / Tablet, 1xN on Phone
                        if (isWide) {
                            ResponsiveRow(sectionButtons, sectionTabs)
                            ResponsiveRow(sectionAlarm, sectionWeather)
                            ResponsiveRow(sectionSlider, sectionSwitch)
                            ResponsiveRow(sectionCheckSelect, sectionGroupMenu)
                            ResponsiveRow(sectionSearch, sectionInput)
                            ResponsiveRow(sectionMoreVerbs, sectionDateReel)
                        } else {
                            sectionButtons(Modifier.fillMaxWidth())
                            sectionTabs(Modifier.fillMaxWidth())
                            sectionAlarm(Modifier.fillMaxWidth())
                            sectionWeather(Modifier.fillMaxWidth())
                            sectionSlider(Modifier.fillMaxWidth())
                            sectionSwitch(Modifier.fillMaxWidth())
                            sectionCheckSelect(Modifier.fillMaxWidth())
                            sectionGroupMenu(Modifier.fillMaxWidth())
                            sectionSearch(Modifier.fillMaxWidth())
                            sectionInput(Modifier.fillMaxWidth())
                            sectionMoreVerbs(Modifier.fillMaxWidth())
                            sectionDateReel(Modifier.fillMaxWidth())
                        }
                    }
                }

                // Floating Toast Stack at top
                GlassToastHost(
                    state = toastState,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp),
                )

                // Floating Ark 5-tab GlassTabBar pinned at bottom
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GlassTabBar(
                        items = tabItems,
                        selectedIndex = activeTab,
                        onSelectedIndexChange = {
                            activeTab = it
                            toastState.show("Tab switched", "Current section: ${tabItems[it].label}")
                        },
                        modifier = Modifier.widthIn(max = 520.dp),
                    )
                }
            }

            GlassDialog(
                visible = showDialog,
                onDismissRequest = { showDialog = false },
                title = "Rename Board",
                description = "Everyone on the team will see the new name.",
                content = {
                    GlassDialogTextField(
                        value = boardName,
                        onValueChange = { boardName = it },
                        placeholder = "Board name",
                    )
                },
                actions = {
                    GlassDialogButton(
                        text = "Cancel",
                        onClick = { showDialog = false },
                        modifier = Modifier.weight(1f),
                    )
                    GlassDialogButton(
                        text = "Save",
                        primary = true,
                        onClick = {
                            showDialog = false
                            toastState.show("Renamed", boardName.ifBlank { "Untitled" }, GlassToastKind.Success)
                        },
                        modifier = Modifier.weight(1f),
                    )
                },
            )
        }
    }
}

@Composable
private fun ResponsiveRow(
    left: @Composable (Modifier) -> Unit,
    right: @Composable (Modifier) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        left(Modifier.weight(1f))
        right(Modifier.weight(1f))
    }
}

@Composable
private fun DebugHeader(
    darkTheme: Boolean,
    onToggleDark: () -> Unit,
    surfaceMode: GlassSurface,
    onSurfaceChange: (GlassSurface) -> Unit,
    showInspector: Boolean,
    onToggleInspector: () -> Unit,
) {
    val colors = GlassTheme.colors
    val surfaces = remember { listOf(GlassSurface.Hybrid, GlassSurface.Liquid, GlassSurface.Frosted) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText(
                        text = "Liquid Glass Compose",
                        style = GlassTheme.typography.title.copy(
                            color = colors.text,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    GlassBadge(text = "1:1 Kit")
                }
                BasicText(
                    text = "KMP + Compose Multiplatform · Live GPU Refraction Component Showcase",
                    style = GlassTheme.typography.caption.copy(color = colors.textMuted),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassButton(
                    text = if (showInspector) "Hide Debug" else "Debug",
                    size = GlassSize.Md,
                    material = if (showInspector) GlassMaterial.Tinted else GlassMaterial.Clear,
                    tintColor = if (showInspector) colors.accentVibrant else null,
                    onClick = onToggleInspector,
                )
                GlassIconButton(
                    icon = if (darkTheme) GlassIcons.Sun else GlassIcons.Moon,
                    size = GlassSize.Md,
                    onClick = onToggleDark,
                )
            }
        }
        GlassTabs(
            options = surfaces.map { it.name },
            selectedIndex = surfaces.indexOf(surfaceMode).coerceAtLeast(0),
            onSelectedIndexChange = { onSurfaceChange(surfaces[it]) },
            size = GlassSize.Md,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun DebugInspectorCard(
    frostAmount: Float,
    onFrostChange: (Float) -> Unit,
    showGrid: Boolean,
    onShowGridChange: (Boolean) -> Unit,
    showVividBackdrop: Boolean,
    onShowVividBackdropChange: (Boolean) -> Unit,
    surfaceMode: GlassSurface,
    activeTabName: String,
) {
    val colors = GlassTheme.colors
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        surface = GlassSurface.Frosted,
        frostAmount = frostAmount,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(
                text = "Debug Inspector",
                style = GlassTheme.typography.cardTitle.copy(color = colors.text),
            )
            BasicText(
                text = "Surface: ${surfaceMode.name}  ·  Tab: $activeTabName",
                style = GlassTheme.typography.caption.copy(color = colors.textMuted),
            )
        }
        Spacer(Modifier.height(10.dp))
        GlassSlider(
            value = frostAmount,
            onValueChange = onFrostChange,
            label = "Card Frost Amount",
            valueLabel = "${(frostAmount * 100).roundToInt()}%",
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassSwitch(
                checked = showGrid,
                onCheckedChange = onShowGridChange,
                label = "Grid Backdrop",
            )
            GlassSwitch(
                checked = showVividBackdrop,
                onCheckedChange = onShowVividBackdropChange,
                label = "Ambient Colour",
            )
        }
    }
}

@Composable
private fun SectionPanel(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = GlassTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(colors.panelBg.copy(alpha = if (colors.isDark) 0.54f else 0.48f))
            .border(0.75.dp, colors.panelBorder, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(
                text = title,
                style = GlassTheme.typography.cardTitle.copy(color = colors.text),
            )
            BasicText(
                text = subtitle,
                style = GlassTheme.typography.caption.copy(color = colors.textMuted),
            )
        }
        content()
    }
}

/**
 * Pure colourless frosted `GlassCard` with zero tinted paint — drag it across realistic
 * mini app content (cover art, avatars, text) to inspect genuine GPU backdrop frosting.
 * Double-tap to spring back to center.
 */
@Composable
private fun WeatherRefractionShowcase(
    darkTheme: Boolean,
    frostAmount: Float,
) {
    val colors = GlassTheme.colors
    val density = LocalDensity.current
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    val cardInteraction = remember { MutableInteractionSource() }
    val cardHovered by cardInteraction.collectIsHoveredAsState()

    val animX by androidx.compose.animation.core.animateFloatAsState(
        targetValue = dragX,
        animationSpec = if (isDragging) tween(durationMillis = 16) else io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings.droplet(),
        label = "weatherDragX",
    )
    val animY by androidx.compose.animation.core.animateFloatAsState(
        targetValue = dragY,
        animationSpec = if (isDragging) tween(durationMillis = 16) else io.github.ershisiqiaomingyue.liquidglass.core.GlassSprings.droplet(),
        label = "weatherDragY",
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .clip(RoundedCornerShape(22.dp)),
    ) {
        val maxOffsetXPx = with(density) { ((maxWidth - 180.dp) / 2).coerceAtLeast(0.dp).toPx() }
        val maxOffsetYPx = with(density) { ((maxHeight - 170.dp) / 2).coerceAtLeast(0.dp).toPx() }

        GlassBackdropHost(
            modifier = Modifier.fillMaxSize(),
            backgroundColor = if (darkTheme) Color(0xFF141519) else Color(0xFFF3F4F7),
            background = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .glassGridBackground(cellSize = 24.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Mini scenic cover card (realistic Ark media content behind the glass)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF3DA5FF),
                                            Color(0xFF8B5CF6),
                                            Color(0xFFFF6B6B),
                                        ),
                                    ),
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                BasicText(
                                    text = "Coastal Horizon · 4K HDR",
                                    style = GlassTheme.typography.label.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                )
                                BasicText(
                                    text = "Watch Party · 3 members watching",
                                    style = GlassTheme.typography.micro.copy(
                                        color = Color.White.copy(alpha = 0.86f),
                                    ),
                                )
                            }
                        }

                        // Mini preview message rows
                        MiniPreviewRow(
                            avatarColor = Color(0xFF34C759),
                            initial = "M",
                            title = "Inbox Push · Ready",
                            subtitle = "Playlist cover rendered and synced to inbox",
                        )
                        MiniPreviewRow(
                            avatarColor = Color(0xFFFF9500),
                            initial = "A",
                            title = "AI Group Room",
                            subtitle = "3 models finished reviewing the layout spec",
                        )
                    }
                }
            },
        ) {
            GlassCard(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(178.dp)
                    .offset { IntOffset(animX.roundToInt(), animY.roundToInt()) }
                    .hoverable(cardInteraction)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                dragX = 0f
                                dragY = 0f
                            },
                        )
                    }
                    .pointerInput(maxOffsetXPx, maxOffsetYPx) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragX = (dragX + dragAmount.x).coerceIn(-maxOffsetXPx, maxOffsetXPx)
                                dragY = (dragY + dragAmount.y).coerceIn(-maxOffsetYPx, maxOffsetYPx)
                            },
                        )
                    },
                // 100% pure colourless frosted glass — zero painted glow inside!
                surface = GlassSurface.Frosted,
                frostAmount = frostAmount,
                isFloating = isDragging || cardHovered,
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BasicText(
                        text = "Istanbul",
                        style = GlassTheme.typography.caption.copy(
                            color = colors.text,
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Image(
                        imageVector = GlassIcons.NavigationArrow,
                        contentDescription = null,
                        modifier = Modifier.size(11.dp),
                        colorFilter = ColorFilter.tint(colors.text),
                    )
                }
                BasicText(
                    text = "16°",
                    modifier = Modifier.padding(top = 2.dp, bottom = 14.dp),
                    style = GlassTheme.typography.display.copy(
                        color = colors.text,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Light,
                    ),
                )
                Image(
                    imageVector = GlassIcons.Cloud,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    colorFilter = ColorFilter.tint(colors.text),
                )
                BasicText(
                    text = "Cloudy",
                    modifier = Modifier.padding(top = 2.dp),
                    style = GlassTheme.typography.caption.copy(
                        color = colors.text,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                BasicText(
                    text = "H:19° L:15°",
                    style = GlassTheme.typography.micro.copy(color = colors.textMuted),
                )
            }

            BasicText(
                text = "Drag card to inspect",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                style = GlassTheme.typography.micro.copy(
                    color = colors.textMuted.copy(alpha = 0.72f),
                ),
            )
        }
    }
}

@Composable
private fun MiniPreviewRow(
    avatarColor: Color,
    initial: String,
    title: String,
    subtitle: String,
) {
    val colors = GlassTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (colors.isDark) Color(0xFF1F2127) else Color.White)
            .border(0.6.dp, colors.panelBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(avatarColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = initial,
                style = GlassTheme.typography.label.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            BasicText(
                text = title,
                style = GlassTheme.typography.caption.copy(
                    color = colors.text,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
            BasicText(
                text = subtitle,
                style = GlassTheme.typography.micro.copy(color = colors.textMuted),
            )
        }
    }
}

@Composable
private fun AmbientBlob(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            brush = Brush.radialGradient(colors = listOf(color, Color.Transparent)),
            shape = CircleShape,
        ),
    )
}
