package com.spamblocker.app.telecom

import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.rule.CallRule
import com.spamblocker.domain.usecase.ScreenCallUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.NullSource
import org.junit.jupiter.params.provider.ValueSource

class CallScreenerTest {

    private val block = CallDecision.Block(BlockReason.UNKNOWN_CALLER, BlockMode.REJECT)
    private val failed = CallDecision.Allow(AllowReason.SCREENING_FAILED)

    @Test
    fun `returns the decision of the rules`() = runTest {
        assertEquals(block, screener { block }.screen("+5511999998888"))
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = ["", "anonymous"])
    fun `call without a readable number is allowed`(rawNumber: String?) = runTest {
        assertEquals(failed, screener { block }.screen(rawNumber))
    }

    @Test
    fun `call is allowed when a rule fails`() = runTest {
        assertEquals(failed, screener { error("database is broken") }.screen("+5511999998888"))
    }

    @OptIn(ExperimentalCoroutinesApi::class) // for currentTime
    @Test
    fun `call is allowed when the rules take too long`() = runTest {
        val decision = screener { awaitCancellation() }.screen("+5511999998888")

        assertEquals(failed, decision)
        assertTrue(currentTime < ANDROID_TIME_LIMIT_MS, "took $currentTime ms")
    }

    private fun screener(rule: CallRule) = CallScreener(ScreenCallUseCase(listOf(rule)))

    private companion object {
        const val ANDROID_TIME_LIMIT_MS = 5_000
    }
}
