package io.github.shiaho777.logsleuth.app.ui.sessions

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.shiaho777.logsleuth.app.core.sessions.SessionDeleter
import io.github.shiaho777.logsleuth.app.core.export.SessionExporter
import io.github.shiaho777.logsleuth.app.core.importer.LogImporter
import io.github.shiaho777.logsleuth.app.data.db.SessionDao
import io.github.shiaho777.logsleuth.app.data.db.SessionEntity
import io.github.shiaho777.logsleuth.app.service.RecordingManager
import io.github.shiaho777.logsleuth.app.service.RecordingState
import java.io.File
import io.github.shiaho777.logsleuth.app.ui.components.PendingDelete
import io.github.shiaho777.logsleuth.app.ui.components.UndoableDelete
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** A session row plus its log file's size, resolved off the main thread. */
data class SessionRow(val session: SessionEntity, val sizeBytes: Long)

@HiltViewModel
class SessionsViewModel @Inject constructor(
    private val sessionDao: SessionDao,
    private val sessionDeleter: SessionDeleter,
    private val exporter: SessionExporter,
    private val importer: LogImporter,
    private val recordingManager: RecordingManager,
) : ViewModel() {

    val sessions: StateFlow<List<SessionRow>> = sessionDao.observeAll()
        .map { list ->
            // File.length() is a stat syscall — keep it off the composition path.
            list.map { SessionRow(it, runCatching { File(it.filePath).length() }.getOrDefault(0L)) }
        }
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Live recording state: the in-progress session row shows its real
     * line count instead of the DB's stale 0 (written only on finish). */
    val recording: StateFlow<RecordingState> = recordingManager.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordingState())

    /** Changes only when a recording starts, stops, or switches session. */
    val liveSessionId: StateFlow<Long?> = recording
        .map { if (it.isRecording) it.sessionId else null }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val deletion = UndoableDelete { ids ->
        if (!sessionDeleter.delete(ids.single())) _deleteFailed.update { it + 1 }
    }
    internal val pendingDelete = deletion.pending
    internal val hiddenIds = deletion.hiddenIds

    /** Bumped when a delete could not remove the log file; the row was kept. */
    private val _deleteFailed = MutableStateFlow(0)
    val deleteFailed: StateFlow<Int> = _deleteFailed.asStateFlow()

    fun requestDelete(session: SessionEntity) {
        val rec = recordingManager.state.value
        if (rec.isRecording && rec.sessionId == session.id) return
        deletion.request(listOf(session.id))
    }

    internal fun undoDelete(request: PendingDelete) = deletion.undo(request)

    fun rename(session: SessionEntity, name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank() || trimmed == session.name) return
        viewModelScope.launch { sessionDao.rename(session.id, trimmed) }
    }

    fun share(session: SessionEntity, format: SessionExporter.Format, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            onResult(exporter.exportAndShare(session.id, format))
        }
    }

    fun saveToUri(
        sessionId: Long,
        format: SessionExporter.Format,
        uri: android.net.Uri,
        onResult: (Result<Unit>) -> Unit,
    ) {
        viewModelScope.launch {
            onResult(exporter.exportToUri(sessionId, format, uri))
        }
    }

    /** Imports an externally shared log file or SDK export zip. */
    fun import(uri: Uri, onResult: (Result<Long>) -> Unit) {
        viewModelScope.launch {
            onResult(importer.import(uri))
        }
    }
}
