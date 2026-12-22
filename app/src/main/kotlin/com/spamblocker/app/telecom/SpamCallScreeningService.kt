package com.spamblocker.app.telecom

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Android starts this service for each call, even when the app is closed. */
@AndroidEntryPoint
class SpamCallScreeningService : CallScreeningService() {

    @Inject
    lateinit var callScreener: CallScreener

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onScreenCall(callDetails: Call.Details) {
        // Android also reports outgoing calls, which cannot be blocked here.
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) return

        scope.launch {
            val decision = callScreener.screen(callDetails.handle?.schemeSpecificPart)
            respondToCall(callDetails, decision.toCallResponse())
            // The decision has no phone number, so it is safe to log.
            Log.i(TAG, "Screened call: $decision")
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
