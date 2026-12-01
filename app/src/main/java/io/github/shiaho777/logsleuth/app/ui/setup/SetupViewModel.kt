package io.github.shiaho777.logsleuth.app.ui.setup

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.shiaho777.logsleuth.app.BuildConfig
import io.github.shiaho777.logsleuth.app.core.logcat.AccessChecker
import io.github.shiaho777.logsleuth.app.core.root.RootManager
import io.github.shiaho777.logsleuth.app.core.root.RootStatus
import io.github.shiaho777.logsleuth.app.core.shizuku.ShizukuManager
import io.github.shiaho777.logsleuth.app.core.shizuku.ShizukuStatus
import io.github.shiaho777.logsleuth.app.data.prefs.Settings
import io.github.shiaho777.logsleuth.app.data.prefs.SettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SetupUiState(
    val shizukuStatus: ShizukuStatus = ShizukuStatus.NOT_RUNNING,
    val readLogsGranted: Boolean = false,
    val rootStatus: RootStatus = RootStatus.UNKNOWN,
) {
    val granted: Boolean
        get() = shizukuStatus == ShizukuStatus.READY ||
            readLogsGranted ||
            rootStatus == RootStatus.READY
}

@HiltViewModel
class SetupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val shizukuManager: ShizukuManager,
    private val rootManager: RootManager,
    private val accessChecker: AccessChecker,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SetupUiState(
            shizukuStatus = shizukuManager.status.value,
            readLogsGranted = accessChecker.readLogsGranted(),
            rootStatus = rootManager.status.value,
        ),
    )
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    val settings: StateFlow<Settings?> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            shizukuManager.status.collect { status ->
                _uiState.value = _uiState.value.copy(
                    shizukuStatus = status,
                    readLogsGranted = accessChecker.readLogsGranted(),
                )
            }
        }
        viewModelScope.launch {
            rootManager.status.collect { status ->
                _uiState.value = _uiState.value.copy(rootStatus = status)
            }
        }
        // Poll READ_LOGS: the grant arrives from adb while we may be showing
        // this screen. Bounded to the ViewModel's lifetime so it stops when
        // the setup screen is left for good.
        viewModelScope.launch {
            repeat(150) { // ~5 min at 2s interval
                refresh()
                delay(2_000)
            }
        }
    }

    fun refresh(): Boolean {
        shizukuManager.refresh()
        val granted = accessChecker.readLogsGranted()
        _uiState.value = _uiState.value.copy(readLogsGranted = granted)
        return granted
    }

    fun requestShizukuPermission() = shizukuManager.requestPermission()

    /** Persists the opt-in and opens `su`. Unrooted phones never hit this. */
    fun requestRoot() {
        viewModelScope.launch { settingsRepository.setRootEnabled(true) }
        rootManager.refresh(true)
    }

    val adbCommand = "adb shell pm grant ${BuildConfig.APPLICATION_ID} android.permission.READ_LOGS"

    fun copyAdbCommand() {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText("adb", adbCommand))
    }

    fun markSetupCompleted() {
        // Repo scope, not viewModelScope: onDone() pops this screen and the
        // ViewModel dies before a viewModelScope write could land.
        settingsRepository.setSetupCompletedAsync(true)
    }

    fun setLanguage(value: String) = viewModelScope.launch {
        settingsRepository.setLanguage(value)
    }
}
