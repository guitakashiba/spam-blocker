package com.spamblocker.domain.model

import java.time.Instant

/** A number that is never blocked. */
data class AllowlistEntry(
    val number: PhoneNumber,
    val label: String?,
    val createdAt: Instant,
)
