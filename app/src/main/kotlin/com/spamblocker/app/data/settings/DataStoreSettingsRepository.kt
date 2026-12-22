package com.spamblocker.app.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<ScreeningSettings> = dataStore.data.map { preferences ->
        val defaults = ScreeningSettings()
        ScreeningSettings(
            protectionEnabled = preferences[PROTECTION_ENABLED] ?: defaults.protectionEnabled,
            blockMode = BlockMode.entries.find { it.name == preferences[BLOCK_MODE] } ?: defaults.blockMode,
            allowRepeatedCalls = preferences[ALLOW_REPEATED_CALLS] ?: defaults.allowRepeatedCalls,
        )
    }

    override suspend fun setProtectionEnabled(enabled: Boolean) {
        dataStore.edit { it[PROTECTION_ENABLED] = enabled }
    }

    override suspend fun setBlockMode(mode: BlockMode) {
        dataStore.edit { it[BLOCK_MODE] = mode.name }
    }

    override suspend fun setAllowRepeatedCalls(allow: Boolean) {
        dataStore.edit { it[ALLOW_REPEATED_CALLS] = allow }
    }

    private companion object {
        val PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
        val BLOCK_MODE = stringPreferencesKey("block_mode")
        val ALLOW_REPEATED_CALLS = booleanPreferencesKey("allow_repeated_calls")
    }
}
