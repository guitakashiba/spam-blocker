package com.spamblocker.domain

import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.BlockMode
import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.CallHistoryRepository
import com.spamblocker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.time.Instant

class FakeSettingsRepository(settings: ScreeningSettings = ScreeningSettings()) : SettingsRepository {
    override val settings = MutableStateFlow(settings)

    override suspend fun setProtectionEnabled(enabled: Boolean) =
        settings.update { it.copy(protectionEnabled = enabled) }

    override suspend fun setBlockMode(mode: BlockMode) =
        settings.update { it.copy(blockMode = mode) }

    override suspend fun setAllowRepeatedCalls(allow: Boolean) =
        settings.update { it.copy(allowRepeatedCalls = allow) }
}

class FakeAllowlistRepository(vararg rawNumbers: String) : AllowlistRepository {
    override val entries = MutableStateFlow(
        rawNumbers.map { AllowlistEntry(phoneNumber(it), label = null, createdAt = Instant.EPOCH) },
    )

    override suspend fun contains(number: PhoneNumber) = entries.value.any { it.number == number }

    override suspend fun save(entry: AllowlistEntry) =
        entries.update { current -> current.filterNot { it.number == entry.number } + entry }

    override suspend fun remove(number: PhoneNumber) =
        entries.update { current -> current.filterNot { it.number == number } }
}

class FakeCallHistoryRepository(vararg calls: BlockedCall) : CallHistoryRepository {
    override val blockedCalls = MutableStateFlow(calls.toList())

    override suspend fun wasBlockedSince(number: PhoneNumber, since: Instant) =
        blockedCalls.value.any { it.number == number && it.blockedAt >= since }

    override suspend fun add(call: BlockedCall) = blockedCalls.update { listOf(call) + it }
}

fun phoneNumber(raw: String): PhoneNumber = requireNotNull(PhoneNumber.parse(raw))

fun incomingCall(raw: String = "+5511999998888") = IncomingCall(phoneNumber(raw))
