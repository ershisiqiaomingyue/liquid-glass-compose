package io.github.ershisiqiaomingyue.liquidglass.components

import io.github.ershisiqiaomingyue.liquidglass.core.GlassIcons
import io.github.ershisiqiaomingyue.liquidglass.core.GlassIconDefaults
import org.junit.Assert.*
import org.junit.Test

class GlassMessagesTest {
    @Test fun messagesHaveDistinctSymbolsAndSurfacesIndependentOfAppAccent() {
        val defaults = GlassIconDefaults()
        val expected = mapOf(
            GlassToastKind.Info to GlassIcons.InfoMark,
            GlassToastKind.Success to GlassIcons.Check,
            GlassToastKind.Warning to GlassIcons.Exclamation,
            GlassToastKind.Error to GlassIcons.Close,
            GlassToastKind.Danger to GlassIcons.Exclamation,
            GlassToastKind.Confirm to GlassIcons.QuestionMark,
        )
        assertEquals(GlassToastKind.entries.toSet(), expected.keys)
        for ((kind, icon) in expected) assertSame(icon, defaults.messageIcon(kind))
        for (dark in listOf(false, true)) {
            assertEquals(expected.size, expected.keys.map { messageTone(it, dark).badge }.toSet().size)
        }
        val other = defaults.copy(warning = GlassIcons.AlertCircle, confirm = GlassIcons.Help)
        assertSame(GlassIcons.AlertCircle, other.messageIcon(GlassToastKind.Warning))
        assertSame(GlassIcons.Help, other.messageIcon(GlassToastKind.Confirm))
        assertSame(GlassIcons.Close, other.close)
    }

    @Test fun confirmationsRequireAnExplicitActionAndRunAtMostOnce() {
        for (host in listOf(GlassToastState(1), GlassNotifyState(1))) {
            var invoked = 0
            host.confirm("Apply?", "Apply") { invoked++ }
            val first = host.messages.single()
            assertEquals(0L, first.durationMs)
            assertEquals(GlassToastKind.Confirm, first.kind)
            host.dismiss(first.id)
            assertFalse(host.performAction(first.id))
            host.confirm("Delete?", "Delete", dangerous = true) { invoked++ }
            val removed = host.messages.single()
            host.show("Replaced")
            assertFalse(host.performAction(removed.id))
            assertEquals(0, invoked)
            host.confirm("Delete?", "Delete", dangerous = true) {
                assertTrue(host.messages.isEmpty())
                invoked++
                host.show("Done", kind = GlassToastKind.Success)
            }
            val last = host.messages.single()
            assertEquals(0L, last.durationMs)
            assertEquals(GlassToastKind.Danger, last.kind)
            assertTrue(host.performAction(last.id))
            assertFalse(host.performAction(last.id))
            assertEquals(1, invoked)
            assertEquals(GlassToastKind.Success, host.messages.single().kind)
        }
    }

    @Test fun onlyConfirmedCompletionReportsOneHundredPercent() {
        assertNull(GlassProgress().fraction)
        assertNull(GlassProgress(1024, 0).percent)
        assertNull(GlassProgress(3, -1).fraction)
        assertEquals(0, GlassProgress(-20, 100).percent)
        assertEquals(29, GlassProgress(29, 100).percent)
        assertEquals(99, GlassProgress(Long.MAX_VALUE, Long.MAX_VALUE).percent)
        assertEquals(.99f, GlassProgress(10, 5).fraction)
        assertEquals(100, GlassProgress(completed = true).percent)
        assertEquals(1f, GlassProgress(completed = true).fraction)
    }

    @Test fun taskKeepsItsIdentityWhileTotalsArriveAndVerificationFinishes() {
        val state = GlassNotifyState()
        val id = state.startProgress("Downloading")
        assertEquals(0L, state.messages.single().durationMs)
        assertTrue(state.updateProgress(id, 10, detail = "10 KB"))
        assertEquals("10 KB", state.messages.single().progress?.detail)
        assertTrue(state.updateProgress(id, 10, 20))
        assertEquals(50, state.messages.single().progress?.percent)
        assertTrue(state.updateProgress(id, 20, title = "Verifying"))
        assertEquals(99, state.messages.single().progress?.percent)
        assertTrue(state.completeProgress(id, "Ready"))
        val finished = state.messages.single()
        assertEquals(id, finished.id)
        assertEquals("Ready", finished.title)
        assertEquals(GlassToastKind.Success, finished.kind)
        assertEquals(100, finished.progress?.percent)
        assertEquals(1550L, finished.durationMs)
        assertFalse(state.updateProgress(id, 0))
        assertFalse(state.failProgress(id, "Late failure"))
        assertEquals(finished, state.messages.single())
    }

    @Test fun dismissedOrSupersededProgressCannotResurrectOrOverwriteNewTask() {
        val state = GlassNotifyState()
        val first = state.startProgress("First")
        val next = state.startProgress("Next")
        assertFalse(state.completeProgress(first, "Late"))
        state.dismiss(first)
        assertEquals(next, state.messages.single().id)
        state.dismiss(next)
        assertFalse(state.updateProgress(next, 100, 100))
        assertFalse(state.completeProgress(next, "Late"))
        assertTrue(state.messages.isEmpty())
    }

    @Test fun transientNoticesAndBottomActionsDoNotDisplaceTheTask() {
        val state = GlassNotifyState()
        val toast = GlassToastState(maxVisible = 1)
        val id = state.startProgress("Import", 10)
        toast.show("Deleted", durationMs = 60_000, icon = GlassIcons.Trash, actionLabel = "Undo") {
            state.show("Restored", icon = GlassIcons.Undo)
        }
        state.show("Previous")
        toast.messages.single().onActionClick!!.invoke()
        toast.clear()
        assertEquals(listOf("Import", "Restored"), state.messages.map { it.title })
        assertTrue(state.updateProgress(id, 4))
        assertEquals(40, state.messages.first().progress?.percent)
        assertTrue(state.failProgress(id, "Unavailable"))
        assertEquals(GlassToastKind.Error, state.messages.single().kind)
        assertNull(state.messages.single().progress)
        assertFalse(state.completeProgress(id, "Late"))
        assertTrue(toast.messages.isEmpty())
    }
}
