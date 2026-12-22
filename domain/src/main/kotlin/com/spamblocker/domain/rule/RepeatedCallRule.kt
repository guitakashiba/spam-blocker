package com.spamblocker.domain.rule

import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.repository.CallHistoryRepository
import com.spamblocker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import java.time.Clock
import java.time.Duration

/**
 * Allows a number that was blocked a few minutes ago: people with something urgent usually call again.
 *
 * Off by default, because some spam callers also insist.
 */
class RepeatedCallRule(
    private val settingsRepository: SettingsRepository,
    private val callHistoryRepository: CallHistoryRepository,
    private val clock: Clock,
) : CallRule {

    override suspend fun evaluate(call: IncomingCall): CallDecision? {
        if (!settingsRepository.settings.first().allowRepeatedCalls) return null

        val wasBlockedRecently = callHistoryRepository.wasBlockedSince(call.number, clock.instant() - WINDOW)
        return if (wasBlockedRecently) CallDecision.Allow(AllowReason.REPEATED_CALL) else null
    }

    companion object {
        /** The texts of the switch in the app mention this value. */
        val WINDOW: Duration = Duration.ofMinutes(5)
    }
}
