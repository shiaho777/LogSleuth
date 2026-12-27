package io.github.shiaho777.logsleuth.app.ui.crashes

import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassTop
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.crashes.CrashGroup
import io.github.shiaho777.logsleuth.app.core.crashes.CrashSort
import io.github.shiaho777.logsleuth.app.core.logcat.LogLevel
import io.github.shiaho777.logsleuth.app.data.db.CrashEventEntity
import io.github.shiaho777.logsleuth.app.ui.components.EmptyState
import io.github.shiaho777.logsleuth.app.ui.components.LocalAppIconCache
import io.github.shiaho777.logsleuth.app.ui.components.SearchField
import io.github.shiaho777.logsleuth.app.ui.components.SleuthIconMenu
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToastHost
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToggleIconButton
import io.github.shiaho777.logsleuth.app.ui.components.levelColor
import io.github.shiaho777.logsleuth.app.ui.guide.tourTarget
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentCard
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import io.github.shiaho777.logsleuth.app.ui.theme.isNarrowWindow
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import ui.feice.mochi.basic.MochiBadge
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiContextMenu
import ui.feice.mochi.basic.MochiItem
import ui.feice.mochi.basic.Text
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.content.MochiMorphIcon
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.effect.scroll.mochiScrollIndicator
import ui.feice.mochi.list.MochiListIconTile
import ui.feice.mochi.list.MochiListStatusChip
import ui.feice.mochi.list.MochiSwipeAction
import ui.feice.mochi.list.MochiSwipeRow
import ui.feice.mochi.shape.MochiRoundedRectangle

@Composable
fun CrashesScreen(
    onBack: () -> Unit,
    onOpenPackage: (String?) -> Unit,
    viewModel: CrashesViewModel = hiltViewModel(),
) {
    val groups by viewModel.groups.collectAsState()
    val browser by viewModel.browserState.collectAsState()
    val pendingDelete by viewModel.pendingDelete.collectAsState()
    val listState = rememberLazyListState()
    val toast = rememberMochiToastState()
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.copied)
    var sortOpen by remember { mutableStateOf(false) }

    val deletedMessage = stringResource(R.string.crash_deleted_all)
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(pendingDelete) {
        val request = pendingDelete ?: return@LaunchedEffect
        val remaining = request.remainingMillis()
        if (remaining > 0) {
            toast.showUndo(deletedMessage, undoLabel, remaining) { viewModel.undoDelete(request) }
        }
    }

    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            InstrumentTopBar(
                title = stringResource(R.string.crashes_title),
                actions = {
                    val reverse = stringResource(R.string.crash_sort_reverse)
                    SleuthToggleIconButton(
                        checked = browser.reversed,
                        onCheckedChange = { viewModel.toggleReversed() },
                        tooltip = reverse,
                    ) {
                        val ascending = (browser.sort == CrashSort.NAME) != browser.reversed
                        MochiMorphIcon(
                            if (ascending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            modifier = Modifier.semantics { contentDescription = reverse },
                            tint = if (browser.reversed) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    val sortOptions = listOf(CrashSort.NEWEST, CrashSort.COUNT, CrashSort.NAME)
                    val sortLabels = listOf(
                        stringResource(R.string.crash_sort_newest),
                        stringResource(R.string.crash_sort_count),
                        stringResource(R.string.crash_sort_name),
                    )
                    SleuthIconMenu(
                        expanded = sortOpen,
                        onExpandedChange = { sortOpen = it },
                        items = sortLabels.map { MochiItem(label = it) }.toImmutableList(),
                        selectedIndex = sortOptions.indexOf(browser.sort),
                        onItemClick = { index -> viewModel.setSort(sortOptions[index]) },
                    ) {
                        SleuthIcon(
                            Icons.AutoMirrored.Filled.Sort,
                            contentDescription = stringResource(R.string.crash_sort),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
                .tourTarget("crashesContent").wrapContentSize(Alignment.TopCenter)
                .widthIn(max = 720.dp).fillMaxSize(),
        ) {
            SearchField(
                query = browser.query,
                onQueryChange = {
                    viewModel.setQuery(it)
                    listState.requestScrollToItem(0)
                },
                label = stringResource(R.string.crash_search),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (groups.isEmpty()) {
                val searching = browser.query.isNotBlank()
                EmptyState(
                    text = stringResource(if (searching) R.string.crashes_no_matches else R.string.crashes_empty),
                    graphic = if (searching) R.drawable.sleuth_search else R.drawable.sleuth_crash,
                    action = if (searching) {
                        { MochiButton(onClick = { viewModel.setQuery("") }, style = MochiButtonStyle.Text) { Text(stringResource(R.string.clear)) } }
                    } else {
                        null
                    },
                )
            } else {
                LazyColumn(
                    flingBehavior = MochiScrollDefaults.flingBehavior(),
                    state = listState,
                    modifier = Modifier.fillMaxSize().mochiScrollIndicator(listState, interactive = false),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(groups, key = { it.packageName ?: "" }) { group ->
                        val deleteLabel = stringResource(R.string.delete)
                        MochiSwipeRow(
                            actions = listOf(
                                MochiSwipeAction(
                                    label = deleteLabel,
                                    color = MaterialTheme.colorScheme.error,
                                    onClick = { viewModel.requestDeletePackage(group.packageName) },
                                    contentColor = MaterialTheme.colorScheme.onError,
                                    removesRow = true,
                                    icon = { tint -> SleuthIcon(Icons.Default.Delete, contentDescription = null, tint = tint) },
                                ),
                            ),
                            fullSwipe = true,
                            modifier = Modifier.animateItem(),
                        ) {
                            CrashGroupCard(
                                group = group,
                                onOpen = { onOpenPackage(group.packageName) },
                                onCopyPackage = group.packageName?.takeIf { it.isNotBlank() }?.let { pkg ->
                                    {
                                        clipboard.setText(AnnotatedString(pkg))
                                        scope.launch { toast.show(copiedMessage) }
                                    }
                                },
                                onDelete = { viewModel.requestDeletePackage(group.packageName) },
                            )
                        }
                    }
                }
            }
        }
    }
        SleuthToastHost(toast)
    }
}

@Composable
private fun CrashGroupCard(
    group: CrashGroup,
    onOpen: () -> Unit,
    onCopyPackage: (() -> Unit)?,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cache = LocalAppIconCache.current
    val icon = cache?.iconForPackage(group.packageName)
    val relativeTime = DateUtils.getRelativeTimeSpanString(
        group.latestTime,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS,
    ).toString()
    val copyLabel = stringResource(R.string.crash_copy_package)
    val deleteLabel = stringResource(R.string.delete)
    val menuItems = buildList {
        if (onCopyPackage != null) {
            add(
                MochiItem(
                    label = copyLabel,
                    icon = { tint -> SleuthIcon(Icons.Default.ContentCopy, null, Modifier.size(18.dp), tint = tint) },
                ),
            )
        }
        add(
            MochiItem(
                label = deleteLabel,
                destructive = true,
                icon = { tint -> SleuthIcon(Icons.Default.Delete, null, Modifier.size(18.dp), tint = tint) },
            ),
        )
    }
    MochiContextMenu(
        items = menuItems,
        onItemClick = { index ->
            when (menuItems.getOrNull(index)?.label) {
                copyLabel -> onCopyPackage?.invoke()
                deleteLabel -> onDelete()
            }
        },
        modifier = modifier.fillMaxWidth(),
        shape = MochiRoundedRectangle(26.dp),
        cornerRadius = 26.dp,
        previewCornerRadius = 28.dp,
    ) {
    InstrumentCard(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MochiListIconTile(
                containerColor = if (icon != null) Color.Transparent else MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.error,
                size = 40.dp,
                cornerRadius = 10.dp,
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp).clip(MochiRoundedRectangle(10.dp)),
                    )
                } else {
                    SleuthIcon(
                        Icons.Default.BugReport,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    group.label.ifBlank { stringResource(R.string.unknown_app) },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!group.packageName.isNullOrBlank() && group.packageName != group.label) {
                    Text(
                        group.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    relativeTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
            MochiBadge(
                text = stringResource(R.string.crash_group_count, group.count),
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
    }
}


/** Small colored chip naming the crash type; the card surface stays neutral
 *  so severity reads from the badge, not from a wall of tinted cards. */
@Composable
private fun CrashTypeBadge(label: String, tint: Color) {
    MochiListStatusChip(
        text = label,
        containerColor = tint.copy(alpha = 0.14f),
        contentColor = tint,
    )
}

@Composable
fun CrashCard(
    crash: CrashEventEntity,
    modifier: Modifier = Modifier,
    showAppName: Boolean = true,
    onOpen: () -> Unit,
) {
    val isAnr = crash.type == "ANR"
    val typeLabel = crashTypeLabel(crash.type)
    val severity = when (crash.type) {
        "NATIVE" -> levelColor(LogLevel.F)
        "ANR" -> levelColor(LogLevel.W)
        else -> levelColor(LogLevel.E)
    }
    val title = crash.appName?.takeIf { it.isNotBlank() }
        ?: crash.packageName
        ?: stringResource(R.string.unknown_app)

    InstrumentCard(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isNarrowWindow()) {
                MochiListIconTile(
                    containerColor = severity.copy(alpha = 0.14f),
                    contentColor = severity,
                    size = 40.dp,
                    cornerRadius = 12.dp,
                ) {
                    SleuthIcon(
                        if (isAnr) Icons.Default.HourglassTop else Icons.Default.BugReport,
                        contentDescription = null,
                        tint = severity,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    if (showAppName) title else crash.firstLine.ifBlank { typeLabel },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = if (showAppName) 1 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (showAppName && crash.firstLine.isNotBlank()) {
                    Text(
                        crash.firstLine,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                crash.remoteEndpoint?.let {
                    Text(
                        stringResource(R.string.log_source_remote, it),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
                FlowRow(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    CrashTypeBadge(typeLabel, severity)
                    Text(
                        if (showAppName) {
                            DateUtils.getRelativeTimeSpanString(
                                crash.time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS,
                            ).toString()
                        } else {
                            DateUtils.formatDateTime(
                                LocalContext.current, crash.time,
                                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_SHOW_YEAR or DateUtils.FORMAT_ABBREV_MONTH,
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
    }
}

@Composable
internal fun crashTypeLabel(type: String): String = when (type) {
    "NATIVE" -> stringResource(R.string.crash_type_native)
    "ANR" -> stringResource(R.string.crash_type_anr)
    else -> stringResource(R.string.crash_type_java)
}
