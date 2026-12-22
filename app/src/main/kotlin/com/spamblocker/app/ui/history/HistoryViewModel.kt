package com.spamblocker.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.spamblocker.domain.model.AllowlistEntry
import com.spamblocker.domain.model.BlockedCall
import com.spamblocker.domain.model.PhoneNumber
import com.spamblocker.domain.repository.AllowlistRepository
import com.spamblocker.domain.repository.CallHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import javax.inject.Inject

data class HistoryItem(val call: BlockedCall, val isAllowed: Boolean)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    callHistoryRepository: CallHistoryRepository,
    private val allowlistRepository: AllowlistRepository,
    private val clock: Clock,
) : ViewModel() {

    /** Null until the history is read. */
    val items: StateFlow<List<HistoryItem>?> =
        combine(callHistoryRepository.blockedCalls, allowlistRepository.entries) { calls, entries ->
            val allowedNumbers = entries.map { it.number }.toSet()
            calls.map { HistoryItem(it, isAllowed = it.number in allowedNumbers) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = null)

    fun onAllow(number: PhoneNumber) {
        viewModelScope.launch {
            allowlistRepository.save(AllowlistEntry(number, label = null, createdAt = clock.instant()))
        }
    }
}
