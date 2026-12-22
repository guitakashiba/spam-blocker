package com.spamblocker.domain.model

import java.time.Instant

/** A blocked call, kept so that the user can review it later. */
data class BlockedCall(
    val number: PhoneNumber,
    val blockedAt: Instant,
    val reason: BlockReason,
    val mode: BlockMode,
)
