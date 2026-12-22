package com.spamblocker.domain

import com.spamblocker.domain.model.IncomingCall
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.model.ScreeningSettings
import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.flowOf

class FakeSettingsRepository(settings: ScreeningSettings = ScreeningSettings()) : SettingsRepository {
    override val settings = flowOf(settings)
}

class FakeAllowlistRepository(vararg rawNumbers: String) : AllowlistRepository {
    private val numbers = rawNumbers.map(::phoneNumber)

    override suspend fun contains(number: PhoneNumber) = number in numbers
}

fun phoneNumber(raw: String): PhoneNumber = requireNotNull(PhoneNumber.parse(raw))

fun incomingCall(raw: String = "+5511999998888") = IncomingCall(phoneNumber(raw))
