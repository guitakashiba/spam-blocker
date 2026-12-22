package com.spamblocker.app.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * When a table changes, increase the version and add a migration.
 * The files in `app/schemas` record each version and belong in Git.
 */
@Database(entities = [BlockedCallEntity::class, AllowlistEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockedCallDao(): BlockedCallDao
    abstract fun allowlistDao(): AllowlistDao
}
