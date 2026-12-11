package com.pustovit.marky.feature.settings

enum class SettingsPinStep {
    Hidden,
    NewPin,
    Repeat,
}

data class SettingsState(
    val lockOn: Boolean = false,
    val step: SettingsPinStep = SettingsPinStep.Hidden,
    val filledCount: Int = 0,
    val showMismatch: Boolean = false,
) {
    val switchOn: Boolean
        get() = lockOn || (step != SettingsPinStep.Hidden && !showMismatch)
}

sealed interface SettingsAction {
    data class LockChecked(val checked: Boolean) : SettingsAction
    data class Digit(val digit: Int) : SettingsAction
    data object Delete : SettingsAction
    data object Leave : SettingsAction
    data object Background : SettingsAction
}
