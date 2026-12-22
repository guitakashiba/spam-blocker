package com.spamblocker.domain.model

/**
 * A call that Android asked the app to screen.
 *
 * Android only sends calls from numbers that are not in the user's contacts,
 * as long as the app does not hold the READ_CONTACTS permission.
 */
data class IncomingCall(val number: PhoneNumber)
