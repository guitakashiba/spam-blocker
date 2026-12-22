package com.spamblocker.domain.usecase

import com.spamblocker.domain.FakeAllowlistRepository
import com.spamblocker.domain.FakeSettingsRepository
import com.spamblocker.domain.incomingCall
import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.rule.CallRule
import com.spamblocker.domain.rule.defaultCallRules
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ScreenCallUseCaseTest {

    private val allow = CallDecision.Allow(AllowReason.ALLOWLISTED)
    private val block = CallDecision.Block(BlockReason.UNKNOWN_CALLER, BlockMode.REJECT)

    @Test
    fun `call is allowed when there are no rules`() = runTest {
        assertEquals(CallDecision.Allow(AllowReason.NO_RULE_MATCHED), ScreenCallUseCase(emptyList())(incomingCall()))
    }

    @Test
    fun `rules without an opinion are skipped`() = runTest {
        val screenCall = ScreenCallUseCase(listOf(CallRule { null }, CallRule { block }))

        assertEquals(block, screenCall(incomingCall()))
    }

    @Test
    fun `rules after the first decision do not run`() = runTest {
        val screenCall = ScreenCallUseCase(listOf(CallRule { allow }, CallRule { error("must not run") }))

        assertEquals(allow, screenCall(incomingCall()))
    }

    @Test
    fun `default rules block an unknown caller`() = runTest {
        assertEquals(block, screenWithDefaultRules())
    }

    @Test
    fun `default rules check the allowlist before blocking`() = runTest {
        val decision = screenWithDefaultRules(FakeAllowlistRepository("+5511999998888"))

        assertEquals(allow, decision)
    }

    @Test
    fun `default rules allow every call while protection is disabled`() = runTest {
        val decision = screenWithDefaultRules(settings = ScreeningSettings(protectionEnabled = false))

        assertEquals(CallDecision.Allow(AllowReason.PROTECTION_DISABLED), decision)
    }

    private suspend fun screenWithDefaultRules(
        allowlist: FakeAllowlistRepository = FakeAllowlistRepository(),
        settings: ScreeningSettings = ScreeningSettings(),
    ): CallDecision {
        val rules = defaultCallRules(FakeSettingsRepository(settings), allowlist)
        return ScreenCallUseCase(rules)(incomingCall("+5511999998888"))
    }
}
