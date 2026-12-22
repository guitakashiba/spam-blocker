package com.spamblocker.app.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spamblocker.app.R
import com.spamblocker.app.telecom.CallScreeningRoleStatus
import com.spamblocker.app.ui.common.ScreenLayout
import com.spamblocker.app.ui.theme.SpamBlockerTheme
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.ScreeningSettings

@Composable
fun HomeScreen(
    roleStatus: CallScreeningRoleStatus,
    onRequestRole: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    HomeContent(
        roleStatus = roleStatus,
        settings = settings ?: return,
        onRequestRole = onRequestRole,
        onProtectionToggled = viewModel::onProtectionToggled,
        onBlockModeSelected = viewModel::onBlockModeSelected,
        onAllowRepeatedCallsToggled = viewModel::onAllowRepeatedCallsToggled,
        modifier = modifier,
    )
}

@Composable
private fun HomeContent(
    roleStatus: CallScreeningRoleStatus,
    settings: ScreeningSettings,
    onRequestRole: () -> Unit,
    onProtectionToggled: (Boolean) -> Unit,
    onBlockModeSelected: (BlockMode) -> Unit,
    onAllowRepeatedCallsToggled: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenLayout(title = stringResource(R.string.app_name), modifier = modifier) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // Without the role nothing is blocked, so the options would be misleading.
            if (roleStatus == CallScreeningRoleStatus.HELD) {
                SettingSwitch(
                    title = R.string.protection,
                    description = if (settings.protectionEnabled) R.string.protection_on else R.string.protection_off,
                    checked = settings.protectionEnabled,
                    onToggled = onProtectionToggled,
                )
                if (settings.protectionEnabled) {
                    BlockModeOptions(settings.blockMode, onBlockModeSelected)
                    SettingSwitch(
                        title = R.string.repeated_calls,
                        description = R.string.repeated_calls_description,
                        checked = settings.allowRepeatedCalls,
                        onToggled = onAllowRepeatedCallsToggled,
                    )
                }
            } else {
                RoleWarning(roleStatus, onRequestRole)
            }
            Text(
                text = stringResource(R.string.hidden_numbers_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Composable
private fun SettingSwitch(
    @StringRes title: Int,
    @StringRes description: Int,
    checked: Boolean,
    onToggled: (Boolean) -> Unit,
) {
    ListItem(
        supportingContent = { Text(stringResource(description)) },
        // The whole row is the control, so the switch itself has no click action.
        trailingContent = { Switch(checked = checked, onCheckedChange = null) },
        modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onToggled),
    ) {
        Text(stringResource(title))
    }
}

@Composable
private fun RoleWarning(roleStatus: CallScreeningRoleStatus, onRequestRole: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (roleStatus == CallScreeningRoleStatus.MISSING) {
                Text(stringResource(R.string.role_missing))
                Button(onClick = onRequestRole) { Text(stringResource(R.string.enable_protection)) }
            } else {
                Text(stringResource(R.string.role_unavailable))
            }
        }
    }
}

@Composable
private fun BlockModeOptions(selected: BlockMode, onSelected: (BlockMode) -> Unit) {
    Column(modifier = Modifier.selectableGroup()) {
        Text(
            text = stringResource(R.string.block_mode),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp),
        )
        BlockMode.entries.forEach { mode ->
            ListItem(
                supportingContent = { Text(stringResource(mode.description)) },
                leadingContent = { RadioButton(selected = mode == selected, onClick = null) },
                modifier = Modifier.selectable(
                    selected = mode == selected,
                    role = Role.RadioButton,
                    onClick = { onSelected(mode) },
                ),
            ) {
                Text(stringResource(mode.title))
            }
        }
    }
}

@get:StringRes
private val BlockMode.title: Int
    get() = when (this) {
        BlockMode.REJECT -> R.string.mode_reject
        BlockMode.SILENCE -> R.string.mode_silence
    }

@get:StringRes
private val BlockMode.description: Int
    get() = when (this) {
        BlockMode.REJECT -> R.string.mode_reject_description
        BlockMode.SILENCE -> R.string.mode_silence_description
    }

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    SpamBlockerTheme {
        HomeContent(CallScreeningRoleStatus.HELD, ScreeningSettings(), {}, {}, {}, {})
    }
}
