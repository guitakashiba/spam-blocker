package com.spamblocker.domain.rule

import com.spamblocker.domain.FakeAllowlistRepository
import com.spamblocker.domain.FakeSettingsRepository
import com.spamblocker.domain.incomingCall
import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.ScreeningSettings
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource

class CallRulesTest {

    @Test
    fun `disabled protection allows the call`() = runTest {
        val rule = ProtectionDisabledRule(FakeSettingsRepository(ScreeningSettings(protectionEnabled = false)))

        assertEquals(CallDecision.Allow(AllowReason.PROTECTION_DISABLED), rule.evaluate(incomingCall()))
    }

    @Test
    fun `enabled protection leaves the decision to the next rule`() = runTest {
        val rule = ProtectionDisabledRule(FakeSettingsRepository(ScreeningSettings(protectionEnabled = true)))

        assertNull(rule.evaluate(incomingCall()))
    }

    @Test
    fun `allowlisted number is allowed even when it arrives in another format`() = runTest {
        val rule = AllowlistRule(FakeAllowlistRepository("(11) 99999-8888"))

        assertEquals(CallDecision.Allow(AllowReason.ALLOWLISTED), rule.evaluate(incomingCall("+5511999998888")))
    }

    @Test
    fun `number outside the allowlist is left to the next rule`() = runTest {
        val rule = AllowlistRule(FakeAllowlistRepository("+5511999998888"))

        assertNull(rule.evaluate(incomingCall("+5521999998888")))
    }

    @ParameterizedTest
    @EnumSource(BlockMode::class)
    fun `unknown caller is blocked with the mode the user chose`(mode: BlockMode) = runTest {
        val rule = UnknownCallerRule(FakeSettingsRepository(ScreeningSettings(blockMode = mode)))

        assertEquals(CallDecision.Block(BlockReason.UNKNOWN_CALLER, mode), rule.evaluate(incomingCall()))
    }
}
