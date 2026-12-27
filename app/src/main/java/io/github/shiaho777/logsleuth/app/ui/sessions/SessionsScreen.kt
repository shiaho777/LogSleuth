package io.github.shiaho777.logsleuth.app.ui.sessions

import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.export.SessionExporter
import io.github.shiaho777.logsleuth.app.core.export.sessionFileName
import io.github.shiaho777.logsleuth.app.core.importer.LogImporter
import io.github.shiaho777.logsleuth.app.data.db.EXAMPLE_SESSION_KIND
import io.github.shiaho777.logsleuth.app.data.db.SessionEntity
import io.github.shiaho777.logsleuth.app.service.RecordingState
import io.github.shiaho777.logsleuth.app.ui.components.EmptyState
import io.github.shiaho777.logsleuth.app.ui.components.SearchBarTransition
import io.github.shiaho777.logsleuth.app.ui.components.SearchInputBar
import io.github.shiaho777.logsleuth.app.ui.components.SessionShareSheet
import io.github.shiaho777.logsleuth.app.ui.components.SleuthIconMenu
import io.github.shiaho777.logsleuth.app.ui.components.SleuthNameDialog
import io.github.shiaho777.logsleuth.app.ui.components.SleuthPrimaryButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthTextButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToastHost
import io.github.shiaho777.logsleuth.app.ui.components.sleuthChipColors
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget
import io.github.shiaho777.logsleuth.app.ui.navigation.LocalSharedTransitionScope
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBarIconButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentCard
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthGraphic
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import io.github.shiaho777.logsleuth.app.ui.theme.isNarrowWindow
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiChip
import ui.feice.mochi.basic.MochiChipGroup
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.basic.rememberSaveableMochiSheetState
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.effect.scroll.mochiScrollIndicator
import ui.feice.mochi.list.MochiListIconTile
import ui.feice.mochi.list.MochiListStatusChip
import ui.feice.mochi.list.MochiSwipeAction
import ui.feice.mochi.list.MochiSwipeRow

@Composable
fun SessionsScreen(
    animatedVisibilityScope: AnimatedVisibilityScope,
    onOpenSession: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: SessionsViewModel = hiltViewModel(),
) {
    val sessions by viewModel.sessions.collectAsState()
    val liveSessionId by viewModel.liveSessionId.collectAsState()
    val pendingDelete by viewModel.pendingDelete.collectAsState()
    val hiddenIds by viewModel.hiddenIds.collectAsState()
    val deleteFailed by viewModel.deleteFailed.collectAsState()
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(SessionCategory.ALL) }
    val keyboard = LocalSoftwareKeyboardController.current
    fun closeSearch() {
        keyboard?.hide()
        searchOpen = false
        searchQuery = ""
    }
    BackHandler(enabled = searchOpen, onBack = ::closeSearch)
    val categories = remember(sessions, category) {
        val available = sessions.mapTo(mutableSetOf()) { sessionCategory(it.session) }
        if (category != SessionCategory.ALL) available.add(category)
        SessionCategory.entries.filter { it == SessionCategory.ALL || it in available }
    }
    val term = searchQuery.trim()
    val restricted = term.isNotEmpty() || category != SessionCategory.ALL
    val shown = remember(sessions, hiddenIds, term, category) {
        sessions.filter { row ->
            val session = row.session
            session.id !in hiddenIds &&
                (category == SessionCategory.ALL || sessionCategory(session) == category) &&
                (term.isEmpty() || session.name.contains(term, ignoreCase = true) ||
                    session.filterPackage?.contains(term, ignoreCase = true) == true)
        }
    }
    var shareTarget by remember { mutableStateOf<SessionEntity?>(null) }
    val shareState = rememberSaveableMochiSheetState()
    var renameTarget by remember { mutableStateOf<SessionEntity?>(null) }
    var renameText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val toast = rememberMochiToastState()
    val scope = rememberCoroutineScope()

    val importFailed = stringResource(R.string.import_failed)
    val deletedMessage = stringResource(R.string.session_deleted)
    val deleteFailedMessage = stringResource(R.string.session_delete_failed)
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(pendingDelete) {
        val request = pendingDelete ?: return@LaunchedEffect
        val remaining = request.remainingMillis()
        if (remaining > 0) {
            toast.showUndo(deletedMessage, undoLabel, remaining) { viewModel.undoDelete(request) }
        }
    }

    LaunchedEffect(deleteFailed) {
        if (deleteFailed > 0) toast.show(deleteFailedMessage)
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.import(uri) { result ->
                scope.launch {
                    result.onSuccess { onOpenSession(it) }
                        .onFailure { toast.show(importFailed) }
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            SearchBarTransition(searchOpen) { searching ->
                if (searching) {
                    MochiSurface(shape = androidx.compose.ui.graphics.RectangleShape, color = io.github.shiaho777.logsleuth.app.ui.theme.sleuthGroupBackground()) {
                        SearchInputBar(
                            query = searchQuery,
                            label = stringResource(R.string.sessions_search),
                            onQueryChange = { searchQuery = it; listState.requestScrollToItem(0) },
                            onClose = ::closeSearch,
                            modifier = Modifier.statusBarsPadding().padding(start = 12.dp, end = 12.dp, bottom = 6.dp),
                        )
                    }
                } else {
                    InstrumentTopBar(
                        title = stringResource(R.string.sessions_title),
                        actions = {
                            InstrumentBarIconButton(
                                onClick = { searchOpen = true },
                                tooltip = stringResource(R.string.sessions_search),
                            ) {
                                SleuthIcon(Icons.Default.Search, contentDescription = stringResource(R.string.sessions_search), tint = MaterialTheme.colorScheme.onSurface)
                            }
                            InstrumentBarIconButton(
                                onClick = { importLauncher.launch(LogImporter.documentTypes()) },
                                tooltip = stringResource(R.string.import_logs),
                            ) {
                                SleuthIcon(Icons.Default.FileUpload, contentDescription = stringResource(R.string.import_logs), tint = MaterialTheme.colorScheme.onSurface)
                            }
                        },
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
                .tourTarget("sessionsContent").wrapContentSize(Alignment.TopCenter)
                .widthIn(max = 720.dp).fillMaxSize(),
        ) {
            if (categories.size > 2 || category != SessionCategory.ALL) {
                MochiChipGroup(
                    modifier = Modifier.fillMaxWidth(),
                    wrap = false,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    spacing = 8.dp,
                ) {
                    categories.forEach { choice ->
                        MochiChip(
                            label = stringResource(choice.label),
                            selected = category == choice,
                            showCheck = true,
                            onClick = { category = choice; listState.requestScrollToItem(0) },
                            colors = sleuthChipColors(),
                        )
                    }
                }
            }
            if (shown.isEmpty()) {
                EmptyState(
                    text = stringResource(if (restricted) R.string.sessions_no_matches else R.string.sessions_empty),
                    graphic = if (restricted) R.drawable.sleuth_search else R.drawable.sleuth_archive,
                    action = if (restricted) {
                        {
                            SleuthTextButton(onClick = {
                                searchQuery = ""
                                category = SessionCategory.ALL
                            }) { Text(stringResource(R.string.clear)) }
                        }
                    } else {
                        {
                            SleuthPrimaryButton(onClick = { importLauncher.launch(LogImporter.documentTypes()) }) {
                                Text(stringResource(R.string.welcome_import))
                            }
                        }
                    },
                )
            } else {
                LazyColumn(
                    flingBehavior = MochiScrollDefaults.flingBehavior(),
                    state = listState,
                    modifier = Modifier.fillMaxSize().mochiScrollIndicator(listState, interactive = false),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(shown.size, key = { shown[it].session.id }) { i ->
                        val row = shown[i]
                        val session = row.session
                        val isLive = liveSessionId == session.id
                        val deleteLabel = stringResource(R.string.delete)
                        val card: @Composable () -> Unit = {
                            SessionCard(
                                session = session,
                                sizeBytes = row.sizeBytes,
                                isLive = isLive,
                                recording = viewModel.recording,
                                animatedVisibilityScope = animatedVisibilityScope,
                                onOpen = {
                                    keyboard?.hide()
                                    onOpenSession(session.id)
                                },
                                onShare = {
                                    shareTarget = session
                                    shareState.show()
                                },
                                onRename = {
                                    renameTarget = session
                                    renameText = session.name
                                },
                                onDelete = { viewModel.requestDelete(session) },
                            )
                        }
                        if (isLive) {
                            Box(Modifier.animateItem()) { card() }
                        } else {
                            MochiSwipeRow(
                                actions = listOf(
                                    MochiSwipeAction(
                                        label = deleteLabel,
                                        color = MaterialTheme.colorScheme.error,
                                        onClick = { viewModel.requestDelete(session) },
                                        contentColor = MaterialTheme.colorScheme.onError,
                                        removesRow = true,
                                        icon = { tint -> SleuthIcon(Icons.Default.Delete, contentDescription = null, tint = tint) },
                                    ),
                                ),
                                fullSwipe = true,
                                modifier = Modifier.animateItem(),
                            ) { card() }
                        }
                    }
                }
            }
        }
    }
        SleuthToastHost(toast)
    }

    SleuthNameDialog(
        visible = renameTarget != null,
        title = stringResource(R.string.session_rename),
        placeholder = stringResource(R.string.session_rename_hint),
        value = renameText,
        onValueChange = { renameText = it },
        onDismiss = { renameTarget = null },
        onConfirm = { name -> renameTarget?.let { viewModel.rename(it, name) } },
    )

    val shareFailedMsg = stringResource(R.string.share_failed)
    val saveFailedMsg = stringResource(R.string.save_failed)
    val onShareResult: (Result<Unit>) -> Unit = { result ->
        result.onFailure { scope.launch { toast.show(shareFailedMsg) } }
    }
    var exportSessionId by rememberSaveable { mutableStateOf<Long?>(null) }
    val saveZipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        val sessionId = exportSessionId ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            viewModel.saveToUri(sessionId, SessionExporter.Format.ZIP, uri) { result ->
                result.onFailure { scope.launch { toast.show(saveFailedMsg) } }
            }
        }
        exportSessionId = null
    }

    shareTarget?.let { session ->
        SessionShareSheet(
            state = shareState,
            title = session.name,
            lineCount = session.lineCount,
            onShareZip = { viewModel.share(session, SessionExporter.Format.ZIP, onShareResult) },
            onShareTxt = { viewModel.share(session, SessionExporter.Format.TXT, onShareResult) },
            onSaveTo = {
                exportSessionId = session.id
                saveZipLauncher.launch(sessionFileName(session.name))
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SessionCard(
    session: SessionEntity,
    sizeBytes: Long,
    isLive: Boolean,
    recording: StateFlow<RecordingState>,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sharedScope = LocalSharedTransitionScope.current
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val category = sessionCategory(session)
    val date = remember(context, session.startedAt) {
        DateUtils.formatDateTime(
            context,
            session.startedAt,
            DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
        )
    }
    val size = remember(context, sizeBytes) { Formatter.formatShortFileSize(context, sizeBytes) }
    val duration = session.endedAt?.let { end ->
        ((end - session.startedAt) / 1_000).coerceAtLeast(0).takeIf { it > 0 }
    }.takeIf { category == SessionCategory.CAPTURED && !isLive }
    val more = stringResource(R.string.more)
    var menuOpen by remember { mutableStateOf(false) }
    val shareActionLabel = stringResource(R.string.share_logs)
    val renameActionLabel = stringResource(R.string.session_rename)
    val deleteActionLabel = stringResource(R.string.delete)
    val sessionMenuLabels = buildList {
        add(shareActionLabel)
        add(renameActionLabel)
        if (!isLive) add(deleteActionLabel)
    }
    val sessionMenuItems = remember(sessionMenuLabels) {
        sessionMenuLabels.map { label -> MochiItem(label = label) }.toImmutableList()
    }
    val onMenuClick: (Int) -> Unit = { index ->
        when (sessionMenuLabels.getOrNull(index)) {
            shareActionLabel -> onShare()
            renameActionLabel -> onRename()
            else -> if (!isLive) onDelete()
        }
    }
    val narrow = isNarrowWindow()
    val metadata: @Composable () -> Unit = {
        FlowRow(
            modifier = Modifier.padding(top = 4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MochiListStatusChip(
                text = stringResource(if (isLive) R.string.session_recording_live else category.label),
                containerColor = if (isLive) colors.error.copy(alpha = 0.12f) else colors.primary.copy(alpha = 0.12f),
                contentColor = if (isLive) colors.error else colors.primary,
            )
            Text(
                date,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
    InstrumentCard(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth().then(
            if (sharedScope != null) {
                with(sharedScope) {
                    Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState("session-${session.id}"),
                        animatedVisibilityScope = animatedVisibilityScope,
                    )
                }
            } else {
                Modifier
            },
        ),
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!narrow) {
                    MochiListIconTile(
                        containerColor = if (isLive) colors.error.copy(alpha = 0.12f) else colors.primary.copy(alpha = 0.10f),
                        contentColor = if (isLive) colors.error else colors.primary,
                        size = 40.dp,
                        cornerRadius = 12.dp,
                    ) {
                        if (isLive) {
                            SleuthIcon(Icons.Default.FiberManualRecord, null, Modifier.size(16.dp), tint = colors.error)
                        } else {
                            SleuthGraphic(
                                if (category == SessionCategory.EXAMPLE) R.drawable.sleuth_report else R.drawable.sleuth_archive,
                                Modifier.size(26.dp),
                                tint = colors.primary,
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(session.name, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (!narrow) metadata()
                }
                SleuthIconMenu(
                    expanded = menuOpen,
                    onExpandedChange = { menuOpen = it },
                    items = sessionMenuItems,
                    onItemClick = onMenuClick,
                    modifier = Modifier.semantics { contentDescription = more },
                ) {
                    SleuthIcon(Icons.Default.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (narrow) metadata()
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isLive) {
                    LiveLineMetric(recording, session.lineCount)
                } else {
                    SessionMetric(Icons.Default.Notes, stringResource(R.string.lines_count, session.lineCount))
                }
                if (!isLive || sizeBytes > 0L) SessionMetric(Icons.Default.Storage, size)
                if (duration != null) {
                    val label = if (duration >= 60L) stringResource(R.string.duration_min_sec, duration / 60L, duration % 60L)
                    else stringResource(R.string.duration_sec, duration)
                    SessionMetric(Icons.Default.Timer, label)
                }
            }
        }
    }
}

@Composable
private fun LiveLineMetric(recording: StateFlow<RecordingState>, fallback: Long) {
    val state by recording.collectAsState()
    val lines = if (state.isRecording) state.lineCount else fallback
    SessionMetric(Icons.Default.Notes, stringResource(R.string.lines_count, lines))
}

@Composable
private fun SessionMetric(icon: ImageVector, value: String) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        SleuthIcon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = color)
        Text(value, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

private enum class SessionCategory(val label: Int) {
    ALL(R.string.sessions_category_all),
    CAPTURED(R.string.sessions_category_captured),
    IMPORTED(R.string.sessions_category_imported),
    EXAMPLE(R.string.sessions_category_example),
}

private fun sessionCategory(session: SessionEntity): SessionCategory = when {
    session.accessKind == EXAMPLE_SESSION_KIND -> SessionCategory.EXAMPLE
    session.imported -> SessionCategory.IMPORTED
    else -> SessionCategory.CAPTURED
}
