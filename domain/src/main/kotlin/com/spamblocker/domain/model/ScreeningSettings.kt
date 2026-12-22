package com.spamblocker.domain.model

data class ScreeningSettings(
    val protectionEnabled: Boolean = true,
    val blockMode: BlockMode = BlockMode.REJECT,
    val allowRepeatedCalls: Boolean = false,
)
