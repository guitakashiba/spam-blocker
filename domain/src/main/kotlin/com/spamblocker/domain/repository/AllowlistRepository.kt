package com.spamblocker.domain.repository

import com.spamblocker.domain.model.PhoneNumber

interface AllowlistRepository {
    suspend fun contains(number: PhoneNumber): Boolean
}
