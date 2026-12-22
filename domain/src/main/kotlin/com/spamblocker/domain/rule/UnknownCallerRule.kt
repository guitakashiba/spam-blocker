package com.spamblocker.domain.rule

import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first

/**
 * Blocks every call it receives, so it must be the last rule.
 *
 * It does not look for the number in the contacts: Android already did that before
 * sending the call to the app (see [IncomingCall]).
 */
class UnknownCallerRule(
    private val settingsRepository: SettingsRepository,
) : CallRule {

    override suspend fun evaluate(call: IncomingCall): CallDecision =
        CallDecision.Block(
            reason = BlockReason.UNKNOWN_CALLER,
            mode = settingsRepository.settings.first().blockMode,
        )
}
