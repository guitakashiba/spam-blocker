package com.spamblocker.app.di

import com.spamblocker.app.data.DefaultSettingsRepository
import com.spamblocker.app.data.EmptyAllowlistRepository
import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun settingsRepository(implementation: DefaultSettingsRepository): SettingsRepository

    @Binds
    fun allowlistRepository(implementation: EmptyAllowlistRepository): AllowlistRepository
}
