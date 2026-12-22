package com.spamblocker.app.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.BlockedCall
import java.time.Instant

@Entity(tableName = "blocked_calls")
data class BlockedCallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    @ColumnInfo(name = "blocked_at", index = true) val blockedAtMillis: Long,
    val reason: BlockReason,
    val mode: BlockMode,
)

fun BlockedCall.toEntity() = BlockedCallEntity(
    number = number.value,
    blockedAtMillis = blockedAt.toEpochMilli(),
    reason = reason,
    mode = mode,
)

fun BlockedCallEntity.toDomain() = BlockedCall(
    number = storedPhoneNumber(number),
    blockedAt = Instant.ofEpochMilli(blockedAtMillis),
    reason = reason,
    mode = mode,
)
