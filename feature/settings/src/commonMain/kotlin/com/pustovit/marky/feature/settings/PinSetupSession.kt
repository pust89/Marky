package com.pustovit.marky.feature.settings

import com.pustovit.marky.core.designsystem.component.PinDigitCount
import com.pustovit.marky.feature.pinlock.PinLockRecord
import com.pustovit.marky.feature.pinlock.PinLockStore
import com.pustovit.marky.feature.pinlock.PinSecret
import com.pustovit.marky.feature.pinlock.randomPinSalt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PinSetupSession(
    private val store: PinLockStore,
    private val newSalt: () -> ByteArray = ::randomPinSalt,
) {
    private val _state = MutableStateFlow(SettingsState(lockOn = readSavedPin()))
    val state = _state.asStateFlow()

    private var newPin = ""
    private var repeatPin = ""

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.LockChecked -> onLockChecked(action.checked)
            is SettingsAction.Digit -> onDigit(action.digit)
            SettingsAction.Delete -> onDelete()
            SettingsAction.Leave -> Unit
            SettingsAction.Background -> Unit
        }
    }

    private fun onLockChecked(checked: Boolean) {
        val current = _state.value
        if (checked) {
            if (current.lockOn) return
            if (current.step != SettingsPinStep.Hidden && !current.showMismatch) return
            newPin = ""
            repeatPin = ""
            _state.update {
                it.copy(
                    step = SettingsPinStep.NewPin,
                    filledCount = 0,
                    showMismatch = false,
                )
            }
        } else if (current.lockOn || current.step != SettingsPinStep.Hidden || current.showMismatch) {
            if (current.lockOn) {
                store.clear()
            }
            clearDraft()
        }
    }

    private fun onDigit(digit: Int) {
        if (digit !in 0..9) return
        val current = _state.value
        if (current.step == SettingsPinStep.Hidden || current.filledCount >= PinDigitCount) return
        val nextCount = current.filledCount + 1
        when (current.step) {
            SettingsPinStep.NewPin -> {
                newPin += digit.toString()
                if (nextCount == PinDigitCount) {
                    _state.update {
                        it.copy(
                            step = SettingsPinStep.Repeat,
                            filledCount = 0,
                            showMismatch = false,
                        )
                    }
                } else {
                    _state.update { it.copy(filledCount = nextCount, showMismatch = false) }
                }
            }
            SettingsPinStep.Repeat -> {
                repeatPin += digit.toString()
                if (nextCount == PinDigitCount) {
                    if (repeatPin == newPin) {
                        val secret = PinSecret.create(newPin, newSalt())
                        store.write(
                            PinLockRecord(
                                salt = secret.salt,
                                hash = secret.hash,
                                failedAttempts = 0,
                                lockoutUntilMillis = null,
                            ).encode(),
                        )
                        newPin = ""
                        repeatPin = ""
                        _state.value = SettingsState(lockOn = true)
                    } else {
                        newPin = ""
                        repeatPin = ""
                        _state.update {
                            it.copy(
                                lockOn = false,
                                step = SettingsPinStep.NewPin,
                                filledCount = 0,
                                showMismatch = true,
                            )
                        }
                    }
                } else {
                    _state.update { it.copy(filledCount = nextCount) }
                }
            }
            SettingsPinStep.Hidden -> Unit
        }
    }

    private fun onDelete() {
        val current = _state.value
        if (current.filledCount == 0) return
        when (current.step) {
            SettingsPinStep.NewPin -> newPin = newPin.dropLast(1)
            SettingsPinStep.Repeat -> repeatPin = repeatPin.dropLast(1)
            SettingsPinStep.Hidden -> return
        }
        _state.update { it.copy(filledCount = current.filledCount - 1) }
    }

    private fun clearDraft() {
        newPin = ""
        repeatPin = ""
        _state.value = SettingsState()
    }

    private fun readSavedPin(): Boolean {
        val blob = store.read()
        if (blob.unreadable) return false
        val bytes = blob.bytes ?: return false
        return PinLockRecord.decode(bytes) != null
    }
}
