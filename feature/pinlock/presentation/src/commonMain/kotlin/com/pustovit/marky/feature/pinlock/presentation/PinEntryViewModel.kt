package com.pustovit.marky.feature.pinlock.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pustovit.marky.core.designsystem.component.PinDigitCount
import com.pustovit.marky.core.domain.pinlock.PinRepository
import com.pustovit.marky.core.presentation.ui.UiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import marky.feature.pinlock.presentation.generated.resources.Res
import marky.feature.pinlock.presentation.generated.resources.pin_wait
import marky.feature.pinlock.presentation.generated.resources.pin_wrong

class PinEntryViewModel(
    private val repository: PinRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(PinEntryState())
    val state = _state.asStateFlow()

    private var wrong = false
    private var handlingDigit = false
    private var ticker: Job? = null

    init {
        refresh()
        viewModelScope.launch {
            repository.gate.collect {
                if (!handlingDigit) refresh()
            }
        }
    }

    fun onAction(action: PinEntryAction) {
        when (action) {
            is PinEntryAction.Digit -> onDigit(action.digit)
            PinEntryAction.Delete -> onDelete()
        }
    }

    override fun onCleared() {
        ticker?.cancel()
    }

    private fun onDigit(digit: Int) {
        if (digit !in 0..9) return
        val before = repository.gate.value
        val blocked = repository.waitSeconds() > 0
        handlingDigit = true
        repository.digit(digit)
        handlingDigit = false
        val after = repository.gate.value
        if (!blocked && after.filledCount > before.filledCount) {
            wrong = false
        }
        if (before.filledCount == PinDigitCount - 1 && after.filledCount == 0 && after.locked) {
            wrong = repository.waitSeconds() == 0
        }
        if (!after.locked) {
            wrong = false
        }
        refresh()
    }

    private fun onDelete() {
        repository.delete()
        refresh()
    }

    private fun refresh() {
        publish()
        syncTicker()
    }

    private fun publish() {
        val gate = repository.gate.value
        val locked = gate.locked
        val seconds = if (locked) repository.waitSeconds() else 0
        val message = when {
            seconds > 0 -> PinEntryMessage.Wait(
                UiText.Resource(Res.string.pin_wait, arrayOf(seconds)),
            )
            wrong && locked -> PinEntryMessage.Wrong(UiText.Resource(Res.string.pin_wrong))
            else -> PinEntryMessage.None
        }
        _state.value = PinEntryState(
            visible = locked,
            filledCount = if (locked) gate.filledCount else 0,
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
