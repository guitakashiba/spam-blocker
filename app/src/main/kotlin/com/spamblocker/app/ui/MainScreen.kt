package com.spamblocker.app.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.spamblocker.app.R
import com.spamblocker.app.telecom.CallScreeningRoleStatus
import com.spamblocker.app.ui.allowlist.AllowlistScreen
import com.spamblocker.app.ui.history.HistoryScreen
import com.spamblocker.app.ui.home.HomeScreen
import com.spamblocker.app.ui.onboarding.OnboardingScreen

private enum class Tab(@StringRes val label: Int, @DrawableRes val icon: Int) {
    HOME(R.string.tab_home, R.drawable.ic_shield),
    HISTORY(R.string.tab_history, R.drawable.ic_history),
    ALLOWLIST(R.string.tab_allowlist, R.drawable.ic_check_circle),
}

/** The three tabs need no arguments or deep links, so a navigation library is not needed. */
@Composable
fun MainScreen(roleStatus: CallScreeningRoleStatus, onRequestRole: () -> Unit) {
    var onboardingSkipped by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableStateOf(Tab.HOME) }

    if (roleStatus == CallScreeningRoleStatus.MISSING && !onboardingSkipped) {
        OnboardingScreen(onEnable = onRequestRole, onSkip = { onboardingSkipped = true })
        return
    }

    BackHandler(enabled = selectedTab != Tab.HOME) { selectedTab = Tab.HOME }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        // The label already describes the icon.
                        icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                        label = { Text(stringResource(tab.label)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            Tab.HOME -> HomeScreen(roleStatus, onRequestRole, modifier)
            Tab.HISTORY -> HistoryScreen(modifier)
            Tab.ALLOWLIST -> AllowlistScreen(modifier)
        }
    }
}
