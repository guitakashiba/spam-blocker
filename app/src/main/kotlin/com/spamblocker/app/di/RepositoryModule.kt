package com.spamblocker.app.di

import com.spamblocker.app.data.database.RoomAllowlistRepository
import com.spamblocker.app.data.database.RoomCallHistoryRepository
import com.spamblocker.app.data.settings.DataStoreSettingsRepository
import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.CallHistoryRepository
import com.spamblocker.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun settingsRepository(implementation: DataStoreSettingsRepository): SettingsRepository

    @Binds
    fun allowlistRepository(implementation: RoomAllowlistRepository): AllowlistRepository

    @Binds
    fun callHistoryRepository(implementation: RoomCallHistoryRepository): CallHistoryRepository
}
