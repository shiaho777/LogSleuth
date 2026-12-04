package io.github.shiaho777.logsleuth.app.ui.sessiondetail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.components.SpringAlertDialog
import io.github.shiaho777.logsleuth.app.ui.components.SpringBottomSheet
import io.github.shiaho777.logsleuth.app.ui.components.SpringPagerTabs
import io.github.shiaho777.logsleuth.app.core.export.SessionExporter
import io.github.shiaho777.logsleuth.app.ui.components.EmptyFilterActions
import io.github.shiaho777.logsleuth.app.ui.components.EmptyState
import io.github.shiaho777.logsleuth.app.core.filter.LogFilter
import io.github.shiaho777.logsleuth.app.ui.guide.LocalTour
import io.github.shiaho777.logsleuth.app.ui.guide.TourStep
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget
import io.github.shiaho777.logsleuth.app.ui.navigation.LocalSharedTransitionScope
import kotlinx.coroutines.launch
import io.github.shiaho777.logsleuth.app.ui.components.FilterBar
import io.github.shiaho777.logsleuth.app.ui.components.LogEntryDetail
import io.github.shiaho777.logsleuth.app.ui.components.LogRow
import io.github.shiaho777.logsleuth.app.core.logcat.LogcatEntry
import io.github.shiaho777.logsleuth.app.data.db.EXAMPLE_SESSION_KIND
import io.github.shiaho777.logsleuth.app.ui.stream.CaptureNotice
import io.github.shiaho777.logsleuth.app.ui.stream.SearchTopBar
import io.github.shiaho777.logsleuth.app.ui.crashes.CrashCard
import java.text.DateFormat
import java.util.Date
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailScreen(
    sessionId: Long,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onBack: () -> Unit,
    onOpenFilters: () -> Unit = {},
    onOpenCrash: (Long) -> Unit = {},
    viewModel: SessionDetailViewModel = hiltViewModel(),
) {
    val tour = LocalTour.current
    val sharedScope = LocalSharedTransitionScope.current
    val ui by viewModel.ui.collectAsState()
    val listState = rememberLazyListState()
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var showShare by remember { mutableStateOf(false) }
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

    LaunchedEffect(tour?.step, pagerState.settledPage, ui.session, ui.loading, ui.bookmarks.size, ui.crashes.size) {
        if (ui.session?.accessKind != EXAMPLE_SESSION_KIND || ui.loading) return@LaunchedEffect
        when (pagerState.settledPage) {
            2 -> {
                tour?.complete(TourStep.BOOKMARKS)
                if (ui.bookmarks.isEmpty()) tour?.complete(TourStep.JUMP)
            }
            1 -> {
                tour?.complete(TourStep.CRASHES)
                if (ui.crashes.isEmpty()) {
                    tour?.complete(TourStep.OPEN_CRASH)
                    tour?.explain(TourStep.RESULT, R.string.crashes_empty)
                }
            }
        }
    }

    LaunchedEffect(selectedHit, pagerState.currentPage) {
        if (selectedHit != null && pagerState.currentPage == 0) {
            val index = ui.entries.binarySearchBy(selectedHit) { it.seq }
            if (index >= 0) listState.requestScrollToItem(index)
        }
    }

    Scaffold(
        topBar = {
            if (ui.searching) {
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
                    title = {
                        Text(
                            ui.session?.name ?: stringResource(R.string.sessions_title),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.navigate_back))
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            bookmarkedLine = null
                            viewModel.setSearching(true)
                            scope.launch { pagerState.animateScrollToPage(0, animationSpec = SleuthMotion.spatial()) }
                        }) {
                            Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_hint))
                        }
                        IconButton(onClick = {
                            renameText = ui.session?.name.orEmpty()
                            showRename = true
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.session_rename))
                        }
                        IconButton(onClick = { showShare = true }) {
                            Icon(Icons.Default.Share, contentDescription = stringResource(R.string.share_logs))
                        }
                    },
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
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
                tabModifier = { index ->
                    when (index) {
                        1 -> Modifier.tourTarget(TourStep.CRASHES)
                        2 -> Modifier.tourTarget(TourStep.BOOKMARKS)
                        else -> Modifier
                    }
                },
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
                            onManageFilters = onOpenFilters,
                        )
                        InstrumentPanel(
                            Modifier.fillMaxSize().padding(start = 12.dp, top = 3.dp, end = 12.dp, bottom = 8.dp),
                        ) {
                            when {
                                ui.loading -> EmptyState(stringResource(R.string.empty_logs_waiting))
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
                                else -> LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                                    items(
                                        count = ui.entries.size,
                                        key = { index -> ui.entries[index].seq },
                                        contentType = { "log" },
                                    ) { index ->
                                        LogRow(
                                            entry = ui.entries[index].entry,
                                            onOpenDetail = { detailEntry = it },
                                            snackbar = snackbar,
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
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(ui.crashes.size, key = { ui.crashes[it].id }) { i ->
                                CrashCard(
                                    ui.crashes[i],
                                    onOpen = {
                                        tour?.complete(TourStep.OPEN_CRASH)
                                        onOpenCrash(ui.crashes[i].id)
                                    },
                                    modifier = if (i == 0) Modifier.animateItem().tourTarget(TourStep.OPEN_CRASH) else Modifier.animateItem(),
                                )
                            }
                        }
                    }

                    else -> if (ui.bookmarks.isEmpty()) {
                        EmptyState(stringResource(R.string.bookmarks_empty), graphic = R.drawable.sleuth_archive)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(ui.bookmarks.size, key = { ui.bookmarks[it].id }) { index ->
                                val bookmark = ui.bookmarks[index]
                                val time = DateFormat.getTimeInstance(DateFormat.MEDIUM).format(Date(bookmark.time))
                                InstrumentPanel(Modifier.fillMaxWidth().animateItem()) {
                                    ListItem(
                                        headlineContent = { Text(bookmark.note.ifBlank { time }) },
                                        supportingContent = if (bookmark.note.isNotBlank()) {
                                            { Text(time) }
                                        } else {
                                            null
                                        },
                                        leadingContent = {
                                            Icon(Icons.Default.Bookmark, null, tint = MaterialTheme.colorScheme.primary)
                                        },
                                        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                                        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                        modifier = (if (index == 0) Modifier.tourTarget(TourStep.JUMP) else Modifier).clickable(onClickLabel = jumpLabel) {
                                            scope.launch {
                                                val seq = viewModel.bookmarkLine(bookmark)
                                                val entries = viewModel.ui.value.entries
                                                val line = seq?.let { entries.binarySearchBy(it) { row -> row.seq } } ?: -1
                                                if (line < 0) {
                                                    if (tour?.step == TourStep.JUMP) {
                                                        tour.complete(TourStep.JUMP)
                                                        tour.explain(TourStep.CRASHES, R.string.tour_bookmark_hidden)
                                                    } else snackbar.showSnackbar(noBookmarkLog)
                                                } else {
                                                    viewModel.setSearching(false)
                                                    bookmarkedLine = seq
                                                    listState.requestScrollToItem(line)
                                                    pagerState.animateScrollToPage(0, animationSpec = SleuthMotion.spatial())
                                                    tour?.complete(TourStep.JUMP)
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRename) {
        SpringAlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text(stringResource(R.string.session_rename)) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.session_rename_hint)) },
                )
            },
            confirmButton = { close ->
                Button(
                    enabled = renameText.isNotBlank(),
                    onClick = {
                        val name = renameText
                        close {
                            viewModel.rename(name)
                            showRename = false
                        }
                    },
                ) { Text(stringResource(R.string.session_rename)) }
            },
            dismissButton = { close ->
                TextButton(onClick = { close { showRename = false } }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    val shareFailedMsg = stringResource(R.string.share_failed)
    val saveFailedMsg = stringResource(R.string.save_failed)
    detailEntry?.let { entry ->
        LogEntryDetail(entry = entry, onDismiss = { detailEntry = null })
    }

    val onShareResult: (Result<Unit>) -> Unit = { result ->
        result.onFailure { scope.launch { snackbar.showSnackbar(shareFailedMsg) } }
    }
    val saveZipLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            viewModel.saveToUri(SessionExporter.Format.ZIP, uri) { result ->
                result.onFailure { scope.launch { snackbar.showSnackbar(saveFailedMsg) } }
            }
        }
    }

    if (showShare) {
        SpringBottomSheet(onDismissRequest = { showShare = false }) { close ->
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(R.string.share_logs), style = MaterialTheme.typography.titleLarge)
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        close {
                            showShare = false
                            viewModel.share(SessionExporter.Format.ZIP, onShareResult)
                        }
                    },
                ) {
                    Icon(Icons.Outlined.FolderZip, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.report_share_zip))
                }
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        close {
                            showShare = false
                            viewModel.share(SessionExporter.Format.TXT, onShareResult)
                        }
                    },
                ) {
                    Icon(Icons.Outlined.Description, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.report_share_txt))
                }
                TextButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val filename = "${ui.session?.name ?: "session"}.zip"
                        close {
                            showShare = false
                            saveZipLauncher.launch(filename)
                        }
                    },
                ) {
                    Icon(Icons.Outlined.SaveAlt, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.save_to))
                }
            }
        }
    }
}
