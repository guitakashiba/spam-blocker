package com.spamblocker.domain.rule

import com.spamblocker.domain.FakeCallHistoryRepository
import com.spamblocker.domain.FakeSettingsRepository
import com.spamblocker.domain.incomingCall
import com.spamblocker.domain.model.AllowReason
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.CallDecision
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.phoneNumber
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class RepeatedCallRuleTest {

    private val now = Instant.parse("2026-12-22T12:00:00Z")
    private val allow = CallDecision.Allow(AllowReason.REPEATED_CALL)

    @Test
    fun `number blocked up to five minutes ago is allowed`() = runTest {
        assertEquals(allow, evaluate(blockedAgo = Duration.ofSeconds(10)))
        assertEquals(allow, evaluate(blockedAgo = Duration.ofMinutes(5)))
    }

    @Test
    fun `number blocked more than five minutes ago is left to the next rule`() = runTest {
        assertNull(evaluate(blockedAgo = Duration.ofMinutes(5).plusMillis(1)))
    }

    @Test
    fun `another number is left to the next rule`() = runTest {
        assertNull(evaluate(blockedAgo = Duration.ofSeconds(10), caller = "+5521999998888"))
    }

    @Test
    fun `rule has no opinion while the option is off`() = runTest {
        assertNull(evaluate(blockedAgo = Duration.ofSeconds(10), enabled = false))
    }

    private suspend fun evaluate(
        blockedAgo: Duration,
        caller: String = "+5511999998888",
        enabled: Boolean = true,
    ): CallDecision? {
        val blockedCall =
            BlockedCall(phoneNumber("+5511999998888"), now - blockedAgo, BlockReason.UNKNOWN_CALLER, BlockMode.REJECT)
        val rule = RepeatedCallRule(
            FakeSettingsRepository(ScreeningSettings(allowRepeatedCalls = enabled)),
            FakeCallHistoryRepository(blockedCall),
            Clock.fixed(now, ZoneOffset.UTC),
        )
        return rule.evaluate(incomingCall(caller))
    }
}
