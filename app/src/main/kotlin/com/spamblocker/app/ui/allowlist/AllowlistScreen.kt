package com.spamblocker.app.ui.allowlist

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spamblocker.app.R
import com.spamblocker.app.ui.common.EmptyMessage
import com.spamblocker.app.ui.common.ScreenLayout
import com.spamblocker.app.ui.common.toDisplayText
import com.spamblocker.app.ui.theme.SpamBlockerTheme
import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.PhoneNumber

@Composable
fun AllowlistScreen(modifier: Modifier = Modifier, viewModel: AllowlistViewModel = hiltViewModel()) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()

    AllowlistContent(
        entries = entries ?: return,
        onAdd = viewModel::onAdd,
        onRemove = viewModel::onRemove,
        modifier = modifier,
    )
}

@Composable
private fun AllowlistContent(
    entries: List<AllowlistEntry>,
    onAdd: (number: String, label: String) -> NumberError?,
    onRemove: (PhoneNumber) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }

    ScreenLayout(title = stringResource(R.string.allowlist_title), modifier = modifier) {
        if (entries.isEmpty()) {
            EmptyMessage(stringResource(R.string.allowlist_empty))
        }
        Button(onClick = { dialogOpen = true }, modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.add_number))
        }
        LazyColumn {
            items(entries, key = { it.number.value }) { entry ->
                val number = entry.number.toDisplayText()
                ListItem(
                    supportingContent = if (entry.label != null) ({ Text(number) }) else null,
                    trailingContent = {
                        IconButton(onClick = { onRemove(entry.number) }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = stringResource(R.string.remove_number, entry.label ?: number),
                            )
                        }
                    },
                ) {
                    Text(entry.label ?: number)
                }
            }
        }
    }

    if (dialogOpen) {
        AddNumberDialog(onAdd = onAdd, onClose = { dialogOpen = false })
    }
}

@Preview(showBackground = true)
@Composable
private fun AllowlistContentPreview() {
    SpamBlockerTheme { AllowlistContent(entries = emptyList(), onAdd = { _, _ -> null }, onRemove = {}) }
}
