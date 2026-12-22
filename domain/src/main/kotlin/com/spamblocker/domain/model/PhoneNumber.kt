package com.spamblocker.domain.model

/**
 * A phone number in one canonical form, so that the same line always compares as equal.
 *
 * Brazilian numbers become `+55` + area code + number. Anything that is not recognized,
 * such as short codes and 0800 numbers, keeps its digits unchanged.
 */
@JvmInline
value class PhoneNumber private constructor(val value: String) {

    /** True for a Brazilian mobile number typed without its area code, such as 99999-8888. */
    val isMissingAreaCode: Boolean
        get() = MOBILE_WITHOUT_AREA_CODE.matches(value)

    /** Hides most of the number, so that it does not leak into logs by accident. */
    override fun toString(): String = "PhoneNumber(***${value.takeLast(VISIBLE_DIGITS)})"

    companion object {
        private const val VISIBLE_DIGITS = 2

        /** Area code without zeros, then a landline (8 digits) or a mobile number (9 digits). */
        private const val BRAZILIAN_NUMBER = "[1-9]{2}(?:[2-5][0-9]{7}|9[0-9]{8})"

        /** Optional prefix: country code 55, or the trunk digit 0 with or without a carrier code. */
        private val BRAZILIAN_FORMAT = Regex("(?:55|0(?:[1-9][0-9])?)?($BRAZILIAN_NUMBER)")

        private val MOBILE_WITHOUT_AREA_CODE = Regex("9[0-9]{8}")

        /** Returns null when [raw] has no digits. */
        fun parse(raw: String): PhoneNumber? {
            val digits = raw.filter { it in '0'..'9' }
            if (digits.isEmpty()) return null

            // A plus sign means that the country code is already there.
            if (raw.trimStart().startsWith("+")) return PhoneNumber("+$digits")

            val brazilianNumber = BRAZILIAN_FORMAT.matchEntire(digits)?.groupValues?.get(1)
            return PhoneNumber(if (brazilianNumber != null) "+55$brazilianNumber" else digits)
        }
    }
}
