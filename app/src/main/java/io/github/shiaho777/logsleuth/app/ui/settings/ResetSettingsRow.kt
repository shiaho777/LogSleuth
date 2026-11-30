package io.github.shiaho777.logsleuth.app.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.components.SpringAlertDialog

@Composable
internal fun ResetSettingsRow(onReset: () -> Unit) {
    var confirm by rememberSaveable { mutableStateOf(false) }

    SettingsLink(
        title = stringResource(R.string.settings_reset_action),
        icon = Icons.Outlined.Restore,
        destructive = true,
        onClick = { confirm = true },
    )

    if (confirm) {
        SpringAlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.settings_reset)) },
            text = { Text(stringResource(R.string.settings_reset_confirm)) },
            confirmButton = { close ->
                TextButton(
                    onClick = {
                        close {
                            confirm = false
                            onReset()
                        }
                    },
                ) {
                    Text(
                        stringResource(R.string.settings_reset_action),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = { close ->
                TextButton(onClick = { close { confirm = false } }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}
