package com.spamblocker.app.data.database

import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.repository.CallHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject

class RoomCallHistoryRepository @Inject constructor(
    private val dao: BlockedCallDao,
) : CallHistoryRepository {

    override val blockedCalls: Flow<List<BlockedCall>> =
        dao.observeAll().map { calls -> calls.map(BlockedCallEntity::toDomain) }

    override suspend fun wasBlockedSince(number: PhoneNumber, since: Instant) =
        dao.wasBlockedSince(number.value, since.toEpochMilli())

    override suspend fun add(call: BlockedCall) = dao.insert(call.toEntity())
}
