package com.spamblocker.app.telecom

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import com.spamblocker.domain.model.CallDecision
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Android starts this service for each call, even when the app is closed. */
@AndroidEntryPoint
class SpamCallScreeningService : CallScreeningService() {

    @Inject
    lateinit var callScreener: CallScreener

    @Inject
    lateinit var blockedCallRecorder: BlockedCallRecorder

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onScreenCall(callDetails: Call.Details) {
        // Android also reports outgoing calls, which cannot be blocked here.
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) return

        scope.launch {
            val rawNumber = callDetails.handle?.schemeSpecificPart
            val decision = callScreener.screen(rawNumber)
            respondToCall(callDetails, decision.toCallResponse())
            // The decision has no phone number, so it is safe to log.
            Log.i(TAG, "Screened call: $decision")

            // Android may destroy the service right after the response, so saving must not be cancelled.
            withContext(NonCancellable) { saveToHistory(rawNumber, decision) }
        }
    }

    /** The call was already answered, so a failure here must not crash the app. */
    private suspend fun saveToHistory(rawNumber: String?, decision: CallDecision) {
        try {
            blockedCallRecorder.record(rawNumber, decision)
        } catch (e: Exception) {
            Log.e(TAG, "Could not save the call to the history", e)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "SpamCallScreening"
    }
}
