package com.spamblocker.app.telecom

import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.repository.CallHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class BlockedCallRecorderTest {

    private val now = Instant.parse("2026-12-22T12:00:00Z")
    private val history = FakeCallHistoryRepository()
    private val recorder = BlockedCallRecorder(history, Clock.fixed(now, ZoneOffset.UTC))

    @Test
    fun `blocked call is saved with the time, reason and mode`() = runTest {
        recorder.record("11999998888", CallDecision.Block(BlockReason.UNKNOWN_CALLER, BlockMode.SILENCE))

        val number = requireNotNull(PhoneNumber.parse("+5511999998888"))
        val expected = BlockedCall(number, now, BlockReason.UNKNOWN_CALLER, BlockMode.SILENCE)
        assertEquals(listOf(expected), history.blockedCalls.value)
    }

    @Test
    fun `allowed call is not saved`() = runTest {
        recorder.record("11999998888", CallDecision.Allow(AllowReason.ALLOWLISTED))

        assertEquals(emptyList<BlockedCall>(), history.blockedCalls.value)
    }

    private class FakeCallHistoryRepository : CallHistoryRepository {
        override val blockedCalls = MutableStateFlow(emptyList<BlockedCall>())
        override suspend fun add(call: BlockedCall) = blockedCalls.update { listOf(call) + it }
    }
}
