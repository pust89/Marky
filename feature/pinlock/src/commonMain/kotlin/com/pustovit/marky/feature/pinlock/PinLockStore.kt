package com.pustovit.marky.feature.pinlock

interface PinLockStore {
    fun read(): PinLockBlob

    fun write(bytes: ByteArray)

    fun clear()
}

class PinLockBlob(
    val bytes: ByteArray?,
    val unreadable: Boolean,
)
