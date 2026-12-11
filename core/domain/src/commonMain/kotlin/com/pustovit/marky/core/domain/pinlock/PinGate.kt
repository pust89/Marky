package com.pustovit.marky.core.domain.pinlock

data class PinGate(
    val locked: Boolean,
    val filledCount: Int,
    val lockoutUntilMillis: Long?,
)
