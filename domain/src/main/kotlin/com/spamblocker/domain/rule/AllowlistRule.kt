package com.spamblocker.domain.rule

import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.repository.AllowlistRepository

/** Allows numbers that the user chose to always accept. */
class AllowlistRule(
    private val allowlistRepository: AllowlistRepository,
) : CallRule {

    override suspend fun evaluate(call: IncomingCall): CallDecision? =
        if (allowlistRepository.contains(call.number)) CallDecision.Allow(AllowReason.ALLOWLISTED) else null
}
