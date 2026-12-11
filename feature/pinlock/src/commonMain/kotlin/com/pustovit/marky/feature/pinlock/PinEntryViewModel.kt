package com.pustovit.marky.feature.pinlock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.designsystem.component.PinDigitCount
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PinEntryViewModel(
    private val lock: PinLock,
) : ViewModel() {
    private val _state = MutableStateFlow(PinEntryState())
    val state = _state.asStateFlow()

    private var wrong = false
    private var ticker: Job? = null
    private val removeListener = lock.addOnChange { refresh() }

    init {
        lock.coldStart()
        refresh()
    }

    fun onAction(action: PinEntryAction) {
        when (action) {
            is PinEntryAction.Digit -> onDigit(action.digit)
            PinEntryAction.Delete -> onDelete()
        }
    }

    internal fun onTimeChanged() = refresh()

    override fun onCleared() {
        removeListener()
        ticker?.cancel()
    }

    private fun onDigit(digit: Int) {
        if (digit !in 0..9) return
        val blocked = lock.inputBlocked
        val before = lock.filledCount
        lock.digit(digit)
        if (!blocked && lock.filledCount > before) {
            wrong = false
        }
        if (before == PinDigitCount - 1 && lock.filledCount == 0 && lock.access == PinAccess.Locked) {
            wrong = lock.waitSeconds() == 0
        }
        if (lock.access == PinAccess.Open) {
            wrong = false
        }
        refresh()
    }

    private fun onDelete() {
        lock.delete()
        refresh()
    }

    private fun refresh() {
        publish()
        syncTicker()
    }

    private fun publish() {
        val locked = lock.access == PinAccess.Locked
        val seconds = if (locked) lock.waitSeconds() else 0
        val message = when {
            seconds > 0 -> PinEntryMessage.Wait(seconds)
            wrong && locked -> PinEntryMessage.Wrong
            else -> PinEntryMessage.None
        }
        _state.value = PinEntryState(
            visible = locked,
            filledCount = if (locked) lock.filledCount else 0,
            message = message,
        )
    }

    private fun syncTicker() {
        if (_state.value.message !is PinEntryMessage.Wait) {
            ticker?.cancel()
            ticker = null
            return
        }
        if (ticker?.isActive == true) return
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(TICK_MILLIS)
                publish()
                if (_state.value.message !is PinEntryMessage.Wait) break
            }
        }
    }

    private companion object {
        const val TICK_MILLIS = 250L
    }
}
