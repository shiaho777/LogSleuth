package io.github.shiaho777.logsleuth.app.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.shiaho777.logsleuth.app.BuildConfig
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.data.prefs.AppLocales
import io.github.shiaho777.logsleuth.app.data.prefs.Settings
import io.github.shiaho777.logsleuth.app.ui.components.appLanguageOptions
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMark

private val themeOptions = listOf(
    "system" to R.string.theme_system,
    "light" to R.string.theme_light,
    "dark" to R.string.theme_dark,
)

@Composable
internal fun AutomationSettings(settings: Settings, viewModel: SettingsViewModel, onOpenRules: () -> Unit) {
    SettingsPanel {
        SettingsSwitch(
            title = stringResource(R.string.settings_automation),
            subtitle = stringResource(R.string.settings_automation_desc),
            checked = settings.automationEnabled,
            onCheckedChange = viewModel::setAutomationEnabled,
        )
        SettingsDivider()
        SettingsLink(
            title = stringResource(R.string.settings_automation_manage),
            icon = Icons.Outlined.Rule,
            onClick = onOpenRules,
        )
    }
}

@Composable
internal fun AppPreferences(settings: Settings, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    SettingsGroup(R.string.settings_group_appearance_language) {
        SettingsPanel {
            SettingsChoice(
                title = stringResource(R.string.settings_theme),
                selected = settings.theme,
                choices = themeOptions,
                onSelect = { viewModel.setTheme(it) },
                icon = Icons.Outlined.DarkMode,
            )
            SettingsDivider(withIcon = true)
            SettingsChoice(
                title = stringResource(R.string.settings_language),
                selected = settings.language,
                choices = appLanguageOptions,
                onSelect = { tag ->
                    viewModel.setLanguage(tag)
                    AppLocales.applyFromUi(context, tag)
                },
                icon = Icons.Outlined.Language,
            )
        }
    }
    SettingsGroup(R.string.settings_reset) {
        SettingsPanel {
            ResetSettingsRow(onReset = viewModel::resetToDefaults)
        }
    }
}

@Composable
internal fun AboutSettings(viewModel: SettingsViewModel, onOpenWelcome: () -> Unit, onOpenGuide: () -> Unit) {
    val context = LocalContext.current
    val updateState by viewModel.update.collectAsStateWithLifecycle()
    SettingsPanel {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SleuthMark(Modifier.size(44.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    SettingsGroup(R.string.settings_group_updates) {
        UpdateCard(
            state = updateState,
            onCheck = viewModel::checkUpdates,
            onDownload = viewModel::downloadRelease,
            onPause = viewModel::pauseDownload,
            onResume = viewModel::resumeDownload,
            onCancel = viewModel::cancelDownload,
            onInstall = viewModel::installDownloaded,
            onOpenRelease = { context.startActivity(viewModel.openReleaseIntent(it)) },
        )
    }
    SettingsGroup(R.string.settings_group_help) {
        SettingsPanel {
            SettingsLink(
                title = stringResource(R.string.welcome_quick_start),
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                onClick = onOpenWelcome,
            )
            SettingsDivider(withIcon = true)
            SettingsLink(
                title = stringResource(R.string.settings_replay_guide),
                icon = Icons.Outlined.PlayCircleOutline,
                onClick = onOpenGuide,
            )
        }
    }
    SettingsGroup(R.string.settings_group_community) {
        CommunityCard(
            onOpenRepo = { context.startActivity(viewModel.openRepoIntent()) },
            onJoinGroup = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(QQ_GROUP_INVITE_URL)))
            },
            onOpenBilibili = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BILIBILI_SPACE_URL)))
            },
        )
    }
}
