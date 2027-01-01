# Liquid Glass Compose

> A Kotlin Multiplatform and Compose Multiplatform UI library for Android and desktop with backdrop refraction, highlights, and spring interactions.

[English](README.md) · [简体中文](README.zh-CN.md)

[![License: MITNC-1.1](https://img.shields.io/badge/license-MITNC--1.1-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-7F52FF.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![Targets](https://img.shields.io/badge/targets-Android%20%7C%20Desktop-34C759.svg)](#targets)

<p align="center">
  <img src="docs/images/studio.png" alt="Bloom with studio light in dark mode" width="32%" />
  <img src="docs/images/spectrum.png" alt="Orbit over colored bands in light mode" width="32%" />
  <img src="docs/images/controls.png" alt="Selectors, search and form controls" width="32%" />
</p>

---

## Highlights

- **Local refraction** using [`io.github.kyant0:backdrop`](https://github.com/Kyant0/AndroidLiquidGlass) where supported. Uniform pages can skip full-page recording.
- **Four surface presets** including `Hybrid` (default), `Liquid`, `Frosted` and `Clear`, plus a `Tinted` material.
- **Full desktop & touch polish**: hover pearl sheen, hand cursor (`PointerIcon.Hand`), anisotropic jelly wobble springs (`wobbleX` / `wobbleY`), drag-to-scrub `Tabs` / `TabBar` / `Switch`, auto-dismiss `Toast` (pauses on hover).
- **Control sizes and slots** for buttons, fields, selectors and notifications. Use the built-in `GlassIcons` vectors, supply your own, or replace the icon with a composable.
- **Live Component Showcase / Debug Inspector** included in `:sample` for Android & Desktop.

## Coding agent skill

The [Liquid Glass Compose skill](skills/liquid-glass-compose/SKILL.md) helps an agent choose controls, adapt icon slots, wire notifications and reduce rendering cost. It includes a [Compose settings example](skills/liquid-glass-compose/assets/GlassPreferences.kt).

For Codex, copy the entire `skills/liquid-glass-compose/` folder into your project's `.agents/skills/` directory. Open a new session in that project and try the prompt below. Follow [Quick Start](#quick-start) for the Gradle dependency.

> $liquid-glass-compose Replace the settings dropdown and switch with glass controls. Keep the existing layout and callbacks, and show a top notification after saving.

## Quick Start

### 1. Add the dependency

Via **JitPack** (after tagging a release):

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// build.gradle.kts
implementation("com.github.ershisiqiaomingyue:liquid-glass-compose:v0.2.0")
```

Or via **Gradle Composite Build** (local monorepo / multi-project development):

```kotlin
// settings.gradle.kts
includeBuild("../liquid-glass-compose")

// build.gradle.kts
implementation("io.github.ershisiqiaomingyue:liquid-glass:0.2.0")
```

### 2. Wrap your screen with `LiquidGlassTheme` + `GlassBackdropHost`

```kotlin
@Composable
fun MyApp() {
    LiquidGlassTheme(darkTheme = false, defaultSurface = GlassSurface.Hybrid) {
        GlassBackdropHost(
            background = {
                // Wallpaper, scrolling feed, cover art, or architectural grid
                Box(Modifier.fillMaxSize().glassGridBackground())
            },
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                GlassButton(
                    text = "Play",
                    icon = GlassIcons.Play,
                    onClick = { /* ... */ },
                )
                GlassCard(surface = GlassSurface.Frosted) {
                    // Automatically blurs & refracts whatever sits behind it
                }
            }
        }
    }
}
```

## Performance

Android 8–11 use lightweight drawing. Android 12 supports local blur, and Android 13+ supports shader-based refraction. Set `LocalReducedGlass` to request lightweight rendering for a subtree. See the [device measurements](docs/performance.md) for frame times, idle checks, test conditions and limitations.

## Sizing and slots

Open the [icon gallery](docs/icons.html) locally to browse 205 icons in 15 categories. Switch between A (Round) and C (Duo), try light and dark backgrounds at 16, 20, 24 or 32 px, and export static or animated SVGs. The grid button in the sample opens the same collection.

<p align="center">
  <img src="docs/images/icons-round.png" alt="Light theme with Round icons" width="43%" />
  <img src="docs/images/icons-duo.png" alt="Dark theme with Duo icons" width="43%" />
</p>

The library defaults to `GlassIconStyle.Round`. The demo starts in `Duo`. Built-in icons use fixed colors for light and dark surfaces and solid buttons. App accents and `tint` cannot recolor them. Custom vectors retain their paint unless given an explicit tint. A content slot takes precedence over an explicit image, which takes precedence over the theme default.

```kotlin
GlassIconTheme(
    style = GlassIconStyle.Duo,
    defaults = GlassTheme.icons.copy(search = GlassIcons.Filter),
) {
    GlassSearch(query, onQueryChange)
    GlassIconButton(
        onClick = onAttach,
        contentDescription = "Attach",
        iconContent = { GlassIcon(GlassIcons.Paperclip) },
    )
    GlassLoader(running = uploading)
}
```

Built-in icon buttons play a 500 ms motion on click. A standalone `GlassIcon` stays still until you change its non-null `animationKey`. Use `GlassIconTheme(animateClicks = false)` to disable click motion. `GlassLoader` turns every 950 ms by default. Set `running = false` to stop it, or use `LocalGlassMotionScale provides 0f` to suppress motion.

Icons are parsed on demand. After editing [catalog.json](tools/icons/catalog.json), maintainers can run `node tools/icons/generate.mjs` and verify with `--check`. The Gradle build does not require Node.

Buttons, fields, selectors and messages share `GlassSize.Sm`, `Md`, `Lg` and `Xl`. These correspond to nominal heights of 32, 40, 48 and 64 dp. Messages can grow to fit text and actions. Badges use `GlassBadgeSize`. Cards, popovers and dialogs size to their content and constraints.

`GlassInput`, `GlassSearch` and `GlassSelect` accept `leadingIcon` and `trailingIcon`. A composable slot takes precedence over an icon on the same side. Select keeps its disclosure arrow. Use `GlassIcon` for a decorative vector and `GlassIconButton` for actions. On a button, use `iconPosition`, the leading and trailing slots, or replace the entire row via `content`.

`GlassInput` and `GlassSearch` share a neutral focus treatment. Provide `LocalGlassFieldStyle` to set the caret, placeholder, focus fill, rim color and width independently. Errors retain the danger color.

```kotlin
GlassInput(
    value = message,
    onValueChange = { message = it },
    size = GlassSize.Md,
    placeholder = "Ask AI or type a message…",
    leadingContent = {
        GlassIconButton(icon = GlassIcons.Plus, size = GlassSize.Sm, onClick = { /* attach */ })
    },
    trailingContent = {
        GlassButton(text = "Send", size = GlassSize.Sm, material = GlassMaterial.Tinted, onClick = { /* send */ })
    },
)
```

## Notifications and actions

<p align="center">
  <img src="docs/images/notify-success.png" alt="Success" width="32%" />
  <img src="docs/images/notify-warning.png" alt="Warning" width="32%" />
  <img src="docs/images/notify-danger.png" alt="Destructive action" width="32%" />
</p>
<p align="center">
  <img src="docs/images/toast-confirm.png" alt="Confirmation" width="44%" />
  <img src="docs/images/toast-undo.png" alt="Undo with a countdown" width="44%" />
</p>

[See both positions on a phone](docs/images/messages-dark.png). Both hosts support `GlassToastKind.Info`, `Success`, `Warning`, `Error`, `Danger` and `Confirm`. Pass `leadingIcon` or `leadingContent` to replace the entire status mark. Use `GlassMessageIcon` to display a mark on its own.

```kotlin
notify.show("Low storage", kind = GlassToastKind.Warning)
toast.confirm("Apply changes?", actionLabel = "Apply") { applyChanges() }
toast.confirm("Delete draft?", actionLabel = "Delete", dangerous = true) { deleteDraft() }
```

These calls represent separate events. A confirmation waits for the labelled action. Closing, swiping or replacing the message cancels it. The default host removes the message before invoking the handler. Custom hosts can use `state.performAction(message.id)` to prevent duplicate actions.

Both hosts follow horizontal gestures. Short pulls spring back. A longer pull or quick flick slides the message off the corresponding edge, including in right-to-left layouts. Allow space for that travel if the host lives inside a popup.

Task capsules resize with their content. Use `GlassProgress(showCompletedPercent = false)` for a compact check and title on completion. Set `LocalGlassMenuHighlight` to the navigation highlight to soften press and hover states across menus, selects and lists. Destructive actions keep their warning color.

Timed bottom messages show remaining time on the edge of the close button. Durations of at least 10 seconds include a numeric countdown. At 30 seconds or longer, both indicators update once per second. Hovering, holding or dragging pauses the timeout and preserves its balance. Set `durationMs = 0` to keep a message open. Top notifications omit the countdown.

<p align="center">
  <img src="docs/images/progress-start.png" alt="Starting at 1%" width="32%" />
  <img src="docs/images/progress-active.png" alt="Downloading at 45%" width="32%" />
  <img src="docs/images/progress-complete.png" alt="Complete at 100%" width="32%" />
</p>

Remember separate states in the screen. Place both hosts after the page content. Allow extra bottom clearance if the app uses a navigation bar.

```kotlin
val notify = rememberGlassNotifyState()
val toast = rememberGlassToastState(maxVisible = 1)

Box(Modifier.fillMaxSize().safeDrawingPadding()) {
    GlassNotifyHost(notify, Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
    GlassToastHost(toast, Modifier.align(Alignment.BottomCenter).imePadding().padding(bottom = 24.dp))
}
```

Call the following at the start of a task, during a progress callback, after verification, or when archiving a board. Update state on the UI thread.

```kotlin
val id = notify.startProgress("Downloading", total = 100)
notify.updateProgress(id, done = 42)
notify.completeProgress(id, "Downloaded")

toast.show("Board archived", durationMs = 60_000, actionLabel = "Undo") {
    restoreBoard()
}
```

- Both `GlassNotify` and `GlassToast` accept leading and trailing icons or composable slots, a body `content` slot, and an `action` slot. Pass `onDismiss` to show the close button with a 48 dp touch target. Hosts accept a custom message renderer.
- The task capsule shows a spinner, a tabular percentage and the title. With an unknown total, omit the percentage and optionally pass `detail` for a byte count. Completion replaces the spinner with a check and changes 99% to 100% in place. Use `failProgress` on error.
- Dismissal hides the message. To cancel work as well, wire cancellation into a custom host renderer. A stale update returns `false` after dismissal or replacement.
- Use `GlassBackdropHost(backgroundColor = page) { … }` for a uniform page. Use the overload with `background` around photos, grids and highlights to refract the actual scene.

## Component Catalog

| Component | Verb | Description |
| :--- | :--- | :--- |
| `GlassButton` / `GlassIconButton` | Press | Clear and tinted buttons. Use `framed = false` on toolbar icons to keep press feedback without a persistent rim. |
| `GlassActionButton` | Merge | Async action button with a trailing arrow droplet that melts in on press |
| `GlassButtonGroup` | Share | Related actions sharing one unified body of Liquid Glass |
| `GlassTabs` | Travel | Segmented control with a spring-driven sliding lens (tap & drag) |
| `GlassTabBar` | Navigate | Floating tab bar with badges and drag scrubbing. Use `GlassTabBarItem(isAction = true, …)` with `onReselect` for a menu that stays clickable while selected. |
| `GlassBadge` | Flow | Compact `22.dp` shimmering pill badge for single short words |
| `GlassTag` | Label | Static inline status, e.g. `GlassTag("Active", tone = GlassTagTone.Success, showDot = true)`. Supports a leading icon, content slots and custom colors. |
| `GlassCard` | Hold | Continuous-corner frosted/clear glass card (optional clipped aurora glow) |
| `GlassSlideToConfirm` | Drag | Slide-to-confirm track with shimmer label, pending & success states |
| `GlassSlider` | Slide | Range slider whose pill thumb opens into a clear refracting lens on hold |
| `GlassSwitch` | Flip | Refined circular-thumb toggle with drag support & liquid droplet press |
| `GlassCheckbox` | Tick | `Square` & `Circle` checkboxes under a clear glossy cap |
| `GlassInput` | Type | Frosted text field with pinch-off clear droplet & shake validation |
| `GlassSearch` | Find | Search field with budding layer droplets & unfolding results card |
| `GlassSelect` | Stretch | Grouped options and checkmarks. `Sm` and `Md` use compact rows starting at `40.dp`. Larger sizes start at `48.dp`. Rows expand for tall content. |
| `GlassDropdownMenu` / `GlassOptionsMenu` | Open/Grow | Floating menu with icons, checks and dividers. Touch, pointer hover and keyboard focus highlight the row. Scrolling cancels the press. |
| `GlassPopover` / `GlassPopoverAction` | Unfold | Compact anchored popover with recessed pill action buttons |
| `GlassDialog` / `GlassDialogTextField` / `GlassDialogButton` | Rise | Frosted dialog with a `titleTrailing` slot for close controls, configurable window `properties` and equal-width actions |
| `GlassAccordion` | Part | Stacked glass pills that expand smoothly into cards |
| `GlassNotify` / `GlassNotifyHost` | Notify | Top messages and determinate or indeterminate tasks |
| `GlassToast` / `GlassToastHost` | Toast | Swipeable bottom actions with hover-aware timeout |
| `GlassIcon` / `GlassIcons` | Icon | Theme-aware vectors for display and slots |
| `GlassDateReel` | Wheel | Drum-style time picker with a central `Liquid` selection lens bar |

## Running the Sample Showcase

The Android and desktop examples share a gallery. Toggle the theme or open the icon browser at the top right. Choose Notify for a top message, Toast for an undo action, or Progress for a simulated download. Tap one of the six status marks to see both hosts together. The sample records the underlying content only while a message is visible on a device that supports the effect.

```bash
# Desktop (JVM)
./gradlew :sample:desktopApp:run

# Android Debug APK
./gradlew :sample:androidApp:assembleDebug

# Publish to local Maven (~/.m2)
./gradlew :liquid-glass:publishToMavenLocal
```

## Targets

- **Android** (`minSdk 26`, `compileSdk 37.2` required by `backdrop:2.0.2` / Compose `1.13.0`)
- **Desktop (JVM 17)** (Windows / macOS / Linux)

## Acknowledgements

- Design language inspired by [bilalgursen/liquid-glass](https://github.com/bilalgursen/liquid-glass) (MIT).
- GPU backdrop & refraction primitives powered by [Kyant0/AndroidLiquidGlass (`backdrop`)](https://github.com/Kyant0/AndroidLiquidGlass) (Apache-2.0).

## License

Licensed under the **MIT + No Capture License (MITNC-1.1)** (`SPDX-License-Identifier: LicenseRef-MITNC-1.1`).
This is a **source-available** license (not OSI open source). See [LICENSE](LICENSE) for full terms.
