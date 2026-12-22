package com.spamblocker.domain.repository

import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.PhoneNumber
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface CallHistoryRepository {
    /** The newest calls come first. */
    val blockedCalls: Flow<List<BlockedCall>>

    suspend fun wasBlockedSince(number: PhoneNumber, since: Instant): Boolean

    suspend fun add(call: BlockedCall)
}
