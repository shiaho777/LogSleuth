package io.github.shiaho777.logsleuth.app.ui.components

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class PendingDelete(
    val ids: Set<Long>,
    val all: Boolean,
    private val deadline: Long,
    private val now: () -> Long,
) {
    fun remainingMillis(): Long = (deadline - now()).coerceAtLeast(0L)
}

internal class UndoableDelete(
    private val scope: CoroutineScope = deletionScope,
    private val now: () -> Long = { System.nanoTime() / 1_000_000L },
    private val delete: suspend (Set<Long>) -> Unit,
) {
    private companion object {
        val deletionScope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    }

    private val hidden = MutableStateFlow<Set<Long>>(emptySet())
    val hiddenIds = hidden.asStateFlow()
    private val current = MutableStateFlow<PendingDelete?>(null)
    val pending = current.asStateFlow()
    private var timer: Job? = null

    fun request(ids: Collection<Long>, all: Boolean = false) {
        val previous = current.value
        val targets = ids.toSet() - hidden.value
        if (targets.isEmpty()) return
        timer?.cancel()
        val next = PendingDelete(targets, all, now() + 4_000L, now)
        hidden.value += targets
        current.value = next
        if (previous != null) commit(previous)
        timer = scope.launch {
            delay(next.remainingMillis())
            if (current.compareAndSet(next, null)) {
                timer = null
                commit(next)
            }
        }
    }

    private fun commit(request: PendingDelete) {
        scope.launch {
            try {
                delete(request.ids)
            } finally {
                hidden.value -= request.ids
            }
        }
    }

    fun undo(request: PendingDelete) {
        if (request.remainingMillis() > 0 && current.compareAndSet(request, null)) {
            timer?.cancel()
            timer = null
            hidden.value -= request.ids
        }
    }
}
