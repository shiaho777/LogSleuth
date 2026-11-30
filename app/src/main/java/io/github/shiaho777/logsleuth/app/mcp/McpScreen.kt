package io.github.shiaho777.logsleuth.app.mcp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.PersistableBundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsGroup
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsPanel
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsScaffold
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsStatus
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsStatusTone
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
internal class McpViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val status: McpStatus,
    private val identity: McpIdentity,
) : ViewModel() {
    val state = status.state
    val pairing = MutableStateFlow<String?>(null)
    private var expiry: Job? = null

    init {
        if (!state.value.active && !state.value.starting) status.paired(identity.isPaired())
        viewModelScope.launch {
            state.collect { if (!it.active) pairing.value = null }
        }
    }

    fun start() {
        try {
            ContextCompat.startForegroundService(context, intent(McpService.ACTION_START))
        } catch (_: IllegalStateException) {
            status.set(McpState(failed = true, paired = identity.isPaired()))
        } catch (_: SecurityException) {
            status.set(McpState(failed = true, paired = identity.isPaired()))
        }
    }

    fun stop() {
        pairing.value = null
        context.startService(intent(McpService.ACTION_STOP))
    }

    fun generate() {
        if (!state.value.active) return
        val code = identity.createPairing()
        pairing.value = code
        expiry?.cancel()
        expiry = viewModelScope.launch {
            delay(120_000)
            if (pairing.value == code) pairing.value = null
        }
    }

    fun revoke() {
        expiry?.cancel()
        pairing.value = null
        if (state.value.active) {
            context.startService(intent(McpService.ACTION_REVOKE))
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                identity.revoke()
                status.paired(false)
            }
        }
    }

    private fun intent(action: String) = Intent(context, McpService::class.java).setAction(action)
}

@Composable
internal fun McpScreen(onBack: () -> Unit, viewModel: McpViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pairing by viewModel.pairing.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val title = stringResource(R.string.mcp_title)
    SettingsScaffold(title = title, onBack = onBack) {
        SettingsGroup(R.string.settings_mcp_service) {
            SettingsPanel {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SettingsStatus(
                        text = stringResource(when {
                            state.failed -> R.string.mcp_failed
                            state.starting -> R.string.mcp_starting
                            state.active -> R.string.mcp_running
                            else -> R.string.mcp_off
                        }),
                        icon = when {
                            state.failed -> Icons.Outlined.ErrorOutline
                            state.starting -> Icons.Outlined.Sync
                            state.active -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.PowerSettingsNew
                        },
                        tone = when {
                            state.failed -> SettingsStatusTone.ERROR
                            state.active -> SettingsStatusTone.ACTIVE
                            else -> SettingsStatusTone.NEUTRAL
                        },
                    )
                    if (state.activeCalls > 0) {
                        Text(
                            stringResource(R.string.mcp_active_calls, state.activeCalls),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                    if (state.active) {
                        OutlinedButton(onClick = viewModel::stop, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(stringResource(R.string.mcp_stop))
                        }
                    } else {
                        Button(
                            onClick = viewModel::start,
                            enabled = !state.starting,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        ) {
                            Text(stringResource(R.string.mcp_start))
                        }
                    }
                }
            }
        }
        SettingsGroup(R.string.settings_mcp_pairing) {
            SettingsPanel {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        stringResource(if (state.paired) R.string.mcp_paired else R.string.mcp_unpaired),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    pairing?.let { code ->
                        Text(
                            stringResource(R.string.mcp_pair_help),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            SelectionContainer(Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(code, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Button(onClick = {
                            val clip = ClipData.newPlainText(title, code)
                            clip.description.extras = PersistableBundle().apply {
                                putBoolean("android.content.extra.IS_SENSITIVE", true)
                            }
                            context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
                        }) {
                            Text(stringResource(R.string.mcp_copy))
                        }
                    } ?: Text(
                        stringResource(R.string.mcp_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (state.active || state.paired) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (state.active) {
                                FilledTonalButton(onClick = viewModel::generate) {
                                    Text(stringResource(R.string.mcp_pair))
                                }
                            }
                            if (state.paired) {
                                TextButton(onClick = viewModel::revoke) {
                                    Text(stringResource(R.string.mcp_revoke), color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
