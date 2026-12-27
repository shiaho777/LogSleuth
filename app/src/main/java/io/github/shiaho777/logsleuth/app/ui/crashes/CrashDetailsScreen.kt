package io.github.shiaho777.logsleuth.app.ui.crashes

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.WrapText
import androidx.compose.material.icons.filled.ContentCopy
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
import io.github.shiaho777.logsleuth.app.ui.components.SearchBarTransition
import io.github.shiaho777.logsleuth.app.ui.components.SleuthIconButton
import io.github.shiaho777.logsleuth.app.ui.components.SleuthIconMenu
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToastHost
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToggleIconButton
import io.github.shiaho777.logsleuth.app.ui.components.sleuthScroll
import io.github.shiaho777.logsleuth.app.ui.stream.SearchTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBackButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBarIconButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthGraphic
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.list.MochiListIconTile
import ui.feice.mochi.shape.MochiRoundedRectangle

@Composable
fun CrashDetailsScreen(
    onBack: () -> Unit,
    viewModel: CrashDetailsViewModel = hiltViewModel(),
) {
    val ui by viewModel.ui.collectAsState()
    val crash = ui.crash
    val scope = rememberCoroutineScope()
    val toast = rememberMochiToastState()
    var menuOpen by remember { mutableStateOf(false) }
    val shareFailedMsg = stringResource(R.string.share_failed)
    val saveFailedMsg = stringResource(R.string.save_failed)
    val zipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.saveZip(uri).onFailure { toast.show(saveFailedMsg) }
            }
        }
    }
    val txtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.saveText(uri).onFailure { toast.show(saveFailedMsg) }
            }
        }
    }

    BackHandler(enabled = ui.searching) { viewModel.setSearching(false) }

    val ignoredMsg = stringResource(R.string.crash_ignored, crash?.packageName.orEmpty())
    val unignoredMsg = stringResource(R.string.crash_unignored, crash?.packageName.orEmpty())

    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            SearchBarTransition(ui.searching) { searching ->
                if (searching) {
                    var input by remember { mutableStateOf(ui.searchQuery) }
                    SearchTopBar(
                        query = input,
                        hits = ui.searchHits.size,
                        hitIndex = ui.searchHitIndex,
                        pending = input != ui.searchQuery,
                        caseSensitive = !ui.searchIgnoreCase,
                        onCaseSensitiveChange = null,
                        label = stringResource(R.string.crash_search_log),
                        onQueryChange = {
                            input = it
                            viewModel.setQuery(it)
                        },
                        onClose = { viewModel.setSearching(false) },
                        onPrev = { viewModel.nextSearchHit(-1) },
                        onNext = { viewModel.nextSearchHit(1) },
                    )
                } else {
                    InstrumentTopBar(
                        title = crash?.let { crashTypeLabel(it.type) } ?: stringResource(R.string.crash_details_title),
                        navigationIcon = { InstrumentBackButton(onClick = onBack) },
                        actions = {
                            if (crash != null) {
                                InstrumentBarIconButton(
                                    onClick = { viewModel.setSearching(true) },
                                    tooltip = stringResource(R.string.crash_search_log),
                                ) {
                                    SleuthIcon(Icons.Default.Search, stringResource(R.string.crash_search_log), tint = MaterialTheme.colorScheme.onSurface)
                                }
                                InstrumentBarIconButton(
                                    onClick = {
                                        viewModel.share { result ->
                                            result.onFailure { scope.launch { toast.show(shareFailedMsg) } }
                                        }
                                    },
                                    tooltip = stringResource(R.string.share_logs),
                                ) {
                                    SleuthIcon(Icons.Default.Share, stringResource(R.string.share_logs), tint = MaterialTheme.colorScheme.onSurface)
                                }
                                val menuActions = buildList {
                                    add(stringResource(R.string.crash_export_zip) to ({ zipLauncher.launch(viewModel.zipFileName()) }))
                                    add(stringResource(R.string.crash_export_text) to ({ txtLauncher.launch(viewModel.txtFileName()) }))
                                    if (!ui.isExample) {
                                        if (crash.remoteEndpoint == null && crash.packageName != null) {
                                            add(stringResource(R.string.crash_open_app) to ({ viewModel.openAppInfo() }))
                                        }
                                        add(stringResource(R.string.crash_open_channel) to ({ viewModel.openChannel() }))
                                        if (crash.packageName != null) {
                                            add(stringResource(if (ui.ignored) R.string.crash_unignore else R.string.crash_ignore) to ({
                                                val message = if (ui.ignored) unignoredMsg else ignoredMsg
                                                viewModel.toggleIgnore()
                                                scope.launch { toast.show(message) }
                                            }))
                                        }
                                        add(stringResource(R.string.delete) to ({ viewModel.delete(onBack) }))
                                    }
                                }
                                SleuthIconMenu(
                                    expanded = menuOpen,
                                    onExpandedChange = { menuOpen = it },
                                    items = menuActions.map { MochiItem(label = it.first, destructive = it.first == stringResource(R.string.delete)) }.toImmutableList(),
                                    onItemClick = { index -> menuActions.getOrNull(index)?.second?.invoke() },
                                ) {
                                    SleuthIcon(Icons.Default.MoreVert, stringResource(R.string.more), tint = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        },
                    )
                }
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
                Modifier.widthIn(max = 840.dp).fillMaxSize().sleuthScroll()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CrashIdentity(crash)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.crash_event_log),
                        modifier = Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    SleuthToggleIconButton(
                        checked = ui.wrap,
                        onCheckedChange = viewModel::setWrap,
                        tooltip = stringResource(R.string.crash_wrap),
                    ) {
                        SleuthIcon(Icons.AutoMirrored.Filled.WrapText, stringResource(R.string.crash_wrap))
                    }
                    SleuthIconButton(
                        onClick = viewModel::copyStack,
                        tonal = true,
                        tooltip = stringResource(R.string.copy),
                    ) {
                        SleuthIcon(Icons.Default.ContentCopy, stringResource(R.string.copy))
                    }
                }
                CrashLogText(
                    text = crash.snippet,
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
        SleuthToastHost(toast)
    }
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
                Image(icon, null, Modifier.size(44.dp).clip(MochiRoundedRectangle(12.dp)))
            } else {
                MochiListIconTile(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.primary,
                    size = 44.dp,
                    cornerRadius = 12.dp,
                ) {
                    SleuthGraphic(R.drawable.sleuth_crash, Modifier.size(28.dp))
                }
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
                        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_YEAR or DateUtils.FORMAT_ABBREV_MONTH,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CrashLogText(
    text: String,
    ranges: List<IntRange>,
    currentHit: CrashSearchHit?,
    wrap: Boolean,
    fontSize: TextUnit,
) {
    val requester = remember { BringIntoViewRequester() }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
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
            BasicText(
                text = highlighted(text, ranges, currentRange),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontFamily = FontFamily.Monospace,
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.45f,
                ),
                softWrap = wrap,
                overflow = TextOverflow.Visible,
                onTextLayout = { layout = it },
                modifier = Modifier
                    .then(if (wrap) Modifier.fillMaxWidth() else Modifier.horizontalScroll(hScroll, flingBehavior = MochiScrollDefaults.flingBehavior()))
                    .bringIntoViewRequester(requester),
            )
        }
    }
}

@Composable
private fun highlighted(
    text: String,
    ranges: List<IntRange>,
    current: IntRange?,
): androidx.compose.ui.text.AnnotatedString {
    val dim = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
    val focus = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    return remember(text, ranges, current, dim, focus) {
        val normalStyle = SpanStyle(background = dim)
        val currentStyle = SpanStyle(background = focus)
        buildAnnotatedString {
            append(text)
            for (range in ranges) {
                addStyle(if (range == current) currentStyle else normalStyle, range.first, range.last + 1)
            }
        }
    }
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
