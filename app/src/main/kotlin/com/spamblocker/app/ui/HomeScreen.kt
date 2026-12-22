package com.spamblocker.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.spamblocker.app.R
import com.spamblocker.app.telecom.CallScreeningRoleStatus
import com.spamblocker.app.ui.theme.SpamBlockerTheme

/** Temporary screen. Phase 5 replaces it with the real home screen. */
@Composable
fun HomeScreen(
    roleStatus: CallScreeningRoleStatus,
    onRequestRole: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(
                    when (roleStatus) {
                        CallScreeningRoleStatus.UNAVAILABLE -> R.string.role_unavailable
                        CallScreeningRoleStatus.MISSING -> R.string.role_missing
                        CallScreeningRoleStatus.HELD -> R.string.role_held
                    },
                ),
                textAlign = TextAlign.Center,
            )
            if (roleStatus == CallScreeningRoleStatus.MISSING) {
                Button(onClick = onRequestRole) {
                    Text(text = stringResource(R.string.enable_protection))
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    SpamBlockerTheme {
        HomeScreen(roleStatus = CallScreeningRoleStatus.MISSING, onRequestRole = {})
    }
}
