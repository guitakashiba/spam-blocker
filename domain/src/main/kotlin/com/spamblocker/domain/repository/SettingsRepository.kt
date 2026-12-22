package com.spamblocker.domain.repository

import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.ScreeningSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    /** Emits the current settings first, and then every change. */
    val settings: Flow<ScreeningSettings>

    suspend fun setProtectionEnabled(enabled: Boolean)

    suspend fun setBlockMode(mode: BlockMode)

    suspend fun setAllowRepeatedCalls(allow: Boolean)
}
