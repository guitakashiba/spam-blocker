package com.spamblocker.app.data.database

import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.repository.AllowlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RoomAllowlistRepository @Inject constructor(
    private val dao: AllowlistDao,
) : AllowlistRepository {

    override val entries: Flow<List<AllowlistEntry>> =
        dao.observeAll().map { entries -> entries.map(AllowlistEntity::toDomain) }

    override suspend fun contains(number: PhoneNumber) = dao.contains(number.value)

    override suspend fun save(entry: AllowlistEntry) = dao.save(entry.toEntity())

    override suspend fun remove(number: PhoneNumber) = dao.delete(number.value)
}
