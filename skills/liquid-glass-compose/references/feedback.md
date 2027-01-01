# 消息与进度

## 选择宿主

[GlassPreferences.kt](../assets/GlassPreferences.kt) 展示了可直接运行的两个宿主。将它们放在 `BoxScope` 中，排在页面内容之后，避免消息挤动列表。在稳定的页面或应用边界各保留一份状态，按消息是否需要跨页面存续选择范围。用点击回调或事件收集器发消息，在 UI 线程更新状态。

| 场景 | 调用 |
| --- | --- |
| 顶部短提示 | `rememberGlassNotifyState()` 配 `GlassNotifyHost`，用 `Alignment.TopCenter`，避开状态栏。通过 `notify.show("已保存", kind = GlassToastKind.Success)` 显示。 |
| 底部可操作消息 | `rememberGlassToastState(maxVisible = 1)` 配 `GlassToastHost`，用 `Alignment.BottomCenter`，避开键盘和底部导航。`toast.show("已移除", durationMs = 60_000L, actionLabel = "撤销", onActionClick = undo)`。 |
| 等待用户明确确认 | `toast.confirm("删除草稿？", actionLabel = "删除", dangerous = true, onConfirm = remove)`。仅点击标明的操作会执行回调。关闭、滑走和替换都视为取消。 |
| 自定义消息内容 | 用 `GlassNotify` 或 `GlassToast` 的 `leadingContent`、`trailingContent`、`action`、`content`。完全替换宿主的 `content` 时绑定其 `dismiss` 回调，操作用 `state.performAction(message.id)` 防止重复执行。 |

状态用 `GlassToastKind.Info / Success / Warning / Error / Danger / Confirm`。`Danger` 表示即将执行的危险操作，`Error` 表示已经失败。优先用内置状态图标与计时器。`durationMs` 为正时自动关闭，悬停、按压或滑动暂停。小于等于零时等待手动关闭。把 `dismissLabel` 和操作文案接到项目的本地化资源。

顶部、底部都用 Host 承载手势，左右短拖回弹，长拖和轻扫从同侧滑出。弹窗内预留横向绘制空间，避免在卡片边缘裁切。自定义关闭不能执行撤销或确认动作。

进度胶囊根据内容调整宽度。需要在完成时只显示对勾与文案，传入 `GlassProgress(completed = true, showCompletedPercent = false)`。为保持自适应布局，优先设置 `widthIn(max = …)`。

菜单、选择器和设置行可以通过 `LocalGlassMenuHighlight` 指定反馈基色。按下、悬停和选中使用基色的 80%、60% 和 45% 不透明度。危险项保留警示色。

## 一个任务沿用一条通知

每个 `GlassNotifyState` 支持一个固定进度任务。`startProgress` 返回的 ID 贯穿任务。未知总量传 `null`，到达总量时最多显示 99%，业务确认成功后才调用 `completeProgress`。失败用 `failProgress`。不再追加新的成功提示或第二根进度条。

下面的函数由调用方在 UI 协程中调用。下载、校验和调度由业务层完成，进度回调需回到 UI 线程。调用方处理重新抛出的异常，避免再弹一次相同错误。

```kotlin
import io.github.ershisiqiaomingyue.liquidglass.components.GlassNotifyState
import kotlin.coroutines.cancellation.CancellationException

suspend fun showTransfer(
    notify: GlassNotifyState,
    receiveAndVerify: suspend (onBytes: (Long, Long?) -> Unit) -> Boolean,
) {
    val id = notify.startProgress("正在下载")
    try {
        val verified = receiveAndVerify { received, total ->
            notify.updateProgress(id, done = received, total = total)
        }
        if (verified) notify.completeProgress(id, "下载完成")
        else notify.failProgress(id, "校验失败")
    } catch (cancelled: CancellationException) {
        notify.dismiss(id)
        throw cancelled
    } catch (failure: Exception) {
        notify.failProgress(id, "下载失败")
        throw failure
    }
}
```

任务已被关闭、替换或完成时，更新会返回 `false`。丢弃迟到的 UI 更新，避免重建被用户关闭的通知。关闭提示本身不会停止业务任务。

## 需要透出滚动页面时

当消息要折射实际页面控件时，可在现有 `GlassBackdropHost` 里使用下列容器。它自带两个消息宿主，替换原来的宿主即可。仅在有消息且平台支持时记录底层内容。保持消息在采样层外，避免把提示自身再次录入。

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import io.github.ershisiqiaomingyue.liquidglass.components.*
import io.github.ershisiqiaomingyue.liquidglass.core.*

@Composable
fun GlassFeedbackLayer(
    notify: GlassNotifyState,
    toast: GlassToastState,
    content: @Composable BoxScope.() -> Unit,
) {
    val visible by remember(notify, toast) {
        derivedStateOf { notify.messages.isNotEmpty() || toast.messages.isNotEmpty() }
    }
    val page = GlassTheme.colors.pageBg
    val behind = if (visible && GlassTheme.rendering != GlassRendering.Basic) {
        rememberLayerBackdrop {
            drawRect(page)
            drawContent()
        }
    } else null
    Box(Modifier.fillMaxSize()) {
        val source = if (behind == null) Modifier else Modifier.layerBackdrop(behind)
        Box(Modifier.fillMaxSize().then(source), content = content)
        CompositionLocalProvider(LocalGlassBackdrop provides behind) {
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
```
