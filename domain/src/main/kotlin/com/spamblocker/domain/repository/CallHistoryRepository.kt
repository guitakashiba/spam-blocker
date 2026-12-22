package com.spamblocker.domain.repository

import com.spamblocker.domain.model.BlockedCall
import kotlinx.coroutines.flow.Flow

interface CallHistoryRepository {
    /** The newest calls come first. */
    val blockedCalls: Flow<List<BlockedCall>>

    suspend fun add(call: BlockedCall)
}
