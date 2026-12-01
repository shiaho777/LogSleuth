package io.github.shiaho777.logsleuth.app.ui.automation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.apps.AppChoice
import io.github.shiaho777.logsleuth.app.core.automation.AutomationRule
import io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
import io.github.shiaho777.logsleuth.app.ui.components.AppPickerDialog
import io.github.shiaho777.logsleuth.app.ui.components.RuleField
import io.github.shiaho777.logsleuth.app.ui.components.RuleSection
import io.github.shiaho777.logsleuth.app.ui.components.RuleToggle
import io.github.shiaho777.logsleuth.app.ui.components.SpringBottomSheet
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsLink

@Composable
internal fun AutomationRuleEditor(
    draft: AutomationRule,
    onChange: (AutomationRule) -> Unit,
    sourceApps: List<AppChoice>,
    targetApps: List<AppChoice>,
    onSave: (AutomationRule) -> Unit,
    onDismiss: () -> Unit,
) {
    var showSourcePicker by rememberSaveable { mutableStateOf(false) }
    var showTargetPicker by rememberSaveable { mutableStateOf(false) }

    val regexBad = draft.useRegex && CompiledFilter.isInvalidRegex(draft.query)
    val canSave = draft.name.isNotBlank() && draft.targetPackage.isNotBlank() && !regexBad

    SpringBottomSheet(onDismissRequest = onDismiss, skipPartiallyExpanded = true) { close ->
        Text(
            stringResource(if (draft.id == 0L) R.string.automation_add else R.string.automation_edit),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp).semantics { heading() },
        )
        Column(
            Modifier.weight(1f, fill = false).fillMaxWidth().heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RuleField(draft.name, R.string.automation_name, { onChange(draft.copy(name = it)) })
            RuleSection(R.string.automation_match) {
                SettingsLink(
                    title = stringResource(R.string.automation_source),
                    subtitle = sourceApps.firstOrNull { it.packageName == draft.packageName }?.label
                        ?: draft.packageName ?: stringResource(R.string.app_filter_all),
                    onClick = { showSourcePicker = true },
                )
                RuleField(draft.query, R.string.filter_query, { onChange(draft.copy(query = it)) }, invalid = regexBad)
                RuleToggle(R.string.filter_regex, draft.useRegex) { onChange(draft.copy(useRegex = it)) }
                RuleField(draft.tagQuery, R.string.filter_tag, { onChange(draft.copy(tagQuery = it)) })
            }
            RuleSection(R.string.automation_delivery) {
                SettingsLink(
                    title = stringResource(R.string.automation_receiver),
                    subtitle = targetApps.firstOrNull { it.packageName == draft.targetPackage }?.label
                        ?: draft.targetPackage.ifBlank { stringResource(R.string.automation_target_pick) },
                    onClick = { showTargetPicker = true },
                )
                Text(
                    stringResource(R.string.automation_target_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                RuleField(draft.action, R.string.automation_action, { onChange(draft.copy(action = it)) })
                RuleField(
                    value = if (draft.cooldownSeconds == 0) "" else draft.cooldownSeconds.toString(),
                    label = R.string.automation_cooldown,
                    onChange = { text ->
                        onChange(draft.copy(cooldownSeconds = text.filter(Char::isDigit).take(5).toIntOrNull() ?: 0))
                    },
                    support = R.string.automation_cooldown_hint,
                    keyboardType = KeyboardType.Number,
                )
            }
        }
        HorizontalDivider()
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = { close(onDismiss) }) { Text(stringResource(R.string.cancel)) }
            Button(enabled = canSave, onClick = { close { onSave(draft) } }) {
                Text(stringResource(R.string.save))
            }
        }
    }

    if (showSourcePicker) {
        AppPickerDialog(
            apps = sourceApps,
            title = stringResource(R.string.automation_source),
            current = draft.packageName,
            onSelect = { pkg ->
                onChange(draft.copy(packageName = pkg))
                showSourcePicker = false
            },
            onDismiss = { showSourcePicker = false },
        )
    }
    if (showTargetPicker) {
        AppPickerDialog(
            apps = targetApps,
            title = stringResource(R.string.automation_receiver),
            allowAllApps = false,
            current = draft.targetPackage.takeIf { it.isNotBlank() },
            onSelect = { pkg ->
                if (pkg != null) onChange(draft.copy(targetPackage = pkg))
                showTargetPicker = false
            },
            onDismiss = { showTargetPicker = false },
        )
    }
}
