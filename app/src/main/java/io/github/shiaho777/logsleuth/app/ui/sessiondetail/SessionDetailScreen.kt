package io.github.shiaho777.logsleuth.app.ui.sessiondetail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.export.SessionExporter
import io.github.shiaho777.logsleuth.app.core.export.sessionFileName
import io.github.shiaho777.logsleuth.app.core.filter.LogFilter
import io.github.shiaho777.logsleuth.app.core.logcat.LogcatEntry
import io.github.shiaho777.logsleuth.app.data.db.EXAMPLE_SESSION_KIND
import io.github.shiaho777.logsleuth.app.ui.components.EmptyFilterActions
import io.github.shiaho777.logsleuth.app.ui.components.EmptyState
import io.github.shiaho777.logsleuth.app.ui.components.FilterBar
import io.github.shiaho777.logsleuth.app.ui.components.LogEntryDetail
import io.github.shiaho777.logsleuth.app.ui.components.LogRow
import io.github.shiaho777.logsleuth.app.ui.components.SearchBarTransition
import io.github.shiaho777.logsleuth.app.ui.components.SessionShareSheet
import io.github.shiaho777.logsleuth.app.ui.components.SleuthIconMenu
import io.github.shiaho777.logsleuth.app.ui.components.SleuthNameDialog
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToastHost
import io.github.shiaho777.logsleuth.app.ui.components.SpringPagerTabs
import io.github.shiaho777.logsleuth.app.ui.crashes.CrashCard
import io.github.shiaho777.logsleuth.app.ui.navigation.LocalSharedTransitionScope
import io.github.shiaho777.logsleuth.app.ui.stream.CaptureNotice
import io.github.shiaho777.logsleuth.app.ui.stream.SearchTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBackButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBarIconButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion
import io.github.shiaho777.logsleuth.app.ui.theme.isNarrowWindow
import java.text.DateFormat
import java.util.Date
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.MochiMorphIndicator
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.basic.rememberSaveableMochiSheetState
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.effect.scroll.mochiScrollIndicator
import ui.feice.mochi.list.MochiListRow

@Composable
fun SessionDetailScreen(
    sessionId: Long,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBack: () -> Unit,
    onOpenFilters: () -> Unit = {},
    onOpenCrash: (Long) -> Unit = {},
    viewModel: SessionDetailViewModel = hiltViewModel(),
) {
    val sharedScope = LocalSharedTransitionScope.current
    val ui by viewModel.ui.collectAsState()
    val listState = rememberLazyListState()
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val toast = rememberMochiToastState()
    val shareState = rememberSaveableMochiSheetState()
    var detailEntry by remember { mutableStateOf<LogcatEntry?>(null) }
    var showRename by remember { mutableStateOf(false) }
    var renameText by remember(ui.session?.name) { mutableStateOf(ui.session?.name.orEmpty()) }

    val selectedHit = ui.searchHits.getOrNull(ui.searchHitIndex)
    var bookmarkedLine by remember { mutableStateOf<Long?>(null) }
    val keyboard = LocalSoftwareKeyboardController.current
    val jumpLabel = stringResource(R.string.bookmark_jump)
    val noBookmarkLog = stringResource(R.string.bookmark_unavailable)
    BackHandler(enabled = ui.searching) { viewModel.setSearching(false) }

    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != 0 && viewModel.ui.value.searching) {
            keyboard?.hide()
            viewModel.setSearching(false)
        }
    }

    LaunchedEffect(selectedHit, pagerState.currentPage) {
        if (selectedHit != null && pagerState.currentPage == 0) {
            val index = ui.entries.binarySearchBy(selectedHit) { it.seq }
            if (index >= 0) listState.requestScrollToItem(index)
        }
    }

    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            SearchBarTransition(ui.searching) { searching ->
                if (searching) {
                    SearchTopBar(
                        query = ui.searchQuery,
                        hits = ui.searchHits.size,
                        hitIndex = ui.searchHitIndex,
                        pending = ui.searchPending,
                        caseSensitive = ui.searchCaseSensitive,
                        onQueryChange = viewModel::setSearchQuery,
                        onCaseSensitiveChange = viewModel::setSearchCaseSensitive,
                        onPrev = { viewModel.nextSearchHit(-1) },
                        onNext = { viewModel.nextSearchHit(1) },
                        onClose = { viewModel.setSearching(false) },
                    )
                } else {
                    InstrumentTopBar(
                        title = ui.session?.name ?: stringResource(R.string.sessions_title),
                        navigationIcon = { InstrumentBackButton(onClick = onBack) },
                        actions = {
                            InstrumentBarIconButton(
                                onClick = {
                                    bookmarkedLine = null
                                    viewModel.setSearching(true)
                                    scope.launch { pagerState.animateScrollToPage(0, animationSpec = SleuthMotion.spatial()) }
                                },
                                tooltip = stringResource(R.string.search_hint),
                            ) {
                                SleuthIcon(Icons.Default.Search, contentDescription = stringResource(R.string.search_hint), tint = MaterialTheme.colorScheme.onSurface)
                            }
                            val renameLabel = stringResource(R.string.session_rename)
                            val shareLabel = stringResource(R.string.share_logs)
                            val rename = {
                                renameText = ui.session?.name.orEmpty()
                                showRename = true
                            }
                            val share: () -> Unit = { if (ui.session != null) shareState.show() }
                            if (isNarrowWindow()) {
                                var open by remember { mutableStateOf(false) }
                                SleuthIconMenu(
                                    expanded = open,
                                    onExpandedChange = { open = it },
                                    items = persistentListOf(MochiItem(label = renameLabel), MochiItem(label = shareLabel)),
                                    onItemClick = { if (it == 0) rename() else share() },
                                ) {
                                    SleuthIcon(Icons.Default.MoreVert, stringResource(R.string.more))
                                }
                            } else {
                                InstrumentBarIconButton(onClick = rename, tooltip = renameLabel) {
                                    SleuthIcon(Icons.Default.Edit, renameLabel)
                                }
                                InstrumentBarIconButton(onClick = share, tooltip = shareLabel) {
                                    SleuthIcon(Icons.Default.Share, shareLabel)
                                }
                            }
                        },
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .then(
                    if (sharedScope != null) {
                        with(sharedScope) {
                            Modifier.sharedBounds(
                                sharedContentState = rememberSharedContentState("session-$sessionId"),
                                animatedVisibilityScope = animatedVisibilityScope,
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            if (ui.session?.accessKind == EXAMPLE_SESSION_KIND) {
                CaptureNotice(stringResource(R.string.example_report_notice))
            }
            ui.remoteEndpoint?.let { endpoint ->
                CaptureNotice(
                    if (endpoint.isBlank()) stringResource(R.string.log_source_remote_unknown)
                    else stringResource(R.string.log_source_remote, endpoint),
                )
            }
            if (ui.missedEntries > 0) CaptureNotice(stringResource(R.string.recording_gap_count, ui.missedEntries))
            if (ui.sourceChanged) CaptureNotice(stringResource(R.string.recording_source_changed))
            SpringPagerTabs(
                pager = pagerState,
                labels = listOf(
                    stringResource(R.string.tab_logs, ui.entries.size),
                    stringResource(R.string.tab_crashes, ui.crashes.size),
                    stringResource(R.string.tab_bookmarks, ui.bookmarks.size),
                ),
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                flingBehavior = PagerDefaults.flingBehavior(pagerState, snapAnimationSpec = SleuthMotion.spatial()),
            ) { page ->
                when (page) {
                    0 -> Column {
                        FilterBar(
                            filter = ui.filter,
                            regexInvalid = ui.regexInvalid,
                            apps = ui.apps,
                            presets = ui.presets,
                            onFilterChange = viewModel::setFilter,
                            onSavePreset = viewModel::savePreset,
                            onApplyPreset = viewModel::applyPreset,
                            onDisableRule = { viewModel.setRuleEnabled(it, false) },
                            handleBack = !ui.searching && pagerState.currentPage == 0,
                            onManageFilters = onOpenFilters,
                        )
                        InstrumentPanel(
                            Modifier.fillMaxSize().padding(start = 12.dp, top = 3.dp, end = 12.dp, bottom = 8.dp),
                        ) {
                            when {
                                ui.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    MochiMorphIndicator(size = 44.dp)
                                }
                                ui.missingFile -> EmptyState(stringResource(R.string.session_file_missing))
                                ui.entries.isEmpty() -> EmptyState(
                                    text = stringResource(
                                        if (ui.filteredOut) R.string.empty_logs_filtered
                                        else R.string.empty_logs,
                                    ),
                                    action = if (ui.filteredOut && (ui.filter.hasConstraint || ui.presets.any { it.enabled })) {
                                        {
                                            EmptyFilterActions(
                                                hasCurrentFilter = ui.filter.hasConstraint,
                                                hasEnabledRules = ui.presets.any { it.enabled },
                                                onResetFilter = { viewModel.setFilter(LogFilter.DEFAULT) },
                                                onDisableRules = viewModel::disableEnabledRules,
                                            )
                                        }
                                    } else null,
                                )
                                else -> LazyColumn(
                                    flingBehavior = MochiScrollDefaults.flingBehavior(),
                                    state = listState,
                                    modifier = Modifier.fillMaxSize().mochiScrollIndicator(listState),
                                    contentPadding = PaddingValues(vertical = 6.dp, horizontal = 4.dp),
                                ) {
                                    items(
                                        count = ui.entries.size,
                                        key = { index -> ui.entries[index].seq },
                                        contentType = { "log" },
                                    ) { index ->
                                        LogRow(
                                            entry = ui.entries[index].entry,
                                            onOpenDetail = { detailEntry = it },
                                            toast = toast,
                                            highlight = ui.searchQuery.takeIf { it.isNotBlank() },
                                            isCurrentHit = ui.entries[index].seq == (selectedHit ?: bookmarkedLine),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> if (ui.crashes.isEmpty()) {
                        EmptyState(stringResource(R.string.crashes_empty), graphic = R.drawable.sleuth_crash)
                    } else {
                        val pageList = rememberLazyListState()
                        LazyColumn(
                            flingBehavior = MochiScrollDefaults.flingBehavior(),
                            state = pageList,
                            modifier = Modifier.fillMaxSize().mochiScrollIndicator(pageList),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(ui.crashes.size, key = { ui.crashes[it].id }) { i ->
                                CrashCard(
                                    ui.crashes[i],
                                    onOpen = { onOpenCrash(ui.crashes[i].id) },
                                    modifier = Modifier.animateItem(),
                                )
                            }
                        }
                    }

                    else -> if (ui.bookmarks.isEmpty()) {
                        EmptyState(stringResource(R.string.bookmarks_empty), graphic = R.drawable.sleuth_archive)
                    } else {
                        val pageList = rememberLazyListState()
                        LazyColumn(
                            flingBehavior = MochiScrollDefaults.flingBehavior(),
                            state = pageList,
                            modifier = Modifier.fillMaxSize().mochiScrollIndicator(pageList),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(ui.bookmarks.size, key = { ui.bookmarks[it].id }) { index ->
                                val bookmark = ui.bookmarks[index]
                                val time = DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(bookmark.time))
                                InstrumentPanel(Modifier.fillMaxWidth().animateItem()) {
                                    MochiListRow(
                                        title = bookmark.note.ifBlank { time },
                                        subtitle = if (bookmark.note.isNotBlank()) time else null,
                                        onClick = {
                                            scope.launch {
                                                val seq = viewModel.bookmarkLine(bookmark)
                                                val entries = viewModel.ui.value.entries
                                                val line = seq?.let { entries.binarySearchBy(it) { row -> row.seq } } ?: -1
                                                if (line < 0) {
                                                    toast.show(noBookmarkLog)
                                                } else {
                                                    viewModel.setSearching(false)
                                                    bookmarkedLine = seq
                                                    listState.requestScrollToItem(line)
                                                    pagerState.animateScrollToPage(0, animationSpec = SleuthMotion.spatial())
                                                }
                                            }
                                        },
                                        leading = {
                                            SleuthIcon(Icons.Default.Bookmark, null, tint = MaterialTheme.colorScheme.primary)
                                        },
                                        chevron = true,
                                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = jumpLabel },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
        SleuthToastHost(toast)
    }

    SleuthNameDialog(
        visible = showRename,
        title = stringResource(R.string.session_rename),
        placeholder = stringResource(R.string.session_rename_hint),
        value = renameText,
        onValueChange = { renameText = it },
        onDismiss = { showRename = false },
        onConfirm = viewModel::rename,
    )

    val shareFailedMsg = stringResource(R.string.share_failed)
    val saveFailedMsg = stringResource(R.string.save_failed)
    detailEntry?.let { entry ->
        LogEntryDetail(entry = entry, onDismiss = { detailEntry = null })
    }

    val onShareResult: (Result<Unit>) -> Unit = { result ->
        result.onFailure { scope.launch { toast.show(shareFailedMsg) } }
    }
    val saveZipLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            viewModel.saveToUri(SessionExporter.Format.ZIP, uri) { result ->
                result.onFailure { scope.launch { toast.show(saveFailedMsg) } }
            }
        }
    }

    ui.session?.let { session ->
        SessionShareSheet(
            state = shareState,
            title = session.name,
            lineCount = session.lineCount,
            onShareZip = { viewModel.share(SessionExporter.Format.ZIP, onShareResult) },
            onShareTxt = { viewModel.share(SessionExporter.Format.TXT, onShareResult) },
            onSaveTo = {
                val filename = sessionFileName(session.name)
                saveZipLauncher.launch(filename)
            },
        )
    }
}
