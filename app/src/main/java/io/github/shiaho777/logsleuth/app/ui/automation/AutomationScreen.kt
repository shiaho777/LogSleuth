package io.github.shiaho777.logsleuth.app.ui.automation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.core.automation.AutomationRule
import io.github.shiaho777.logsleuth.app.ui.components.SpringAlertDialog
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsLink
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsPanel
import io.github.shiaho777.logsleuth.app.ui.settings.SettingsTopBar

@Composable
fun AutomationScreen(
    onBack: () -> Unit,
    viewModel: AutomationViewModel = hiltViewModel(),
) {
    val rules by viewModel.rules.collectAsStateWithLifecycle()
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val sourceApps by viewModel.sourceApps.collectAsStateWithLifecycle()
    var editing by remember { mutableStateOf<AutomationRule?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var showSetup by rememberSaveable { mutableStateOf(false) }
    val addRule = {
        editing = null
        showEditor = true
    }

    Scaffold(
        topBar = { SettingsTopBar(stringResource(R.string.automation_title), onBack) },
        floatingActionButton = {
            if (rules.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = addRule,
                    icon = { Icon(Icons.Filled.Add, null) },
                    text = { Text(stringResource(R.string.automation_add)) },
                )
            }
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 580.dp).fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp, top = 6.dp, end = 16.dp, bottom = if (rules.isEmpty()) 24.dp else 88.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SettingsPanel {
                        SettingsLink(
                            title = stringResource(R.string.settings_automation_setup),
                            icon = Icons.AutoMirrored.Outlined.HelpOutline,
                            onClick = { showSetup = true },
                        )
                    }
                }
                if (rules.isEmpty()) {
                    item {
                        SettingsPanel {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    stringResource(R.string.automation_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(onClick = addRule) {
                                    Text(stringResource(R.string.automation_add))
                                }
                            }
                        }
                    }
                }
                items(rules, key = { it.id }) { rule ->
                    AutomationRuleRow(
                        rule = rule,
                        onEdit = {
                            editing = rule
                            showEditor = true
                        },
                        onEnabled = { viewModel.setEnabled(rule, it) },
                        onDelete = { viewModel.delete(rule) },
                    )
                }
            }
        }
    }

    if (showSetup) {
        SpringAlertDialog(
            onDismissRequest = { showSetup = false },
            title = { Text(stringResource(R.string.settings_automation_setup)) },
            text = { Text(stringResource(R.string.automation_intro)) },
            confirmButton = { close ->
                TextButton(onClick = { close { showSetup = false } }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    if (showEditor) {
        AutomationRuleEditor(
            initial = editing,
            sourceApps = sourceApps,
            targetApps = apps,
            onSave = { rule ->
                viewModel.save(rule)
                showEditor = false
            },
            onDismiss = { showEditor = false },
        )
    }
}

@Composable
private fun AutomationRuleRow(
    rule: AutomationRule,
    onEdit: () -> Unit,
    onEnabled: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val name = rule.name.ifBlank { stringResource(R.string.automation_unnamed) }
    val toggleLabel = stringResource(R.string.settings_automation_rule_enabled, name)
    SettingsPanel {
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f)
                    .clickable(role = Role.Button, onClick = onEdit)
                    .heightIn(min = 64.dp)
                    .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(name, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(rule.targetPackage, rule.query.takeIf { it.isNotBlank() }, rule.packageName)
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Switch(
                checked = rule.enabled,
                onCheckedChange = onEnabled,
                modifier = Modifier.semantics { contentDescription = toggleLabel },
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, stringResource(R.string.delete))
            }
        }
    }
}
