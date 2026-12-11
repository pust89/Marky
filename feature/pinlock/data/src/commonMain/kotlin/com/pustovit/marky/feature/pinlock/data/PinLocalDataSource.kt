package com.pustovit.marky.feature.pinlock.data

interface PinLocalDataSource {
    fun read(): PinStoredBytes

    fun write(bytes: ByteArray)

    fun clear()
}

class PinStoredBytes(
    val bytes: ByteArray?,
    val unreadable: Boolean,
)
