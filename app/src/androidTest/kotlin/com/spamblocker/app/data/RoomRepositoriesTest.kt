package com.spamblocker.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.spamblocker.app.data.database.AppDatabase
import com.spamblocker.app.data.database.RoomAllowlistRepository
import com.spamblocker.app.data.database.RoomCallHistoryRepository
import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.PhoneNumber
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class RoomRepositoriesTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val now = Instant.parse("2026-12-22T12:00:00Z")
    private lateinit var database: AppDatabase

    @Before
    fun openDatabase() {
        context.deleteDatabase(TEST_DATABASE)
        database = buildDatabase()
    }

    @After
    fun deleteDatabase() {
        database.close()
        context.deleteDatabase(TEST_DATABASE)
    }

    @Test
    fun blockedCallsAreReadBackWithTheNewestFirst() = runTest {
        val repository = RoomCallHistoryRepository(database.blockedCallDao())
        val older = BlockedCall(number("11999998888"), now, BlockReason.UNKNOWN_CALLER, BlockMode.REJECT)
        val newer = BlockedCall(number("190"), now.plusSeconds(60), BlockReason.UNKNOWN_CALLER, BlockMode.SILENCE)

        repository.add(newer)
        repository.add(older)

        assertEquals(listOf(newer, older), repository.blockedCalls.first())
    }

    @Test
    fun recentBlockIsFoundByNumberAndTime() = runTest {
        val repository = RoomCallHistoryRepository(database.blockedCallDao())
        repository.add(BlockedCall(number("11999998888"), now, BlockReason.UNKNOWN_CALLER, BlockMode.REJECT))

        assertTrue(repository.wasBlockedSince(number("+5511999998888"), now))
        assertFalse(repository.wasBlockedSince(number("+5511999998888"), now.plusMillis(1)))
        assertFalse(repository.wasBlockedSince(number("+5521999998888"), now))
    }

    @Test
    fun dataSurvivesClosingTheDatabase() = runTest {
        val entry = AllowlistEntry(number("11999998888"), "School", now)
        RoomAllowlistRepository(database.allowlistDao()).save(entry)

        database.close()
        database = buildDatabase()

        assertEquals(listOf(entry), RoomAllowlistRepository(database.allowlistDao()).entries.first())
    }

    @Test
    fun allowlistFindsTheNumberInAnyFormat() = runTest {
        val repository = RoomAllowlistRepository(database.allowlistDao())
        repository.save(AllowlistEntry(number("(11) 99999-8888"), null, now))

        assertTrue(repository.contains(number("+5511999998888")))
        assertFalse(repository.contains(number("+5521999998888")))
    }

    @Test
    fun savingTheSameNumberAgainReplacesTheEntry() = runTest {
        val repository = RoomAllowlistRepository(database.allowlistDao())
        repository.save(AllowlistEntry(number("11999998888"), "Old", now))
        val updated = AllowlistEntry(number("+5511999998888"), "New", now.plusSeconds(1))
        repository.save(updated)

        assertEquals(listOf(updated), repository.entries.first())
    }

    @Test
    fun removedNumberIsNoLongerAllowed() = runTest {
        val repository = RoomAllowlistRepository(database.allowlistDao())
        repository.save(AllowlistEntry(number("11999998888"), null, now))

        repository.remove(number("+5511999998888"))

        assertFalse(repository.contains(number("11999998888")))
    }

    private fun buildDatabase() = Room.databaseBuilder(context, AppDatabase::class.java, TEST_DATABASE).build()

    private fun number(raw: String) = requireNotNull(PhoneNumber.parse(raw))

    private companion object {
        const val TEST_DATABASE = "test.db"
    }
}
