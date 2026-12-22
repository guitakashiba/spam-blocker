package com.spamblocker.domain.model

/** What to do with an incoming call, and why. */
sealed interface CallDecision {
    data class Allow(val reason: AllowReason) : CallDecision
    data class Block(val reason: BlockReason, val mode: BlockMode) : CallDecision
}

enum class AllowReason {
    PROTECTION_DISABLED,
    ALLOWLISTED,
    REPEATED_CALL,
    NO_RULE_MATCHED,

    /** The app could not decide in time, or something went wrong. */
    SCREENING_FAILED,
}

enum class BlockReason {
    UNKNOWN_CALLER,
}

enum class BlockMode {
    /** Disconnects the call. */
    REJECT,

    /** Lets the call arrive without ringing. */
    SILENCE,
}
