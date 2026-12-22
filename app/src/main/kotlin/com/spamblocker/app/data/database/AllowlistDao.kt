package com.spamblocker.app.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AllowlistDao {
    @Query("SELECT * FROM allowlist ORDER BY created_at DESC")
    fun observeAll(): Flow<List<AllowlistEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM allowlist WHERE number = :number)")
    suspend fun contains(number: String): Boolean

    @Upsert
    suspend fun save(entry: AllowlistEntity)

    @Query("DELETE FROM allowlist WHERE number = :number")
    suspend fun delete(number: String)
}
