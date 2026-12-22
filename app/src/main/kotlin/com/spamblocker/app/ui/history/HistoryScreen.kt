package com.spamblocker.app.ui.history

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.spamblocker.app.R
import com.spamblocker.app.ui.common.EmptyMessage
import com.spamblocker.app.ui.common.ScreenLayout
import com.spamblocker.app.ui.common.toDisplayText
import com.spamblocker.app.ui.theme.SpamBlockerTheme
import com.spamblocker.domain.model.PhoneNumber

@Composable
fun HistoryScreen(modifier: Modifier = Modifier, viewModel: HistoryViewModel = hiltViewModel()) {
    val items by viewModel.items.collectAsStateWithLifecycle()

    HistoryContent(items = items ?: return, onAllow = viewModel::onAllow, modifier = modifier)
}

@Composable
private fun HistoryContent(items: List<HistoryItem>, onAllow: (PhoneNumber) -> Unit, modifier: Modifier = Modifier) {
    ScreenLayout(title = stringResource(R.string.history_title), modifier = modifier) {
        if (items.isEmpty()) {
            EmptyMessage(stringResource(R.string.history_empty))
        }
        LazyColumn {
            items(items) { item ->
                ListItem(
                    supportingContent = { Text(item.call.blockedAt.toDisplayText()) },
                    trailingContent = {
                        if (item.isAllowed) {
                            Text(stringResource(R.string.allowed))
                        } else {
                            TextButton(onClick = { onAllow(item.call.number) }) {
                                Text(stringResource(R.string.allow))
                            }
                        }
                    },
                ) {
                    Text(item.call.number.toDisplayText())
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryContentPreview() {
    SpamBlockerTheme { HistoryContent(items = emptyList(), onAllow = {}) }
}
