package com.spamblocker.app.telecom

import android.telecom.CallScreeningService.CallResponse
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.CallDecision

/** Blocked calls stay in the call log, so the user can find a call that was blocked by mistake. */
fun CallDecision.toCallResponse(): CallResponse {
    val response = CallResponse.Builder()
    when (this) {
        is CallDecision.Allow -> Unit
        is CallDecision.Block -> when (mode) {
            BlockMode.REJECT -> response.setDisallowCall(true).setRejectCall(true)
            BlockMode.SILENCE -> response.setSilenceCall(true)
        }
    }
    return response.build()
}
