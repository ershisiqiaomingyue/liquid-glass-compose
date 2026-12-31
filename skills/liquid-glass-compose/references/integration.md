# 接入与渲染

## 先识别依赖

查看 `settings.gradle.kts`、模块的 `build.gradle.kts` 和版本目录。若已有依赖，沿用其来源和版本。只安装技能不会引入 Kotlin 库。

同一 Gradle 构建里已有 `:liquid-glass` 模块时，在目标的依赖块写 `implementation(project(":liquid-glass"))`。单独检出 [组件库源码](https://github.com/ershisiqiaomingyue/liquid-glass-compose) 时，可以使用 Gradle Composite Build。以下示例假定两个仓库为同级目录。

```kotlin
// 应用根目录的 settings.gradle.kts
includeBuild("../liquid-glass-compose")
```

```kotlin
// Compose Multiplatform 模块的 build.gradle.kts
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.ershisiqiaomingyue:liquid-glass:0.2.0")
        }
    }
}
```

纯 Android 工程把同一条 `implementation` 写进消费模块的 `dependencies`。以上坐标与本地源码的 `GROUP`、模块名和 `VERSION_NAME` 对应，依靠 Gradle 的模块替换解析。更新源码后再次核对 `gradle.properties`。使用远程制品前核对实际发布版本及所需 API，工作区可能包含尚未发布的组件。

当前源码面向 Android 和 JVM Desktop，JVM 字节码目标为 17，库的 Android minSdk 为 26。多平台应用含其他目标时，只把依赖和使用它的代码放入兼容的源集。构建工具版本以组件库的 `gradle/libs.versions.toml` 为准，不要连带改动无关模块。

## 选择背景

共享容器的最小用法见 [GlassPreferences.kt](../assets/GlassPreferences.kt)。`LiquidGlassTheme(darkTheme = …)` 接收宿主的实际明暗状态。默认值为浅色。已有 Material 主题时可在其内部提供玻璃主题。

| 页面需要 | 选择 |
| --- | --- |
| 设置页、纯色列表 | `GlassBackdropHost { … }` 走纯色路径，无须录制整页。浅色或深色使用 `GlassTheme.colors.pageBg`。 |
| 希望纯色页面多一点边缘光 | 在相应子树用 `CompositionLocalProvider(LocalGlassLighting provides GlassLighting.EdgeLight)`，或试用 `GlassLighting.Studio`。 |
| 照片、壁纸、滚动内容在玻璃后方可见 | 使用 `background` 重载。放入要采样的内容，前景控件只绘制一次。一个宿主可供多个控件共享。 |
| 希望光色只出现在玻璃内部 | 在 `background` 重载上另传 `reflection = { drawGlassLights() }`。只在支持采样时生效。 |

以下容器可以直接接收现有的背景和前景。`reflection` 可省略。

```kotlin
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import io.github.ershisiqiaomingyue.liquidglass.core.*

@Composable
fun GlassScene(
    darkTheme: Boolean,
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.() -> Unit,
) {
    LiquidGlassTheme(darkTheme = darkTheme) {
        GlassBackdropHost(
            reflection = { drawGlassLights(strength = 0.55f) },
            background = background,
            content = content,
        )
    }
}
```

## 调整成本

- 读取 `GlassTheme.rendering`。`Basic` 使用轻量绘制，`Blur` 可局部模糊，`Refraction` 可进行着色器折射。以运行时能力为准。Android 10 走 `Basic`，不需要自行做 CPU 模糊。
- `CompositionLocalProvider(LocalReducedGlass provides true)` 可切换到轻量绘制。减少运动另用 `LocalGlassMotionScale provides 0f`，只关闭图标点击动效可用 `GlassIconTheme(animateClicks = false)`。
- 长列表复用同一宿主，给惰性列表项稳定的 key。关闭不可见的加载和装饰动画。需要通知折射列表时，参照 [消息与进度](feedback.md) 的按需采样，避免循环采样自身。
- 诊断滚动时在同一设备、数据和构建类型下对比正常渲染和轻量路径的帧时间。强制 `Basic` 可验降级界面，旧设备性能仍需实测。
