package io.github.shiaho777.logsleuth.app.ui.stream

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import io.github.shiaho777.logsleuth.app.service.RecordingState
import io.github.shiaho777.logsleuth.app.ui.components.LocalAppIconCache
import io.github.shiaho777.logsleuth.app.ui.components.LocalLogRowPrefs
import io.github.shiaho777.logsleuth.app.ui.components.SearchInputBar
import io.github.shiaho777.logsleuth.app.ui.components.SleuthIconButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthIconMenu
import io.github.shiaho777.logsleuth.app.ui.components.SleuthPrimaryButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthTextButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToggleIconButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthTonalButton
import io.github.shiaho777.logsleuth.app.ui.components.SpringBottomSheet
import io.github.shiaho777.logsleuth.app.ui.components.sleuthScroll
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBarIconButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.LocalLevelColors
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthGraphic
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMark
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion
import io.github.shiaho777.logsleuth.app.ui.theme.sleuthCardColor
import io.github.shiaho777.logsleuth.app.ui.theme.sleuthGroupBackground
import java.text.NumberFormat
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonGroup
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiFloatingActionButton
import ui.feice.mochi.basic.MochiHorizontalDivider
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiLogViewDefaults
import ui.feice.mochi.basic.MochiMorphIndicator
import ui.feice.mochi.basic.MochiProgressBar
import ui.feice.mochi.basic.MochiSheetHeader
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.MochiTooltip
import ui.feice.mochi.basic.MochiWavyProgressRing
import ui.feice.mochi.basic.Text
import ui.feice.mochi.effect.content.MochiCounterText
import ui.feice.mochi.effect.content.MochiMorphIcon
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.effect.overscroll.mochiContainedScroll
import ui.feice.mochi.effect.overscroll.rememberMochiOverscrollEffect
import ui.feice.mochi.effect.scroll.mochiScrollIndicator
import ui.feice.mochi.list.MochiListIconTile
import ui.feice.mochi.shape.MochiRoundedRectangle

/**
 * Presentational chrome around the live list: top bars, status banners, the
 * jump buttons, the selection bar and the saved-session sheet.
 *
 * Kept apart from `StreamScreen` so the screen file stays about state and
 * gestures, and these pure "take data + lambdas, draw it" pieces can be
 * reasoned about (and previewed) on their own.
 */

@Composable
internal fun RecordingBannerHost(
    recordingState: StateFlow<RecordingState>,
    onPause: () -> Unit,
    onStop: () -> Unit,
) {
    val recording by recordingState.collectAsState()
    AnimatedVisibility(
        visible = recording.isRecording,
        enter = SleuthMotion.expand(),
        exit = SleuthMotion.collapse(),
    ) {
        RecordingBanner(
            lineCount = recording.lineCount,
            missedEntries = recording.missedEntries,
            paused = recording.paused,
            onPause = onPause,
            onStop = onStop,
        )
    }
}

@Composable
internal fun RecordingBanner(
    lineCount: Long,
    missedEntries: Long,
    paused: Boolean,
    onPause: () -> Unit,
    onStop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (paused) colors.primary.copy(alpha = 0.10f) else colors.error.copy(alpha = 0.10f),
        animationSpec = SleuthMotion.fastEffectsSpec(), label = "recordingContainer",
    )
    val accent = if (paused) colors.primary else colors.error
    val actionColors = MochiButtonDefaults.colors(MochiButtonStyle.Text).copy(
        container = Color.Transparent,
        content = accent,
        pressedContainer = accent.copy(alpha = 0.10f),
    )
    MochiSurface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = MochiRoundedRectangle(26.dp),
        color = container,
        contentColor = colors.onSurface,
    ) {
        Column(Modifier.padding(start = 14.dp, end = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SleuthIcon(
                    if (paused) Icons.Default.Pause else Icons.Default.FiberManualRecord,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = accent,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(if (paused) R.string.recording_banner_paused else R.string.recording_banner, lineCount),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                val pauseLabel = stringResource(if (paused) R.string.stream_resume_recording else R.string.stream_pause_recording)
                val stopLabel = stringResource(R.string.stream_stop_recording)
                MochiTooltip(text = pauseLabel) {
                    MochiIconButton(onClick = onPause, style = MochiButtonStyle.Text, colors = actionColors, size = 48.dp) {
                        MochiMorphIcon(
                            icon = if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            modifier = Modifier.size(22.dp).semantics { contentDescription = pauseLabel },
                            tint = accent,
                        )
                    }
                }
                MochiTooltip(text = stopLabel) {
                    MochiIconButton(onClick = onStop, style = MochiButtonStyle.Text, colors = actionColors, size = 48.dp) {
                        SleuthIcon(
                            Icons.Default.Stop,
                            contentDescription = stopLabel,
                            tint = colors.error,
                        )
                    }
                }
            }
            if (!paused) {
                // Static bar: an indeterminate wavy animation redraws every
                // frame on top of the live stream and was the recording hot spot.
                MochiProgressBar(
                    progress = 1f,
                    modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 6.dp, bottom = 8.dp),
                    color = colors.error,
                    trackColor = colors.error.copy(alpha = 0.16f),
                    height = 4.dp,
                )
            }
            if (missedEntries > 0) {
                Text(
                    stringResource(R.string.recording_gap_count, missedEntries),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 26.dp, bottom = 8.dp),
                )
            }
        }
    }
}


@Composable
internal fun CaptureNotice(label: String) {
    MochiSurface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = MochiRoundedRectangle(16.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

@Composable
internal fun StreamCapturePanel(
    state: LogcatEngine.State,
    access: AccessState?,
    adbHeld: Boolean,
    showActions: Boolean,
    paused: Boolean,
    pausedIncoming: StateFlow<Int>,
    recording: Boolean,
    onPauseToggle: () -> Unit,
    onStartRecording: () -> Unit,
    onSave: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val levels = LocalLevelColors.current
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
    val pauseLabel = stringResource(if (paused) R.string.resume else R.string.pause)
    val snapshotLabel = stringResource(R.string.stream_snapshot)
    val recordLabel = stringResource(R.string.stream_record)
    val recordEnabled = access?.granted == true && !recording
    MochiSurface(modifier = Modifier.fillMaxWidth(), shape = RectangleShape, color = sleuthGroupBackground(), contentColor = colors.onSurface) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(start = 16.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f).tourTarget("engineStatus").padding(end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state == LogcatEngine.State.STARTING && access?.granted == true && !adbHeld) {
                        MochiWavyProgressRing(progress = null, size = 22.dp, strokeWidth = 2.dp, amplitude = 1.dp, color = colors.primary)
                    } else {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(tint))
                    }
                    Column(Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = label,
                            transitionSpec = { SleuthMotion.swap(8) },
                            label = "engineStatus",
                        ) { current ->
                            Text(
                                stringResource(current),
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (source != null) {
                            Text(
                                source,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (showActions) {
                    SleuthToggleIconButton(
                        checked = paused,
                        onCheckedChange = { onPauseToggle() },
                        tooltip = pauseLabel,
                        modifier = Modifier.tourTarget("pause"),
                    ) {
                        MochiMorphIcon(
                            icon = if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            modifier = Modifier.semantics { contentDescription = pauseLabel },
                            tint = if (paused) colors.onSecondaryContainer else colors.onSurfaceVariant,
                        )
                    }
                    SleuthIconButton(onClick = onSave, modifier = Modifier.tourTarget("scopeActions"), tooltip = snapshotLabel) {
                        SleuthIcon(Icons.Default.Save, snapshotLabel)
                    }
                    AnimatedVisibility(visible = !recording, enter = fadeIn(), exit = fadeOut()) {
                        SleuthPrimaryButton(
                            onClick = onStartRecording,
                            enabled = recordEnabled,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.padding(start = 4.dp),
                        ) {
                            SleuthIcon(Icons.Default.FiberManualRecord, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(recordLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }
            AnimatedVisibility(visible = paused, enter = SleuthMotion.expand(), exit = SleuthMotion.collapse()) {
                PausedBanner(pausedIncoming.collectAsState().value, onPauseToggle, showResume = !showActions)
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
    SleuthTextButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
    ) {
        SleuthIcon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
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
                if (LocalDensity.current.fontScale <= 1.15f) SleuthMark(Modifier.size(36.dp))
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    minFontScale = 0.85f,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        actions = {
            val searchLabel = stringResource(R.string.search_hint)
            InstrumentBarIconButton(
                onClick = onSearch,
                modifier = Modifier.tourTarget("search"),
                tooltip = searchLabel,
            ) {
                SleuthIcon(Icons.Default.Search, contentDescription = searchLabel, tint = MaterialTheme.colorScheme.onSurface)
            }
            val bubbleLabel = stringResource(R.string.bubble_controls)
            SleuthToggleIconButton(
                checked = bubbleEnabled,
                onCheckedChange = { onBubbleToggle() },
                tooltip = bubbleLabel,
                modifier = Modifier.tourTarget("bubble"),
            ) {
                SleuthIcon(Icons.Default.BubbleChart, contentDescription = bubbleLabel)
            }
            var more by remember { mutableStateOf(false) }
            val moreItems = listOf(
                MochiItem(
                    label = stringResource(R.string.clear_logs_title),
                    icon = { tint -> SleuthIcon(Icons.Default.Clear, null, Modifier.size(18.dp), tint = tint) },
                ),
                MochiItem(
                    label = stringResource(R.string.restart_logging),
                    icon = { tint -> SleuthIcon(Icons.Default.Refresh, null, Modifier.size(18.dp), tint = tint) },
                ),
            )
            SleuthIconMenu(
                expanded = more,
                onExpandedChange = { more = it },
                items = moreItems.toImmutableList(),
                onItemClick = { index -> if (index == 0) onClear() else onRestart() },
            ) {
                SleuthIcon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more), tint = MaterialTheme.colorScheme.onSurface)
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
    onCaseSensitiveChange: ((Boolean) -> Unit)?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    label: String = stringResource(R.string.search_hint),
) {
    val colors = MaterialTheme.colorScheme
    val caseLabel = stringResource(R.string.search_case_sensitive)
    val previousLabel = stringResource(R.string.search_prev)
    val nextLabel = stringResource(R.string.search_next)
    val canNavigate = !pending && hits > 0

    MochiSurface(modifier = Modifier.fillMaxWidth(), shape = RectangleShape, color = sleuthGroupBackground()) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp),
        ) {
            val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
            val toolsWidth = 144.dp + 140.dp * scale
            val inline = maxWidth >= toolsWidth + 300.dp * scale
            val controls: @Composable (Modifier) -> Unit = { modifier ->
                Row(
                    modifier = modifier,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onCaseSensitiveChange != null) {
                        SleuthToggleIconButton(
                            checked = caseSensitive,
                            onCheckedChange = onCaseSensitiveChange,
                            tooltip = caseLabel,
                        ) {
                            SleuthIcon(Icons.Default.TextFields, contentDescription = caseLabel)
                        }
                    }
                    Box(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                        when {
                            query.isBlank() -> Unit
                            pending -> Row(verticalAlignment = Alignment.CenterVertically) {
                                MochiMorphIndicator(Modifier.size(24.dp), color = colors.primary)
                                Text(stringResource(R.string.search_pending), style = MaterialTheme.typography.labelMedium)
                            }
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
                    SleuthIconButton(onClick = onPrev, enabled = canNavigate, tooltip = previousLabel) {
                        SleuthIcon(Icons.Default.KeyboardArrowUp, contentDescription = previousLabel)
                    }
                    SleuthIconButton(onClick = onNext, enabled = canNavigate, tooltip = nextLabel) {
                        SleuthIcon(Icons.Default.KeyboardArrowDown, contentDescription = nextLabel)
                    }
                }
            }
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SearchInputBar(
                        modifier = Modifier.weight(1f).padding(bottom = if (inline) 6.dp else 0.dp),
                        query = query,
                        label = label,
                        onQueryChange = onQueryChange,
                        onClose = onClose,
                        onSubmit = { if (canNavigate) onNext() },
                    )
                    if (inline) controls(Modifier.width(toolsWidth))
                }
                if (!inline) controls(Modifier.fillMaxWidth())
                MochiHorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant)
            }
        }
    }
}

@Composable
internal fun StreamListFooter(total: Int) {
    val numbers = remember { NumberFormat.getIntegerInstance() }
    val formattedTotal = remember(total) { numbers.format(total) }
    MochiHorizontalDivider()
    Text(
        stringResource(R.string.scrollbar_total, formattedTotal),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelSmall.copy(textAlign = TextAlign.End),
    )
}

/** Reads the buffer size in its own scope and throttles it so appends don't
 *  relayout the caption on every 16ms batch. */
@Composable
internal fun StreamFooterHost(entries: List<UiLogEntry>) {
    var shown by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (isActive) {
            val total = entries.size
            if (total != shown) shown = total
            delay(250)
        }
    }
    if (shown > 0) StreamListFooter(shown)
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
    val hasEntries by remember {
        derivedStateOf { entries.isNotEmpty() }
    }
    Column(
        // Clear of the progress rail hugging the right edge, and of the
        // line-count caption that sits at its foot.
        modifier = Modifier.tourTarget("fab").padding(end = 12.dp, bottom = 22.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AnimatedVisibility(
            visible = canScrollBack && hasEntries && !selecting,
            enter = scaleIn(SleuthMotion.fastSpatialSpec()),
            exit = scaleOut(SleuthMotion.fastSpatialSpec()),
        ) {
            val topLabel = stringResource(R.string.scroll_top)
            MochiTooltip(text = topLabel) {
                MochiFloatingActionButton(
                    onClick = onJumpTop,
                    size = 48.dp,
                    colors = MochiButtonDefaults.colors(MochiButtonStyle.Tonal).copy(
                        container = sleuthCardColor(), content = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    SleuthIcon(
                        Icons.Default.KeyboardArrowUp,
                        contentDescription = topLabel,
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = !followTail && hasEntries && !selecting,
            enter = scaleIn(SleuthMotion.fastSpatialSpec()),
            exit = scaleOut(SleuthMotion.fastSpatialSpec()),
        ) {
            val bottomLabel = stringResource(R.string.scroll_bottom)
            MochiTooltip(text = bottomLabel) {
                MochiFloatingActionButton(
                    onClick = onJumpBottom,
                    size = 48.dp,
                    colors = MochiButtonDefaults.colors(MochiButtonStyle.Filled).copy(
                        container = MaterialTheme.colorScheme.primary, content = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    SleuthIcon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = bottomLabel,
                    )
                }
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
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val itemColors = MochiButtonDefaults.colors(MochiButtonStyle.Text).copy(
        container = Color.Transparent,
        content = colors.onSurfaceVariant,
        pressedContainer = colors.primary.copy(alpha = 0.10f),
    )
    val primaryColors = MochiButtonDefaults.colors(MochiButtonStyle.Filled).copy(
        container = colors.primary,
        content = colors.onPrimary,
    )
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically(SleuthMotion.fastSpatialSpec()) { it / 2 } + fadeIn(SleuthMotion.fastEffectsSpec()),
        exit = slideOutVertically(SleuthMotion.fastSpatialSpec()) { it / 2 } + fadeOut(SleuthMotion.fastEffectsSpec()),
    ) {
        MochiSurface(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
        ) {
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val selectionLabel = stringResource(R.string.selected_count, count)
                MochiCounterText(
                    value = count.toLong(),
                    format = { selectionLabel },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.primary,
                    modifier = Modifier.padding(vertical = 4.dp).clearAndSetSemantics { contentDescription = selectionLabel },
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    val selectAllLabel = stringResource(R.string.select_all)
                    val extendedCopyLabel = stringResource(R.string.extended_copy)
                    val saveLabel = stringResource(R.string.selection_save)
                    val copyLabel = stringResource(R.string.copy)
                    val closeLabel = stringResource(R.string.close)
                    MochiIconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onSelectAll()
                    }, style = MochiButtonStyle.Text, colors = itemColors, size = 48.dp) {
                        SleuthIcon(Icons.Default.SelectAll, selectAllLabel, tint = colors.onSurfaceVariant)
                    }
                    MochiIconButton(onClick = onExtendedCopy, style = MochiButtonStyle.Text, colors = itemColors, size = 48.dp) {
                        SleuthIcon(Icons.Default.TextFields, extendedCopyLabel, tint = colors.onSurfaceVariant)
                    }
                    MochiIconButton(onClick = onSave, style = MochiButtonStyle.Text, colors = itemColors, size = 48.dp) {
                        SleuthIcon(Icons.Default.Save, saveLabel, tint = colors.onSurfaceVariant)
                    }
                    MochiIconButton(onClick = onCopy, style = MochiButtonStyle.Filled, colors = primaryColors, size = 48.dp) {
                        SleuthIcon(Icons.Default.ContentCopy, copyLabel, tint = colors.onPrimary)
                    }
                    MochiIconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.ToggleOff)
                        onClear()
                    }, style = MochiButtonStyle.Text, colors = itemColors, size = 48.dp) {
                        SleuthIcon(Icons.Default.Close, closeLabel, tint = colors.onSurfaceVariant)
                    }
                }
            }
        }
    }
}


@Composable
private fun PausedBanner(incoming: Int, onResume: () -> Unit, showResume: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 32.dp, end = 16.dp, bottom = 8.dp)
            .tourTarget("pausedBanner"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.paused_banner, incoming),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (showResume) {
            StreamActionButton(Icons.Default.PlayArrow, stringResource(R.string.resume), onResume)
        }
    }
}

@Composable
internal fun ExtendedCopySheet(rows: List<UiLogEntry>, onDismiss: () -> Unit) {
    SpringBottomSheet(onDismissRequest = onDismiss, skipPartiallyExpanded = true) { close ->
        MochiSheetHeader(
            title = stringResource(R.string.extended_copy),
            navigationIcon = {
                SleuthIcon(Icons.Outlined.Description, null, tint = MaterialTheme.colorScheme.primary)
            },
            actions = {
                SleuthIconButton(onClick = { close(onDismiss) }) {
                    SleuthIcon(Icons.Default.Close, stringResource(R.string.close))
                }
            },
        )
        val columns = LocalLogRowPrefs.current.visibleColumns()
        val cache = LocalAppIconCache.current
        val state = rememberLazyListState()
        val overscroll = rememberMochiOverscrollEffect()
        val style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        SelectionContainer {
            LazyColumn(
                state = state,
                flingBehavior = MochiScrollDefaults.flingBehavior(),
                overscrollEffect = overscroll,
                contentPadding = MochiLogViewDefaults.ContentPadding,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .fillMaxHeight()
                    .clip(MochiRoundedRectangle(20.dp))
                    .background(sleuthCardColor())
                    .mochiScrollIndicator(state, overscroll = overscroll, interactive = false)
                    .mochiContainedScroll(overscroll),
            ) {
                items(rows.size) { index ->
                    Text(rows[index].copyLine(columns, cache), color = MaterialTheme.colorScheme.onSurface, style = style)
                }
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
            modifier = Modifier.fillMaxWidth().sleuthScroll()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InstrumentPanel(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MochiListIconTile(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        size = 46.dp,
                        cornerRadius = 14.dp,
                    ) {
                        SleuthGraphic(R.drawable.sleuth_report, Modifier.size(28.dp), tint = MaterialTheme.colorScheme.primary)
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
            SleuthPrimaryButton(onClick = { close(onOpenSession) }, modifier = Modifier.fillMaxWidth()) {
                SleuthIcon(Icons.Outlined.Description, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.report_preview))
            }
            MochiButtonGroup(
                modifier = Modifier.fillMaxWidth(),
                spacing = 10.dp,
            ) {
                SleuthTonalButton(
                    onClick = { onShare(SessionExporter.Format.ZIP) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.report_share_zip), maxLines = 1)
                }
                SleuthTonalButton(
                    onClick = { onShare(SessionExporter.Format.TXT) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.report_share_txt), maxLines = 1)
                }
            }
            SleuthTextButton(onClick = { close(onDismiss) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.later))
            }
        }
    }
}
