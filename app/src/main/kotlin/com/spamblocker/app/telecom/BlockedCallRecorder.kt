package com.spamblocker.app.telecom

import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.repository.CallHistoryRepository
import java.time.Clock
import javax.inject.Inject

/** Saves blocked calls to the history. Allowed calls are never saved. */
class BlockedCallRecorder @Inject constructor(
    private val callHistoryRepository: CallHistoryRepository,
    private val clock: Clock,
) {
    suspend fun record(rawNumber: String?, decision: CallDecision) {
        if (decision !is CallDecision.Block) return
        val number = rawNumber?.let(PhoneNumber::parse) ?: return

        callHistoryRepository.add(BlockedCall(number, clock.instant(), decision.reason, decision.mode))
    }
}
