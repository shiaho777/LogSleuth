package io.github.shiaho777.logsleuth.app.mcp

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.PersistableBundle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsGroup
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsPanel
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsScaffold
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsStatus
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsStatusTone
import javax.inject.Inject

@HiltViewModel
internal class McpViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val status: McpStatus,
) : ViewModel() {
    val state = status.state
    fun start() {
        try {
            ContextCompat.startForegroundService(context, intent(McpService.ACTION_START))
        } catch (_: IllegalStateException) {
            status.set(McpState(failed = true))
        } catch (_: SecurityException) {
            status.set(McpState(failed = true))
        }
    }

    fun stop() {
        context.startService(intent(McpService.ACTION_STOP))
    }

    private fun intent(action: String) = Intent(context, McpService::class.java).setAction(action)
}

@Composable
internal fun McpScreen(onBack: () -> Unit, viewModel: McpViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val endpoint = state.endpoint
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
                            endpoint != null -> R.string.mcp_running
                            else -> R.string.mcp_off
                        }),
                        icon = when {
                            state.failed -> Icons.Outlined.ErrorOutline
                            state.starting -> Icons.Outlined.Sync
                            endpoint != null -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.PowerSettingsNew
                        },
                        tone = when {
                            state.failed -> SettingsStatusTone.ERROR
                            endpoint != null -> SettingsStatusTone.ACTIVE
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
                    Text(
                        stringResource(R.string.mcp_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (endpoint != null) {
                        Text("127.0.0.1:$MCP_PORT", fontFamily = FontFamily.Monospace)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                val clip = ClipData.newPlainText(title, endpoint)
                                clip.description.extras = PersistableBundle().apply {
                                    putBoolean("android.content.extra.IS_SENSITIVE", true)
                                }
                                context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
                            }) { Text(stringResource(R.string.mcp_copy)) }
                            OutlinedButton(onClick = viewModel::stop) { Text(stringResource(R.string.mcp_stop)) }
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
    }
}
