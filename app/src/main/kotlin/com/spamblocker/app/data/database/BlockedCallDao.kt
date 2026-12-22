package com.spamblocker.app.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedCallDao {
    @Query("SELECT * FROM blocked_calls ORDER BY blocked_at DESC, id DESC")
    fun observeAll(): Flow<List<BlockedCallEntity>>

    @Insert
    suspend fun insert(call: BlockedCallEntity)
}
