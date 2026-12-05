package io.github.shiaho777.logsleuth.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.theme.instrumentSurface
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion
import io.github.shiaho777.logsleuth.app.core.apps.AppChoice
import io.github.shiaho777.logsleuth.app.core.filter.LogFilter
import io.github.shiaho777.logsleuth.app.core.filter.andAbove
import io.github.shiaho777.logsleuth.app.core.logcat.LogLevel
import io.github.shiaho777.logsleuth.app.ui.guide.LocalTourController
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBar(
    filter: LogFilter,
    regexInvalid: Boolean,
    apps: List<AppChoice>,
    presets: List<LogFilter>,
    onFilterChange: (LogFilter) -> Unit,
    onSavePreset: (String) -> Unit,
    onApplyPreset: (LogFilter) -> Unit,
    onDisableRule: ((LogFilter) -> Unit)? = null,
    onManageFilters: (() -> Unit)? = null,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    fun editFilter(updated: LogFilter) {
        if (updated != filter) onFilterChange(updated.copy(id = 0, name = ""))
    }

    // Tour hooks: let the guided tour expand the detail row itself.
    val tour = LocalTourController.current
    DisposableEffect(Unit) {
        var expandedByTour = false
        tour.actions["filterExpand"] = {
            if (!expanded) { expanded = true; expandedByTour = true }
        }
        tour.actions["filterCollapse"] = {
            if (expandedByTour) expanded = false
        }
        onDispose {
            tour.actions.remove("filterExpand")
            tour.actions.remove("filterCollapse")
        }
    }

    val selectedPackage = filter.packageName
    val appLabel = remember(apps, selectedPackage) {
        apps.firstOrNull { it.packageName == selectedPackage }?.label ?: selectedPackage
    }
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp).instrumentSurface(),
    ) {
        val formHeight = if (constraints.hasBoundedHeight) {
            (maxHeight * 0.58f).coerceIn(88.dp, 340.dp)
        } else {
            340.dp
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp)) {
            // Always-visible quick row: level, app, expand, save.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LevelDropdown(
                    filter = filter,
                    onChange = ::editFilter,
                    modifier = Modifier.weight(1f),
                )
                AssistChip(
                    modifier = Modifier.weight(1.15f),
                    onClick = { showAppPicker = true },
                    leadingIcon = { Icon(Icons.Default.Apps, contentDescription = stringResource(R.string.app_filter_title)) },
                    label = {
                        Text(
                            appLabel ?: stringResource(R.string.app_filter_all),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
                if (onManageFilters != null) {
                    FilterChip(
                        selected = presets.any { it.enabled },
                        onClick = onManageFilters,
                        label = {
                            Text(
                                stringResource(R.string.filter_manage),
                                maxLines = 1,
                            )
                        },
                    )
                }
                val expandLabel = stringResource(R.string.filter_expand)
                val expandState = stringResource(if (expanded) R.string.filter_state_expanded else R.string.filter_state_collapsed)
                IconToggleButton(
                    checked = expanded,
                    onCheckedChange = { expanded = it },
                    colors = IconButtonDefaults.iconToggleButtonColors(
                        checkedContainerColor = colors.primaryContainer,
                        checkedContentColor = colors.onPrimaryContainer,
                    ),
                    modifier = Modifier.semantics {
                        contentDescription = expandLabel
                        stateDescription = expandState
                    },
                ) {
                    val chevron = animateFloatAsState(
                        targetValue = if (expanded) 180f else 0f,
                        label = "chevron",
                    )
                    Icon(
                        Icons.Default.ExpandMore,
                        contentDescription = null,
                        modifier = Modifier.graphicsLayer { rotationZ = chevron.value },
                    )
                }
            }

            if (presets.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        presets.forEach { preset ->
                            FilterChip(
                                selected = preset.id != 0L && preset.id == filter.id,
                                onClick = { onApplyPreset(preset) },
                                label = {
                                    Text(
                                        preset.name,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.widthIn(max = 140.dp),
                                    )
                                },
                            )
                        }
                    }
            }

            val activeRules = presets.filter { it.enabled && it.hasConstraint }
            if (activeRules.isNotEmpty() && onDisableRule != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    activeRules.forEach { rule ->
                        val kind = stringResource(
                            if (rule.including) R.string.filter_including else R.string.filter_excluding,
                        )
                        FilterChip(
                            selected = true,
                            onClick = { onDisableRule(rule) },
                            label = {
                                Text(
                                    stringResource(R.string.filter_rule_chip, kind, rule.name),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 220.dp),
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = stringResource(R.string.filter_rule_off, rule.name),
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )
                    }
                }
            }

            if (!expanded) {
                val fields = listOf(
                    FilterSummaryField(R.string.filter_include_short, filter.query) {
                        editFilter(filter.copy(query = ""))
                    },
                    FilterSummaryField(R.string.filter_tag, filter.tagQuery) {
                        editFilter(filter.copy(tagQuery = ""))
                    },
                    FilterSummaryField(R.string.filter_exclude, filter.excludeQuery) {
                        editFilter(filter.copy(excludeQuery = ""))
                    },
                    FilterSummaryField(R.string.filter_pid, filter.pid) {
                        editFilter(filter.copy(pid = ""))
                    },
                    FilterSummaryField(R.string.filter_tid, filter.tid) {
                        editFilter(filter.copy(tid = ""))
                    },
                    FilterSummaryField(R.string.filter_uid, filter.uid) {
                        editFilter(filter.copy(uid = ""))
                    },
                ).filter { it.value.isNotBlank() }
                if (fields.isNotEmpty() || regexInvalid) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (regexInvalid) {
                            TextButton(onClick = { expanded = true }) {
                                Text(stringResource(R.string.filter_regex_invalid), color = colors.error)
                            }
                        }
                        fields.forEach { field ->
                            FilterSummaryChip(field)
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = SleuthMotion.expand(),
                exit = SleuthMotion.collapse(),
            ) {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = formHeight)
                        .tourTarget("filterFields")
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterTextField(
                        value = filter.query,
                        onValueChange = { editFilter(filter.copy(query = it)) },
                        label = stringResource(R.string.filter_query),
                        isError = filter.useRegex &&
                            io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
                                .isInvalidRegex(filter.query),
                        supportingText = if (filter.useRegex &&
                            io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
                                .isInvalidRegex(filter.query)
                        ) {
                            stringResource(R.string.filter_regex_invalid)
                        } else if (!filter.useRegex) {
                            stringResource(R.string.filter_query_multi_hint)
                        } else {
                            null
                        },
                    )
                    FilterTextField(
                        value = filter.tagQuery,
                        onValueChange = { editFilter(filter.copy(tagQuery = it)) },
                        label = stringResource(R.string.filter_tag),
                        isError = filter.useRegex &&
                            io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
                                .isInvalidRegex(filter.tagQuery),
                        supportingText = if (filter.useRegex &&
                            io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
                                .isInvalidRegex(filter.tagQuery)
                        ) {
                            stringResource(R.string.filter_regex_invalid)
                        } else if (!filter.useRegex) {
                            stringResource(R.string.filter_tag_empty_hint)
                        } else {
                            null
                        },
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = filter.tagExact,
                            onCheckedChange = { editFilter(filter.copy(tagExact = it)) },
                        )
                        Text(
                            stringResource(R.string.filter_tag_exact),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                    FilterTextField(
                        value = filter.excludeQuery,
                        onValueChange = { editFilter(filter.copy(excludeQuery = it)) },
                        label = stringResource(R.string.filter_exclude),
                        isError = filter.useRegex &&
                            io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
                                .isInvalidRegex(filter.excludeQuery),
                        supportingText = if (filter.useRegex &&
                            io.github.shiaho777.logsleuth.app.core.filter.CompiledFilter
                                .isInvalidRegex(filter.excludeQuery)
                        ) {
                            stringResource(R.string.filter_regex_invalid)
                        } else {
                            null
                        },
                    )
                    // A saved rule with a broken pattern is parked by the
                    // stack; say so here instead of letting the user wonder
                    // why the rule "does nothing".
                    if (regexInvalid) {
                        Text(
                            stringResource(R.string.filter_regex_invalid),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = filter.useRegex,
                            onCheckedChange = { editFilter(filter.copy(useRegex = it)) },
                        )
                        Text(
                            stringResource(R.string.filter_regex),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                        TextButton(onClick = { showSaveDialog = true }) {
                            Icon(
                                Icons.Default.Save,
                                contentDescription = stringResource(R.string.filter_save_preset),
                            )
                            Text(stringResource(R.string.filter_save_preset))
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        SavePresetDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { name ->
                onSavePreset(name)
                showSaveDialog = false
            },
        )
    }
    if (showAppPicker) {
        AppPickerDialog(
            apps = apps,
            current = filter.packageName,
            onSelect = { pkg ->
                editFilter(filter.copy(packageName = pkg))
                showAppPicker = false
            },
            onDismiss = { showAppPicker = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun EmptyFilterActions(
    hasCurrentFilter: Boolean,
    hasEnabledRules: Boolean,
    onResetFilter: () -> Unit,
    onDisableRules: () -> Unit,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        if (hasCurrentFilter) {
            TextButton(onClick = onResetFilter) { Text(stringResource(R.string.filter_clear_active)) }
        }
        if (hasEnabledRules) {
            TextButton(onClick = onDisableRules) { Text(stringResource(R.string.filter_rules_clear)) }
        }
    }
}

private data class FilterSummaryField(val label: Int, val value: String, val onRemove: () -> Unit)

@Composable
private fun FilterSummaryChip(field: FilterSummaryField) {
    val label = stringResource(field.label)
    val clear = stringResource(R.string.filter_clear_field, label, field.value)
    InputChip(
        selected = true,
        onClick = field.onRemove,
        modifier = Modifier.semantics { contentDescription = clear },
        label = {
            Text(
                stringResource(R.string.filter_field_value, label, field.value),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 180.dp),
            )
        },
        trailingIcon = { Icon(Icons.Default.Close, null, Modifier.size(16.dp)) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LevelDropdown(filter: LogFilter, onChange: (LogFilter) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val selected = filter.effectiveLevels
    val label = levelSetLabel(selected)
    ExposedDropdownMenuBox(expanded = open, onExpandedChange = { open = it }, modifier = modifier) {
        FilterChip(
            selected = !filter.admitsAllLevels,
            onClick = { open = true },
            leadingIcon = { LevelBadge(selected.minBy { it.priority }) },
            label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            matchAnchorWidth = false,
            modifier = Modifier.widthIn(min = 200.dp),
        ) {
            LogLevel.entries.forEach { level ->
                val on = level in selected
                DropdownMenuItem(
                    text = { Text(levelName(level), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { LevelBadge(level) },
                    trailingIcon = {
                        if (on) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = stringResource(R.string.filter_level_on),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    onClick = { onChange(filter.withToggledLevel(level)) },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                )
            }
        }
    }
}

@Composable
private fun levelSetLabel(selected: Set<LogLevel>): String {
    if (selected.size == LogLevel.entries.size) return stringResource(R.string.filter_levels_all)
    val min = selected.minBy { it.priority }
    if (selected == min.andAbove()) return "≥ ${levelName(min)}"
    return selected.sortedBy { it.ordinal }.joinToString("+") { it.letter.toString() }
}

@Composable
private fun levelName(level: LogLevel): String = when (level) {
    LogLevel.V -> stringResource(R.string.level_verbose)
    LogLevel.D -> stringResource(R.string.level_debug)
    LogLevel.I -> stringResource(R.string.level_info)
    LogLevel.W -> stringResource(R.string.level_warn)
    LogLevel.E -> stringResource(R.string.level_error)
    LogLevel.F -> stringResource(R.string.level_fatal)
    LogLevel.A -> stringResource(R.string.level_assert)
}

@Composable
private fun FilterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean = false,
    supportingText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        label = { Text(label) },
        isError = isError,
        supportingText = supportingText?.let { { Text(it) } },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SavePresetDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    SpringAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.filter_save_preset)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.filter_preset_name)) },
                singleLine = true,
            )
        },
        confirmButton = { close ->
            Button(
                onClick = {
                    val preset = name.trim()
                    if (preset.isNotEmpty()) close { onSave(preset) }
                },
                enabled = name.isNotBlank(),
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { close ->
            TextButton(onClick = { close(onDismiss) }) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
internal fun AppPickerDialog(
    apps: List<AppChoice>,
    current: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(R.string.app_filter_title),
    allowAllApps: Boolean = true,
) {
    var search by rememberSaveable { mutableStateOf("") }
    val shown = remember(apps, search) {
        val query = search.trim()
        if (query.isEmpty()) apps else apps.filter {
            it.label.contains(query, true) || it.packageName.contains(query, true)
        }
    }
    SpringAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { close ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SearchField(
                    query = search,
                    label = stringResource(R.string.report_search_apps),
                    onQueryChange = { search = it },
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp).selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (allowAllApps) {
                        item(key = "all") {
                            AppPickerRow(stringResource(R.string.app_filter_all), null, current == null) {
                                close { onSelect(null) }
                            }
                        }
                    }
                    if (shown.isEmpty()) {
                        item {
                            Text(
                                stringResource(if (search.isBlank()) R.string.report_no_apps else R.string.report_no_matches),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                    items(shown.size, key = { shown[it].packageName }) { index ->
                        val app = shown[index]
                        AppPickerRow(app.label, app.packageName, current == app.packageName) {
                            close { onSelect(app.packageName) }
                        }
                    }
                }
            }
        },
        confirmButton = { close ->
            TextButton(onClick = { close(onDismiss) }) { Text(stringResource(R.string.close)) }
        },
    )
}

@Composable
private fun AppPickerRow(label: String, detail: String?, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        headlineContent = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        supportingContent = detail?.let { value ->
            { Text(value, maxLines = 1, overflow = TextOverflow.Ellipsis) }
        },
        trailingContent = if (selected) {
            { Icon(Icons.Default.Check, contentDescription = null, tint = colors.primary) }
        } else {
            null
        },
        colors = ListItemDefaults.colors(
            containerColor = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        ),
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
    )
}
