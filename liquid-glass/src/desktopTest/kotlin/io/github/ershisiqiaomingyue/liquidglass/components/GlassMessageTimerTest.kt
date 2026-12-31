package io.github.ershisiqiaomingyue.liquidglass.components

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

class GlassMessageTimerTest {
    @Test fun pauseAndResumeUseTheBalanceEvenBetweenTicks() = runBlocking {
        val clock = TestTimeSource()
        val timer = GlassMessageTimer(3_200, clock)
        assertEquals(1f, timer.fraction)
        assertEquals(4L, timer.seconds)
        val expected = listOf(3_200L, 1_930L)
        for (balance in expected) {
            assertEquals(balance, timer.remainingMs)
            try {
                timer.awaitTimeout(drawRing = true) {
                    clock += 1270.milliseconds
                    throw CancellationException("Pressed")
                }
                fail("A pause must cancel the running wait")
            } catch (_: CancellationException) {
                assertEquals(balance - 1_270, timer.remainingMs)
            }
            clock += 90_000.milliseconds // pressing or hovering does not consume the balance
        }
        assertEquals(1L, timer.seconds)
        var requested = 0L
        timer.awaitTimeout(drawRing = true) {
            requested += it
            clock += it.milliseconds
        }
        assertEquals(660L, requested)
        assertEquals(0L, timer.remainingMs)
        assertEquals(0f, timer.fraction)
        assertEquals(0L, timer.seconds)
    }

    @Test fun lateWakeUpsAreChargedOnceAndNotificationsNeedOnlyOneWait() = runBlocking {
        val clock = TestTimeSource()
        val timer = GlassMessageTimer(60_000, clock)
        var draws = 0
        timer.awaitTimeout(drawRing = true) {
            assertEquals(if (draws == 0) 1_000L else 999L, it)
            if (draws == 1) {
                assertEquals(59L, timer.seconds)
                assertEquals(58_999L, timer.remainingMs)
            }
            clock += if (draws++ == 0) 1_001.milliseconds else 65_000.milliseconds
        }
        assertEquals(2, draws)
        assertEquals(0L, timer.remainingMs)
        val notification = GlassMessageTimer(4_500, clock)
        var waits = 0
        notification.awaitTimeout(drawRing = false) {
            waits++
            assertEquals(4_500L, it)
            clock += it.milliseconds
        }
        assertEquals(1, waits)
        assertEquals(0L, notification.remainingMs)
    }

    @Test fun longUndoOnlyWakesWhenTheSecondsLabelChanges() = runBlocking {
        val clock = TestTimeSource()
        val timer = GlassMessageTimer(60_000, clock)
        var waits = 0L
        timer.awaitTimeout(drawRing = true) {
            assertEquals(60L - waits, timer.seconds)
            assertEquals(1000L, it)
            waits++
            clock += it.milliseconds
        }
        assertEquals(60L, waits)
        assertEquals(0L, timer.seconds)
    }

    @Test fun aShortDelayHasNoMinimumLifetimeOrExtraFrame() = runBlocking {
        val clock = TestTimeSource()
        val timer = GlassMessageTimer(1, clock)
        timer.awaitTimeout(drawRing = true) {
            assertEquals(1L, it)
            clock += it.milliseconds
        }
        timer.awaitTimeout(drawRing = true) { fail("Already timed out") }
        assertEquals(0L, timer.seconds)
        assertTrue(GlassMessageTimer(Long.MAX_VALUE).seconds > 0)
    }
}
