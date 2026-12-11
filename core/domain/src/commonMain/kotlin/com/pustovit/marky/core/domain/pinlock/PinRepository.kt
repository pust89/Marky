package com.pustovit.marky.core.domain.pinlock

import kotlinx.coroutines.flow.StateFlow

interface PinRepository {
    val gate: StateFlow<PinGate>

    fun onBackground()

    fun onForeground()

    fun digit(value: Int)

    fun delete()

    fun enabled(): Boolean

    fun save(pin: String)

    fun clear()

    fun waitSeconds(): Int
}
