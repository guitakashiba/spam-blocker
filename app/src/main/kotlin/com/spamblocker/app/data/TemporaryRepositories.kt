package com.spamblocker.app.data

import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/** Always returns the default settings. Phase 4 replaces it with DataStore. */
class DefaultSettingsRepository @Inject constructor() : SettingsRepository {
    override val settings = flowOf(ScreeningSettings())
}

/** An allowlist with no numbers. Phase 4 replaces it with Room. */
class EmptyAllowlistRepository @Inject constructor() : AllowlistRepository {
    override suspend fun contains(number: PhoneNumber) = false
}
