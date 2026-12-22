package com.spamblocker.app.telecom

import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.usecase.ScreenCallUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

/**
 * Runs the rules with a time limit and always returns a decision.
 *
 * When something goes wrong the call is allowed: missing an important call is worse
 * than receiving one spam call.
 */
class CallScreener @Inject constructor(
    private val screenCall: ScreenCallUseCase,
) {
    suspend fun screen(rawNumber: String?): CallDecision {
        val number = rawNumber?.let(PhoneNumber::parse) ?: return failed
        return try {
            withTimeoutOrNull(TIME_LIMIT) { screenCall(IncomingCall(number)) } ?: failed
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failed
        }
    }

    private companion object {
        /** Android ignores answers that take more than 5 seconds. */
        val TIME_LIMIT = 2.seconds
        val failed = CallDecision.Allow(AllowReason.SCREENING_FAILED)
    }
}
