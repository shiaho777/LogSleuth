package io.github.shiaho777.logsleuth.app.ui.crashes

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.WrapText
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.crashes.CrashSearchHit
import io.github.shiaho777.logsleuth.app.core.crashes.CrashSearchSection
import io.github.shiaho777.logsleuth.app.data.db.CrashEventEntity
import io.github.shiaho777.logsleuth.app.ui.components.EmptyState
import io.github.shiaho777.logsleuth.app.ui.components.LocalAppIconCache
import io.github.shiaho777.logsleuth.app.ui.components.SearchInputBar
import io.github.shiaho777.logsleuth.app.ui.guide.LocalTour
import io.github.shiaho777.logsleuth.app.ui.guide.TourStep
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthGraphic
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrashDetailsScreen(
    onBack: () -> Unit,
    viewModel: CrashDetailsViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsState()
    val crash = ui.crash
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var menuOpen by remember { mutableStateOf(false) }
    val shareFailedMsg = stringResource(R.string.share_failed)
    val saveFailedMsg = stringResource(R.string.save_failed)
    val zipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.saveZip(uri).onFailure { snackbar.showSnackbar(saveFailedMsg) }
            }
        }
    }
    val txtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.saveText(uri).onFailure { snackbar.showSnackbar(saveFailedMsg) }
            }
        }
    }

    BackHandler(enabled = ui.searching) { viewModel.setSearching(false) }

    val ignoredMsg = stringResource(R.string.crash_ignored, crash?.packageName.orEmpty())
    val unignoredMsg = stringResource(R.string.crash_unignored, crash?.packageName.orEmpty())

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (ui.searching) {
                var input by remember { mutableStateOf(ui.searchQuery) }
                Column(Modifier.statusBarsPadding().padding(end = 12.dp)) {
                    SearchInputBar(
                        query = input,
                        label = stringResource(R.string.crash_search_log),
                        onQueryChange = {
                            input = it
                            viewModel.setQuery(it)
                        },
                        onClose = { viewModel.setSearching(false) },
                        onSubmit = { viewModel.nextSearchHit(1) },
                    )
                    if (input.isNotEmpty()) {
                        val current = input == ui.searchQuery
                        val canNavigate = current && ui.searchHits.isNotEmpty()
                        Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                when {
                                    !current -> stringResource(R.string.search_pending)
                                    ui.searchHits.isEmpty() -> stringResource(R.string.search_no_hits)
                                    else -> stringResource(R.string.search_position, ui.searchHitIndex + 1, ui.searchHits.size)
                                },
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            IconButton(onClick = { viewModel.nextSearchHit(-1) }, enabled = canNavigate) {
                                Icon(Icons.Default.KeyboardArrowUp, stringResource(R.string.search_prev))
                            }
                            IconButton(onClick = { viewModel.nextSearchHit(1) }, enabled = canNavigate) {
                                Icon(Icons.Default.KeyboardArrowDown, stringResource(R.string.search_next))
                            }
                        }
                    }
                }
            } else {
                InstrumentTopBar(
                    title = {
                        Text(
                            crash?.let { crashTypeLabel(it.type) } ?: stringResource(R.string.crash_details_title),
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
                        if (crash != null) {
                            IconButton(onClick = { viewModel.setSearching(true) }) {
                                Icon(Icons.Default.Search, stringResource(R.string.crash_search_log))
                            }
                            IconButton(onClick = {
                                viewModel.share { result ->
                                    result.onFailure { scope.launch { snackbar.showSnackbar(shareFailedMsg) } }
                                }
                            }) {
                                Icon(Icons.Default.Share, stringResource(R.string.share_logs))
                            }
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(Icons.Default.MoreVert, stringResource(R.string.more))
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    CrashMenuAction(R.string.crash_export_zip, { menuOpen = false }) {
                                        zipLauncher.launch(viewModel.zipFileName())
                                    }
                                    CrashMenuAction(R.string.crash_export_text, { menuOpen = false }) {
                                        txtLauncher.launch(viewModel.txtFileName())
                                    }
                                    if (!ui.isExample) {
                                        HorizontalDivider()
                                        if (crash.remoteEndpoint == null && crash.packageName != null) {
                                            CrashMenuAction(R.string.crash_open_app, { menuOpen = false }, viewModel::openAppInfo)
                                        }
                                        CrashMenuAction(R.string.crash_open_channel, { menuOpen = false }, viewModel::openChannel)
                                        if (crash.packageName != null) {
                                            CrashMenuAction(
                                                if (ui.ignored) R.string.crash_unignore else R.string.crash_ignore,
                                                { menuOpen = false },
                                            ) {
                                                val message = if (ui.ignored) unignoredMsg else ignoredMsg
                                                viewModel.toggleIgnore()
                                                scope.launch { snackbar.showSnackbar(message) }
                                            }
                                        }
                                        HorizontalDivider()
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) },
                                            onClick = {
                                                menuOpen = false
                                                viewModel.delete(onBack)
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    },
                )
            }
        },
    ) { padding ->
        if (crash == null) {
            EmptyState(
                text = stringResource(R.string.crashes_empty),
                graphic = R.drawable.sleuth_crash,
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }
        val currentHit = ui.searchHits.getOrNull(ui.searchHitIndex)
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 840.dp).fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CrashIdentity(crash)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.crash_event_log),
                        modifier = Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    IconToggleButton(checked = ui.wrap, onCheckedChange = viewModel::setWrap) {
                        Icon(Icons.AutoMirrored.Filled.WrapText, stringResource(R.string.crash_wrap))
                    }
                    IconButton(onClick = viewModel::copyStack) {
                        Icon(Icons.Default.ContentCopy, stringResource(R.string.copy))
                    }
                }
                CrashLogText(
                    text = crash.snippet,
                    locateFrame = LocalTour.current?.step == TourStep.RESULT,
                    ranges = ui.searchRanges,
                    currentHit = currentHit?.takeIf { it.section == CrashSearchSection.SNIPPET },
                    wrap = ui.wrap,
                    fontSize = 12.sp * ui.textScale,
                )
                if (!ui.contextText.isNullOrBlank()) {
                    Text(
                        stringResource(R.string.crash_context_heading),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 10.dp).semantics { heading() },
                    )
                    CrashLogText(
                        text = ui.contextText.orEmpty(),
                        ranges = ui.contextSearchRanges,
                        currentHit = currentHit?.takeIf { it.section == CrashSearchSection.CONTEXT },
                        wrap = ui.wrap,
                        fontSize = 11.sp * ui.textScale,
                    )
                }
            }
        }
    }
}

@Composable
private fun CrashMenuAction(@StringRes label: Int, dismiss: () -> Unit, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(label)) },
        onClick = {
            dismiss()
            onClick()
        },
    )
}

@Composable
private fun CrashIdentity(crash: CrashEventEntity) {
    val title = crash.appName?.takeIf { it.isNotBlank() } ?: crash.packageName ?: stringResource(R.string.unknown_app)
    val icon = if (crash.remoteEndpoint == null) LocalAppIconCache.current?.iconForPackage(crash.packageName) else null
    InstrumentPanel(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Image(icon, null, Modifier.size(44.dp).clip(MaterialTheme.shapes.medium))
            } else {
                SleuthGraphic(R.drawable.sleuth_crash, Modifier.size(44.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                crash.packageName?.takeUnless { it == title }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
                crashVersionLine(crash)?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                crash.remoteEndpoint?.let {
                    Text(stringResource(R.string.log_source_remote, it), style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    DateUtils.formatDateTime(
                        LocalContext.current, crash.time,
                        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_YEAR,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private val frameLocation = Regex("""\(([\w.$-]+\.(?:kt|java):\d+)\)""")

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CrashLogText(
    text: String,
    ranges: List<IntRange>,
    currentHit: CrashSearchHit?,
    wrap: Boolean,
    fontSize: TextUnit,
    locateFrame: Boolean = false,
) {
    val requester = remember { BringIntoViewRequester() }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val frame = remember(locateFrame, text, layout) {
        val result = layout
        if (!locateFrame || result == null || result.layoutInput.text.text != text) null else {
            frameLocation.find(text)?.groups?.get(1)?.range?.let { range ->
                result.getPathForRange(range.first, range.last + 1).getBounds()
            }
        }
    }
    LaunchedEffect(frame) { if (frame != null) requester.bringIntoView(frame) }
    val currentRange = currentHit?.range
    LaunchedEffect(currentRange, layout, text) {
        val range = currentRange ?: return@LaunchedEffect
        val result = layout ?: return@LaunchedEffect
        val last = (result.layoutInput.text.length - 1).coerceAtLeast(0)
        if (last == 0 && text.isEmpty()) return@LaunchedEffect
        val start = range.first.coerceIn(0, last)
        requester.bringIntoView(result.getBoundingBox(start))
    }
    val hScroll = rememberScrollState()
    InstrumentPanel(Modifier.fillMaxWidth()) {
        SelectionContainer(Modifier.fillMaxWidth().padding(12.dp)) {
            Text(
                text = highlighted(text, ranges, currentRange),
                fontFamily = FontFamily.Monospace,
                fontSize = fontSize,
                softWrap = wrap,
                overflow = TextOverflow.Visible,
                onTextLayout = { layout = it },
                modifier = Modifier
                    .then(if (wrap) Modifier.fillMaxWidth() else Modifier.horizontalScroll(hScroll))
                    .bringIntoViewRequester(requester)
                    .then(if (locateFrame) Modifier.tourTarget(TourStep.RESULT, frame) else Modifier),
            )
        }
    }
}

@Composable
private fun highlighted(
    text: String,
    ranges: List<IntRange>,
    current: IntRange?,
) = buildAnnotatedString {
    if (ranges.isEmpty()) {
        append(text)
        return@buildAnnotatedString
    }
    val dim = SpanStyle(background = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
    val focus = SpanStyle(background = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    var cursor = 0
    for (range in ranges.sortedBy { it.first }) {
        if (range.first > cursor) append(text.substring(cursor, range.first))
        val end = (range.last + 1).coerceAtMost(text.length)
        if (range.first < end) {
            val style = if (current != null && range.first == current.first) focus else dim
            withStyle(style) { append(text.substring(range.first, end)) }
        }
        cursor = end
    }
    if (cursor < text.length) append(text.substring(cursor))
}

@Composable
private fun crashVersionLine(crash: CrashEventEntity): String? {
    val name = crash.versionName?.takeIf { it.isNotBlank() }
    val code = crash.versionCode
    return when {
        name != null && code != null -> stringResource(R.string.crash_version, name, code)
        name != null -> stringResource(R.string.crash_version_name, name)
        code != null -> code.toString()
        else -> null
    }
}
