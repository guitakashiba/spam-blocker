package com.spamblocker.domain.rule

import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.CallHistoryRepository
import com.spamblocker.domain.repository.SettingsRepository
import java.time.Clock

/** One reason to allow or block a call. */
fun interface CallRule {
    /** Returns a decision, or null when this rule has no opinion. */
    suspend fun evaluate(call: IncomingCall): CallDecision?
}

/**
 * The rules in the order they must run: the first one with an opinion wins.
 * Rules that allow a call come before rules that block it.
 */
fun defaultCallRules(
    settingsRepository: SettingsRepository,
    allowlistRepository: AllowlistRepository,
    callHistoryRepository: CallHistoryRepository,
    clock: Clock,
): List<CallRule> = listOf(
    ProtectionDisabledRule(settingsRepository),
    AllowlistRule(allowlistRepository),
    RepeatedCallRule(settingsRepository, callHistoryRepository, clock),
    UnknownCallerRule(settingsRepository),
)
