package com.spamblocker.domain.model

import com.spamblocker.domain.phoneNumber
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class PhoneNumberTest {

    @ParameterizedTest
    @ValueSource(
        strings = [
            "+5511999998888",
            "+55 (11) 99999-8888",
            "5511999998888",
            "11999998888",
            "(11) 99999-8888",
            "011999998888",
            "01511999998888", // carrier code 15
        ],
    )
    fun `all formats of a Brazilian mobile number are the same number`(raw: String) {
        assertEquals("+5511999998888", phoneNumber(raw).value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["+551133334444", "551133334444", "1133334444", "01133334444", "0211133334444"])
    fun `all formats of a Brazilian landline are the same number`(raw: String) {
        assertEquals("+551133334444", phoneNumber(raw).value)
    }

    @Test
    fun `area code 55 is not confused with country code 55`() {
        assertEquals("+5555999998888", phoneNumber("55999998888").value)
        assertEquals("+5555999998888", phoneNumber("5555999998888").value)
    }

    @ParameterizedTest
    @CsvSource(
        "190, 190",
        "0800 123 4567, 08001234567",
        "0303 123 4567, 03031234567",
        "4004-1234, 40041234",
        "99999-8888, 999998888",
        "+1 (415) 555-0100, +14155550100",
    )
    fun `other numbers keep their digits`(raw: String, expected: String) {
        assertEquals(expected, phoneNumber(raw).value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["11999998888", "0800 123 4567", "190", "+14155550100"])
    fun `a stored number is read back unchanged`(raw: String) {
        val number = phoneNumber(raw)

        assertEquals(number, phoneNumber(number.value))
    }

    @Test
    fun `mobile number without an area code is detected`() {
        assertTrue(phoneNumber("99999-8888").isMissingAreaCode)
        assertFalse(phoneNumber("11 99999-8888").isMissingAreaCode)
        assertFalse(phoneNumber("4004-1234").isMissingAreaCode)
    }

    @Test
    fun `different area codes are different numbers`() {
        assertNotEquals(phoneNumber("11999998888"), phoneNumber("21999998888"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   ", "+", "anonymous"])
    fun `text without digits is not a phone number`(raw: String) {
        assertNull(PhoneNumber.parse(raw))
    }

    @Test
    fun `text form does not reveal the number`() {
        val text = IncomingCall(phoneNumber("+5511999998888")).toString()

        assertFalse("999998888" in text, text)
    }
}
