# Liquid Glass Compose

> 面向 **Kotlin Multiplatform & Compose Multiplatform** 的 **Liquid Glass（液态玻璃）组件库** —— 内置真实 GPU 实时折射、360° 均匀白晶高光、各向异性果冻弹簧物理与 20 个开箱即用的跨端组件（Android & Desktop）。

[English](README.md) · [简体中文](README.zh-CN.md)

[![License: MITNC-1.1](https://img.shields.io/badge/license-MITNC--1.1-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-7F52FF.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)

---

## 核心特性

- **真实 GPU 背景折射**：基于 [`io.github.kyant0:backdrop`](https://github.com/Kyant0/AndroidLiquidGlass)（`2.0.2`），在 `GlassBackdropHost` 内实时采样、高斯模糊并折射背后内容；无宿主时自动优雅降级为高质量磨砂高光。
- **四种玻璃材质**：`Hybrid`（控件默认）、`Liquid`（深边缘折射 + 色散）、`Frosted`（`24dp` 柔和奶油磨砂卡片）、`Clear`（零模糊透视镜），另支持 `Tinted` 彩色玻璃按钮。
- **桌面与触控全适配**：完整 Hover 珠光配色 + `PointerIcon.Hand` 手型光标、果冻弹性 `wobbleX / wobbleY` 弹簧、支持拖拽滑选的 `Tabs` / `TabBar` / `Switch`、支持悬停暂停与自动消失的 `Toast`。
- **20 个全套组件**：v0.2.0 起全组件支持 `GlassSize` / `GlassBadgeSize` 尺寸缩放以及 `leadingContent` / `trailingContent` / `optionContent` / `bodyContent` / Toast Action 等任意 Composable 插槽（全部带默认值，100% 向后兼容）；零臃肿图标包依赖（内置 `GlassIcons` 细线矢量图标），并附带独立 `:sample` **组件展示与光学 Debug 页面**。

## 快速接入

### 方式一：JitPack（推荐用于外部项目）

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

### 方式二：Gradle Composite Build（本地多项目联调）

```kotlin
// settings.gradle.kts
includeBuild("../liquid-glass-compose")

// build.gradle.kts
implementation("io.github.ershisiqiaomingyue:liquid-glass:0.2.0")
```

### 最小示例

```kotlin
@Composable
fun MyApp() {
    LiquidGlassTheme(darkTheme = false, defaultSurface = GlassSurface.Hybrid) {
        GlassBackdropHost(
            background = {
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
                    // 自动实时磨砂折射背后经过的任何内容
                }
            }
        }
    }
}
```

## 运行演示 App

```bash
# Desktop 预览（Windows / macOS / Linux）
./gradlew :sample:desktopApp:run

# 构建 Android Debug APK
./gradlew :sample:androidApp:assembleDebug

# 发布到本地 Maven 仓库 (~/.m2)
./gradlew :liquid-glass:publishToMavenLocal
```

## 致谢

- 设计语言与交互物理灵感来自 [bilalgursen/liquid-glass](https://github.com/bilalgursen/liquid-glass)（MIT）。
- 跨平台 GPU 背景采样与折射原语来自 [Kyant0/AndroidLiquidGlass（`backdrop`）](https://github.com/Kyant0/AndroidLiquidGlass)（Apache-2.0）。

## 许可协议

本项目采用 **MIT + No Capture License (MITNC-1.1)**（`SPDX-License-Identifier: LicenseRef-MITNC-1.1`），属于 **Source-Available** 协议（非 OSI 定义的传统开源协议）。完整条款见 [LICENSE](LICENSE)。
