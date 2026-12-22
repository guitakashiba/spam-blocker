package com.spamblocker.app.ui

import com.spamblocker.app.ui.common.toDisplayText
import com.spamblocker.domain.phoneNumber
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FormattingTest {

    @Test
    fun `Brazilian numbers use the national format`() {
        assertEquals("(11) 99999-8888", phoneNumber("+5511999998888").toDisplayText())
        assertEquals("(11) 3333-4444", phoneNumber("+551133334444").toDisplayText())
    }
}
