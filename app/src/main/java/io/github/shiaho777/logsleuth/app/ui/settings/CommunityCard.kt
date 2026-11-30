package io.github.shiaho777.logsleuth.app.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.shiaho777.logsleuth.app.R

internal const val QQ_GROUP_INVITE_URL = "https://qm.qq.com/q/Gzj7CpirAs"
internal const val BILIBILI_SPACE_URL = "https://space.bilibili.com/2127032909"

@Composable
internal fun CommunityCard(onOpenRepo: () -> Unit, onJoinGroup: () -> Unit, onOpenBilibili: () -> Unit) {
    SettingsPanel {
        SettingsLink(
            title = stringResource(R.string.update_card_title),
            subtitle = stringResource(R.string.update_card_subtitle),
            icon = Icons.Outlined.Code,
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            onClick = onOpenRepo,
        )
        SettingsDivider(withIcon = true)
        SettingsLink(
            title = stringResource(R.string.settings_qq_group),
            subtitle = stringResource(R.string.settings_qq_group_number),
            icon = Icons.Outlined.Groups,
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            onClick = onJoinGroup,
        )
        SettingsDivider(withIcon = true)
        SettingsLink(
            title = stringResource(R.string.settings_bilibili),
            subtitle = stringResource(R.string.settings_bilibili_handle),
            icon = Icons.Outlined.PlayCircleOutline,
            trailingIcon = Icons.AutoMirrored.Filled.OpenInNew,
            onClick = onOpenBilibili,
        )
    }
}
