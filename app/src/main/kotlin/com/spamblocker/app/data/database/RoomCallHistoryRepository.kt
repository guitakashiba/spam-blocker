package com.spamblocker.app.data.database

import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.repository.CallHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomCallHistoryRepository @Inject constructor(
    private val dao: BlockedCallDao,
) : CallHistoryRepository {

    override val blockedCalls: Flow<List<BlockedCall>> =
        dao.observeAll().map { calls -> calls.map(BlockedCallEntity::toDomain) }

    override suspend fun add(call: BlockedCall) = dao.insert(call.toEntity())
}
