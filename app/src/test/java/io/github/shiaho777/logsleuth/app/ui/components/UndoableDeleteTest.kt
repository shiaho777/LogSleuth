package io.github.shiaho777.logsleuth.app.ui.components

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UndoableDeleteTest {
    @Test
    fun deleteAllCapturesOnlyTheRowsThatWereOnScreen() = runTest {
        val rows = mutableListOf(1L, 2L)
        val deletion = UndoableDelete(this, { testScheduler.currentTime }) { rows.removeAll(it) }
        deletion.request(rows, all = true)
        advanceTimeBy(3_000)
        rows.add(3L)
        assertEquals(1_000L, deletion.pending.value!!.remainingMillis())
        advanceUntilIdle()
        assertEquals(listOf(3L), rows)
        assertNull(deletion.pending.value)
    }

    @Test
    fun staleActionCannotUndoTheNewRequest() = runTest {
        val deleted = mutableListOf<Long>()
        val deletion = UndoableDelete(this, { testScheduler.currentTime }) { deleted.addAll(it) }
        deletion.request(listOf(1L))
        val old = deletion.pending.value!!
        deletion.request(listOf(2L))
        deletion.undo(old)
        advanceUntilIdle()
        assertEquals(listOf(1L, 2L), deleted)
    }

    @Test
    fun duplicateClicksDoNotCommitOrRestartTheCountdown() = runTest {
        val deleted = mutableListOf<Long>()
        val deletion = UndoableDelete(this, { testScheduler.currentTime }) { deleted.addAll(it) }
        deletion.request(listOf(1L))
        advanceTimeBy(2_000)
        deletion.request(listOf(1L))
        val pending = deletion.pending.value!!
        assertEquals(2_000L, pending.remainingMillis())
        deletion.undo(pending)
        advanceUntilIdle()
        assertEquals(emptyList<Long>(), deleted)
    }

    @Test
    fun aLaterRequestDoesNotCancelDeletionAlreadyInProgress() = runTest {
        val deleted = mutableListOf<Long>()
        val deletion = UndoableDelete(this, { testScheduler.currentTime }) {
            delay(250)
            deleted.addAll(it)
        }
        deletion.request(listOf(1L))
        advanceTimeBy(4_000)
        runCurrent()
        assertEquals(setOf(1L), deletion.hiddenIds.value)
        deletion.request(listOf(1L, 2L))
        assertEquals(setOf(2L), deletion.pending.value!!.ids)
        deletion.undo(deletion.pending.value!!)
        advanceUntilIdle()
        assertEquals(listOf(1L), deleted)
        assertEquals(emptySet<Long>(), deletion.hiddenIds.value)
    }
}
