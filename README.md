# Liquid Glass Compose

> **Liquid Glass UI component library for Kotlin Multiplatform & Compose Multiplatform** — featuring live GPU backdrop refraction, uniform crystalline highlights, jelly spring physics, and 20 ready-to-use components for Android & Desktop.

[English](README.md) · [简体中文](README.zh-CN.md)

[![License: MITNC-1.1](https://img.shields.io/badge/license-MITNC--1.1-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-7F52FF.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)
[![Targets](https://img.shields.io/badge/targets-Android%20%7C%20Desktop-34C759.svg)](#targets)

---

## Highlights

- **Real GPU backdrop refraction** powered by [`io.github.kyant0:backdrop`](https://github.com/Kyant0/AndroidLiquidGlass) (`2.0.2`), with automatic frosted fallback outside a `GlassBackdropHost`.
- **Four surface presets**: `Hybrid` (default controls), `Liquid` (deep clear refraction + dispersion), `Frosted` (creamy 24dp Gaussian blur cards), and `Clear` (zero-blur lens glass), plus `Tinted` material.
- **Full desktop & touch polish**: hover pearl sheen, hand cursor (`PointerIcon.Hand`), anisotropic jelly wobble springs (`wobbleX` / `wobbleY`), drag-to-scrub `Tabs` / `TabBar` / `Switch`, auto-dismiss `Toast` (pauses on hover).
- **20 production-ready components** with full `GlassSize` / `GlassBadgeSize` scaling, flexible `leadingContent` / `trailingContent` / rich slots, and zero heavy icon-pack bloat (`GlassIcons` built-in 1.5dp outline vectors).
- **Live Component Showcase / Debug Inspector** included in `:sample` for Android & Desktop.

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

## Sizing & Slots (v0.2.0)

Every control supports consistent sizing (`GlassSize.Sm` / `Md` / `Lg`, `GlassBadgeSize.Sm` / `Md` / `Lg`) and composable slots (`leadingContent`, `trailingContent`, `optionContent`, `bodyContent`, `labelContent`, `thumbContent`, `dropletContent`, and Toast action buttons) while remaining 100% backward-compatible via default parameters:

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

## Component Catalog (20 Verbs)

| Component | Verb | Description |
| :--- | :--- | :--- |
| `GlassButton` / `GlassIconButton` | Press | Clear & tinted capsule buttons, circular icon buttons, gel pull drag |
| `GlassActionButton` | Merge | Async action button with a trailing arrow droplet that melts in on press |
| `GlassButtonGroup` | Share | Related actions sharing one unified body of Liquid Glass |
| `GlassTabs` | Travel | Segmented control with a spring-driven sliding lens (tap & drag) |
| `GlassTabBar` | Navigate | Floating capsule bottom tab bar with badge support & drag scrubbing |
| `GlassBadge` | Flow | Compact `22.dp` shimmering pill badge for single short words |
| `GlassCard` | Hold | Continuous-corner frosted/clear glass card (optional clipped aurora glow) |
| `GlassSlideToConfirm` | Drag | Slide-to-confirm track with shimmer label, pending & success states |
| `GlassSlider` | Slide | Range slider whose pill thumb opens into a clear refracting lens on hold |
| `GlassSwitch` | Flip | Refined circular-thumb toggle with drag support & liquid droplet press |
| `GlassCheckbox` | Tick | `Square` & `Circle` checkboxes under a clear glossy cap |
| `GlassInput` | Type | Frosted text field with pinch-off clear droplet & shake validation |
| `GlassSearch` | Find | Search field with budding layer droplets & unfolding results card |
| `GlassSelect` | Stretch | `48.dp` capsule select dropdown with groups & check indicators |
| `GlassDropdownMenu` / `GlassOptionsMenu` | Open/Grow | Floating frosted menu with icons, shortcuts, checks & dividers |
| `GlassPopover` / `GlassPopoverAction` | Unfold | Compact anchored popover with recessed pill action buttons |
| `GlassDialog` / `GlassDialogTextField` / `GlassDialogButton` | Rise | Modal frosted dialog with `34.dp` corners & 50/50 pill actions |
| `GlassAccordion` | Part | Stacked glass pills that expand smoothly into cards |
| `GlassToastHost` / `rememberGlassToastState` | Arrive | Swipeable stacked toasts with auto-dismiss timer (pauses on hover) |
| `GlassDateReel` | Wheel | Drum-style time picker with a central `Liquid` selection lens bar |

## Running the Sample Showcase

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
