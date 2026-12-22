package com.spamblocker.app.ui.allowlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.repository.AllowlistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import javax.inject.Inject

enum class NumberError {
    INVALID,
    MISSING_AREA_CODE,
}

@HiltViewModel
class AllowlistViewModel @Inject constructor(
    private val allowlistRepository: AllowlistRepository,
    private val clock: Clock,
) : ViewModel() {

    /** Null until the list is read. */
    val entries: StateFlow<List<AllowlistEntry>?> = allowlistRepository.entries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = null)

    /** Saves the number and returns null, or returns the reason why it cannot be saved. */
    fun onAdd(rawNumber: String, label: String): NumberError? {
        val number = PhoneNumber.parse(rawNumber) ?: return NumberError.INVALID
        // Calls always arrive with the area code, so this number would never match.
        if (number.isMissingAreaCode) return NumberError.MISSING_AREA_CODE

        viewModelScope.launch {
            allowlistRepository.save(AllowlistEntry(number, label.trim().ifEmpty { null }, clock.instant()))
        }
        return null
    }

    fun onRemove(number: PhoneNumber) {
        viewModelScope.launch { allowlistRepository.remove(number) }
    }
}
