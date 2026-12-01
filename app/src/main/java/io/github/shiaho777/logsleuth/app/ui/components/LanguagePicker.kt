package io.github.shiaho777.logsleuth.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.data.prefs.AppLocales

internal val appLanguageOptions = listOf(
    AppLocales.SYSTEM to R.string.language_system,
    AppLocales.EN to R.string.language_english,
    AppLocales.ZH_CN to R.string.language_simplified_chinese,
)

@Composable
internal fun SetupLanguageMenu(current: String, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Outlined.Language, stringResource(R.string.settings_language))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            appLanguageOptions.forEach { (tag, label) ->
                val chosen = current == tag
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    trailingIcon = if (chosen) {
                        { Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary) }
                    } else {
                        null
                    },
                    modifier = Modifier.semantics { selected = chosen },
                    onClick = {
                        open = false
                        if (!chosen) onSelect(tag)
                    },
                )
            }
        }
    }
}
