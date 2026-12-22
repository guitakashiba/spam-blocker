package com.spamblocker.app.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.PhoneNumber
import java.time.Instant

@Entity(tableName = "allowlist")
data class AllowlistEntity(
    @PrimaryKey val number: String,
    val label: String?,
    @ColumnInfo(name = "created_at") val createdAtMillis: Long,
)

fun AllowlistEntry.toEntity() = AllowlistEntity(
    number = number.value,
    label = label,
    createdAtMillis = createdAt.toEpochMilli(),
)

fun AllowlistEntity.toDomain() = AllowlistEntry(
    number = storedPhoneNumber(number),
    label = label,
    createdAt = Instant.ofEpochMilli(createdAtMillis),
)

/** Only valid numbers are saved, so a number from the database can always be read. */
internal fun storedPhoneNumber(value: String): PhoneNumber =
    checkNotNull(PhoneNumber.parse(value)) { "Invalid phone number in the database" }
