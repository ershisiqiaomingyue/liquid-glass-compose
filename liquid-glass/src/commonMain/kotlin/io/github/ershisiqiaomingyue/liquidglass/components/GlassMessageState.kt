package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector

/** Danger warns of a destructive operation. Error reports one that already failed. */
enum class GlassToastKind { Info, Success, Warning, Error, Danger, Confirm }

@Immutable
data class GlassToastMessage(
    val id: Long,
    val title: String,
    val description: String? = null,
    val kind: GlassToastKind = GlassToastKind.Info,
    /** Auto-dismiss delay in ms. Pass `<= 0L` to keep the toast visible until dismissed. */
    val durationMs: Long = if (kind == GlassToastKind.Confirm) 0L else 3200L,
    val icon: ImageVector? = null,
    val actionLabel: String? = null,
    val onActionClick: (() -> Unit)? = null,
    val progress: GlassProgress? = null,
)

/** Unknown totals are indeterminate. Receiving all bytes does not imply verification succeeded. */
@Immutable
data class GlassProgress(
    val done: Long = 0,
    val total: Long? = null,
    val completed: Boolean = false,
    val detail: String? = null,
    /** Keep numeric completion by default. A compact confirmation may opt for just the check and title. */
    val showCompletedPercent: Boolean = true,
) {
    val fraction: Float?
        get() = when {
            completed -> 1f
            total == null || total <= 0L -> null
            else -> (done.toDouble() / total).coerceIn(0.0, .99).toFloat()
        }
    val percent: Int?
        get() = when {
            completed -> 100
            total == null || total <= 0L -> null
            else -> (done.toDouble() * 100.0 / total).toInt().coerceIn(0, 99)
        }
}

/** Keep one state per host. Update from the UI thread. */
@Stable
sealed class GlassMessageState(protected val maxVisible: Int) {
    init { require(maxVisible > 0) }
    private var nextId = 1L
    val messages = mutableStateListOf<GlassToastMessage>()

    fun show(
        title: String,
        description: String? = null,
        kind: GlassToastKind = GlassToastKind.Info,
        durationMs: Long = if (kind == GlassToastKind.Confirm) 0L else 3200L,
        icon: ImageVector? = null,
        actionLabel: String? = null,
        onActionClick: (() -> Unit)? = null,
    ) {
        enqueue(GlassToastMessage(nextId++, title, description, kind, durationMs, icon, actionLabel, onActionClick))
    }

    /** Only the labelled action confirms. Closing, swiping or replacing the prompt cancels it. */
    fun confirm(
        title: String,
        actionLabel: String,
        description: String? = null,
        dangerous: Boolean = false,
        icon: ImageVector? = null,
        onConfirm: () -> Unit,
    ) {
        require(actionLabel.isNotBlank()) { "A confirmation needs a visible action label" }
        show(
            title, description, if (dangerous) GlassToastKind.Danger else GlassToastKind.Confirm,
            durationMs = 0L, icon = icon, actionLabel = actionLabel, onActionClick = onConfirm,
        )
    }

    /** Consume the live message first so a double tap or stale click cannot repeat an action. */
    fun performAction(id: Long): Boolean {
        val message = messages.firstOrNull { it.id == id } ?: return false
        val click = message.onActionClick ?: return false
        dismiss(id)
        click()
        return true
    }

    private fun enqueue(message: GlassToastMessage) {
        // A brief event must not evict a live task.
        val pinned = if (messages.firstOrNull()?.progress != null) 1 else 0
        messages.add(pinned, message)
        if (messages.size > maxVisible + pinned) {
            messages.removeAt(messages.lastIndex)
        }
    }

    protected fun startTask(title: String, total: Long?): Long {
        val id = nextId++
        val task = GlassToastMessage(id, title, durationMs = 0, progress = GlassProgress(total = total))
        if (messages.firstOrNull()?.progress != null) messages[0] = task else messages.add(0, task)
        return id
    }

    fun dismiss(id: Long) {
        messages.removeAll { it.id == id }
    }

    fun clear() = messages.clear()
}

@Stable
class GlassToastState(maxVisible: Int = 3) : GlassMessageState(maxVisible)

@Composable
fun rememberGlassToastState(maxVisible: Int = 3): GlassToastState =
    remember(maxVisible) { GlassToastState(maxVisible) }

/** A pinned task plus transient notifications. Updates to a replaced or dismissed task are ignored. */
@Stable
class GlassNotifyState(maxVisible: Int = 1) : GlassMessageState(maxVisible) {
    fun startProgress(title: String, total: Long? = null): Long = startTask(title, total)

    fun updateProgress(
        id: Long,
        done: Long,
        total: Long? = null,
        detail: String? = null,
        title: String? = null,
    ): Boolean = changeTask(id) { message, task ->
        message.copy(
            title = title ?: message.title,
            progress = task.copy(done = done, total = total ?: task.total, detail = detail),
        )
    }

    fun completeProgress(id: Long, title: String, durationMs: Long = 1550L): Boolean =
        changeTask(id) { message, task ->
            message.copy(
                title = title,
                kind = GlassToastKind.Success,
                durationMs = durationMs,
                progress = task.copy(completed = true, detail = null),
            )
        }

    fun failProgress(id: Long, title: String, durationMs: Long = 4000L): Boolean {
        val failed = changeTask(id) { message, _ ->
            message.copy(title = title, durationMs = durationMs, kind = GlassToastKind.Error, progress = null)
        }
        if (!failed) return false
        if (messages.size > maxVisible) messages.removeAt(messages.lastIndex)
        return true
    }

    private inline fun changeTask(
        id: Long,
        change: (GlassToastMessage, GlassProgress) -> GlassToastMessage,
    ): Boolean {
        val message = messages.firstOrNull() ?: return false
        val task = message.progress ?: return false
        if (message.id != id || task.completed) return false
        messages[0] = change(message, task)
        return true
    }
}

@Composable
fun rememberGlassNotifyState(maxVisible: Int = 1): GlassNotifyState =
    remember(maxVisible) { GlassNotifyState(maxVisible) }
