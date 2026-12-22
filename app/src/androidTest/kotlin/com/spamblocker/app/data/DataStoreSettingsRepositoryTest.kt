package com.spamblocker.app.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.spamblocker.app.data.settings.DataStoreSettingsRepository
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.ScreeningSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class DataStoreSettingsRepositoryTest {

    private val cacheDir = InstrumentationRegistry.getInstrumentation().targetContext.cacheDir
    private val file = File(cacheDir, "${UUID.randomUUID()}.preferences_pb")
    private val dataStore = PreferenceDataStoreFactory.create { file }
    private val repository = DataStoreSettingsRepository(dataStore)

    @After
    fun deleteFile() {
        file.delete()
    }

    @Test
    fun startsWithTheDefaultSettings() = runTest {
        assertEquals(ScreeningSettings(), repository.settings.first())
    }

    @Test
    fun changesAreSavedIndependently() = runTest {
        repository.setProtectionEnabled(false)
        repository.setBlockMode(BlockMode.SILENCE)
        repository.setAllowRepeatedCalls(true)

        assertEquals(ScreeningSettings(false, BlockMode.SILENCE, true), repository.settings.first())
    }

    @Test
    fun unknownBlockModeUsesTheDefault() = runTest {
        dataStore.edit { it[stringPreferencesKey("block_mode")] = "REMOVED_MODE" }

        assertEquals(ScreeningSettings().blockMode, repository.settings.first().blockMode)
    }
}
