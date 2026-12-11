package com.pustovit.marky.feature.settings

import androidx.lifecycle.ViewModel
import com.pustovit.marky.feature.pinlock.PinLockStore

class SettingsViewModel(
    store: PinLockStore,
) : ViewModel() {
    private val session = PinSetupSession(store)
    val state = session.state

    fun onAction(action: SettingsAction) = session.onAction(action)
}
