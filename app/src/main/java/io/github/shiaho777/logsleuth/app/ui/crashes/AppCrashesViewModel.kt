package io.github.shiaho777.logsleuth.app.ui.crashes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.shiaho777.logsleuth.app.core.crashes.CrashContextStore
import io.github.shiaho777.logsleuth.app.core.crashes.CrashDeleter
import io.github.shiaho777.logsleuth.app.data.db.CrashEventDao
import io.github.shiaho777.logsleuth.app.data.db.CrashEventEntity
import io.github.shiaho777.logsleuth.app.data.prefs.SettingsRepository
import io.github.shiaho777.logsleuth.app.service.NotificationHelper
import io.github.shiaho777.logsleuth.app.ui.navigation.Routes
import io.github.shiaho777.logsleuth.app.ui.components.PendingDelete
import io.github.shiaho777.logsleuth.app.ui.components.UndoableDelete
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class AppCrashesViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    crashEventDao: CrashEventDao,
    private val deleter: CrashDeleter,
    private val contextStore: CrashContextStore,
    private val notificationHelper: NotificationHelper,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val packageName: String? = Routes.packageFromKey(savedStateHandle.get<String>("packageName"))

    val highlightEventId: Long = savedStateHandle.get<Long>("eventId") ?: -1L

    private val all = crashEventDao.observeAll()
        .map { rows -> rows.filter { it.packageName == packageName } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val deletion = UndoableDelete { deleter.deleteIds(it) }
    internal val pendingDelete = deletion.pending

    val crashes: StateFlow<List<CrashEventEntity>> = kotlinx.coroutines.flow.combine(all, deletion.hiddenIds) { rows, hidden ->
        if (hidden.isEmpty()) rows else rows.filterNot { it.id in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val separateChannels: StateFlow<Boolean> = settingsRepository.settings
        .map { it.separateCrashChannels }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    fun requestDelete(crash: CrashEventEntity) = deletion.request(listOf(crash.id))

    fun requestDeleteAll() = deletion.request(crashes.value.map { it.id }, all = true)

    internal fun undoDelete(request: PendingDelete) = deletion.undo(request)

    fun ignore(packageName: String) {
        viewModelScope.launch { settingsRepository.ignorePackage(packageName) }
    }

    suspend fun readContext(crash: CrashEventEntity): String? = withContext(Dispatchers.IO) {
        contextStore.read(crash.contextPath)
    }

    fun openChannel(type: String) {
        notificationHelper.openCrashChannel(type, packageName, separateChannels.value)
    }
}
