package com.spamblocker.domain.usecase

import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.rule.CallRule

/** Decides what to do with a call. The first rule with an opinion wins; with none, the call is allowed. */
class ScreenCallUseCase(private val rules: List<CallRule>) {

    suspend operator fun invoke(call: IncomingCall): CallDecision =
        rules.firstNotNullOfOrNull { rule -> rule.evaluate(call) }
            ?: CallDecision.Allow(AllowReason.NO_RULE_MATCHED)
}
