package com.spamblocker.app.di

import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.SettingsRepository
import com.spamblocker.domain.rule.defaultCallRules
import com.spamblocker.domain.usecase.ScreenCallUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Creates the domain classes here, because `:domain` does not know about Hilt. */
@Module
@InstallIn(SingletonComponent::class)
object ScreeningModule {

    @Provides
    fun screenCallUseCase(
        settingsRepository: SettingsRepository,
        allowlistRepository: AllowlistRepository,
    ) = ScreenCallUseCase(defaultCallRules(settingsRepository, allowlistRepository))
}
