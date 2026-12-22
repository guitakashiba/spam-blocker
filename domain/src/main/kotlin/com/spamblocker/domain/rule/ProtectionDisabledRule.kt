package com.spamblocker.domain.rule

import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

/** Allows every call while the user has the protection turned off. */
class ProtectionDisabledRule(
    private val settingsRepository: SettingsRepository,
) : CallRule {

    override suspend fun evaluate(call: IncomingCall): CallDecision? {
        val settings = settingsRepository.settings.first()
        return if (settings.protectionEnabled) null else CallDecision.Allow(AllowReason.PROTECTION_DISABLED)
    }
}
