package io.github.shiaho777.logsleuth.app.ui.stream

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.export.SessionExporter
import io.github.shiaho777.logsleuth.app.core.logcat.AccessKind
import io.github.shiaho777.logsleuth.app.core.logcat.AccessState
import io.github.shiaho777.logsleuth.app.core.logcat.LogcatEngine
import io.github.shiaho777.logsleuth.app.data.db.SessionEntity
import io.github.shiaho777.logsleuth.app.ui.components.SearchInputBar
import io.github.shiaho777.logsleuth.app.ui.components.SpringBottomSheet
import io.github.shiaho777.logsleuth.app.ui.guide.LocalTour
import io.github.shiaho777.logsleuth.app.ui.guide.TourStep
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.LocalLevelColors
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthGraphic
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMark
import java.text.NumberFormat

/**
 * Presentational chrome around the live list: top bars, status banners, the
 * jump buttons, the selection bar and the saved-session sheet.
 *
 * Kept apart from `StreamScreen` so the screen file stays about state and
 * gestures, and these pure "take data + lambdas, draw it" pieces can be
 * reasoned about (and previewed) on their own.
 */

@Composable
internal fun RecordingBanner(
    lineCount: Long,
    missedEntries: Long,
    paused: Boolean,
    onPause: () -> Unit,
    onStop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
        shape = MaterialTheme.shapes.large,
        color = if (paused) colors.tertiaryContainer else colors.errorContainer,
        contentColor = if (paused) colors.onTertiaryContainer else colors.onErrorContainer,
    ) {
        Column(Modifier.padding(start = 12.dp, end = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (paused) Icons.Default.Pause else Icons.Default.FiberManualRecord,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (paused) R.string.recording_banner_paused else R.string.recording_banner,
                        lineCount,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onPause) {
                    Icon(
                        if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = stringResource(
                            if (paused) R.string.stream_resume_recording else R.string.stream_pause_recording,
                        ),
                    )
                }
                IconButton(onClick = onStop) {
                    Icon(Icons.Default.Stop, contentDescription = stringResource(R.string.stream_stop_recording))
                }
            }
            if (missedEntries > 0) {
                Text(
                    stringResource(R.string.recording_gap_count, missedEntries),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 26.dp, bottom = 8.dp),
                )
            }
        }
    }
}

@Composable
internal fun CaptureNotice(label: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(10.dp))
    }
}

@Composable
internal fun StreamCapturePanel(
    state: LogcatEngine.State,
    access: AccessState?,
    adbHeld: Boolean,
    showActions: Boolean,
    paused: Boolean,
    pausedIncoming: Int,
    recording: Boolean,
    onPauseToggle: () -> Unit,
    onStartRecording: () -> Unit,
    onSave: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val levels = LocalLevelColors.current
    val tour = LocalTour.current
    val (label, tint) = when {
        access?.granted == false -> R.string.stream_access_needed to levels.V
        adbHeld -> R.string.engine_adb_waiting to levels.W
        state == LogcatEngine.State.RUNNING -> R.string.engine_streaming to levels.I
        state == LogcatEngine.State.STARTING -> R.string.engine_connecting to levels.W
        state == LogcatEngine.State.STOPPED -> R.string.engine_stopped to levels.V
        else -> R.string.engine_error to levels.E
    }
    val source = when {
        access?.remoteEndpoint != null -> stringResource(R.string.log_source_remote, access.remoteEndpoint)
        access?.remoteFallback == true -> stringResource(
            if (access.granted) R.string.log_source_local_fallback else R.string.log_source_remote_unavailable,
        )
        else -> when (access?.kind) {
            AccessKind.SHIZUKU -> stringResource(R.string.access_mode_shizuku)
            AccessKind.ROOT -> stringResource(R.string.access_mode_root)
            AccessKind.READ_LOGS -> stringResource(R.string.access_mode_adb)
            AccessKind.REMOTE_ADB -> stringResource(R.string.settings_access_remote)
            AccessKind.NONE, null -> null
        }
    }
    InstrumentPanel(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp)) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 9.dp, end = 12.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(tint))
                Text(
                    stringResource(label),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                )
                if (source != null) {
                    Text(
                        source,
                        modifier = Modifier.weight(2f),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
            if (paused) {
                PausedBanner(pausedIncoming, onPauseToggle, showResume = !showActions)
            }
            if (showActions) {
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = colors.outlineVariant)
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    StreamActionButton(
                        icon = if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        label = stringResource(if (paused) R.string.resume else R.string.pause),
                        onClick = {
                            onPauseToggle()
                            tour?.complete(if (paused) TourStep.RESUME else TourStep.PAUSE)
                        },
                        modifier = Modifier.tourTarget(if (paused) TourStep.RESUME else TourStep.PAUSE),
                    )
                    StreamActionButton(
                        icon = Icons.Default.Save,
                        label = stringResource(R.string.stream_snapshot),
                        onClick = onSave,
                    )
                    if (!recording) {
                        Button(onClick = onStartRecording, enabled = access?.granted == true) {
                            Icon(Icons.Default.FiberManualRecord, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.stream_record))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(label)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StreamTopBar(
    bubbleEnabled: Boolean,
    onSearch: () -> Unit,
    onBubbleToggle: () -> Unit,
    onClear: () -> Unit,
    onRestart: () -> Unit,
) {
    InstrumentTopBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SleuthMark(Modifier.size(36.dp))
                Text(stringResource(R.string.app_name), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        actions = {
            IconButton(onClick = onSearch) {
                Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_hint))
            }
            IconToggleButton(
                checked = bubbleEnabled,
                onCheckedChange = { onBubbleToggle() },
                colors = IconButtonDefaults.iconToggleButtonColors(
                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Icon(Icons.Default.BubbleChart, contentDescription = stringResource(R.string.bubble_controls))
            }
            var more by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { more = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more))
                }
                DropdownMenu(expanded = more, onDismissRequest = { more = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.clear_logs_title)) },
                        leadingIcon = { Icon(Icons.Default.Clear, contentDescription = null) },
                        onClick = {
                            more = false
                            onClear()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.restart_logging)) },
                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                        onClick = {
                            more = false
                            onRestart()
                        },
                    )
                }
            }
        },
    )
}

@Composable
internal fun SearchTopBar(
    query: String,
    hits: Int,
    hitIndex: Int,
    pending: Boolean,
    caseSensitive: Boolean,
    onQueryChange: (String) -> Unit,
    onCaseSensitiveChange: (Boolean) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val caseLabel = stringResource(R.string.search_case_sensitive)
    val previousLabel = stringResource(R.string.search_prev)
    val nextLabel = stringResource(R.string.search_next)
    val canNavigate = !pending && hits > 0

    Surface(color = colors.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 8.dp),
        ) {
            SearchInputBar(
                query = query,
                label = stringResource(R.string.search_hint),
                onQueryChange = onQueryChange,
                onClose = onClose,
                onSubmit = { if (canNavigate) onNext() },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconToggleButton(
                    checked = caseSensitive,
                    onCheckedChange = onCaseSensitiveChange,
                    modifier = Modifier.semantics { contentDescription = caseLabel },
                    colors = IconButtonDefaults.iconToggleButtonColors(
                        checkedContainerColor = colors.primaryContainer,
                        checkedContentColor = colors.onPrimaryContainer,
                    ),
                ) {
                    Icon(
                        Icons.Default.TextFields,
                        contentDescription = null,
                    )
                }
                Box(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                    when {
                        query.isBlank() -> Unit
                        pending -> Text(
                            stringResource(R.string.search_pending),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        hits == 0 -> Text(
                            stringResource(R.string.search_no_hits),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                        else -> {
                            val description = stringResource(R.string.search_position_accessible, hitIndex + 1, hits)
                            Text(
                                stringResource(R.string.search_position, hitIndex + 1, hits),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.clearAndSetSemantics { contentDescription = description },
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onPrev,
                    enabled = canNavigate,
                    modifier = Modifier.semantics { contentDescription = previousLabel },
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = null)
                }
                IconButton(
                    onClick = onNext,
                    enabled = canNavigate,
                    modifier = Modifier.semantics { contentDescription = nextLabel },
                ) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                }
            }
            HorizontalDivider(color = colors.outlineVariant)
        }
    }
}

@Composable
internal fun StreamListFooter(total: Int) {
    val numbers = remember { NumberFormat.getIntegerInstance() }
    val formattedTotal = remember(total) { numbers.format(total) }
    HorizontalDivider()
    Text(
        stringResource(R.string.scrollbar_total, formattedTotal),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelSmall,
        textAlign = TextAlign.End,
    )
}

@Composable
internal fun JumpFabs(
    listState: LazyListState,
    entries: List<UiLogEntry>,
    followTail: Boolean,
    selecting: Boolean,
    onJumpTop: () -> Unit,
    onJumpBottom: () -> Unit,
) {
    val canScrollBack by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 ||
                listState.firstVisibleItemScrollOffset > 0
        }
    }
    val hasEntries = entries.isNotEmpty()
    Column(
        // Clear of the progress rail hugging the right edge, and of the
        // line-count caption that sits at its foot.
        modifier = Modifier.padding(end = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AnimatedVisibility(
            visible = canScrollBack && hasEntries && !selecting,
            enter = scaleIn(),
            exit = scaleOut(),
        ) {
            SmallFloatingActionButton(
                onClick = onJumpTop,
                modifier = Modifier.size(48.dp),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Icon(
                    Icons.Default.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.scroll_top),
                )
            }
        }
        AnimatedVisibility(
            visible = !followTail && hasEntries && !selecting,
            enter = scaleIn(),
            exit = scaleOut(),
        ) {
            SmallFloatingActionButton(
                onClick = onJumpBottom,
                modifier = Modifier.size(48.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.scroll_bottom),
                )
            }
        }
    }
}

/** Floating action bar shown while a range selection is active. */
@Composable
internal fun SelectionBar(
    visible: Boolean,
    count: Int,
    onSelectAll: () -> Unit,
    onExtendedCopy: () -> Unit,
    onSave: () -> Unit,
    onCopy: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically { it / 2 } + fadeIn(),
        exit = slideOutVertically { it / 2 } + fadeOut(),
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 4.dp,
        ) {
            Column(Modifier.padding(horizontal = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.selected_count, count),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.close))
                    }
                }
                HorizontalDivider(Modifier.padding(horizontal = 8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                ) {
                    IconButton(onClick = onSelectAll) {
                        Icon(Icons.Default.SelectAll, contentDescription = stringResource(R.string.select_all))
                    }
                    IconButton(onClick = onExtendedCopy) {
                        Icon(Icons.Default.TextFields, contentDescription = stringResource(R.string.extended_copy))
                    }
                    StreamActionButton(Icons.Default.Save, stringResource(R.string.selection_save), onSave)
                    FilledTonalButton(onClick = onCopy) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.copy))
                    }
                }
            }
        }
    }
}

@Composable
private fun PausedBanner(incoming: Int, onResume: () -> Unit, showResume: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 4.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.paused_banner, incoming),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f),
            )
            if (showResume) {
                StreamActionButton(Icons.Default.PlayArrow, stringResource(R.string.resume), onResume)
            }
        }
    }
}

@Composable
internal fun ExtendedCopySheet(text: String, onDismiss: () -> Unit) {
    SpringBottomSheet(onDismissRequest = onDismiss, skipPartiallyExpanded = true) { close ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Outlined.Description, null, tint = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.extended_copy),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { close(onDismiss) }) {
                Icon(Icons.Default.Close, stringResource(R.string.close))
            }
        }
        InstrumentPanel(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
            SelectionContainer {
                Text(
                    text,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()).padding(12.dp),
                )
            }
        }
    }
}

@Composable
internal fun RecordingSavedSheet(
    session: SessionEntity,
    backfill: Long,
    isSnapshot: Boolean = false,
    onOpenSession: () -> Unit,
    onShare: (SessionExporter.Format) -> Unit,
    onDismiss: () -> Unit,
) {
    SpringBottomSheet(onDismissRequest = onDismiss) { close ->
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InstrumentPanel(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                            SleuthGraphic(R.drawable.sleuth_report, Modifier.size(28.dp))
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            stringResource(if (isSnapshot) R.string.snapshot_saved else R.string.recording_saved),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            session.name,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            if (backfill > 0) {
                                stringResource(R.string.recording_saved_lines_context, session.lineCount, backfill)
                            } else {
                                stringResource(R.string.recording_saved_lines, session.lineCount)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Button(onClick = { close(onOpenSession) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.Description, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.report_preview))
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { onShare(SessionExporter.Format.ZIP) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.FolderZip, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.report_share_zip))
                }
                OutlinedButton(
                    onClick = { onShare(SessionExporter.Format.TXT) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Outlined.Description, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.report_share_txt))
                }
            }
            TextButton(onClick = { close(onDismiss) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.later))
            }
        }
    }
}
