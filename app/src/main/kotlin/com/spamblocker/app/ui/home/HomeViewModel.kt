package com.spamblocker.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    /** Null until the saved settings are read, so that the switch never shows a wrong value. */
    val settings: StateFlow<ScreeningSettings?> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = null)

    fun onProtectionToggled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setProtectionEnabled(enabled) }
    }

    fun onBlockModeSelected(mode: BlockMode) {
        viewModelScope.launch { settingsRepository.setBlockMode(mode) }
    }

    fun onAllowRepeatedCallsToggled(allow: Boolean) {
        viewModelScope.launch { settingsRepository.setAllowRepeatedCalls(allow) }
    }
}
