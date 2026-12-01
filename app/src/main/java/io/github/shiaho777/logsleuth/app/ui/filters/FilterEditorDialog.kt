package io.github.shiaho777.logsleuth.app.ui.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.apps.AppChoice
import io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
import io.github.shiaho777.logsleuth.app.core.filter.LogFilter
import io.github.shiaho777.logsleuth.app.core.logcat.LogLevel
import io.github.shiaho777.logsleuth.app.ui.components.AppPickerDialog
import io.github.shiaho777.logsleuth.app.ui.components.RuleField
import io.github.shiaho777.logsleuth.app.ui.components.RuleSection
import io.github.shiaho777.logsleuth.app.ui.components.RuleToggle
import io.github.shiaho777.logsleuth.app.ui.components.SpringBottomSheet

@Composable
fun FilterEditorDialog(
    initial: LogFilter?,
    apps: List<AppChoice>,
    onDismiss: () -> Unit,
    onSave: (LogFilter) -> Unit,
) {
    var draft by remember(initial) { mutableStateOf(initial ?: LogFilter.DEFAULT.copy(name = "")) }
    var showAppPicker by remember { mutableStateOf(false) }
    val selectedLevels = draft.effectiveLevels
    val queryRegexBad = draft.useRegex && CompiledFilter.isInvalidRegex(draft.query)
    val tagRegexBad = draft.useRegex && CompiledFilter.isInvalidRegex(draft.tagQuery)
    val excludeRegexBad = draft.useRegex && CompiledFilter.isInvalidRegex(draft.excludeQuery)
    val regexBad = queryRegexBad || tagRegexBad || excludeRegexBad
    val packageName = draft.packageName
    val appName = apps.firstOrNull { it.packageName == packageName }?.label ?: packageName

    SpringBottomSheet(onDismissRequest = onDismiss, skipPartiallyExpanded = true) { close ->
        Text(
            stringResource(if (initial == null || initial.id == 0L) R.string.filter_add else R.string.filter_edit),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp).semantics { heading() },
        )
        Column(
            modifier = Modifier.weight(1f, fill = false)
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RuleSection(R.string.filter_rule_settings) {
                RuleField(draft.name, R.string.filter_preset_name, { draft = draft.copy(name = it) })
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = draft.including,
                        onClick = { draft = draft.copy(including = true) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = { Text(stringResource(R.string.filter_including)) },
                    )
                    SegmentedButton(
                        selected = !draft.including,
                        onClick = { draft = draft.copy(including = false) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = { Text(stringResource(R.string.filter_excluding)) },
                    )
                }
                RuleToggle(R.string.filter_enabled, draft.enabled) { draft = draft.copy(enabled = it) }
            }

            RuleSection(R.string.filter_match_scope) {
                Text(stringResource(R.string.filter_levels), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LogLevel.entries.forEach { level ->
                        FilterChip(
                            selected = level in selectedLevels,
                            onClick = { draft = draft.withToggledLevel(level) },
                            label = { Text(level.letter.toString()) },
                        )
                    }
                }
                OutlinedButton(onClick = { showAppPicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Apps, null, Modifier.size(18.dp))
                    Text(
                        appName ?: stringResource(R.string.app_filter_all),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(18.dp))
                }
            }

            RuleSection(R.string.filter_match_content) {
                RuleField(draft.query, R.string.filter_query, { draft = draft.copy(query = it) }, invalid = queryRegexBad)
                RuleField(
                    draft.tagQuery,
                    R.string.filter_tag,
                    { draft = draft.copy(tagQuery = it) },
                    invalid = tagRegexBad,
                    support = if (!draft.useRegex) R.string.filter_tag_empty_hint else null,
                )
                RuleField(
                    draft.excludeQuery,
                    R.string.filter_exclude,
                    { draft = draft.copy(excludeQuery = it) },
                    invalid = excludeRegexBad,
                )
                RuleToggle(R.string.filter_tag_exact, draft.tagExact) { draft = draft.copy(tagExact = it) }
                RuleToggle(R.string.filter_regex, draft.useRegex) { draft = draft.copy(useRegex = it) }
            }

            RuleSection(R.string.filter_match_process) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RuleField(draft.pid, R.string.filter_pid, { draft = draft.copy(pid = it) }, Modifier.weight(1f))
                    RuleField(draft.tid, R.string.filter_tid, { draft = draft.copy(tid = it) }, Modifier.weight(1f))
                    RuleField(draft.uid, R.string.filter_uid, { draft = draft.copy(uid = it) }, Modifier.weight(1f))
                }
                Text(
                    stringResource(R.string.filter_unfilled_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = { close(onDismiss) }) { Text(stringResource(R.string.cancel)) }
            Button(
                enabled = draft.name.isNotBlank() && !regexBad,
                onClick = {
                    val saved = draft.copy(
                        name = draft.name.trim(),
                        query = draft.query.trim(),
                        tagQuery = draft.tagQuery.trim(),
                        excludeQuery = draft.excludeQuery.trim(),
                        pid = draft.pid.trim(),
                        tid = draft.tid.trim(),
                        uid = draft.uid.trim(),
                    )
                    close { onSave(saved) }
                },
            ) { Text(stringResource(R.string.save)) }
        }
    }

    if (showAppPicker) {
        AppPickerDialog(
            apps = apps,
            current = draft.packageName,
            onSelect = { pkg ->
                draft = draft.copy(packageName = pkg)
                showAppPicker = false
            },
            onDismiss = { showAppPicker = false },
        )
    }
}
