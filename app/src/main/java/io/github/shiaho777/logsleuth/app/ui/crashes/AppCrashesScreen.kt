package io.github.shiaho777.logsleuth.app.ui.crashes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.components.EmptyState
import io.github.shiaho777.logsleuth.app.ui.components.SleuthToastHost
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBackButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentBarIconButton
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthIcon
import ui.feice.mochi.basic.rememberMochiToastState
import ui.feice.mochi.effect.overscroll.MochiScrollDefaults
import ui.feice.mochi.effect.scroll.mochiScrollIndicator
import ui.feice.mochi.list.MochiSwipeAction
import ui.feice.mochi.list.MochiSwipeRow

@Composable
fun AppCrashesScreen(
    onBack: () -> Unit,
    onOpenCrash: (Long) -> Unit,
    viewModel: AppCrashesViewModel = hiltViewModel(),
) {
    val crashes by viewModel.crashes.collectAsState()
    val pendingDelete by viewModel.pendingDelete.collectAsState()
    val listState = rememberLazyListState()
    val toast = rememberMochiToastState()
    var highlighted by rememberSaveable(viewModel.highlightEventId) { mutableStateOf(false) }
    LaunchedEffect(crashes, viewModel.highlightEventId) {
        if (highlighted || viewModel.highlightEventId < 0) return@LaunchedEffect
        val index = crashes.indexOfFirst { it.id == viewModel.highlightEventId }
        if (index >= 0) {
            listState.scrollToItem(index)
            highlighted = true
        }
    }
    val title = crashes.firstOrNull()?.appName?.takeIf { it.isNotBlank() }
        ?: viewModel.packageName
        ?: stringResource(R.string.unknown_app)

    val deletedOne = stringResource(R.string.crash_deleted)
    val deletedAll = stringResource(R.string.crash_deleted_all)
    val undoLabel = stringResource(R.string.undo)

    LaunchedEffect(pendingDelete) {
        val request = pendingDelete ?: return@LaunchedEffect
        val remaining = request.remainingMillis()
        if (remaining > 0) {
            toast.showUndo(if (request.all) deletedAll else deletedOne, undoLabel, remaining) { viewModel.undoDelete(request) }
        }
    }

    Box(Modifier.fillMaxSize()) {
    Scaffold(
        topBar = {
            InstrumentTopBar(
                title = title,
                subtitle = stringResource(R.string.crash_history),
                navigationIcon = { InstrumentBackButton(onClick = onBack) },
                actions = {
                    InstrumentBarIconButton(
                        onClick = viewModel::requestDeleteAll,
                        enabled = crashes.isNotEmpty(),
                        tooltip = stringResource(R.string.crash_delete_all),
                    ) {
                        SleuthIcon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.crash_delete_all),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (crashes.isEmpty()) {
            EmptyState(
                text = stringResource(R.string.crashes_empty),
                graphic = R.drawable.sleuth_crash,
                modifier = Modifier.padding(padding),
            )
        } else {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    flingBehavior = MochiScrollDefaults.flingBehavior(),
                    state = listState,
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().mochiScrollIndicator(listState, interactive = false),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(crashes, key = { it.id }) { crash ->
                        val deleteLabel = stringResource(R.string.delete)
                        MochiSwipeRow(
                            actions = listOf(
                                MochiSwipeAction(
                                    label = deleteLabel,
                                    color = MaterialTheme.colorScheme.error,
                                    onClick = { viewModel.requestDelete(crash) },
                                    contentColor = MaterialTheme.colorScheme.onError,
                                    removesRow = true,
                                    icon = { tint -> SleuthIcon(Icons.Default.Delete, contentDescription = null, tint = tint) },
                                ),
                            ),
                            fullSwipe = true,
                            modifier = Modifier.animateItem(),
                        ) {
                            CrashCard(
                                crash = crash,
                                showAppName = false,
                                onOpen = { onOpenCrash(crash.id) },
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
