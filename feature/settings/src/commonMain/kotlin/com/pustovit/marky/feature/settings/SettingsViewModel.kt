package com.pustovit.marky.feature.settings

import androidx.lifecycle.ViewModel
import com.pustovit.marky.core.domain.pinlock.PinRepository

class SettingsViewModel(
    repository: PinRepository,
) : ViewModel() {
    private val session = PinSetupSession(repository)
    val state = session.state

    fun onAction(action: SettingsAction) = session.onAction(action)
}
