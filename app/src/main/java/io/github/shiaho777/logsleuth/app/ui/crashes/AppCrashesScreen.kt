package io.github.shiaho777.logsleuth.app.ui.crashes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.components.EmptyState
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentTopBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCrashesScreen(
    onBack: () -> Unit,
    onOpenCrash: (Long) -> Unit,
    viewModel: AppCrashesViewModel = hiltViewModel(),
) {
    val crashes by viewModel.crashes.collectAsState()
    val pendingId by viewModel.pendingDelete.collectAsState()
    val pendingAll by viewModel.pendingDeleteAll.collectAsState()
    val listState = rememberLazyListState()
    val snackbar = remember { SnackbarHostState() }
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

    LaunchedEffect(pendingId, pendingAll) {
        if (pendingId == null && !pendingAll) return@LaunchedEffect
        val message = if (pendingAll) deletedAll else deletedOne
        val result = snackbar.showSnackbar(message, actionLabel = undoLabel)
        if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete()
    }

    Scaffold(
        topBar = {
            InstrumentTopBar(
                title = {
                    Column {
                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            stringResource(R.string.crash_history),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::requestDeleteAll, enabled = crashes.isNotEmpty()) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = stringResource(R.string.crash_delete_all),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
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
                    state = listState,
                    modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(crashes, key = { it.id }) { crash ->
                        val dismissState = rememberSwipeToDismissBoxState(
                            confirmValueChange = { it == SwipeToDismissBoxValue.EndToStart },
                        )
                        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
                            LaunchedEffect(crash.id) {
                                viewModel.requestDelete(crash)
                                dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                            }
                        }
                        SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(end = 20.dp),
                                    contentAlignment = Alignment.CenterEnd,
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            },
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
}
