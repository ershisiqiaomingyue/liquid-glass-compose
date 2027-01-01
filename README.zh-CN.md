# Liquid Glass Compose

> 面向 Android 和桌面端的 Kotlin Multiplatform 液态玻璃组件库。用 Compose 实现折射、模糊、高光和交互动画。

[English](README.md) · [简体中文](README.zh-CN.md)

[![License: MITNC-1.1](https://img.shields.io/badge/license-MITNC--1.1-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4.21-7F52FF.svg)](https://kotlinlang.org)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4.svg)](https://www.jetbrains.com/compose-multiplatform/)

<p align="center">
  <img src="docs/images/studio.png" alt="深色内光与花瓣线条" width="32%" />
  <img src="docs/images/spectrum.png" alt="浅色光谱与轨道线条" width="32%" />
  <img src="docs/images/controls.png" alt="选择、搜索与表单控件" width="32%" />
</p>

---

## 核心特性

- **背景折射**　在支持的平台用 [`io.github.kyant0:backdrop`](https://github.com/Kyant0/AndroidLiquidGlass) 采样局部背景。纯色页面可跳过整页录制。
- **四种玻璃材质**　`Hybrid` 为默认样式，另有 `Liquid`、`Frosted` 和 `Clear`。可配合 `Tinted` 材质为按钮着色。
- **桌面与触控全适配**：完整 Hover 珠光配色 + `PointerIcon.Hand` 手型光标、果冻弹性 `wobbleX / wobbleY` 弹簧、支持拖拽滑选的 `Tabs` / `TabBar` / `Switch`、支持悬停暂停与自动消失的 `Toast`。
- **尺寸和插槽**　按钮、输入、选择和提示组件共用 `GlassSize`。可选用内置 `GlassIcons`，也可以传入自己的矢量图标或可组合内容。

## 编程助手技能

[Liquid Glass Compose 技能](skills/liquid-glass-compose/SKILL.md) 帮助编程助手选用控件、替换图标插槽、接入通知和优化渲染。附带一份 [Compose 设置页示例](skills/liquid-glass-compose/assets/GlassPreferences.kt)。

使用 Codex 时，把整个 `skills/liquid-glass-compose/` 文件夹复制到目标项目的 `.agents/skills/` 下。在该项目里新开会话即可调用。组件库的 Gradle 依赖见[快速接入](#快速接入)。

> $liquid-glass-compose 把设置页的下拉框和开关换成玻璃组件，保留原有布局和回调，保存成功后在顶部提示。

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

## 性能

Android 8 至 11 自动使用轻量绘制，Android 12 系列支持局部模糊，Android 13 及以上支持实时折射。应用可通过 `LocalReducedGlass` 为指定页面选择轻量模式。查看[真机滚动与静止测试](docs/performance.md)，包括测试数据、采样方法和验证范围。

## 尺寸、图标与插槽

在本地浏览器打开[图标库](docs/icons.html)，可按分类或名称查找 205 个图标。页面支持 A 柔线、C 双色、明暗主题、16 / 20 / 24 / 32 px 四档尺寸，以及静态和动效 SVG 导出。示例右上角的宫格按钮打开同一套图标。

<p align="center">
  <img src="docs/images/icons-round.png" alt="浅色主题的 A 柔线图标" width="43%" />
  <img src="docs/images/icons-duo.png" alt="深色主题的 C 双色图标" width="43%" />
</p>

组件库默认使用 `GlassIconStyle.Round`，示例默认展示 `Duo`。内置图标使用固定的深浅色和实色按钮配色。切换强调色或传入 `tint` 都不会改变它们。自定义矢量保留自身颜色。替换顺序为同侧内容插槽、组件指定的图标、主题默认图标。

```kotlin
GlassIconTheme(
    style = GlassIconStyle.Duo,
    defaults = GlassTheme.icons.copy(search = GlassIcons.Filter),
) {
    GlassSearch(query, onQueryChange)
    GlassIconButton(
        onClick = onAttach,
        contentDescription = "添加附件",
        iconContent = { GlassIcon(GlassIcons.Paperclip) },
    )
    GlassLoader(running = uploading)
}
```

点击内置图标按钮时，默认动效持续 500 ms。独立的 `GlassIcon` 默认静止，改变非空 `animationKey` 可以重播。`GlassIconTheme(animateClicks = false)` 关闭点击动效。`GlassLoader` 默认每 950 ms 转一圈，传入 `running = false` 后停止。也可通过 `LocalGlassMotionScale provides 0f` 关闭运动。

图标按需解析。维护者修改 [catalog.json](tools/icons/catalog.json) 后，在仓库根目录运行 `node tools/icons/generate.mjs`，用 `--check` 核对生成结果。普通 Gradle 构建不依赖 Node。

| 组件 | 尺寸 | 自定义内容 |
| --- | --- | --- |
| `GlassButton`、`GlassIconButton` | `GlassSize` | 普通按钮支持 `iconPosition`、首尾插槽或整体 `content`。图标按钮用 `contentDescription` 标注操作，工具栏可用 `framed = false` 去掉常驻外框。 |
| `GlassDialog` | 自适应 | `titleTrailing` 放关闭按钮，`properties` 保留窗口策略。操作区可放等宽的 `GlassDialogButton`。 |
| `GlassTag` | `GlassBadgeSize` | 用 `GlassTag("使用中", tone = GlassTagTone.Success, showDot = true)` 展示状态。支持中性、强调、成功、警告和危险五种配色，支持图标与首尾插槽。 |
| `GlassDropdownMenu`、`GlassSelect` | 菜单行至少 48 dp | 按下、悬停和键盘聚焦都有底色。滚动取消按压，禁用项无反馈。自定义菜单行可复用 `Modifier.glassMenuFeedback`。 |
| `GlassTabBar` | `height` | 再次点击已选导航项触发 `onReselect`，可用来重新打开菜单。 |
| `GlassInput`、`GlassSearch`、`GlassSelect` | `GlassSize` | `leadingIcon`、`trailingIcon` 放装饰图标。同侧有 `leadingContent` 或 `trailingContent` 时优先显示插槽。选择框保留下拉箭头。 |
| `GlassNotify`、`GlassToast` | `GlassSize` | 首尾图标和插槽、`content` 正文、`action` 操作。传入 `onDismiss` 显示关闭按钮，点击区域为 48 dp。 |
| `GlassCheckbox`、`GlassSwitch`、`GlassSlider` | `GlassSize` | 复选框与开关提供标签和尾部插槽，滑块提供首尾插槽。 |
| `GlassCard`、`GlassPopover`、`GlassDialog` | 按内容和约束布局 | 放入 `content`，对话框另有 `actions`。 |

`GlassSize.Sm`、`Md`、`Lg`、`Xl` 分别对应 32、40、48、64 dp 基准高度。提示组件会给多行文字和操作留出额外空间。单独展示矢量图标用 `GlassIcon`，可点击的图标用 `GlassIconButton`。

```kotlin
GlassInput(
    value = email,
    onValueChange = { email = it },
    leadingIcon = GlassIcons.Mail,
    trailingContent = {
        GlassIconButton(GlassIcons.Plus, onClick = onAdd, size = GlassSize.Sm, contentDescription = "添加")
    },
)
```

`GlassInput` 和 `GlassSearch` 共用 `GlassFieldStyle`。默认使用中性细边和随明暗切换的光标。通过 `LocalGlassFieldStyle` 可以分别覆盖光标、占位文字、聚焦底色、边线和宽度，错误提示保留危险色。

## 顶部通知和底部操作

顶部和底部的 Host 都支持向左或向右滑动。短拖松手回到原位，超过阈值或快速轻扫后沿手势方向滑出。浮层要给退场留出足够宽度，避免被小窗口裁切。滑动关闭不会执行消息上的操作。

进度胶囊随内容平滑调整宽度。默认保留完成百分比，设置 `GlassProgress(showCompletedPercent = false)` 可在完成后仅显示对勾和标题。为 `LocalGlassMenuHighlight` 提供导航栏选中底色，即可降低菜单、选择器和列表的反馈强度，危险项继续使用警示色。

<p align="center">
  <img src="docs/images/notify-success.png" alt="成功" width="32%" />
  <img src="docs/images/notify-warning.png" alt="警告" width="32%" />
  <img src="docs/images/notify-danger.png" alt="危险操作" width="32%" />
</p>
<p align="center">
  <img src="docs/images/toast-confirm.png" alt="需要确认的操作" width="44%" />
  <img src="docs/images/toast-undo.png" alt="带有倒计时的撤销" width="44%" />
</p>

[在手机上查看两个位置](docs/images/messages-dark.png)。`GlassNotify` 和 `GlassToast` 使用同一套圆形标记。信息、成功、警告、错误、危险和确认分别对应 `Info`、`Success`、`Warning`、`Error`、`Danger`、`Confirm`。传入 `leadingIcon` 或 `leadingContent` 即可替换整个标记。`GlassMessageIcon` 可单独使用。

```kotlin
notify.show("存储空间不足", kind = GlassToastKind.Warning)
toast.confirm("应用更改？", actionLabel = "确认") { applyChanges() }
toast.confirm("删除草稿？", actionLabel = "删除", dangerous = true) { deleteDraft() }
```

以上是三个独立的事件。`confirm` 会等待操作，点叉、划走或被新消息替换都会取消。只有点击标注了操作名称的按钮才执行回调。默认宿主会先移除消息，自定义宿主可以调用 `state.performAction(message.id)` 防止重复执行。

底部宿主在关闭键边缘显示剩余时间。10 秒及以上显示秒数，30 秒及以上每秒刷新一次。按住、悬停或拖动会暂停，松开后继续。传入 `durationMs = 0` 可关闭计时。顶部通知不显示关闭倒计时。

<p align="center">
  <img src="docs/images/progress-start.png" alt="下载开始 1%" width="32%" />
  <img src="docs/images/progress-active.png" alt="下载中 45%" width="32%" />
  <img src="docs/images/progress-complete.png" alt="下载完成 100%" width="32%" />
</p>

在页面内分别持有两个状态，离开页面时一起释放。将宿主放在页面内容之后，悬浮在列表上方。有底部导航时再留出导航栏的高度。

```kotlin
val notify = rememberGlassNotifyState()
val toast = rememberGlassToastState(maxVisible = 1)

Box(Modifier.fillMaxSize().safeDrawingPadding()) {
    GlassNotifyHost(notify, Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
    GlassToastHost(toast, Modifier.align(Alignment.BottomCenter).imePadding().padding(bottom = 24.dp))
}
```

以下调用分别放在任务启动、进度回调、校验成功和归档事件里。更新状态应在 UI 线程执行。

```kotlin
val id = notify.startProgress("正在下载", total = 100)
notify.updateProgress(id, done = 42)
notify.completeProgress(id, "下载完成")

toast.show("已归档", durationMs = 60_000, actionLabel = "撤销") {
    restoreBoard()
}
```

- 顶部任务显示转圈、百分比和标题。总量未知时省略百分比，可传 `detail` 显示已下载大小。校验前最多显示 99%，确认成功后同一胶囊显示对勾和 100%。失败用 `failProgress`。
- 关闭提示只移除界面消息。若还要取消业务任务，使用宿主的 `content` 插槽连接取消逻辑。任务被关闭或替换后，旧 ID 的回调会返回 `false`。
- 纯色页用 `GlassBackdropHost(backgroundColor = page) { … }`。有照片、网格或反光内容时，在局部使用带 `background` 的重载，保留真实背景折射。

## 运行演示 App

Android 和桌面示例默认打开同一个组件页。右上角切换明暗和图标库，点击 Notify 查看顶部消息，点击 Toast 查看底部撤销，点击 Progress 预览模拟下载。点按下面的六个状态可同时预览两种位置。示例只在提示可见时为它提供下层内容。使用轻量模式时不录制背景。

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
