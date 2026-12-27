package io.github.shiaho777.logsleuth.app.ui.report

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.apps.AppChoice
import io.github.shiaho777.logsleuth.app.core.export.SessionExporter
import io.github.shiaho777.logsleuth.app.ui.components.LocalAppIconCache
import io.github.shiaho777.logsleuth.app.ui.components.SearchField
import io.github.shiaho777.logsleuth.app.ui.components.SleuthOutlinedButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthPrimaryButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthTextButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToastHost
import io.github.shiaho777.logsleuth.app.ui.components.SleuthTonalButton
import io.github.shiaho777.logsleuth.app.ui.components.sleuthScroll
import io.github.shiaho777.logsleuth.app.ui.guide.LocalTourController
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthGraphic
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion
import io.github.shiaho777.logsleuth.app.ui.theme.sleuthCardColor
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiAvatarButton
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonGroup
import ui.feice.mochi.basic.MochiEmptyState
import ui.feice.mochi.basic.MochiEmptyStateDefaults
import ui.feice.mochi.basic.MochiNotificationHost
import ui.feice.mochi.basic.MochiProgressBar
import ui.feice.mochi.basic.MochiSkeleton
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.MochiTaskProgressCard
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.rememberMochiNotificationState
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.effect.scroll.mochiScrollIndicator
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListIconTile
import ui.feice.mochi.list.MochiListLeadingStyle
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.shape.MochiRoundedRectangle

/**
 * Guided 3-step bug-report flow: pick app → reproduce while recording →
 * share. Crashes in the selected app stop the recording automatically.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onBack: () -> Unit,
    onOpenSessions: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenStream: () -> Unit,
    onPreviewSession: (Long) -> Unit,
    viewModel: ReportViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsState()
    BackHandler(enabled = ui.step == 2 && !ui.isStarting && !ui.isRecording && !ui.isFinishing) {
        viewModel.prevStep()
    }
    val pickerState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshApps() }
    val scope = rememberCoroutineScope()
    val toast = rememberMochiToastState()
    val notification = rememberMochiNotificationState()
    val shareFailedMsg = stringResource(R.string.share_failed)
    val launchFailedMsg = stringResource(R.string.report_open_target_failed)
    val crashNotificationTitle = stringResource(R.string.report_crash_notification_title)
    val crashNotificationText = ui.crashCaught?.let {
        stringResource(R.string.report_crash_notification_text, it)
    }.orEmpty()
    LaunchedEffect(ui.crashCaught) {
        if (ui.crashCaught == null) return@LaunchedEffect
        val localPackage = if (ui.sourceEndpoint == null) ui.selectedApp?.packageName else null
        notification.show(
            title = crashNotificationTitle,
            message = crashNotificationText,
            icon = {
                val appIcon = localPackage?.let { LocalAppIconCache.current?.iconForPackage(it) }
                if (appIcon != null) {
                    Image(
                        bitmap = appIcon,
                        contentDescription = null,
                        modifier = Modifier.size(38.dp).clip(MochiRoundedRectangle(10.dp)),
                    )
                } else {
                    SleuthGraphic(
                        R.drawable.sleuth_crash,
                        Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            },
            durationMillis = 4_200L,
        )
    }

    // Tour hook: the overlay picks the first app and steps the wizard
    // forward so the user sees the reproduce stage, then backs out.
    val tour = LocalTourController.current
    DisposableEffect(Unit) {
        var steppedByTour = false
        tour.actions["reportDemo"] = {
            val s = viewModel.ui.value
            if (s.step == 1 && s.selectedApp == null && s.apps.isNotEmpty()) {
                viewModel.selectApp(s.apps.first())
                viewModel.nextStep()
                steppedByTour = true
            }
        }
        tour.actions["reportUndemo"] = {
            if (steppedByTour) viewModel.prevStep()
        }
        tour.actions["leave.report"] = {
            if (steppedByTour) viewModel.prevStep()
        }
        onDispose {
            listOf("reportDemo", "reportUndemo", "leave.report")
                .forEach { tour.actions.remove(it) }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                InstrumentTopBar(title = stringResource(R.string.nav_report))
            },
        ) { padding ->
            BoxWithConstraints(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .consumeWindowInsets(padding)
                    .imePadding()
                    .tourTarget("reportContent")
                    .wrapContentSize(Alignment.TopCenter)
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
            ) {
                val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
                val compact = maxHeight < 420.dp * scale
                val inlineSteps = maxWidth >= 560.dp * scale
                Column(Modifier.fillMaxSize()) {
                    if (!compact && !(inlineSteps && ui.step == 1)) StepHeader(step = ui.step, modifier = Modifier.padding(bottom = 16.dp))
                    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
                    val travel = with(LocalDensity.current) { 24.dp.roundToPx() } * direction
                    AnimatedContent(
                        targetState = ui,
                        modifier = Modifier.weight(1f),
                        transitionSpec = { SleuthMotion.swap(if (targetState.step > initialState.step) travel else -travel) },
                        contentKey = { it.step },
                        label = "reportStep",
                    ) { page ->
                        Column(Modifier.fillMaxSize()) {
                            when (page.step) {
                                1 -> pickerState.SaveableStateProvider(page.sourceEndpoint ?: "local") {
                                    StepPickApp(
                                        ui = page,
                                        compact = compact,
                                        inlineSteps = inlineSteps,
                                        onSelect = viewModel::selectApp,
                                        onNext = viewModel::nextStep,
                                        onOpenSetup = onOpenSetup,
                                    )
                                }

                                2 -> StepReproduce(
                                    ui = page,
                                    recordedLines = viewModel.recordedLines,
                                    onBack = viewModel::prevStep,
                                    onStart = viewModel::startRecording,
                                    onStopShare = viewModel::stopRecording,
                                    onOpenSetup = onOpenSetup,
                                    onOpenStream = onOpenStream,
                                    onOpenTarget = {
                                        if (!viewModel.openTarget()) scope.launch { toast.show(launchFailedMsg) }
                                    },
                                )

                                else -> page.finishedSession?.let { session ->
                                    StepShare(
                                        lineCount = session.lineCount,
                                        crashApp = page.crashCaught,
                                        exporting = page.exporting,
                                        onPreview = { onPreviewSession(session.id) },
                                        onShare = { format ->
                                            viewModel.share(format) { result ->
                                                result.onFailure { scope.launch { toast.show(shareFailedMsg) } }
                                            }
                                        },
                                        onKeep = {
                                            pickerState.removeState(page.sourceEndpoint ?: "local")
                                            viewModel.finishReport()
                                            onOpenSessions()
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        SleuthToastHost(toast)
        MochiNotificationHost(notification)
    }
}

@Composable
private fun StepHeader(step: Int, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.step_counter, step)
    val labels = listOf(
        stringResource(R.string.report_phase_app),
        stringResource(R.string.report_phase_record),
        stringResource(R.string.report_phase_report),
    )
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "$description, ${labels[step - 1]}"
                progressBarRangeInfo = ProgressBarRangeInfo(step.toFloat(), 0f..3f, 2)
            },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            labels.forEachIndexed { index, label ->
                val current = index + 1 == step
                val tint by animateColorAsState(
                    if (current) colors.primary else colors.onSurfaceVariant,
                    SleuthMotion.fastEffectsSpec(),
                    label = "stepLabel",
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        label,
                        modifier = Modifier.fillMaxWidth(),
                        color = tint,
                        style = MaterialTheme.typography.labelLarge.copy(
                            textAlign = TextAlign.Center,
                            fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
                        ),
                    )
                    MochiProgressBar(
                        progress = if (index < step) 1f else 0f,
                        modifier = Modifier.fillMaxWidth(),
                        height = 5.dp,
                        color = colors.primary,
                        trackColor = colors.outlineVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.StepPickApp(
    ui: ReportUiState,
    compact: Boolean,
    inlineSteps: Boolean,
    onSelect: (AppChoice) -> Unit,
    onNext: () -> Unit,
    onOpenSetup: () -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(ui.apps, query) {
        val term = query.trim()
        if (term.isEmpty()) ui.apps
        else ui.apps.filter { it.label.contains(term, true) || it.packageName.contains(term, true) }
    }

    if (!compact) {
        Text(stringResource(R.string.report_step1_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
    }
    val listState = rememberLazyListState()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (inlineSteps) StepHeader(step = ui.step, modifier = Modifier.weight(1f))
        SearchField(
            modifier = Modifier.weight(1f),
            query = query,
            onQueryChange = { query = it; listState.requestScrollToItem(0) },
            label = stringResource(R.string.report_search_apps),
        )
    }
    LazyColumn(
        flingBehavior = MochiScrollDefaults.flingBehavior(),
        state = listState,
        modifier = Modifier.weight(1f).padding(top = 8.dp).mochiScrollIndicator(listState),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (compact && !inlineSteps) item { StepHeader(step = ui.step) }
        if (!ui.hasAccess) {
            item {
                ReportNotice(
                    text = stringResource(R.string.report_access_required),
                    action = stringResource(R.string.no_access_action),
                    onAction = onOpenSetup,
                )
            }
        }
        if (ui.appsLoading) {
            items(3) {
                MochiSkeleton(
                    loading = true,
                    shape = MochiRoundedRectangle(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(Modifier.fillMaxWidth().height(66.dp))
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                MochiEmptyState(
                    title = stringResource(if (query.isBlank()) R.string.report_no_apps else R.string.report_no_matches),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    icon = {
                        SleuthGraphic(
                            if (query.isBlank()) R.drawable.sleuth_archive else R.drawable.sleuth_search,
                            Modifier.size(MochiEmptyStateDefaults.IconSize),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                )
            }
        }
        if (!ui.appsLoading && query.isBlank() && ui.recentApps.isNotEmpty()) {
            item(key = "recent-apps") {
                RecentAppRow(ui.recentApps, ui.selectedApp, ui.sourceEndpoint == null, onSelect)
            }
        }
        items(filtered.size, key = { filtered[it].packageName }) { i ->
            val app = filtered[i]
            val selected = app.packageName == ui.selectedApp?.packageName
            val background by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f).compositeOver(sleuthCardColor()) else sleuthCardColor(),
                SleuthMotion.fastEffectsSpec(),
                label = "appSelection",
            )
            MochiListRow(
                title = app.label,
                subtitle = app.packageName,
                onClick = {
                    keyboard?.hide()
                    onSelect(app)
                },
                leading = { ReportAppIcon(app, local = ui.sourceEndpoint == null, size = 34.dp) },
                leadingStyle = MochiListLeadingStyle.Tile,
                leadingSize = 34.dp,
                checked = selected,
                selected = selected,
                modifier = Modifier.fillMaxWidth().clip(MochiRoundedRectangle(22.dp)).background(background).animateItem(),
                colors = MochiListDefaults.colors(
                    container = background,
                ),
            )
        }
    }
    if (compact && ui.selectedApp == null) return
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.End) {
        SleuthPrimaryButton(onClick = onNext, enabled = ui.selectedApp != null && !ui.appsLoading) {
            Text(stringResource(R.string.report_next))
            SleuthIcon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.ColumnScope.StepReproduce(
    ui: ReportUiState,
    recordedLines: StateFlow<Long>,
    onBack: () -> Unit,
    onStart: () -> Unit,
    onStopShare: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenStream: () -> Unit,
    onOpenTarget: () -> Unit,
) {
    Column(Modifier.weight(1f).sleuthScroll()) {
        Text(
            stringResource(R.string.report_step2_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.height(12.dp))

        InstrumentPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ui.selectedApp?.let { ReportAppIcon(it, local = ui.sourceEndpoint == null, size = 36.dp) }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            ui.selectedApp?.label ?: "",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            ui.selectedApp?.packageName ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        ui.crashCaught?.let { app ->
            ReportCrashLabel(app, Modifier.padding(vertical = 10.dp))
        }
    }

    if (ui.failed) {
        Text(
            stringResource(if (ui.isRecording) R.string.report_stop_failed else R.string.report_recording_failed),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 6.dp),
        )
    }
    when {
        ui.isStarting || ui.isFinishing -> {
            MochiTaskProgressCard(
                title = stringResource(if (ui.isStarting) R.string.report_starting else R.string.report_finishing),
                progress = null,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }

        ui.isRecording -> {
            ReportRecordingProgress(recordedLines)
            if (ui.sourceEndpoint == null) {
                SleuthOutlinedButton(onClick = onOpenTarget, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.report_open_target))
                }
                Spacer(Modifier.height(10.dp))
            }
            SleuthPrimaryButton(onClick = onStopShare, modifier = Modifier.fillMaxWidth()) {
                SleuthIcon(Icons.Default.Stop, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.report_stop_share))
            }
        }

        ui.otherRecording -> ReportNotice(
            text = stringResource(R.string.report_other_recording),
            action = stringResource(R.string.report_open_recording),
            onAction = onOpenStream,
        )

        !ui.hasAccess -> ReportNotice(
            text = stringResource(R.string.report_access_required),
            action = stringResource(R.string.no_access_action),
            onAction = onOpenSetup,
        )

        else -> SleuthPrimaryButton(onClick = onStart, enabled = !ui.appsLoading, modifier = Modifier.fillMaxWidth()) {
            SleuthIcon(Icons.Default.FiberManualRecord, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.report_start_recording))
        }
    }
    SleuthTextButton(
        onClick = onBack,
        enabled = !ui.isStarting && !ui.isRecording && !ui.isFinishing,
        modifier = Modifier.align(Alignment.CenterHorizontally),
    ) {
        SleuthIcon(Icons.Default.ChevronLeft, contentDescription = null)
        Text(stringResource(R.string.report_back))
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun ReportRecordingProgress(recordedLines: StateFlow<Long>) {
    val count by recordedLines.collectAsState()
    MochiTaskProgressCard(
        title = stringResource(R.string.session_recording_live),
        progress = null,
        status = stringResource(R.string.report_recording_active, count),
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun StepShare(
    lineCount: Long,
    crashApp: String?,
    exporting: Boolean,
    onPreview: () -> Unit,
    onShare: (SessionExporter.Format) -> Unit,
    onKeep: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().sleuthScroll().padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        InstrumentPanel(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SleuthGraphic(R.drawable.sleuth_report, Modifier.size(56.dp))
                Column(
                    modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        stringResource(R.string.report_captured_lines, lineCount),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    crashApp?.let { ReportCrashLabel(it) }
                }
            }
        }

        SleuthPrimaryButton(
            onClick = onPreview,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        ) {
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
                enabled = !exporting,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.report_share_zip), maxLines = 1)
            }
            SleuthTonalButton(
                onClick = { onShare(SessionExporter.Format.TXT) },
                enabled = !exporting,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.report_share_txt), maxLines = 1)
            }
        }
        if (exporting) {
            MochiTaskProgressCard(
                title = stringResource(R.string.report_exporting),
                progress = null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        SleuthTextButton(onClick = onKeep, enabled = !exporting, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            SleuthIcon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.report_keep))
        }
    }
}


@Composable
private fun ReportCrashLabel(app: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SleuthIcon(
            Icons.Default.BugReport,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(18.dp),
        )
        Text(
            stringResource(R.string.report_crash_caught, app),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun ReportNotice(text: String, action: String, onAction: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    MochiSurface(
        onClick = onAction,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SleuthIcon(Icons.Outlined.Info, null, Modifier.size(22.dp), tint = colors.onSecondaryContainer)
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text, style = MaterialTheme.typography.bodyMedium, color = colors.onSecondaryContainer)
                Text(action, style = MaterialTheme.typography.labelLarge, color = colors.onSecondaryContainer)
            }
            SleuthIcon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = colors.onSecondaryContainer)
        }
    }
}

@Composable
private fun RecentAppRow(
    apps: List<AppChoice>,
    selectedApp: AppChoice?,
    local: Boolean,
    onSelect: (AppChoice) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(R.string.report_recent_apps),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (selectedApp != null && selectedApp in apps) {
                Text(
                    selectedApp.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        LazyRow(flingBehavior = MochiScrollDefaults.flingBehavior(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(apps, key = { it.packageName }) { app ->
                val selected = app == selectedApp
                val colors = MaterialTheme.colorScheme
                MochiAvatarButton(
                    onClick = { onSelect(app) },
                    size = 52.dp,
                    inset = 6.dp,
                    colors = MochiButtonDefaults.barColors().copy(
                        container = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
                        content = if (selected) colors.onPrimaryContainer else colors.onSurface,
                    ),
                    modifier = Modifier.semantics {
                        contentDescription = if (local) "${app.label}, ${app.packageName}" else app.packageName
                        this.selected = selected
                    },
                ) {
                    ReportAppAvatar(app, local)
                }
            }
        }
    }
}

@Composable
private fun ReportAppAvatar(app: AppChoice, local: Boolean) {
    val bitmap = if (local) LocalAppIconCache.current?.iconForPackage(app.packageName) else null
    if (bitmap != null) {
        Image(bitmap, contentDescription = null, modifier = Modifier.size(40.dp))
    } else if (local) {
        SleuthIcon(
            Icons.Default.Apps,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
        )
    } else {
        Text(
            app.packageName.substringAfterLast('.').take(2).uppercase(),
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@Composable
private fun ReportAppIcon(app: AppChoice, local: Boolean, size: Dp = 32.dp) {
    val bitmap = if (local) LocalAppIconCache.current?.iconForPackage(app.packageName) else null
    if (bitmap != null) {
        Image(
            bitmap,
            contentDescription = null,
            modifier = Modifier.size(size).clip(MochiRoundedRectangle(size * 0.2237f)),
        )
    } else {
        MochiListIconTile(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            contentColor = MaterialTheme.colorScheme.primary,
            size = size,
            cornerRadius = size * 0.2237f,
        ) {
            SleuthIcon(
                Icons.Default.Apps,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.55f),
            )
        }
    }
}
