package com.pustovit.marky.feature.pinlock.presentation

import com.pustovit.marky.core.presentation.ui.UiText

sealed interface PinEntryMessage {
    data object None : PinEntryMessage

    data class Wrong(val text: UiText) : PinEntryMessage

    data class Wait(val text: UiText) : PinEntryMessage
}

data class PinEntryState(
    val visible: Boolean = false,
    val filledCount: Int = 0,
    val message: PinEntryMessage = PinEntryMessage.None,
) {
    val inputEnabled: Boolean
        get() = message !is PinEntryMessage.Wait
}

sealed interface PinEntryAction {
    data class Digit(val digit: Int) : PinEntryAction

    data object Delete : PinEntryAction
}
