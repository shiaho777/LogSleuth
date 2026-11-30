package io.github.shiaho777.logsleuth.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.remoteadb.RemoteAdbManager.Status

@Composable
internal fun RemoteAdbCard(
    host: String,
    port: Int,
    onSave: (String, Int) -> Unit,
    viewModel: SettingsViewModel,
) {
    val remote by viewModel.remoteState.collectAsStateWithLifecycle()
    var hostDraft by rememberSaveable(host) { mutableStateOf(host) }
    var portDraft by rememberSaveable(port) { mutableStateOf(port.toString()) }
    val candidateHost = hostDraft.trim()
    val candidatePort = if (portDraft.isEmpty()) 5555 else portDraft.toIntOrNull()
    val validPort = candidatePort != null && candidatePort in 1..65535
    val hasChanges = candidateHost != host || candidatePort != port
    val canTest = !hasChanges && remote.host == host && remote.port == port && host.isNotBlank()
    val isConnecting = remote.status == Status.CONNECTING
    val statusText = when (remote.status) {
        Status.IDLE -> stringResource(R.string.remote_status_idle)
        Status.CONNECTING -> stringResource(R.string.remote_status_connecting)
        Status.READY -> stringResource(R.string.remote_status_ready)
        Status.FAILED -> stringResource(R.string.remote_status_failed, remote.detail.orEmpty())
    }

    SettingsPanel {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsStatus(
                text = statusText,
                icon = when (remote.status) {
                    Status.IDLE -> Icons.Outlined.LinkOff
                    Status.CONNECTING -> Icons.Outlined.Sync
                    Status.READY -> Icons.Outlined.CheckCircle
                    Status.FAILED -> Icons.Outlined.ErrorOutline
                },
                tone = when (remote.status) {
                    Status.READY -> SettingsStatusTone.ACTIVE
                    Status.FAILED -> SettingsStatusTone.ERROR
                    else -> SettingsStatusTone.NEUTRAL
                },
            )
            Column(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.remote_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = hostDraft,
                        onValueChange = { hostDraft = it },
                        label = { Text(stringResource(R.string.remote_host)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.weight(2f),
                    )
                    OutlinedTextField(
                        value = portDraft,
                        onValueChange = { text -> portDraft = text.filter { it.isDigit() }.take(5) },
                        label = { Text(stringResource(R.string.remote_port)) },
                        singleLine = true,
                        isError = !validPort,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
                if (!validPort) {
                    Text(
                        stringResource(R.string.settings_remote_port_invalid),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = { candidatePort?.let { onSave(candidateHost, it) } },
                        enabled = validPort && hasChanges,
                    ) {
                        Text(stringResource(R.string.save))
                    }
                    Button(onClick = viewModel::testRemoteConnection, enabled = canTest && !isConnecting) {
                        Text(stringResource(if (isConnecting) R.string.remote_connecting else R.string.remote_test))
                    }
                    if (remote.status == Status.READY) {
                        OutlinedButton(onClick = viewModel::disconnectRemote) {
                            Text(stringResource(R.string.remote_disconnect))
                        }
                    }
                }
                if (remote.status == Status.FAILED) {
                    Text(
                        stringResource(R.string.remote_allow_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
