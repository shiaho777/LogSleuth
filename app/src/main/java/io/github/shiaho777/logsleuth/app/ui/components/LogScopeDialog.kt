package io.github.shiaho777.logsleuth.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.theme.InstrumentPanel
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion
import io.github.shiaho777.logsleuth.app.ui.theme.instrumentSurface
import io.github.shiaho777.logsleuth.app.core.apps.AppLogGroup
import io.github.shiaho777.logsleuth.app.core.logcat.LogLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Shared "pick a scope" dialog used by both the clear and save-to-session
 * actions: either everything, or a checked subset of apps.
 *
 * Layout: a mode switch (All / Per app) on top; in per-app mode the body
 * splits into the app list (left, sorted by line count) and a metrics
 * panel for the focused app (right). [onConfirm] receives null for All,
 * or the set of selected uids (null uid = the unattributed bucket).
 */
@Composable
fun LogScopeDialog(
    title: String,
    icon: ImageVector,
    confirmLabel: String,
    confirmTint: Color,
    groups: List<AppLogGroup>?,
    onDismiss: () -> Unit,
    onConfirm: (Set<Int?>?) -> Unit,
    // Opens straight into the per-app two-column view — used by the tour
    // to demo the rich layout instead of the plain "All" mode.
    initialPerApp: Boolean = false,
    // Non-null while this dialog IS the tour beat: a banner pinned under
    // the title, since the overlay's card/scrim sits in the activity
    // window behind this Dialog and can't show tour chrome itself.
    tourCaption: String? = null,
) {
    var perApp by remember { mutableStateOf(initialPerApp) }
    var selected by remember { mutableStateOf(setOf<Int?>()) }
    var focusedUid by remember { mutableStateOf<Int?>(null) }
    val focused = groups?.firstOrNull { it.uid == focusedUid } ?: groups?.firstOrNull()
    val totalLines = remember(groups) { groups?.sumOf { it.total } }
    val selectedCount = remember(groups, selected) {
        groups?.filter { it.uid in selected }?.sumOf { it.total } ?: 0
    }

    SpringDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) { close ->
        BoxWithConstraints(
            Modifier.padding(horizontal = 16.dp).widthIn(max = 600.dp).fillMaxWidth().instrumentSurface(),
        ) {
            val listHeight = (maxHeight * 0.52f).coerceIn(96.dp, 280.dp)
            val stackMetrics = maxWidth < 440.dp && maxHeight >= 480.dp
            Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = confirmTint)
                    Spacer(Modifier.width(10.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }

                if (tourCaption != null) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            text = tourCaption,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !perApp,
                        onClick = { perApp = false },
                        label = {
                            Text(
                                stringResource(R.string.scope_every_app),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                    FilterChip(
                        selected = perApp,
                        onClick = { perApp = true },
                        label = { Text(stringResource(R.string.scope_per_app)) },
                    )
                }

                if (!perApp) {
                    Text(
                        if (totalLines == null) stringResource(R.string.scope_loading)
                        else stringResource(R.string.scope_lines, totalLines),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                AnimatedVisibility(
                    visible = perApp,
                    enter = SleuthMotion.expand(),
                    exit = SleuthMotion.collapse(),
                ) {
                    Column {
                        Spacer(Modifier.height(10.dp))
                        when {
                            groups == null -> Box(
                                Modifier.fillMaxWidth().height(listHeight),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    stringResource(R.string.scope_loading),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                            groups.isEmpty() -> Box(
                                Modifier.fillMaxWidth().height(listHeight),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    stringResource(R.string.scope_empty),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline,
                                )
                            }
                            else -> {
                                val toggle: (Int?) -> Unit = { uid ->
                                    focusedUid = uid
                                    selected = if (uid in selected) selected - uid else selected + uid
                                }
                                if (stackMetrics) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        ScopeAppList(groups, selected, focused?.uid, toggle, Modifier.height(listHeight * 0.6f))
                                        focused?.let { MetricsPane(it) }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.height(listHeight),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ScopeAppList(groups, selected, focused?.uid, toggle, Modifier.weight(1.1f))
                                        focused?.let {
                                            MetricsPane(it, Modifier.weight(0.9f).verticalScroll(rememberScrollState()))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { close(onDismiss) }) {
                        Text(stringResource(R.string.cancel))
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = confirmTint,
                            contentColor = contentColorFor(confirmTint),
                        ),
                        enabled = if (perApp) {
                            selected.isNotEmpty()
                        } else {
                            (totalLines ?: 0) > 0
                        },
                        onClick = {
                            val scope = if (perApp) selected.toSet() else null
                            close { onConfirm(scope) }
                        },
                    ) {
                        Text(
                            text = if (perApp) {
                                stringResource(R.string.scope_confirm_count, confirmLabel, selectedCount)
                            } else {
                                confirmLabel
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeAppList(
    groups: List<AppLogGroup>,
    selected: Set<Int?>,
    focusedUid: Int?,
    onToggle: (Int?) -> Unit,
    modifier: Modifier,
) {
    InstrumentPanel(modifier.fillMaxWidth()) {
        LazyColumn(Modifier.fillMaxWidth().padding(4.dp)) {
            items(groups, key = { it.uid ?: -1 }) { group ->
                AppScopeRow(
                    group = group,
                    checked = group.uid in selected,
                    focused = group.uid == focusedUid,
                    onClick = { onToggle(group.uid) },
                )
            }
        }
    }
}

@Composable
private fun AppScopeRow(
    group: AppLogGroup,
    checked: Boolean,
    focused: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (focused) {
        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
    } else {
        Color.Transparent
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(bg)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onClick() })
            .heightIn(min = 48.dp)
            .padding(vertical = 5.dp, horizontal = 4.dp),
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(6.dp))
        AppBadge(group.packageName, group.label)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                group.label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(R.string.scope_lines, group.total),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

/** App icon when the uid resolved to a package; a letter tile otherwise. */
@Composable
private fun AppBadge(packageName: String?, label: String) {
    val context = LocalContext.current
    val icon: ImageBitmap? = remember(packageName) {
        packageName?.let {
            runCatching {
                context.packageManager.getApplicationIcon(it).toBitmap().asImageBitmap()
            }.getOrNull()
        }
    }
    if (icon != null) {
        androidx.compose.foundation.Image(
            bitmap = icon,
            contentDescription = null,
            modifier = Modifier.size(22.dp).clip(RoundedCornerShape(5.dp)),
        )
    } else {
        Box(
            Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

/** Right-hand metrics for the focused app: totals, level mix, time span. */
@Composable
private fun MetricsPane(group: AppLogGroup, modifier: Modifier = Modifier) {
    val timeFmt = remember { SimpleDateFormat("HH:mm:ss", Locale.US) }
    InstrumentPanel(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                group.label,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            group.packageName?.let { name ->
                if (name != group.label) {
                    Text(
                        name,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            LevelBar(group)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.scope_lines, group.total), style = MaterialTheme.typography.labelMedium)
                if (group.errors > 0) {
                    Text(
                        stringResource(R.string.scope_errors, group.errors),
                        style = MaterialTheme.typography.labelMedium,
                        color = levelColor(LogLevel.E),
                    )
                }
                if (group.warns > 0) {
                    Text(
                        stringResource(R.string.scope_warns, group.warns),
                        style = MaterialTheme.typography.labelMedium,
                        color = levelColor(LogLevel.W),
                    )
                }
            }
            Text(
                "${timeFmt.format(Date(group.firstMillis))} – ${timeFmt.format(Date(group.lastMillis))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Proportional per-level strip — one glance tells the app's log mix. */
@Composable
private fun LevelBar(group: AppLogGroup) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
    ) {
        for (level in LogLevel.entries) {
            val n = group.levelCounts[level.ordinal]
            if (n > 0) {
                Box(
                    Modifier
                        .weight(n.toFloat())
                        .height(8.dp)
                        .background(levelColorOf(level)),
                )
            }
        }
    }
}

@Composable
private fun levelColorOf(level: LogLevel): Color = levelColor(level)
