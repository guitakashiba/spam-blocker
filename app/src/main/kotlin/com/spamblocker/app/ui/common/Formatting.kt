package com.spamblocker.app.ui.common

import android.telephony.PhoneNumberUtils
import com.spamblocker.domain.model.PhoneNumber
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val BRAZILIAN_NUMBER = Regex("""\+55(\d{2})(\d{4,5})(\d{4})""")

/** Shows Brazilian numbers in the national format, such as (11) 99999-8888. */
fun PhoneNumber.toDisplayText(): String {
    val (areaCode, start, end) = BRAZILIAN_NUMBER.matchEntire(value)?.destructured
        ?: return PhoneNumberUtils.formatNumber(value, "BR") ?: value
    return "($areaCode) $start-$end"
}

/** Uses the language and time zone of the device. */
fun Instant.toDisplayText(): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withZone(ZoneId.systemDefault())
        .format(this)
