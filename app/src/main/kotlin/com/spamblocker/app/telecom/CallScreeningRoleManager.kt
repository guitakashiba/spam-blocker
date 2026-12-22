package com.spamblocker.app.telecom

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

enum class CallScreeningRoleStatus {
    /** This device cannot screen calls. */
    UNAVAILABLE,

    /** The user has not chosen this app to screen calls yet. */
    MISSING,
    HELD,
}

/** Without this role, Android never sends calls to [SpamCallScreeningService]. */
class CallScreeningRoleManager @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val roleManager: RoleManager? = context.getSystemService(RoleManager::class.java)

    fun status(): CallScreeningRoleStatus = when {
        roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) != true -> CallScreeningRoleStatus.UNAVAILABLE
        roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) -> CallScreeningRoleStatus.HELD
        else -> CallScreeningRoleStatus.MISSING
    }

    /** Opens the system dialog. Call it only when [status] is [CallScreeningRoleStatus.MISSING]. */
    fun createRequestIntent(): Intent =
        checkNotNull(roleManager).createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
}
