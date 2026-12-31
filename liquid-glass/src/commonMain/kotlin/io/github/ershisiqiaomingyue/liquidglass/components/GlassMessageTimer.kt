package io.github.ershisiqiaomingyue.liquidglass.components

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.delay
import kotlin.time.TimeSource

internal val LocalToastTimer = staticCompositionLocalOf<GlassMessageTimer?> { null }

/** A single monotonic clock controls expiry, the close ring and the optional seconds label. */
@Stable
internal class GlassMessageTimer(
    val durationMs: Long,
    private val clock: TimeSource = TimeSource.Monotonic,
) {
    init { require(durationMs > 0L) }

    var remainingMs by mutableLongStateOf(durationMs)
        private set
    val fraction: Float get() = (remainingMs.toDouble() / durationMs).toFloat()
    val seconds by derivedStateOf { if (remainingMs > 0L) 1 + (remainingMs - 1) / 1000 else 0L }

    /** Cancellation on hover/press saves the balance. A late frame cannot extend the deadline. */
    suspend fun awaitTimeout(drawRing: Boolean, wait: suspend (Long) -> Unit = { delay(it) }) {
        val start = clock.markNow()
        val balance = remainingMs
        val interval = (durationMs / 160L).coerceIn(20L, 200L)
        fun tick() {
            remainingMs = (balance - start.elapsedNow().inWholeMilliseconds).coerceAtLeast(0L)
        }
        try {
            while (remainingMs > 0L) {
                // Long undo windows need just one wake-up per displayed second. Align to
                // the next digit change even when a press paused between ticks.
                val next = when {
                    !drawRing -> remainingMs
                    durationMs >= 30_000L -> (remainingMs - 1L) % 1000L + 1L
                    else -> minOf(remainingMs, interval)
                }
                wait(next)
                tick()
            }
        } finally {
            tick()
        }
    }
}
