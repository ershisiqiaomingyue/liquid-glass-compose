---
name: liquid-glass-compose
license: LicenseRef-MITNC-1.1 (see LICENSE)
description: "Use the liquid-glass-compose Kotlin library to build, migrate or troubleshoot Android and Compose Desktop screens. 适用于接入 Liquid Glass Compose 液态玻璃组件库、替换控件、定制图标插槽、处理通知进度和排查玻璃渲染性能。"
---

# Liquid Glass Compose

先查看调用方的 Gradle 依赖、目标平台和现有 Compose 入口。优先沿用已接入的版本、主题、状态和事件回调。只替换用户指定的界面层，保留导航、数据流、无障碍语义和多语言资源。

## 按任务查阅

- **首次接入、明暗主题、背景折射或滚动卡顿**，读 [接入与渲染](references/integration.md)。确认目标项目能解析库，再选择纯色或背景采样。
- **替换已有控件、图标、插槽或弹出菜单**，读 [控件选型](references/components.md)。先找已有组件和公开插槽，避免在业务页重写玻璃、选择动画或弹层。
- **顶部通知、底部撤销、危险确认或下载进度**，读 [消息与进度](references/feedback.md)。将消息状态放在稳定的宿主中，避免重组时重复触发。
- **需要可编译的起点**，参考 [GlassPreferences.kt](assets/GlassPreferences.kt)。按需取用其中的页面容器或控件。已有宿主时只接入内容，按项目调整包名和文案。

## 适配与验证

1. 核对目标版本的公开签名。包名前缀为 `io.github.ershisiqiaomingyue.liquidglass`，主题与图标集在 `.core`，控件和消息状态在 `.components`。源码检出时可从 `liquid-glass/src/commonMain/kotlin/` 查找。仅有依赖时以解析到的源码包或 IDE 声明为准。
2. 沿用项目的 `darkTheme` 和尺寸约束。把 `LiquidGlassTheme` 与 `GlassBackdropHost` 放到共享页面边界。单个组件用参数或局部 Provider 覆盖。若当前依赖缺少接口，先选择该版本可用的替代方式，说明差异和升级条件。
3. 用调用方的 Gradle Wrapper 编译受影响的目标。涉及交互时，验证实际状态变化、长文本、明暗主题和轻量渲染。区分已编译、已运行和未实测的部分。用用户的语言说明改动及验证结果。
