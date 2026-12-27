package io.github.shiaho777.logsleuth.app.ui.filters

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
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
import io.github.shiaho777.logsleuth.app.ui.components.levelColor
import io.github.shiaho777.logsleuth.app.ui.components.levelName
import io.github.shiaho777.logsleuth.app.ui.components.sleuthScroll
import io.github.shiaho777.logsleuth.app.ui.components.sleuthSegmentedBehavior
import io.github.shiaho777.logsleuth.app.ui.components.sleuthSegmentedColors
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion
import kotlinx.collections.immutable.toPersistentList
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonGroup
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiChipDefaults
import ui.feice.mochi.basic.MochiChipGroup
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSheetHeader
import ui.feice.mochi.basic.Text

@Composable
fun FilterEditorDialog(
    initial: LogFilter?,
    apps: List<AppChoice>,
    onDismiss: () -> Unit,
    onSave: (LogFilter) -> Unit,
) {
    var draft by remember(initial) { mutableStateOf(initial ?: LogFilter.DEFAULT.copy(name = "")) }
    var showAppPicker by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val selectedLevels = draft.effectiveLevels
    val regexErrors = remember(draft.useRegex, draft.query, draft.tagQuery, draft.excludeQuery) {
        listOf(draft.query, draft.tagQuery, draft.excludeQuery).map { draft.useRegex && CompiledFilter.isInvalidRegex(it) }
    }
    val (queryRegexBad, tagRegexBad, excludeRegexBad) = regexErrors
    val regexBad = queryRegexBad || tagRegexBad || excludeRegexBad
    val packageName = draft.packageName
    val appName = remember(apps, packageName) { apps.firstOrNull { it.packageName == packageName }?.label ?: packageName }
    val status = when {
        regexBad -> R.string.filter_regex_invalid
        draft.name.isBlank() -> R.string.filter_name_required
        draft.enabled && !draft.hasConstraint -> R.string.filter_no_conditions
        !draft.enabled -> R.string.filter_preset_inactive
        else -> R.string.filter_ready
    }

    SpringBottomSheet(onDismissRequest = onDismiss, skipPartiallyExpanded = true) { close ->
        MochiSheetHeader(
            title = stringResource(if (initial == null || initial.id == 0L) R.string.filter_add else R.string.filter_edit),
        )
        Column(
            modifier = Modifier.weight(1f, fill = false)
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .sleuthScroll()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RuleSection(R.string.filter_rule_settings) {
                RuleField(draft.name, R.string.filter_preset_name, { draft = draft.copy(name = it) })
                FilterKindButtons(draft.including) {
                    if (draft.including != it) {
                        draft = draft.copy(including = it)
                    }
                }
                RuleToggle(R.string.filter_enabled, draft.enabled) {
                    draft = draft.copy(enabled = it)
                }
            }

            RuleSection(R.string.filter_match_scope) {
                Text(stringResource(R.string.filter_levels), style = MaterialTheme.typography.labelLarge)
                MochiChipGroup(
                    modifier = Modifier.fillMaxWidth(),
                    wrap = true,
                    contentPadding = PaddingValues(0.dp),
                    spacing = 8.dp,
                ) {
                    LogLevel.entries.forEach { level ->
                        val levelLabel = levelName(level)
                        MochiChip(
                            label = level.letter.toString(),
                            selected = level in selectedLevels,
                            onClick = {
                                val updated = draft.withToggledLevel(level)
                                haptic.performHapticFeedback(if (level in updated.effectiveLevels) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
                                draft = updated
                            },
                            colors = MochiChipDefaults.colors().copy(
                                container = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                content = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainer = levelColor(level).copy(alpha = 0.18f),
                                selectedContent = levelColor(level),
                            ),
                            modifier = Modifier.semantics { contentDescription = levelLabel },
                        )
                    }
                }
                val neutralButtonColors = MochiButtonDefaults.colors(MochiButtonStyle.Outlined).copy(
                    container = Color.Transparent,
                    content = MaterialTheme.colorScheme.onSurface,
                    outline = MaterialTheme.colorScheme.outlineVariant,
                    pressedContainer = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                )
                MochiButton(
                    onClick = { showAppPicker = true },
                    style = MochiButtonStyle.Outlined,
                    colors = neutralButtonColors,
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    minHeight = 48.dp,
                ) {
                    SleuthIcon(Icons.Outlined.Apps, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        appName ?: stringResource(R.string.app_filter_all),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    SleuthIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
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
                if (!draft.useRegex) {
                    RuleToggle(R.string.filter_tag_exact, draft.tagExact) {
                        draft = draft.copy(tagExact = it)
                    }
                }
                RuleToggle(R.string.filter_regex, draft.useRegex) {
                    val invalid = it && listOf(draft.query, draft.tagQuery, draft.excludeQuery).any { pattern -> CompiledFilter.isInvalidRegex(pattern) }
                    if (invalid) haptic.performHapticFeedback(HapticFeedbackType.Reject)
                    draft = draft.copy(useRegex = it)
                }
            }

            RuleSection(R.string.filter_match_process) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RuleField(draft.pid, R.string.filter_pid, { draft = draft.copy(pid = it) }, Modifier.weight(1f), clearButton = false)
                    RuleField(draft.tid, R.string.filter_tid, { draft = draft.copy(tid = it) }, Modifier.weight(1f), clearButton = false)
                    RuleField(draft.uid, R.string.filter_uid, { draft = draft.copy(uid = it) }, Modifier.weight(1f), clearButton = false)
                }
                Text(
                    stringResource(R.string.filter_unfilled_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AnimatedContent(
                targetState = status,
                transitionSpec = { SleuthMotion.swap(16) },
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                label = "filterValidation",
            ) { current ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SleuthIcon(
                        when (current) {
                            R.string.filter_regex_invalid -> Icons.Outlined.ErrorOutline
                            R.string.filter_ready -> Icons.Outlined.CheckCircle
                            else -> Icons.Outlined.Info
                        },
                        null,
                        Modifier.size(20.dp),
                        tint = if (current == R.string.filter_regex_invalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        stringResource(current), style = MaterialTheme.typography.labelMedium,
                        color = if (current == R.string.filter_regex_invalid) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        maxLines = 3, overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            MochiButtonGroup(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                spacing = 10.dp,
            ) {
                Spacer(Modifier.weight(1f))
                val cancelColors = MochiButtonDefaults.colors(MochiButtonStyle.Text).copy(
                    container = Color.Transparent,
                    content = MaterialTheme.colorScheme.primary,
                    pressedContainer = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                )
                MochiButton(onClick = { close(onDismiss) }, style = MochiButtonStyle.Text, colors = cancelColors) {
                    Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.primary)
                }
                val saveEnabled = draft.name.isNotBlank() && !regexBad
                val saveColors = MochiButtonDefaults.colors(MochiButtonStyle.Filled)
                val saveContentColor = if (saveEnabled) saveColors.content else saveColors.disabledContent
                MochiButton(
                    enabled = saveEnabled,
                    style = MochiButtonStyle.Filled,
                    colors = saveColors,
                    onClick = {
                        val saved = draft.copy(
                            name = draft.name.trim(), query = draft.query.trim(),
                            tagQuery = draft.tagQuery.trim(), excludeQuery = draft.excludeQuery.trim(),
                            pid = draft.pid.trim(), tid = draft.tid.trim(), uid = draft.uid.trim(),
                        )
                        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                        close { onSave(saved) }
                    },
                ) {
                    SleuthIcon(Icons.Outlined.Check, null, Modifier.size(18.dp), tint = saveContentColor)
                    Text(stringResource(R.string.save), Modifier.padding(start = 6.dp), color = saveContentColor)
                }
            }
        }
    }

    if (showAppPicker) {
        AppPickerDialog(
            apps = apps,
            current = draft.packageName,
            onSelect = { pkg ->
                if (pkg != draft.packageName) haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                draft = draft.copy(packageName = pkg)
                showAppPicker = false
            },
            onDismiss = { showAppPicker = false },
        )
    }
}

@Composable
private fun FilterKindButtons(including: Boolean, onChange: (Boolean) -> Unit) {
    val labels = listOf(
        stringResource(R.string.filter_including),
        stringResource(R.string.filter_excluding),
    )
    MochiSegmentedControl(
        selectedIndex = if (including) 0 else 1,
        onSelect = { index -> onChange(index == 0) },
        items = remember(labels) { labels.toPersistentList() },
        modifier = Modifier.fillMaxWidth(),
        colors = sleuthSegmentedColors(),
        behavior = sleuthSegmentedBehavior,
    )
}
