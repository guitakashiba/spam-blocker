package com.spamblocker.app.ui

import com.spamblocker.app.ui.allowlist.AllowlistViewModel
import com.spamblocker.app.ui.allowlist.NumberError
import com.spamblocker.app.ui.history.HistoryViewModel
import com.spamblocker.app.ui.home.HomeViewModel
import com.spamblocker.domain.FakeAllowlistRepository
import com.spamblocker.domain.FakeCallHistoryRepository
import com.spamblocker.domain.FakeSettingsRepository
import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockReason
import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.phoneNumber
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@ExtendWith(MainDispatcherExtension::class)
class ViewModelsTest {

    private val now = Instant.parse("2026-12-22T12:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    @Test
    fun `home saves the choices of the user`() = runTest {
        val viewModel = HomeViewModel(FakeSettingsRepository())

        viewModel.onProtectionToggled(false)
        viewModel.onBlockModeSelected(BlockMode.SILENCE)
        viewModel.onAllowRepeatedCallsToggled(true)

        assertEquals(ScreeningSettings(false, BlockMode.SILENCE, true), viewModel.settings.filterNotNull().first())
    }

    @Test
    fun `history shows which numbers are already allowed`() = runTest {
        val history = FakeCallHistoryRepository(blockedCall("11999998888"), blockedCall("21999998888"))
        val viewModel = HistoryViewModel(history, FakeAllowlistRepository("11999998888"), clock)

        assertEquals(listOf(true, false), viewModel.items.filterNotNull().first().map { it.isAllowed })
    }

    @Test
    fun `allowing a number from the history adds it to the allowlist`() = runTest {
        val allowlist = FakeAllowlistRepository()
        val viewModel = HistoryViewModel(FakeCallHistoryRepository(blockedCall("11999998888")), allowlist, clock)

        viewModel.onAllow(phoneNumber("11999998888"))

        assertEquals(listOf(AllowlistEntry(phoneNumber("11999998888"), null, now)), allowlist.entries.value)
    }

    @Test
    fun `allowlist saves a valid number and trims the name`() = runTest {
        val viewModel = AllowlistViewModel(FakeAllowlistRepository(), clock)

        assertNull(viewModel.onAdd("(11) 99999-8888", " School "))

        val expected = AllowlistEntry(phoneNumber("+5511999998888"), "School", now)
        assertEquals(listOf(expected), viewModel.entries.filterNotNull().first())
    }

    @Test
    fun `allowlist rejects numbers that would never match a call`() = runTest {
        val allowlist = FakeAllowlistRepository()
        val viewModel = AllowlistViewModel(allowlist, clock)

        assertEquals(NumberError.INVALID, viewModel.onAdd("abc", ""))
        assertEquals(NumberError.MISSING_AREA_CODE, viewModel.onAdd("99999-8888", ""))
        assertEquals(emptyList<AllowlistEntry>(), allowlist.entries.value)
    }

    @Test
    fun `allowlist removes a number`() = runTest {
        val allowlist = FakeAllowlistRepository("11999998888")

        AllowlistViewModel(allowlist, clock).onRemove(phoneNumber("11999998888"))

        assertEquals(emptyList<AllowlistEntry>(), allowlist.entries.value)
    }

    private fun blockedCall(rawNumber: String) =
        BlockedCall(phoneNumber(rawNumber), now, BlockReason.UNKNOWN_CALLER, BlockMode.REJECT)
}
