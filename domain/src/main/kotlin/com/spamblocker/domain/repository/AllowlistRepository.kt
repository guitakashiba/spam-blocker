package com.spamblocker.domain.repository

import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.PhoneNumber
import kotlinx.coroutines.flow.Flow

interface AllowlistRepository {
    /** The newest entries come first. */
    val entries: Flow<List<AllowlistEntry>>

    suspend fun contains(number: PhoneNumber): Boolean

    /** Adds the entry, or replaces the one with the same number. */
    suspend fun save(entry: AllowlistEntry)

    suspend fun remove(number: PhoneNumber)
}
